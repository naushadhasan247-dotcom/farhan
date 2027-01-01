package com.arshfaris.xflox.data

import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.AdminDashboardSnapshot
import com.arshfaris.xflox.model.AppNotification
import com.arshfaris.xflox.model.FeedPost
import com.arshfaris.xflox.model.MyAppListing
import com.arshfaris.xflox.model.ProfileVisitor
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.StoryItem
import com.arshfaris.xflox.model.UserNote
import com.arshfaris.xflox.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Unified reactive real-time service backed strictly by BuildConfig.CUSTOM_SERVER_URL
 * (Render + Neon PostgreSQL + Socket.io).
 */
class CustomBackendRealtimeService(
    private val apiClient: CustomBackendApiClient,
    private val socketClient: CustomSocketIoClient
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pollJob: Job? = null
    private var socketJob: Job? = null

    private val _allProfiles = MutableStateFlow<List<UserProfile>>(emptyList())
    val allProfiles: StateFlow<List<UserProfile>> = _allProfiles.asStateFlow()

    private val _posts = MutableStateFlow<List<FeedPost>>(emptyList())
    val posts: StateFlow<List<FeedPost>> = _posts.asStateFlow()

    private val _reels = MutableStateFlow<List<ReelItem>>(emptyList())
    val reels: StateFlow<List<ReelItem>> = _reels.asStateFlow()

    private val _stories = MutableStateFlow<List<StoryItem>>(emptyList())
    val stories: StateFlow<List<StoryItem>> = _stories.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _blockedUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val blockedUsers: StateFlow<List<UserProfile>> = _blockedUsers.asStateFlow()

    private val _myApps = MutableStateFlow<List<MyAppListing>>(emptyList())
    val myApps: StateFlow<List<MyAppListing>> = _myApps.asStateFlow()

    private val _activeDevices = MutableStateFlow<List<ActiveDeviceSession>>(emptyList())
    val activeDevices: StateFlow<List<ActiveDeviceSession>> = _activeDevices.asStateFlow()

    private val _userNotes = MutableStateFlow<List<UserNote>>(emptyList())
    val userNotes: StateFlow<List<UserNote>> = _userNotes.asStateFlow()

    private val _profileVisitors = MutableStateFlow<List<ProfileVisitor>>(emptyList())
    val profileVisitors: StateFlow<List<ProfileVisitor>> = _profileVisitors.asStateFlow()

    private val _adminSnapshot = MutableStateFlow(AdminDashboardSnapshot())
    val adminSnapshot: StateFlow<AdminDashboardSnapshot> = _adminSnapshot.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<CustomSocketMessageEvent>(extraBufferCapacity = 32)
    val incomingMessages: SharedFlow<CustomSocketMessageEvent> = _incomingMessages.asSharedFlow()

    fun start(userId: String) {
        if (!AppConfig.isCustomServerConfigured()) return
        socketClient.start(userId)
        socketJob?.cancel()
        socketJob = scope.launch {
            launch {
                socketClient.notificationEvents.collect { notif ->
                    val current = _notifications.value
                    if (current.none { it.id == notif.id }) {
                        _notifications.value = (listOf(notif) + current).take(100)
                    }
                }
            }
            launch {
                socketClient.incomingMessageEvents.collect { evt ->
                    _incomingMessages.tryEmit(evt)
                }
            }
            launch {
                socketClient.profileCountsEvents.collect { evt ->
                    _allProfiles.value = _allProfiles.value.map { profile ->
                        if (profile.uid == evt.userId || profile.handle.equals(evt.username, ignoreCase = true)) {
                            profile.copy(
                                floxersCount = evt.followersCount.coerceAtLeast(0L),
                                followingCount = evt.followingCount.coerceAtLeast(0L),
                                customFollowersCount = evt.followersCount,
                                customFollowingCount = evt.followingCount
                            )
                        } else profile
                    }
                }
            }
        }
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive) {
                refreshAll()
                delay(45_000L)
            }
        }
    }

    suspend fun refreshAll() {
        if (!AppConfig.isCustomServerConfigured()) return
        apiClient.fetchFeedPosts().onSuccess { _posts.value = it }
        apiClient.fetchReels().onSuccess { _reels.value = it }
        apiClient.fetchStories().onSuccess { _stories.value = it }
        apiClient.fetchNotifications().onSuccess { _notifications.value = it }
        apiClient.fetchBlockedUsers().onSuccess { _blockedUsers.value = it }
        apiClient.fetchMyApps().onSuccess { _myApps.value = it }
        apiClient.fetchActiveDevices().onSuccess { _activeDevices.value = it }
    }

    fun stop() {
        pollJob?.cancel()
        pollJob = null
        socketJob?.cancel()
        socketJob = null
        socketClient.stop()
    }
}
