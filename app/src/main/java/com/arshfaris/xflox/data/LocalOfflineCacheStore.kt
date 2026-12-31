package com.arshfaris.xflox.data

import android.content.Context
import com.arshfaris.xflox.model.ChatMessage
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Lightweight on-device JSON disk cache so users can open Xflox offline,
 * read past chats, and browse cached profiles/reels immediately while offline.
 */
class LocalOfflineCacheStore(context: Context) {

    private val cacheDir = File(context.applicationContext.filesDir, "xflox_offline_cache").apply {
        mkdirs()
    }

    private fun safeFile(name: String): File {
        val clean = name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(80)
        return File(cacheDir, "$clean.json")
    }

    suspend fun saveUsers(users: List<UserProfile>) = withContext(Dispatchers.IO) {
        if (users.isEmpty()) return@withContext
        runCatching {
            val arr = JSONArray()
            users.take(150).forEach { u ->
                arr.put(
                    JSONObject().apply {
                        put("uid", u.uid)
                        put("displayName", u.displayName)
                        put("handle", u.handle)
                        put("shortCode", u.shortCode)
                        put("photoUrl", u.photoUrl)
                        put("bio", u.bio)
                        put("vipUntil", u.vipUntil)
                        put("faceVerified", u.faceVerified)
                        put("isAdmin", u.isAdmin)
                        put("floxersCount", u.floxersCount)
                        put("showOnlineStatus", u.showOnlineStatus)
                        put("lastSeen", u.lastSeen)
                    }
                )
            }
            safeFile("cached_users").writeText(arr.toString())
        }
    }

    suspend fun loadUsers(): List<UserProfile> = withContext(Dispatchers.IO) {
        val file = safeFile("cached_users")
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(file.readText())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val uid = o.optString("uid")
                    if (uid.isBlank()) continue
                    add(
                        UserProfile(
                            uid = uid,
                            displayName = o.optString("displayName"),
                            handle = o.optString("handle"),
                            shortCode = o.optString("shortCode"),
                            photoUrl = o.optString("photoUrl"),
                            bio = o.optString("bio"),
                            vipUntil = o.optLong("vipUntil", 0L),
                            faceVerified = o.optBoolean("faceVerified", false),
                            isAdmin = o.optBoolean("isAdmin", false),
                            floxersCount = o.optLong("floxersCount", 0L),
                            showOnlineStatus = o.optBoolean("showOnlineStatus", true),
                            lastSeen = o.optLong("lastSeen", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveReels(reels: List<ReelItem>) = withContext(Dispatchers.IO) {
        if (reels.isEmpty()) return@withContext
        runCatching {
            val arr = JSONArray()
            reels.take(100).forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("authorUid", r.authorUid)
                        put("supabaseUserId", r.supabaseUserId)
                        put("authorName", r.authorName)
                        put("authorPhotoUrl", r.authorPhotoUrl)
                        put("videoUrl", r.videoUrl)
                        put("caption", r.caption)
                        put("filterName", r.filterName)
                        put("musicTitle", r.musicTitle)
                        put("musicArtist", r.musicArtist)
                        put("musicUrl", r.musicUrl)
                        put("musicArtworkUrl", r.musicArtworkUrl)
                        put("createdAt", r.createdAt)
                    }
                )
            }
            safeFile("cached_reels").writeText(arr.toString())
        }
    }

    suspend fun loadReels(): List<ReelItem> = withContext(Dispatchers.IO) {
        val file = safeFile("cached_reels")
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(file.readText())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    add(
                        ReelItem(
                            id = id,
                            authorUid = o.optString("authorUid"),
                            supabaseUserId = o.optString("supabaseUserId"),
                            authorName = o.optString("authorName"),
                            authorPhotoUrl = o.optString("authorPhotoUrl"),
                            videoUrl = o.optString("videoUrl"),
                            caption = o.optString("caption"),
                            filterName = o.optString("filterName", "Original"),
                            musicTitle = o.optString("musicTitle"),
                            musicArtist = o.optString("musicArtist"),
                            musicUrl = o.optString("musicUrl"),
                            musicArtworkUrl = o.optString("musicArtworkUrl"),
                            createdAt = o.optLong("createdAt", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveChatMessages(chatId: String, messages: List<ChatMessage>) = withContext(Dispatchers.IO) {
        if (chatId.isBlank()) return@withContext
        runCatching {
            val file = safeFile("chat_$chatId")
            if (messages.isEmpty()) {
                if (file.exists()) file.delete()
                return@runCatching
            }
            val arr = JSONArray()
            messages.takeLast(120).forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("senderUid", m.senderUid)
                        put("receiverUid", m.receiverUid)
                        put("text", m.text)
                        put("imageUrl", m.imageUrl)
                        put("audioUrl", m.audioUrl)
                        put("audioDurationSec", m.audioDurationSec)
                        put("videoUrl", m.videoUrl)
                        put("createdAt", m.createdAt)
                        put("replyToId", m.replyToId)
                        put("replyToText", m.replyToText)
                        put("pinned", m.pinned)
                    }
                )
            }
            file.writeText(arr.toString())
        }
    }

    suspend fun clearChatMessages(chatId: String) = withContext(Dispatchers.IO) {
        if (chatId.isBlank()) return@withContext
        runCatching {
            val file = safeFile("chat_$chatId")
            if (file.exists()) file.delete()
        }
    }

    suspend fun removeChatMessage(chatId: String, msgId: String) = withContext(Dispatchers.IO) {
        if (chatId.isBlank() || msgId.isBlank()) return@withContext
        runCatching {
            val remaining = loadChatMessages(chatId).filterNot { it.id == msgId }
            saveChatMessages(chatId, remaining)
        }
    }

    suspend fun loadChatMessages(chatId: String): List<ChatMessage> = withContext(Dispatchers.IO) {
        if (chatId.isBlank()) return@withContext emptyList()
        val file = safeFile("chat_$chatId")
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(file.readText())
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    add(
                        ChatMessage(
                            id = id,
                            senderUid = o.optString("senderUid"),
                            receiverUid = o.optString("receiverUid"),
                            text = o.optString("text"),
                            imageUrl = o.optString("imageUrl"),
                            audioUrl = o.optString("audioUrl"),
                            audioDurationSec = o.optInt("audioDurationSec", 0),
                            videoUrl = o.optString("videoUrl"),
                            createdAt = o.optLong("createdAt", 0L),
                            replyToId = o.optString("replyToId"),
                            replyToText = o.optString("replyToText"),
                            pinned = o.optBoolean("pinned", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
