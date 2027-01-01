package com.arshfaris.xflox.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.projection.MediaProjectionManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallMissed
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.arshfaris.xflox.model.FollowStatus
import com.arshfaris.xflox.model.StoryItem
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.computeChatId
import com.arshfaris.xflox.model.effectiveXfxId
import com.arshfaris.xflox.security.VaultBiometricHelper
import com.arshfaris.xflox.ui.components.FullScreenMediaViewerDialog
import com.arshfaris.xflox.ui.components.MediaViewerPayload
import com.arshfaris.xflox.security.observeTouchesNonConsuming
import com.arshfaris.xflox.ui.components.ChatListOnlineNowRow
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.CyberFloating3DOrbButton
import com.arshfaris.xflox.ui.components.DiamondStarSendGlyph
import com.arshfaris.xflox.ui.components.EmeraldOnlineBright
import com.arshfaris.xflox.ui.components.EmeraldOnlineGreen
import com.arshfaris.xflox.ui.components.FollowActionButton
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.GradientHeaderTitle
import com.arshfaris.xflox.ui.components.LiquidWaterDropletKeyboard
import com.arshfaris.xflox.ui.components.OnlineEmeraldBadge
import com.arshfaris.xflox.ui.components.PulsingTypingBadge
import com.arshfaris.xflox.ui.components.SapphireWaterRippleSearchBar
import com.arshfaris.xflox.ui.components.TopProfileCrownButton
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.UserVerificationBadge
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale

