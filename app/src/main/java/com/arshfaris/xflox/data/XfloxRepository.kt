package com.arshfaris.xflox.data

import android.content.Context
import android.util.Log
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.AdWatcherLog
import com.arshfaris.xflox.model.AppUpdateConfig
import com.arshfaris.xflox.model.CallSession
import com.arshfaris.xflox.model.ChatMessage
import com.arshfaris.xflox.model.ChatSettings
import com.arshfaris.xflox.model.FeedPost
import com.arshfaris.xflox.model.LiveRoom
import com.arshfaris.xflox.model.LiveRoomParticipant
import com.arshfaris.xflox.model.MyAppListing
import com.arshfaris.xflox.model.ProgressiveVipTickPolicy
import com.arshfaris.xflox.model.ReelComment
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.SavedCollectionItem
import com.arshfaris.xflox.model.SecurityQuestionRecord
import com.arshfaris.xflox.model.StoryItem
import com.arshfaris.xflox.model.SupportChatMessage
import com.arshfaris.xflox.model.SupportTicket
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.VaultRecoveryPayload
import com.arshfaris.xflox.model.computeChatId
import com.arshfaris.xflox.model.effectiveXfxId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Pure self-owned backend repository for X Flox.
 * Routes all data operations strictly through BuildConfig.CUSTOM_SERVER_URL
 * (Render + Neon PostgreSQL) with reactive in-memory StateFlows.
 * (BuildConfig.CUSTOM_SERVER_URL / Render + Neon PostgreSQL).
 */
