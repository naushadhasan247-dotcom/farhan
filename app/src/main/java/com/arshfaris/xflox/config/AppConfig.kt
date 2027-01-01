package com.arshfaris.xflox.config

import android.content.Context
import com.arshfaris.xflox.BuildConfig
import com.arshfaris.xflox.model.AdNetworkType

object AppConfig {
    const val FOUNDER_ADMIN_EMAIL: String = "arshfaris23@gmail.com"

    // Super-Admin access is restricted strictly and exclusively to arshfaris23@gmail.com
    val ADMIN_EMAILS: Set<String>
        get() = setOf(FOUNDER_ADMIN_EMAIL)

    fun isFounderAdminEmail(email: String?): Boolean =
        email?.trim()?.lowercase() == FOUNDER_ADMIN_EMAIL

    fun isAdminEmail(email: String?): Boolean =
        isFounderAdminEmail(email)

    // Primary & backup Gemini API keys for XAI Assistant & Help/Support (injected via Secrets / .env -> BuildConfig)
    val GEMINI_API_KEY: String
        get() = sanitizeGeminiKey(BuildConfig.GEMINI_API_KEY)

    val GEMINI_API_KEY_2: String
        get() = sanitizeGeminiKey(BuildConfig.GEMINI_API_KEY_2)

    val GEMINI_API_KEYS: List<String>
        get() = resolveGeminiApiKeys()

    fun sanitizeGeminiKey(raw: String): String =
        raw.replace("\r", "")
            .replace("\n", "")
            .trim()
            .trim('"', '\'')
            .trim()

    fun isValidGeminiKey(rawKey: String): Boolean {
        val clean = sanitizeGeminiKey(rawKey)
        if (clean.isBlank() ||
            clean.equals("null", ignoreCase = true) ||
            clean.equals("undefined", ignoreCase = true) ||
            clean.contains("DEFAULT_VALUE", ignoreCase = true) ||
            clean.contains("placeholder", ignoreCase = true) ||
            clean.contains("your-gemini-api-key", ignoreCase = true)
        ) {
            return false
        }
        return clean.length >= 20 && !clean.contains(' ')
    }

    fun resolveGeminiApiKeys(
        primaryKey: String = GEMINI_API_KEY,
        backupKey: String = GEMINI_API_KEY_2
    ): List<String> = listOf(sanitizeGeminiKey(primaryKey), sanitizeGeminiKey(backupKey))
        .filter { isValidGeminiKey(it) }
        .distinct()

    fun isGeminiConfigured(): Boolean = GEMINI_API_KEYS.isNotEmpty()

    // Cloudinary media storage configuration (sole media host; injected via Secrets / .env -> BuildConfig)
    val CLOUDINARY_CLOUD_NAME: String
        get() = BuildConfig.CLOUDINARY_CLOUD_NAME.trim()
    val CLOUDINARY_UPLOAD_PRESET: String
        get() = BuildConfig.CLOUDINARY_UPLOAD_PRESET.trim()
    val CLOUDINARY_API_KEY: String
        get() = BuildConfig.CLOUDINARY_API_KEY.trim()

    // Custom Self-Owned Backend Server URL (Render + Neon PostgreSQL + Brevo Email OTP)
    val CUSTOM_SERVER_URL: String
        get() = BuildConfig.CUSTOM_SERVER_URL.trim().trimEnd('/')

    // GitHub Releases Auto-Update repository slug (format: owner/repo, injected via Secrets / CI)
    const val DEFAULT_GITHUB_RELEASES_REPO: String = "naushadhasan247-dotcom/xflox-updates"
    val GITHUB_RELEASES_REPO: String
        get() = BuildConfig.GITHUB_RELEASES_REPO.trim()
            .ifBlank { DEFAULT_GITHUB_RELEASES_REPO }

    // Dynamic Google OAuth Web Client ID fetched from GET /api/config/public
    private const val PREFS_PUBLIC_CONFIG = "xflox_public_server_config"
    private const val KEY_GOOGLE_WEB_CLIENT_ID = "google_web_client_id"
    private const val KEY_GOOGLE_LOGIN_ENABLED = "google_login_enabled"
    private const val KEY_EMAIL_LOGIN_ENABLED = "email_login_enabled"

    @Volatile
    private var cachedGoogleWebClientId: String = ""

