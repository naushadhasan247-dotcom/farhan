package com.arshfaris.xflox.data

import com.arshfaris.xflox.config.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CountryDialOption(
    val name: String,
    val iso: String,
    val dialCode: String,
    val flag: String
)

data class MobileOtpDispatchResult(
    val fullPhone: String,
    val countryCode: String,
    val expiresInSeconds: Int,
    val message: String
)

data class MobileOtpPollResult(
    val fullPhone: String,
    val otpCode: String
)

data class EmailOtpDispatchResult(
    val email: String,
    val expiresInSeconds: Int,
    val message: String
)

data class CustomMobileAuthUser(
    val userId: String,
    val xfxId: String = "",
    val username: String,
    val fullName: String,
    val fullPhone: String,
    val email: String,
    val avatarUrl: String,
    val token: String,
    val isVerified: Boolean = false,
    val requireAdForUsernameChange: Boolean = false
)

/**
 * Pure standalone mobile-auth HTTP client wired strictly to BuildConfig.CUSTOM_SERVER_URL.
 * Zero Firebase or Supabase dependencies.
 */
class CustomServerAuthClient {

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private fun baseUrlOrError(): Result<String> {
        val base = AppConfig.CUSTOM_SERVER_URL.trim().trimEnd('/')
        if (!AppConfig.isCustomServerConfigured()) {
            return Result.failure(
                IllegalStateException("Mobile OTP server is not configured yet.")
            )
        }
        return Result.success(base)
    }

    fun normalizePhone(countryCode: String, rawPhone: String): Pair<String, String>? {
        val ccDigits = countryCode.filter { it.isDigit() }
        if (ccDigits.isEmpty() || ccDigits.length > 4) return null
        val cc = "+$ccDigits"
        var national = rawPhone.filter { it.isDigit() }
        if (national.length > 10 && national.startsWith("0")) {
            national = national.trimStart('0')
        }
        val fullDigits = "$ccDigits$national"
        if (national.length < 4 || fullDigits.length !in 7..15) return null
        return cc to "+$fullDigits"
    }

