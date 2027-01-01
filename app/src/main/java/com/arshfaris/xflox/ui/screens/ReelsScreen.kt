package com.arshfaris.xflox.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.arshfaris.xflox.ads.AdManager
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.data.findActivity
import com.arshfaris.xflox.media.DevicePerformanceOptimizer
import com.arshfaris.xflox.media.DevicePerformanceProfile
import com.arshfaris.xflox.media.ReelsOfflineCacheManager
import com.arshfaris.xflox.media.ReelsPlayerPool
import com.arshfaris.xflox.media.WhatsAppStatusExporter
import com.arshfaris.xflox.model.CameraFilterPreset
import com.arshfaris.xflox.model.FollowStatus
import com.arshfaris.xflox.model.ReelComment
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.model.formatCompactCount
import com.arshfaris.xflox.notifications.BeatAudioReactiveEngine
import com.arshfaris.xflox.sync.NetworkGenerationTier
import com.arshfaris.xflox.sync.StreamingProfile
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.CyberFloating3DOrbButton
import com.arshfaris.xflox.ui.components.DEFAULT_REACTION_EMOJIS
import com.arshfaris.xflox.ui.components.EmojiRainBurst
import com.arshfaris.xflox.ui.components.EmojiRainOverlay
import com.arshfaris.xflox.ui.components.FilteredVideoPlayerView
import com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.MusicPickerDialog
import com.arshfaris.xflox.ui.components.MxGestureHudPill
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.PocketBlackoutOverlay
import com.arshfaris.xflox.ui.components.ReactionPickerStrip
import com.arshfaris.xflox.ui.components.ReelsCreatorGlassCard
import com.arshfaris.xflox.ui.components.ReelsFeedTab
import com.arshfaris.xflox.ui.components.ReelsGoldSeekBar
import com.arshfaris.xflox.ui.components.ReelsHandsFreeController
import com.arshfaris.xflox.ui.components.ReelsLiquidGoldTopBar
import com.arshfaris.xflox.ui.components.ReelsMicroArcCluster
import com.arshfaris.xflox.ui.components.ReelsQualityPlaybackSheet
import com.arshfaris.xflox.ui.components.Speed2xHudBadge
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.WhatsAppExportProgressPill
import com.arshfaris.xflox.ui.components.ZenModeExitPill
import com.arshfaris.xflox.ui.components.applyWindowBrightness
import com.arshfaris.xflox.ui.components.isFounderAdminProfile
import com.arshfaris.xflox.ui.components.resetWindowBrightness
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReelsScreen(
    viewModel: XfloxViewModel,
    onBackHome: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenChat: (String) -> Unit = {},
    isInPipMode: Boolean = false,
    onImmersiveChromeHiddenChanged: (Boolean) -> Unit = {}
) {
    val allReels by viewModel.reels.collectAsStateWithLifecycle()
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val founderProfile by viewModel.founderProfile.collectAsStateWithLifecycle()
    val floxers by viewModel.floxers.collectAsStateWithLifecycle()
    val floxing by viewModel.floxing.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    val selectedAdNetwork by viewModel.selectedAdNetwork.collectAsStateWithLifecycle()
    val streamingProfile by viewModel.streamingProfile.collectAsStateWithLifecycle()
    val cachedReelCount by ReelsOfflineCacheManager.cachedReelCount.collectAsStateWithLifecycle()
    val isUploadingReel by viewModel.isBusy.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val deviceProfile = remember(context) { DevicePerformanceOptimizer.profile(context) }
    val dataSaverActive = prefs.dataSaverEnabled || streamingProfile.isDataSaverActive
    val preloadAhead = DevicePerformanceOptimizer.maxPreloadReels(
        deviceTier = deviceProfile.tier,
        networkTier = streamingProfile.tier,
        manualDataSaver = dataSaverActive
    )
    var activeFeedTab by remember { mutableStateOf(ReelsFeedTab.FOR_YOU) }
    val savedIds = savedItems.keys
    val coroutineScope = rememberCoroutineScope()

    var viewedReelCount by remember { mutableIntStateOf(0) }
    var lastTrackedPage by remember { mutableIntStateOf(-1) }
    var inspectedUserUid by remember { mutableStateOf<String?>(null) }
    var pendingUnfollowReel by remember { mutableStateOf<ReelItem?>(null) }
    var commentsTargetReel by remember { mutableStateOf<ReelItem?>(null) }
    var shareTargetReel by remember { mutableStateOf<ReelItem?>(null) }
    var showUploadChoiceDialog by remember { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var pendingGalleryVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingGalleryCaption by remember { mutableStateOf("") }
    var pendingGalleryFilter by remember { mutableStateOf(CameraFilterPreset.ORIGINAL) }
    var pendingGalleryMusic by remember { mutableStateOf<MusicAttachment?>(null) }
    var pendingGalleryAsStory by remember { mutableStateOf(false) }
    var showGalleryMusicPicker by remember { mutableStateOf(false) }

    val galleryReelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        if (pickedUri != null) {
            pendingGalleryCaption = ""
            pendingGalleryFilter = CameraFilterPreset.ORIGINAL
            pendingGalleryMusic = null
            pendingGalleryAsStory = false
            pendingGalleryVideoUri = pickedUri
        }
    }

    // Pro Controls & Multitasking Modes
    var autoScrollEnabled by remember { mutableStateOf(false) }
    var zenModeEnabled by remember { mutableStateOf(false) }
    var pocketModeEnabled by remember { mutableStateOf(false) }
    var whatsappExportStatus by remember { mutableStateOf<String?>(null) }

    // MX Gesture HUD state
    var brightnessLevel by remember { mutableFloatStateOf(0.65f) }
    var volumeLevel by remember { mutableFloatStateOf(0.65f) }
    var showBrightnessHud by remember { mutableStateOf(false) }
    var showVolumeHud by remember { mutableStateOf(false) }
    var hudHideTick by remember { mutableIntStateOf(0) }

    val hideChrome = isInPipMode || zenModeEnabled || pocketModeEnabled

    BackHandler {
        when {
            pocketModeEnabled -> pocketModeEnabled = false
            zenModeEnabled -> zenModeEnabled = false
            else -> onBackHome()
        }
    }

    // Sync dock visibility in MainActivity for Zen/Pocket/PiP
    LaunchedEffect(hideChrome) {
        onImmersiveChromeHiddenChanged(hideChrome)
    }

    // Apply OLED dimming only during Pocket Mode and always restore on exit
    LaunchedEffect(pocketModeEnabled, activity) {
        if (pocketModeEnabled) {
            applyWindowBrightness(activity, 0.01f)
        } else {
            resetWindowBrightness(activity)
        }
    }

    // Auto-hide brightness/volume HUD pills after 1.1s idle
    LaunchedEffect(hudHideTick) {
        if (hudHideTick > 0) {
            delay(1100L)
            showBrightnessHud = false
            showVolumeHud = false
        }
    }

    // Free every recycled decoder and restore brightness when leaving Reels
    DisposableEffect(Unit) {
        ReelsOfflineCacheManager.refreshCount(context)
        onDispose {
            BeatAudioReactiveEngine.release()
            ReelsPlayerPool.releaseAll()
            resetWindowBrightness(activity)
            onImmersiveChromeHiddenChanged(false)
        }
    }

    val reels = remember(allReels, prefs.mutedUids, prefs.hiddenWords, activeFeedTab, floxing) {
        allReels
            .filter { it.authorUid !in prefs.mutedUids }
            .filter { reel ->
                if (activeFeedTab == ReelsFeedTab.FOLLOWING) {
                    reel.authorUid in floxing
                } else {
                    true
                }
            }
            .filter { reel ->
                prefs.hiddenWords.none { w ->
                    reel.caption.contains(w, ignoreCase = true) || reel.authorName.contains(w, ignoreCase = true)
                }
            }
    }

    // Trigger silent 100-Reels offline cache strictly on 5G or Wi-Fi when Data Saver is OFF
    LaunchedEffect(reels, streamingProfile.tier, dataSaverActive) {
        if (!dataSaverActive) {
            ReelsOfflineCacheManager.syncPrefetchQueue(context, reels, streamingProfile.tier)
        }
    }

    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var activeReelForPocket by remember { mutableStateOf<ReelItem?>(null) }
    var emojiRainBurst by remember { mutableStateOf<EmojiRainBurst?>(null) }
    var reactionBurstNonce by remember { mutableStateOf(0L) }
    var showReactionPicker by remember { mutableStateOf(false) }

    // Auto-dismiss reaction picker strip after 4.5s idle
    LaunchedEffect(showReactionPicker, reactionBurstNonce) {
        if (showReactionPicker) {
            delay(4500L)
            showReactionPicker = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBgTop)
            .pointerInput(isInPipMode) {
                if (isInPipMode) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var cumulativeZoom = 1f
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.size >= 2) {
                            val zoomChange = event.calculateZoom()
                            cumulativeZoom *= zoomChange
                            if (cumulativeZoom > 1.20f && !zenModeEnabled) {
                                zenModeEnabled = true
                                cumulativeZoom = 1f
                            } else if (cumulativeZoom < 0.84f && zenModeEnabled) {
                                zenModeEnabled = false
                                cumulativeZoom = 1f
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        if (reels.isEmpty()) {
            CosmicBackdrop(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderBrush = Brush.linearGradient(
                            listOf(ObsidianGoldPalette.GoldBright, ObsidianGoldPalette.GoldDeep)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .shadow(16.dp, CircleShape, ambientColor = ObsidianGoldPalette.GoldPrimary, spotColor = ObsidianGoldPalette.GoldBright)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF1A150E), Color(0xFF0A0907))
                                        )
                                    )
                                    .border(
                                        width = 1.6.dp,
                                        brush = ObsidianGoldPalette.GoldLinearBrush,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = ObsidianGoldPalette.GoldBright,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = if (activeFeedTab == ReelsFeedTab.FOLLOWING) {
                                    "No Floxing Reels Yet"
                                } else {
                                    "No Reels Published Yet"
                                },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (activeFeedTab == ReelsFeedTab.FOLLOWING) {
                                    "Creators you Flox will appear here as soon as they publish a Reel."
                                } else {
                                    "Create or upload your first Reel to start your feed."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (activeFeedTab == ReelsFeedTab.FOLLOWING && allReels.isNotEmpty()) {
                                Button(
                                    onClick = { activeFeedTab = ReelsFeedTab.FOR_YOU },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("reels_switch_for_you_cta"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianGoldPalette.GoldPrimary)
                                ) {
                                    Text(
                                        text = "Explore For You Reels",
                                        color = ObsidianGoldPalette.GoldInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        galleryReelPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("reels_upload_cta"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(XfloxPrimaryButtonGradient, RoundedCornerShape(16.dp))
                                            .padding(horizontal = 20.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Upload Video from Gallery", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = onOpenCreate,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("reels_camera_studio_cta"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, ObsidianGoldPalette.GoldBright.copy(alpha = 0.7f))
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = ObsidianGoldPalette.GoldBright)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Record in Camera Studio", color = ObsidianGoldPalette.GoldBright, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })
            var externalPaused by remember { mutableStateOf(false) }

            LaunchedEffect(pagerState.settledPage, reels) {
                externalPaused = false
                activeReelForPocket = reels.getOrNull(pagerState.settledPage)
            }

            ReelsHandsFreeController(
                voiceEnabled = prefs.reelsVoiceControlEnabled && !pocketModeEnabled,
                gestureEnabled = prefs.reelsHandGestureEnabled && !pocketModeEnabled,
                onNextReel = {
                    val nextPage = (pagerState.currentPage + 1).coerceAtMost(reels.lastIndex)
                    if (nextPage != pagerState.currentPage) {
                        coroutineScope.launch { pagerState.animateScrollToPage(nextPage) }
                    }
                },
                onPrevReel = {
                    val prevPage = (pagerState.currentPage - 1).coerceAtLeast(0)
                    if (prevPage != pagerState.currentPage) {
                        coroutineScope.launch { pagerState.animateScrollToPage(prevPage) }
                    }
                },
                onSetPaused = { paused -> externalPaused = paused }
            )

            // Preload live AdMob interstitial & rewarded ads for smooth 6-reel breaks
            LaunchedEffect(activity) {
                activity?.let { act ->
                    AdManager.preloadInterstitial(act)
                    AdManager.preloadRewarded(act)
                }
            }

            // Track distinct reel views, Blue Tick watch progress, & full-screen video ad cadence (every 6 reels)
            LaunchedEffect(pagerState.settledPage, reels.size) {
                val settled = pagerState.settledPage
                if (settled != lastTrackedPage) {
                    lastTrackedPage = settled
                    viewedReelCount += 1
                    reels.getOrNull(settled)?.let { settledReel ->
                        viewModel.recordReelWatchForBlueTick(settledReel.id)
                    }
                    if (viewedReelCount > 0 && viewedReelCount % 6 == 0 && !isInPipMode) {
                        activity?.let { act ->
                            AdManager.showInterstitialWithFallback(act) { status ->
                                if (status.isNotBlank() && status != "Loading..." && !status.contains("not configured")) {
                                    viewModel.postStatusMessage(status)
                                }
                            }
                        }
                    }
                }
            }

            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = preloadAhead,
                userScrollEnabled = !pocketModeEnabled && !isInPipMode,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val reel = reels[page]
                val isCurrentPage = pagerState.currentPage == page
                val shouldAllocatePlayer = if (dataSaverActive) {
                    isCurrentPage
                } else {
                    page in (pagerState.currentPage - 1)..(pagerState.currentPage + preloadAhead)
                }
                val followStatus = when {
                    reel.authorUid in floxing && reel.authorUid in floxers -> FollowStatus.MUTUAL
                    reel.authorUid in floxing -> FollowStatus.FOLLOWING
                    reel.authorUid in floxers -> FollowStatus.FOLLOW_BACK
                    else -> FollowStatus.NONE
                }
                val isSaved = reel.id in savedIds
                val reelComments by remember(reel.id) {
                    viewModel.observeReelComments(reel.id)
                }.collectAsStateWithLifecycle(initialValue = emptyList())
                val authorUser = remember(allUsers, reel.authorUid) {
                    allUsers.firstOrNull { it.uid == reel.authorUid }
                }
                val isAuthorFounder = isFounderAdminProfile(authorUser)
                val isAuthorVip = authorUser?.isVipActive == true
                val isLikedByFounder = remember(founderProfile?.uid, reel.likes) {
                    val fUid = founderProfile?.uid.orEmpty()
                    fUid.isNotBlank() && fUid in reel.likes
                }
                ReelVideoPage(
                    reel = reel,
                    resolvedHandle = authorUser?.handle.orEmpty(),
                    isActive = isCurrentPage,
                    shouldAllocatePlayer = shouldAllocatePlayer,
                    externalPaused = isCurrentPage && externalPaused,
                    hideUiChrome = hideChrome,
                    autoScrollEnabled = autoScrollEnabled,
                    zenModeEnabled = zenModeEnabled,
                    pocketModeEnabled = pocketModeEnabled,
                    isOwnReel = reel.authorUid == viewModel.currentUserId,
                    isAuthorFounder = isAuthorFounder,
                    isAuthorVip = isAuthorVip,
                    isLikedByFounder = isLikedByFounder,
                    isLiked = viewModel.currentUserId in reel.likes,
                    isSaved = isSaved,
                    commentCount = reelComments.size,
                    showLikeCount = prefs.showLikeShareCounts,
                    dataSaverEnabled = dataSaverActive,
                    videoReelsQuality = prefs.videoReelsQuality,
                    reelsHighQualityOnWifi = prefs.reelsHighQualityOnWifi,
                    reelsPlaybackSpeed = prefs.reelsPlaybackSpeed,
                    streamingProfile = streamingProfile,
                    deviceProfile = deviceProfile,
                    followStatus = followStatus,
                    onVideoEnded = {
                        if (autoScrollEnabled && isCurrentPage && page < reels.lastIndex) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    },
                    onToggleAutoScroll = { autoScrollEnabled = !autoScrollEnabled },
                    onToggleZenMode = { zenModeEnabled = !zenModeEnabled },
                    onTogglePocketMode = {
                        activeReelForPocket = reel
                        pocketModeEnabled = !pocketModeEnabled
                    },
                    onOpenComments = { commentsTargetReel = reel },
                    onOpenShareOptions = { shareTargetReel = reel },
                    onToggleLike = { viewModel.toggleLikeReel(reel) },
                    onLongPressLike = {
                        reactionBurstNonce += 1L
                        emojiRainBurst = EmojiRainBurst(
                            id = System.nanoTime() + reactionBurstNonce,
                            emojis = DEFAULT_REACTION_EMOJIS
                        )
                        showReactionPicker = true
                    },
                    onToggleSave = {
                        if (isSaved) viewModel.removeSavedItem(reel.id)
                        else viewModel.saveItemToCollection(reel.id, isReel = true, collectionName = "Reels")
                    },
                    onToggleFollow = {
                        if (followStatus == FollowStatus.FOLLOWING || followStatus == FollowStatus.MUTUAL) {
                            pendingUnfollowReel = reel
                        } else {
                            viewModel.toggleFollow(reel.authorUid)
                        }
                    },
                    onOpenAuthorProfile = {
                        if (reel.authorUid == viewModel.currentUserId) onOpenProfile()
                        else inspectedUserUid = reel.authorUid
                    }
                )
            }

            // MX-Style vertical edge strips: Left = Brightness, Right = Volume (keeps center 100% free for reel swiping)
            if (!hideChrome) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight(0.56f)
                        .width(46.dp)
                        .pointerInput(activity) {
                            detectVerticalDragGestures(
                                onDragEnd = { hudHideTick += 1 },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val delta = -dragAmount / 480f
                                    brightnessLevel = (brightnessLevel + delta).coerceIn(0.05f, 1.0f)
                                    applyWindowBrightness(activity, brightnessLevel)
                                    showBrightnessHud = true
                                    showVolumeHud = false
                                    hudHideTick += 1
                                }
                            )
                        }
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight(0.46f)
                        .width(42.dp)
                        .pointerInput(audioManager) {
                            detectVerticalDragGestures(
                                onDragEnd = { hudHideTick += 1 },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val am = audioManager ?: return@detectVerticalDragGestures
                                    val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                    val currentNorm = am.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol.toFloat()
                                    val base = if (showVolumeHud) volumeLevel else currentNorm
                                    volumeLevel = (base - dragAmount / 480f).coerceIn(0f, 1f)
                                    val newStep = (volumeLevel * maxVol).toInt().coerceIn(0, maxVol)
                                    runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, newStep, 0) }
                                    showVolumeHud = true
                                    showBrightnessHud = false
                                    hudHideTick += 1
                                }
                            )
                        }
                )
            }
        }

        // Top Bar (Metallic Gold X FLOX + FOR YOU | FOLLOWING pill + Gold-ring '+')
        if (!hideChrome) {
            ReelsLiquidGoldTopBar(
                selectedTab = activeFeedTab,
                onSelectTab = { activeFeedTab = it },
                onBackHome = onBackHome,
                onOpenCreate = { showUploadChoiceDialog = true },
                onOpenQualitySettings = { showQualitySheet = true }
            )
        }

        // Subtle Zen Mode exit button (only visible when Clean Screen is active)
        if (zenModeEnabled && !isInPipMode && !pocketModeEnabled) {
            ZenModeExitPill(
                onExitZen = { zenModeEnabled = false },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp)
            )
        }

        // Floating MX Brightness / Volume HUDs
        if (showBrightnessHud && !hideChrome) {
            MxGestureHudPill(
                isBrightness = true,
                fraction = brightnessLevel,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            )
        }
        if (showVolumeHud && !hideChrome) {
            MxGestureHudPill(
                isBrightness = false,
                fraction = volumeLevel,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            )
        }

        // Clean deep obsidian Reels viewport without aquatic/drip overlays

        // WhatsApp Status export progress indicator
        whatsappExportStatus?.let { status ->
            WhatsAppExportProgressPill(
                statusText = status,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            )
        }

        // Interactive Emoji Rain burst (Fire, Heart, Laughing floating smoothly on long-press Like)
        if (!isInPipMode && !pocketModeEnabled) {
            EmojiRainOverlay(
                burst = emojiRainBurst,
                isLowRamDevice = deviceProfile.isLowRamDevice || deviceProfile.tier == com.arshfaris.xflox.media.DevicePerformanceTier.LOW_BUDGET,
                onFinished = { emojiRainBurst = null },
                modifier = Modifier.fillMaxSize()
            )
            if (showReactionPicker && !hideChrome) {
                ReactionPickerStrip(
                    onPickEmoji = { picked ->
                        reactionBurstNonce += 1L
                        emojiRainBurst = EmojiRainBurst(
                            id = System.nanoTime() + reactionBurstNonce,
                            emojis = listOf(picked, picked, "🔥", "❤️", "😂")
                        )
                        showReactionPicker = false
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 68.dp, bottom = 278.dp)
                )
            }
        }

        // True OLED Blackout Pocket Mode (audio keeps playing smoothly underneath)
        if (pocketModeEnabled && !isInPipMode) {
            PocketBlackoutOverlay(
                authorName = activeReelForPocket?.authorName.orEmpty(),
                caption = activeReelForPocket?.caption.orEmpty(),
                onExitPocket = { pocketModeEnabled = false }
            )
        }
    }

    val unfollowTarget = pendingUnfollowReel
    if (unfollowTarget != null && !isInPipMode) {
        UnfollowConfirmDialog(
            user = viewModel.resolvePeerProfile(unfollowTarget.authorUid),
            onConfirm = {
                viewModel.toggleFollow(unfollowTarget.authorUid)
                pendingUnfollowReel = null
            },
            onDismiss = { pendingUnfollowReel = null }
        )
    }

    val profileUid = inspectedUserUid
    if (profileUid != null && !isInPipMode) {
        OtherUserProfileDialog(
            targetUid = profileUid,
            viewModel = viewModel,
            onOpenChat = { peerUid ->
                inspectedUserUid = null
                onOpenChat(peerUid)
            },
            onDismiss = { inspectedUserUid = null }
        )
    }

    val activeCommentsReel = commentsTargetReel
    if (activeCommentsReel != null && !isInPipMode) {
        ReelCommentsBottomSheet(
            reel = activeCommentsReel,
            viewModel = viewModel,
            onOpenAuthorProfile = { uid ->
                commentsTargetReel = null
                if (uid == viewModel.currentUserId) onOpenProfile()
                else inspectedUserUid = uid
            },
            onDismiss = { commentsTargetReel = null }
        )
    }

    val activeShareReel = shareTargetReel
    if (activeShareReel != null && !isInPipMode) {
        AlertDialog(
            onDismissRequest = { shareTargetReel = null },
            containerColor = GlassSurfaceElevated,
            title = { Text("Share Reel", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            shareTargetReel = null
                            val shareText = buildString {
                                append("Watch ${activeShareReel.authorName}'s Reel on X Flox")
                                if (activeShareReel.caption.isNotBlank()) append(": \"${activeShareReel.caption}\"")
                                append("\n${activeShareReel.videoUrl}")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Reel via"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reel_share_external"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share via Apps / Link", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val target = activeShareReel
                            shareTargetReel = null
                            if (whatsappExportStatus == null) {
                                coroutineScope.launch {
                                    val res = WhatsAppStatusExporter.exportAndShareToWhatsApp(
                                        context = context,
                                        reelId = target.id,
                                        videoUrl = target.videoUrl,
                                        caption = target.caption,
                                        onProgress = { msg -> whatsappExportStatus = msg }
                                    )
                                    whatsappExportStatus = null
                                    res.onSuccess { parts ->
                                        if (parts > 1) {
                                            viewModel.postStatusMessage("Split into $parts clips (30s each) with X Flox watermark")
                                        }
                                    }.onFailure { err ->
                                        viewModel.postStatusMessage(err.localizedMessage ?: "WhatsApp export failed")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reel_share_whatsapp_option"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF25D366))
                    ) {
                        Text("Share to WhatsApp Status (Watermark)", color = Color(0xFF4ADE80), fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { shareTargetReel = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showQualitySheet && !isInPipMode) {
        ReelsQualityPlaybackSheet(
            selectedQuality = prefs.videoReelsQuality,
            highQualityOnWifi = prefs.reelsHighQualityOnWifi,
            playbackSpeed = prefs.reelsPlaybackSpeed,
            onSelectQuality = { qualityKey ->
                viewModel.setVideoReelsQuality(qualityKey)
            },
            onToggleHighQualityOnWifi = { enabled ->
                viewModel.setReelsHighQualityOnWifi(enabled)
            },
            onSelectPlaybackSpeed = { speed ->
                viewModel.setReelsPlaybackSpeed(speed)
            },
            onDismiss = { showQualitySheet = false }
        )
    }

    if (showUploadChoiceDialog && !isInPipMode) {
        AlertDialog(
            onDismissRequest = { showUploadChoiceDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Upload New Reel", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Videos are saved directly to Cloudinary and stream instantly in the Reels feed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = {
                            showUploadChoiceDialog = false
                            galleryReelPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reels_pick_gallery_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta.copy(alpha = 0.24f))
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = NeonMagenta)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick Video from Gallery", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showUploadChoiceDialog = false
                            onOpenCreate()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reels_open_studio_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Record in Camera Studio", color = NeonCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showUploadChoiceDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    val pickedGalleryUri = pendingGalleryVideoUri
    if (pickedGalleryUri != null && !isInPipMode) {
        val allUsers by viewModel.users.collectAsStateWithLifecycle()
        val currentUser by viewModel.currentUserProfile.collectAsStateWithLifecycle()
        var reelAudience by remember(pickedGalleryUri) { mutableStateOf("PUBLIC") }
        var reelLocation by remember(pickedGalleryUri) { mutableStateOf<com.arshfaris.xflox.data.LocationPlace?>(null) }
        var reelTaggedUids by remember(pickedGalleryUri) { mutableStateOf<Set<String>>(emptySet()) }
        var reelHiddenUids by remember(pickedGalleryUri) { mutableStateOf(currentUser.hiddenStoryUsers.toSet()) }
        var reelOverlays by remember(pickedGalleryUri) { mutableStateOf<List<com.arshfaris.xflox.ui.components.ComposerTextOverlay>>(emptyList()) }
        var showReelFilters by remember { mutableStateOf(false) }
        var showReelTextEditor by remember { mutableStateOf(false) }
        var showReelTagPeople by remember { mutableStateOf(false) }
        var showReelLocation by remember { mutableStateOf(false) }
        var showReelHideFrom by remember { mutableStateOf(false) }

        val deviceAudioPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                pendingGalleryMusic = com.arshfaris.xflox.data.OnlineMusicService.resolveLocalAudioInfo(context, uri)
            }
        }

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { if (!isUploadingReel) pendingGalleryVideoUri = null },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            com.arshfaris.xflox.ui.components.CyberGlassPostComposer(
                modeTitle = if (pendingGalleryAsStory) "New Story" else "New Reel",
                primaryActionLabel = "Post",
                caption = pendingGalleryCaption,
                onCaptionChange = { pendingGalleryCaption = it.take(220) },
                captionPlaceholder = "Write a caption or #hashtags...",
                selectedMusic = pendingGalleryMusic,
                audience = if (reelAudience == "CLOSE_FRIENDS") "inner_circle" else "public",
                onAudienceChange = { key ->
                    reelAudience = if (key == "inner_circle") "CLOSE_FRIENDS" else "PUBLIC"
                },
                hiddenCount = reelHiddenUids.size,
                onOpenHideFrom = { showReelHideFrom = true },
                selectedLocation = reelLocation,
                taggedCount = reelTaggedUids.size,
                textOverlays = reelOverlays,
                onUpdateOverlayOffset = { id, x, y ->
                    reelOverlays = reelOverlays.map {
                        if (it.id == id) it.copy(offsetXFraction = x, offsetYFraction = y) else it
                    }
                },
                onRemoveOverlay = { id ->
                    reelOverlays = reelOverlays.filterNot { it.id == id }
                },
                onOpenTextEditor = { showReelTextEditor = true },
                onOpenFilters = { showReelFilters = true },
                onOpenTagPeople = { showReelTagPeople = true },
                onOpenLocationPicker = { showReelLocation = true },
                onClearLocation = { reelLocation = null },
                onOpenOnlineMusic = { showGalleryMusicPicker = true },
                onOpenDeviceAudio = { deviceAudioPicker.launch(arrayOf("audio/*")) },
                onDiscard = { if (!isUploadingReel) pendingGalleryVideoUri = null },
                onSubmit = {
                    val locName = reelLocation?.name.orEmpty()
                    val locLat = reelLocation?.lat ?: 0.0
                    val locLng = reelLocation?.lng ?: 0.0
                    val taggedList = reelTaggedUids.toList()
                    val hiddenList = reelHiddenUids.toList()
                    if (pendingGalleryAsStory) {
                        viewModel.publishStory(
                            mediaUri = pickedGalleryUri,
                            isVideo = true,
                            caption = pendingGalleryCaption,
                            filterName = pendingGalleryFilter.displayName,
                            audience = reelAudience,
                            music = pendingGalleryMusic,
                            locationName = locName,
                            locationLat = locLat,
                            locationLng = locLng,
                            taggedUsers = taggedList,
                            hiddenUserUids = hiddenList
                        ) {
                            pendingGalleryVideoUri = null
                            pendingGalleryCaption = ""
                            pendingGalleryMusic = null
                        }
                    } else {
                        viewModel.uploadAndPublishReel(
                            videoUri = pickedGalleryUri,
                            caption = pendingGalleryCaption,
                            filterName = pendingGalleryFilter.displayName,
                            music = pendingGalleryMusic,
                            audience = reelAudience,
                            locationName = locName,
                            locationLat = locLat,
                            locationLng = locLng,
                            taggedUsers = taggedList,
                            hiddenUserUids = hiddenList
                        ) {
                            pendingGalleryVideoUri = null
                            pendingGalleryCaption = ""
                            pendingGalleryMusic = null
                        }
                    }
                },
                isPublishing = isUploadingReel,
                headerExtraSlot = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { pendingGalleryAsStory = false },
                            shape = RoundedCornerShape(999.dp),
                            color = if (!pendingGalleryAsStory) NeonCyan.copy(alpha = 0.2f) else Color(0xCC0D1326),
                            border = BorderStroke(1.dp, if (!pendingGalleryAsStory) NeonCyan else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gallery_dest_reel")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Reel", color = if (!pendingGalleryAsStory) NeonCyan else Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = { pendingGalleryAsStory = true },
                            shape = RoundedCornerShape(999.dp),
                            color = if (pendingGalleryAsStory) NeonMagenta.copy(alpha = 0.2f) else Color(0xCC0D1326),
                            border = BorderStroke(1.dp, if (pendingGalleryAsStory) NeonMagenta else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("gallery_dest_story")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("24h Story", color = if (pendingGalleryAsStory) NeonMagenta else Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            ) {
                val previewPlayer = remember(pickedGalleryUri) {
                    DevicePerformanceOptimizer.buildExoPlayer(context).apply {
                        repeatMode = Player.REPEAT_MODE_ONE
                        setMediaItem(androidx.media3.common.MediaItem.fromUri(pickedGalleryUri))
                        volume = 0f
                        prepare()
                        playWhenReady = true
                    }
                }
                DisposableEffect(previewPlayer) {
                    onDispose { previewPlayer.release() }
                }
                FilteredVideoPlayerView(
                    exoPlayer = previewPlayer,
                    filter = pendingGalleryFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (showReelFilters) {
            AlertDialog(
                onDismissRequest = { showReelFilters = false },
                containerColor = Color(0xF50B1020),
                title = { Text("Select Filter", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CameraFilterPreset.entries, key = { it.name }) { preset ->
                            FilterChip(
                                selected = pendingGalleryFilter == preset,
                                onClick = { pendingGalleryFilter = preset },
                                label = { Text(preset.displayName, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = GlassSurface,
                                    selectedContainerColor = preset.glowAccent.copy(alpha = 0.25f),
                                    labelColor = TextSecondary,
                                    selectedLabelColor = preset.glowAccent
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showReelFilters = false }) {
                        Text("Done", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showReelTextEditor) {
            com.arshfaris.xflox.ui.components.TextOverlayEditorDialog(
                onAddOverlay = { reelOverlays = reelOverlays + it },
                onDismiss = { showReelTextEditor = false }
            )
        }
        if (showReelTagPeople) {
            com.arshfaris.xflox.ui.components.TagPeopleDialog(
                users = allUsers,
                currentUserUid = currentUser.uid,
                initiallyTagged = reelTaggedUids,
                onConfirm = { reelTaggedUids = it },
                onDismiss = { showReelTagPeople = false }
            )
        }
        if (showReelLocation) {
            com.arshfaris.xflox.ui.components.LocationPickerDialog(
                selectedPlace = reelLocation,
                onSelectLocation = { reelLocation = it },
                onDismiss = { showReelLocation = false }
            )
        }
        if (showReelHideFrom) {
            com.arshfaris.xflox.ui.components.HideFromDialog(
                users = allUsers,
                currentUserUid = currentUser.uid,
                initiallyHidden = reelHiddenUids,
                onConfirm = {
                    reelHiddenUids = it
                    viewModel.setHiddenStoryUsers(it.toList())
                },
                onDismiss = { showReelHideFrom = false }
            )
        }
    }

    if (showGalleryMusicPicker) {
        MusicPickerDialog(
            currentMusic = pendingGalleryMusic,
            onSelectMusic = { pendingGalleryMusic = it },
            onDismiss = { showGalleryMusicPicker = false }
        )
    }
}

@Composable
private fun NetworkQualityBadge(
    profile: StreamingProfile,
    manualDataSaver: Boolean,
    cachedOfflineCount: Int
) {
    val isOffline = profile.tier == NetworkGenerationTier.OFFLINE
    val saverOn = profile.isDataSaverActive || manualDataSaver
    val label = when {
        isOffline -> ReelsOfflineCacheManager.offlineBadgeLabel(cachedOfflineCount)
        manualDataSaver && !profile.isDataSaverActive -> "${profile.tier.name.replace('_', ' ')} • SAVER"
        else -> profile.badgeLabel
    }
    val accentColor = when {
        isOffline -> Color(0xFFFF6B6B)
        saverOn -> Color(0xFFFFC857)
        profile.tier == NetworkGenerationTier.FIVE_G -> Color(0xFF00F5A0)
        else -> NeonCyan
    }
    val icon = when {
        isOffline -> Icons.Rounded.SignalWifiOff
        saverOn -> Icons.Rounded.DataSaverOn
        profile.tier == NetworkGenerationTier.WIFI -> Icons.Rounded.Wifi
        profile.tier == NetworkGenerationTier.FIVE_G -> Icons.Rounded.SignalCellularAlt
        else -> Icons.Rounded.SignalCellular4Bar
    }

    Surface(
        modifier = Modifier.testTag("reels_network_quality_badge"),
        shape = RoundedCornerShape(999.dp),
        color = Color.Black.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.72f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

@kotlin.OptIn(ExperimentalFoundationApi::class)
@OptIn(UnstableApi::class)
@Composable
private fun ReelVideoPage(
    reel: ReelItem,
    resolvedHandle: String,
    isActive: Boolean,
    shouldAllocatePlayer: Boolean,
    externalPaused: Boolean,
    hideUiChrome: Boolean,
    autoScrollEnabled: Boolean,
    zenModeEnabled: Boolean,
    pocketModeEnabled: Boolean,
    isOwnReel: Boolean,
    isAuthorFounder: Boolean = false,
    isAuthorVip: Boolean = false,
    isLikedByFounder: Boolean = false,
    isLiked: Boolean,
    isSaved: Boolean,
    commentCount: Int,
    showLikeCount: Boolean,
    dataSaverEnabled: Boolean,
    videoReelsQuality: String = "AUTO",
    reelsHighQualityOnWifi: Boolean = true,
    reelsPlaybackSpeed: Float = 1.0f,
    streamingProfile: StreamingProfile,
    deviceProfile: DevicePerformanceProfile,
    followStatus: FollowStatus,
    onVideoEnded: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onToggleZenMode: () -> Unit,
    onTogglePocketMode: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenShareOptions: () -> Unit,
    onToggleLike: () -> Unit,
    onLongPressLike: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenAuthorProfile: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var isPausedByTap by remember(reel.id) { mutableStateOf(false) }
    var isFastForward2x by remember(reel.id) { mutableStateOf(false) }
    var isMuted by remember(reel.id) { mutableStateOf(false) }
    var doubleTapBurstCount by remember(reel.id) { mutableIntStateOf(0) }
    var showDoubleTapHeart by remember(reel.id) { mutableStateOf(false) }
    var playbackPosMs by remember(reel.id) { mutableLongStateOf(0L) }
    var playbackDurMs by remember(reel.id) { mutableLongStateOf(0L) }
    var activeVideoPlayerRef by remember(reel.id) { mutableStateOf<ExoPlayer?>(null) }
    var activeAudioPlayerRef by remember(reel.id) { mutableStateOf<ExoPlayer?>(null) }

    LaunchedEffect(doubleTapBurstCount) {
        if (doubleTapBurstCount > 0) {
            showDoubleTapHeart = true
            kotlinx.coroutines.delay(750L)
            showDoubleTapHeart = false
        }
    }
    val effectivePaused = isPausedByTap || externalPaused
    val hasMusic = reel.musicUrl.isNotBlank()
    val reelFilter = CameraFilterPreset.fromName(reel.filterName)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicBgTop)
            .pointerInput(reel.id, pocketModeEnabled, isLiked) {
                if (pocketModeEnabled) return@pointerInput
                detectTapGestures(
                    onTap = { isPausedByTap = !isPausedByTap },
                    onDoubleTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        doubleTapBurstCount += 1
                        if (!isLiked) {
                            onToggleLike()
                        }
                    },
                    onLongPress = { isFastForward2x = true },
                    onPress = {
                        tryAwaitRelease()
                        isFastForward2x = false
                    }
                )
            }
    ) {
        if (shouldAllocatePlayer) {
            val initialStreamUrl = remember(reel.id, reel.videoUrl) {
                streamingProfile.optimizeStreamUrl(reel.videoUrl)
            }
            val pooledVideo = remember(reel.id, deviceProfile.tier) {
                ReelsPlayerPool.acquireVideoPlayer(
                    context = context,
                    reelKey = reel.id,
                    deviceTier = deviceProfile.tier,
                    networkTier = streamingProfile.tier
                )
            }
            val pooledAudio = if (hasMusic) {
                remember(reel.id, reel.musicUrl, deviceProfile.tier) {
                    ReelsPlayerPool.acquireAudioPlayer(
                        context = context,
                        reelKey = reel.id,
                        deviceTier = deviceProfile.tier,
                        networkTier = streamingProfile.tier
                    )
                }
            } else null

            DisposableEffect(pooledVideo, pooledAudio) {
                activeVideoPlayerRef = pooledVideo.player
                activeAudioPlayerRef = pooledAudio?.player
                onDispose {
                    activeVideoPlayerRef = null
                    activeAudioPlayerRef = null
                }
            }

            LaunchedEffect(pooledVideo, streamingProfile, dataSaverEnabled, videoReelsQuality, reelsHighQualityOnWifi) {
                val isOnWifi = streamingProfile.tier == com.arshfaris.xflox.sync.NetworkGenerationTier.WIFI
                val qualityHeight = when (videoReelsQuality.uppercase()) {
                    "1080P", "HIGH_1080P" -> 1080
                    "720P" -> 720
                    "480P", "DATA_SAVER_480P" -> 480
                    "360P" -> 360
                    "240P" -> 240
                    "144P" -> 144
                    else -> if (reelsHighQualityOnWifi && isOnWifi) 1080 else 0
                }
                val forceManualSaver = videoReelsQuality.uppercase() in setOf("144P", "240P", "360P") ||
                    (videoReelsQuality.equals("AUTO", ignoreCase = true) && dataSaverEnabled && !(reelsHighQualityOnWifi && isOnWifi))
                pooledVideo.applyStreamingProfile(
                    profile = streamingProfile,
                    manualDataSaver = forceManualSaver,
                    preferredQualityHeight = qualityHeight
                )
            }

            LaunchedEffect(pooledVideo, initialStreamUrl, hasMusic, isActive, dataSaverEnabled) {
                if (isActive || !dataSaverEnabled) {
                    pooledVideo.prepareMedia(
                        url = initialStreamUrl,
                        volume = if (isMuted) 0f else if (hasMusic) 0.22f else 1f
                    )
                }
            }

            LaunchedEffect(pooledAudio, reel.musicUrl, reel.musicStartMs, reel.musicDurationMs, isActive, dataSaverEnabled) {
                if (isActive || !dataSaverEnabled) {
                    pooledAudio?.prepareMedia(
                        url = reel.musicUrl,
                        volume = if (isMuted) 0f else 1f,
                        startMs = reel.musicStartMs,
                        clipDurationMs = reel.musicDurationMs
                    )
                }
            }

            LaunchedEffect(pooledVideo, isActive) {
                if (!isActive) return@LaunchedEffect
                while (true) {
                    playbackPosMs = pooledVideo.player.currentPosition.coerceAtLeast(0L)
                    playbackDurMs = pooledVideo.player.duration.takeIf { it > 0L } ?: 0L
                    delay(200L)
                }
            }

            LaunchedEffect(pooledVideo, pooledAudio, isMuted, hasMusic) {
                pooledVideo.player.volume = if (isMuted) 0f else if (hasMusic) 0.22f else 1f
                pooledAudio?.player?.volume = if (isMuted) 0f else 1f
            }

            // Dynamic playback speed control + long-press 2x boost
            LaunchedEffect(pooledVideo, pooledAudio, isFastForward2x, reelsPlaybackSpeed) {
                val speed = if (isFastForward2x) 2.0f else reelsPlaybackSpeed.coerceIn(0.5f, 2.0f)
                pooledVideo.player.playbackParameters = PlaybackParameters(speed)
                pooledAudio?.player?.playbackParameters = PlaybackParameters(speed)
            }

            // Auto-scroll mode switches player between loop and advance-on-end
            LaunchedEffect(pooledVideo, autoScrollEnabled) {
                pooledVideo.player.repeatMode = if (autoScrollEnabled) {
                    Player.REPEAT_MODE_OFF
                } else {
                    Player.REPEAT_MODE_ONE
                }
            }

            DisposableEffect(pooledVideo, autoScrollEnabled, onVideoEnded) {
                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (autoScrollEnabled && playbackState == Player.STATE_ENDED) {
                            onVideoEnded()
                        }
                    }
                }
                pooledVideo.player.addListener(listener)
                onDispose {
                    pooledVideo.player.removeListener(listener)
                }
            }

            LaunchedEffect(pooledVideo, pooledAudio, isActive, effectivePaused) {
                pooledVideo.player.playWhenReady = isActive && !effectivePaused
                pooledAudio?.player?.playWhenReady = isActive && !effectivePaused
            }

            LaunchedEffect(isActive, effectivePaused, pooledVideo, pooledAudio) {
                if (isActive) {
                    val sessionId = pooledAudio?.player?.audioSessionId?.takeIf { it > 0 }
                        ?: pooledVideo.player.audioSessionId
                    BeatAudioReactiveEngine.updatePlaybackState(
                        context = context,
                        audioSessionId = sessionId,
                        isPlaying = !effectivePaused
                    )
                }
            }

            DisposableEffect(pooledVideo, pooledAudio) {
                onDispose {
                    ReelsPlayerPool.recycle(pooledVideo)
                    ReelsPlayerPool.recycle(pooledAudio)
                }
            }

            FilteredVideoPlayerView(
                exoPlayer = pooledVideo.player,
                filter = reelFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF060913), Color(0xFF02040A))
                        )
                    )
            )
        }

        if (reelFilter.overlayAlpha > 0f && !pocketModeEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(reelFilter.overlayTint.copy(alpha = reelFilter.overlayAlpha))
            )
        }

        if (isFastForward2x && !pocketModeEnabled) {
            Speed2xHudBadge(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 66.dp)
            )
        }

        if (effectivePaused && !hideUiChrome) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pause,
                    contentDescription = "Paused",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = showDoubleTapHeart && !pocketModeEnabled,
            enter = androidx.compose.animation.scaleIn(initialScale = 0.4f) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.scaleOut(targetScale = 1.35f) + androidx.compose.animation.fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(ObsidianGoldPalette.GoldPrimary.copy(alpha = 0.48f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Liked",
                    tint = ObsidianGoldPalette.GoldBright,
                    modifier = Modifier.size(72.dp)
                )
            }
        }

        if (!hideUiChrome) {
            // Unobtrusive top-right frosted mini-strip for Mute, Auto-Scroll, Pocket & Zen controls
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 60.dp, end = 12.dp),
                shape = RoundedCornerShape(999.dp),
                color = Color(0xA60A0C12),
                border = BorderStroke(0.8.dp, ObsidianGoldPalette.GoldBright.copy(alpha = 0.34f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reel_mute_toggle_${reel.id}")
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isMuted) "Unmute reel audio" else "Mute reel audio",
                            tint = if (isMuted) NeonMagenta else ObsidianGoldPalette.GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAutoScroll,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reel_autoscroll_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwipeUp,
                            contentDescription = if (autoScrollEnabled) "Disable Auto-Scroll" else "Enable Auto-Scroll",
                            tint = if (autoScrollEnabled) Color(0xFF00F5A0) else Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onTogglePocketMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reel_pocket_mode_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Headphones,
                            contentDescription = "Pocket audio-only mode",
                            tint = if (pocketModeEnabled) ObsidianGoldPalette.GoldBright else Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleZenMode,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reel_zen_mode_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = if (zenModeEnabled) "Exit Zen mode" else "Clean Screen Zen mode",
                            tint = if (zenModeEnabled) NeonMagenta else Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom-Left Creator Card + Bottom-Right Micro-Arc Cluster (4 uniform 36.dp orbs) + Gold Seekbar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(top = 24.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ReelsCreatorGlassCard(
                        reel = reel,
                        resolvedHandle = resolvedHandle,
                        isAuthorFounder = isAuthorFounder,
                        isAuthorVip = isAuthorVip,
                        isOwnReel = isOwnReel,
                        followStatus = followStatus,
                        isPlaying = isActive && !effectivePaused,
                        onOpenAuthorProfile = onOpenAuthorProfile,
                        onToggleFollow = onToggleFollow,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    ReelsMicroArcCluster(
                        reelId = reel.id,
                        likesCount = reel.likes.size,
                        commentCount = commentCount,
                        isLiked = isLiked,
                        isSaved = isSaved,
                        showLikeCount = showLikeCount,
                        onToggleLike = onToggleLike,
                        onLongPressLike = onLongPressLike,
                        onOpenComments = onOpenComments,
                        onOpenShareOptions = onOpenShareOptions,
                        onToggleSave = onToggleSave
                    )
                }

                ReelsGoldSeekBar(
                    positionMs = playbackPosMs,
                    durationMs = playbackDurMs,
                    onSeekToMs = { targetMs ->
                        playbackPosMs = targetMs
                        activeVideoPlayerRef?.seekTo(targetMs)
                        activeAudioPlayerRef?.seekTo(targetMs)
                    }
                )
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReelCommentsBottomSheet(
    reel: ReelItem,
    viewModel: XfloxViewModel,
    onOpenAuthorProfile: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val comments by remember(reel.id) {
        viewModel.observeReelComments(reel.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    var commentDraft by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurfaceElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Comments (${formatCompactCount(comments.size)})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("reel_comments_close")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close comments", tint = TextSecondary)
                }
            }

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments yet. Be the first to comment!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        val commentAuthor = remember(allUsers, comment.authorUid) {
                            allUsers.firstOrNull { it.uid == comment.authorUid }
                        }
                        ReelCommentRow(
                            comment = comment,
                            isFounderAuthor = isFounderAdminProfile(commentAuthor),
                            onClickAuthor = { onOpenAuthorProfile(comment.authorUid) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it.take(500) },
                    placeholder = { Text("Add a comment...", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reel_comment_input"),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                IconButton(
                    enabled = commentDraft.isNotBlank(),
                    onClick = {
                        val draft = commentDraft
                        commentDraft = ""
                        viewModel.addReelComment(reel.id, draft)
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (commentDraft.isNotBlank()) NeonCyan else GlassSurface)
                        .testTag("reel_comment_send")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Post comment",
                        tint = if (commentDraft.isNotBlank()) Color.Black else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ReelCommentRow(
    comment: ReelComment,
    isFounderAuthor: Boolean = false,
    onClickAuthor: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isFounderAuthor) ObsidianGoldPalette.ObsidianCard.copy(alpha = 0.88f)
                else GlassSurface.copy(alpha = 0.72f)
            )
            .let { mod ->
                if (isFounderAuthor) {
                    mod.border(0.9.dp, ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(12.dp))
                } else mod
            }
            .clickable(onClick = onClickAuthor)
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (isFounderAuthor) {
            FounderAnimatedGoldAvatarRing(avatarSize = 34.dp) {
                UserAvatar(
                    photoUrl = comment.authorPhotoUrl,
                    displayName = comment.authorName,
                    size = 34.dp
                )
            }
        } else {
            UserAvatar(
                photoUrl = comment.authorPhotoUrl,
                displayName = comment.authorName,
                size = 34.dp
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = comment.authorName.ifBlank { "X Flox Creator" },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isFounderAuthor) ObsidianGoldPalette.GoldBright else NeonCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isFounderAuthor) {
                    FounderCrownVerifiedBadge(size = 14.dp)
                }
            }
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}
