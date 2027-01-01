package com.arshfaris.xflox.model

import androidx.annotation.Keep
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Streaming(val text: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SelfDestructOption(val seconds: Long, val label: String) {
    OFF(0L, "Off"),
    TEN_SECONDS(10L, "10s"),
    ONE_MINUTE(60L, "1m"),
    TWENTY_FOUR_HOURS(86400L, "24h");

    companion object {
        fun fromSeconds(seconds: Long): SelfDestructOption =
            entries.firstOrNull { it.seconds == seconds } ?: OFF
    }
}

enum class AdNetworkType(val displayName: String) {
    ADMOB("Google AdMob"),
    UNITY("Unity Ads"),
    STARTIO("Start.io")
}

@Keep
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val handle: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val shortCode: String = "",
    val accountType: String = "Personal",
    val isSuspended: Boolean = false,
    val isAdmin: Boolean = false,
    val floxersCount: Long = 0L,
    val followingCount: Long = 0L,
    val customFollowersCount: Long = -1L,
    val customFollowingCount: Long = -1L,
    val usernameChangeMonth: String = "",
    val usernameChangeCountInMonth: Int = 0,
    val extraUsernameCredits: Int = 0,
    val xfxId: String = "",
    val requireAdForUsernameChange: Boolean = false,
    val videosWatchedCount: Int = 0,
    val faceVerified: Boolean = false,
    val faceVerificationUrl: String = "",
    val isOnline: Boolean = false,
    val lastSeen: Long = 0L,
    val showOnlineStatus: Boolean = true,
    val hiddenStoryUsers: List<String> = emptyList(),
    val vipUntil: Long = 0L,
    val totalVipAdsWatched: Int = 0,
    val aiImagesUsed: Int = 0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

val UserProfile.isVipActive: Boolean
    get() = vipUntil > System.currentTimeMillis()

/**
 * Returns the permanent, read-only XFX ID (e.g., XFX-10001).
 * Never derives from phone numbers or Gmail addresses.
 */
val UserProfile.effectiveXfxId: String
    get() {
        val raw = xfxId.trim().ifBlank { shortCode.trim() }
        if (raw.isBlank()) {
            val fallbackDigits = (kotlin.math.abs(uid.hashCode()) % 90000) + 10000
            return "XFX-$fallbackDigits"
        }
        return when {
            raw.startsWith("XFX-", ignoreCase = true) -> "XFX-${raw.substring(4)}"
            raw.startsWith("XF-", ignoreCase = true) -> "XFX-${raw.substring(3)}"
            raw.all { it.isDigit() } -> "XFX-$raw"
            else -> raw
        }
    }

fun String.cleanDisplayUsername(): String = trim().removePrefix("@")

fun String.formatAtUsername(): String {
    val clean = cleanDisplayUsername()
    return if (clean.isBlank()) "" else "@$clean"
}

val UserProfile.cleanHandle: String
    get() = handle.cleanDisplayUsername()

/**
 * Enforces strict Gmail privacy and Instagram-style clean usernames across the app.
 */
object UserIdentityPolicy {
    private val KNOWN_EMAIL_DOMAINS = setOf(
        "gmail.com", "googlemail.com", "yahoo.com", "yahoo.co.in", "yahoo.co.uk",
        "ymail.com", "outlook.com", "hotmail.com", "live.com", "msn.com",
        "icloud.com", "me.com", "mac.com", "proton.me", "protonmail.com"
    )

    fun sanitizeUsername(raw: String): String {
        return raw.trim()
            .removePrefix("@")
            .lowercase()
            .replace(Regex("[^a-z0-9._]"), "")
            .replace(Regex("\\.{2,}"), ".")
            .trim('.')
            .take(24)
    }

    fun looksLikeEmail(value: String, knownEmail: String = ""): Boolean {
        val v = value.trim().removePrefix("@").lowercase()
        if (v.isBlank()) return false
        if (v.contains("@")) return true
        if (KNOWN_EMAIL_DOMAINS.any { dom ->
                v == dom || v.endsWith(dom) || v.endsWith(dom.replace(".", ""))
            }
        ) {
            return true
        }
        val cleanKnown = knownEmail.trim().lowercase()
        if (cleanKnown.isNotBlank()) {
            val local = cleanKnown.substringBefore("@")
            if (v == cleanKnown || v == sanitizeUsername(cleanKnown)) return true
            // Only flag local-part if it equals the raw handle with a long trailing digit/email signature AND matches email domain
            if (local.length >= 6 && v.contains(cleanKnown.substringAfter("@").replace(".", ""))) return true
        }
        return false
    }

    /**
     * Generates a readable, Instagram-style username from display name + short numeric tag.
     * Never leaks Gmail/email prefix and never uses random hex IDs like user_7a944a2d.
     */
    fun generateReadableUsername(fullName: String, uniqueSeed: String): String {
        val cleanWords = fullName
            .trim()
            .lowercase()
            .takeUnless { looksLikeEmail(it) }
            .orEmpty()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val base = when {
            cleanWords.size >= 2 -> "${cleanWords[0].take(8)}.${cleanWords[1].take(7)}"
            cleanWords.size == 1 -> cleanWords[0].take(14)
            else -> "xflox"
        }.let { sanitizeUsername(it) }
            .takeIf { it.length >= 3 }
            ?: "xflox"

        val seed = uniqueSeed.ifBlank { "${fullName}_${System.nanoTime()}" }
        val suffix = (kotlin.math.abs(seed.hashCode()) % 9000) + 1000
        return sanitizeUsername("${base}_$suffix").ifBlank { "xflox_$suffix" }
    }

    fun safePublicDisplayName(
        rawName: String,
        fallbackHandle: String = "",
        knownEmail: String = ""
    ): String {
        val trimmed = rawName.trim().take(80)
        if (trimmed.isNotBlank() && !looksLikeEmail(trimmed, knownEmail)) {
            return trimmed
        }
        val handleClean = sanitizeUsername(fallbackHandle)
        if (handleClean.length >= 3 && !looksLikeEmail(handleClean, knownEmail)) {
            return handleClean
        }
        return "X Flox User"
    }

    fun matchesUserSearch(user: UserProfile, rawQuery: String): Boolean {
        val q = rawQuery.trim().removePrefix("@").lowercase()
        if (q.isBlank()) return true
        val cleanHandle = user.handle.trim().removePrefix("@").lowercase()
        val display = user.displayName.trim().lowercase()
        val code = user.shortCode.trim().lowercase()
        val xfx = user.effectiveXfxId.trim().lowercase()
        return cleanHandle.contains(q) ||
            display.contains(q) ||
            code.contains(q) ||
            xfx.contains(q)
    }

    fun userSearchRelevanceScore(user: UserProfile, rawQuery: String): Int {
        val q = rawQuery.trim().removePrefix("@").lowercase()
        if (q.isBlank()) return 0
        val cleanHandle = user.handle.trim().removePrefix("@").lowercase()
        val display = user.displayName.trim().lowercase()
        val code = user.shortCode.trim().lowercase()
        val xfx = user.effectiveXfxId.trim().lowercase()
        return when {
            cleanHandle == q -> 0
            cleanHandle.startsWith(q) -> 1
            display.equals(q, ignoreCase = true) -> 2
            display.startsWith(q) -> 3
            xfx == q || code == q -> 4
            cleanHandle.contains(q) -> 5
            xfx.contains(q) || code.contains(q) -> 5
            else -> 6
        }
    }

    val RESERVED_NAME_KEYWORDS = listOf("xflox", "admin", "owner", "founder")

    fun isReservedImpersonationName(rawName: String, userEmail: String = ""): Boolean {
        if (com.arshfaris.xflox.config.AppConfig.isFounderAdminEmail(userEmail)) return false
        val normalized = rawName.trim().removePrefix("@").lowercase()
        if (normalized.isBlank()) return false
        val compact = normalized.replace(Regex("[^a-z0-9]"), "")
        return RESERVED_NAME_KEYWORDS.any { keyword ->
            normalized == keyword || compact.contains(keyword)
        }
    }

    fun reservedNameErrorMessage(): String =
        "Reserved names containing Xflox, Admin, Owner, or Founder are restricted to the official creator."

    fun validatePublicNameOrUsername(
        displayName: String,
        rawUsername: String,
        email: String = ""
    ): String? {
        if (isReservedImpersonationName(rawUsername, email)) {
            return "Reserved usernames containing Xflox, Admin, Owner, or Founder are restricted to the official creator."
        }
        if (isReservedImpersonationName(displayName, email)) {
            return "Reserved display names containing Xflox, Admin, Owner, or Founder are restricted to the official creator."
        }
        return null
    }
}

fun suggestUsernameVariants(rawUsername: String): List<String> {
    val sanitized = UserIdentityPolicy.sanitizeUsername(rawUsername)
        .replace(".", "_")
        .ifBlank { "member" }
    val safeBase = if (UserIdentityPolicy.isReservedImpersonationName(sanitized)) {
        "member"
    } else {
        sanitized.take(16)
    }.ifBlank { "member" }
    return listOf(
        "@${safeBase}_01",
        "@${safeBase}_24",
        "@${safeBase}_x",
        "@hey_$safeBase"
    ).distinct()
}

data class UsernameQuotaStatus(
    val monthKey: String,
    val freeUsedThisMonth: Int,
    val freeRemaining: Int,
    val extraCredits: Int
) {
    val totalRemaining: Int get() = freeRemaining + extraCredits
    val canChangeUsername: Boolean get() = totalRemaining > 0
}

object UsernameQuotaManager {
    const val FREE_MONTHLY_LIMIT = 3

    fun currentMonthKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(nowMillis))

    fun computeQuota(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): UsernameQuotaStatus {
        val monthKey = currentMonthKey(nowMillis)
        val used = if (profile.usernameChangeMonth == monthKey) {
            profile.usernameChangeCountInMonth.coerceIn(0, FREE_MONTHLY_LIMIT)
        } else {
            0
        }
        val freeRemaining = (FREE_MONTHLY_LIMIT - used).coerceAtLeast(0)
        val credits = profile.extraUsernameCredits.coerceAtLeast(0)
        return UsernameQuotaStatus(
            monthKey = monthKey,
            freeUsedThisMonth = used,
            freeRemaining = freeRemaining,
            extraCredits = credits
        )
    }

    fun consumeQuotaOnUsernameChange(
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ): Triple<String, Int, Int> {
        val status = computeQuota(profile, nowMillis)
        return when {
            status.freeRemaining > 0 -> {
                Triple(status.monthKey, status.freeUsedThisMonth + 1, status.extraCredits)
            }
            status.extraCredits > 0 -> {
                Triple(status.monthKey, FREE_MONTHLY_LIMIT, status.extraCredits - 1)
            }
            else -> {
                throw IllegalStateException(
                    "Monthly username change limit (3/3) reached. Watch an ad to unlock +1 change."
                )
            }
        }
    }
}

