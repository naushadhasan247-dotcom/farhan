package com.arshfaris.xflox.data

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Tracks foreground/background app lifecycle via ProcessLifecycleOwner and
 * immediately pushes profiles.is_online / profiles.last_seen to Supabase.
 */
object AppPresenceTracker : DefaultLifecycleObserver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val registered = AtomicBoolean(false)

    private val _isForeground = MutableStateFlow(false)
    val isForeground: StateFlow<Boolean> = _isForeground.asStateFlow()

    @Volatile
    private var activeUid: String = ""

    @Volatile
    private var presenceUpdater: (suspend (uid: String, isOnline: Boolean) -> Unit)? = null

    @Volatile
    private var ghostModeEnabled: Boolean = false

    fun register() {
        if (registered.compareAndSet(false, true)) {
            runCatching {
                ProcessLifecycleOwner.get().lifecycle.addObserver(this)
            }
        }
    }

    fun setGhostMode(enabled: Boolean) {
        ghostModeEnabled = enabled
        val uid = activeUid
        if (uid.isNotBlank()) {
            if (enabled) {
                pushPresence(uid, false)
            } else if (_isForeground.value) {
                pushPresence(uid, true)
            }
        }
    }

    fun bind(
        uid: String,
        updater: suspend (uid: String, isOnline: Boolean) -> Unit
    ) {
        register()
        activeUid = uid.trim()
        presenceUpdater = updater
        if (activeUid.isNotBlank() && _isForeground.value && !ghostModeEnabled) {
            pushPresence(activeUid, true)
        } else if (activeUid.isNotBlank() && ghostModeEnabled) {
            pushPresence(activeUid, false)
        }
    }

    fun unbindAndGoOffline() {
        val uid = activeUid
        if (uid.isNotBlank()) {
            pushPresence(uid, false)
        }
        activeUid = ""
        ghostModeEnabled = false
    }

    fun forceOfflineNow() {
        _isForeground.value = false
        val uid = activeUid
        if (uid.isNotBlank()) {
            pushPresence(uid, false)
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        _isForeground.value = true
        val uid = activeUid
        if (uid.isNotBlank() && !ghostModeEnabled) {
            pushPresence(uid, true)
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        _isForeground.value = false
        val uid = activeUid
        if (uid.isNotBlank()) {
            pushPresence(uid, false)
        }
    }

    private fun pushPresence(uid: String, online: Boolean) {
        val updater = presenceUpdater ?: return
        val effectiveOnline = online && !ghostModeEnabled
        scope.launch {
            runCatching { updater(uid, effectiveOnline) }
        }
    }
}
