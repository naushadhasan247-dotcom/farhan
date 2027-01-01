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
                .put("audience", post.audience)
                .put("music_title", post.musicTitle)
                .put("music_artist", post.musicArtist)
                .put("music_url", post.musicUrl)
                .put("music_start_ms", post.musicStartMs)
                .put("music_duration_ms", post.musicDurationMs)
                .put("music_artwork_url", post.musicArtworkUrl)
                .put("location_name", post.locationName)
                .put("location_lat", post.locationLat)
                .put("location_lng", post.locationLng)
                .put("tagged_users", JSONArray(post.taggedUsers))
                .put("hidden_user_uids", JSONArray(post.hiddenUserUids))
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
                        val obj = runCatching { arr.optJSONObject(i) }.getOrNull() ?: continue
                        val parsed = runCatching { parseFeedPost(obj) }.getOrNull() ?: continue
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
                .put("audience", reel.audience)
                .put("music_title", reel.musicTitle)
                .put("music_artist", reel.musicArtist)
                .put("music_url", reel.musicUrl)
                .put("music_start_ms", reel.musicStartMs)
                .put("music_duration_ms", reel.musicDurationMs)
                .put("music_artwork_url", reel.musicArtworkUrl)
                .put("location_name", reel.locationName)
                .put("location_lat", reel.locationLat)
                .put("location_lng", reel.locationLng)
                .put("tagged_users", JSONArray(reel.taggedUsers))
                .put("hidden_user_uids", JSONArray(reel.hiddenUserUids))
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
                        val obj = runCatching { arr.optJSONObject(i) }.getOrNull() ?: continue
                        val parsed = runCatching { parseReelItem(obj) }.getOrNull() ?: continue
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
                .put("location_name", story.locationName)
                .put("location_lat", story.locationLat)
                .put("location_lng", story.locationLng)
                .put("tagged_users", JSONArray(story.taggedUsers))
                .put("hidden_user_uids", JSONArray(story.hiddenUserUids))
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
                        val obj = runCatching { arr.optJSONObject(i) }.getOrNull() ?: continue
                        val parsed = runCatching { parseStoryItem(obj) }.getOrNull() ?: continue
                        if (parsed.mediaUrl.isNotBlank()) add(parsed)
                    }
                }
            }
        }
    }

    private fun safeOptStringList(obj: JSONObject, key: String): List<String> = runCatching {
        when (val raw = obj.opt(key)) {
            is JSONArray -> buildList {
                for (i in 0 until raw.length()) {
                    val v = raw.optString(i).trim()
                    if (v.isNotBlank() && v != "null") add(v)
                }
            }
            is JSONObject -> buildList {
                val keys = raw.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = raw.opt(k)
                    if (v == true || (v is String && v.isNotBlank())) add(k)
                }
            }
            is String -> raw.split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }
            else -> emptyList()
        }
    }.getOrDefault(emptyList())

    private fun safeOptLikesMap(obj: JSONObject, key: String): Map<String, Boolean> = runCatching {
        when (val raw = obj.opt(key)) {
            is JSONObject -> buildMap {
                val keys = raw.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (raw.optBoolean(k, true)) put(k, true)
                }
            }
            is JSONArray -> buildMap {
                for (i in 0 until raw.length()) {
                    val item = raw.optString(i).trim()
                    if (item.isNotBlank() && item != "null") put(item, true)
                }
            }
            else -> emptyMap()
        }
    }.getOrDefault(emptyMap())

    private fun extractJsonArray(raw: String, vararg keys: String): JSONArray = runCatching {
        val trimmed = raw.trim()
        when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                val foundArr = keys.firstNotNullOfOrNull { k ->
                    when (val value = root.opt(k)) {
                        is JSONArray -> value
                        is JSONObject -> JSONArray().apply {
                            val itKeys = value.keys()
                            while (itKeys.hasNext()) {
                                val child = value.optJSONObject(itKeys.next())
                                if (child != null) put(child)
                            }
                        }
                        else -> null
                    }
                }
                foundArr ?: JSONArray()
            }
            else -> JSONArray()
        }
    }.getOrDefault(JSONArray())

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
            locationName = obj.optString("location_name").ifBlank { obj.optString("location") }.trim(),
            locationLat = obj.optDouble("location_lat", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            locationLng = obj.optDouble("location_lng", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            taggedUsers = safeOptStringList(obj, "tagged_users"),
            hiddenUserUids = safeOptStringList(obj, "hidden_user_uids"),
            likes = safeOptLikesMap(obj, "likes"),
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
            locationName = obj.optString("location_name").ifBlank { obj.optString("location") }.trim(),
            locationLat = obj.optDouble("location_lat", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            locationLng = obj.optDouble("location_lng", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            taggedUsers = safeOptStringList(obj, "tagged_users"),
            hiddenUserUids = safeOptStringList(obj, "hidden_user_uids"),
            audience = obj.optString("audience").ifBlank { "PUBLIC" },
            likes = safeOptLikesMap(obj, "likes"),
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
            locationName = obj.optString("location_name").ifBlank { obj.optString("location") }.trim(),
            locationLat = obj.optDouble("location_lat", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            locationLng = obj.optDouble("location_lng", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            taggedUsers = safeOptStringList(obj, "tagged_users"),
            hiddenUserUids = safeOptStringList(obj, "hidden_user_uids"),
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
            faceVerificationUrl = obj.optString("face_verification_url").ifBlank { obj.optString("face_photo_url") }.trim(),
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

    suspend fun saveFaceVerification(facePhotoUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Server not configured"))
        runCatching {
            val payload = JSONObject()
                .put("face_verification_url", facePhotoUrl.trim())
                .put("face_photo_url", facePhotoUrl.trim())
                .put("face_verified", true)
                .toString()
            val req = Request.Builder()
                .url("$base/api/users/face-verification")
                .withAuth()
                .post(payload.toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful && resp.code == 404) {
                    val patchReq = Request.Builder()
                        .url("$base/api/users/me")
                        .withAuth()
                        .patch(payload.toRequestBody(jsonMediaType))
                        .build()
                    httpClient.newCall(patchReq).execute().use { pr ->
                        if (!pr.isSuccessful) throw IllegalStateException("HTTP ${pr.code}")
                    }
                } else if (!resp.isSuccessful) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
            }
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> = deleteResource("/api/posts/${URLEncoder.encode(postId, "UTF-8")}")
    suspend fun deleteReel(reelId: String): Result<Unit> = deleteResource("/api/reels/${URLEncoder.encode(reelId, "UTF-8")}")
    suspend fun deleteStory(storyId: String): Result<Unit> = deleteResource("/api/stories/${URLEncoder.encode(storyId, "UTF-8")}")

    private suspend fun deleteResource(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Server not configured"))
        runCatching {
            val req = Request.Builder().url("$base$path").withAuth().delete().build()
            httpClient.newCall(req).execute().use { /* best effort */ }
        }
    }

    suspend fun toggleLikePost(postId: String, liked: Boolean): Result<Unit> =
        postSimpleJson("/api/posts/${URLEncoder.encode(postId, "UTF-8")}/like", JSONObject().put("liked", liked))

    suspend fun toggleLikeReel(reelId: String, liked: Boolean): Result<Unit> =
        postSimpleJson("/api/reels/${URLEncoder.encode(reelId, "UTF-8")}/like", JSONObject().put("liked", liked))

    suspend fun recordStoryView(storyId: String): Result<Unit> =
        postSimpleJson("/api/stories/${URLEncoder.encode(storyId, "UTF-8")}/view", JSONObject())

    suspend fun fetchReelComments(reelId: String): Result<List<com.arshfaris.xflox.model.ReelComment>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(emptyList())
        runCatching {
            val req = Request.Builder()
                .url("$base/api/reels/${URLEncoder.encode(reelId, "UTF-8")}/comments")
                .withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "comments", "data")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            com.arshfaris.xflox.model.ReelComment(
                                id = obj.optString("id"),
                                reelId = reelId,
                                authorUid = obj.optString("author_uid").ifBlank { obj.optString("user_id") },
                                authorName = obj.optString("author_name").ifBlank { obj.optString("full_name") },
                                authorPhotoUrl = obj.optString("author_photo_url").ifBlank { obj.optString("avatar_url") },
                                text = obj.optString("text"),
                                createdAt = obj.optLong("created_at", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun addReelComment(reelId: String, comment: com.arshfaris.xflox.model.ReelComment): Result<Unit> =
        postSimpleJson(
            "/api/reels/${URLEncoder.encode(reelId, "UTF-8")}/comments",
            JSONObject()
                .put("id", comment.id)
                .put("author_uid", comment.authorUid)
                .put("author_name", comment.authorName)
                .put("author_photo_url", comment.authorPhotoUrl)
                .put("text", comment.text)
                .put("created_at", comment.createdAt)
        )

    suspend fun fetchMessages(chatId: String): Result<List<com.arshfaris.xflox.model.ChatMessage>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(emptyList())
        runCatching {
            val req = Request.Builder()
                .url("$base/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages")
                .withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "messages", "data")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val pollOpts = obj.optJSONArray("poll_options")?.let { a ->
                            List(a.length()) { idx -> a.optString(idx) }
                        }.orEmpty()
                        add(
                            com.arshfaris.xflox.model.ChatMessage(
                                id = obj.optString("id"),
                                senderUid = obj.optString("sender_uid").ifBlank { obj.optString("sender_id") },
                                receiverUid = obj.optString("receiver_uid").ifBlank { obj.optString("receiver_id") },
                                text = obj.optString("text"),
                                imageUrl = obj.optString("image_url"),
                                audioUrl = obj.optString("audio_url"),
                                audioDurationSec = obj.optInt("audio_duration_sec", 0),
                                videoUrl = obj.optString("video_url"),
                                replyToId = obj.optString("reply_to_id"),
                                replyToText = obj.optString("reply_to_text"),
                                pollQuestion = obj.optString("poll_question"),
                                pollOptions = pollOpts,
                                pinned = obj.optBoolean("pinned", false),
                                isVanish = obj.optBoolean("is_vanish", false),
                                isRead = obj.optBoolean("is_read", false),
                                createdAt = obj.optLong("created_at", System.currentTimeMillis()),
                                expiresAt = obj.optLong("expires_at", 0L)
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun sendMessage(chatId: String, msg: com.arshfaris.xflox.model.ChatMessage): Result<Unit> =
        postSimpleJson(
            "/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages",
            JSONObject()
                .put("id", msg.id)
                .put("sender_uid", msg.senderUid)
                .put("receiver_uid", msg.receiverUid)
                .put("text", msg.text)
                .put("image_url", msg.imageUrl)
                .put("audio_url", msg.audioUrl)
                .put("audio_duration_sec", msg.audioDurationSec)
                .put("video_url", msg.videoUrl)
                .put("reply_to_id", msg.replyToId)
                .put("reply_to_text", msg.replyToText)
                .put("poll_question", msg.pollQuestion)
                .put("poll_options", JSONArray(msg.pollOptions))
                .put("pinned", msg.pinned)
                .put("is_vanish", msg.isVanish)
                .put("created_at", msg.createdAt)
                .put("expires_at", msg.expiresAt)
        )

    suspend fun setMessageReaction(chatId: String, messageId: String, emoji: String): Result<Unit> =
        postSimpleJson(
            "/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages/${URLEncoder.encode(messageId, "UTF-8")}/reaction",
            JSONObject().put("emoji", emoji)
        )

    suspend fun setMessagePinned(chatId: String, messageId: String, pinned: Boolean): Result<Unit> =
        postSimpleJson(
            "/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages/${URLEncoder.encode(messageId, "UTF-8")}/pin",
            JSONObject().put("pinned", pinned)
        )

    suspend fun deleteMessage(chatId: String, messageId: String): Result<Unit> =
        deleteResource("/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages/${URLEncoder.encode(messageId, "UTF-8")}")

    suspend fun clearChatHistory(chatId: String): Result<Unit> =
        deleteResource("/api/chats/${URLEncoder.encode(chatId, "UTF-8")}/messages")

    suspend fun startCall(call: com.arshfaris.xflox.model.CallSession): Result<Unit> =
        postSimpleJson(
            "/api/calls",
            JSONObject()
                .put("call_id", call.callId)
                .put("chat_id", call.chatId)
                .put("channel_name", call.channelName)
                .put("caller_uid", call.callerUid)
                .put("caller_name", call.callerName)
                .put("caller_photo_url", call.callerPhotoUrl)
                .put("callee_uid", call.calleeUid)
                .put("callee_name", call.calleeName)
                .put("callee_photo_url", call.calleePhotoUrl)
                .put("is_video", call.videoCall)
                .put("status", call.status)
                .put("provider", call.provider)
                .put("created_at", call.createdAt)
        )

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> =
        postSimpleJson(
            "/api/calls/${URLEncoder.encode(callId, "UTF-8")}/status",
            JSONObject().put("status", status)
        )

    suspend fun fetchAppUpdateConfig(): Result<com.arshfaris.xflox.model.AppUpdateConfig?> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(null)
        runCatching {
            val req = Request.Builder().url("$base/api/app/update-config").withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val obj = JSONObject(resp.body?.string().orEmpty()).let { it.optJSONObject("config") ?: it }
                com.arshfaris.xflox.model.AppUpdateConfig(
                    minRequiredVersionCode = obj.optInt("min_required_version_code", 1),
                    latestVersionCode = obj.optInt("latest_version_code", 1),
                    latestVersionName = obj.optString("latest_version_name", "1.0"),
                    forceUpdate = obj.optBoolean("force_update", false),
                    updateTitle = obj.optString("update_title", "New Xflox Update Available"),
                    releaseNotes = obj.optString("release_notes", ""),
                    updateUrl = obj.optString("update_url", ""),
                    apkDownloadUrl = obj.optString("apk_download_url", ""),
                    source = "CUSTOM_SERVER",
                    githubRepo = obj.optString("github_repo", ""),
                    updatedAt = obj.optLong("updated_at", 0L)
                )
            }
        }
    }

    suspend fun fetchMyApps(): Result<List<com.arshfaris.xflox.model.MyAppListing>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(emptyList())
        runCatching {
            val req = Request.Builder().url("$base/api/store/apps").withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "apps", "data")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val shots = obj.optJSONArray("screenshot_urls")?.let { a ->
                            List(a.length()) { idx -> a.optString(idx) }
                        }.orEmpty()
                        add(
                            com.arshfaris.xflox.model.MyAppListing(
                                id = obj.optString("id"),
                                name = obj.optString("name"),
                                tagline = obj.optString("tagline"),
                                description = obj.optString("description"),
                                versionName = obj.optString("version_name", "1.0"),
                                fileSizeLabel = obj.optString("file_size_label"),
                                category = obj.optString("category", "App"),
                                ratingLabel = obj.optString("rating_label", "5.0"),
                                iconUrl = obj.optString("icon_url"),
                                screenshotUrls = shots,
                                apkUrl = obj.optString("apk_url"),
                                packageName = obj.optString("package_name"),
                                updatedAt = obj.optLong("updated_at", 0L)
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun publishMyApp(app: com.arshfaris.xflox.model.MyAppListing): Result<Unit> =
        postSimpleJson(
            "/api/store/apps",
            JSONObject()
                .put("id", app.id)
                .put("name", app.name)
                .put("tagline", app.tagline)
                .put("description", app.description)
                .put("version_name", app.versionName)
                .put("file_size_label", app.fileSizeLabel)
                .put("category", app.category)
                .put("rating_label", app.ratingLabel)
                .put("icon_url", app.iconUrl)
                .put("screenshot_urls", JSONArray(app.screenshotUrls))
                .put("apk_url", app.apkUrl)
                .put("package_name", app.packageName)
                .put("updated_at", app.updatedAt)
        )

    suspend fun deleteMyApp(appId: String): Result<Unit> =
        deleteResource("/api/store/apps/${URLEncoder.encode(appId, "UTF-8")}")

    suspend fun fetchLiveRooms(): Result<List<com.arshfaris.xflox.model.LiveRoom>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(emptyList())
        runCatching {
            val req = Request.Builder().url("$base/api/live-rooms").withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "rooms", "data")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            com.arshfaris.xflox.model.LiveRoom(
                                id = obj.optString("id"),
                                title = obj.optString("title"),
                                hostUid = obj.optString("host_uid"),
                                hostName = obj.optString("host_name"),
                                hostPhotoUrl = obj.optString("host_photo_url"),
                                channelName = obj.optString("channel_name"),
                                videoRoom = obj.optBoolean("video_room", false),
                                createdAt = obj.optLong("created_at", System.currentTimeMillis()),
                                lastReaction = obj.optString("last_reaction")
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun createLiveRoom(room: com.arshfaris.xflox.model.LiveRoom): Result<Unit> =
        postSimpleJson(
            "/api/live-rooms",
            JSONObject()
                .put("id", room.id)
                .put("title", room.title)
                .put("host_uid", room.hostUid)
                .put("host_name", room.hostName)
                .put("host_photo_url", room.hostPhotoUrl)
                .put("channel_name", room.channelName)
                .put("video_room", room.videoRoom)
        )

    suspend fun submitSupportTicket(ticket: com.arshfaris.xflox.model.SupportTicket): Result<Unit> =
        postSimpleJson(
            "/api/support/tickets",
            JSONObject()
                .put("id", ticket.id)
                .put("uid", ticket.uid)
                .put("display_name", ticket.displayName)
                .put("category", ticket.category)
                .put("subject", ticket.subject)
                .put("message", ticket.message)
                .put("created_at", ticket.createdAt)
        )

    suspend fun sendSupportChat(targetUid: String, msg: com.arshfaris.xflox.model.SupportChatMessage): Result<Unit> =
        postSimpleJson(
            "/api/support/chat/${URLEncoder.encode(targetUid, "UTF-8")}",
            JSONObject()
                .put("id", msg.id)
                .put("sender_uid", msg.senderUid)
                .put("sender_name", msg.senderName)
                .put("is_admin", msg.isAdmin)
                .put("text", msg.text)
                .put("attachment_url", msg.attachmentUrl)
                .put("created_at", msg.createdAt)
        )

    suspend fun updatePresence(isOnline: Boolean): Result<Unit> =
        postSimpleJson("/api/users/presence", JSONObject().put("is_online", isOnline).put("last_seen", System.currentTimeMillis()))

    suspend fun setUserSuspended(targetUid: String, suspended: Boolean): Result<Unit> =
        postSimpleJson("/api/admin/users/${URLEncoder.encode(targetUid, "UTF-8")}/suspend", JSONObject().put("is_suspended", suspended))

    suspend fun setUserVerified(targetUid: String, verified: Boolean): Result<Unit> =
        postSimpleJson("/api/admin/users/${URLEncoder.encode(targetUid, "UTF-8")}/verify", JSONObject().put("is_verified", verified))

    suspend fun saveUserNote(note: com.arshfaris.xflox.model.UserNote): Result<Unit> =
        postSimpleJson(
            "/api/notes",
            JSONObject()
                .put("id", note.id)
                .put("uid", note.uid)
                .put("text", note.text)
                .put("music_label", note.musicLabel)
                .put("expires_at", note.expiresAt)
        )

    suspend fun recordProfileVisit(viewedUid: String): Result<Unit> =
        postSimpleJson("/api/users/${URLEncoder.encode(viewedUid, "UTF-8")}/visit", JSONObject())

    suspend fun fetchActiveDevices(): Result<List<ActiveDeviceSession>> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.success(emptyList())
        runCatching {
            val req = Request.Builder().url("$base/api/auth/devices").withAuth().get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = extractJsonArray(resp.body?.string().orEmpty(), "devices", "sessions", "data")
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(
                            ActiveDeviceSession(
                                id = obj.optString("id"),
                                deviceName = obj.optString("device_name", "Android Device"),
                                deviceModel = obj.optString("device_model"),
                                osVersion = obj.optString("os_version"),
                                appVersion = obj.optString("app_version"),
                                ipMasked = obj.optString("ip_masked"),
                                lastActiveAt = obj.optLong("last_active_at", 0L),
                                isCurrent = obj.optBoolean("is_current", false)
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun revokeDevice(deviceId: String): Result<Unit> =
        deleteResource("/api/auth/devices/${URLEncoder.encode(deviceId, "UTF-8")}")

    private suspend fun postSimpleJson(path: String, jsonBody: JSONObject): Result<Unit> = withContext(Dispatchers.IO) {
        val base = baseUrl() ?: return@withContext Result.failure(IllegalStateException("Server not configured"))
        runCatching {
            val req = Request.Builder()
                .url("$base$path")
                .withAuth()
                .post(jsonBody.toString().toRequestBody(jsonMediaType))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful && resp.code != 404) {
                    throw IllegalStateException("HTTP ${resp.code}")
                }
            }
        }
    }
}

/** Server timestamps are ISO-8601 strings; returns 0 when missing or unreadable. */
internal fun parseServerTimeMillis(raw: String): Long =
    runCatching { java.time.Instant.parse(raw.trim()).toEpochMilli() }.getOrDefault(0L)