@Keep
data class ChatSettings(
    val uid: String = "",
    val wallpaperUrl: String = "",
    val selfDestructSeconds: Long = 0L,
    val callsLocked: Boolean = false,
    val antiScreenshot: Boolean = false,
    val updatedAt: Long = 0L
)

@Keep
data class ChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val receiverUid: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val audioUrl: String = "",
    val audioDurationSec: Int = 0,
    val videoUrl: String = "",
    val replyToId: String = "",
    val replyToText: String = "",
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, Int> = emptyMap(),
    val reactions: Map<String, String> = emptyMap(),
    val pinned: Boolean = false,
    val isVanish: Boolean = false,
    val isRead: Boolean = false,
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L
)

@Keep
data class UserNote(
    val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val handle: String = "",
    val photoUrl: String = "",
    val text: String = "",
    val musicLabel: String = "",
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L
) {
    fun isActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        text.isNotBlank() && expiresAt > nowMillis
}

@Keep
data class ProfileVisitor(
    val id: String = "",
    val viewerUid: String = "",
    val viewedUid: String = "",
    val viewerName: String = "",
    val viewerHandle: String = "",
    val viewerPhotoUrl: String = "",
    val viewerEmail: String = "",
    val isViewerVip: Boolean = false,
    val isViewerFounder: Boolean = false,
    val viewedAt: Long = 0L
)