    suspend fun fetchCountries(): List<CountryDialOption> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrNull() ?: return@withContext GLOBAL_COUNTRIES
        runCatching {
            val req = Request.Builder()
                .url("$base/api/countries")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext GLOBAL_COUNTRIES
                val body = resp.body?.string().orEmpty()
                val arr = JSONObject(body).optJSONArray("countries") ?: return@withContext GLOBAL_COUNTRIES
                val parsed = buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        val dial = obj.optString("dial_code").trim()
                        if (name.isBlank() || dial.isBlank()) continue
                        add(
                            CountryDialOption(
                                name = name,
                                iso = obj.optString("iso").trim(),
                                dialCode = if (dial.startsWith("+")) dial else "+$dial",
                                flag = obj.optString("flag").trim()
                            )
                        )
                    }
                }
                if (parsed.isEmpty()) GLOBAL_COUNTRIES else parsed
            }
        }.getOrDefault(GLOBAL_COUNTRIES)
    }

    suspend fun sendMobileOtp(
        countryCode: String,
        phone: String
    ): Result<MobileOtpDispatchResult> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val normalized = normalizePhone(countryCode, phone)
            ?: return@withContext Result.failure(IllegalArgumentException("Enter a valid mobile number."))
        val (cc, fullPhone) = normalized
        runCatching {
            val payload = JSONObject()
                .put("country_code", cc)
                .put("phone", phone.filter { it.isDigit() })
                .put("full_phone", fullPhone)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/send-mobile-otp")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Could not send OTP right now."
                    throw IllegalStateException(errMsg)
                }
                MobileOtpDispatchResult(
                    fullPhone = json?.optString("full_phone")?.takeIf { it.isNotBlank() } ?: fullPhone,
                    countryCode = json?.optString("country_code")?.takeIf { it.isNotBlank() } ?: cc,
                    expiresInSeconds = json?.optInt("expires_in_seconds", 300) ?: 300,
                    message = json?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: "OTP generated for $fullPhone."
                )
            }
        }
    }

    suspend fun checkOtp(identifier: String): MobileOtpPollResult? = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrNull() ?: return@withContext null
        val cleanId = identifier.trim()
        if (cleanId.isBlank()) return@withContext null
        runCatching {
            val encoded = URLEncoder.encode(cleanId, "UTF-8")
            val req = Request.Builder()
                .url("$base/api/auth/check-otp/$encoded")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val json = JSONObject(resp.body?.string().orEmpty())
                val code = json.optString("otp_code")
                    .ifBlank { json.optString("otp") }
                    .ifBlank { json.optString("code") }
                    .filter { it.isDigit() }
                if (json.optBoolean("found", code.length == 6) && code.length == 6) {
                    MobileOtpPollResult(
                        fullPhone = json.optString("full_phone")
                            .ifBlank { json.optString("email") }
                            .ifBlank { json.optString("identifier") }
                            .ifBlank { cleanId },
                        otpCode = code
                    )
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    suspend fun checkMobileOtp(fullPhone: String): MobileOtpPollResult? = checkOtp(fullPhone)

    suspend fun sendEmailOtp(email: String): Result<EmailOtpDispatchResult> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        runCatching {
            val payload = JSONObject()
                .put("email", cleanEmail)
                .put("identifier", cleanEmail)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/send-email-otp")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Could not send email OTP right now."
                    throw IllegalStateException(errMsg)
                }
                EmailOtpDispatchResult(
                    email = json?.optString("email")?.takeIf { it.isNotBlank() } ?: cleanEmail,
                    expiresInSeconds = json?.optInt("expires_in_seconds", 300) ?: 300,
                    message = json?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: "6-digit OTP generated for $cleanEmail."
                )
            }
        }
    }

    suspend fun verifyEmailOtp(
        email: String,
        otp: String
    ): Result<CustomMobileAuthUser> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@")) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        val cleanOtp = otp.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            return@withContext Result.failure(IllegalArgumentException("Enter the 6-digit OTP code."))
        }
        runCatching {
            val payload = JSONObject()
                .put("email", cleanEmail)
                .put("identifier", cleanEmail)
                .put("otp", cleanOtp)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/verify-email-otp")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Invalid or expired OTP code."
                    throw IllegalStateException(errMsg)
                }
                parseAuthUser(raw = raw, fallbackEmail = cleanEmail)
            }
        }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<CustomMobileAuthUser> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val cleanToken = idToken.trim()
        if (cleanToken.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Google ID token missing."))
        }
        runCatching {
            val payload = JSONObject()
                .put("id_token", cleanToken)
                .put("idToken", cleanToken)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/google")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Google Sign-In failed on custom server."
                    throw IllegalStateException(errMsg)
                }
                parseAuthUser(raw = raw)
            }
        }
    }

    private fun parseAuthUser(raw: String, fallbackPhone: String = "", fallbackEmail: String = ""): CustomMobileAuthUser {
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: JSONObject()
        val token = json.optString("token")
            .ifBlank { json.optString("access_token") }
        val userObj = json.optJSONObject("user") ?: json
        val userId = userObj.optString("id")
            .ifBlank { userObj.optString("user_id") }
            .ifBlank { fallbackPhone.ifBlank { fallbackEmail } }
        val phoneVal = userObj.optString("full_phone")
            .ifBlank { userObj.optString("phone") }
            .ifBlank { fallbackPhone }
        return CustomMobileAuthUser(
            userId = userId,
            xfxId = userObj.optString("xfx_id").ifBlank { userObj.optString("xfxId") },
            username = userObj.optString("username").trim().removePrefix("@")
                .ifBlank { "user_${userId.takeLast(6)}" },
            fullName = userObj.optString("full_name").ifBlank { userObj.optString("display_name") },
            fullPhone = phoneVal,
            email = userObj.optString("email").ifBlank { fallbackEmail },
            avatarUrl = userObj.optString("avatar_url").ifBlank { userObj.optString("photo_url") },
            token = token,
            isVerified = userObj.optBoolean("is_verified", false),
            requireAdForUsernameChange = userObj.optBoolean("require_ad_for_username_change", false)
        )
    }

    suspend fun loginWithPassword(
        identifier: String,
        password: String,
        countryCode: String? = null,
        phoneDigits: String? = null
    ): Result<CustomMobileAuthUser> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        if (password.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter your password."))
        }
        val cleanId = identifier.trim()
        val normalizedPhone = if (!countryCode.isNullOrBlank() && !phoneDigits.isNullOrBlank()) {
            normalizePhone(countryCode, phoneDigits)
        } else null
        if (cleanId.isBlank() && normalizedPhone == null) {
            return@withContext Result.failure(IllegalArgumentException("Enter a valid mobile number or email."))
        }
        runCatching {
            val payloadJson = JSONObject().put("password", password)
            if (normalizedPhone != null) {
                val (cc, fullPhone) = normalizedPhone
                payloadJson
                    .put("country_code", cc)
                    .put("phone", phoneDigits!!.filter { it.isDigit() })
                    .put("full_phone", fullPhone)
                    .put("identifier", fullPhone)
            } else {
                payloadJson.put("identifier", cleanId)
                if (cleanId.contains("@") && !cleanId.startsWith("@")) {
                    payloadJson.put("email", cleanId.lowercase())
                } else if (cleanId.startsWith("+")) {
                    payloadJson.put("full_phone", cleanId)
                } else {
                    payloadJson.put("username", cleanId.removePrefix("@").lowercase())
                }
            }
            val req = Request.Builder()
                .url("$base/api/auth/login")
                .post(payloadJson.toString().toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Invalid credentials. Please check your details and try again."
                    throw IllegalStateException(errMsg)
                }
                parseAuthUser(
                    raw = raw,
                    fallbackPhone = normalizedPhone?.second.orEmpty(),
                    fallbackEmail = if (cleanId.contains("@") && !cleanId.startsWith("@")) cleanId.lowercase() else ""
                )
            }
        }
    }

    suspend fun registerAccount(
        fullName: String,
        username: String,
        password: String,
        countryCode: String? = null,
        phoneDigits: String? = null,
        email: String? = null
    ): Result<CustomMobileAuthUser> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val cleanName = fullName.trim()
        val cleanUsername = username.trim().removePrefix("@").lowercase()
        if (cleanName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter your full name."))
        }
        if (!Regex("^[a-z0-9_]{3,24}$").matches(cleanUsername)) {
            return@withContext Result.failure(IllegalArgumentException("Username must be 3-24 letters, numbers, or underscores."))
        }
        if (password.length < 6) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val normalizedPhone = if (!countryCode.isNullOrBlank() && !phoneDigits.isNullOrBlank()) {
            normalizePhone(countryCode, phoneDigits)
                ?: return@withContext Result.failure(IllegalArgumentException("Enter a valid mobile number."))
        } else null
        val cleanEmail = email?.trim()?.lowercase().orEmpty()
        if (normalizedPhone == null && cleanEmail.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a mobile number or email address."))
        }
        runCatching {
            val payloadJson = JSONObject()
                .put("full_name", cleanName)
                .put("username", cleanUsername)
                .put("password", password)
            if (normalizedPhone != null) {
                val (cc, fullPhone) = normalizedPhone
                payloadJson
                    .put("country_code", cc)
                    .put("phone", phoneDigits!!.filter { it.isDigit() })
                    .put("full_phone", fullPhone)
            }
            if (cleanEmail.isNotBlank()) {
                payloadJson.put("email", cleanEmail)
            }
            val req = Request.Builder()
                .url("$base/api/auth/register")
                .post(payloadJson.toString().toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Registration failed."
                    throw IllegalStateException(errMsg)
                }
                parseAuthUser(
                    raw = raw,
                    fallbackPhone = normalizedPhone?.second.orEmpty(),
                    fallbackEmail = cleanEmail
                )
            }
        }
    }

    suspend fun verifyMobileOtp(
        countryCode: String,
        phone: String,
        otp: String
    ): Result<CustomMobileAuthUser> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val normalized = normalizePhone(countryCode, phone)
            ?: return@withContext Result.failure(IllegalArgumentException("Enter a valid mobile number."))
        val cleanOtp = otp.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            return@withContext Result.failure(IllegalArgumentException("Enter the 6-digit OTP code."))
        }
        val (cc, fullPhone) = normalized
        runCatching {
            val payload = JSONObject()
                .put("country_code", cc)
                .put("phone", phone.filter { it.isDigit() })
                .put("full_phone", fullPhone)
                .put("otp", cleanOtp)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/verify-mobile-otp")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Invalid or expired OTP code."
                    throw IllegalStateException(errMsg)
                }
                parseAuthUser(raw = raw, fallbackPhone = fullPhone)
            }
        }
    }

    suspend fun resetPasswordUnified(
        countryCode: String? = null,
        phoneDigits: String? = null,
        email: String? = null,
        otp: String = "",
        newPassword: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        val base = baseUrlOrError().getOrElse { return@withContext Result.failure(it) }
        val normalizedPhone = if (!countryCode.isNullOrBlank() && !phoneDigits.isNullOrBlank()) {
            normalizePhone(countryCode, phoneDigits)
                ?: return@withContext Result.failure(IllegalArgumentException("Enter a valid mobile number."))
        } else null
        val cleanOtp = otp.filter { it.isDigit() }
        val cleanEmail = email?.trim()?.lowercase().orEmpty()
        if (normalizedPhone == null && cleanEmail.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter your registered mobile number or email."))
        }
        if (cleanOtp.length != 6) {
            return@withContext Result.failure(IllegalArgumentException("Enter the 6-digit OTP code."))
        }
        if (newPassword.length < 6) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        runCatching {
            val payload = JSONObject().apply {
                if (normalizedPhone != null) {
                    put("country_code", normalizedPhone.first)
                    put("phone", phoneDigits!!.filter { it.isDigit() })
                    put("full_phone", normalizedPhone.second)
                    put("otp", cleanOtp)
                    put("new_password", newPassword)
                }
                if (cleanEmail.isNotBlank()) {
                    put("email", cleanEmail)
                    if (newPassword.isNotBlank()) put("new_password", newPassword)
                    if (cleanOtp.isNotBlank()) put("otp", cleanOtp)
                }
            }.toString()
            val primaryReq = Request.Builder()
                .url("$base/api/auth/reset-password")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(primaryReq).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (resp.isSuccessful) {
                    return@runCatching json?.optString("message")?.takeIf { it.isNotBlank() }
                        ?: "Password updated successfully."
                }
                if (resp.code == 404 && normalizedPhone != null) {
                    val fallbackReq = Request.Builder()
                        .url("$base/api/auth/reset-password-mobile")
                        .post(payload.toRequestBody(jsonMediaType))
                        .build()
                    httpClient.newCall(fallbackReq).execute().use { fbResp ->
                        val fbRaw = fbResp.body?.string().orEmpty()
                        val fbJson = runCatching { JSONObject(fbRaw) }.getOrNull()
                        if (!fbResp.isSuccessful) {
                            val errMsg = fbJson?.optString("error")?.takeIf { it.isNotBlank() }
                                ?: "Password reset failed."
                            throw IllegalStateException(errMsg)
                        }
                        return@runCatching fbJson?.optString("message")?.takeIf { it.isNotBlank() }
                            ?: "Password updated successfully."
                    }
                }
                val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                    ?: "Password reset failed."
                throw IllegalStateException(errMsg)
            }
        }
    }

    suspend fun resetPasswordWithMobileOtp(
        countryCode: String,
        phone: String,
        otp: String,
        newPassword: String
    ): Result<String> = resetPasswordUnified(
        countryCode = countryCode,
        phoneDigits = phone,
        otp = otp,
        newPassword = newPassword
    )

    companion object {
        // India (+91) pinned first as the default country, followed by all world countries.
        val DEFAULT_COUNTRY = CountryDialOption("India", "IN", "+91", "🇮🇳")

        val GLOBAL_COUNTRIES: List<CountryDialOption> = listOf(
            DEFAULT_COUNTRY,
            CountryDialOption("United States", "US", "+1", "🇺🇸"),
            CountryDialOption("United Kingdom", "GB", "+44", "🇬🇧"),
            CountryDialOption("United Arab Emirates", "AE", "+971", "🇦🇪"),
            CountryDialOption("Saudi Arabia", "SA", "+966", "🇸🇦"),
            CountryDialOption("Pakistan", "PK", "+92", "🇵🇰"),
            CountryDialOption("Bangladesh", "BD", "+880", "🇧🇩"),
            CountryDialOption("Nepal", "NP", "+977", "🇳🇵"),
            CountryDialOption("Sri Lanka", "LK", "+94", "🇱🇰"),
            CountryDialOption("Afghanistan", "AF", "+93", "🇦🇫"),
            CountryDialOption("Albania", "AL", "+355", "🇦🇱"),
            CountryDialOption("Algeria", "DZ", "+213", "🇩🇿"),
            CountryDialOption("Andorra", "AD", "+376", "🇦🇩"),
            CountryDialOption("Angola", "AO", "+244", "🇦🇴"),
            CountryDialOption("Argentina", "AR", "+54", "🇦🇷"),
            CountryDialOption("Armenia", "AM", "+374", "🇦🇲"),
            CountryDialOption("Australia", "AU", "+61", "🇦🇺"),
            CountryDialOption("Austria", "AT", "+43", "🇦🇹"),
            CountryDialOption("Azerbaijan", "AZ", "+994", "🇦🇿"),
            CountryDialOption("Bahrain", "BH", "+973", "🇧🇭"),
            CountryDialOption("Belarus", "BY", "+375", "🇧🇾"),
            CountryDialOption("Belgium", "BE", "+32", "🇧🇪"),
            CountryDialOption("Bhutan", "BT", "+975", "🇧🇹"),
            CountryDialOption("Bolivia", "BO", "+591", "🇧🇴"),
            CountryDialOption("Bosnia and Herzegovina", "BA", "+387", "🇧🇦"),
            CountryDialOption("Botswana", "BW", "+267", "🇧🇼"),
            CountryDialOption("Brazil", "BR", "+55", "🇧🇷"),
            CountryDialOption("Brunei", "BN", "+673", "🇧🇳"),
            CountryDialOption("Bulgaria", "BG", "+359", "🇧🇬"),
            CountryDialOption("Cambodia", "KH", "+855", "🇰🇭"),
            CountryDialOption("Cameroon", "CM", "+237", "🇨🇲"),
            CountryDialOption("Canada", "CA", "+1", "🇨🇦"),
            CountryDialOption("Chile", "CL", "+56", "🇨🇱"),
            CountryDialOption("China", "CN", "+86", "🇨🇳"),
            CountryDialOption("Colombia", "CO", "+57", "🇨🇴"),
            CountryDialOption("Costa Rica", "CR", "+506", "🇨🇷"),
            CountryDialOption("Croatia", "HR", "+385", "🇭🇷"),
            CountryDialOption("Cuba", "CU", "+53", "🇨🇺"),
            CountryDialOption("Cyprus", "CY", "+357", "🇨🇾"),
            CountryDialOption("Czech Republic", "CZ", "+420", "🇨🇿"),
            CountryDialOption("Denmark", "DK", "+45", "🇩🇰"),
            CountryDialOption("Dominican Republic", "DO", "+1809", "🇩🇴"),
            CountryDialOption("Ecuador", "EC", "+593", "🇪🇨"),
            CountryDialOption("Egypt", "EG", "+20", "🇪🇬"),
            CountryDialOption("El Salvador", "SV", "+503", "🇸🇻"),
            CountryDialOption("Estonia", "EE", "+372", "🇪🇪"),
            CountryDialOption("Ethiopia", "ET", "+251", "🇪🇹"),
            CountryDialOption("Fiji", "FJ", "+679", "🇫🇯"),
            CountryDialOption("Finland", "FI", "+358", "🇫🇮"),
            CountryDialOption("France", "FR", "+33", "🇫🇷"),
            CountryDialOption("Georgia", "GE", "+995", "🇬🇪"),
            CountryDialOption("Germany", "DE", "+49", "🇩🇪"),
            CountryDialOption("Ghana", "GH", "+233", "🇬🇭"),
            CountryDialOption("Greece", "GR", "+30", "🇬🇷"),
            CountryDialOption("Guatemala", "GT", "+502", "🇬🇹"),
            CountryDialOption("Honduras", "HN", "+504", "🇭🇳"),
            CountryDialOption("Hong Kong", "HK", "+852", "🇭🇰"),
            CountryDialOption("Hungary", "HU", "+36", "🇭🇺"),
            CountryDialOption("Iceland", "IS", "+354", "🇮🇸"),
            CountryDialOption("Indonesia", "ID", "+62", "🇮🇩"),
            CountryDialOption("Iran", "IR", "+98", "🇮🇷"),
            CountryDialOption("Iraq", "IQ", "+964", "🇮🇶"),
            CountryDialOption("Ireland", "IE", "+353", "🇮🇪"),
            CountryDialOption("Israel", "IL", "+972", "🇮🇱"),
            CountryDialOption("Italy", "IT", "+39", "🇮🇹"),
            CountryDialOption("Jamaica", "JM", "+1876", "🇯🇲"),
            CountryDialOption("Japan", "JP", "+81", "🇯🇵"),
            CountryDialOption("Jordan", "JO", "+962", "🇯🇴"),
            CountryDialOption("Kazakhstan", "KZ", "+7", "🇰🇿"),
            CountryDialOption("Kenya", "KE", "+254", "🇰🇪"),
            CountryDialOption("Kuwait", "KW", "+965", "🇰🇼"),
            CountryDialOption("Kyrgyzstan", "KG", "+996", "🇰🇬"),
            CountryDialOption("Laos", "LA", "+856", "🇱🇦"),
            CountryDialOption("Latvia", "LV", "+371", "🇱🇻"),
            CountryDialOption("Lebanon", "LB", "+961", "🇱🇧"),
            CountryDialOption("Libya", "LY", "+218", "🇱🇾"),
            CountryDialOption("Lithuania", "LT", "+370", "🇱🇹"),
            CountryDialOption("Luxembourg", "LU", "+352", "🇱🇺"),
            CountryDialOption("Macau", "MO", "+853", "🇲🇴"),
            CountryDialOption("Malaysia", "MY", "+60", "🇲🇾"),
            CountryDialOption("Maldives", "MV", "+960", "🇲🇻"),
            CountryDialOption("Malta", "MT", "+356", "🇲🇹"),
            CountryDialOption("Mauritius", "MU", "+230", "🇲🇺"),
            CountryDialOption("Mexico", "MX", "+52", "🇲🇽"),
            CountryDialOption("Moldova", "MD", "+373", "🇲🇩"),
            CountryDialOption("Monaco", "MC", "+377", "🇲🇨"),
            CountryDialOption("Mongolia", "MN", "+976", "🇲🇳"),
            CountryDialOption("Montenegro", "ME", "+382", "🇲🇪"),
            CountryDialOption("Morocco", "MA", "+212", "🇲🇦"),
            CountryDialOption("Myanmar", "MM", "+95", "🇲🇲"),
            CountryDialOption("Namibia", "NA", "+264", "🇳🇦"),
            CountryDialOption("Netherlands", "NL", "+31", "🇳🇱"),
            CountryDialOption("New Zealand", "NZ", "+64", "🇳🇿"),
            CountryDialOption("Nigeria", "NG", "+234", "🇳🇬"),
            CountryDialOption("North Macedonia", "MK", "+389", "🇲🇰"),
            CountryDialOption("Norway", "NO", "+47", "🇳🇴"),
            CountryDialOption("Oman", "OM", "+968", "🇴🇲"),
            CountryDialOption("Palestine", "PS", "+970", "🇵🇸"),
            CountryDialOption("Panama", "PA", "+507", "🇵🇦"),
            CountryDialOption("Paraguay", "PY", "+595", "🇵🇾"),
            CountryDialOption("Peru", "PE", "+51", "🇵🇪"),
            CountryDialOption("Philippines", "PH", "+63", "🇵🇭"),
            CountryDialOption("Poland", "PL", "+48", "🇵🇱"),
            CountryDialOption("Portugal", "PT", "+351", "🇵🇹"),
            CountryDialOption("Qatar", "QA", "+974", "🇶🇦"),
            CountryDialOption("Romania", "RO", "+40", "🇷🇴"),
            CountryDialOption("Russia", "RU", "+7", "🇷🇺"),
            CountryDialOption("Rwanda", "RW", "+250", "🇷🇼"),
            CountryDialOption("Senegal", "SN", "+221", "🇸🇳"),
            CountryDialOption("Serbia", "RS", "+381", "🇷🇸"),
            CountryDialOption("Singapore", "SG", "+65", "🇸🇬"),
            CountryDialOption("Slovakia", "SK", "+421", "🇸🇰"),
            CountryDialOption("Slovenia", "SI", "+386", "🇸🇮"),
            CountryDialOption("Somalia", "SO", "+252", "🇸🇴"),
            CountryDialOption("South Africa", "ZA", "+27", "🇿🇦"),
            CountryDialOption("South Korea", "KR", "+82", "🇰🇷"),
            CountryDialOption("Spain", "ES", "+34", "🇪🇸"),
            CountryDialOption("Sudan", "SD", "+249", "🇸🇩"),
            CountryDialOption("Sweden", "SE", "+46", "🇸🇪"),
            CountryDialOption("Switzerland", "CH", "+41", "🇨🇭"),
            CountryDialOption("Syria", "SY", "+963", "🇸🇾"),
            CountryDialOption("Taiwan", "TW", "+886", "🇹🇼"),
            CountryDialOption("Tajikistan", "TJ", "+992", "🇹🇯"),
            CountryDialOption("Tanzania", "TZ", "+255", "🇹🇿"),
            CountryDialOption("Thailand", "TH", "+66", "🇹🇭"),
            CountryDialOption("Tunisia", "TN", "+216", "🇹🇳"),
            CountryDialOption("Turkey", "TR", "+90", "🇹🇷"),
            CountryDialOption("Turkmenistan", "TM", "+993", "🇹🇲"),
            CountryDialOption("Uganda", "UG", "+256", "🇺🇬"),
            CountryDialOption("Ukraine", "UA", "+380", "🇺🇦"),
            CountryDialOption("Uruguay", "UY", "+598", "🇺🇾"),
            CountryDialOption("Uzbekistan", "UZ", "+998", "🇺🇿"),
            CountryDialOption("Venezuela", "VE", "+58", "🇻🇪"),
            CountryDialOption("Vietnam", "VN", "+84", "🇻🇳"),
            CountryDialOption("Yemen", "YE", "+967", "🇾🇪"),
            CountryDialOption("Zambia", "ZM", "+260", "🇿🇲"),
            CountryDialOption("Zimbabwe", "ZW", "+263", "🇿🇼")
        )
    }
}