class XfloxRepository(private val appContext: Context? = null) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionStore = appContext?.let { SessionStore(it) }
    val backendApi = CustomBackendApiClient(
        tokenProvider = { sessionStore?.currentSessionOrNull()?.accessToken.orEmpty() }
    )

    @Volatile
    private var activeUserId: String = ""

    @Volatile
    private var activeUserEmail: String = ""

    @Volatile
    private var activeUserIsAdmin: Boolean = false

    private val usersFlow = MutableStateFlow<List<UserProfile>>(emptyList())
    private val floxersMap = ConcurrentHashMap<String, MutableStateFlow<Set<String>>>()
    private val floxingMap = ConcurrentHashMap<String, MutableStateFlow<Set<String>>>()
    private val blockedMap = ConcurrentHashMap<String, MutableStateFlow<Set<String>>>()
    private val closeFriendsMap = ConcurrentHashMap<String, MutableStateFlow<Set<String>>>()
    private val chatSettingsMap = ConcurrentHashMap<String, MutableStateFlow<ChatSettings>>()
    private val messagesMap = ConcurrentHashMap<String, MutableStateFlow<List<ChatMessage>>>()
    private val reelsFlow = MutableStateFlow<List<ReelItem>>(emptyList())
    private val reelCommentsMap = ConcurrentHashMap<String, MutableStateFlow<List<ReelComment>>>()
    private val postsFlow = MutableStateFlow<List<FeedPost>>(emptyList())
    private val storiesFlow = MutableStateFlow<List<StoryItem>>(emptyList())
    private val callsFlow = MutableStateFlow<List<CallSession>>(emptyList())
    private val adWatchLogsFlow = MutableStateFlow<List<AdWatcherLog>>(emptyList())
    private val supportTicketsFlow = MutableStateFlow<List<SupportTicket>>(emptyList())
    private val supportChatsFlow = MutableStateFlow<Map<String, List<SupportChatMessage>>>(emptyMap())
    private val savedItemsMap = ConcurrentHashMap<String, MutableStateFlow<Map<String, SavedCollectionItem>>>()
    private val vaultRecoveryMap = ConcurrentHashMap<String, MutableStateFlow<VaultRecoveryPayload>>()
    private val updateConfigFlow = MutableStateFlow(AppUpdateConfig(source = "CUSTOM_SERVER"))
    private val liveRoomsFlow = MutableStateFlow<List<LiveRoom>>(emptyList())
    private val myAppsFlow = MutableStateFlow<List<MyAppListing>>(emptyList())
    private val myAppsFeedUrlFlow = MutableStateFlow("")

    fun setActiveSession(userId: String, email: String = "") {
        activeUserId = userId.trim()
        activeUserEmail = email.trim().lowercase()
        if (AppConfig.isFounderAdminEmail(activeUserEmail)) {
            activeUserIsAdmin = true
        }
    }

    fun setActiveUserIsAdmin(isAdmin: Boolean) {
        activeUserIsAdmin = isAdmin || AppConfig.isFounderAdminEmail(activeUserEmail)
    }

    private fun currentUid(): String =
        activeUserId.ifBlank { sessionStore?.currentSessionOrNull()?.userId.orEmpty() }

    private fun currentEmail(): String =
        activeUserEmail.ifBlank { sessionStore?.currentSessionOrNull()?.email.orEmpty() }

    private fun isCurrentFounderAdmin(): Boolean =
        activeUserIsAdmin || AppConfig.isFounderAdminEmail(currentEmail())

    private fun currentProfileOrNull(): UserProfile? {
        val uid = currentUid()
        return usersFlow.value.firstOrNull { it.uid == uid }
    }

    private fun upsertUserLocally(profile: UserProfile) {
        val current = usersFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.uid == profile.uid }
        if (idx >= 0) current[idx] = profile else current.add(0, profile)
        usersFlow.value = current
    }

    suspend fun ensureAuthenticatedUserProfile(
        session: AuthSession
    ): Result<UserProfile> = runCatching {
        setActiveSession(session.userId, session.email)
        val fromServer = backendApi.fetchMyProfile().getOrNull()
        val resolved = fromServer ?: UserProfile(
            uid = session.userId,
            displayName = UserIdentityPolicy.safePublicDisplayName(
                rawName = session.displayName,
                fallbackHandle = session.username,
                knownEmail = session.email
            ),
            handle = session.username.ifBlank {
                UserIdentityPolicy.generateReadableUsername(session.displayName, session.userId)
            },
            email = "",
            photoUrl = session.avatarUrl,
            xfxId = session.xfxId,
            shortCode = session.xfxId,
            isAdmin = AppConfig.isFounderAdminEmail(session.email),
            faceVerified = session.faceVerified,
            faceVerificationUrl = session.faceVerificationUrl,
            requireAdForUsernameChange = session.requireAdForUsernameChange,
            isOnline = true,
            updatedAt = System.currentTimeMillis()
        )
        upsertUserLocally(resolved)
        resolved
    }

    suspend fun markUserFaceVerified(
        uid: String,
        facePhotoUrl: String = ""
    ): Result<Unit> = runCatching {
        if (facePhotoUrl.isNotBlank()) {
            backendApi.saveFaceVerification(facePhotoUrl).getOrThrow()
        }
        val existing = usersFlow.value.firstOrNull { it.uid == uid }
        if (existing != null) {
            upsertUserLocally(
                existing.copy(
                    faceVerified = true,
                    faceVerificationUrl = facePhotoUrl.ifBlank { existing.faceVerificationUrl },
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun checkUsernameAvailable(rawUsername: String, myUid: String): Result<Boolean> = runCatching {
        val clean = UserIdentityPolicy.sanitizeUsername(rawUsername)
        if (clean.length < 3) return@runCatching false
        val serverMatches = backendApi.searchUsers(clean).getOrDefault(emptyList())
        serverMatches.none {
            it.uid != myUid && it.handle.trim().removePrefix("@").equals(clean, ignoreCase = true)
        }
    }

    suspend fun updateFullProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String? = null
    ): Result<Unit> = runCatching {
        val cleanName = displayName.trim()
        val cleanHandle = UserIdentityPolicy.sanitizeUsername(username)
        val validationErr = UserIdentityPolicy.validatePublicNameOrUsername(
            displayName = cleanName,
            rawUsername = cleanHandle,
            email = currentEmail()
        )
        if (validationErr != null) throw IllegalArgumentException(validationErr)

        val updated = backendApi.updateMyProfile(
            fullName = cleanName,
            username = cleanHandle,
            bio = bio.trim(),
            avatarUrl = photoUrl
        ).getOrElse {
            val uid = currentUid()
            val cur = currentProfileOrNull() ?: UserProfile(uid = uid)
            cur.copy(
                displayName = cleanName,
                handle = cleanHandle,
                bio = bio.trim(),
                photoUrl = photoUrl?.ifBlank { cur.photoUrl } ?: cur.photoUrl,
                updatedAt = System.currentTimeMillis()
            )
        }
        upsertUserLocally(updated)
    }

    suspend fun grantExtraUsernameCredit(): Result<Int> = runCatching {
        val uid = currentUid()
        val cur = currentProfileOrNull() ?: UserProfile(uid = uid)
        val next = cur.extraUsernameCredits + 1
        upsertUserLocally(cur.copy(extraUsernameCredits = next, updatedAt = System.currentTimeMillis()))
        backendApi.notifyAdRewardVerified("admob")
        next
    }

    suspend fun updateProfile(displayName: String, bio: String): Result<Unit> {
        val cur = currentProfileOrNull()
        return updateFullProfile(
            displayName = displayName,
            username = cur?.handle.orEmpty(),
            bio = bio,
            photoUrl = cur?.photoUrl
        )
    }

    fun observeUsers(): Flow<List<UserProfile>> {
        scope.launch {
            backendApi.searchUsers("").onSuccess { list ->
                if (list.isNotEmpty()) {
                    val merged = (list + usersFlow.value)
                        .distinctBy { it.uid.ifBlank { it.handle } }
                    usersFlow.value = merged
                }
            }
        }
        return usersFlow
    }

    fun observeFloxers(uid: String): Flow<Set<String>> =
        floxersMap.getOrPut(uid) { MutableStateFlow(emptySet()) }

    fun observeFloxing(uid: String): Flow<Set<String>> =
        floxingMap.getOrPut(uid) { MutableStateFlow(emptySet()) }

    suspend fun toggleFollow(targetUid: String, currentlyFloxing: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        val myFlow = floxingMap.getOrPut(myUid) { MutableStateFlow(emptySet()) }
        val targetFlow = floxersMap.getOrPut(targetUid) { MutableStateFlow(emptySet()) }
        if (currentlyFloxing) {
            myFlow.value = myFlow.value - targetUid
            targetFlow.value = targetFlow.value - myUid
        } else {
            myFlow.value = myFlow.value + targetUid
            targetFlow.value = targetFlow.value + myUid
        }
        val handleOrId = usersFlow.value.firstOrNull { it.uid == targetUid }?.handle?.ifBlank { targetUid } ?: targetUid
        backendApi.toggleFollow(handleOrId, currentlyFloxing)
    }

    fun observeBlockedUsers(myUid: String): Flow<Set<String>> =
        blockedMap.getOrPut(myUid) { MutableStateFlow(emptySet()) }

    fun observeBlockedByPeer(myUid: String, peerUid: String): Flow<Boolean> =
        blockedMap.getOrPut(peerUid) { MutableStateFlow(emptySet()) }.map { myUid in it }

    suspend fun toggleBlockUser(peerUid: String, currentlyBlocked: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        val flow = blockedMap.getOrPut(myUid) { MutableStateFlow(emptySet()) }
        flow.value = if (currentlyBlocked) flow.value - peerUid else flow.value + peerUid
        val handle = usersFlow.value.firstOrNull { it.uid == peerUid }?.handle.orEmpty()
        backendApi.setBlockUser(peerUid, handle, !currentlyBlocked)
    }

    fun observeChatSettings(chatId: String, uid: String): Flow<ChatSettings> =
        chatSettingsMap.getOrPut(chatId) { MutableStateFlow(ChatSettings(uid = uid)) }

    suspend fun updateChatWallpaper(chatId: String, wallpaperUrl: String): Result<Unit> = runCatching {
        val flow = chatSettingsMap.getOrPut(chatId) { MutableStateFlow(ChatSettings(uid = currentUid())) }
        flow.value = flow.value.copy(wallpaperUrl = wallpaperUrl, updatedAt = System.currentTimeMillis())
    }

    suspend fun updateSelfDestructTimer(chatId: String, seconds: Long): Result<Unit> = runCatching {
        val flow = chatSettingsMap.getOrPut(chatId) { MutableStateFlow(ChatSettings(uid = currentUid())) }
        flow.value = flow.value.copy(selfDestructSeconds = seconds, updatedAt = System.currentTimeMillis())
    }

    suspend fun toggleCallsLocked(chatId: String, locked: Boolean): Result<Unit> = runCatching {
        val flow = chatSettingsMap.getOrPut(chatId) { MutableStateFlow(ChatSettings(uid = currentUid())) }
        flow.value = flow.value.copy(callsLocked = locked, updatedAt = System.currentTimeMillis())
    }

    suspend fun toggleAntiScreenshot(chatId: String, enabled: Boolean): Result<Unit> = runCatching {
        val flow = chatSettingsMap.getOrPut(chatId) { MutableStateFlow(ChatSettings(uid = currentUid())) }
        flow.value = flow.value.copy(antiScreenshot = enabled, updatedAt = System.currentTimeMillis())
    }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> {
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        scope.launch {
            backendApi.fetchMessages(chatId).onSuccess { remote ->
                if (remote.isNotEmpty()) flow.value = remote.sortedBy { it.createdAt }
            }
        }
        return flow
    }

    fun observeLatestMessageForChat(chatId: String): Flow<ChatMessage?> =
        observeMessages(chatId).map { it.lastOrNull() }

    suspend fun sendMessage(
        chatId: String,
        receiverUid: String,
        text: String,
        imageUrl: String = "",
        audioUrl: String = "",
        audioDurationSec: Int = 0,
        videoUrl: String = "",
        replyToId: String = "",
        replyToText: String = "",
        selfDestructSeconds: Long = 0L,
        isVanish: Boolean = false
    ): Result<String> {
        val id = "msg_${UUID.randomUUID()}"
        return sendMessageWithId(
            chatId = chatId,
            messageId = id,
            receiverUid = receiverUid,
            text = text,
            imageUrl = imageUrl,
            audioUrl = audioUrl,
            audioDurationSec = audioDurationSec,
            videoUrl = videoUrl,
            replyToId = replyToId,
            replyToText = replyToText,
            selfDestructSeconds = selfDestructSeconds,
            isVanish = isVanish
        ).map { id }
    }

    suspend fun sendMessageWithId(
        chatId: String,
        messageId: String,
        receiverUid: String,
        text: String,
        imageUrl: String = "",
        audioUrl: String = "",
        audioDurationSec: Int = 0,
        videoUrl: String = "",
        replyToId: String = "",
        replyToText: String = "",
        selfDestructSeconds: Long = 0L,
        isVanish: Boolean = false
    ): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val msg = ChatMessage(
            id = messageId,
            senderUid = currentUid(),
            receiverUid = receiverUid,
            text = text.trim(),
            imageUrl = imageUrl,
            audioUrl = audioUrl,
            audioDurationSec = audioDurationSec,
            videoUrl = videoUrl,
            replyToId = replyToId,
            replyToText = replyToText,
            isVanish = isVanish,
            createdAt = now,
            expiresAt = if (selfDestructSeconds > 0L) now + selfDestructSeconds * 1000L else 0L
        )
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = (flow.value.filterNot { it.id == msg.id } + msg).sortedBy { it.createdAt }
        backendApi.sendMessage(chatId, msg)
    }

    suspend fun exportAllUserChats(myUid: String): Result<Map<String, List<ChatMessage>>> = runCatching {
        messagesMap.entries
            .filter { (chatId, _) -> chatId.contains(myUid) }
            .associate { (chatId, flow) -> chatId to flow.value }
    }

    suspend fun restoreChatMessages(chats: Map<String, List<ChatMessage>>): Result<Int> = runCatching {
        var count = 0
        chats.forEach { (chatId, msgs) ->
            val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
            val merged = (flow.value + msgs).distinctBy { it.id }.sortedBy { it.createdAt }
            flow.value = merged
            count += msgs.size
        }
        count
    }

    suspend fun setMessageReaction(chatId: String, msgId: String, emoji: String): Result<Unit> = runCatching {
        val myUid = currentUid()
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value.map { msg ->
            if (msg.id == msgId) {
                val updated = msg.reactions.toMutableMap()
                if (emoji.isBlank()) updated.remove(myUid) else updated[myUid] = emoji
                msg.copy(reactions = updated)
            } else msg
        }
        backendApi.setMessageReaction(chatId, msgId, emoji)
    }

    suspend fun setMessagePinned(chatId: String, msgId: String, pinned: Boolean): Result<Unit> = runCatching {
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value.map { if (it.id == msgId) it.copy(pinned = pinned) else it }
        backendApi.setMessagePinned(chatId, msgId, pinned)
    }

    suspend fun sendPollMessage(
        chatId: String,
        receiverUid: String,
        question: String,
        options: List<String>
    ): Result<Unit> = runCatching {
        val msg = ChatMessage(
            id = "poll_${UUID.randomUUID()}",
            senderUid = currentUid(),
            receiverUid = receiverUid,
            pollQuestion = question.trim(),
            pollOptions = options.map { it.trim() }.filter { it.isNotBlank() },
            createdAt = System.currentTimeMillis()
        )
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value + msg
        backendApi.sendMessage(chatId, msg)
    }

    suspend fun voteChatPoll(chatId: String, msgId: String, optionIndex: Int): Result<Unit> = runCatching {
        val myUid = currentUid()
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value.map { msg ->
            if (msg.id == msgId) {
                msg.copy(pollVotes = msg.pollVotes + (myUid to optionIndex))
            } else msg
        }
    }

    suspend fun saveFcmToken(uid: String, token: String): Result<Unit> = Result.success(Unit)

    suspend fun deleteMessage(chatId: String, msgId: String): Result<Unit> = runCatching {
        val flow = messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value.filterNot { it.id == msgId }
        backendApi.deleteMessage(chatId, msgId)
    }

    suspend fun clearChatHistory(chatId: String): Result<Unit> = runCatching {
        messagesMap.getOrPut(chatId) { MutableStateFlow(emptyList()) }.value = emptyList()
        backendApi.clearChatHistory(chatId)
    }

    fun observeReels(): Flow<List<ReelItem>> {
        scope.launch {
            backendApi.fetchReels().onSuccess { if (it.isNotEmpty()) reelsFlow.value = it }
        }
        return reelsFlow
    }

    suspend fun publishReel(
        videoUrl: String,
        caption: String,
        filterName: String = "Original",
        musicTitle: String = "",
        musicArtist: String = "",
        musicUrl: String = "",
        musicStartMs: Long = 0L,
        musicDurationMs: Long = 30_000L,
        musicArtworkUrl: String = "",
        locationName: String = "",
        locationLat: Double = 0.0,
        locationLng: Double = 0.0,
        taggedUsers: List<String> = emptyList(),
        hiddenUserUids: List<String> = emptyList(),
        audience: String = "PUBLIC"
    ): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val reel = ReelItem(
            id = "reel_${UUID.randomUUID()}",
            authorUid = currentUid(),
            authorName = cur?.displayName.orEmpty().ifBlank { "Creator" },
            authorPhotoUrl = cur?.photoUrl.orEmpty(),
            videoUrl = videoUrl,
            caption = caption.trim(),
            filterName = filterName,
            musicTitle = musicTitle,
            musicArtist = musicArtist,
            musicUrl = musicUrl,
            musicStartMs = musicStartMs,
            musicDurationMs = musicDurationMs,
            musicArtworkUrl = musicArtworkUrl,
            locationName = locationName,
            locationLat = locationLat,
            locationLng = locationLng,
            taggedUsers = taggedUsers,
            hiddenUserUids = hiddenUserUids,
            audience = audience,
            createdAt = System.currentTimeMillis()
        )
        reelsFlow.value = listOf(reel) + reelsFlow.value
        backendApi.publishReel(reel)
    }

    suspend fun toggleLikeReel(reelId: String, currentlyLiked: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        reelsFlow.value = reelsFlow.value.map { reel ->
            if (reel.id == reelId) {
                val likes = reel.likes.toMutableMap()
                if (currentlyLiked) likes.remove(myUid) else likes[myUid] = true
                reel.copy(likes = likes)
            } else reel
        }
        backendApi.toggleLikeReel(reelId, !currentlyLiked)
    }

    fun observeReelComments(reelId: String): Flow<List<ReelComment>> {
        val flow = reelCommentsMap.getOrPut(reelId) { MutableStateFlow(emptyList()) }
        scope.launch {
            backendApi.fetchReelComments(reelId).onSuccess { if (it.isNotEmpty()) flow.value = it }
        }
        return flow
    }

    suspend fun addReelComment(reelId: String, text: String): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val comment = ReelComment(
            id = "cmt_${UUID.randomUUID()}",
            reelId = reelId,
            authorUid = currentUid(),
            authorName = cur?.displayName.orEmpty().ifBlank { "User" },
            authorPhotoUrl = cur?.photoUrl.orEmpty(),
            text = text.trim(),
            createdAt = System.currentTimeMillis()
        )
        val flow = reelCommentsMap.getOrPut(reelId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value + comment
        backendApi.addReelComment(reelId, comment)
    }

    fun observeFeedPosts(): Flow<List<FeedPost>> {
        scope.launch {
            backendApi.fetchFeedPosts().onSuccess { if (it.isNotEmpty()) postsFlow.value = it }
        }
        return postsFlow
    }

    suspend fun publishFeedPost(
        mediaUrl: String,
        isVideo: Boolean,
        caption: String,
        filterName: String = "Original",
        audience: String = "PUBLIC",
        musicTitle: String = "",
        musicArtist: String = "",
        musicUrl: String = "",
        musicStartMs: Long = 0L,
        musicDurationMs: Long = 30_000L,
        musicArtworkUrl: String = "",
        locationName: String = "",
        locationLat: Double = 0.0,
        locationLng: Double = 0.0,
        taggedUsers: List<String> = emptyList(),
        hiddenUserUids: List<String> = emptyList()
    ): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val post = FeedPost(
            id = "post_${UUID.randomUUID()}",
            authorUid = currentUid(),
            authorName = cur?.displayName.orEmpty().ifBlank { "Creator" },
            authorHandle = cur?.handle.orEmpty(),
            authorPhotoUrl = cur?.photoUrl.orEmpty(),
            mediaUrl = mediaUrl,
            isVideo = isVideo,
            caption = caption.trim(),
            filterName = filterName,
            audience = audience,
            musicTitle = musicTitle,
            musicArtist = musicArtist,
            musicUrl = musicUrl,
            musicStartMs = musicStartMs,
            musicDurationMs = musicDurationMs,
            musicArtworkUrl = musicArtworkUrl,
            locationName = locationName,
            locationLat = locationLat,
            locationLng = locationLng,
            taggedUsers = taggedUsers,
            hiddenUserUids = hiddenUserUids,
            createdAt = System.currentTimeMillis()
        )
        postsFlow.value = listOf(post) + postsFlow.value
        backendApi.publishPost(post)
    }

    suspend fun deleteReel(reelId: String): Result<Unit> = runCatching {
        reelsFlow.value = reelsFlow.value.filterNot { it.id == reelId }
        backendApi.deleteReel(reelId)
    }

    suspend fun deleteFeedPost(postId: String): Result<Unit> = runCatching {
        postsFlow.value = postsFlow.value.filterNot { it.id == postId }
        backendApi.deletePost(postId)
    }

    suspend fun deleteStory(storyId: String): Result<Unit> = runCatching {
        storiesFlow.value = storiesFlow.value.filterNot { it.id == storyId }
        backendApi.deleteStory(storyId)
    }

    suspend fun toggleLikeFeedPost(postId: String, currentlyLiked: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        postsFlow.value = postsFlow.value.map { post ->
            if (post.id == postId) {
                val likes = post.likes.toMutableMap()
                if (currentlyLiked) likes.remove(myUid) else likes[myUid] = true
                post.copy(likes = likes)
            } else post
        }
        backendApi.toggleLikePost(postId, !currentlyLiked)
    }

    fun observeIncomingCalls(myUid: String): Flow<CallSession?> =
        callsFlow.map { list ->
            list.firstOrNull { it.calleeUid == myUid && it.status == "ringing" }
        }

    fun observeMissedCalls(myUid: String): Flow<List<CallSession>> =
        callsFlow.map { list ->
            list.filter { it.calleeUid == myUid && it.status == "missed" }
        }

    fun observeCallHistory(myUid: String): Flow<List<CallSession>> =
        callsFlow.map { list ->
            list.filter { it.callerUid == myUid || it.calleeUid == myUid }
                .sortedByDescending { it.createdAt }
        }

    fun observeCallSession(callId: String): Flow<CallSession?> =
        callsFlow.map { list -> list.firstOrNull { it.callId == callId } }

    suspend fun startCall(
        calleeUid: String,
        calleeName: String,
        calleePhotoUrl: String,
        videoCall: Boolean,
        provider: String = "agora"
    ): Result<CallSession> = runCatching {
        val myUid = currentUid()
        val cur = currentProfileOrNull()
        val callId = "call_${UUID.randomUUID()}"
        val session = CallSession(
            callId = callId,
            chatId = computeChatId(myUid, calleeUid),
            channelName = "xfx_$callId",
            callerUid = myUid,
            callerName = cur?.displayName.orEmpty().ifBlank { "X Flox User" },
            callerPhotoUrl = cur?.photoUrl.orEmpty(),
            calleeUid = calleeUid,
            calleeName = calleeName,
            calleePhotoUrl = calleePhotoUrl,
            videoCall = videoCall,
            status = "ringing",
            provider = provider,
            createdAt = System.currentTimeMillis()
        )
        callsFlow.value = listOf(session) + callsFlow.value
        backendApi.startCall(session)
        session
    }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> = runCatching {
        callsFlow.value = callsFlow.value.map {
            if (it.callId == callId) it.copy(status = status) else it
        }
        backendApi.updateCallStatus(callId, status)
    }

    suspend fun setAccountType(accountType: String): Result<Unit> = runCatching {
        val cur = currentProfileOrNull() ?: return@runCatching
        upsertUserLocally(cur.copy(accountType = accountType, updatedAt = System.currentTimeMillis()))
    }

    suspend fun setUserSuspended(targetUid: String, suspended: Boolean): Result<Unit> = runCatching {
        if (!isCurrentFounderAdmin()) throw SecurityException("Admin access required.")
        usersFlow.value = usersFlow.value.map {
            if (it.uid == targetUid) it.copy(isSuspended = suspended) else it
        }
        backendApi.setUserSuspended(targetUid, suspended)
    }

    suspend fun setUserYellowTick(targetUid: String, enabled: Boolean): Result<Unit> = runCatching {
        if (!isCurrentFounderAdmin()) throw SecurityException("Admin access required.")
        val until = if (enabled) System.currentTimeMillis() + 365L * 86_400_000L else 0L
        adminSetVipUntilMs(targetUid, until).getOrThrow()
    }

    suspend fun adminSetVipUntilMs(targetUid: String, vipUntilMs: Long): Result<Unit> = runCatching {
        if (!isCurrentFounderAdmin()) throw SecurityException("Admin access required.")
        usersFlow.value = usersFlow.value.map {
            if (it.uid == targetUid) it.copy(vipUntil = vipUntilMs) else it
        }
        backendApi.setUserVerified(targetUid, vipUntilMs > System.currentTimeMillis())
    }

    suspend fun recordAdWatchAndUpdateVip(
        adNetworkName: String = "AdMob"
    ): Result<AdWatcherLog> = runCatching {
        val myUid = currentUid()
        val cur = currentProfileOrNull() ?: UserProfile(uid = myUid)
        val reward = ProgressiveVipTickPolicy.computeNextReward(
            currentVipUntilMs = cur.vipUntil,
            adsWatchedBefore = cur.totalVipAdsWatched
        )
        upsertUserLocally(
            cur.copy(
                vipUntil = reward.newVipUntilMs,
                totalVipAdsWatched = reward.newTotalAdsWatched
            )
        )
        val log = AdWatcherLog(
            id = "adlog_${UUID.randomUUID()}",
            uid = myUid,
            displayName = cur.displayName,
            handle = cur.handle,
            shortCode = cur.effectiveXfxId,
            watchedAt = System.currentTimeMillis(),
            totalAdsWatched = reward.newTotalAdsWatched,
            rewardHours = reward.addedHours,
            vipUntilAfter = reward.newVipUntilMs,
            adNetwork = adNetworkName
        )
        adWatchLogsFlow.value = listOf(log) + adWatchLogsFlow.value
        backendApi.notifyAdRewardVerified(adNetworkName)
        log
    }

    fun observeAdWatchLogs(limit: Int = 100): Flow<List<AdWatcherLog>> =
        adWatchLogsFlow.map { it.take(limit) }

    suspend fun submitSupportTicket(
        category: String,
        subject: String,
        message: String
    ): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val ticket = SupportTicket(
            id = "tkt_${UUID.randomUUID()}",
            uid = currentUid(),
            email = currentEmail(),
            displayName = cur?.displayName.orEmpty(),
            category = category,
            subject = subject.trim(),
            message = message.trim(),
            status = "Open",
            createdAt = System.currentTimeMillis()
        )
        supportTicketsFlow.value = listOf(ticket) + supportTicketsFlow.value
        backendApi.submitSupportTicket(ticket)
    }

    fun observeUserSupportTickets(uid: String): Flow<List<SupportTicket>> =
        supportTicketsFlow.map { list -> list.filter { it.uid == uid } }

    fun observeAllSupportTickets(): Flow<List<SupportTicket>> = supportTicketsFlow

    fun observeSupportChat(userUid: String): Flow<List<SupportChatMessage>> =
        supportChatsFlow.map { it[userUid].orEmpty() }

    fun observeAllSupportChats(): Flow<Map<String, List<SupportChatMessage>>> = supportChatsFlow

    suspend fun sendSupportChatMessage(
        userUid: String,
        text: String,
        isAdmin: Boolean,
        attachmentUrl: String = ""
    ): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val msg = SupportChatMessage(
            id = "sup_${UUID.randomUUID()}",
            senderUid = currentUid(),
            senderName = cur?.displayName.orEmpty().ifBlank { if (isAdmin) "X Flox Admin" else "User" },
            senderHandle = cur?.handle.orEmpty(),
            senderEmail = currentEmail(),
            isAdmin = isAdmin,
            text = text.trim(),
            attachmentUrl = attachmentUrl,
            createdAt = System.currentTimeMillis()
        )
        val existing = supportChatsFlow.value[userUid].orEmpty()
        supportChatsFlow.value = supportChatsFlow.value + (userUid to (existing + msg))
        backendApi.sendSupportChat(userUid, msg)
    }

    fun observeActiveStories(): Flow<List<StoryItem>> {
        scope.launch {
            backendApi.fetchStories().onSuccess { if (it.isNotEmpty()) storiesFlow.value = it }
        }
        return storiesFlow.map { list ->
            val now = System.currentTimeMillis()
            list.filter { it.expiresAt > now }
        }
    }

    suspend fun publishStory(
        mediaUrl: String,
        isVideo: Boolean,
        caption: String,
        filterName: String = "Original",
        audience: String = "PUBLIC",
        musicTitle: String = "",
        musicArtist: String = "",
        musicUrl: String = "",
        musicStartMs: Long = 0L,
        musicDurationMs: Long = 30_000L,
        musicArtworkUrl: String = "",
        locationName: String = "",
        locationLat: Double = 0.0,
        locationLng: Double = 0.0,
        taggedUsers: List<String> = emptyList(),
        hiddenUserUids: List<String> = emptyList()
    ): Result<Unit> = runCatching {
        val cur = currentProfileOrNull()
        val now = System.currentTimeMillis()
        val story = StoryItem(
            id = "story_${UUID.randomUUID()}",
            authorUid = currentUid(),
            authorName = cur?.displayName.orEmpty().ifBlank { "Creator" },
            authorHandle = cur?.handle.orEmpty(),
            authorPhotoUrl = cur?.photoUrl.orEmpty(),
            mediaUrl = mediaUrl,
            isVideo = isVideo,
            caption = caption.trim(),
            filterName = filterName,
            audience = audience,
            musicTitle = musicTitle,
            musicArtist = musicArtist,
            musicUrl = musicUrl,
            musicStartMs = musicStartMs,
            musicDurationMs = musicDurationMs,
            musicArtworkUrl = musicArtworkUrl,
            locationName = locationName,
            locationLat = locationLat,
            locationLng = locationLng,
            taggedUsers = taggedUsers,
            hiddenUserUids = hiddenUserUids,
            createdAt = now,
            expiresAt = now + 86_400_000L
        )
        storiesFlow.value = listOf(story) + storiesFlow.value
        backendApi.publishStory(story)
    }

    suspend fun recordStoryView(storyId: String): Result<Unit> = runCatching {
        val myUid = currentUid()
        storiesFlow.value = storiesFlow.value.map { story ->
            if (story.id == storyId) {
                story.copy(viewers = story.viewers + (myUid to System.currentTimeMillis()))
            } else story
        }
        backendApi.recordStoryView(storyId)
    }

    fun observeCloseFriends(myUid: String): Flow<Set<String>> =
        closeFriendsMap.getOrPut(myUid) { MutableStateFlow(emptySet()) }

    fun observeCloseFriendAuthorsForMe(myUid: String): Flow<Set<String>> =
        MutableStateFlow(emptySet())

    suspend fun toggleCloseFriend(targetUid: String, currentlyCloseFriend: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        val flow = closeFriendsMap.getOrPut(myUid) { MutableStateFlow(emptySet()) }
        flow.value = if (currentlyCloseFriend) flow.value - targetUid else flow.value + targetUid
    }

    fun observeSavedItems(myUid: String): Flow<Map<String, SavedCollectionItem>> =
        savedItemsMap.getOrPut(myUid) { MutableStateFlow(emptyMap()) }

    suspend fun saveItemToCollection(
        itemId: String,
        isReel: Boolean,
        collectionName: String = "Favorites"
    ): Result<Unit> = runCatching {
        val flow = savedItemsMap.getOrPut(currentUid()) { MutableStateFlow(emptyMap()) }
        flow.value = flow.value + (itemId to SavedCollectionItem(
            id = itemId,
            isReel = isReel,
            collectionName = collectionName,
            savedAt = System.currentTimeMillis()
        ))
    }

    suspend fun removeSavedItem(itemId: String): Result<Unit> = runCatching {
        val flow = savedItemsMap.getOrPut(currentUid()) { MutableStateFlow(emptyMap()) }
        flow.value = flow.value - itemId
    }

    suspend fun saveVaultRecovery(questions: List<SecurityQuestionRecord>): Result<Unit> = runCatching {
        val flow = vaultRecoveryMap.getOrPut(currentUid()) { MutableStateFlow(VaultRecoveryPayload()) }
        flow.value = VaultRecoveryPayload(questions = questions, updatedAt = System.currentTimeMillis())
    }

    fun observeVaultRecovery(uid: String): Flow<VaultRecoveryPayload> =
        vaultRecoveryMap.getOrPut(uid) { MutableStateFlow(VaultRecoveryPayload()) }

    fun observeAppUpdateConfig(): Flow<AppUpdateConfig> {
        scope.launch {
            backendApi.fetchAppUpdateConfig().onSuccess { cfg ->
                if (cfg != null) updateConfigFlow.value = cfg
            }
        }
        return updateConfigFlow
    }

    suspend fun publishAppUpdateConfig(config: AppUpdateConfig): Result<Unit> = runCatching {
        updateConfigFlow.value = config.copy(updatedAt = System.currentTimeMillis())
    }

    fun observeLiveRooms(): Flow<List<LiveRoom>> {
        scope.launch {
            backendApi.fetchLiveRooms().onSuccess { if (it.isNotEmpty()) liveRoomsFlow.value = it }
        }
        return liveRoomsFlow
    }

    fun observeLiveRoom(roomId: String): Flow<LiveRoom?> =
        liveRoomsFlow.map { list -> list.firstOrNull { it.id == roomId } }

    suspend fun createLiveRoom(title: String, videoRoom: Boolean): Result<LiveRoom> = runCatching {
        val myUid = currentUid()
        val cur = currentProfileOrNull()
        val roomId = "room_${UUID.randomUUID()}"
        val hostPart = LiveRoomParticipant(
            uid = myUid,
            displayName = cur?.displayName.orEmpty().ifBlank { "Host" },
            photoUrl = cur?.photoUrl.orEmpty(),
            isMuted = false,
            isVideoOn = videoRoom,
            joinedAt = System.currentTimeMillis()
        )
        val room = LiveRoom(
            id = roomId,
            title = title.trim().ifBlank { "Live Room" },
            hostUid = myUid,
            hostName = hostPart.displayName,
            hostPhotoUrl = hostPart.photoUrl,
            channelName = "xfx_$roomId",
            videoRoom = videoRoom,
            createdAt = System.currentTimeMillis(),
            participants = mapOf(myUid to hostPart)
        )
        liveRoomsFlow.value = listOf(room) + liveRoomsFlow.value
        backendApi.createLiveRoom(room)
        room
    }

    suspend fun joinLiveRoom(roomId: String, videoOn: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        val cur = currentProfileOrNull()
        val part = LiveRoomParticipant(
            uid = myUid,
            displayName = cur?.displayName.orEmpty().ifBlank { "Guest" },
            photoUrl = cur?.photoUrl.orEmpty(),
            isMuted = false,
            isVideoOn = videoOn,
            joinedAt = System.currentTimeMillis()
        )
        liveRoomsFlow.value = liveRoomsFlow.value.map { room ->
            if (room.id == roomId) room.copy(participants = room.participants + (myUid to part)) else room
        }
    }

    suspend fun updateLiveRoomParticipantState(roomId: String, isMuted: Boolean, isVideoOn: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        liveRoomsFlow.value = liveRoomsFlow.value.map { room ->
            if (room.id == roomId) {
                val p = room.participants[myUid] ?: return@map room
                room.copy(participants = room.participants + (myUid to p.copy(isMuted = isMuted, isVideoOn = isVideoOn)))
            } else room
        }
    }

    suspend fun sendLiveRoomReaction(roomId: String, emoji: String): Result<Unit> = runCatching {
        liveRoomsFlow.value = liveRoomsFlow.value.map { room ->
            if (room.id == roomId) room.copy(lastReaction = emoji) else room
        }
    }

    suspend fun leaveLiveRoom(roomId: String, isHost: Boolean): Result<Unit> = runCatching {
        val myUid = currentUid()
        liveRoomsFlow.value = if (isHost) {
            liveRoomsFlow.value.filterNot { it.id == roomId }
        } else {
            liveRoomsFlow.value.map { room ->
                if (room.id == roomId) room.copy(participants = room.participants - myUid) else room
            }
        }
    }

    fun observeMyApps(): Flow<List<MyAppListing>> {
        scope.launch {
            backendApi.fetchMyApps().onSuccess { if (it.isNotEmpty()) myAppsFlow.value = it }
        }
        return myAppsFlow
    }

    fun observeMyAppsFeedUrl(): Flow<String> = myAppsFeedUrlFlow

    suspend fun fetchMyAppsFromJsonUrl(url: String): List<MyAppListing> = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext emptyList()
        runCatching {
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val req = Request.Builder().url(url.trim()).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                parseMyAppsJsonPayload(resp.body?.string().orEmpty())
            }
        }.getOrElse {
            Log.w("XfloxRepository", "Failed to fetch apps JSON: ${it.message}")
            emptyList()
        }
    }

    companion object {
        fun parseMyAppsJsonPayload(rawJson: String): List<MyAppListing> {
            val trimmed = rawJson.trim()
            if (trimmed.isBlank()) return emptyList()
            return runCatching {
                val arr = when {
                    trimmed.startsWith("[") -> JSONArray(trimmed)
                    trimmed.startsWith("{") -> {
                        val root = JSONObject(trimmed)
                        root.optJSONArray("apps") ?: root.optJSONArray("data") ?: JSONArray()
                    }
                    else -> JSONArray()
                }
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val shots = obj.optJSONArray("screenshot_urls")?.let { a ->
                            List(a.length()) { idx -> a.optString(idx) }
                        }.orEmpty()
                        add(
                            MyAppListing(
                                id = obj.optString("id").ifBlank { "app_$i" },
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
            }.getOrDefault(emptyList())
        }
    }
}