data class VisiblePresenceStatus(
    val visible: Boolean = false,
    val isOnline: Boolean = false,
    val label: String = ""
)

object PresencePrivacyPolicy {
    fun canViewerSeeTargetPresence(
        viewer: UserProfile,
        target: UserProfile,
        viewerIsFounderAdmin: Boolean,
        viewerGhostMode: Boolean
    ): Boolean {
        if (target.uid.isBlank() || target.uid == viewer.uid) return true
        if (viewerIsFounderAdmin && !viewerGhostMode) return true
        if (viewerIsFounderAdmin && viewerGhostMode) return false
        return viewer.showOnlineStatus && target.showOnlineStatus
    }

    fun formatExactElapsedLabel(
        prefix: String,
        timestampMillis: Long,
        nowMillis: Long,
        languageLabel: String = "English (Auto-Translate)"
    ): String {
        if (timestampMillis <= 0L) return ""
        val elapsedSec = ((nowMillis - timestampMillis).coerceAtLeast(1_000L)) / 1_000L
        val (value, singularUnit, pluralUnit) = when {
            elapsedSec < 60L -> Triple(elapsedSec, "second", "seconds")
            elapsedSec < 3_600L -> Triple(elapsedSec / 60L, "minute", "minutes")
            elapsedSec < 86_400L -> Triple(elapsedSec / 3_600L, "hour", "hours")
            else -> Triple(elapsedSec / 86_400L, "day", "days")
        }
        val unitWord = if (value == 1L) singularUnit else pluralUnit
        val translatedPrefix = AppLocalization.translate(prefix, languageLabel)
        val translatedUnit = AppLocalization.translate(unitWord, languageLabel)
        val translatedAgo = AppLocalization.translate("ago", languageLabel)
        return if (languageLabel.startsWith("English", ignoreCase = true)) {
            "$prefix $value $unitWord ago"
        } else {
            "$translatedPrefix $value $translatedUnit $translatedAgo"
        }
    }

