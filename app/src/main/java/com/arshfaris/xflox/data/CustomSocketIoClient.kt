package com.arshfaris.xflox.data

import android.util.Log
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.AppNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class CustomProfileCountsEvent(
    val userId: String,
    val username: String,
    val followersCount: Long,
    val followingCount: Long
)

data class CustomVerificationEvent(
    val userId: String,
    val username: String,
    val isVerified: Boolean
)

data class CustomSocketMessageEvent(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val senderHandle: String,
    val text: String
)

data class CustomOtpSocketEvent(
    val fullPhone: String,
    val otpCode: String
)

data class CustomSocketCallEvent(
    val callId: String,
    val channelName: String,
    val callerUid: String,
    val calleeUid: String,
    val callerName: String,
    val callerPhotoUrl: String,
    val isVideo: Boolean,
    val status: String
)

data class CustomPresenceEvent(
    val userId: String,
    val isOnline: Boolean,
    val lastSeen: Long,
    val handle: String = ""
)

/**
 * Lightweight Engine.IO v4 / Socket.IO v4 WebSocket client using OkHttp.
 * Connects to `${CUSTOM_SERVER_URL}/socket.io/?EIO=4&transport=websocket` when configured.
 */
class CustomSocketIoClient(
    private val apiClient: CustomBackendApiClient? = null,
    private val tokenProvider: () -> String = { "" }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val wsClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS) // WebSocket stays open
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _presenceEvents = MutableSharedFlow<CustomPresenceEvent>(extraBufferCapacity = 64)
    val presenceEvents: SharedFlow<CustomPresenceEvent> = _presenceEvents.asSharedFlow()

    private val _profileCountsEvents = MutableSharedFlow<CustomProfileCountsEvent>(extraBufferCapacity = 32)
    val profileCountsEvents: SharedFlow<CustomProfileCountsEvent> = _profileCountsEvents.asSharedFlow()

    private val _notificationEvents = MutableSharedFlow<AppNotification>(extraBufferCapacity = 32)
    val notificationEvents: SharedFlow<AppNotification> = _notificationEvents.asSharedFlow()

    private val _verificationEvents = MutableSharedFlow<CustomVerificationEvent>(extraBufferCapacity = 16)
    val verificationEvents: SharedFlow<CustomVerificationEvent> = _verificationEvents.asSharedFlow()

    private val _incomingMessageEvents = MutableSharedFlow<CustomSocketMessageEvent>(extraBufferCapacity = 32)
    val incomingMessageEvents: SharedFlow<CustomSocketMessageEvent> = _incomingMessageEvents.asSharedFlow()

    private val _otpEvents = MutableSharedFlow<CustomOtpSocketEvent>(extraBufferCapacity = 16)
    val otpEvents: SharedFlow<CustomOtpSocketEvent> = _otpEvents.asSharedFlow()

    private val _incomingCallEvents = MutableSharedFlow<CustomSocketCallEvent>(extraBufferCapacity = 16)
    val incomingCallEvents: SharedFlow<CustomSocketCallEvent> = _incomingCallEvents.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var stopped = false
    private var retryDelayMs = 2_000L
    @Volatile
    private var pendingOtpPhone: String = ""

    fun start(userId: String = "") {
        if (!AppConfig.isCustomServerConfigured()) return
        stopped = false
        connectInternal(userId)
    }

    fun subscribeOtp(fullPhone: String) {
        val clean = fullPhone.trim()
        if (clean.isBlank() || !AppConfig.isCustomServerConfigured()) return
        pendingOtpPhone = clean
        val activeWs = webSocket
        if (_isConnected.value && activeWs != null) {
            emitOtpSubscription(activeWs, clean)
        } else {
            stopped = false
            connectInternal("")
        }
    }

    private fun emitOtpSubscription(ws: WebSocket, identifier: String) {
        runCatching {
            val payloadObj = JSONObject()
                .put("identifier", identifier)
                .put("full_phone", identifier)
                .put("phone", identifier)
            if (identifier.contains("@")) {
                payloadObj.put("email", identifier.lowercase())
            }
            val joinPayload = JSONArray()
                .put("join")
                .put(payloadObj)
            ws.send("42$joinPayload")
            val subPayload = JSONArray()
                .put("subscribe_otp")
                .put(payloadObj)
            ws.send("42$subPayload")
        }
    }

    fun stop() {
        stopped = true
        pendingOtpPhone = ""
        reconnectJob?.cancel()
        reconnectJob = null
        webSocket?.close(1000, "Session closed")
        webSocket = null
        _isConnected.value = false
    }

    private fun buildSocketUrl(): String? {
        val raw = AppConfig.CUSTOM_SERVER_URL.trim().trimEnd('/')
        if (raw.isBlank()) return null
        val wsBase = when {
            raw.startsWith("https://", ignoreCase = true) -> "wss://${raw.substring(8)}"
            raw.startsWith("http://", ignoreCase = true) -> "ws://${raw.substring(7)}"
            else -> "wss://$raw"
        }
        return "$wsBase/socket.io/?EIO=4&transport=websocket"
    }

    private fun connectInternal(userId: String) {
        if (stopped) return
        val url = buildSocketUrl() ?: return
        webSocket?.cancel()

        val reqBuilder = Request.Builder().url(url)
        val token = tokenProvider().trim()
        if (token.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer $token")
        }

        webSocket = wsClient.newWebSocket(reqBuilder.build(), object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                retryDelayMs = 2_000L
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleEngineIoFrame(webSocket, text, userId)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _isConnected.value = false
                Log.d("CustomSocketIO", "Socket connection notice: ${t.message}")
                scheduleReconnect(userId)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _isConnected.value = false
                scheduleReconnect(userId)
            }
        })
    }

    private fun scheduleReconnect(userId: String) {
        if (stopped || !AppConfig.isCustomServerConfigured()) return
        if (reconnectJob?.isActive == true) return
        reconnectJob = scope.launch {
            val wait = retryDelayMs
            retryDelayMs = (retryDelayMs * 2L).coerceAtMost(30_000L)
            delay(wait)
            if (isActive && !stopped) {
                connectInternal(userId)
            }
        }
    }

    private fun handleEngineIoFrame(ws: WebSocket, frame: String, userId: String) {
        when {
            frame.startsWith("0") -> {
                // Engine.IO open -> connect Socket.IO default namespace "/" with JWT auth payload
                val token = tokenProvider().trim()
                val connectFrame = if (token.isNotBlank() || pendingOtpPhone.isNotBlank() || userId.isNotBlank()) {
                    val auth = JSONObject()
                    if (token.isNotBlank()) auth.put("token", token)
                    if (userId.isNotBlank()) auth.put("user_id", userId)
                    if (pendingOtpPhone.isNotBlank()) {
                        auth.put("full_phone", pendingOtpPhone)
                        auth.put("identifier", pendingOtpPhone)
                        if (pendingOtpPhone.contains("@")) {
                            auth.put("email", pendingOtpPhone.lowercase())
                        }
                    }
                    "40$auth"
                } else {
                    "40"
                }
                ws.send(connectFrame)
            }
            frame == "2" -> {
                // Engine.IO ping -> respond with pong
                ws.send("3")
            }
            frame.startsWith("40") -> {
                _isConnected.value = true
                if (userId.isNotBlank()) {
                    runCatching {
                        val joinPayload = JSONArray()
                            .put("join")
                            .put(JSONObject().put("user_id", userId))
                        ws.send("42$joinPayload")
                    }
                }
                val otpPhone = pendingOtpPhone
                if (otpPhone.isNotBlank()) {
                    emitOtpSubscription(ws, otpPhone)
                }
            }
            frame.startsWith("42") -> {
                val payload = frame.substring(2).trim()
                parseSocketIoEvent(payload)
            }
        }
    }

    private fun parseSocketIoEvent(rawArray: String) {
        runCatching {
            val arr = JSONArray(rawArray)
            if (arr.length() < 1) return
            val eventName = arr.optString(0).trim().lowercase()
            val data = arr.optJSONObject(1) ?: return
            when (eventName) {
                "otp_received" -> {
                    val identifier = data.optString("email")
                        .ifBlank { data.optString("identifier") }
                        .ifBlank { data.optString("full_phone") }
                        .ifBlank { data.optString("phone") }
                        .trim()
                    val code = data.optString("otp_code")
                        .ifBlank { data.optString("otp") }
                        .ifBlank { data.optString("code") }
                        .filter { it.isDigit() }
                    if (code.length == 6) {
                        _otpEvents.tryEmit(
                            CustomOtpSocketEvent(
                                fullPhone = identifier,
                                otpCode = code
                            )
                        )
                    }
                }
                "incoming_call", "call_invite", "call_ringing", "call_ended", "call_cancelled" -> {
                    val callId = data.optString("call_id").ifBlank { data.optString("callId") }.trim()
                    if (callId.isNotBlank()) {
                        val rawStatus = data.optString("status").trim().lowercase()
                        val resolvedStatus = rawStatus.ifBlank {
                            when (eventName) {
                                "call_ended", "call_cancelled" -> "ended"
                                else -> "ringing"
                            }
                        }
                        _incomingCallEvents.tryEmit(
                            CustomSocketCallEvent(
                                callId = callId,
                                channelName = data.optString("channel_name")
                                    .ifBlank { data.optString("channelName") }
                                    .ifBlank { callId },
                                callerUid = data.optString("caller_uid")
                                    .ifBlank { data.optString("caller_id") }
                                    .ifBlank { data.optString("callerUid") }
                                    .trim(),
                                calleeUid = data.optString("callee_uid")
                                    .ifBlank { data.optString("callee_id") }
                                    .ifBlank { data.optString("calleeUid") }
                                    .trim(),
                                callerName = data.optString("caller_name")
                                    .ifBlank { data.optString("callerName") }
                                    .ifBlank { "X Flox Caller" }
                                    .trim(),
                                callerPhotoUrl = data.optString("caller_photo_url")
                                    .ifBlank { data.optString("callerPhotoUrl") }
                                    .trim(),
                                isVideo = data.optBoolean("is_video", data.optBoolean("videoCall", false)),
                                status = resolvedStatus
                            )
                        )
                    }
                }
                "profile_counts_updated" -> {
                    val uid = data.optString("user_id").ifBlank { data.optString("id") }.trim()
                    val username = data.optString("username").trim().removePrefix("@")
                    val followers = data.optLong("followers_count", -1L)
                    val following = data.optLong("following_count", -1L)
                    if (uid.isNotBlank() || username.isNotBlank()) {
                        _profileCountsEvents.tryEmit(
                            CustomProfileCountsEvent(
                                userId = uid,
                                username = username,
                                followersCount = followers,
                                followingCount = following
                            )
                        )
                    }
                }
                "online_status" -> {
                    val uid = data.optString("user_id").trim()
                    if (uid.isNotBlank() && data.has("is_online")) {
                        _presenceEvents.tryEmit(
                            CustomPresenceEvent(
                                userId = uid,
                                isOnline = data.optBoolean("is_online", false),
                                lastSeen = parseServerTimeMillis(data.optString("last_seen"))
                            )
                        )
                    }
                }
                "new_notification", "notification" -> {
                    apiClient?.let { _notificationEvents.tryEmit(it.parseNotification(data)) }
                }
                "verification_updated", "blue_tick_unlocked" -> {
                    val uid = data.optString("user_id").ifBlank { data.optString("id") }.trim()
                    val username = data.optString("username").trim().removePrefix("@")
                    val verified = data.optBoolean("is_verified", true)
                    _verificationEvents.tryEmit(
                        CustomVerificationEvent(
                            userId = uid,
                            username = username,
                            isVerified = verified
                        )
                    )
                }
                "new_message", "chat_message" -> {
                    val senderId = data.optString("sender_id").ifBlank { data.optString("sender_uid") }.trim()
                    val msgId = data.optString("id").ifBlank { "${senderId}_${System.currentTimeMillis()}" }
                    if (senderId.isNotBlank()) {
                        _incomingMessageEvents.tryEmit(
                            CustomSocketMessageEvent(
                                id = msgId,
                                senderUid = senderId,
                                senderName = data.optString("sender_name").trim(),
                                senderHandle = data.optString("sender_username").trim().removePrefix("@"),
                                text = data.optString("text").ifBlank { data.optString("message") }.trim()
                            )
                        )
                    }
                }
            }
        }
    }
}