    @Volatile
    var isGoogleLoginEnabled: Boolean = true
        private set

    @Volatile
    var isEmailLoginEnabled: Boolean = true
        private set

    fun updatePublicAuthConfig(
        context: Context?,
        googleWebClientId: String,
        googleLoginEnabled: Boolean = true,
        emailLoginEnabled: Boolean = true
    ) {
        val cleanId = googleWebClientId.trim()
        cachedGoogleWebClientId = cleanId
        isGoogleLoginEnabled = googleLoginEnabled
        isEmailLoginEnabled = emailLoginEnabled
        context?.applicationContext?.getSharedPreferences(PREFS_PUBLIC_CONFIG, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(KEY_GOOGLE_WEB_CLIENT_ID, cleanId)
            ?.putBoolean(KEY_GOOGLE_LOGIN_ENABLED, googleLoginEnabled)
            ?.putBoolean(KEY_EMAIL_LOGIN_ENABLED, emailLoginEnabled)
            ?.apply()
    }

    fun googleWebClientId(context: Context): String {
        if (cachedGoogleWebClientId.isNotBlank()) return cachedGoogleWebClientId
        val stored = runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_PUBLIC_CONFIG, Context.MODE_PRIVATE)
                .getString(KEY_GOOGLE_WEB_CLIENT_ID, "")
                ?.trim()
                .orEmpty()
        }.getOrDefault("")
        if (stored.isNotBlank()) {
            cachedGoogleWebClientId = stored
            return stored
        }
        return ""
    }

    // Real-time Calling App IDs (injected via Secrets / .env -> BuildConfig)
    val AGORA_APP_ID: String
        get() = BuildConfig.AGORA_APP_ID.trim()
    val ZEGO_APP_ID: Long
        get() = BuildConfig.ZEGO_APP_ID.trim().toLongOrNull() ?: 0L
    val ZEGO_APP_SIGN: String
        get() = BuildConfig.ZEGO_APP_SIGN.trim()

    const val STRICT_STORE_ADMIN_EMAIL: String = "arshfaris23@gmail.com"

    fun isStrictStoreAdmin(email: String?): Boolean =
        email?.trim()?.equals(STRICT_STORE_ADMIN_EMAIL, ignoreCase = true) == true

    // Monetization Ad IDs (injected via Secrets / .env -> BuildConfig; disabled until real IDs are set)
    val ADMOB_APP_ID: String
        get() = BuildConfig.ADMOB_APP_ID.trim()
    val ADMOB_BANNER_ID: String
        get() = BuildConfig.ADMOB_BANNER_ID.trim()
    val ADMOB_INTERSTITIAL_ID: String
        get() = BuildConfig.ADMOB_INTERSTITIAL_ID.trim()
    val ADMOB_REWARDED_ID: String
        get() = BuildConfig.ADMOB_REWARDED_ID.trim()

    // Unity Ads configuration
    val UNITY_GAME_ID: String
        get() = BuildConfig.UNITY_GAME_ID.trim()
    const val UNITY_TEST_MODE: Boolean = false
    const val UNITY_BANNER_PLACEMENT: String = "Banner_Android"
    const val UNITY_INTERSTITIAL_PLACEMENT: String = "Interstitial_Android"
    const val UNITY_REWARDED_PLACEMENT: String = "Rewarded_Android"

    // Start.io configuration
    val STARTIO_APP_ID: String
        get() = BuildConfig.STARTIO_APP_ID.trim()
    const val STARTIO_TEST_ADS: Boolean = false

    private val CLOUDINARY_TOKEN_REGEX = Regex("^[a-zA-Z0-9_-]{3,64}$")
    private val AGORA_APP_ID_REGEX = Regex("^[0-9a-fA-F]{32}$")
    private val ADMOB_APP_ID_REGEX = Regex("^ca-app-pub-\\d{16}~\\d{10}$")
    private val ADMOB_AD_UNIT_REGEX = Regex("^ca-app-pub-\\d{16}/\\d{10}$")
    private val UNITY_GAME_ID_REGEX = Regex("^\\d{6,10}$")
    private val STARTIO_APP_ID_REGEX = Regex("^\\d{8,12}$")
    private val GITHUB_REPO_REGEX = Regex("^[A-Za-z0-9._-]+/[A-Za-z0-9._-]+$")

    private fun String.isConfiguredValue(vararg placeholders: String): Boolean {
        val clean = trim()
        if (clean.isBlank()) return false
        if (clean.endsWith("_DEFAULT_VALUE", ignoreCase = true)) return false
        return placeholders.none { clean.contains(it, ignoreCase = true) }
    }

    fun isCloudinaryConfigured(): Boolean =
        CLOUDINARY_CLOUD_NAME.isConfiguredValue("your-cloud-name", "placeholder") &&
            CLOUDINARY_UPLOAD_PRESET.isConfiguredValue("your-upload-preset", "placeholder") &&
            CLOUDINARY_TOKEN_REGEX.matches(CLOUDINARY_CLOUD_NAME) &&
            CLOUDINARY_TOKEN_REGEX.matches(CLOUDINARY_UPLOAD_PRESET)

    fun isCustomServerConfigured(): Boolean {
        val url = CUSTOM_SERVER_URL
        return url.isConfiguredValue("your-server", "placeholder") &&
            (url.startsWith("https://") || url.startsWith("http://")) &&
            !url.contains(' ')
    }

    fun isGitHubReleasesConfigured(repoOverride: String = GITHUB_RELEASES_REPO): Boolean {
        val candidate = repoOverride.trim()
        return candidate.isConfiguredValue("your-repo", "placeholder", "owner/repo") &&
            GITHUB_REPO_REGEX.matches(candidate)
    }

    fun isAgoraConfigured(): Boolean =
        AGORA_APP_ID.isConfiguredValue("your-agora-app-id", "placeholder") &&
            AGORA_APP_ID_REGEX.matches(AGORA_APP_ID)

    fun isZegoConfigured(): Boolean =
        ZEGO_APP_ID > 0L &&
            ZEGO_APP_SIGN.isConfiguredValue("your-zego-app-sign", "placeholder") &&
            ZEGO_APP_SIGN.length >= 32

    fun isAdMobAppIdConfigured(): Boolean =
        ADMOB_APP_ID.isConfiguredValue("your-admob-app-id", "placeholder", "3940256099942544") &&
            ADMOB_APP_ID_REGEX.matches(ADMOB_APP_ID)

    fun isAdMobConfigured(): Boolean =
        isAdMobAppIdConfigured() &&
            ADMOB_BANNER_ID.isConfiguredValue("your-admob-banner-id", "placeholder", "3940256099942544") &&
            ADMOB_AD_UNIT_REGEX.matches(ADMOB_BANNER_ID)

    fun isAdMobInterstitialConfigured(): Boolean =
        isAdMobAppIdConfigured() &&
            ADMOB_INTERSTITIAL_ID.isConfiguredValue("your-admob-interstitial-id", "placeholder", "3940256099942544") &&
            ADMOB_AD_UNIT_REGEX.matches(ADMOB_INTERSTITIAL_ID)

    fun isAdMobRewardedConfigured(): Boolean =
        isAdMobAppIdConfigured() &&
            ADMOB_REWARDED_ID.isConfiguredValue("your-admob-rewarded-id", "placeholder", "3940256099942544") &&
            ADMOB_AD_UNIT_REGEX.matches(ADMOB_REWARDED_ID)

    fun isUnityAdsConfigured(): Boolean =
        UNITY_GAME_ID.isConfiguredValue("your-unity-game-id", "placeholder", "14851") &&
            UNITY_GAME_ID_REGEX.matches(UNITY_GAME_ID)

    fun isStartIoConfigured(): Boolean =
        STARTIO_APP_ID.isConfiguredValue("your-startio-app-id", "placeholder", "200000000") &&
            STARTIO_APP_ID_REGEX.matches(STARTIO_APP_ID)

    fun isAdsConfiguredFor(network: AdNetworkType): Boolean = when (network) {
        AdNetworkType.ADMOB -> isAdMobConfigured() || isAdMobInterstitialConfigured() || isAdMobRewardedConfigured()
        AdNetworkType.UNITY -> isUnityAdsConfigured()
        AdNetworkType.STARTIO -> isStartIoConfigured()
    }

    fun isAnyAdConfigured(): Boolean =
        isAdMobConfigured() || isAdMobInterstitialConfigured() || isAdMobRewardedConfigured() ||
            isUnityAdsConfigured() || isStartIoConfigured()
}