    fun resolvePresenceStatus(
        viewer: UserProfile,
        target: UserProfile,
        viewerIsFounderAdmin: Boolean,
        viewerGhostMode: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
        languageLabel: String = "English (Auto-Translate)"
    ): VisiblePresenceStatus {
        if (!canViewerSeeTargetPresence(viewer, target, viewerIsFounderAdmin, viewerGhostMode)) {
            return VisiblePresenceStatus(visible = false, isOnline = false, label = "")
        }
        if (target.isOnline) {
            return VisiblePresenceStatus(
                visible = true,
                isOnline = true,
                label = AppLocalization.translate("Online", languageLabel)
            )
        }
        if (target.lastSeen <= 0L) {
            return VisiblePresenceStatus(
                visible = true,
                isOnline = false,
                label = AppLocalization.translate("Offline", languageLabel)
            )
        }
        return VisiblePresenceStatus(
            visible = true,
            isOnline = false,
            label = formatExactElapsedLabel(
                prefix = "Last seen",
                timestampMillis = target.lastSeen,
                nowMillis = nowMillis,
                languageLabel = languageLabel
            )
        )
    }
}

object StoryPrivacyPolicy {
    fun isStoryVisibleToViewer(
        story: StoryItem,
        viewerUid: String,
        authorProfile: UserProfile?,
        closeFriendAuthorsForMe: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (story.expiresAt <= nowMillis) return false
        if (story.authorUid == viewerUid) return true
        val hiddenByAuthor = authorProfile?.hiddenStoryUsers.orEmpty()
        if (viewerUid.isNotBlank() && viewerUid in hiddenByAuthor) return false
        if (story.audience == "CLOSE_FRIENDS" && story.authorUid !in closeFriendAuthorsForMe) {
            return false
        }
        return true
    }
}

object VanishChatPolicy {
    fun shouldDeleteSeenVanishMessage(msg: ChatMessage, viewerUid: String): Boolean {
        if (!msg.isVanish) return false
        if (msg.receiverUid == viewerUid) return true
        return msg.senderUid == viewerUid && msg.isRead
    }
}

@Keep
data class ReelItem(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val videoUrl: String = "",
    val caption: String = "",
    val filterName: String = "Original",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicUrl: String = "",
    val musicStartMs: Long = 0L,
    val musicDurationMs: Long = 30_000L,
    val musicArtworkUrl: String = "",
    val locationName: String = "",
    val locationLat: Double = 0.0,
    val locationLng: Double = 0.0,
    val taggedUsers: List<String> = emptyList(),
    val hiddenUserUids: List<String> = emptyList(),
    val audience: String = "PUBLIC",
    val likes: Map<String, Boolean> = emptyMap(),
    val createdAt: Long = 0L
)

@Keep
data class ReelComment(
    val id: String = "",
    val reelId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val text: String = "",
    val createdAt: Long = 0L
)

@Keep
data class FeedPost(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorPhotoUrl: String = "",
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val caption: String = "",
    val filterName: String = "Original",
    val audience: String = "PUBLIC",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicUrl: String = "",
    val musicStartMs: Long = 0L,
    val musicDurationMs: Long = 30_000L,
    val musicArtworkUrl: String = "",
    val locationName: String = "",
    val locationLat: Double = 0.0,
    val locationLng: Double = 0.0,
    val taggedUsers: List<String> = emptyList(),
    val hiddenUserUids: List<String> = emptyList(),
    val likes: Map<String, Boolean> = emptyMap(),
    val createdAt: Long = 0L
)

@Keep
data class StoryItem(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorPhotoUrl: String = "",
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val caption: String = "",
    val filterName: String = "Original",
    val audience: String = "PUBLIC",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicUrl: String = "",
    val musicStartMs: Long = 0L,
    val musicDurationMs: Long = 30_000L,
    val musicArtworkUrl: String = "",
    val locationName: String = "",
    val locationLat: Double = 0.0,
    val locationLng: Double = 0.0,
    val taggedUsers: List<String> = emptyList(),
    val hiddenUserUids: List<String> = emptyList(),
    val viewers: Map<String, Long> = emptyMap(),
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L
)

@Keep
data class SavedCollectionItem(
    val id: String = "",
    val isReel: Boolean = false,
    val collectionName: String = "Favorites",
    val savedAt: Long = 0L
)

