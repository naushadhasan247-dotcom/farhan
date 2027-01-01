package com.arshfaris.xflox.data

import com.arshfaris.xflox.model.UserProfile

/**
 * Pure standalone session and authentication models backed by CUSTOM_SERVER_URL
 * (Render + Neon PostgreSQL + Brevo Email OTP).
 */
data class AuthSession(
    val userId: String,
    val email: String = "",
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = Long.MAX_VALUE,
    val displayName: String = "",
    val username: String = "",
    val xfxId: String = "",
    val avatarUrl: String = "",
    val faceVerificationUrl: String = "",
    val faceVerified: Boolean = false,
    val isVerified: Boolean = false,
    val requireAdForUsernameChange: Boolean = false,
    val lastSignInAtMs: Long = System.currentTimeMillis()
) {
    val isValid: Boolean
        get() = userId.isNotBlank() && (accessToken.isNotBlank() || email.isNotBlank())
}

sealed interface AuthStateEvent {
    data object Unauthenticated : AuthStateEvent
    data class Authenticated(val session: AuthSession) : AuthStateEvent
    data class NeedsOnboarding(val session: AuthSession) : AuthStateEvent
    data class NeedsFaceVerification(val session: AuthSession) : AuthStateEvent
}

data class ProfileOnboardingStatus(
    val isComplete: Boolean,
    val needsUsernameOrName: Boolean = false,
    val needsFaceVerification: Boolean = false,
    val profile: UserProfile? = null
)

sealed interface AuthLoginOutcome {
    data class Success(
        val session: AuthSession,
        val requiresFaceVerification: Boolean = false,
        val requiresOnboarding: Boolean = false
    ) : AuthLoginOutcome

    data class Failure(val message: String) : AuthLoginOutcome
}

sealed interface SignUpChallenge {
    data class EmailOtpSent(
        val email: String,
        val message: String,
        val otpCode: String? = null,
        val mode: String? = null
    ) : SignUpChallenge

    data class NeedsFaceVerification(
        val pendingSession: AuthSession,
        val email: String,
        val fullName: String,
        val username: String,
        val password: String
    ) : SignUpChallenge

    data class Completed(val session: AuthSession) : SignUpChallenge
    data class Failure(val message: String) : SignUpChallenge
}

sealed interface PasswordResetChallenge {
    data class OtpSent(
        val email: String,
        val message: String,
        val otpCode: String? = null
    ) : PasswordResetChallenge

    data class PasswordUpdated(val message: String) : PasswordResetChallenge
    data class Failure(val message: String) : PasswordResetChallenge
}

class EmailVerificationPendingException(
    val email: String,
    message: String = "Please verify your email address with the 6-digit OTP code."
) : Exception(message)

data class ActiveDeviceSession(
    val id: String = "",
    val deviceName: String = "Android Device",
    val deviceModel: String = "",
    val osVersion: String = "",
    val appVersion: String = "",
    val ipMasked: String = "",
    val lastActiveAt: Long = 0L,
    val isCurrent: Boolean = false
)

object AuthValidationUtils {
    const val ACCOUNT_SUSPENDED_MESSAGE: String =
        "This account has been suspended by X Flox moderation. Please contact support."

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    fun isValidEmail(raw: String): Boolean {
        val clean = raw.trim().lowercase()
        return clean.length in 5..254 && EMAIL_REGEX.matches(clean)
    }

    fun sanitizeUsername(raw: String): String =
        raw.trim()
            .removePrefix("@")
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), "")
            .take(24)

    fun validateUsername(raw: String): String? {
        val clean = raw.trim().removePrefix("@").lowercase()
        return when {
            clean.length < 3 -> "Username must be at least 3 characters."
            clean.length > 24 -> "Username must be 24 characters or fewer."
            !Regex("^[a-z0-9_]+$").matches(clean) ->
                "Username can only contain letters, numbers, and underscores."
            else -> null
        }
    }

    fun isValidPassword(raw: String): Boolean = raw.length >= 6

    fun mapAuthError(throwable: Throwable?): String {
        val raw = throwable?.message?.trim().orEmpty()
        if (raw.isBlank()) return "Authentication failed. Please try again."
        return when {
            raw.contains("suspend", ignoreCase = true) || raw.contains("banned", ignoreCase = true) ->
                ACCOUNT_SUSPENDED_MESSAGE
            raw.contains("unable to resolve host", ignoreCase = true) ||
                raw.contains("failed to connect", ignoreCase = true) ->
                "Cannot reach the X Flox server right now. Check your internet connection."
            raw.contains("timeout", ignoreCase = true) ->
                "The server took too long to respond. Please try again."
            else -> raw
        }
    }
}
