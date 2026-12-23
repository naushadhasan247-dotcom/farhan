package com.arshfaris.xflox.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arshfaris.xflox.model.UserAppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.xfloxDataStore by preferencesDataStore(name = "xflox_user_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val HIDDEN_WORDS = stringSetPreferencesKey("hidden_words")
        val FAVORITES_UIDS = stringSetPreferencesKey("favorites_uids")
        val MUTED_UIDS = stringSetPreferencesKey("muted_uids")
        val SHOW_LIKE_SHARE_COUNTS = booleanPreferencesKey("show_like_share_counts")
        val DATA_SAVER = booleanPreferencesKey("data_saver_enabled")
        val ALLOW_DOWNLOADS = booleanPreferencesKey("allow_downloads")
        val HIGH_CONTRAST_CAPTIONS = booleanPreferencesKey("high_contrast_captions")
        val LANGUAGE_LABEL = stringPreferencesKey("language_label")
        val TEEN_SUPERVISION = booleanPreferencesKey("teen_supervision_enabled")
        val CONTENT_PREF = stringPreferencesKey("content_preference_mode")
        val ACCOUNT_TYPE = stringPreferencesKey("account_type")
        val REELS_VOICE_CONTROL = booleanPreferencesKey("reels_voice_control_enabled")
        val REELS_HAND_GESTURE = booleanPreferencesKey("reels_hand_gesture_enabled")
        val APP_THEME_ID = stringPreferencesKey("app_theme_id")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
        val WALLPAPER_BLUR_DP = floatPreferencesKey("wallpaper_blur_dp")
        val OWNER_CHAT_SHIELD_ENABLED = booleanPreferencesKey("owner_chat_shield_enabled")
        val OWNER_AUTO_LOCK_ON_TOUCH_NOTIF = booleanPreferencesKey("owner_auto_lock_on_touch_notif")
        val ANTI_PEEP_CAMERA_ENABLED = booleanPreferencesKey("anti_peep_camera_enabled")
        val ANTI_PEEP_TILT_ENABLED = booleanPreferencesKey("anti_peep_tilt_enabled")
        val ANTI_PEEP_AUTO_HIDE_ON_PAUSE = booleanPreferencesKey("anti_peep_auto_hide_on_pause")
        val DARKNESS_SCREEN_FLASH_ENABLED = booleanPreferencesKey("darkness_screen_flash_enabled")
        val SECRET_HEADER_TRIPLE_TAP_ENABLED = booleanPreferencesKey("secret_header_triple_tap_enabled")
        val TOUCHLESS_AIR_GESTURES_ENABLED = booleanPreferencesKey("touchless_air_gestures_enabled")
        val AIR_GESTURE_PALM_WAVE_ENABLED = booleanPreferencesKey("air_gesture_palm_wave_enabled")
        val AIR_GESTURE_CLOSED_FIST_ENABLED = booleanPreferencesKey("air_gesture_closed_fist_enabled")
        val AIR_GESTURE_THUMBS_UP_ENABLED = booleanPreferencesKey("air_gesture_thumbs_up_enabled")
        val CALL_VOICE_CHANGER_ENABLED = booleanPreferencesKey("call_voice_changer_enabled")
        val CALL_WATCH_TOGETHER_ENABLED = booleanPreferencesKey("call_watch_together_enabled")
        val EMERGENCY_SHAKE_TO_HIDE_ENABLED = booleanPreferencesKey("emergency_shake_to_hide_enabled")
        val APP_DISGUISE_MODE_ID = stringPreferencesKey("app_disguise_mode_id")
        val SMART_BATTERY_SAVER_ENABLED = booleanPreferencesKey("smart_battery_saver_enabled")
        val LAST_BACKUP_TIMESTAMP_MS = longPreferencesKey("last_backup_timestamp_ms")
        val LAST_BACKUP_MESSAGE_COUNT = intPreferencesKey("last_backup_message_count")
    }

    val preferences: Flow<UserAppPreferences> = context.xfloxDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            UserAppPreferences(
                hiddenWords = prefs[Keys.HIDDEN_WORDS]?.sorted().orEmpty(),
                favoritesUids = prefs[Keys.FAVORITES_UIDS].orEmpty(),
                mutedUids = prefs[Keys.MUTED_UIDS].orEmpty(),
                showLikeShareCounts = prefs[Keys.SHOW_LIKE_SHARE_COUNTS] ?: true,
                dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: false,
                allowDownloads = prefs[Keys.ALLOW_DOWNLOADS] ?: true,
                highContrastCaptions = prefs[Keys.HIGH_CONTRAST_CAPTIONS] ?: false,
                languageLabel = prefs[Keys.LANGUAGE_LABEL] ?: "English (Auto-Translate)",
                teenSupervisionEnabled = prefs[Keys.TEEN_SUPERVISION] ?: false,
                contentPreferenceMode = prefs[Keys.CONTENT_PREF] ?: "Balanced",
                accountType = prefs[Keys.ACCOUNT_TYPE] ?: "Personal",
                reelsVoiceControlEnabled = prefs[Keys.REELS_VOICE_CONTROL] ?: false,
                reelsHandGestureEnabled = prefs[Keys.REELS_HAND_GESTURE] ?: false,
                appThemeId = prefs[Keys.APP_THEME_ID] ?: "cyber_neon",
                customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH].orEmpty(),
                wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.45f,
                wallpaperBlurDp = prefs[Keys.WALLPAPER_BLUR_DP] ?: 0f,
                ownerChatShieldEnabled = prefs[Keys.OWNER_CHAT_SHIELD_ENABLED] ?: false,
                ownerAutoLockOnTouchAndNotification = prefs[Keys.OWNER_AUTO_LOCK_ON_TOUCH_NOTIF] ?: true,
                antiPeepCameraEnabled = prefs[Keys.ANTI_PEEP_CAMERA_ENABLED] ?: false,
                antiPeepTiltEnabled = prefs[Keys.ANTI_PEEP_TILT_ENABLED] ?: true,
                antiPeepAutoHideOnPause = prefs[Keys.ANTI_PEEP_AUTO_HIDE_ON_PAUSE] ?: true,
                darknessScreenFlashEnabled = prefs[Keys.DARKNESS_SCREEN_FLASH_ENABLED] ?: true,
                secretHeaderTripleTapEnabled = prefs[Keys.SECRET_HEADER_TRIPLE_TAP_ENABLED] ?: true,
                touchlessAirGesturesEnabled = prefs[Keys.TOUCHLESS_AIR_GESTURES_ENABLED] ?: false,
                airGesturePalmWaveEnabled = prefs[Keys.AIR_GESTURE_PALM_WAVE_ENABLED] ?: true,
                airGestureClosedFistEnabled = prefs[Keys.AIR_GESTURE_CLOSED_FIST_ENABLED] ?: true,
                airGestureThumbsUpEnabled = prefs[Keys.AIR_GESTURE_THUMBS_UP_ENABLED] ?: true,
                callVoiceChangerEnabled = prefs[Keys.CALL_VOICE_CHANGER_ENABLED] ?: true,
                callWatchTogetherEnabled = prefs[Keys.CALL_WATCH_TOGETHER_ENABLED] ?: true,
                emergencyShakeToHideEnabled = prefs[Keys.EMERGENCY_SHAKE_TO_HIDE_ENABLED] ?: false,
                appDisguiseModeId = prefs[Keys.APP_DISGUISE_MODE_ID] ?: "default",
                smartBatterySaverEnabled = prefs[Keys.SMART_BATTERY_SAVER_ENABLED] ?: false,
                lastBackupTimestampMs = prefs[Keys.LAST_BACKUP_TIMESTAMP_MS] ?: 0L,
                lastBackupMessageCount = prefs[Keys.LAST_BACKUP_MESSAGE_COUNT] ?: 0
            )
        }

    suspend fun addHiddenWord(word: String) {
        val clean = word.trim().lowercase()
        if (clean.isBlank()) return
        context.xfloxDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_WORDS].orEmpty()
            prefs[Keys.HIDDEN_WORDS] = current + clean
        }
    }

    suspend fun removeHiddenWord(word: String) {
        context.xfloxDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_WORDS].orEmpty()
            prefs[Keys.HIDDEN_WORDS] = current - word
        }
    }

    suspend fun toggleFavorite(uid: String) {
        context.xfloxDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_UIDS].orEmpty()
            prefs[Keys.FAVORITES_UIDS] = if (uid in current) current - uid else current + uid
        }
    }

    suspend fun toggleMuted(uid: String) {
        context.xfloxDataStore.edit { prefs ->
            val current = prefs[Keys.MUTED_UIDS].orEmpty()
            prefs[Keys.MUTED_UIDS] = if (uid in current) current - uid else current + uid
        }
    }

    suspend fun setShowLikeShareCounts(show: Boolean) {
        context.xfloxDataStore.edit { it[Keys.SHOW_LIKE_SHARE_COUNTS] = show }
    }

    suspend fun setDataSaver(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.DATA_SAVER] = enabled }
    }

    suspend fun setAllowDownloads(allowed: Boolean) {
        context.xfloxDataStore.edit { it[Keys.ALLOW_DOWNLOADS] = allowed }
    }

    suspend fun setHighContrastCaptions(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.HIGH_CONTRAST_CAPTIONS] = enabled }
    }

    suspend fun setLanguageLabel(label: String) {
        context.xfloxDataStore.edit { it[Keys.LANGUAGE_LABEL] = label }
    }

    suspend fun setTeenSupervision(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.TEEN_SUPERVISION] = enabled }
    }

    suspend fun setContentPreferenceMode(mode: String) {
        context.xfloxDataStore.edit { it[Keys.CONTENT_PREF] = mode }
    }

    suspend fun setAccountType(type: String) {
        context.xfloxDataStore.edit { it[Keys.ACCOUNT_TYPE] = type }
    }

    suspend fun setReelsVoiceControlEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.REELS_VOICE_CONTROL] = enabled }
    }

    suspend fun setReelsHandGestureEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.REELS_HAND_GESTURE] = enabled }
    }

    suspend fun setAppThemeId(themeId: String) {
        context.xfloxDataStore.edit { it[Keys.APP_THEME_ID] = themeId }
    }

    suspend fun setCustomWallpaperPath(path: String) {
        context.xfloxDataStore.edit { it[Keys.CUSTOM_WALLPAPER_PATH] = path }
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        context.xfloxDataStore.edit { it[Keys.WALLPAPER_DIM_ALPHA] = alpha.coerceIn(0.15f, 0.85f) }
    }

    suspend fun setWallpaperBlurDp(blurDp: Float) {
        context.xfloxDataStore.edit { it[Keys.WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 24f) }
    }

    suspend fun setOwnerChatShieldEnabled(enabled: Boolean) {
        var autoLockTouchNotif = true
        context.xfloxDataStore.edit {
            it[Keys.OWNER_CHAT_SHIELD_ENABLED] = enabled
            autoLockTouchNotif = it[Keys.OWNER_AUTO_LOCK_ON_TOUCH_NOTIF] ?: true
        }
        syncOwnerNotificationPrivacyFlag(enabled, autoLockTouchNotif)
    }

    suspend fun setOwnerAutoLockOnTouchAndNotification(enabled: Boolean) {
        var shieldEnabled = false
        context.xfloxDataStore.edit {
            it[Keys.OWNER_AUTO_LOCK_ON_TOUCH_NOTIF] = enabled
            shieldEnabled = it[Keys.OWNER_CHAT_SHIELD_ENABLED] ?: false
        }
        syncOwnerNotificationPrivacyFlag(shieldEnabled, enabled)
    }

    private fun syncOwnerNotificationPrivacyFlag(
        shieldEnabled: Boolean,
        autoLockTouchNotif: Boolean
    ) {
        context.getSharedPreferences(PRIVACY_SYNC_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_OWNER_HIDE_NOTIFICATIONS, shieldEnabled && autoLockTouchNotif)
            .putBoolean(KEY_OWNER_SHIELD_ENABLED, shieldEnabled)
            .apply()
    }

    companion object {
        const val PRIVACY_SYNC_PREFS = "xflox_privacy_sync"
        const val KEY_OWNER_HIDE_NOTIFICATIONS = "owner_hide_notifications"
        const val KEY_OWNER_SHIELD_ENABLED = "owner_shield_enabled"
    }

    suspend fun setAntiPeepCameraEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.ANTI_PEEP_CAMERA_ENABLED] = enabled }
    }

    suspend fun setAntiPeepTiltEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.ANTI_PEEP_TILT_ENABLED] = enabled }
    }

    suspend fun setAntiPeepAutoHideOnPause(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.ANTI_PEEP_AUTO_HIDE_ON_PAUSE] = enabled }
    }

    suspend fun setDarknessScreenFlashEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.DARKNESS_SCREEN_FLASH_ENABLED] = enabled }
    }

    suspend fun setSecretHeaderTripleTapEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.SECRET_HEADER_TRIPLE_TAP_ENABLED] = enabled }
    }

    suspend fun setTouchlessAirGesturesEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.TOUCHLESS_AIR_GESTURES_ENABLED] = enabled }
    }

    suspend fun setAirGesturePalmWaveEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.AIR_GESTURE_PALM_WAVE_ENABLED] = enabled }
    }

    suspend fun setAirGestureClosedFistEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.AIR_GESTURE_CLOSED_FIST_ENABLED] = enabled }
    }

    suspend fun setAirGestureThumbsUpEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.AIR_GESTURE_THUMBS_UP_ENABLED] = enabled }
    }

    suspend fun setCallVoiceChangerEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.CALL_VOICE_CHANGER_ENABLED] = enabled }
    }

    suspend fun setCallWatchTogetherEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.CALL_WATCH_TOGETHER_ENABLED] = enabled }
    }

    suspend fun setEmergencyShakeToHideEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.EMERGENCY_SHAKE_TO_HIDE_ENABLED] = enabled }
    }

    suspend fun setAppDisguiseModeId(modeId: String) {
        context.xfloxDataStore.edit { it[Keys.APP_DISGUISE_MODE_ID] = modeId }
    }

    suspend fun setSmartBatterySaverEnabled(enabled: Boolean) {
        context.xfloxDataStore.edit { it[Keys.SMART_BATTERY_SAVER_ENABLED] = enabled }
    }

    suspend fun recordBackupExport(timestampMs: Long, messageCount: Int) {
        context.xfloxDataStore.edit {
            it[Keys.LAST_BACKUP_TIMESTAMP_MS] = timestampMs
            it[Keys.LAST_BACKUP_MESSAGE_COUNT] = messageCount
        }
    }
}