@Keep
data class CallSession(
    val callId: String = "",
    val chatId: String = "",
    val channelName: String = "",
    val callerUid: String = "",
    val callerName: String = "",
    val callerPhotoUrl: String = "",
    val calleeUid: String = "",
    val calleeName: String = "",
    val calleePhotoUrl: String = "",
    val videoCall: Boolean = true,
    val status: String = "ringing",
    val provider: String = "agora",
    val createdAt: Long = 0L
)

@Keep
data class SupportTicket(
    val id: String = "",
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val category: String = "General",
    val subject: String = "",
    val message: String = "",
    val status: String = "Open",
    val createdAt: Long = 0L
)

@Keep
data class SupportChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderHandle: String = "",
    val senderEmail: String = "",
    val isAdmin: Boolean = false,
    val text: String = "",
    val attachmentUrl: String = "",
    val createdAt: Long = 0L
)

data class SupportThreadSummary(
    val userUid: String,
    val displayName: String,
    val handle: String,
    val email: String,
    val isSuspended: Boolean,
    val lastMessage: String,
    val updatedAt: Long,
    val messages: List<SupportChatMessage>
)

data class XaiChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val attachmentUri: String = "",
    val attachmentIsVideo: Boolean = false,
    val generatedImagePath: String = "",
    val generatedVideoPath: String = ""
)

data class XaiUsageQuota(
    val freePhotosUsed: Int = 0,
    val freePhotoLimit: Int = 5,
    val extraPhotoCredits: Int = 0,
    val freeVideosUsed: Int = 0,
    val freeVideoLimit: Int = 2,
    val extraVideoCredits: Int = 0
) {
    val freePhotosRemaining: Int get() = (freePhotoLimit - freePhotosUsed).coerceAtLeast(0)
    val freeVideosRemaining: Int get() = (freeVideoLimit - freeVideosUsed).coerceAtLeast(0)
    val canGeneratePhoto: Boolean get() = freePhotosRemaining > 0 || extraPhotoCredits > 0
    val canGenerateVideo: Boolean get() = freeVideosRemaining > 0 || extraVideoCredits > 0
}

@Keep
data class MyAppListing(
    val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val description: String = "",
    val versionName: String = "1.0",
    val fileSizeLabel: String = "",
    val category: String = "App",
    val ratingLabel: String = "5.0",
    val iconUrl: String = "",
    val screenshotUrls: List<String> = emptyList(),
    val apkUrl: String = "",
    val packageName: String = "",
    val updatedAt: Long = 0L
)

data class UserAppPreferences(
    val hiddenWords: List<String> = emptyList(),
    val favoritesUids: Set<String> = emptySet(),
    val mutedUids: Set<String> = emptySet(),
    val showLikeShareCounts: Boolean = true,
    val dataSaverEnabled: Boolean = false,
    val videoReelsQuality: String = "AUTO",
    val reelsHighQualityOnWifi: Boolean = true,
    val reelsPlaybackSpeed: Float = 1.0f,
    val allowDownloads: Boolean = true,
    val highContrastCaptions: Boolean = false,
    val languageLabel: String = "English (Auto-Translate)",
    val teenSupervisionEnabled: Boolean = false,
    val contentPreferenceMode: String = "Balanced",
    val accountType: String = "Personal",
    val reelsVoiceControlEnabled: Boolean = false,
    val reelsHandGestureEnabled: Boolean = false,
    val appThemeId: String = "cyber_neon",
    val customWallpaperPath: String = "",
    val wallpaperDimAlpha: Float = 0.45f,
    val wallpaperBlurDp: Float = 0f,
    val ownerChatShieldEnabled: Boolean = false,
    val ownerAutoLockOnTouchAndNotification: Boolean = true,
    val antiPeepCameraEnabled: Boolean = false,
    val antiPeepTiltEnabled: Boolean = true,
    val antiPeepAutoHideOnPause: Boolean = true,
    val darknessScreenFlashEnabled: Boolean = true,
    val secretHeaderTripleTapEnabled: Boolean = true,
    val touchlessAirGesturesEnabled: Boolean = false,
    val airGesturePalmWaveEnabled: Boolean = true,
    val airGestureClosedFistEnabled: Boolean = true,
    val airGestureThumbsUpEnabled: Boolean = true,
    val callVoiceChangerEnabled: Boolean = true,
    val callWatchTogetherEnabled: Boolean = true,
    val emergencyShakeToHideEnabled: Boolean = false,
    val appDisguiseModeId: String = "default",
    val smartBatterySaverEnabled: Boolean = false,
    val reelsEdgeGlowEnabled: Boolean = true,
    val beatReactiveEdgeGlowEnabled: Boolean = true,
    val callFlashAlertEnabled: Boolean = true,
    val messageFlashAlertEnabled: Boolean = true,
    val contactAlertStyles: Map<String, ContactAlertStyle> = emptyMap(),
    val lastBackupTimestampMs: Long = 0L,
    val lastBackupMessageCount: Int = 0,
    val faceVerified: Boolean = false,
    val faceVerifiedAtMs: Long = 0L,
    val faceSnapshotPath: String = "",
    val stealthPrivateChatsEnabled: Boolean = true,
    val flatTableAutoHideEnabled: Boolean = true,
    val wristFlickPrivateRevealEnabled: Boolean = true,
    val ownerGhostModeEnabled: Boolean = false,
    val ownerAdShieldMode: String = "LIVE_ADS",
    val ownerCrownLayout: String = "DIAMOND_GOLD",
    val privateAccountEnabled: Boolean = true,
    val pushEmailSmsNotificationsEnabled: Boolean = true
)

