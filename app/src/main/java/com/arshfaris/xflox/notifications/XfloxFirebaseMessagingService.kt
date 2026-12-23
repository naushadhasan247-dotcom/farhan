package com.arshfaris.xflox.notifications

import com.arshfaris.xflox.config.AppConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles high-priority FCM data payloads for incoming calls, instant messages,
 * and missed call alerts even when the app is backgrounded or swiped away.
 */
class XfloxFirebaseMessagingService : FirebaseMessagingService() {

    @Deprecated("Overrides legacy FCM registration token callback for backend fcmToken compatibility")
    @Suppress("DEPRECATION")
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.isBlank()) return
        try {
            val uid = Firebase.auth.currentUser?.uid ?: return
            val db = FirebaseDatabase.getInstance(AppConfig.realtimeDatabaseUrl(applicationContext))
            db.getReference("users").child(uid).updateChildren(
                mapOf(
                    "fcmToken" to token,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
        } catch (_: Throwable) {
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        when (data["type"]?.lowercase()) {
            "call" -> {
                val callId = data["callId"].orEmpty()
                if (callId.isBlank()) return
                val callerUid = data["callerUid"].orEmpty()
                val calleeUid = data["calleeUid"].orEmpty()
                val callerName = data["callerName"].orEmpty().ifBlank { "X Flox Caller" }
                val callerPhoto = data["callerPhotoUrl"].orEmpty()
                val isVideo = data["isVideo"]?.equals("true", ignoreCase = true) == true
                IncomingCallForegroundService.startIncoming(
                    context = applicationContext,
                    callId = callId,
                    callerUid = callerUid,
                    calleeUid = calleeUid,
                    callerName = callerName,
                    callerPhotoUrl = callerPhoto,
                    isVideo = isVideo
                )
            }
            "message" -> {
                val peerUid = data["senderUid"].orEmpty()
                val senderName = data["senderName"].orEmpty()
                    .ifBlank { message.notification?.title.orEmpty() }
                    .ifBlank { "X Flox" }
                val text = data["text"].orEmpty()
                    .ifBlank { message.notification?.body.orEmpty() }
                NotificationHelper.showMessageNotification(
                    context = applicationContext,
                    peerUid = peerUid,
                    senderName = senderName,
                    messageText = text
                )
                CallRingtoneManager.playMessageChime(applicationContext)
                FlashAlertManager.triggerMessageFlashBurst(applicationContext)
            }
            "missed_call" -> {
                val callId = data["callId"].orEmpty().ifBlank { System.currentTimeMillis().toString() }
                val callerUid = data["callerUid"].orEmpty()
                val callerName = data["callerName"].orEmpty().ifBlank { "X Flox" }
                val isVideo = data["isVideo"]?.equals("true", ignoreCase = true) == true
                IncomingCallForegroundService.stop(applicationContext)
                NotificationHelper.showMissedCallNotification(
                    context = applicationContext,
                    callId = callId,
                    callerUid = callerUid,
                    callerName = callerName,
                    isVideo = isVideo
                )
            }
            else -> {
                val title = message.notification?.title ?: data["title"] ?: return
                val body = message.notification?.body ?: data["body"].orEmpty()
                NotificationHelper.showMessageNotification(
                    context = applicationContext,
                    peerUid = data["senderUid"].orEmpty(),
                    senderName = title,
                    messageText = body
                )
                CallRingtoneManager.playMessageChime(applicationContext)
                FlashAlertManager.triggerMessageFlashBurst(applicationContext)
            }
        }
    }
}