private val ChatCyberCyan = Color(0xFF00F0FF)
private val ChatCyberMagenta = Color(0xFFFF1E86)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatListScreen(
    viewModel: XfloxViewModel,
    onOpenChat: (String) -> Unit,
    onBackHome: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    val users by viewModel.chatPeers.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val floxers by viewModel.floxers.collectAsStateWithLifecycle()
    val floxing by viewModel.floxing.collectAsStateWithLifecycle()
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val isDecoyVaultMode by viewModel.isDecoyVaultMode.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val liveRooms by viewModel.liveRooms.collectAsStateWithLifecycle()
    val ownerReverifyNonce by viewModel.ownerReverifyNonce.collectAsStateWithLifecycle()
    val founderProfile by viewModel.founderProfile.collectAsStateWithLifecycle()
    val userNotes by viewModel.userNotes.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val callHistory by viewModel.callHistory.collectAsStateWithLifecycle()
    val missedCalls by viewModel.missedCalls.collectAsStateWithLifecycle()
    val typingPeers by viewModel.typingPeers.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    var showMutualOnly by remember { mutableStateOf(false) }
    var showCallsTab by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var useCustomSearchKeyboard by remember { mutableStateOf(true) }
    var showSearchLiquidKeyboard by remember { mutableStateOf(false) }
    var showVaultGate by remember { mutableStateOf(false) }
    var showVaultSettings by remember { mutableStateOf(false) }
    var showOwnerShieldDialog by remember { mutableStateOf(false) }
    var showLiveRoomsSheet by remember { mutableStateOf(false) }
    var activeDecoyThread by remember { mutableStateOf<DecoyVaultChatThread?>(null) }
    var pendingUnfollowPeer by remember { mutableStateOf<UserProfile?>(null) }
    var inspectedProfileUid by remember { mutableStateOf<String?>(null) }
    var viewingStory by remember { mutableStateOf<StoryItem?>(null) }
    var activeSharedMediaPeer by remember { mutableStateOf<UserProfile?>(null) }
    var contextMenuPeer by remember { mutableStateOf<UserProfile?>(null) }
    var pendingClearChatPeer by remember { mutableStateOf<UserProfile?>(null) }
    var showNoteEditorDialog by remember { mutableStateOf(false) }
    var inspectedFriendNote by remember { mutableStateOf<com.arshfaris.xflox.model.UserNote?>(null) }
    val selfUid = currentUser.uid.ifBlank { viewModel.currentUserId }
    val anyVaultOpen = isVaultUnlocked || isDecoyVaultMode

    val listFaceStore = remember(context) { com.arshfaris.xflox.security.OwnerFaceTemplateStore(context) }
    val listFaceRevision by com.arshfaris.xflox.security.OwnerFaceTemplateStore.revision.collectAsStateWithLifecycle()
    val listSavedTemplate = remember(listFaceStore, listFaceRevision) { listFaceStore.loadTemplate() }
    val listGripStore = remember(context) { com.arshfaris.xflox.security.OwnerGripGestureStore(context) }
    val listGripRevision by com.arshfaris.xflox.security.OwnerGripGestureStore.revision.collectAsStateWithLifecycle()
    val listSavedGripProfile = remember(listGripStore, listGripRevision) { listGripStore.loadProfile() }
    val listLifecycleOwner = LocalLifecycleOwner.current
    val listTouchPickupEvaluator = remember { com.arshfaris.xflox.security.OwnerPickupTouchEvaluator() }

    val listAutoGuardEnabled = prefs.ownerChatShieldEnabled &&
        prefs.ownerAutoLockOnTouchAndNotification &&
        listSavedTemplate != null

    val isStealthPrivateModeArmed = com.arshfaris.xflox.security.OwnerStealthVisibilityEvaluator.isStealthArmed(
        stealthEnabled = prefs.stealthPrivateChatsEnabled,
        hasFaceTemplate = listSavedTemplate != null,
        hasGripProfile = listSavedGripProfile != null
    )

    var listShieldReason by remember(listAutoGuardEnabled, isStealthPrivateModeArmed, listSavedTemplate) {
        mutableStateOf(
            if (listAutoGuardEnabled || (isStealthPrivateModeArmed && listSavedTemplate != null)) {
                com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
            } else {
                com.arshfaris.xflox.security.PeepThreatReason.NONE
            }
        )
    }

    var motionSnapshot by remember { mutableStateOf(com.arshfaris.xflox.security.OwnerMotionSnapshot()) }
    var wristFlickUnlocked by remember { mutableStateOf(false) }
    var isScreenPaused by remember { mutableStateOf(false) }

    LaunchedEffect(ownerReverifyNonce) {
        if (ownerReverifyNonce > 0 && (listAutoGuardEnabled || isStealthPrivateModeArmed)) {
            listTouchPickupEvaluator.markNeedsVerification()
            wristFlickUnlocked = false
            listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
        }
    }

    DisposableEffect(listLifecycleOwner, listAutoGuardEnabled, isStealthPrivateModeArmed, prefs.antiPeepAutoHideOnPause) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isScreenPaused = false
                    if (isStealthPrivateModeArmed) {
                        wristFlickUnlocked = false
                        if (listSavedTemplate != null) {
                            listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
                        }
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isScreenPaused = true
                    wristFlickUnlocked = false
                    if ((listAutoGuardEnabled && prefs.antiPeepAutoHideOnPause) || isStealthPrivateModeArmed) {
                        listTouchPickupEvaluator.markNeedsVerification()
                        listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
                    }
                }
                else -> Unit
            }
        }
        listLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { listLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isSmartPowerSave = com.arshfaris.xflox.security.LocalSmartPowerSaveActive.current
    val silentFaceCheckActive = (listAutoGuardEnabled || (isStealthPrivateModeArmed && listSavedTemplate != null)) && !isSmartPowerSave
    com.arshfaris.xflox.security.OwnerFaceMatcherGuard(
        enabled = silentFaceCheckActive,
        template = listSavedTemplate,
        isCallActive = activeCall != null,
        onMatchStateChanged = { reason ->
            if (reason == com.arshfaris.xflox.security.PeepThreatReason.NONE) {
                listTouchPickupEvaluator.markOwnerVerified(android.os.SystemClock.elapsedRealtime())
            } else if (
                reason == com.arshfaris.xflox.security.PeepThreatReason.UNKNOWN_FACE ||
                reason == com.arshfaris.xflox.security.PeepThreatReason.MULTIPLE_FACES ||
                reason == com.arshfaris.xflox.security.PeepThreatReason.SIDE_TILT
            ) {
                wristFlickUnlocked = false
            }
            listShieldReason = reason
        }
    )

    com.arshfaris.xflox.security.OwnerGripMotionMonitor(
        enabled = isStealthPrivateModeArmed && !isSmartPowerSave,
        profile = listSavedGripProfile,
        wristFlickEnabled = prefs.wristFlickPrivateRevealEnabled,
        onMotionChanged = { snapshot ->
            motionSnapshot = snapshot
            if ((prefs.flatTableAutoHideEnabled && snapshot.isFlatOnTable) || snapshot.isUnauthorizedTilt) {
                wristFlickUnlocked = false
            }
        },
        onWristFlick = {
            if (!motionSnapshot.isFlatOnTable && !motionSnapshot.isUnauthorizedTilt) {
                wristFlickUnlocked = true
            }
        }
    )

    com.arshfaris.xflox.security.OwnerTiltGuard(
        enabled = listAutoGuardEnabled &&
            prefs.antiPeepTiltEnabled &&
            listShieldReason == com.arshfaris.xflox.security.PeepThreatReason.NONE,
        onThreat = { reason ->
            listTouchPickupEvaluator.markNeedsVerification()
            wristFlickUnlocked = false
            listShieldReason = reason
        }
    )

    com.arshfaris.xflox.security.OwnerTouchPickupSensorMonitor(
        enabled = listAutoGuardEnabled &&
            listShieldReason == com.arshfaris.xflox.security.PeepThreatReason.NONE &&
            activeCall == null,
        evaluator = listTouchPickupEvaluator,
        onRequireVerification = {
            listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
        }
    )

    val isPrivateChatsStealthRevealed = isStealthPrivateModeArmed &&
        com.arshfaris.xflox.security.OwnerStealthVisibilityEvaluator.shouldRevealPrivateChats(
            com.arshfaris.xflox.security.OwnerStealthSignals(
                stealthEnabled = prefs.stealthPrivateChatsEnabled,
                hasFaceTemplate = listSavedTemplate != null,
                hasGripProfile = listSavedGripProfile != null,
                flatTableAutoHideEnabled = prefs.flatTableAutoHideEnabled,
                isFlatOnTable = motionSnapshot.isFlatOnTable,
                gripMatched = motionSnapshot.gripMatched,
                isUnauthorizedTilt = motionSnapshot.isUnauthorizedTilt,
                faceReason = listShieldReason,
                wristFlickUnlocked = wristFlickUnlocked,
                isPausedOrBackgrounded = isScreenPaused
            )
        )

    LaunchedEffect(isStealthPrivateModeArmed, isPrivateChatsStealthRevealed) {
        if (isStealthPrivateModeArmed && !isPrivateChatsStealthRevealed && isVaultUnlocked) {
            viewModel.lockVaultSession()
        }
    }

    val isChatListShieldHidden = listAutoGuardEnabled &&
        listShieldReason != com.arshfaris.xflox.security.PeepThreatReason.NONE

    var pendingCallTarget by remember { mutableStateOf<Pair<UserProfile, Boolean>?>(null) }
    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val target = pendingCallTarget
        pendingCallTarget = null
        if (target != null) {
            val (peer, isVideo) = target
            val audioOk = grants[Manifest.permission.RECORD_AUDIO] == true
            val camOk = !isVideo || grants[Manifest.permission.CAMERA] == true
            if (audioOk && camOk) {
                viewModel.startCall(peer, isVideo)
            } else {
                viewModel.postStatusMessage("Microphone/Camera permission required for live calls")
            }
        }
    }

    fun startRealCall(peer: UserProfile, isVideo: Boolean) {
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (isVideo) needed.add(Manifest.permission.CAMERA)
        val granted = needed.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (granted) {
            viewModel.startCall(peer, isVideo)
        } else {
            pendingCallTarget = peer to isVideo
            callPermissionLauncher.launch(needed.toTypedArray())
        }
    }

    LaunchedEffect(searchQuery) {
        viewModel.refreshUserSearch(searchQuery)
    }

    val basePeers = remember(users, floxers, floxing, showMutualOnly, searchQuery, viewModel.currentUserId) {
        users
            .filter { it.uid != viewModel.currentUserId && !it.isSuspended }
            .filter { user ->
                (searchQuery.isNotBlank() && com.arshfaris.xflox.ui.components.isFounderAdminProfile(user)) ||
                    searchQuery.isBlank() ||
                    user.displayName.contains(searchQuery, ignoreCase = true) ||
                    user.handle.contains(searchQuery, ignoreCase = true) ||
                    user.shortCode.contains(searchQuery, ignoreCase = true)
            }
            .filter { user ->
                if (!showMutualOnly) true
                else (user.uid in floxing && user.uid in floxers)
            }
            .sortedWith(
                compareByDescending<UserProfile> {
                    searchQuery.isNotBlank() && com.arshfaris.xflox.ui.components.isFounderAdminProfile(it)
                }.thenByDescending {
                    it.uid in floxing && it.uid in floxers
                }
            )
    }

    val lockedPeers = remember(users, vaultState.lockedPeerUids, viewModel.currentUserId) {
        users.filter {
            it.uid != viewModel.currentUserId && !it.isSuspended && it.uid in vaultState.lockedPeerUids
        }
    }

    val peers = remember(basePeers, vaultState.lockedPeerUids) {
        basePeers.filter { it.uid !in vaultState.lockedPeerUids }
    }

    CosmicBackdrop(modifier = Modifier.fillMaxSize(), allowCustomWallpaper = true) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .observeTouchesNonConsuming(
                enabled = listAutoGuardEnabled &&
                    listShieldReason == com.arshfaris.xflox.security.PeepThreatReason.NONE &&
                    activeCall == null
            ) {
                if (listTouchPickupEvaluator.onTouchDetected(android.os.SystemClock.elapsedRealtime())) {
                    listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.VERIFYING_OWNER
                }
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sleek Frosted Cyber Messages Header with 3D Neon Orbs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberFloating3DOrbButton(
                        onClick = onBackHome,
                        orbSize = 40.dp,
                        ringStart = ChatCyberCyan,
                        ringEnd = NeonViolet,
                        testTag = "chat_list_back_button"
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    @OptIn(ExperimentalFoundationApi::class)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    val hostActivity = context as? FragmentActivity
                                    if (hostActivity != null && VaultBiometricHelper.canAuthenticateOwner(context)) {
                                        VaultBiometricHelper.authenticateOwner(
                                            activity = hostActivity,
                                            title = "Verify Owner",
                                            subtitle = "Confirm identity to reveal hidden chats",
                                            onAuthenticated = {
                                                wristFlickUnlocked = true
                                                viewModel.unlockVaultFromStealthOwnerCheck()
                                            },
                                            onFailureOrError = {
                                                if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                                    showVaultGate = true
                                                }
                                            }
                                        )
                                    } else if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                        showVaultGate = true
                                    } else {
                                        wristFlickUnlocked = true
                                        viewModel.unlockVaultFromStealthOwnerCheck()
                                    }
                                }
                            )
                            .padding(vertical = 2.dp)
                            .testTag("chat_list_stealth_header_trigger")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "X FLOX • Messages",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            DiamondStarSendGlyph(
                                tint = Color(0xFFC084FC),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = currentUser.handle.trim().removePrefix("@").let { if (it.isNotBlank()) "@$it • Live Sapphire Mesh" else "Direct Messages" },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChatCyberCyan
                        )
                    }
                    CyberFloating3DOrbButton(
                        onClick = { showOwnerShieldDialog = true },
                        orbSize = 40.dp,
                        ringStart = if (prefs.ownerChatShieldEnabled) NeonMint else ChatCyberCyan,
                        ringEnd = if (prefs.ownerChatShieldEnabled) ChatCyberCyan else ChatCyberMagenta,
                        isActive = prefs.ownerChatShieldEnabled,
                        testTag = "chat_list_owner_shield_button"
                    ) {
                        Icon(
                            imageVector = if (prefs.ownerChatShieldEnabled) Icons.Rounded.Security else Icons.Rounded.Shield,
                            contentDescription = if (prefs.ownerChatShieldEnabled) "Owner-Only Shield Active" else "Enable Owner-Only Shield",
                            tint = if (prefs.ownerChatShieldEnabled) NeonMint else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    TopProfileCrownButton(
                        onClick = onOpenProfile,
                        testTag = "top_profile_button"
                    )
                }
            }

            // Subtle Founder Online Pulse Pill
            val activeFounder = founderProfile
            val founderPresence = activeFounder?.let { viewModel.resolveVisiblePresenceFor(it, nowMillis) }
            if (activeFounder != null && founderPresence?.visible == true && founderPresence.isOnline && activeFounder.uid != viewModel.currentUserId) {
                item(key = "chat_founder_online_pill") {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        com.arshfaris.xflox.ui.components.FounderOnlinePulsePill(
                            onClick = { inspectedProfileUid = activeFounder.uid }
                        )
                    }
                }
            }

            // Sapphire Frosted-Glass Water-Ripple Search Bar
            item(key = "always_visible_chat_search") {
                SapphireWaterRippleSearchBar(
                    query = searchQuery,
                    placeholder = "Search friends or vibes...",
                    useCustomKeyboard = useCustomSearchKeyboard,
                    isFocusedOrActive = showSearchLiquidKeyboard,
                    onQueryChange = { searchQuery = it },
                    onTapActivate = {
                        if (useCustomSearchKeyboard) {
                            keyboardController?.hide()
                            showSearchLiquidKeyboard = true
                        }
                    },
                    onToggleKeyboardMode = {
                        useCustomSearchKeyboard = !useCustomSearchKeyboard
                        if (useCustomSearchKeyboard) {
                            keyboardController?.hide()
                            showSearchLiquidKeyboard = true
                        } else {
                            showSearchLiquidKeyboard = false
                            keyboardController?.show()
                        }
                    },
                    onSearchAction = {
                        showSearchLiquidKeyboard = false
                        keyboardController?.hide()
                    },
                    testTag = "chat_search_input",
                    modifier = Modifier.typingLoveBubbleAnchor(searchQuery)
                )
            }

            // Filter Chips + Live Rooms Launcher
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(
                        selected = !showMutualOnly && !showCallsTab,
                        onClick = {
                            showMutualOnly = false
                            showCallsTab = false
                        },
                        label = {
                            val visibleCount = if (isStealthPrivateModeArmed && !isPrivateChatsStealthRevealed) {
                                peers.size
                            } else {
                                basePeers.size
                            }
                            Text("All People ($visibleCount)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChatCyberMagenta.copy(alpha = 0.24f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_all_chats")
                    )
                    FilterChip(
                        selected = showMutualOnly && !showCallsTab,
                        onClick = {
                            showMutualOnly = true
                            showCallsTab = false
                        },
                        label = { Text("Mutual Unlocked") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonMint.copy(alpha = 0.20f),
                            selectedLabelColor = ChatCyberCyan
                        ),
                        modifier = Modifier.testTag("filter_mutual_chats")
                    )
                    FilterChip(
                        selected = showCallsTab,
                        onClick = { showCallsTab = !showCallsTab },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text("Calls")
                                if (missedCalls.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${missedCalls.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.06f),
                            labelColor = TextPrimary,
                            iconColor = if (missedCalls.isNotEmpty()) Color(0xFFEF4444) else ChatCyberCyan,
                            selectedContainerColor = ChatCyberCyan.copy(alpha = 0.26f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("filter_calls_tab")
                    )
                    FilterChip(
                        selected = showLiveRoomsSheet,
                        onClick = { showLiveRoomsSheet = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Live Rooms (${liveRooms.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ChatCyberCyan.copy(alpha = 0.14f),
                            labelColor = ChatCyberCyan,
                            iconColor = ChatCyberCyan,
                            selectedContainerColor = ChatCyberCyan.copy(alpha = 0.28f),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("chat_list_live_rooms_button")
                    )
                }
            }

            if (!showCallsTab && searchQuery.isBlank()) {
                item(key = "online_now_horizontal_strip") {
                    val onlinePeers = remember(peers, nowMillis) {
                        peers.filter { candidate ->
                            val p = viewModel.resolveVisiblePresenceFor(candidate, nowMillis)
                            p.visible && p.isOnline
                        }
                    }
                    val typingPeerSet = remember(typingPeers, nowMillis) {
                        typingPeers.filterValues { it > nowMillis }.keys
                    }
                    ChatListOnlineNowRow(
                        onlinePeers = onlinePeers,
                        typingPeerUids = typingPeerSet,
                        onNewStoryVibe = { showNoteEditorDialog = true },
                        onOpenPeerChat = onOpenChat
                    )
                }
            }

            if (showCallsTab) {
                if (callHistory.isEmpty()) {
                    item(key = "calls_empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = ChatCyberCyan.copy(alpha = 0.7f),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No call history yet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Audio & video calls placed inside chats will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(callHistory, key = { "call_${it.callId}_${it.createdAt}" }) { call ->
                        val isOutgoing = call.callerUid == selfUid
                        val isMissed = !isOutgoing && call.status.equals("missed", ignoreCase = true)
                        val otherUid = if (isOutgoing) call.calleeUid else call.callerUid
                        val otherName = (if (isOutgoing) call.calleeName else call.callerName)
                            .ifBlank { "X Flox User" }
                        val otherPhoto = if (isOutgoing) call.calleePhotoUrl else call.callerPhotoUrl
                        val directionIcon = when {
                            isMissed -> Icons.Rounded.CallMissed
                            isOutgoing -> Icons.Rounded.CallMade
                            else -> Icons.Rounded.CallReceived
                        }
                        val directionTint = when {
                            isMissed -> Color(0xFFEF4444)
                            isOutgoing -> Color(0xFF38BDF8)
                            else -> Color(0xFF22C55E)
                        }
                        val directionLabel = when {
                            isMissed -> "Missed"
                            isOutgoing -> "Outgoing"
                            else -> "Incoming"
                        }
                        val timeLabel = remember(call.createdAt) {
                            if (call.createdAt <= 0L) ""
                            else java.text.SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                .format(java.util.Date(call.createdAt))
                        }
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = otherUid.isNotBlank()) { onOpenChat(otherUid) }
                                .testTag("call_log_item_${call.callId}"),
                            borderBrush = Brush.linearGradient(
                                listOf(directionTint.copy(alpha = 0.55f), GlassBorderLight.copy(alpha = 0.3f))
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 13.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                UserAvatar(
                                    photoUrl = otherPhoto,
                                    displayName = otherName,
                                    size = 44.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = otherName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isMissed) Color(0xFFF87171) else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = directionIcon,
                                            contentDescription = directionLabel,
                                            tint = directionTint,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = buildString {
                                                append(directionLabel)
                                                append(if (call.videoCall) " • Video" else " • Audio")
                                                if (timeLabel.isNotBlank()) {
                                                    append(" • ")
                                                    append(timeLabel)
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = directionTint.copy(alpha = 0.92f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (call.videoCall) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                    contentDescription = if (call.videoCall) "Video call" else "Audio call",
                                    tint = ChatCyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            } else {

            // 24-Hour Notes / Thought Bubble Tray + Messages Label + Clean Pinned Personal Chat
            if (searchQuery.isBlank() && selfUid.isNotBlank()) {
                item(key = "chat_user_notes_tray") {
                    val activeNotes = remember(userNotes, nowMillis) {
                        userNotes.filter { it.isActive(nowMillis) }
                    }
                    val myNote = activeNotes.firstOrNull { it.uid == selfUid }
                    val friendNotes = activeNotes.filter { it.uid != selfUid }
                    UserNotesTray(
                        currentUser = currentUser,
                        myNote = myNote,
                        friendNotes = friendNotes,
                        onEditMyNote = { showNoteEditorDialog = true },
                        onTapFriendNote = { note -> inspectedFriendNote = note }
                    )
                }

                item(key = "messages_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Messages",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${peers.size} friends",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChatCyberCyan
                        )
                    }
                }

                item(key = "personal_self_chat_row") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenChat(selfUid) }
                            .testTag("chat_list_self_chat"),
                        borderBrush = Brush.horizontalGradient(
                            listOf(ChatCyberCyan.copy(alpha = 0.72f), NeonViolet.copy(alpha = 0.50f), ChatCyberMagenta.copy(alpha = 0.72f))
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(
                                        2.dp,
                                        Brush.sweepGradient(listOf(ChatCyberCyan, ChatCyberMagenta, NeonViolet, ChatCyberCyan)),
                                        CircleShape
                                    )
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    photoUrl = currentUser.photoUrl,
                                    displayName = currentUser.displayName,
                                    size = 46.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${currentUser.displayName.ifBlank { "You" }} (You)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (prefs.ownerChatShieldEnabled) {
                                        "Lock-Free Face Shield ON • Local only"
                                    } else {
                                        "Tap to open chat • Voice notes & calls inside"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (prefs.ownerChatShieldEnabled) NeonMint else Color(0xFF9EB0CC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            CyberFloating3DOrbButton(
                                onClick = { onOpenChat(selfUid) },
                                orbSize = 40.dp,
                                ringStart = ChatCyberMagenta,
                                ringEnd = ChatCyberCyan,
                                isActive = true
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Open chat",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            val showPrivateVaultSection = when {
                isStealthPrivateModeArmed -> lockedPeers.isNotEmpty() && isPrivateChatsStealthRevealed
                else -> (lockedPeers.isNotEmpty() && isVaultUnlocked) || isDecoyVaultMode
            }
            if (isStealthPrivateModeArmed) {
                item(key = "stealth_private_chats_section") {
                    AnimatedVisibility(
                        visible = showPrivateVaultSection,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .testTag("stealth_private_chats_card"),
                            borderBrush = Brush.horizontalGradient(
                                listOf(NeonMint.copy(alpha = 0.85f), ChatCyberCyan.copy(alpha = 0.80f), NeonViolet.copy(alpha = 0.65f))
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(NeonMint.copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LockOpen,
                                            contentDescription = "Private Chats Revealed",
                                            tint = NeonMint
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Private Chats (${lockedPeers.size})",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Owner recognized • Auto-hides when away",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeonMint
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            wristFlickUnlocked = false
                                            listShieldReason = com.arshfaris.xflox.security.PeepThreatReason.OWNER_AWAY
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ChatCyberCyan.copy(alpha = 0.6f)),
                                        modifier = Modifier.testTag("stealth_private_chats_hide_button")
                                    ) {
                                        Text("Hide", color = ChatCyberCyan)
                                    }
                                }
                                lockedPeers.forEach { lockedPeer ->
                                    LockedPeerRow(
                                        peer = lockedPeer,
                                        onOpen = {
                                            viewModel.unlockVaultFromStealthOwnerCheck()
                                            onOpenChat(lockedPeer.uid)
                                        },
                                        onUnhide = { viewModel.setChatLocked(lockedPeer.uid, false) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (showPrivateVaultSection) {
                val displayedVaultCount = if (isDecoyVaultMode) DefaultDecoyThreads.size else lockedPeers.size
                item(key = "locked_chats_vault_section") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                if (!anyVaultOpen) {
                                    val hostActivity = context as? FragmentActivity
                                    if (hostActivity != null && VaultBiometricHelper.canAuthenticateOwner(context)) {
                                        VaultBiometricHelper.authenticateOwner(
                                            activity = hostActivity,
                                            title = "Hidden Chats",
                                            subtitle = "Verify with Fingerprint or Face ID to unlock hidden chats",
                                            onAuthenticated = { viewModel.unlockWithBiometric() },
                                            onFailureOrError = { err ->
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                                if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                                    showVaultGate = true
                                                }
                                            }
                                        )
                                    } else if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                        showVaultGate = true
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Enroll device Fingerprint/Face ID or set a Vault PIN to open Hidden Chats",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        showVaultSettings = true
                                    }
                                }
                            }
                            .testTag("locked_chats_vault_card"),
                        borderBrush = Brush.horizontalGradient(
                            listOf(ChatCyberCyan.copy(alpha = 0.65f), ChatCyberMagenta.copy(alpha = 0.65f), NeonViolet.copy(alpha = 0.65f))
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(NeonViolet.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (anyVaultOpen) Icons.Rounded.LockOpen else Icons.Rounded.Security,
                                        contentDescription = "Hidden & Locked Chats",
                                        tint = if (anyVaultOpen) NeonMint else ChatCyberCyan
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hidden Chats ($displayedVaultCount)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (anyVaultOpen) {
                                            "Biometric verified • Tap to open or Unhide"
                                        } else {
                                            "Tap to verify Fingerprint or Face ID"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (anyVaultOpen) NeonMint else ChatCyberCyan
                                    )
                                }
                                if (anyVaultOpen) {
                                    OutlinedButton(
                                        onClick = { viewModel.lockVaultSession() },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ChatCyberMagenta.copy(alpha = 0.6f))
                                    ) {
                                        Text("Lock", color = ChatCyberMagenta)
                                    }
                                }
                            }

                            if (isDecoyVaultMode) {
                                DefaultDecoyThreads.forEach { thread ->
                                    DecoyThreadRow(
                                        thread = thread,
                                        onOpen = { activeDecoyThread = thread }
                                    )
                                }
                            } else if (isVaultUnlocked) {
                                lockedPeers.forEach { lockedPeer ->
                                    LockedPeerRow(
                                        peer = lockedPeer,
                                        onOpen = { onOpenChat(lockedPeer.uid) },
                                        onUnhide = { viewModel.setChatLocked(lockedPeer.uid, false) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (peers.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "No user found for \"$searchQuery\""
                                showMutualOnly -> "No mutual friends yet"
                                else -> "Search friends by name, username, or XF-ID above"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(peers, key = { it.uid }) { peer ->
                    val status = when {
                        peer.uid in floxing && peer.uid in floxers -> FollowStatus.MUTUAL
                        peer.uid in floxing -> FollowStatus.FOLLOWING
                        peer.uid in floxers -> FollowStatus.FOLLOW_BACK
                        else -> FollowStatus.NONE
                    }
                    val isBlocked = peer.uid in blockedUsers
                    val isMutual = status == FollowStatus.MUTUAL && !isBlocked

                    val isPeerFounder = com.arshfaris.xflox.ui.components.isFounderAdminProfile(peer)
                    Box(modifier = Modifier.fillMaxWidth()) {
                    @OptIn(ExperimentalFoundationApi::class)
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .combinedClickable(
                                onClick = { onOpenChat(peer.uid) },
                                onLongClick = { contextMenuPeer = peer }
                            )
                            .testTag("chat_list_item_${peer.uid}"),
                        borderBrush = when {
                            isPeerFounder -> com.arshfaris.xflox.ui.components.ObsidianGoldPalette.GoldLinearBrush
                            (typingPeers[peer.uid] ?: 0L) > nowMillis -> Brush.linearGradient(
                                listOf(ChatCyberCyan, Color(0xFF38BDF8), Color(0xFFA855F7))
                            )
                            isMutual -> Brush.linearGradient(
                                listOf(Color(0xAA38BDF8), Color(0x661E3A5F), Color(0xAA8B5CF6))
                            )
                            else -> Brush.linearGradient(
                                listOf(Color(0x8838BDF8), Color(0x558B5CF6))
                            )
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val peerPresence = viewModel.resolveVisiblePresenceFor(peer, nowMillis)
                                val isPeerTyping = (typingPeers[peer.uid] ?: 0L) > nowMillis
                                val peerStories = remember(stories, peer.uid, nowMillis) {
                                    stories.filter {
                                        it.authorUid == peer.uid && (it.expiresAt <= 0L || it.expiresAt > nowMillis)
                                    }
                                }
                                val hasStory = peerStories.isNotEmpty()

                                Box {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = when {
                                                    isPeerTyping || (peerPresence.visible && peerPresence.isOnline) -> 2.4.dp
                                                    hasStory -> 2.5.dp
                                                    isMutual -> 1.8.dp
                                                    else -> 1.2.dp
                                                },
                                                brush = when {
                                                    isPeerTyping -> Brush.sweepGradient(listOf(ChatCyberCyan, Color(0xFF38BDF8), ChatCyberCyan))
                                                    peerPresence.visible && peerPresence.isOnline -> Brush.sweepGradient(listOf(EmeraldOnlineGreen, EmeraldOnlineBright, EmeraldOnlineGreen))
                                                    hasStory -> Brush.sweepGradient(listOf(ChatCyberCyan, ChatCyberMagenta, NeonViolet, ChatCyberCyan))
                                                    else -> Brush.sweepGradient(listOf(ChatCyberCyan, NeonViolet, ChatCyberMagenta, ChatCyberCyan))
                                                },
                                                shape = CircleShape
                                            )
                                            .padding(2.5.dp)
                                            .clickable {
                                                if (hasStory) {
                                                    viewingStory = peerStories.first()
                                                } else {
                                                    inspectedProfileUid = peer.uid
                                                }
                                            }
                                            .testTag("chat_peer_avatar_${peer.uid}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isPeerFounder) {
                                            com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing(
                                                avatarSize = 46.dp,
                                                ringWidth = 2.dp
                                            ) {
                                                UserAvatar(
                                                    photoUrl = peer.photoUrl,
                                                    displayName = peer.displayName,
                                                    size = 46.dp
                                                )
                                            }
                                        } else {
                                            UserAvatar(
                                                photoUrl = peer.photoUrl,
                                                displayName = peer.displayName,
                                                size = 48.dp
                                            )
                                        }
                                    }
                                    if (peerPresence.visible && peerPresence.isOnline) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF061326))
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldOnlineBright)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = peer.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isPeerFounder) com.arshfaris.xflox.ui.components.ObsidianGoldPalette.GoldBright else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        UserVerificationBadge(user = peer, size = 15.dp)
                                        if (isPeerFounder) {
                                            com.arshfaris.xflox.ui.components.OfficialCreatorChip()
                                        }
                                    }
                                    if (isPeerTyping) {
                                        PulsingTypingBadge(
                                            label = "Typing...",
                                            dotColor = ChatCyberCyan,
                                            modifier = Modifier.padding(top = 1.dp)
                                        )
                                    } else if (peerPresence.visible && peerPresence.isOnline) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OnlineEmeraldBadge(compact = false)
                                            if (peerPresence.label.isNotBlank() && !peerPresence.label.equals("Online", ignoreCase = true)) {
                                                Text(
                                                    text = peerPresence.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = EmeraldOnlineBright,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    } else if (peerPresence.visible && peerPresence.label.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(TextSecondary.copy(alpha = 0.6f))
                                            )
                                            Text(
                                                text = peerPresence.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMutual) Icons.Rounded.VerifiedUser else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (isMutual) NeonMint else NeonOrange,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = when {
                                                isBlocked -> "Blocked"
                                                prefs.ownerChatShieldEnabled -> "Protected • Owner only"
                                                isMutual -> "Unlocked • Chat & HD Calls ready"
                                                status == FollowStatus.FOLLOW_BACK -> "Flox Back to unlock calls"
                                                status == FollowStatus.FOLLOWING -> "Waiting to Flox Back"
                                                else -> "${peer.handle.trim().removePrefix("@").ifBlank { peer.effectiveXfxId }} • Mutual Flox ⚡"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                prefs.ownerChatShieldEnabled && !isBlocked -> NeonMint
                                                isMutual -> ChatCyberCyan
                                                else -> TextSecondary
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { activeSharedMediaPeer = peer },
                                        modifier = Modifier.testTag("chat_shared_media_${peer.uid}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoLibrary,
                                            contentDescription = "Shared Media",
                                            tint = ChatCyberCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.setChatLocked(peer.uid, true)
                                            viewModel.lockVaultSession()
                                        },
                                        modifier = Modifier.testTag("chat_hide_peer_${peer.uid}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VisibilityOff,
                                            contentDescription = "Hide chat",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                if (!isMutual && !isBlocked) {
                                    FollowActionButton(
                                        status = status,
                                        onClick = {
                                            if (status == FollowStatus.FOLLOWING || status == FollowStatus.MUTUAL) {
                                                pendingUnfollowPeer = peer
                                            } else {
                                                viewModel.toggleFollow(peer.uid)
                                            }
                                        },
                                        testTag = "chat_list_follow_${peer.uid}"
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                if (isBlocked) NeonOrange.copy(alpha = 0.14f)
                                                else Color(0xCC0A1322)
                                            )
                                            .border(
                                                width = 1.dp,
                                                brush = Brush.horizontalGradient(
                                                    if (isBlocked) listOf(NeonOrange, NeonDanger)
                                                    else listOf(ChatCyberCyan.copy(alpha = 0.78f), ChatCyberMagenta.copy(alpha = 0.75f))
                                                ),
                                                shape = RoundedCornerShape(999.dp)
                                            )
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (isBlocked) "Blocked" else "Open Chat",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isBlocked) NeonOrange else ChatCyberCyan
                                        )
                                    }
                                }
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = contextMenuPeer?.uid == peer.uid,
                        onDismissRequest = { contextMenuPeer = null },
                        modifier = Modifier.background(Color(0xFF0E1424))
                    ) {
                        DropdownMenuItem(
                            text = { Text("Hide Chat (Stealth Mode)", color = ChatCyberCyan) },
                            leadingIcon = {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = ChatCyberCyan)
                            },
                            modifier = Modifier.testTag("chat_long_press_hide_${peer.uid}"),
                            onClick = {
                                contextMenuPeer = null
                                viewModel.setChatLocked(peer.uid, true)
                                viewModel.lockVaultSession()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Shared Media", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = NeonViolet)
                            },
                            onClick = {
                                contextMenuPeer = null
                                activeSharedMediaPeer = peer
                            }
                        )
                        HorizontalDivider(color = GlassBorderLight)
                        DropdownMenuItem(
                            text = { Text("Clear Chat", color = NeonDanger) },
                            leadingIcon = {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = NeonDanger)
                            },
                            modifier = Modifier.testTag("chat_long_press_clear_${peer.uid}"),
                            onClick = {
                                contextMenuPeer = null
                                pendingClearChatPeer = peer
                            }
                        )
                    }
                    }
                }
            }
            }
        }

        LiquidWaterDropletKeyboard(
            visible = useCustomSearchKeyboard && showSearchLiquidKeyboard,
            text = searchQuery,
            actionLabel = "Search",
            onTextChange = { searchQuery = it },
            onActionClick = { showSearchLiquidKeyboard = false },
            onSwitchToSystemKeyboard = {
                useCustomSearchKeyboard = false
                showSearchLiquidKeyboard = false
                keyboardController?.show()
            },
            onHide = { showSearchLiquidKeyboard = false },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 600.dp)
        )

        if (showVaultGate && !anyVaultOpen) {
            BackHandler { showVaultGate = false }
            ChatVaultLockScreen(
                title = "Locked Chats Vault",
                subtitle = "${lockedPeers.size} protected conversations",
                targetPeerUid = lockedPeers.firstOrNull()?.uid.orEmpty(),
                viewModel = viewModel,
                onUnlocked = { showVaultGate = false },
                onBack = { showVaultGate = false }
            )
        }

        val currentDecoy = activeDecoyThread
        if (currentDecoy != null) {
            DecoyThreadDialog(
                thread = currentDecoy,
                onDismiss = { activeDecoyThread = null }
            )
        }

        if (showVaultSettings) {
            ChatLockVaultSettingsDialog(
                viewModel = viewModel,
                onDismiss = { showVaultSettings = false }
            )
        }

        if (showOwnerShieldDialog) {
            OwnerPrivacyShieldDialog(
                viewModel = viewModel,
                onDismiss = { showOwnerShieldDialog = false }
            )
        }

        val unfollowPeer = pendingUnfollowPeer
        if (unfollowPeer != null) {
            UnfollowConfirmDialog(
                user = unfollowPeer,
                onConfirm = {
                    viewModel.toggleFollow(unfollowPeer.uid)
                    pendingUnfollowPeer = null
                },
                onDismiss = { pendingUnfollowPeer = null }
            )
        }

        val clearPeer = pendingClearChatPeer
        if (clearPeer != null) {
            AlertDialog(
                onDismissRequest = { pendingClearChatPeer = null },
                containerColor = Color(0xFF0E1424),
                title = { Text("Clear Chat History?", color = TextPrimary) },
                text = {
                    Text(
                        "All messages, photos, and media with ${clearPeer.displayName.ifBlank { "this user" }} will be permanently deleted.",
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.clearChatHistory(clearPeer.uid)
                            pendingClearChatPeer = null
                        },
                        modifier = Modifier.testTag("chat_list_confirm_clear_button")
                    ) {
                        Text("Clear All", color = NeonDanger)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingClearChatPeer = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }

        val profileUid = inspectedProfileUid
        if (profileUid != null) {
            OtherUserProfileDialog(
                targetUid = profileUid,
                viewModel = viewModel,
                onOpenChat = { peerUid ->
                    inspectedProfileUid = null
                    onOpenChat(peerUid)
                },
                onDismiss = { inspectedProfileUid = null }
            )
        }
        if (showLiveRoomsSheet) {
            LiveRoomsModalSheet(
                viewModel = viewModel,
                onDismiss = { showLiveRoomsSheet = false }
            )
        }
        if (showNoteEditorDialog) {
            val myActiveNote = userNotes.firstOrNull { it.uid == selfUid && it.isActive(nowMillis) }
            NoteEditorDialog(
                currentNote = myActiveNote,
                onPublish = { text, music ->
                    viewModel.publishUserNote(text, music) { showNoteEditorDialog = false }
                },
                onClearNote = {
                    viewModel.clearUserNote { showNoteEditorDialog = false }
                },
                onDismiss = { showNoteEditorDialog = false }
            )
        }
        val activeFriendNote = inspectedFriendNote
        if (activeFriendNote != null) {
            FriendNoteDetailDialog(
                note = activeFriendNote,
                onMessageFriend = {
                    val targetUid = activeFriendNote.uid
                    inspectedFriendNote = null
                    onOpenChat(targetUid)
                },
                onDismiss = { inspectedFriendNote = null }
            )
        }
        if (isChatListShieldHidden) {
            com.arshfaris.xflox.security.OwnerPrivacyShieldOverlay(
                reason = listShieldReason,
                tripleTapEnabled = false,
                onRegisterFace = { showOwnerShieldDialog = true },
                onBack = onBackHome
            )
        }

        val sharedMediaPeer = activeSharedMediaPeer
        if (sharedMediaPeer != null) {
            SharedMediaDialog(
                peer = sharedMediaPeer,
                viewModel = viewModel,
                onDismiss = { activeSharedMediaPeer = null }
            )
        }

        val activeStory = viewingStory
        if (activeStory != null) {
            StoryViewerDialog(
                story = activeStory,
                currentUserId = selfUid,
                allUsers = users,
                onViewed = { viewModel.recordStoryView(it) },
                onDismiss = { viewingStory = null }
            )
        }
    }
    }
}

@Composable
private fun SharedMediaDialog(
    peer: UserProfile,
    viewModel: XfloxViewModel,
    onDismiss: () -> Unit
) {
    val chatId = remember(viewModel.currentUserId, peer.uid) {
        computeChatId(viewModel.currentUserId, peer.uid)
    }
    val messagesFlow = remember(chatId) { viewModel.observeChatMessages(chatId) }
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val mediaMessages = remember(messages) {
        messages.filter { it.imageUrl.isNotBlank() || it.videoUrl.isNotBlank() }
    }
    var viewingPayload by remember { mutableStateOf<MediaViewerPayload?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CosmicBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        UserAvatar(photoUrl = peer.photoUrl, displayName = peer.displayName, size = 40.dp)
                        Column {
                            Text(
                                text = "Shared Media • ${peer.displayName}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${mediaMessages.size} photos & videos shared",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChatCyberCyan
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("shared_media_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextPrimary)
                    }
                }

                if (mediaMessages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No shared photos or videos in this chat yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gridItems(mediaMessages, key = { it.id }) { msg ->
                            val isVideo = msg.videoUrl.isNotBlank()
                            val url = if (isVideo) msg.videoUrl else msg.imageUrl
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0A1322))
                                    .border(1.dp, ChatCyberCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewingPayload = MediaViewerPayload(
                                            url = url,
                                            isVideo = isVideo,
                                            title = peer.displayName,
                                            subtitle = if (isVideo) "Shared video" else "Shared photo"
                                        )
                                    }
                            ) {
                                if (isVideo) {
                                    com.arshfaris.xflox.ui.components.ChatVideoThumbnail(
                                        videoUrl = url,
                                        contentDescription = "Shared video",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Shared photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (isVideo) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.65f))
                                            .padding(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Videocam,
                                            contentDescription = "Video",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val payload = viewingPayload
    if (payload != null) {
        FullScreenMediaViewerDialog(
            media = payload,
            onDismiss = { viewingPayload = null }
        )
    }
}

@Composable
internal fun LocalCallPreviewOverlay(
    userName: String,
    userPhotoUrl: String,
    isVideo: Boolean,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var micMuted by remember { mutableStateOf(false) }
    var speakerOn by remember { mutableStateOf(true) }
    var videoEnabled by remember { mutableStateOf(isVideo) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var isDualCamera by remember { mutableStateOf(false) }
    var isScreenSharing by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val callPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPermission = results[Manifest.permission.CAMERA] ?: hasCameraPermission
        hasAudioPermission = results[Manifest.permission.RECORD_AUDIO] ?: hasAudioPermission
    }

    DisposableEffect(Unit) {
        onDispose {
            com.arshfaris.xflox.rtc.ScreenShareForegroundService.stop(context)
        }
    }

    val screenCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val projectionData = result.data
        if (result.resultCode == Activity.RESULT_OK && projectionData != null) {
            com.arshfaris.xflox.rtc.ScreenShareForegroundService.start(
                context = context,
                resultCode = result.resultCode,
                projectionData = projectionData
            )
            isScreenSharing = true
            Toast.makeText(
                context,
                "Screen sharing live — switch to any app to share",
                Toast.LENGTH_LONG
            ).show()
        } else {
            com.arshfaris.xflox.rtc.ScreenShareForegroundService.stop(context)
            isScreenSharing = false
            Toast.makeText(context, "Screen share cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(videoEnabled) {
        val missing = buildList {
            if (videoEnabled && !hasCameraPermission) add(Manifest.permission.CAMERA)
            if (!hasAudioPermission) add(Manifest.permission.RECORD_AUDIO)
        }
        if (missing.isNotEmpty()) {
            callPermissionsLauncher.launch(missing.toTypedArray())
        }
    }

    val showSwitch = videoEnabled

    FrostedNeonCallStage(
        peerName = userName,
        peerPhotoUrl = userPhotoUrl,
        elapsedSeconds = 0L,
        isConnected = false,
        statusLabel = when {
            isScreenSharing -> "Sharing Screen"
            videoEnabled && !hasCameraPermission -> "Camera Permission Needed"
            else -> "Calling"
        },
        isSpeakerOn = speakerOn,
        isMuted = micMuted,
        isVideoOn = videoEnabled,
        isFrontCamera = useFrontCamera,
        isScreenSharing = isScreenSharing,
        showSwitchCamera = showSwitch,
        isDualCameraEnabled = isDualCamera,
        hideTopRightPip = videoEnabled && isDualCamera && hasCameraPermission,
        onToggleSpeaker = {
            speakerOn = !speakerOn
            runCatching {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                @Suppress("DEPRECATION")
                am?.isSpeakerphoneOn = speakerOn
            }
        },
        onToggleMute = {
            if (!hasAudioPermission) {
                callPermissionsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
            } else {
                micMuted = !micMuted
            }
        },
        onToggleVideo = {
            val next = !videoEnabled
            videoEnabled = next
            if (!next) isDualCamera = false
            if (next && !hasCameraPermission) {
                callPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            }
        },
        onToggleScreenShare = {
            if (isScreenSharing) {
                com.arshfaris.xflox.rtc.ScreenShareForegroundService.stop(context)
                isScreenSharing = false
                Toast.makeText(context, "Screen sharing stopped", Toast.LENGTH_SHORT).show()
            } else {
                val mpm = runCatching {
                    context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
                }.getOrNull()
                if (mpm != null) {
                    runCatching {
                        screenCaptureLauncher.launch(mpm.createScreenCaptureIntent())
                    }.onFailure {
                        Toast.makeText(context, "Could not start screen sharing", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Screen sharing unavailable on this device", Toast.LENGTH_SHORT).show()
                }
            }
        },
        onSwitchCamera = {
            if (!hasCameraPermission) {
                callPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            } else {
                useFrontCamera = !useFrontCamera
            }
        },
        onToggleDualCamera = {
            if (!hasCameraPermission) {
                callPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            } else {
                isDualCamera = !isDualCamera
            }
        },
        onOpenChat = onDismiss,
        onEndCall = onDismiss,
        fullBleedVideoBackground = when {
            videoEnabled && isDualCamera -> {
                {
                    DualCallCameraSurface(
                        primaryIsFront = useFrontCamera,
                        hasCameraPermission = hasCameraPermission,
                        onSwapPrimary = { useFrontCamera = !useFrontCamera },
                        onRequestCameraPermission = {
                            callPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            videoEnabled -> {
                {
                    LiveCallCameraPreviewSurface(
                        isFrontCamera = useFrontCamera,
                        hasCameraPermission = hasCameraPermission,
                        onRequestCameraPermission = {
                            callPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            else -> null
        },
        localVideoPip = null
    )
}

@Composable
private fun LockedPeerRow(
    peer: UserProfile,
    onOpen: () -> Unit,
    onUnhide: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlassSurface.copy(alpha = 0.72f))
            .clickable(onClick = onOpen)
            .padding(10.dp)
            .testTag("locked_vault_peer_${peer.uid}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        UserAvatar(
            photoUrl = peer.photoUrl,
            displayName = peer.displayName,
            size = 40.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = peer.displayName,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = peer.handle.trim().removePrefix("@").let { if (it.isNotBlank()) "@$it" else peer.shortCode },
                style = MaterialTheme.typography.labelSmall,
                color = ChatCyberCyan
            )
        }
        OutlinedButton(
            onClick = onUnhide,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.6f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("unhide_chat_${peer.uid}")
        ) {
            Text(
                text = "Unhide",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = NeonMint
            )
        }
    }
}

private data class DecoyVaultChatThread(
    val id: String,
    val title: String,
    val handle: String,
    val messages: List<Pair<Boolean, String>>
)

private val DefaultDecoyThreads = listOf(
    DecoyVaultChatThread(
        id = "decoy_orders",
        title = "Order Updates",
        handle = "delivery_desk",
        messages = listOf(
            false to "Package #XF-4821 has shipped and arrives tomorrow afternoon.",
            true to "Thanks, please leave it at the front reception.",
            false to "Noted! Tracking alert is active."
        )
    ),
    DecoyVaultChatThread(
        id = "decoy_study",
        title = "Study Notes",
        handle = "study_archive",
        messages = listOf(
            false to "Uploaded Chapter 6 summary slides and practice quiz.",
            true to "Got it, reviewing the formulas tonight."
        )
    ),
    DecoyVaultChatThread(
        id = "decoy_gym",
        title = "Gym Tracker",
        handle = "fitness_log",
        messages = listOf(
            false to "Leg day checklist: squats 4x8, RDL 3x10, 20m incline walk.",
            true to "Completed 4 sets, logging recovery shake."
        )
    )
)

@Composable
private fun DecoyThreadRow(
    thread: DecoyVaultChatThread,
    onOpen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlassSurface.copy(alpha = 0.72f))
            .clickable(onClick = onOpen)
            .padding(10.dp)
            .testTag("decoy_vault_peer_${thread.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        UserAvatar(
            photoUrl = "",
            displayName = thread.title,
            size = 40.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = thread.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = thread.messages.lastOrNull()?.second ?: thread.handle,
                style = MaterialTheme.typography.labelSmall,
                color = ChatCyberCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.LockOpen,
            contentDescription = "Open chat",
            tint = NeonMint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DecoyThreadDialog(
    thread: DecoyVaultChatThread,
    onDismiss: () -> Unit
) {
    var localMessages by remember(thread.id) { mutableStateOf(thread.messages) }
    var draft by remember(thread.id) { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = com.arshfaris.xflox.ui.theme.GlassSurfaceElevated,
        title = {
            Column {
                Text(thread.title, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(thread.handle, style = MaterialTheme.typography.labelSmall, color = ChatCyberCyan)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localMessages.forEach { (fromMe, text) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (fromMe) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (fromMe) ChatCyberMagenta.copy(alpha = 0.22f)
                                    else GlassSurface
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(text = text, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Reply...", color = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotBlank()) {
                        localMessages = localMessages + (true to clean)
                        draft = ""
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(if (draft.isNotBlank()) "Send" else "Close", color = ChatCyberCyan)
            }
        }
    )
}

