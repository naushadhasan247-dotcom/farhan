package com.arshfaris.xflox.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.SupabaseSessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Restarts the persistent Socket.IO connection automatically after device reboot
 * or app update whenever a signed-in user session exists.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED &&
            action != ACTION_QUICKBOOT_POWERON
        ) {
            return
        }
        if (!AppConfig.isCustomServerConfigured()) return

        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val session = runCatching {
                    SupabaseSessionStore(appCtx).loadSession()
                }.getOrNull()
                if (session != null && session.userId.isNotBlank()) {
                    RealtimeSocketForegroundService.start(
                        context = appCtx,
                        userId = session.userId,
                        accessToken = session.accessToken
                    )
                }
            } finally {
                runCatching { pendingResult.finish() }
            }
        }
    }

    companion object {
        private const val ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
    }
}
