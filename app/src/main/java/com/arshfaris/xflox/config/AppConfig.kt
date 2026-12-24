package com.arshfaris.xflox.config

import android.content.Context
import com.arshfaris.xflox.BuildConfig
import com.arshfaris.xflox.model.AdNetworkType

object AppConfig {
    // Admin Control Center owner email
    const val ADMIN_EMAIL: String = "arshfaris23@gmail.com"

    fun isAdminEmail(email: String?): Boolean =
        !email.isNullOrBlank() && email.trim().equals(ADMIN_EMAIL, ignoreCase = true)

    // Cloudinary configuration (injected via Secrets / .env -> BuildConfig)
    val CLOUDINARY_CLOUD_NAME: String
        get() = BuildConfig.CLOUDINARY_CLOUD_NAME.trim()
    val CLOUDINARY_UPLOAD_PRESET: String
        get() = BuildConfig.CLOUDINARY_UPLOAD_PRESET.trim()
    val CLOUDINARY_API_KEY: String
        get() = BuildConfig.CLOUDINARY_API_KEY.trim()

    // Supabase Storage fallback configuration (injected via Secrets / .env -> BuildConfig)
    val SUPABASE_URL: String
        get() = BuildConfig.SUPABASE_URL.trim()
    val SUPABASE_ANON_KEY: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()
    const val SUPABASE_MEDIA_BUCKET: String = "media"

    // GitHub Releases Auto-Update repository slug (format: owner/repo, injected via Secrets / CI)
    val GITHUB_RELEASES_REPO: String
        get() = BuildConfig.GITHUB_RELEASES_REPO.trim()

    // Google Web Client ID resolved safely from google-services.json resources when present
    val GOOGLE_WEB_CLIENT_ID: String = "default_web_client_id"

    private fun getStringResourceOrEmpty(context: Context, name: String): String = try {
        val resId = context.resources.getIdentifier(name, "string", context.packageName)
        if (resId != 0) context.getString(resId).trim() else ""
    } catch (_: Throwable) {
        ""
    }

    fun googleWebClientId(context: Context): String =
        getStringResourceOrEmpty(context, "default_web_client_id")

    fun realtimeDatabaseUrl(context: Context): String {
        val fromConfig = getStringResourceOrEmpty(context, "firebase_database_url")
        if (fromConfig.startsWith("https://")) return fromConfig
        val projectId = getStringResourceOrEmpty(context, "project_id")
        return if (projectId.isNotBlank()) {
            "https://$projectId-default-rtdb.firebaseio.com"
        } else {
            ""
        }
    }

    fun firebaseDatabase(context: Context): com.google.firebase.database.FirebaseDatabase {
        val url = realtimeDatabaseUrl(context.applicationContext)
        return if (url.startsWith("https://")) {
            com.google.firebase.database.FirebaseDatabase.getInstance(url)
        } else {
            com.google.firebase.database.FirebaseDatabase.getInstance()
        }
    }

    // Real-time Calling App ID (injected via Secrets / .env -> BuildConfig)
    val AGORA_APP_ID: String
        get() = BuildConfig.AGORA_APP_ID.trim()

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

    fun isSupabaseConfigured(): Boolean =
        SUPABASE_URL.isConfiguredValue("your-project-ref", "placeholder") &&
            SUPABASE_ANON_KEY.isConfiguredValue("your-supabase-anon-key", "placeholder") &&
            SUPABASE_URL.startsWith("https://") &&
            !SUPABASE_URL.contains(' ') &&
            SUPABASE_ANON_KEY.length >= 20 &&
            !SUPABASE_ANON_KEY.contains(' ')

    fun isGitHubReleasesConfigured(repoOverride: String = GITHUB_RELEASES_REPO): Boolean {
        val candidate = repoOverride.trim()
        return candidate.isConfiguredValue("your-repo", "placeholder", "owner/repo") &&
            GITHUB_REPO_REGEX.matches(candidate)
    }

    fun isAgoraConfigured(): Boolean =
        AGORA_APP_ID.isConfiguredValue("your-agora-app-id", "placeholder") &&
            AGORA_APP_ID_REGEX.matches(AGORA_APP_ID)

    fun isAdMobConfigured(): Boolean =
        ADMOB_APP_ID.isConfiguredValue("your-admob-app-id", "placeholder", "3940256099942544") &&
            ADMOB_BANNER_ID.isConfiguredValue("your-admob-banner-id", "placeholder", "3940256099942544") &&
            ADMOB_APP_ID_REGEX.matches(ADMOB_APP_ID) &&
            ADMOB_AD_UNIT_REGEX.matches(ADMOB_BANNER_ID)

    fun isUnityAdsConfigured(): Boolean =
        UNITY_GAME_ID.isConfiguredValue("your-unity-game-id", "placeholder", "14851") &&
            UNITY_GAME_ID_REGEX.matches(UNITY_GAME_ID)

    fun isStartIoConfigured(): Boolean =
        STARTIO_APP_ID.isConfiguredValue("your-startio-app-id", "placeholder", "200000000") &&
            STARTIO_APP_ID_REGEX.matches(STARTIO_APP_ID)

    fun isAdsConfiguredFor(network: AdNetworkType): Boolean = when (network) {
        AdNetworkType.ADMOB -> isAdMobConfigured()
        AdNetworkType.UNITY -> isUnityAdsConfigured()
        AdNetworkType.STARTIO -> isStartIoConfigured()
    }

    fun isAnyAdConfigured(): Boolean =
        isAdMobConfigured() || isUnityAdsConfigured() || isStartIoConfigured()
}
