package com.arshfaris.xflox.data

import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.AppNotification
import com.arshfaris.xflox.model.FeedPost
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.StoryItem
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CustomAppConfigResponse(
    val requireAdForUsernameChange: Boolean = false,
    val blueTickWatchTarget: Int = 5
)

data class CustomWatchVideoResult(
    val videosWatchedCount: Int = 0,
    val targetCount: Int = 5,
    val isVerified: Boolean = false,
    val newlyVerified: Boolean = false
)

data class CustomFollowActionResult(
    val followersCount: Long? = null,
    val followingCount: Long? = null
)

data class CustomConnectionsResponse(
    val users: List<UserProfile> = emptyList(),
    val totalCount: Long? = null
)

/**
 * REST client for the user's self-owned custom backend (BuildConfig.CUSTOM_SERVER_URL).
 * Strictly strips private PII (phone numbers and email addresses) from all public UserProfile mappings.
 */
class CustomBackendApiClient(
    private val tokenProvider: () -> String
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun baseUrl(): String? {
        if (!AppConfig.isCustomServerConfigured()) return null
        return AppConfig.CUSTOM_SERVER_URL.trim().trimEnd('/')
    }

    private fun Request.Builder.withAuth(): Request.Builder {
        val token = tokenProvider().trim()
        if (token.isNotBlank()) {
            header("Authorization", "Bearer $token")
        }
        header("Accept", "application/json")
        return this
    }

    suspend fun fetchAppConfig(): Result<CustomAppConfigResponse> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/app/config")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val root = JSONObject(raw)
                val cfg = root.optJSONObject("config") ?: root
                CustomAppConfigResponse(
                    requireAdForUsernameChange = cfg.optBoolean("require_ad_for_username_change", false),
                    blueTickWatchTarget = cfg.optInt("blue_tick_watch_target", 5).coerceAtLeast(1)
                )
            }
        }
    }

    suspend fun fetchMyProfile(): Result<UserProfile> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/users/me")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val root = JSONObject(raw)
                val obj = root.optJSONObject("user") ?: root.optJSONObject("profile") ?: root
                parseUserProfile(obj, includeServerFlags = true)
            }
        }
    }

    suspend fun fetchUser(usernameOrId: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        val clean = usernameOrId.trim().removePrefix("@")
        if (clean.isBlank()) return@withContext Result.failure(IllegalArgumentException("Blank user identifier"))
        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val req = Request.Builder()
                .url("$base/api/users/$encoded")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val root = JSONObject(raw)
                val obj = root.optJSONObject("user") ?: root.optJSONObject("profile") ?: root
                parseUserProfile(obj, includeServerFlags = false)
            }
        }
    }

    suspend fun searchUsers(query: String): Result<List<UserProfile>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val req = Request.Builder()
                .url("$base/api/users/search?q=$encoded")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val users = parseUsersArray(raw, "users", "results", "data")
                users
            }
        }
    }

    suspend fun notifyAdRewardVerified(adNetwork: String = "admob"): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("ad_network", adNetwork.lowercase())
                .put("reward_type", "username_change")
                .put("verified_at", System.currentTimeMillis())
                .toString()
            val req = Request.Builder()
                .url("$base/api/users/ad-reward-verified")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val err = runCatching { JSONObject(raw).optString("error") }.getOrNull().orEmpty()
                    throw IllegalStateException(err.ifBlank { "Ad reward verification failed (${resp.code})" })
                }
            }
        }
    }

    suspend fun updateMyProfile(
        fullName: String,
        username: String,
        bio: String,
        avatarUrl: String? = null
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val bodyJson = JSONObject()
                .put("full_name", fullName.trim())
                .put("username", username.trim().removePrefix("@").lowercase())
                .put("bio", bio.trim())
            if (!avatarUrl.isNullOrBlank()) {
                bodyJson.put("avatar_url", avatarUrl.trim())
            }
            val payload = bodyJson.toString()
            val req = Request.Builder()
                .url("$base/api/users/me")
                .withAuth()
                .patch(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val err = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Failed to update profile (${resp.code})"
                    throw IllegalStateException(err)
                }
                val obj = json?.optJSONObject("user") ?: json?.optJSONObject("profile") ?: json ?: JSONObject()
                parseUserProfile(obj, includeServerFlags = true)
            }
        }
    }

    suspend fun toggleFollow(
        usernameOrId: String,
        currentlyFollowing: Boolean
    ): Result<CustomFollowActionResult> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        val clean = usernameOrId.trim().removePrefix("@")
        if (clean.isBlank()) return@withContext Result.failure(IllegalArgumentException("Blank user"))
        val action = if (currentlyFollowing) "unfollow" else "follow"
        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val req = Request.Builder()
                .url("$base/api/users/$encoded/$action")
                .withAuth()
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val err = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Failed to update follow (${resp.code})"
                    throw IllegalStateException(err)
                }
                val followers = when {
                    json == null -> null
                    json.has("followers_count") -> json.optLong("followers_count")
                    json.optJSONObject("counts")?.has("followers_count") == true ->
                        json.optJSONObject("counts")!!.optLong("followers_count")
                    else -> null
                }
                val following = when {
                    json == null -> null
                    json.has("following_count") -> json.optLong("following_count")
                    json.optJSONObject("counts")?.has("following_count") == true ->
                        json.optJSONObject("counts")!!.optLong("following_count")
                    else -> null
                }
                CustomFollowActionResult(followersCount = followers, followingCount = following)
            }
        }
    }

    suspend fun fetchFollowers(usernameOrId: String): Result<CustomConnectionsResponse> =
        fetchConnectionsEndpoint(usernameOrId, "followers")

    suspend fun fetchFollowing(usernameOrId: String): Result<CustomConnectionsResponse> =
        fetchConnectionsEndpoint(usernameOrId, "following")

    private suspend fun fetchConnectionsEndpoint(
        usernameOrId: String,
        endpoint: String
    ): Result<CustomConnectionsResponse> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        val clean = usernameOrId.trim().removePrefix("@")
        if (clean.isBlank()) return@withContext Result.failure(IllegalArgumentException("Blank user"))
        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val req = Request.Builder()
                .url("$base/api/users/$encoded/$endpoint")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val list = parseUsersArray(raw, endpoint, "users", "data")
                val total = runCatching {
                    val obj = JSONObject(raw)
                    when {
                        obj.has("total_count") -> obj.optLong("total_count")
                        obj.has("${endpoint}_count") -> obj.optLong("${endpoint}_count")
                        else -> null
                    }
                }.getOrNull()
                CustomConnectionsResponse(users = list, totalCount = total)
            }
        }
    }

    suspend fun recordWatchVideo(videoId: String = ""): Result<CustomWatchVideoResult> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("video_id", videoId)
                .put("watched_at", System.currentTimeMillis())
                .toString()
            val req = Request.Builder()
                .url("$base/api/users/watch-video")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val obj = runCatching { JSONObject(raw) }.getOrNull() ?: JSONObject()
                val userObj = obj.optJSONObject("user")
                CustomWatchVideoResult(
                    videosWatchedCount = obj.optInt(
                        "videos_watched_count",
                        userObj?.optInt("videos_watched_count", 0) ?: 0
                    ),
                    targetCount = obj.optInt("target_count", obj.optInt("blue_tick_watch_target", 5)),
                    isVerified = obj.optBoolean(
                        "is_verified",
                        userObj?.optBoolean("is_verified", false) ?: false
                    ),
                    newlyVerified = obj.optBoolean("newly_verified", obj.optBoolean("unlocked", false))
                )
            }
        }
    }

    suspend fun fetchNotifications(): Result<List<AppNotification>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/notifications")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val trimmed = raw.trim()
                val arr = when {
                    trimmed.startsWith("[") -> JSONArray(trimmed)
                    trimmed.startsWith("{") -> {
                        val root = JSONObject(trimmed)
                        root.optJSONArray("notifications")
                            ?: root.optJSONArray("data")
                            ?: JSONArray()
                    }
                    else -> JSONArray()
                }
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        add(parseNotification(item))
                    }
                }
            }
        }
    }

    suspend fun markAllNotificationsRead(): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/notifications/read")
                .withAuth()
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { /* best effort */ }
        }
    }

    suspend fun fetchBlockedUsers(): Result<List<UserProfile>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/users/blocked")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                parseUsersArray(raw, "blocked", "blocked_users", "users", "data")
            }
        }
    }

    suspend fun setBlockUser(
        targetUid: String,
        targetUsername: String,
        blocked: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        val endpoint = if (blocked) "block" else "unblock"
        runCatching {
            val body = JSONObject()
                .put("target_user_id", targetUid)
                .put("user_id", targetUid)
                .put("username", targetUsername.trim().removePrefix("@"))
                .toString()
            val req = Request.Builder()
                .url("$base/api/users/$endpoint")
                .withAuth()
                .post(body.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val err = runCatching { JSONObject(raw).optString("error") }.getOrNull().orEmpty()
                    throw IllegalStateException(err.ifBlank { "Failed to update block status" })
                }
            }
        }
    }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        if (newPassword.length < 6) {
            return@withContext Result.failure(IllegalArgumentException("New password must be at least 6 characters"))
        }
        runCatching {
            val payload = JSONObject()
                .put("current_password", currentPassword)
                .put("new_password", newPassword)
                .toString()
            val req = Request.Builder()
                .url("$base/api/auth/change-password")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                val json = runCatching { JSONObject(raw) }.getOrNull()
                if (!resp.isSuccessful) {
                    val err = json?.optString("error")?.takeIf { it.isNotBlank() }
                        ?: "Could not update password."
                    throw IllegalStateException(err)
                }
                json?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "Password updated securely."
            }
        }
    }

    suspend fun publishPost(post: FeedPost): Result<FeedPost> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("id", post.id)
                .put("author_uid", post.authorUid)
                .put("author_name", post.authorName)
                .put("author_handle", post.authorHandle)
                .put("author_photo_url", post.authorPhotoUrl)
                .put("media_url", post.mediaUrl)
                .put("is_video", post.isVideo)
                .put("caption", post.caption)
                .put("filter_name", post.filterName)
                .put("created_at", post.createdAt)
                .toString()
            val req = Request.Builder()
                .url("$base/api/posts")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val raw = resp.body?.string().orEmpty()
                val obj = runCatching { JSONObject(raw) }.getOrNull()?.let { it.optJSONObject("post") ?: it }
                if (obj != null && obj.has("media_url")) parseFeedPost(obj) else post
            }
        }
    }

    suspend fun fetchFeedPosts(): Result<List<FeedPost>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/posts")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "posts", "data", "items")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val parsed = parseFeedPost(obj)
                        if (parsed.mediaUrl.isNotBlank()) add(parsed)
                    }
                }
            }
        }
    }

    suspend fun publishReel(reel: ReelItem): Result<ReelItem> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("id", reel.id)
                .put("author_uid", reel.authorUid)
                .put("author_name", reel.authorName)
                .put("author_photo_url", reel.authorPhotoUrl)
                .put("video_url", reel.videoUrl)
                .put("caption", reel.caption)
                .put("filter_name", reel.filterName)
                .put("music_title", reel.musicTitle)
                .put("music_artist", reel.musicArtist)
                .put("music_url", reel.musicUrl)
                .put("music_start_ms", reel.musicStartMs)
                .put("music_duration_ms", reel.musicDurationMs)
                .put("music_artwork_url", reel.musicArtworkUrl)
                .put("created_at", reel.createdAt)
                .toString()
            val req = Request.Builder()
                .url("$base/api/reels")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val raw = resp.body?.string().orEmpty()
                val obj = runCatching { JSONObject(raw) }.getOrNull()?.let { it.optJSONObject("reel") ?: it }
                if (obj != null && obj.has("video_url")) parseReelItem(obj) else reel
            }
        }
    }

    suspend fun fetchReels(): Result<List<ReelItem>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/reels")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "reels", "data", "items")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val parsed = parseReelItem(obj)
                        if (parsed.videoUrl.isNotBlank()) add(parsed)
                    }
                }
            }
        }
    }

    suspend fun publishStory(story: StoryItem): Result<StoryItem> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("id", story.id)
                .put("author_uid", story.authorUid)
                .put("author_name", story.authorName)
                .put("author_handle", story.authorHandle)
                .put("author_photo_url", story.authorPhotoUrl)
                .put("media_url", story.mediaUrl)
                .put("is_video", story.isVideo)
                .put("caption", story.caption)
                .put("filter_name", story.filterName)
                .put("audience", story.audience)
                .put("music_title", story.musicTitle)
                .put("music_artist", story.musicArtist)
                .put("music_url", story.musicUrl)
                .put("music_start_ms", story.musicStartMs)
                .put("music_duration_ms", story.musicDurationMs)
                .put("music_artwork_url", story.musicArtworkUrl)
                .put("created_at", story.createdAt)
                .put("expires_at", story.expiresAt)
                .toString()
            val req = Request.Builder()
                .url("$base/api/stories")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val raw = resp.body?.string().orEmpty()
                val obj = runCatching { JSONObject(raw) }.getOrNull()?.let { it.optJSONObject("story") ?: it }
                if (obj != null && obj.has("media_url")) parseStoryItem(obj) else story
            }
        }
    }

    suspend fun fetchStories(): Result<List<StoryItem>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Custom server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base/api/stories")
                .withAuth()
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "stories", "data", "items")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val parsed = parseStoryItem(obj)
                        if (parsed.mediaUrl.isNotBlank()) add(parsed)
                    }
                }
            }
        }
    }

    private fun extractJsonArray(raw: String, vararg keys: String): JSONArray {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                keys.firstNotNullOfOrNull { root.optJSONArray(it) } ?: JSONArray()
            }
            else -> JSONArray()
        }
    }

    private fun parseFeedPost(obj: JSONObject): FeedPost {
        val uid = obj.optString("author_uid").ifBlank { obj.optString("user_id") }.trim()
        val handle = obj.optString("author_handle").ifBlank { obj.optString("username") }.trim().removePrefix("@")
        val name = UserIdentityPolicy.safePublicDisplayName(
            obj.optString("author_name").ifBlank { obj.optString("full_name") }.trim(),
            handle
        )
        return FeedPost(
            id = obj.optString("id").trim(),
            authorUid = uid,
            supabaseUserId = uid,
            authorName = name,
            authorHandle = handle,
            authorPhotoUrl = obj.optString("author_photo_url").ifBlank { obj.optString("avatar_url") }.trim(),
            mediaUrl = obj.optString("media_url").trim(),
            isVideo = obj.optBoolean("is_video", false),
            caption = obj.optString("caption").trim(),
            filterName = obj.optString("filter_name").ifBlank { "Original" },
            createdAt = obj.optLong("created_at", System.currentTimeMillis())
        )
    }

    private fun parseReelItem(obj: JSONObject): ReelItem {
        val uid = obj.optString("author_uid").ifBlank { obj.optString("user_id") }.trim()
        val handle = obj.optString("author_handle").ifBlank { obj.optString("username") }.trim().removePrefix("@")
        val name = UserIdentityPolicy.safePublicDisplayName(
            obj.optString("author_name").ifBlank { obj.optString("full_name") }.trim(),
            handle
        )
        return ReelItem(
            id = obj.optString("id").trim(),
            authorUid = uid,
            supabaseUserId = uid,
            authorName = name,
            authorPhotoUrl = obj.optString("author_photo_url").ifBlank { obj.optString("avatar_url") }.trim(),
            videoUrl = obj.optString("video_url").ifBlank { obj.optString("media_url") }.trim(),
            caption = obj.optString("caption").trim(),
            filterName = obj.optString("filter_name").ifBlank { "Original" },
            musicTitle = obj.optString("music_title").trim(),
            musicArtist = obj.optString("music_artist").trim(),
            musicUrl = obj.optString("music_url").trim(),
            musicStartMs = obj.optLong("music_start_ms", 0L),
            musicDurationMs = obj.optLong("music_duration_ms", 30_000L),
            musicArtworkUrl = obj.optString("music_artwork_url").trim(),
            createdAt = obj.optLong("created_at", System.currentTimeMillis())
        )
    }

    private fun parseStoryItem(obj: JSONObject): StoryItem {
        val uid = obj.optString("author_uid").ifBlank { obj.optString("user_id") }.trim()
        val handle = obj.optString("author_handle").ifBlank { obj.optString("username") }.trim().removePrefix("@")
        val name = UserIdentityPolicy.safePublicDisplayName(
            obj.optString("author_name").ifBlank { obj.optString("full_name") }.trim(),
            handle
        )
        val createdAt = obj.optLong("created_at", System.currentTimeMillis())
        return StoryItem(
            id = obj.optString("id").trim(),
            authorUid = uid,
            authorName = name,
            authorHandle = handle,
            authorPhotoUrl = obj.optString("author_photo_url").ifBlank { obj.optString("avatar_url") }.trim(),
            mediaUrl = obj.optString("media_url").trim(),
            isVideo = obj.optBoolean("is_video", false),
            caption = obj.optString("caption").trim(),
            filterName = obj.optString("filter_name").ifBlank { "Original" },
            audience = obj.optString("audience").ifBlank { "PUBLIC" },
            musicTitle = obj.optString("music_title").trim(),
            musicArtist = obj.optString("music_artist").trim(),
            musicUrl = obj.optString("music_url").trim(),
            musicStartMs = obj.optLong("music_start_ms", 0L),
            musicDurationMs = obj.optLong("music_duration_ms", 30_000L),
            musicArtworkUrl = obj.optString("music_artwork_url").trim(),
            createdAt = createdAt,
            expiresAt = obj.optLong("expires_at", createdAt + 86_400_000L)
        )
    }

    private fun parseUsersArray(raw: String, vararg keys: String): List<UserProfile> {
        val trimmed = raw.trim()
        val arr = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                keys.firstNotNullOfOrNull { root.optJSONArray(it) } ?: JSONArray()
            }
            else -> JSONArray()
        }
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val parsed = parseUserProfile(obj, includeServerFlags = false)
                if (parsed.uid.isNotBlank() || parsed.handle.isNotBlank()) {
                    add(parsed)
                }
            }
        }
    }

    fun parseUserProfile(obj: JSONObject, includeServerFlags: Boolean): UserProfile {
        val id = obj.optString("id")
            .ifBlank { obj.optString("user_id") }
            .ifBlank { obj.optString("uid") }
            .trim()
        val rawUsername = obj.optString("username")
            .ifBlank { obj.optString("handle") }
            .trim()
            .removePrefix("@")
        val rawName = obj.optString("full_name")
            .ifBlank { obj.optString("display_name") }
            .trim()
        val safeName = UserIdentityPolicy.safePublicDisplayName(
            rawName = rawName,
            fallbackHandle = rawUsername
        )
        val rawXfxId = obj.optString("xfx_id")
            .ifBlank { obj.optString("xfxId") }
            .ifBlank { obj.optString("short_code") }
            .trim()
        val normalizedXfxId = when {
            rawXfxId.isBlank() -> ""
            rawXfxId.startsWith("XFX-", ignoreCase = true) -> "XFX-${rawXfxId.substring(4)}"
            rawXfxId.startsWith("XF-", ignoreCase = true) -> "XFX-${rawXfxId.substring(3)}"
            else -> rawXfxId
        }
        val followersCount = if (obj.has("followers_count")) obj.optLong("followers_count", 0L) else -1L
        val followingCount = if (obj.has("following_count")) obj.optLong("following_count", 0L) else -1L

        return UserProfile(
            uid = id.ifBlank { rawUsername },
            displayName = safeName,
            handle = rawUsername,
            // Never expose Gmail/email or phone numbers publicly in UserProfile
            email = "",
            photoUrl = obj.optString("avatar_url").ifBlank { obj.optString("photo_url") }.trim(),
            bio = obj.optString("bio").trim(),
            shortCode = normalizedXfxId,
            xfxId = normalizedXfxId,
            isAdmin = obj.optBoolean("is_admin", false),
            floxersCount = followersCount.coerceAtLeast(0L),
            followingCount = followingCount.coerceAtLeast(0L),
            customFollowersCount = followersCount,
            customFollowingCount = followingCount,
            requireAdForUsernameChange = if (includeServerFlags) {
                obj.optBoolean("require_ad_for_username_change", false)
            } else {
                false
            },
            videosWatchedCount = obj.optInt("videos_watched_count", 0),
            faceVerified = obj.optBoolean("is_verified", obj.optBoolean("face_verified", false)),
            isOnline = obj.optBoolean("is_online", false),
            lastSeen = parseServerTimeMillis(obj.optString("last_seen")),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun parseNotification(obj: JSONObject): AppNotification {
        val rawId = obj.optString("id").ifBlank {
            "${obj.optString("type")}_${obj.optString("actor_id")}_${obj.optLong("created_at", System.currentTimeMillis())}"
        }
        val actorObj = obj.optJSONObject("actor")
        val actorUid = obj.optString("actor_uid")
            .ifBlank { obj.optString("actor_id") }
            .ifBlank { obj.optString("from_user_id") }
            .ifBlank { actorObj?.optString("id").orEmpty() }
            .trim()
        val actorName = obj.optString("actor_name")
            .ifBlank { obj.optString("from_name") }
            .ifBlank { actorObj?.optString("full_name").orEmpty() }
            .trim()
        val actorHandle = obj.optString("actor_handle")
            .ifBlank { obj.optString("from_username") }
            .ifBlank { actorObj?.optString("username").orEmpty() }
            .trim()
            .removePrefix("@")
        val actorPhoto = obj.optString("actor_photo_url")
            .ifBlank { obj.optString("avatar_url") }
            .ifBlank { actorObj?.optString("avatar_url").orEmpty() }
            .trim()
        val rawType = obj.optString("type", "follow").trim().lowercase()
        val mappedType = when (rawType) {
            "flox", "floxer", "follow" -> "follow"
            "flox_back", "follow_back" -> "follow_back"
            "unflox", "unfloxer", "unfollow" -> "unfloxer"
            else -> rawType
        }
        return AppNotification(
            id = rawId,
            recipientUid = obj.optString("recipient_uid").ifBlank { obj.optString("user_id") }.trim(),
            actorUid = actorUid,
            actorName = UserIdentityPolicy.safePublicDisplayName(actorName, actorHandle),
            actorHandle = actorHandle,
            actorPhotoUrl = actorPhoto,
            type = mappedType,
            title = obj.optString("title").trim(),
            body = obj.optString("body").ifBlank { obj.optString("message") }.trim(),
            isRead = obj.optBoolean("is_read", false),
            createdAt = obj.optLong("created_at", System.currentTimeMillis())
        )
    }
}

/** Server timestamps are ISO-8601 strings; returns 0 when missing or unreadable. */
internal fun parseServerTimeMillis(raw: String): Long =
    runCatching { java.time.Instant.parse(raw.trim()).toEpochMilli() }.getOrDefault(0L)