enum class FollowStatus {
    NONE,
    FOLLOWING,
    FOLLOW_BACK,
    MUTUAL
}

val VaultPresetQuestions = listOf(
    "What is your school name?",
    "What is your date of birth?",
    "What is your childhood nickname?",
    "What city were you born in?"
)

@Keep
data class SecurityQuestionRecord(
    val id: String = "",
    val question: String = "",
    val salt: String = "",
    val answerHash: String = ""
)

@Keep
data class VaultRecoveryPayload(
    val questions: List<SecurityQuestionRecord> = emptyList(),
    val updatedAt: Long = 0L
)

data class IntruderEvent(
    val id: String = "",
    val timestamp: Long = 0L,
    val attemptCount: Int = 0,
    val savedUri: String = "",
    val savedLocationLabel: String = "",
    val targetPeerUid: String = ""
)

data class ChatVaultState(
    val isConfigured: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val decoyPinHash: String = "",
    val decoyPinSalt: String = "",
    val voicePassphraseHash: String = "",
    val voicePassphraseSalt: String = "",
    val biometricEnabled: Boolean = true,
    val intruderSelfieEnabled: Boolean = true,
    val lockedPeerUids: Set<String> = emptySet(),
    val securityQuestions: List<SecurityQuestionRecord> = emptyList(),
    val failedAttempts: Int = 0,
    val intruderEvents: List<IntruderEvent> = emptyList(),
    val hasUnseenIntruderAlert: Boolean = false
) {
    val hasDecoyPin: Boolean get() = decoyPinHash.isNotBlank() && decoyPinSalt.isNotBlank()
}

enum class ContactEdgeColorPreset(
    val id: String,
    val label: String,
    val primaryArgb: Long,
    val secondaryArgb: Long
) {
    CYBER_CYAN("cyber_cyan", "Cyan / Magenta", 0xFF00F5FFL, 0xFFFF007FL),
    NEON_MAGENTA("neon_magenta", "Hot Magenta", 0xFFFF007FL, 0xFFA855F7L),
    ROYAL_GOLD("royal_gold", "Royal Gold", 0xFFFACC15L, 0xFFF97316L),
    MATRIX_MINT("matrix_mint", "Emerald Mint", 0xFF10B981L, 0xFF00F5FFL),
    ULTRA_VIOLET("ultra_violet", "Ultra Violet", 0xFF8B5CF6L, 0xFFEC4899L),
    SOLAR_FLAME("solar_flame", "Solar Flame", 0xFFFF6B00L, 0xFFF43F5EL);

    companion object {
        fun fromId(id: String?): ContactEdgeColorPreset =
            entries.firstOrNull { it.id == id } ?: CYBER_CYAN
    }
}

