package com.arshfaris.xflox.data

import com.arshfaris.xflox.config.AppConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SupabaseSession(
    val userId: String,
    val email: String,
    val fullName: String,
    val username: String,
    val accessToken: String,
    val refreshToken: String = "",
    val avatarUrl: String = "",
    val emailConfirmed: Boolean = true,
    val expiresAtEpochSec: Long = 0L,
    val provider: String = "email"
) {
    fun isExpiredOrNearExpiry(nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        expiresAtEpochSec > 0L && nowEpochSec >= (expiresAtEpochSec - 90L)
}

sealed interface SignUpChallenge {
    val email: String
    val message: String

    data class SupabaseSignedIn(
        val session: SupabaseSession,
        override val email: String = session.email,
        override val message: String = "Account created and signed in!"
    ) : SignUpChallenge

    data class SupabaseOtp(
        override val email: String,
        override val message: String
    ) : SignUpChallenge

    data class FirebaseEmailLink(
        override val email: String,
        override val message: String
    ) : SignUpChallenge
}

sealed interface AuthLoginOutcome {
    data class Supabase(val session: SupabaseSession) : AuthLoginOutcome
    data class FirebaseVerified(val user: FirebaseUser) : AuthLoginOutcome
}

sealed interface PasswordResetChallenge {
    val email: String
    val message: String

    data class SupabaseOtp(
        override val email: String,
        override val message: String
    ) : PasswordResetChallenge

    data class FirebaseLinkSent(
        override val email: String,
        override val message: String
    ) : PasswordResetChallenge
}

class EmailVerificationPendingException(
    val email: String,
    message: String = "Please verify your email link in Gmail before entering X Flox."
) : IllegalStateException(message)

class SupabaseAuthService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private val EMAIL_REGEX = Regex(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        )
        private val BLOCKED_FAKE_DOMAINS = setOf(
            "example.com",
            "test.com",
            "fake.com",
            "abc.com",
            "xyz.com",
            "temp.com",
            "tempmail.com",
            "mailinator.com",
            "yopmail.com",
            "10minutemail.com",
            "guerrillamail.com",
            "invalid.com"
        )

        fun validateRealEmail(rawEmail: String): String {
            val clean = rawEmail.trim().lowercase()
            require(clean.isNotBlank()) { "Please enter your email address." }
            require(EMAIL_REGEX.matches(clean)) { "Enter a valid Gmail or real email address." }
            val domain = clean.substringAfter("@")
            require(domain !in BLOCKED_FAKE_DOMAINS && !domain.endsWith(".local")) {
                "Temporary or fake email domains are not allowed. Use your real Gmail address."
            }
            val localPart = clean.substringBefore("@")
            require(localPart.length >= 2) { "Enter your full real email address." }
            return clean
        }
    }

    suspend fun signUpWithEmail(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): Result<SignUpChallenge> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = validateRealEmail(email)
            val cleanName = fullName.trim()
            val cleanUsername = username.trim().removePrefix("@")

            require(cleanName.isNotBlank()) { "Full name is required" }
            require(cleanUsername.length >= 3) { "Username must be at least 3 characters" }
            require(password.length >= 6) { "Password must be at least 6 characters" }

            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "Supabase Auth is not configured yet. Add SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets."
                    )
                )
            }

            val bodyJson = JSONObject().apply {
                put("email", cleanEmail)
                put("password", password)
                put("data", JSONObject().apply {
                    put("full_name", cleanName)
                    put("username", cleanUsername)
                })
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Sign up failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                val parsedJson = runCatching { JSONObject(raw) }.getOrNull()
                val directAccessToken = parsedJson?.optString("access_token").orEmpty()
                if (directAccessToken.isNotBlank()) {
                    val session = parseSession(raw, cleanEmail, fallbackProvider = "email")
                    return@withContext Result.success(
                        SignUpChallenge.SupabaseSignedIn(session = session)
                    )
                }
                return@withContext Result.success(
                    SignUpChallenge.SupabaseOtp(
                        email = cleanEmail,
                        message = "Verification link & OTP sent to $cleanEmail"
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyEmailOtp(
        email: String,
        token: String,
        type: String = "signup"
    ): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException("Please tap the verification link sent to your email inbox.")
                )
            }
            val cleanEmail = validateRealEmail(email)
            val cleanToken = token.trim()
            require(cleanToken.isNotBlank()) { "Enter the OTP code sent to your email" }

            val bodyJson = JSONObject().apply {
                put("type", type)
                put("email", cleanEmail)
                put("token", cleanToken)
            }

            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/verify")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "OTP verification failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                Result.success(parseSession(raw, cleanEmail))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkFirebaseEmailVerified(): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val user = Firebase.auth.currentUser
                ?: return@withContext Result.failure(
                    IllegalStateException("No pending signup session found. Please create account or log in again.")
                )
            user.reload().await()
            val refreshed = Firebase.auth.currentUser
            if (refreshed != null && refreshed.isEmailVerified) {
                Result.success(refreshed)
            } else {
                Result.failure(
                    IllegalStateException(
                        "Email is not verified yet. Open Gmail, click the verification link sent to ${user.email}, then tap Check Again."
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendFirebaseVerificationEmail(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val user = Firebase.auth.currentUser
                ?: return@withContext Result.failure(IllegalStateException("No active account to verify."))
            user.sendEmailVerification().await()
            Result.success("Fresh verification link sent to ${user.email}.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithPassword(
        email: String,
        password: String
    ): Result<AuthLoginOutcome> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = validateRealEmail(email)
            require(password.isNotBlank()) { "Password is required" }

            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "Supabase Auth is not configured yet. Add SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets."
                    )
                )
            }

            val bodyJson = JSONObject().apply {
                put("email", cleanEmail)
                put("password", password)
            }

            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Login failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                return@withContext Result.success(AuthLoginOutcome.Supabase(parseSession(raw, cleanEmail)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<PasswordResetChallenge> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = validateRealEmail(email)

            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "Supabase Auth is not configured yet. Add SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets."
                    )
                )
            }

            val bodyJson = JSONObject().apply {
                put("email", cleanEmail)
            }

            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/recover")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Reset request failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                return@withContext Result.success(
                    PasswordResetChallenge.SupabaseOtp(
                        email = cleanEmail,
                        message = "Password reset link & OTP sent to $cleanEmail"
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPasswordWithOtp(
        email: String,
        otpToken: String,
        newPassword: String
    ): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException("Use the reset link sent to your Gmail inbox to set a new password.")
                )
            }
            require(newPassword.length >= 6) { "New password must be at least 6 characters" }

            val verified = verifyEmailOtp(email = email, token = otpToken, type = "recovery")
            val session = verified.getOrElse { return@withContext Result.failure(it) }

            val bodyJson = JSONObject().apply {
                put("password", newPassword)
            }

            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .put(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer ${session.accessToken}")
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Password update failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                Result.success(session)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext Result.failure(
                    IllegalStateException("Google authentication service is not configured yet.")
                )
            }
            require(idToken.isNotBlank()) { "Missing Google credential token." }

            val bodyJson = JSONObject().apply {
                put("provider", "google")
                put("id_token", idToken)
            }

            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=id_token")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Google sign-in failed (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                Result.success(parseSession(raw, fallbackEmail = "", fallbackProvider = "google"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshSession(refreshToken: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured() || refreshToken.isBlank()) {
                return@withContext Result.failure(IllegalStateException("Unable to refresh session."))
            }
            val bodyJson = JSONObject().apply {
                put("refresh_token", refreshToken)
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Session expired. Please sign in again.")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                Result.success(parseSession(raw, fallbackEmail = ""))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun checkSupabaseEmailVerified(session: SupabaseSession): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured() || session.accessToken.isBlank()) {
                return@withContext Result.failure(IllegalStateException("No active verification session."))
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/user")
                .get()
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer ${session.accessToken}")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Could not verify email status (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                val userObj = JSONObject(raw)
                val confirmedAt = userObj.optString("email_confirmed_at")
                    .ifBlank { userObj.optString("confirmed_at") }
                if (confirmedAt.isBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("Email is not verified yet. Open Gmail, tap the verification link or enter your OTP code.")
                    )
                }
                val meta = userObj.optJSONObject("user_metadata")
                val email = userObj.optString("email").ifBlank { session.email }
                Result.success(
                    session.copy(
                        userId = userObj.optString("id").ifBlank { session.userId },
                        email = email,
                        fullName = meta?.optString("full_name")?.takeIf { it.isNotBlank() } ?: session.fullName,
                        username = meta?.optString("username")?.takeIf { it.isNotBlank() } ?: session.username,
                        avatarUrl = meta?.optString("avatar_url")?.takeIf { it.isNotBlank() }
                            ?: meta?.optString("picture")?.takeIf { it.isNotBlank() }
                            ?: session.avatarUrl,
                        emailConfirmed = true
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resendSupabaseVerificationEmail(email: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured()) {
                return@withContext resendFirebaseVerificationEmail()
            }
            val cleanEmail = validateRealEmail(email)
            val bodyJson = JSONObject().apply {
                put("type", "signup")
                put("email", cleanEmail)
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/resend")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val msg = parseSupabaseError(raw, "Failed to resend verification email (${response.code})")
                    return@withContext Result.failure(IllegalStateException(msg))
                }
                Result.success("Fresh verification link & OTP sent to $cleanEmail.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut(accessToken: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured() || accessToken.isBlank()) {
                return@withContext Result.success(Unit)
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/logout")
                .post("".toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $accessToken")
                .build()

            client.newCall(request).execute().close()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncUserProfileToSupabase(
        session: SupabaseSession,
        bio: String = "",
        photoUrl: String = session.avatarUrl
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (!AppConfig.isSupabaseConfigured() || session.accessToken.isBlank()) {
                return@withContext Result.success(Unit)
            }
            val baseUrl = AppConfig.SUPABASE_URL.trimEnd('/')
            val cleanUsername = session.username.removePrefix("@").lowercase()
                .replace(Regex("[^a-z0-9._]"), "")
                .ifBlank { session.email.substringBefore("@").lowercase() }
            val bodyJson = JSONObject().apply {
                put("id", session.userId)
                put("email", session.email)
                put("full_name", session.fullName)
                put("username", cleanUsername)
                put("avatar_url", photoUrl)
                put("bio", bio)
                put("provider", session.provider)
                put("updated_at", System.currentTimeMillis())
            }
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/profiles")
                .post(bodyJson.toString().toRequestBody(jsonMediaType))
                .addHeader("apikey", AppConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer ${session.accessToken}")
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Profile sync skipped (${response.code})")
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseSession(
        raw: String,
        fallbackEmail: String,
        fallbackProvider: String = "email"
    ): SupabaseSession {
        val json = JSONObject(raw)
        val accessToken = json.optString("access_token")
        val refreshToken = json.optString("refresh_token")
        val expiresAt = json.optLong("expires_at", 0L).let { direct ->
            if (direct > 0L) direct
            else {
                val expiresIn = json.optLong("expires_in", 0L)
                if (expiresIn > 0L) (System.currentTimeMillis() / 1000L) + expiresIn else 0L
            }
        }
        val userObj = json.optJSONObject("user")
        val uid = userObj?.optString("id")?.takeIf { it.isNotBlank() }
            ?: "sb_${fallbackEmail.hashCode()}"
        val email = userObj?.optString("email")?.takeIf { it.isNotBlank() } ?: fallbackEmail
        val meta = userObj?.optJSONObject("user_metadata")
        val appMeta = userObj?.optJSONObject("app_metadata")
        val fullName = meta?.optString("full_name")?.takeIf { it.isNotBlank() }
            ?: meta?.optString("name")?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@")
        val username = meta?.optString("username")?.takeIf { it.isNotBlank() }
            ?: fullName.lowercase().replace(Regex("[^a-z0-9]"), "").take(14)
                .ifBlank { email.substringBefore("@") }
        val avatarUrl = meta?.optString("avatar_url")?.takeIf { it.isNotBlank() }
            ?: meta?.optString("picture")?.takeIf { it.isNotBlank() }.orEmpty()
        val emailConfirmed = userObj?.optString("email_confirmed_at")?.isNotBlank() == true ||
            userObj?.optString("confirmed_at")?.isNotBlank() == true ||
            fallbackProvider == "google"
        val provider = appMeta?.optString("provider")?.takeIf { it.isNotBlank() } ?: fallbackProvider
        return SupabaseSession(
            userId = uid,
            email = email,
            fullName = fullName,
            username = username,
            accessToken = accessToken,
            refreshToken = refreshToken,
            avatarUrl = avatarUrl,
            emailConfirmed = emailConfirmed,
            expiresAtEpochSec = expiresAt,
            provider = provider
        )
    }

    private fun parseSupabaseError(raw: String, fallback: String): String {
        return try {
            val json = JSONObject(raw)
            json.optString("msg").takeIf { it.isNotBlank() }
                ?: json.optString("error_description").takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
