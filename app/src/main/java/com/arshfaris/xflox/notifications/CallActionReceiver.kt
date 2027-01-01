package com.arshfaris.xflox.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.CustomBackendApiClient
import com.arshfaris.xflox.data.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles Decline action tapped directly from the incoming call notification shade
 * or lock screen without forcing the app UI to open.
 */
class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != NotificationHelper.ACTION_DECLINE_CALL) return

        val callId = intent.getStringExtra(NotificationHelper.EXTRA_CALL_ID).orEmpty()
        IncomingCallForegroundService.stop(context)

        if (callId.isNotBlank() && AppConfig.isCustomServerConfigured()) {
            val pending = goAsync()
            val appCtx = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val token = runCatching {
                        SessionStore(appCtx).loadActiveSession()?.accessToken.orEmpty()
                    }.getOrDefault("")
                    runCatching {
                        CustomBackendApiClient { token }.updateCallStatus(callId, "declined")
                    }
                } finally {
                    runCatching { pending.finish() }
                }
            }
        }
    }
}