enum class ContactVibrationPreset(
    val id: String,
    val label: String,
    val messagePattern: LongArray,
    val callPattern: LongArray
) {
    DEFAULT("default", "Standard", longArrayOf(0L, 70L, 90L, 70L), longArrayOf(0L, 650L, 450L, 650L, 900L)),
    PULSE("pulse", "Soft Pulse", longArrayOf(0L, 120L, 80L, 120L), longArrayOf(0L, 400L, 250L, 400L, 600L)),
    RAPID("rapid", "Rapid Double", longArrayOf(0L, 55L, 55L, 55L, 55L, 55L), longArrayOf(0L, 180L, 120L, 180L, 120L, 180L, 450L)),
    HEARTBEAT("heartbeat", "Heartbeat", longArrayOf(0L, 90L, 110L, 160L), longArrayOf(0L, 180L, 160L, 380L, 700L)),
    SOS("sos", "VIP Rhythm", longArrayOf(0L, 60L, 60L, 60L, 120L, 150L), longArrayOf(0L, 220L, 140L, 220L, 300L, 520L, 500L));

    companion object {
        fun fromId(id: String?): ContactVibrationPreset =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

data class ContactAlertStyle(
    val peerUid: String = "",
    val edgeColorId: String = ContactEdgeColorPreset.CYBER_CYAN.id,
    val vibrationId: String = ContactVibrationPreset.DEFAULT.id
)

data class ScheduledMessageRecord(
    val id: String = "",
    val chatId: String = "",
    val peerUid: String = "",
    val text: String = "",
    val scheduledAt: Long = 0L,
    val createdAt: Long = 0L,
    val selfDestructSeconds: Long = 0L
)

@Keep
data class LiveRoomParticipant(
    val uid: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val isMuted: Boolean = false,
    val isVideoOn: Boolean = false,
    val joinedAt: Long = 0L
)

@Keep
data class LiveRoom(
    val id: String = "",
    val title: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostPhotoUrl: String = "",
    val channelName: String = "",
    val videoRoom: Boolean = false,
    val createdAt: Long = 0L,
    val participants: Map<String, LiveRoomParticipant> = emptyMap(),
    val lastReaction: String = ""
)

data class SecretVaultMediaItem(
    val id: String = "",
    val chatId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val isVideo: Boolean = false,
    val localFilePath: String = "",
    val remoteUrl: String = "",
    val savedAt: Long = 0L
)

data class SecretMediaVaultState(
    val autoSaveEnabled: Boolean = true,
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val items: List<SecretVaultMediaItem> = emptyList()
) {
    val hasPassword: Boolean get() = passwordHash.isNotBlank() && passwordSalt.isNotBlank()
}

@Keep
data class AppUpdateConfig(
    val minRequiredVersionCode: Int = 1,
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val forceUpdate: Boolean = true,
    val updateTitle: String = "New Xflox Update Available",
    val releaseNotes: String = "Please update Xflox to the latest version to continue using all features.",
    val updateUrl: String = "",
    val apkDownloadUrl: String = "",
    val source: String = "CUSTOM_SERVER",
    val githubRepo: String = "",
    val updatedAt: Long = 0L
) {
    val resolvedDownloadUrl: String
        get() = apkDownloadUrl.trim().ifBlank { updateUrl.trim() }

    val sourceDisplayLabel: String
        get() = when (source.uppercase(Locale.US)) {
            "CUSTOM_SERVER" -> "Official Server"
            "GITHUB" -> "Official Release"
            else -> "Live Policy"
        }

    fun requiresForceUpdate(currentVersionCode: Int, currentVersionName: String = ""): Boolean {
        val targetVersion = maxOf(minRequiredVersionCode, latestVersionCode)
        val newerCode = targetVersion > currentVersionCode
        val newerName = currentVersionName.isNotBlank() &&
            compareSemVer(latestVersionName, currentVersionName) > 0
        return forceUpdate && (newerCode || newerName)
    }

    companion object {
        fun compareSemVer(remoteRaw: String, localRaw: String): Int {
            val remoteParts = parseVersionParts(remoteRaw)
            val localParts = parseVersionParts(localRaw)
            if (remoteParts.isEmpty() || localParts.isEmpty()) return 0
            val maxLen = maxOf(remoteParts.size, localParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val l = localParts.getOrElse(i) { 0 }
                if (r != l) return r.compareTo(l)
            }
            return 0
        }

        private fun parseVersionParts(raw: String): List<Int> {
            val cleaned = raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .substringBefore("+")
                .trim()
            if (cleaned.isBlank()) return emptyList()
            return Regex("\\d+").findAll(cleaned)
                .mapNotNull { it.value.toIntOrNull() }
                .toList()
        }
    }
}

@Keep
data class AppNotification(
    val id: String = "",
    val recipientUid: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorHandle: String = "",
    val actorPhotoUrl: String = "",
    val type: String = "follow",
    val title: String = "",
    val body: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)

data class AdminUserActivity(
    val uid: String = "",
    val sentMessagesCount: Int = 0,
    val receivedMessagesCount: Int = 0,
    val floxersCount: Int = 0,
    val floxingCount: Int = 0,
    val blockedUsersCount: Int = 0,
    val blockedByCount: Int = 0,
    val lastMessageAt: Long = 0L
)

data class AdminBlockPair(
    val blockerUid: String = "",
    val blockedUid: String = "",
    val createdAt: Long = 0L
)

data class UserReport(
    val id: String = "",
    val reporterUid: String = "",
    val reportedUid: String = "",
    val reason: String = "Abusive chat",
    val details: String = "",
    val createdAt: Long = 0L
)

enum class XaiModelOption(val displayName: String, val modelId: String, val shortLabel: String) {
    AUTO("Auto (Smart Select)", "auto", "Auto"),
    FLASH_FAST("Gemini 2.5 Flash", "gemini-2.5-flash", "2.5 Flash"),
    FLASH_2_0("Gemini 2.0 Flash", "gemini-2.0-flash", "2.0 Flash"),
    PRO_CORE("Gemini 2.5 Pro", "gemini-2.5-pro", "2.5 Pro")
}

@Keep
data class AdWatcherLog(
    val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val handle: String = "",
    val shortCode: String = "",
    val watchedAt: Long = 0L,
    val totalAdsWatched: Int = 1,
    val rewardHours: Int = 24,
    val vipUntilAfter: Long = 0L,
    val adNetwork: String = "AdMob"
)

data class ProgressiveVipRewardResult(
    val newVipUntilMs: Long,
    val newTotalAdsWatched: Int,
    val addedHours: Int
)

object ProgressiveVipTickPolicy {
    private const val HOUR_MS = 3_600_000L

    /**
     * Exact progressive Rewarded Video Ad -> Yellow Tick schedule:
     * - 1st completed video -> unlocks 24 Hours
     * - 2nd completed video -> extends to 48 Hours total
     * - 3rd+ completed videos -> adds +24h (1d) on odd completions, +48h (2d) on even completions
     */
    fun computeNextReward(
        currentVipUntilMs: Long,
        adsWatchedBefore: Int,
        nowMs: Long = System.currentTimeMillis()
    ): ProgressiveVipRewardResult {
        val nextCount = adsWatchedBefore.coerceAtLeast(0) + 1
        val activeBase = maxOf(currentVipUntilMs, nowMs)
        return when (nextCount) {
            1 -> ProgressiveVipRewardResult(
                newVipUntilMs = nowMs + 24L * HOUR_MS,
                newTotalAdsWatched = nextCount,
                addedHours = 24
            )
            2 -> ProgressiveVipRewardResult(
                newVipUntilMs = maxOf(nowMs + 48L * HOUR_MS, activeBase + 24L * HOUR_MS),
                newTotalAdsWatched = nextCount,
                addedHours = 24
            )
            else -> {
                val addHours = if (nextCount % 2 == 0) 48 else 24
                ProgressiveVipRewardResult(
                    newVipUntilMs = activeBase + addHours * HOUR_MS,
                    newTotalAdsWatched = nextCount,
                    addedHours = addHours
                )
            }
        }
    }

    fun formatActiveTimer(remainingMs: Long): String {
        val safeMs = remainingMs.coerceAtLeast(0L)
        val totalMin = safeMs / 60_000L
        val hours = totalMin / 60L
        val mins = totalMin % 60L
        return if (hours > 0L) "${hours}h ${mins.toString().padStart(2, '0')}m left"
        else "${mins}m left"
    }
}

data class AdminDashboardSnapshot(
    val totalUsers: Int = 0,
    val activeUsers: Int = 0,
    val bannedUsers: Int = 0,
    val totalMessages: Int = 0,
    val totalFollows: Int = 0,
    val totalBlocks: Int = 0,
    val vipAdsToday: Int = 0,
    val activeVipUsers: Int = 0,
    val userActivity: Map<String, AdminUserActivity> = emptyMap(),
    val blockPairs: List<AdminBlockPair> = emptyList(),
    val reports: List<UserReport> = emptyList(),
    val adWatchLogs: List<AdWatcherLog> = emptyList(),
    val isLoading: Boolean = false,
    val lastSyncedAt: Long = 0L,
    val error: String? = null
)

fun computeChatId(uidA: String, uidB: String): String =
    if (uidA <= uidB) "${uidA}_$uidB" else "${uidB}_$uidA"

fun formatCompactCount(count: Long): String {
    val safe = count.coerceAtLeast(0L)
    return when {
        safe >= 1_000_000_000L -> {
            val whole = safe / 1_000_000_000L
            val tenth = (safe % 1_000_000_000L) / 100_000_000L
            if (tenth == 0L) "${whole}B" else "${whole}.${tenth}B"
        }
        safe >= 1_000_000L -> {
            val whole = safe / 1_000_000L
            val tenth = (safe % 1_000_000L) / 100_000L
            if (tenth == 0L) "${whole}M" else "${whole}.${tenth}M"
        }
        safe >= 1_000L -> {
            val whole = safe / 1_000L
            val tenth = (safe % 1_000L) / 100L
            if (tenth == 0L) "${whole}K" else "${whole}.${tenth}K"
        }
        else -> safe.toString()
    }
}

fun formatCompactCount(count: Int): String = formatCompactCount(count.toLong())
