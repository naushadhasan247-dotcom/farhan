package com.arshfaris.xflox.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.arshfaris.xflox.MainActivity
import com.arshfaris.xflox.R
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.AppPresenceTracker
import com.arshfaris.xflox.data.CustomBackendApiClient
import com.arshfaris.xflox.data.CustomSocketIoClient
import com.arshfaris.xflox.data.SupabaseSessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Collections

/**
 * Persistent Foreground Service (remoteMessaging) that keeps the custom Socket.IO
 * connection alive across background & device reboots so incoming calls, messages,
 * and Flox alerts trigger instant full-screen ringing & notifications.
 */
class RealtimeSocketForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var socketClient: CustomSocketIoClient? = null
    private var listenersJob: Job? = null
    private var activeUserId: String = ""
    private var activeToken: String = ""

    private val seenCallIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val seenMessageIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val seenNotificationIds = Collections.synchronizedSet(mutableSetOf<String>())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSocket()
            stopForegroundSafely()
            stopSelf()
            return START_NOT_STICKY
        }

        if (!AppConfig.isCustomServerConfigured()) {
            stopSelf()
            return START_NOT_STICKY
        }

        ensureSyncChannel()
        val statusNotification = buildSyncNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID_SYNC,
                    statusNotification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
                )
            } else {
                startForeground(NOTIFICATION_ID_SYNC, statusNotification)
            }
        } catch (_: Throwable) {
            stopSelf()
            return START_NOT_STICKY
        }

        serviceScope.launch {
            val store = SupabaseSessionStore(applicationContext)
            val session = runCatching { store.loadSession() }.getOrNull()
            val uid = intent?.getStringExtra(EXTRA_USER_ID)?.takeIf { it.isNotBlank() }
                ?: session?.userId.orEmpty()
            val token = intent?.getStringExtra(EXTRA_ACCESS_TOKEN)?.takeIf { it.isNotBlank() }
                ?: session?.accessToken.orEmpty()

            if (uid.isBlank()) {
                stopSocket()
                stopForegroundSafely()
                stopSelf()
                return@launch
            }

            if (socketClient == null || activeUserId != uid || activeToken != token) {
                startSocketForUser(uid, token)
            }
        }

        return START_STICKY
    }

    private fun startSocketForUser(userId: String, token: String) {
        stopSocket()
        activeUserId = userId
        activeToken = token

        val apiClient = CustomBackendApiClient { activeToken }
        val client = CustomSocketIoClient(apiClient = apiClient) { activeToken }
        socketClient = client
        client.start(userId)

        listenersJob = serviceScope.launch {
            launch {
                client.incomingCallEvents.collect { callEvt ->
                    val status = callEvt.status.lowercase()
                    if (status == "ended" || status == "cancelled" || status == "declined" || status == "missed") {
                        IncomingCallForegroundService.stop(applicationContext)
                        return@collect
                    }
                    if (callEvt.callerUid == activeUserId) return@collect
                    if (!seenCallIds.add(callEvt.callId)) return@collect

                    IncomingCallForegroundService.startIncoming(
                        context = applicationContext,
                        callId = callEvt.callId,
                        callerUid = callEvt.callerUid,
                        calleeUid = callEvt.calleeUid.ifBlank { activeUserId },
                        callerName = callEvt.callerName,
                        callerPhotoUrl = callEvt.callerPhotoUrl,
                        isVideo = callEvt.isVideo
                    )
                }
            }

            launch {
                client.incomingMessageEvents.collect { msg ->
                    if (msg.senderUid == activeUserId) return@collect
                    if (!seenMessageIds.add(msg.id)) return@collect
                    if (AppPresenceTracker.isForeground.value) return@collect

                    val label = NotificationHelper.preferredActorLabel(
                        actorUid = msg.senderUid,
                        actorName = msg.senderName,
                        actorHandle = msg.senderHandle
                    )
                    NotificationHelper.showMessageNotification(
                        context = applicationContext,
                        peerUid = msg.senderUid,
                        senderName = label,
                        messageText = msg.text
                    )
                    CallRingtoneManager.playMessageChime(applicationContext)
                    FlashAlertManager.triggerMessageFlashBurst(applicationContext)
                }
            }

            launch {
                client.notificationEvents.collect { notif ->
                    if (!seenNotificationIds.add(notif.id)) return@collect
                    if (AppPresenceTracker.isForeground.value) return@collect

                    if (notif.type == "follow" || notif.type == "follow_back") {
                        NotificationHelper.showFollowNotification(
                            context = applicationContext,
                            actorUid = notif.actorUid,
                            actorName = notif.actorName,
                            actorHandle = notif.actorHandle,
                            isFollowBack = notif.type == "follow_back"
                        )
                    } else {
                        NotificationHelper.showSocialActivityNotification(
                            context = applicationContext,
                            notifId = notif.id,
                            type = notif.type,
                            actorUid = notif.actorUid,
                            actorName = notif.actorName,
                            actorHandle = notif.actorHandle,
                            rawTitle = notif.title,
                            rawBody = notif.body
                        )
                    }
                }
            }
        }
    }

    private fun stopSocket() {
        listenersJob?.cancel()
        listenersJob = null
        socketClient?.stop()
        socketClient = null
    }

    private fun stopForegroundSafely() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (_: Throwable) {
        }
    }

    private fun ensureSyncChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_REALTIME_SYNC)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_REALTIME_SYNC,
            "Real-Time Calls & Messages",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Keeps X Flox incoming call and instant message alerts connected"
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildSyncNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_ID_SYNC,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_REALTIME_SYNC)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("X Flox Connected")
            .setContentText("Ready for instant calls & messages")
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setContentIntent(pendingIntent)
            .build()
    }

    override fun onDestroy() {
        stopSocket()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_REALTIME_SYNC = "xflox_realtime_sync"
        const val NOTIFICATION_ID_SYNC = 7109
        const val ACTION_START = "com.arshfaris.xflox.service.REALTIME_SOCKET_START"
        const val ACTION_STOP = "com.arshfaris.xflox.service.REALTIME_SOCKET_STOP"
        const val EXTRA_USER_ID = "xflox_realtime_user_id"
        const val EXTRA_ACCESS_TOKEN = "xflox_realtime_access_token"

        fun start(context: Context, userId: String = "", accessToken: String = "") {
            if (!AppConfig.isCustomServerConfigured()) return
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, RealtimeSocketForegroundService::class.java).apply {
                action = ACTION_START
                if (userId.isNotBlank()) putExtra(EXTRA_USER_ID, userId)
                if (accessToken.isNotBlank()) putExtra(EXTRA_ACCESS_TOKEN, accessToken)
            }
            try {
                ContextCompat.startForegroundService(appCtx, intent)
            } catch (_: Throwable) {
            }
        }

        fun stop(context: Context) {
            val appCtx = context.applicationContext
            try {
                appCtx.stopService(Intent(appCtx, RealtimeSocketForegroundService::class.java))
            } catch (_: Throwable) {
            }
        }
    }
}
