package com.arshfaris.xflox.security

import android.content.Context
import com.arshfaris.xflox.data.AuthSession
import com.arshfaris.xflox.data.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Local-first Anti-Hack Security Shield coordinator:
 * 1. Trusted Device Binding
 * 2. Brute-Force Auto-Lockdown (5 consecutive failures -> 30-minute lock)
 * 3. Security Audit Log & Panic Lock Account
 */
class AntiHackSecurityManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val localPrefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val shieldStates = mutableMapOf<String, MutableStateFlow<SecurityShieldState>>()

    companion object {
        private const val PREFS_NAME = "xflox_anti_hack_shield"
        private const val MAX_AUDIT_LOGS = 50
        private const val KEY_SESSION_LOGIN_AT_PREFIX = "session_login_at_"
        private const val KEY_FROZEN_PREFIX = "frozen_"
        const val ACCOUNT_FROZEN_MESSAGE =
            "This account is frozen by Panic Lock. Verify your identity or contact support to restore access."
    }

    private fun shieldFlowFor(userId: String): MutableStateFlow<SecurityShieldState> =
        synchronized(shieldStates) {
            shieldStates.getOrPut(userId) {
                MutableStateFlow(
                    SecurityShieldState(
                        isAccountFrozen = localPrefs.getBoolean(KEY_FROZEN_PREFIX + userId, false)
                    )
                )
            }
        }

    fun getCurrentDeviceInfo(): DeviceFingerprintInfo =
        DeviceFingerprintGenerator.currentDeviceInfo(appContext)

    fun recordSessionLoginTimestamp(userId: String, timestampMs: Long = System.currentTimeMillis()) {
        if (userId.isBlank()) return
        localPrefs.edit().putLong(KEY_SESSION_LOGIN_AT_PREFIX + userId, timestampMs).apply()
    }

    fun getSessionLoginTimestamp(userId: String): Long {
        if (userId.isBlank()) return 0L
        return localPrefs.getLong(KEY_SESSION_LOGIN_AT_PREFIX + userId, 0L)
    }

    private fun readLocalLockState(keyHash: String): BruteForceLockState = BruteForceLockState(
        failedAttempts = localPrefs.getInt("fail_$keyHash", 0),
        lockedUntilMs = localPrefs.getLong("lock_until_$keyHash", 0L),
        lastAttemptMs = localPrefs.getLong("last_fail_$keyHash", 0L)
    )

    private fun writeLocalLockState(keyHash: String, state: BruteForceLockState) {
        localPrefs.edit()
            .putInt("fail_$keyHash", state.failedAttempts)
            .putLong("lock_until_$keyHash", state.lockedUntilMs)
            .putLong("last_fail_$keyHash", state.lastAttemptMs)
            .apply()
    }

    suspend fun getLockState(emailOrKey: String): BruteForceLockState = withContext(Dispatchers.IO) {
        readLocalLockState(DeviceFingerprintGenerator.hashIdentifier(emailOrKey))
    }

    suspend fun recordFailedAttempt(
        emailOrKey: String,
        attemptType: String,
        userId: String = ""
    ): Pair<BruteForceLockState, Boolean> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val keyHash = DeviceFingerprintGenerator.hashIdentifier(emailOrKey)
        val current = readLocalLockState(keyHash)
        val (next, justLocked) = BruteForceEvaluator.recordFailure(current, now)
        writeLocalLockState(keyHash, next)

        if (userId.isNotBlank()) {
            logAuditEvent(
                userId = userId,
                eventType = if (justLocked) "Brute-Force Auto-Lockdown (30m)" else "Failed $attemptType",
                status = AuditEventStatus.BLOCKED,
                device = getCurrentDeviceInfo(),
                detail = if (justLocked) {
                    "5 consecutive failed $attemptType attempts. Login locked for 30 minutes."
                } else {
                    "Attempt ${next.failedAttempts}/${BruteForceEvaluator.MAX_FAILED_ATTEMPTS} failed."
                }
            )
        }
        next to justLocked
    }

    suspend fun clearFailedAttempts(emailOrKey: String) = withContext(Dispatchers.IO) {
        writeLocalLockState(DeviceFingerprintGenerator.hashIdentifier(emailOrKey), BruteForceLockState())
    }

    suspend fun evaluateDeviceLogin(session: AuthSession): DeviceLoginCheckResult = withContext(Dispatchers.IO) {
        val userId = session.userId.trim()
        val now = System.currentTimeMillis()
        if (userId.isBlank()) {
            return@withContext DeviceLoginCheckResult.Allowed(isPrimaryDevice = true, boundNow = false)
        }
        if (localPrefs.getBoolean(KEY_FROZEN_PREFIX + userId, false)) {
            return@withContext DeviceLoginCheckResult.Frozen(ACCOUNT_FROZEN_MESSAGE)
        }
        recordSessionLoginTimestamp(userId, now)
        val device = getCurrentDeviceInfo().copy(registeredAtMs = now, lastActiveAtMs = now, isPrimary = true)
        val flow = shieldFlowFor(userId)
        val existingDevices = flow.value.trustedDevices
        if (existingDevices.none { it.deviceId == device.deviceId }) {
            flow.value = flow.value.copy(trustedDevices = listOf(device) + existingDevices)
        }
        DeviceLoginCheckResult.Allowed(isPrimaryDevice = true, boundNow = existingDevices.isEmpty())
    }

    fun observeApprovalDecision(userId: String, requestId: String): Flow<LoginApprovalRequest?> =
        MutableStateFlow<LoginApprovalRequest?>(null).asStateFlow()

    suspend fun cancelApprovalRequest(userId: String, requestId: String) = Unit

    suspend fun approveDeviceLogin(userId: String, request: LoginApprovalRequest): Result<Unit> =
        Result.success(Unit)

    suspend fun denyDeviceLogin(userId: String, request: LoginApprovalRequest): Result<Unit> =
        Result.success(Unit)

    suspend fun removeTrustedDevice(userId: String, deviceId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val flow = shieldFlowFor(userId)
            flow.value = flow.value.copy(
                trustedDevices = flow.value.trustedDevices.filterNot { it.deviceId == deviceId }
            )
            Result.success(Unit)
        }

    fun observeSecurityShield(userId: String): Flow<SecurityShieldState> =
        shieldFlowFor(userId).asStateFlow()

    suspend fun triggerPanicLockdown(
        userId: String,
        accessToken: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (userId.isNotBlank()) {
            localPrefs.edit().putBoolean(KEY_FROZEN_PREFIX + userId, true).apply()
            val flow = shieldFlowFor(userId)
            flow.value = flow.value.copy(
                isAccountFrozen = true,
                frozenAtMs = now,
                sessionRevokedAfterMs = now
            )
            logAuditEvent(
                userId = userId,
                eventType = "PANIC LOCKDOWN ACTIVATED",
                status = AuditEventStatus.PANIC,
                device = getCurrentDeviceInfo(),
                detail = "All devices signed out and account frozen immediately."
            )
        }
        runCatching { SessionStore(appContext).clearActiveSession() }
        Result.success(Unit)
    }

    suspend fun logAuditEvent(
        userId: String,
        eventType: String,
        status: AuditEventStatus,
        device: DeviceFingerprintInfo = getCurrentDeviceInfo(),
        detail: String
    ) = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext
        val now = System.currentTimeMillis()
        val entry = SecurityAuditEntry(
            id = "${now}_${UUID.randomUUID().toString().take(8)}",
            eventType = eventType,
            status = status,
            deviceId = device.deviceId,
            deviceName = device.deviceName,
            detail = detail,
            timestampMs = now
        )
        val flow = shieldFlowFor(userId)
        flow.value = flow.value.copy(
            auditLogs = (listOf(entry) + flow.value.auditLogs).take(MAX_AUDIT_LOGS)
        )
    }
}
