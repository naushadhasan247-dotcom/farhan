package com.arshfaris.xflox.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import com.arshfaris.xflox.model.isVipActive
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneDisabled
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import com.arshfaris.xflox.model.VisiblePresenceStatus
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Refresh
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.arshfaris.xflox.ui.components.ChatVideoThumbnail
import com.arshfaris.xflox.ui.components.isRenderableMediaUrl
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
import com.arshfaris.xflox.data.findActivity
import com.arshfaris.xflox.model.ChatMessage
import com.arshfaris.xflox.model.ContactAlertStyle
import com.arshfaris.xflox.model.ContactEdgeColorPreset
import com.arshfaris.xflox.model.ContactVibrationPreset
import com.arshfaris.xflox.model.FollowStatus
import com.arshfaris.xflox.model.ScheduledMessageRecord
import com.arshfaris.xflox.model.SelfDestructOption
import com.arshfaris.xflox.notifications.CallRingtoneManager
import com.arshfaris.xflox.security.DarknessIlluminationOverlay
import com.arshfaris.xflox.security.OwnerAmbientLightGuard
import com.arshfaris.xflox.security.OwnerFaceMatcherGuard
import com.arshfaris.xflox.security.OwnerFaceRegistrationDialog
import com.arshfaris.xflox.security.OwnerFaceTemplateStore
import com.arshfaris.xflox.security.OwnerPickupTouchEvaluator
import com.arshfaris.xflox.security.OwnerPrivacyShieldOverlay
import com.arshfaris.xflox.security.OwnerTiltGuard
import com.arshfaris.xflox.security.OwnerTouchPickupSensorMonitor
import com.arshfaris.xflox.security.PeepThreatReason
import com.arshfaris.xflox.security.observeTouchesNonConsuming
import com.arshfaris.xflox.security.AirGestureConfig
import com.arshfaris.xflox.security.AirGestureEvent
import com.arshfaris.xflox.security.AirGestureFrameAnalyzer
import com.arshfaris.xflox.security.EmergencyShakeSensorGuard
import com.arshfaris.xflox.security.SecretTripleTapDetector
import com.arshfaris.xflox.security.StudyNotesScratchpadOverlay
import com.arshfaris.xflox.security.TouchlessAirGestureCameraGuard
import com.arshfaris.xflox.ui.components.CyberFloating3DOrbButton
import com.arshfaris.xflox.ui.components.DiamondStarSendGlyph
import com.arshfaris.xflox.ui.components.EmeraldOnlineBright
import com.arshfaris.xflox.ui.components.EmeraldOnlineGreen
import com.arshfaris.xflox.ui.components.FOUNDER_CROWN_REACTION
import com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.FullScreenMediaViewerDialog
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.GoldenCrownGlyph
import com.arshfaris.xflox.ui.components.LikedByFounderPill
import com.arshfaris.xflox.ui.components.LiquidChatTheme
import com.arshfaris.xflox.ui.components.LiquidChatThemePickerDialog
import com.arshfaris.xflox.ui.components.LiquidWaterDropletKeyboard
import com.arshfaris.xflox.ui.components.LiquidWaveTypingGlow
import com.arshfaris.xflox.ui.components.MediaViewerPayload
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.OnlineEmeraldBadge
import com.arshfaris.xflox.ui.components.PulsingTypingBadge
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.hasFounderCrownReaction
import com.arshfaris.xflox.ui.components.isFounderAdminProfile
import com.arshfaris.xflox.ui.components.loadSavedLiquidChatTheme
import com.arshfaris.xflox.ui.components.saveLiquidChatTheme
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import androidx.compose.ui.draw.blur
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.LocalXfloxThemePalette
import com.arshfaris.xflox.ui.theme.LocalXfloxWallpaperState
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxAppTheme
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import java.io.File
import kotlinx.coroutines.delay

@Composable
fun ChatScreen(
    peerUid: String,
    viewModel: XfloxViewModel,
    onBack: () -> Unit,
    onSwitchNextChat: (() -> Unit)? = null
) {
    val vanishChats by viewModel.vanishModeChats.collectAsStateWithLifecycle()
    val isVanishMode = peerUid in vanishChats
    val handleBackWithVanishCleanup: () -> Unit = {
        viewModel.cleanupSeenVanishMessagesOnClose(peerUid)
        onBack()
    }

    BackHandler { handleBackWithVanishCleanup() }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    LaunchedEffect(peerUid) {
        viewModel.openChatWith(peerUid)
    }

    val users by viewModel.users.collectAsStateWithLifecycle()
    val floxers by viewModel.floxers.collectAsStateWithLifecycle()
    val floxing by viewModel.floxing.collectAsStateWithLifecycle()
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val blockedByPeer by viewModel.blockedByActivePeer.collectAsStateWithLifecycle()
    val rawMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val mySettings by viewModel.myActiveChatSettings.collectAsStateWithLifecycle()
    val peerSettings by viewModel.peerActiveChatSettings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val messageTranslations by viewModel.messageTranslations.collectAsStateWithLifecycle()
    val translatingMessageId by viewModel.translatingMessageId.collectAsStateWithLifecycle()
    val voiceTranscripts by viewModel.voiceTranscripts.collectAsStateWithLifecycle()
    val transcribingMessageId by viewModel.transcribingMessageId.collectAsStateWithLifecycle()
    val smartReplies by viewModel.smartReplies.collectAsStateWithLifecycle()
    val isLoadingSmartReplies by viewModel.isLoadingSmartReplies.collectAsStateWithLifecycle()
    val scheduledAll by viewModel.scheduledMessages.collectAsStateWithLifecycle()
    val peerScheduled = remember(scheduledAll, peerUid) {
        scheduledAll.filter { it.peerUid == peerUid }.sortedBy { it.scheduledAt }
    }

    val isSelfChat = peerUid.isNotBlank() && peerUid == viewModel.currentUserId
    val isThisChatLocked = !isSelfChat && peerUid in vaultState.lockedPeerUids
    val isStealthHidden = isThisChatLocked && !isVaultUnlocked
    val messages = if (isStealthHidden) emptyList() else rawMessages
    val currentUserProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val founderProfile by viewModel.founderProfile.collectAsStateWithLifecycle()
    val typingPeers by viewModel.typingPeers.collectAsStateWithLifecycle()
    val allStories by viewModel.stories.collectAsStateWithLifecycle()
    val peer = remember(users, peerUid, currentUserProfile, isSelfChat) {
        if (isSelfChat) currentUserProfile else viewModel.resolvePeerProfile(peerUid)
    }
    val peerActiveStory = remember(allStories, peerUid, nowMillis) {
        allStories
            .filter { it.authorUid == peerUid && (it.expiresAt <= 0L || it.expiresAt > nowMillis) }
            .maxByOrNull { it.createdAt }
    }
    val isPeerFounder = isFounderAdminProfile(peer)
    val isCurrentUserFounder = isFounderAdminProfile(currentUserProfile)
    val isPeerTyping = !isSelfChat && (typingPeers[peerUid] ?: 0L) > nowMillis
    val keyboardController = LocalSoftwareKeyboardController.current
    var activeLiquidChatTheme by remember(peerUid) {
        mutableStateOf(loadSavedLiquidChatTheme(context, peerUid))
    }
    var showLiquidThemeDialog by remember { mutableStateOf(false) }
    var useCustomLiquidKeyboard by remember { mutableStateOf(true) }
    var showLiquidKeyboard by remember { mutableStateOf(false) }

    LaunchedEffect(peerUid, messages.size, isStealthHidden) {
        if (!isStealthHidden) {
            viewModel.markChatReadIfAllowed(peerUid)
        }
    }

    var showVaultSetupForChat by remember { mutableStateOf(false) }
    var showStealthPinDialog by remember { mutableStateOf(false) }
    var stealthPinInput by remember { mutableStateOf("") }
    var stealthPinError by remember { mutableStateOf<String?>(null) }
    var previewCallIsVideo by remember { mutableStateOf<Boolean?>(null) }
    var activeMediaViewer by remember { mutableStateOf<MediaViewerPayload?>(null) }
    var viewingPeerStory by remember { mutableStateOf<com.arshfaris.xflox.model.StoryItem?>(null) }
    var showPeerProfileDialog by remember { mutableStateOf(false) }
    var showOwnerShieldSettings by remember { mutableStateOf(false) }
    var showOwnerFaceScanner by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Abusive chat") }
    var reportDetails by remember { mutableStateOf("") }
    var isPanicScratchpadVisible by rememberSaveable { mutableStateOf(false) }
    var cameraGuardStatus by remember { mutableStateOf("") }
    var isDarkFlashActive by remember { mutableStateOf(false) }
    var isDarkSubtleGlowActive by remember { mutableStateOf(false) }
    var manualTripleTapOverride by remember(peerUid, prefs.ownerChatShieldEnabled) { mutableStateOf<Boolean?>(null) }
    val tripleTapDetector = remember(peerUid) { SecretTripleTapDetector(windowMillis = 900L) }

    val faceStore = remember(context) { OwnerFaceTemplateStore(context) }
    val faceRevision by OwnerFaceTemplateStore.revision.collectAsStateWithLifecycle()
    val savedOwnerTemplate = remember(faceStore, faceRevision) { faceStore.loadTemplate() }

    val ownerReverifyNonce by viewModel.ownerReverifyNonce.collectAsStateWithLifecycle()
    val pickupTouchEvaluator = remember(peerUid) { OwnerPickupTouchEvaluator() }

    var ownerShieldReason by remember(peerUid, prefs.ownerChatShieldEnabled, savedOwnerTemplate) {
        mutableStateOf(
            when {
                !prefs.ownerChatShieldEnabled -> PeepThreatReason.NONE
                savedOwnerTemplate == null -> PeepThreatReason.NOT_REGISTERED
                else -> PeepThreatReason.VERIFYING_OWNER
            }
        )
    }

    LaunchedEffect(ownerReverifyNonce) {
        if (ownerReverifyNonce > 0 && prefs.ownerChatShieldEnabled) {
            manualTripleTapOverride = null
            pickupTouchEvaluator.markNeedsVerification()
            ownerShieldReason = if (savedOwnerTemplate == null) {
                PeepThreatReason.NOT_REGISTERED
            } else {
                PeepThreatReason.VERIFYING_OWNER
            }
        }
    }

    val isOwnerShieldHidden = prefs.ownerChatShieldEnabled && when (manualTripleTapOverride) {
        true -> false // Discreet triple-tap revealed messages in pitch darkness
        false -> true // Discreet triple-tap hid messages immediately
        null -> ownerShieldReason != PeepThreatReason.NONE
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    val triggerStealthOwnerUnlock: () -> Unit = {
        val hostActivity = activity as? androidx.fragment.app.FragmentActivity
        if (hostActivity != null && com.arshfaris.xflox.security.VaultBiometricHelper.canAuthenticateOwner(context)) {
            com.arshfaris.xflox.security.VaultBiometricHelper.authenticateOwner(
                activity = hostActivity,
                title = "Verify Owner",
                subtitle = "Confirm identity to unlock this chat",
                onAuthenticated = { viewModel.unlockVaultFromStealthOwnerCheck() },
                onFailureOrError = {
                    if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                        stealthPinInput = ""
                        stealthPinError = null
                        showStealthPinDialog = true
                    }
                }
            )
        } else if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
            stealthPinInput = ""
            stealthPinError = null
            showStealthPinDialog = true
        } else {
            viewModel.unlockVaultFromStealthOwnerCheck()
        }
    }

    // While inside a Private Chat with stealth mode active, auto-hide & return immediately
    // if the phone is laid flat on a table, tilted sharply away, or the app pauses.
    if (isThisChatLocked && prefs.stealthPrivateChatsEnabled) {
        val gripStore = remember(context) { com.arshfaris.xflox.security.OwnerGripGestureStore(context) }
        val gripRevision by com.arshfaris.xflox.security.OwnerGripGestureStore.revision.collectAsStateWithLifecycle()
        val savedGrip = remember(gripStore, gripRevision) { gripStore.loadProfile() }
        val hasStealthArmed = com.arshfaris.xflox.security.OwnerStealthVisibilityEvaluator.isStealthArmed(
            stealthEnabled = prefs.stealthPrivateChatsEnabled,
            hasFaceTemplate = savedOwnerTemplate != null,
            hasGripProfile = savedGrip != null
        )
        if (hasStealthArmed) {
            DisposableEffect(lifecycleOwner, isThisChatLocked) {
                val obs = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        viewModel.lockVaultSession()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(obs)
                onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
            }
            com.arshfaris.xflox.security.OwnerGripMotionMonitor(
                enabled = isVaultUnlocked,
                profile = savedGrip,
                wristFlickEnabled = false,
                onMotionChanged = { snapshot ->
                    val shouldHide = snapshot.hasSensorReading && (
                        (prefs.flatTableAutoHideEnabled && snapshot.isFlatOnTable) ||
                            snapshot.isUnauthorizedTilt
                        )
                    if (shouldHide) {
                        viewModel.lockVaultSession()
                        onBack()
                    }
                }
            )
        }
    }

    val followStatus = when {
        isSelfChat -> FollowStatus.MUTUAL
        peerUid in floxing && peerUid in floxers -> FollowStatus.MUTUAL
        peerUid in floxing -> FollowStatus.FOLLOWING
        peerUid in floxers -> FollowStatus.FOLLOW_BACK
        else -> FollowStatus.NONE
    }
    val isOwnerAdmin = currentUserProfile.isAdmin ||
        com.arshfaris.xflox.ui.components.isFounderAdminProfile(currentUserProfile)
    val isBlockedByMe = !isSelfChat && peerUid in blockedUsers
    val isMutualUnlocked = isSelfChat ||
        (isOwnerAdmin && !isBlockedByMe && !blockedByPeer) ||
        (followStatus == FollowStatus.MUTUAL && !isBlockedByMe && !blockedByPeer)
    val callsLocked = !isSelfChat && (mySettings.callsLocked || peerSettings.callsLocked)

    // Toggle FLAG_SECURE on Activity window when Anti-Screenshot or Owner-Only Shield is enabled
    val shouldSecureWindow = mySettings.antiScreenshot || prefs.ownerChatShieldEnabled
    com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = shouldSecureWindow)

    // Reset visibility & stop face matching immediately whenever app pauses or goes into Recents
    DisposableEffect(lifecycleOwner, prefs.ownerChatShieldEnabled, prefs.antiPeepAutoHideOnPause, savedOwnerTemplate) {
        if (!prefs.ownerChatShieldEnabled || !prefs.antiPeepAutoHideOnPause) {
            return@DisposableEffect onDispose {}
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                manualTripleTapOverride = null
                ownerShieldReason = if (savedOwnerTemplate == null) {
                    PeepThreatReason.NOT_REGISTERED
                } else {
                    PeepThreatReason.VERIFYING_OWNER
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val handleSecretHeaderTap: () -> Unit = {
        if (prefs.ownerChatShieldEnabled && prefs.secretHeaderTripleTapEnabled) {
            val now = android.os.SystemClock.elapsedRealtime()
            if (tripleTapDetector.registerTap(now)) {
                val currentlyHidden = isOwnerShieldHidden
                manualTripleTapOverride = currentlyHidden
                if (!currentlyHidden) {
                    ownerShieldReason = PeepThreatReason.MANUAL_HIDE
                } else {
                    ownerShieldReason = PeepThreatReason.NONE
                }
            }
        }
    }

    val isSmartPowerSaveActive = com.arshfaris.xflox.security.LocalSmartPowerSaveActive.current
    val sharedPeepCameraActive = prefs.ownerChatShieldEnabled &&
        manualTripleTapOverride != true &&
        savedOwnerTemplate != null &&
        activeCall == null &&
        previewCallIsVideo == null &&
        !isSmartPowerSaveActive
    val airGestureConfig = remember(
        prefs.touchlessAirGesturesEnabled,
        prefs.airGesturePalmWaveEnabled,
        prefs.airGestureClosedFistEnabled,
        prefs.airGestureThumbsUpEnabled
    ) {
        AirGestureConfig(
            masterEnabled = prefs.touchlessAirGesturesEnabled,
            palmWaveEnabled = prefs.airGesturePalmWaveEnabled,
            closedFistEnabled = prefs.airGestureClosedFistEnabled,
            thumbsUpEnabled = prefs.airGestureThumbsUpEnabled
        )
    }
    val sharedGestureAnalyzer = remember { AirGestureFrameAnalyzer() }
    var lastSharedGestureMs by remember { mutableLongStateOf(0L) }
    val airGestureHandlerRef = remember { mutableStateOf<((AirGestureEvent) -> Unit)?>(null) }

    // Silent lock-free front-camera matcher: ON ONLY inside ChatScreen, OFF immediately on exit/pause/call
    // Shares its single CameraX session safely with Touchless Air Gestures so camera never crashes!
    OwnerFaceMatcherGuard(
        enabled = prefs.ownerChatShieldEnabled && manualTripleTapOverride != true && !isSmartPowerSaveActive,
        template = savedOwnerTemplate,
        isCallActive = activeCall != null || previewCallIsVideo != null,
        onMatchStateChanged = { reason ->
            if (manualTripleTapOverride == false && reason == PeepThreatReason.NONE) {
                // Respect manual triple-tap hide until owner triple-taps again
                return@OwnerFaceMatcherGuard
            }
            if (reason == PeepThreatReason.NONE) {
                pickupTouchEvaluator.markOwnerVerified(android.os.SystemClock.elapsedRealtime())
            }
            ownerShieldReason = reason
        },
        onStatusChanged = { cameraGuardStatus = it },
        onSharedCameraFrame = if (airGestureConfig.masterEnabled && !isSmartPowerSaveActive) {
            { bitmap ->
                val now = android.os.SystemClock.elapsedRealtime()
                if (now - lastSharedGestureMs >= 180L) {
                    lastSharedGestureMs = now
                    val ev = sharedGestureAnalyzer.analyzeBitmap(bitmap, airGestureConfig, now)
                    if (ev != null) {
                        ContextCompat.getMainExecutor(context).execute {
                            airGestureHandlerRef.value?.invoke(ev)
                        }
                    }
                }
            }
        } else null
    )

    // Standalone front-camera binding ONLY when Air Gestures are ON and Privacy Shield camera is OFF
    TouchlessAirGestureCameraGuard(
        config = airGestureConfig,
        shareWithPeepShield = sharedPeepCameraActive,
        isCallActive = activeCall != null || previewCallIsVideo != null || isSmartPowerSaveActive,
        onGestureDetected = { ev -> airGestureHandlerRef.value?.invoke(ev) }
    )

    // Complete Darkness Mode: 1s bright white max-brightness flash + subtle dark glow for onlooker detection
    OwnerAmbientLightGuard(
        enabled = prefs.ownerChatShieldEnabled && prefs.darknessScreenFlashEnabled,
        activity = activity,
        isCurrentlyHidden = isOwnerShieldHidden,
        onIlluminationStateChanged = { flashActive, subtleGlow ->
            isDarkFlashActive = flashActive
            isDarkSubtleGlowActive = subtleGlow
        }
    )

    OwnerTiltGuard(
        enabled = prefs.ownerChatShieldEnabled && prefs.antiPeepTiltEnabled && !isOwnerShieldHidden && !isPanicScratchpadVisible,
        onThreat = { reason ->
            manualTripleTapOverride = null
            pickupTouchEvaluator.markNeedsVerification()
            ownerShieldReason = reason
        }
    )

    OwnerTouchPickupSensorMonitor(
        enabled = prefs.ownerChatShieldEnabled &&
            prefs.ownerAutoLockOnTouchAndNotification &&
            savedOwnerTemplate != null &&
            !isOwnerShieldHidden &&
            !isPanicScratchpadVisible &&
            activeCall == null &&
            previewCallIsVideo == null,
        evaluator = pickupTouchEvaluator,
        onRequireVerification = {
            manualTripleTapOverride = null
            ownerShieldReason = PeepThreatReason.VERIFYING_OWNER
        }
    )

    EmergencyShakeSensorGuard(
        enabled = prefs.emergencyShakeToHideEnabled &&
            !isPanicScratchpadVisible &&
            activeCall == null &&
            previewCallIsVideo == null,
        onDoubleShake = { isPanicScratchpadVisible = true }
    )

    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    var messageDraft by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showAttachDialog by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showPendingScheduledDialog by remember { mutableStateOf(false) }
    var showContactAlertDialog by remember { mutableStateOf(false) }
    var showAnimatedEmojiTray by remember { mutableStateOf(false) }
    var chatEmojiRainBurst by remember { mutableStateOf<com.arshfaris.xflox.ui.components.EmojiRainBurst?>(null) }
    var pendingCallIsVideo by remember { mutableStateOf<Boolean?>(null) }

    // Long-press Reaction & Action Menu State
    var selectedMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var replyTargetMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardTargetMessage by remember { mutableStateOf<ChatMessage?>(null) }
    val pinnedMessage = remember(messages) { messages.lastOrNull { it.pinned } }

    // Real Voice Message Recorder State (Android MediaRecorder -> .m4a AAC)
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    val recordingAmplitudes = remember { mutableStateListOf<Float>() }
    var activeRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeAudioFile by remember { mutableStateOf<File?>(null) }
    var recordingStartMs by remember { mutableLongStateOf(0L) }

    fun releaseRecorder(deleteFile: Boolean) {
        val recorder = activeRecorder
        activeRecorder = null
        if (recorder != null) {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
        if (deleteFile) {
            activeAudioFile?.let { runCatching { it.delete() } }
            activeAudioFile = null
        }
        isRecordingVoice = false
        recordingSeconds = 0
        recordingAmplitudes.clear()
    }

    fun startVoiceRecording() {
        runCatching {
            val outFile = File(context.cacheDir, "xflox_voice_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(48_000)
                setAudioSamplingRate(32_000)
                setMaxDuration(120_000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            activeRecorder = recorder
            activeAudioFile = outFile
            recordingStartMs = System.currentTimeMillis()
            recordingSeconds = 0
            recordingAmplitudes.clear()
            isRecordingVoice = true
        }.onFailure { err ->
            releaseRecorder(deleteFile = true)
            viewModel.postStatusMessage(err.message ?: "Could not start voice recording")
        }
    }

    fun finishAndSendVoiceRecording() {
        val file = activeAudioFile
        val elapsedSec = ((System.currentTimeMillis() - recordingStartMs) / 1000L).toInt().coerceAtLeast(1)
        releaseRecorder(deleteFile = false)
        activeAudioFile = null
        if (file != null && file.exists() && file.length() > 0L) {
            viewModel.sendVoiceMessage(peerUid, Uri.fromFile(file), elapsedSec)
        } else {
            file?.let { runCatching { it.delete() } }
            viewModel.postStatusMessage("Voice recording was empty")
        }
    }

    airGestureHandlerRef.value = { event ->
        when (event) {
            AirGestureEvent.PALM_WAVE_NEXT_CHAT -> {
                if (onSwitchNextChat != null) {
                    viewModel.postStatusMessage("Air Gesture: Next chat")
                    onSwitchNextChat()
                }
            }
            AirGestureEvent.CLOSED_FIST_HOLD_START -> {
                val hasMic = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasMic && !isRecordingVoice) {
                    viewModel.postStatusMessage("Air Gesture: Recording Neon Voice Note…")
                    startVoiceRecording()
                }
            }
            AirGestureEvent.HAND_OPEN_SEND_VOICE_NOTE -> {
                if (isRecordingVoice) {
                    viewModel.postStatusMessage("Air Gesture: Sending Neon Voice Note")
                    finishAndSendVoiceRecording()
                }
            }
            AirGestureEvent.THUMBS_UP_LIKE -> {
                viewModel.sendTextMessage(peerUid, "👍")
                viewModel.postStatusMessage("Air Gesture: Sent 👍 Like")
            }
        }
    }

    LaunchedEffect(isRecordingVoice) {
        while (isRecordingVoice) {
            delay(90L)
            recordingSeconds = ((System.currentTimeMillis() - recordingStartMs) / 1000L).toInt().coerceAtLeast(0)
            val amp = runCatching { activeRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
            val normalized = (amp / 32767f).coerceIn(0.08f, 1.0f)
            recordingAmplitudes.add(normalized)
            if (recordingAmplitudes.size > 26) {
                recordingAmplitudes.removeAt(0)
            }
            if (recordingSeconds >= 120) {
                finishAndSendVoiceRecording()
            }
        }
    }

    LaunchedEffect(peerUid, messageDraft) {
        if (!isSelfChat && peerUid.isNotBlank()) {
            if (messageDraft.isNotBlank()) {
                viewModel.sendTypingIndicator(peerUid, isTyping = true)
                delay(2800L)
                viewModel.sendTypingIndicator(peerUid, isTyping = false)
            } else {
                viewModel.sendTypingIndicator(peerUid, isTyping = false)
            }
        }
    }

    DisposableEffect(peerUid) {
        onDispose {
            releaseRecorder(deleteFile = true)
            if (peerUid.isNotBlank()) {
                viewModel.sendTypingIndicator(peerUid, isTyping = false)
                viewModel.cleanupSeenVanishMessagesOnClose(peerUid)
            }
        }
    }

    val voicePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            viewModel.postStatusMessage("Microphone permission required for voice messages")
        }
    }

    fun requestVoiceNoteRecording() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startVoiceRecording()
        } else {
            voicePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.setCustomWallpaper(peerUid, uri)
    }

    val photoMessagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.sendPhotoMessage(peerUid, uri)
    }

    val videoMessagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.sendVideoMessage(peerUid, uri)
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioOk = grants[Manifest.permission.RECORD_AUDIO] == true
        val isVideo = pendingCallIsVideo ?: false
        val camOk = !isVideo || grants[Manifest.permission.CAMERA] == true
        pendingCallIsVideo = null
        if (audioOk && camOk) {
            viewModel.startCall(peer, isVideo)
        } else {
            viewModel.postStatusMessage("Microphone/Camera permission required for calls")
        }
    }

    fun launchCallWithPermission(isVideo: Boolean) {
        if (isSelfChat) {
            previewCallIsVideo = isVideo
            return
        }
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (isVideo) needed.add(Manifest.permission.CAMERA)
        val allGranted = needed.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) {
            viewModel.startCall(peer, isVideo)
        } else {
            pendingCallIsVideo = isVideo
            callPermissionLauncher.launch(needed.toTypedArray())
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val activeThemePalette = LocalXfloxThemePalette.current
    val localWallpaper = LocalXfloxWallpaperState.current
    val localWallpaperFile = remember(localWallpaper.path) {
        localWallpaper.path.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .observeTouchesNonConsuming(
                enabled = prefs.ownerChatShieldEnabled &&
                    prefs.ownerAutoLockOnTouchAndNotification &&
                    savedOwnerTemplate != null &&
                    !isOwnerShieldHidden &&
                    !isPanicScratchpadVisible &&
                    activeCall == null &&
                    previewCallIsVideo == null
            ) {
                if (pickupTouchEvaluator.onTouchDetected(android.os.SystemClock.elapsedRealtime())) {
                    manualTripleTapOverride = null
                    ownerShieldReason = PeepThreatReason.VERIFYING_OWNER
                }
            }
            .background(
                Brush.verticalGradient(
                    if (isVanishMode) {
                        listOf(
                            Color(0xFF020307),
                            Color(0xFF090616),
                            Color(0xFF030409)
                        )
                    } else {
                        listOf(
                            activeLiquidChatTheme.bgTop,
                            activeLiquidChatTheme.bgMid,
                            activeLiquidChatTheme.bgBottom
                        )
                    }
                )
            )
            .drawBehind {
                if (
                    mySettings.wallpaperUrl.isBlank() &&
                    localWallpaperFile == null &&
                    activeThemePalette != XfloxAppTheme.AMOLED_BLACK
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(activeLiquidChatTheme.glowSecondary.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.25f, size.height * 0.42f),
                            radius = size.width * 0.78f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(activeLiquidChatTheme.glowPrimary.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.18f),
                            radius = size.width * 0.72f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(activeLiquidChatTheme.glowPrimary.copy(alpha = 0.11f), Color.Transparent),
                            center = Offset(size.width * 0.78f, size.height * 0.78f),
                            radius = size.width * 0.68f
                        )
                    )
                }
            }
    ) {
        // Custom Chat Wallpaper (per-chat cloud URL takes priority; otherwise global local custom wallpaper)
        val wallpaperModel: Any? = when {
            mySettings.wallpaperUrl.isNotBlank() -> mySettings.wallpaperUrl
            localWallpaperFile != null -> localWallpaperFile
            else -> null
        }
        if (wallpaperModel != null) {
            val blurModifier = if (
                android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                localWallpaper.blurDp > 0.5f
            ) {
                Modifier.blur(localWallpaper.blurDp.dp)
            } else {
                Modifier
            }
            AsyncImage(
                model = wallpaperModel,
                contentDescription = "Custom chat wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = localWallpaper.dimAlpha))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Floating Frosted Dark-Sapphire Glass Header Bar with Neon Accent Rim & 3D Orbs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                activeLiquidChatTheme.headerFill,
                                activeLiquidChatTheme.bgMid.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .border(
                        width = 0.6.dp,
                        color = activeLiquidChatTheme.incomingBorder.copy(alpha = 0.45f)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = prefs.ownerChatShieldEnabled && prefs.secretHeaderTripleTapEnabled,
                            onClick = handleSecretHeaderTap
                        )
                        .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberFloating3DOrbButton(
                        onClick = handleBackWithVanishCleanup,
                        orbSize = 38.dp,
                        ringStart = NeonCyan,
                        ringEnd = NeonViolet,
                        testTag = "chat_back_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    var presenceNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                    LaunchedEffect(peer.uid, peer.isOnline, peer.lastSeen, peer.showOnlineStatus) {
                        while (true) {
                            presenceNowMs = System.currentTimeMillis()
                            kotlinx.coroutines.delay(1_000L)
                        }
                    }
                    val appLang = com.arshfaris.xflox.model.LocalAppLanguage.current
                    val presenceStatus = if (isSelfChat) {
                        VisiblePresenceStatus(
                            visible = true,
                            isOnline = true,
                            label = com.arshfaris.xflox.model.AppLocalization.translate("Online", appLang)
                        )
                    } else {
                        viewModel.resolveVisiblePresenceFor(peer, presenceNowMs)
                    }
                    val livePresenceText = presenceStatus.label

                    val hasActivePeerStory = peerActiveStory != null
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (isStealthHidden) {
                                    triggerStealthOwnerUnlock()
                                } else if (peerActiveStory != null) {
                                    viewingPeerStory = peerActiveStory
                                } else {
                                    showPeerProfileDialog = true
                                }
                            }
                            .testTag("chat_header_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPeerFounder) {
                            FounderAnimatedGoldAvatarRing(avatarSize = 35.dp) {
                                UserAvatar(
                                    photoUrl = peer.photoUrl,
                                    displayName = peer.displayName,
                                    size = 35.dp
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .then(
                                        if (hasActivePeerStory) {
                                            Modifier.shadow(
                                                elevation = 10.dp,
                                                shape = CircleShape,
                                                ambientColor = NeonCyan,
                                                spotColor = NeonMagenta
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clip(CircleShape)
                                    .border(
                                        width = if (hasActivePeerStory) 2.4.dp else 1.5.dp,
                                        brush = Brush.sweepGradient(
                                            if (hasActivePeerStory) {
                                                listOf(
                                                    NeonCyan,
                                                    NeonMagenta,
                                                    NeonGold,
                                                    NeonViolet,
                                                    NeonCyan
                                                )
                                            } else {
                                                listOf(
                                                    NeonCyan.copy(alpha = 0.55f),
                                                    NeonViolet.copy(alpha = 0.45f),
                                                    NeonCyan.copy(alpha = 0.55f)
                                                )
                                            }
                                        ),
                                        shape = CircleShape
                                    )
                                    .padding(2.5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    photoUrl = peer.photoUrl,
                                    displayName = peer.displayName,
                                    size = 35.dp
                                )
                            }
                        }
                        if (presenceStatus.visible && presenceStatus.isOnline) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 3.dp, bottom = 3.dp)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A0D1A))
                                    .padding(1.8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (isStealthHidden) {
                                    triggerStealthOwnerUnlock()
                                } else {
                                    showPeerProfileDialog = true
                                }
                            }
                            .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                            .testTag("chat_header_profile_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = peer.displayName.ifBlank { "X Flox User" },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isPeerFounder) ObsidianGoldPalette.GoldBright else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isPeerFounder) {
                                FounderCrownVerifiedBadge(size = 17.dp)
                            } else if (peer.isVipActive) {
                                com.arshfaris.xflox.ui.components.GlowingVipTickBadge(size = 17.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF7DD3FC),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        val activeBadges = buildList {
                            if (isVanishMode) add("Vanish On")
                            if (mySettings.antiScreenshot) add("Shield On")
                            if (mySettings.selfDestructSeconds > 0) {
                                add("Timer ${SelfDestructOption.fromSeconds(mySettings.selfDestructSeconds).label}")
                            }
                            if (callsLocked) add("Calls Locked")
                        }
                        if (!isStealthHidden && isPeerTyping) {
                            PulsingTypingBadge(
                                label = if (isPeerFounder) "Founder typing..." else "Typing...",
                                dotColor = if (isPeerFounder) ObsidianGoldPalette.GoldBright else activeLiquidChatTheme.glowPrimary,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        } else if (!isStealthHidden && presenceStatus.visible && presenceStatus.isOnline) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                OnlineEmeraldBadge(compact = false)
                                if (activeBadges.isNotEmpty()) {
                                    Text(
                                        text = activeBadges.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color(0xFF9BB6D6),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            val subtitleText = when {
                                isStealthHidden -> livePresenceText
                                activeBadges.isNotEmpty() && livePresenceText.isNotBlank() ->
                                    "$livePresenceText • ${activeBadges.joinToString(" • ")}"
                                activeBadges.isNotEmpty() -> activeBadges.joinToString(" • ")
                                !isSelfChat && !isMutualUnlocked ->
                                    if (livePresenceText.isNotBlank()) "$livePresenceText • Mutual Lock" else "Mutual Lock"
                                else -> livePresenceText
                            }
                            if (subtitleText.isNotBlank()) {
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = when {
                                        isVanishMode -> Color(0xFFC084FC)
                                        !isMutualUnlocked -> NeonOrange
                                        else -> Color(0xFF8C9AB8)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    val audioEnabled = isMutualUnlocked && !callsLocked
                    // Static & Compact Connected Frosted-Glass Call Capsule Pill
                    FrostedHeaderCallCapsule(
                        enabled = audioEnabled,
                        callsLocked = callsLocked,
                        audioTint = activeLiquidChatTheme.audioIconColor,
                        videoTint = activeLiquidChatTheme.videoIconColor,
                        onAudioCall = { launchCallWithPermission(isVideo = false) },
                        onVideoCall = { launchCallWithPermission(isVideo = true) }
                    )

                    IconButton(
                        onClick = { viewModel.toggleVanishMode(peerUid) },
                        modifier = Modifier.testTag("chat_vanish_mode_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isVanishMode) Color(0xFF311B4E) else Color(0xCC111728)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isVanishMode) NeonViolet else Color.White.copy(alpha = 0.22f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = if (isVanishMode) "Turn off Vanish Mode" else "Turn on Vanish Mode",
                                tint = if (isVanishMode) NeonCyan else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("chat_menu_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .shadow(
                                        elevation = 12.dp,
                                        shape = CircleShape,
                                        ambientColor = NeonCyan,
                                        spotColor = NeonMagenta
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xF01C253D),
                                                Color(0xEB0D1323),
                                                Color(0xF5070B14)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.35.dp,
                                        brush = Brush.linearGradient(
                                            listOf(
                                                NeonCyan,
                                                Color.White.copy(alpha = 0.65f),
                                                NeonMagenta
                                            )
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Top inner glass highlight crescent
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 2.dp)
                                        .size(width = 20.dp, height = 7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.28f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                GlossyMetallicIcon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Chat Security & Menu",
                                    metallicBrush = Brush.verticalGradient(
                                        listOf(Color(0xFFFDE68A), Color(0xFFF5D06F), Color(0xFFD97706))
                                    ),
                                    iconSize = 19.dp
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = GlassSurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Change Chat Theme 🎨",
                                        color = activeLiquidChatTheme.glowPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Palette, null, tint = activeLiquidChatTheme.glowPrimary)
                                },
                                modifier = Modifier.testTag("chat_menu_change_theme_button"),
                                onClick = {
                                    menuExpanded = false
                                    showLiquidThemeDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Custom Wallpaper", color = TextPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Wallpaper, null, tint = NeonCyan)
                                },
                                onClick = {
                                    menuExpanded = false
                                    wallpaperPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            if (mySettings.wallpaperUrl.isNotBlank()) {
                                DropdownMenuItem(
                                    text = { Text("Reset Wallpaper", color = TextSecondary) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Wallpaper, null, tint = TextSecondary)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.clearCustomWallpaper(peerUid)
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (prefs.ownerChatShieldEnabled) "Owner-Only Shield: ON"
                                        else "Owner-Only Anti-Peep Shield",
                                        color = if (prefs.ownerChatShieldEnabled) NeonMint else TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.VisibilityOff,
                                        null,
                                        tint = if (prefs.ownerChatShieldEnabled) NeonMint else NeonCyan
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    showOwnerShieldSettings = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (mySettings.antiScreenshot) "Anti-Screenshot Shield: ON"
                                        else "Anti-Screenshot Shield: OFF",
                                        color = if (mySettings.antiScreenshot) NeonMint else TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Security,
                                        null,
                                        tint = if (mySettings.antiScreenshot) NeonMint else NeonViolet
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.toggleAntiScreenshot(peerUid)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isVanishMode) "Turn Off Vanish Mode" else "Vanish Mode (Secret Chat)",
                                        color = if (isVanishMode) NeonCyan else TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.VisibilityOff,
                                        null,
                                        tint = if (isVanishMode) NeonCyan else NeonViolet
                                    )
                                },
                                modifier = Modifier.testTag("chat_menu_vanish_mode"),
                                onClick = {
                                    menuExpanded = false
                                    viewModel.toggleVanishMode(peerUid)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    val label = SelfDestructOption.fromSeconds(mySettings.selfDestructSeconds).label
                                    Text("Self-Destruct Timer ($label)", color = TextPrimary)
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Timer, null, tint = NeonGold)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showTimerDialog = true
                                }
                            )
                            val customAlert = prefs.contactAlertStyles[peerUid]
                            DropdownMenuItem(
                                text = {
                                    val subtitleLabel = if (customAlert != null) {
                                        " (${ContactEdgeColorPreset.fromId(customAlert.edgeColorId).label})"
                                    } else ""
                                    Text(
                                        "Custom Light & Vibe$subtitleLabel",
                                        color = if (customAlert != null) NeonCyan else TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Bolt, null, tint = NeonMagenta)
                                },
                                modifier = Modifier.testTag("chat_menu_vip_alert"),
                                onClick = {
                                    menuExpanded = false
                                    showContactAlertDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (mySettings.callsLocked) "Unlock Calls" else "Mute / Lock Calls",
                                        color = TextPrimary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.PhoneDisabled,
                                        null,
                                        tint = if (mySettings.callsLocked) NeonOrange else TextSecondary
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.toggleCallsLocked(peerUid)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isBlockedByMe) "Unblock User" else "Block User",
                                        color = if (isBlockedByMe) NeonMint else NeonDanger
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Block,
                                        null,
                                        tint = if (isBlockedByMe) NeonMint else NeonDanger
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.toggleBlockPeer(peerUid)
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isThisChatLocked && !isStealthHidden) "Unhide Chat (Remove from Hidden)" else "Hide Chat (Stealth Mode)",
                                        color = if (isThisChatLocked && !isStealthHidden) NeonMint else NeonCyan
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isThisChatLocked && !isStealthHidden) Icons.Rounded.LockOpen else Icons.Rounded.VisibilityOff,
                                        null,
                                        tint = if (isThisChatLocked && !isStealthHidden) NeonMint else NeonCyan
                                    )
                                },
                                modifier = Modifier.testTag("chat_menu_lock_chat"),
                                onClick = {
                                    menuExpanded = false
                                    if (isThisChatLocked && !isStealthHidden) {
                                        viewModel.setChatLocked(peerUid, false)
                                    } else {
                                        viewModel.setChatLocked(peerUid, true)
                                        viewModel.lockVaultSession()
                                        onBack()
                                    }
                                }
                            )
                            HorizontalDivider(color = GlassBorderLight)
                            if (!isSelfChat) {
                                DropdownMenuItem(
                                    text = { Text("Report User", color = NeonOrange) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Flag, null, tint = NeonOrange)
                                    },
                                    modifier = Modifier.testTag("chat_menu_report_user"),
                                    onClick = {
                                        menuExpanded = false
                                        reportReason = "Abusive chat"
                                        reportDetails = ""
                                        showReportDialog = true
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Clear Chat History", color = NeonDanger) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.DeleteSweep, null, tint = NeonDanger)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showClearConfirm = true
                                }
                            )
                        }
                    }
                }
                // Luminous neon cyan-magenta bottom hairline divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    NeonCyan.copy(alpha = 0.72f),
                                    NeonViolet.copy(alpha = 0.55f),
                                    NeonMagenta.copy(alpha = 0.72f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Owner-Only Anti-Peeping Live Strip (1-tap manual hide + live face status)
            if (prefs.ownerChatShieldEnabled && !isOwnerShieldHidden) {
                Surface(
                    onClick = {
                        manualTripleTapOverride = false
                        ownerShieldReason = PeepThreatReason.MANUAL_HIDE
                    },
                    color = Color(0xD80A1822),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .border(0.6.dp, NeonMint.copy(alpha = 0.35f))
                        .testTag("chat_instant_hide_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Owner shield active",
                            tint = NeonMint,
                            modifier = Modifier.size(16.dp)
                        )
                        val guardLabel = buildString {
                            append("Owner Shield Active")
                            if (cameraGuardStatus.isNotBlank()) {
                                append(" • $cameraGuardStatus")
                            } else if (prefs.antiPeepTiltEnabled) {
                                append(" • Tilt Guard")
                            }
                        }
                        Text(
                            text = guardLabel.ifBlank { "Owner Shield Active" },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NeonMint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Tap to Hide",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            if (!isOwnerShieldHidden) {
            if (isVanishMode) {
                Surface(
                    color = Color(0xFF140D26),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.6.dp, NeonViolet.copy(alpha = 0.55f))
                        .testTag("vanish_mode_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = "Vanish Mode Active",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Vanish Mode Active • Seen messages disappear when you close this chat",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFD8B4FE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { viewModel.toggleVanishMode(peerUid) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vanish_mode_turn_off_button")
                        ) {
                            Text(
                                text = "Turn Off",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan
                            )
                        }
                    }
                }
            }
            // Pinned Message Banner (shown when any message is pinned)
            if (pinnedMessage != null) {
                Surface(
                    onClick = {
                        val idx = messages.indexOfFirst { it.id == pinnedMessage.id }
                        if (idx >= 0) {
                            coroutineScope.launch { listState.animateScrollToItem(idx) }
                        }
                    },
                    color = Color(0xFF131524),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, NeonCyan.copy(alpha = 0.25f))
                        .testTag("pinned_message_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned message",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pinned message",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan
                            )
                            Text(
                                text = messagePreviewLabel(pinnedMessage),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleMessagePinned(peerUid, pinnedMessage) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Unpin message",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 56.dp, start = 24.dp, end = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        brush = Brush.sweepGradient(listOf(NeonCyan, NeonMagenta, NeonOrange, NeonViolet, NeonCyan)),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    photoUrl = peer.photoUrl,
                                    displayName = peer.displayName,
                                    size = 72.dp
                                )
                            }
                            Text(
                                text = peer.displayName.ifBlank { "X Flox User" },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (peer.handle.isNotBlank()) {
                                Text(
                                    text = peer.handle.trim().removePrefix("@"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonCyan.copy(alpha = 0.85f)
                                )
                            }
                            Text(
                                text = if (isStealthHidden) "No messages yet"
                                else if (isSelfChat) "Send messages, voice notes, photos, or tap the call icons above."
                                else if (isMutualUnlocked) "No messages yet. Say hello!"
                                else "Chat unlocks once both users follow each other.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(messages.size, key = { messages[it].id }) { index ->
                        val msg = messages[index]
                        val prevMsg = messages.getOrNull(index - 1)
                        val showDateDivider = prevMsg == null || (msg.createdAt - prevMsg.createdAt) > 25 * 60 * 1000L
                        if (showDateDivider && msg.createdAt > 0L) {
                            Text(
                                text = formatStreamDayTime(msg.createdAt),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color(0xFF8E9BB8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 6.dp)
                            )
                        }
                        val msgIsMine = msg.senderUid == viewModel.currentUserId
                        val senderUser = if (msgIsMine) currentUserProfile else peer
                        val isOwnerSender = isFounderAdminProfile(senderUser) ||
                            (!founderProfile?.uid.isNullOrBlank() && msg.senderUid == founderProfile?.uid)
                        SwipeToReplyBubbleWrapper(
                            messageId = msg.id,
                            onReply = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                replyTargetMessage = msg
                            }
                        ) {
                            ChatMessageBubble(
                                message = msg,
                                isMine = msgIsMine,
                                isOwnerSender = isOwnerSender,
                                liquidTheme = activeLiquidChatTheme,
                                founderUid = founderProfile?.uid.orEmpty(),
                                myUid = viewModel.currentUserId,
                                nowMillis = nowMillis,
                                translation = messageTranslations[msg.id],
                                isTranslating = translatingMessageId == msg.id,
                                onClearTranslation = { viewModel.clearMessageTranslation(msg.id) },
                                voiceTranscript = voiceTranscripts[msg.id],
                                isTranscribing = transcribingMessageId == msg.id,
                                onTranscribeVoice = { viewModel.transcribeVoiceNote(msg) },
                                onVotePoll = { optionIdx ->
                                    viewModel.voteChatPoll(peerUid, msg.id, optionIdx)
                                },
                                onLongPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedMessage = msg
                                },
                                onDoubleTap = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleMessageReaction(peerUid, msg, "❤️")
                                },
                                onReactionTap = { emoji ->
                                    viewModel.toggleMessageReaction(peerUid, msg, emoji)
                                },
                                onOpenMedia = { url, isVideo ->
                                    val cleanUrl = url.trim()
                                    if (isRenderableMediaUrl(cleanUrl)) {
                                        val senderTitle = if (msg.senderUid == viewModel.currentUserId) {
                                            "You"
                                        } else {
                                            peer.displayName.ifBlank { "Chat Media" }
                                        }
                                        activeMediaViewer = MediaViewerPayload(
                                            url = cleanUrl,
                                            isVideo = isVideo,
                                            title = senderTitle,
                                            subtitle = msg.text
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (isMutualUnlocked && !isRecordingVoice && messages.any { it.text.isNotBlank() }) {
                AiSmartRepliesBar(
                    replies = smartReplies,
                    isLoading = isLoadingSmartReplies,
                    onGenerate = {
                        viewModel.generateSmartReplies(messages, peer.displayName.ifBlank { "friend" })
                    },
                    onSelectReply = { suggestion ->
                        messageDraft = suggestion
                        viewModel.clearSmartReplies()
                    }
                )
            }

            // Replying-to preview bar above composer
            val replyingTo = replyTargetMessage
            if (isMutualUnlocked && replyingTo != null) {
                Surface(
                    color = Color(0xFF141624),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .border(
                            0.8.dp,
                            NeonCyan.copy(alpha = 0.35f),
                            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                        )
                        .testTag("reply_preview_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Brush.verticalGradient(listOf(NeonCyan, NeonMagenta)))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (replyingTo.senderUid == viewModel.currentUserId) "Replying to yourself"
                                else "Replying to ${peer.displayName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyan
                            )
                            Text(
                                text = messagePreviewLabel(replyingTo),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { replyTargetMessage = null },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel reply",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (isMutualUnlocked && peerScheduled.isNotEmpty()) {
                val nextScheduled = peerScheduled.first()
                val nextTimeLabel = remember(nextScheduled.scheduledAt) {
                    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                        .format(Date(nextScheduled.scheduledAt))
                }
                Surface(
                    onClick = { showPendingScheduledDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xDC0B1324),
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.7f), NeonMagenta.copy(alpha = 0.7f)))
                    ),
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .heightIn(min = 48.dp)
                        .testTag("chat_pending_scheduled_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Scheduled (${peerScheduled.size}) • Next $nextTimeLabel",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isMutualUnlocked && !isRecordingVoice) {
                var vanishSwipeDelta by remember(peerUid, isVanishMode) { mutableFloatStateOf(0f) }
                var vanishSwipeTriggered by remember(peerUid, isVanishMode) { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 26.dp)
                        .pointerInput(peerUid, isVanishMode) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    vanishSwipeDelta = 0f
                                    vanishSwipeTriggered = false
                                },
                                onDragCancel = {
                                    vanishSwipeDelta = 0f
                                    vanishSwipeTriggered = false
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    vanishSwipeDelta += dragAmount
                                    if (!vanishSwipeTriggered && vanishSwipeDelta <= -48f) {
                                        vanishSwipeTriggered = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.toggleVanishMode(peerUid)
                                    }
                                }
                            )
                        }
                        .clickable { viewModel.toggleVanishMode(peerUid) }
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .testTag("chat_vanish_swipe_strip"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = if (isVanishMode) NeonCyan else TextSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isVanishMode) "Swipe up or tap to turn off Vanish Mode"
                        else "Swipe up for Vanish Mode",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = if (isVanishMode) Color(0xFFC4B5FD) else TextSecondary.copy(alpha = 0.72f)
                    )
                }
            }

            // Mutual Follow-Back Lock Banner OR Active Message Composer
            if (!isMutualUnlocked) {
                NeonMutualLockBanner(
                    peerName = peer.displayName,
                    followStatus = followStatus,
                    isBlockedByMe = isBlockedByMe,
                    blockedByPeer = blockedByPeer,
                    onFollowAction = { viewModel.toggleFollow(peerUid) },
                    onUnblockAction = { viewModel.toggleBlockPeer(peerUid) }
                )
            } else if (isRecordingVoice) {
                // Live Voice Message Recording Bar
                VoiceRecordingComposerBar(
                    seconds = recordingSeconds,
                    amplitudes = recordingAmplitudes.toList(),
                    onCancel = { releaseRecorder(deleteFile = true) },
                    onSend = { finishAndSendVoiceRecording() }
                )
            } else {
                // Animated Heart, Love & Musical Emoji Tray
                com.arshfaris.xflox.ui.components.ChatAnimatedEmojiTray(
                    visible = showAnimatedEmojiTray,
                    onEmojiTap = { kind ->
                        com.arshfaris.xflox.ui.components.ChatEmojiSoundEngine.playFeedback(context, kind)
                        chatEmojiRainBurst = com.arshfaris.xflox.ui.components.EmojiRainBurst(
                            id = System.nanoTime(),
                            emojis = kind.burstEmojis
                        )
                        val r = replyTargetMessage
                        viewModel.sendTextMessage(
                            peerUid = peerUid,
                            text = kind.emoji,
                            replyToId = r?.id.orEmpty(),
                            replyToText = if (r != null) messagePreviewLabel(r) else ""
                        )
                        replyTargetMessage = null
                    }
                )
                // Liquid-wave live ambient glow when typing + sleek keyboard switcher pill
                LiquidWaveTypingGlow(
                    active = isPeerTyping || messageDraft.isNotEmpty(),
                    primaryColor = activeLiquidChatTheme.glowPrimary,
                    secondaryColor = activeLiquidChatTheme.glowSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            useCustomLiquidKeyboard = !useCustomLiquidKeyboard
                            if (useCustomLiquidKeyboard) {
                                keyboardController?.hide()
                                showLiquidKeyboard = true
                            } else {
                                showLiquidKeyboard = false
                                keyboardController?.show()
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = activeLiquidChatTheme.headerFill,
                        border = BorderStroke(0.9.dp, activeLiquidChatTheme.glowPrimary.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .testTag("chat_keyboard_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = "Toggle keyboard mode",
                                tint = activeLiquidChatTheme.glowPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (useCustomLiquidKeyboard) "Liquid 3D • System" else "Use Liquid 3D",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFFEAF2FF),
                                maxLines = 1
                            )
                        }
                    }
                }
                // Sleek Frosted Dark-Glass Composer Capsule with Neon Accent Rim & Diamond-Star Send Orb
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = activeLiquidChatTheme.headerFill,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(999.dp),
                            ambientColor = activeLiquidChatTheme.glowPrimary.copy(alpha = 0.55f),
                            spotColor = activeLiquidChatTheme.glowSecondary.copy(alpha = 0.55f)
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    activeLiquidChatTheme.glowPrimary.copy(alpha = 0.88f),
                                    activeLiquidChatTheme.glowSecondary.copy(alpha = 0.72f),
                                    activeLiquidChatTheme.outgoingEnd.copy(alpha = 0.88f)
                                )
                            ),
                            shape = RoundedCornerShape(999.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 2.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Attachment paperclip / + menu (Photo, Video, Voice, Timer, Wallpaper, Shield)
                        IconButton(
                            onClick = { showAttachDialog = true },
                            modifier = Modifier.testTag("chat_plus_attach_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = "Attachments",
                                tint = Color(0xFFA7B3CE),
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Camera / Photo Picker
                        IconButton(
                            onClick = {
                                photoMessagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("chat_camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Send photo",
                                tint = Color(0xFFA7B3CE),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Center Message... input (Liquid 3D Keyboard or native system keyboard)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clickable(enabled = useCustomLiquidKeyboard) {
                                    keyboardController?.hide()
                                    showLiquidKeyboard = true
                                }
                                .padding(horizontal = 4.dp, vertical = 11.dp)
                                .typingLoveBubbleAnchor(messageDraft)
                                .testTag("chat_message_input"),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (messageDraft.isEmpty()) {
                                Text(
                                    text = "Message...",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    color = Color(0xFF8CA5C9)
                                )
                            }
                            if (useCustomLiquidKeyboard) {
                                Text(
                                    text = messageDraft,
                                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontSize = 15.sp),
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                BasicTextField(
                                    value = messageDraft,
                                    onValueChange = { messageDraft = it },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontSize = 15.sp),
                                    cursorBrush = SolidColor(activeLiquidChatTheme.glowPrimary),
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Animated & Musical Emojis toggle
                        IconButton(
                            onClick = { showAnimatedEmojiTray = !showAnimatedEmojiTray },
                            modifier = Modifier.testTag("chat_animated_emoji_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Animated and musical emojis",
                                tint = if (showAnimatedEmojiTray) NeonMagenta else Color(0xFFA7B3CE),
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Schedule Timed Message
                        IconButton(
                            onClick = { showScheduleDialog = true },
                            modifier = Modifier.testTag("chat_schedule_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Schedule message",
                                tint = NeonCyan,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Voice Message Recorder Mic
                        IconButton(
                            onClick = { requestVoiceNoteRecording() },
                            modifier = Modifier.testTag("chat_voice_record_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Mic,
                                contentDescription = "Record voice message",
                                tint = Color(0xFF9FB4D6),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // 3D Glossy Cyan-Purple Metallic Glass Send Button
                        val canSend = messageDraft.isNotBlank()
                        IconButton(
                            onClick = {
                                val draft = messageDraft
                                if (draft.isNotBlank()) {
                                    val r = replyTargetMessage
                                    viewModel.sendTextMessage(
                                        peerUid = peerUid,
                                        text = draft,
                                        replyToId = r?.id.orEmpty(),
                                        replyToText = if (r != null) messagePreviewLabel(r) else ""
                                    )
                                    messageDraft = ""
                                    replyTargetMessage = null
                                } else {
                                    viewModel.postStatusMessage("Type a message or tap mic/camera")
                                }
                            },
                            modifier = Modifier.testTag("chat_send_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(39.dp)
                                    .shadow(
                                        elevation = if (canSend) 15.dp else 9.dp,
                                        shape = CircleShape,
                                        ambientColor = NeonCyan,
                                        spotColor = NeonMagenta
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                activeLiquidChatTheme.sendGradStart,
                                                activeLiquidChatTheme.sendGradEnd
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(95f, 95f)
                                        )
                                    )
                                    .border(
                                        width = 1.25.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.85f),
                                                activeLiquidChatTheme.glowPrimary.copy(alpha = 0.82f),
                                                activeLiquidChatTheme.glowSecondary.copy(alpha = 0.72f)
                                            )
                                        ),
                                        shape = CircleShape
                                    )
                                    .alpha(if (canSend) 1f else 0.90f),
                                contentAlignment = Alignment.Center
                            ) {
                                // 3D glossy top-left specular glass bubble reflection
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.48f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(24f, 16f),
                                                radius = 42f
                                            )
                                        )
                                )
                                DiamondStarSendGlyph(
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                LiquidWaterDropletKeyboard(
                    visible = useCustomLiquidKeyboard && showLiquidKeyboard,
                    text = messageDraft,
                    actionLabel = "Send ✦",
                    onTextChange = { messageDraft = it },
                    onActionClick = {
                        val draft = messageDraft
                        if (draft.isNotBlank()) {
                            val r = replyTargetMessage
                            viewModel.sendTextMessage(
                                peerUid = peerUid,
                                text = draft,
                                replyToId = r?.id.orEmpty(),
                                replyToText = if (r != null) messagePreviewLabel(r) else ""
                            )
                            messageDraft = ""
                            replyTargetMessage = null
                        }
                    },
                    onSwitchToSystemKeyboard = {
                        useCustomLiquidKeyboard = false
                        showLiquidKeyboard = false
                        keyboardController?.show()
                    },
                    onHide = { showLiquidKeyboard = false }
                )
            }
            } // end if (!isOwnerShieldHidden)
        }

        if (showLiquidThemeDialog) {
            LiquidChatThemePickerDialog(
                currentTheme = activeLiquidChatTheme,
                onSelectTheme = { chosen ->
                    activeLiquidChatTheme = chosen
                    saveLiquidChatTheme(context, peerUid, chosen)
                },
                onDismiss = { showLiquidThemeDialog = false }
            )
        }

        if (isOwnerShieldHidden) {
            OwnerPrivacyShieldOverlay(
                reason = if (manualTripleTapOverride == false) PeepThreatReason.MANUAL_HIDE else ownerShieldReason,
                tripleTapEnabled = prefs.secretHeaderTripleTapEnabled,
                onRegisterFace = { showOwnerFaceScanner = true },
                onBack = onBack
            )

            // Discreet top header triple-tap zone kept accessible over the blur shield for pitch-dark reveal
            if (prefs.secretHeaderTripleTapEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .height(68.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = handleSecretHeaderTap
                        )
                        .testTag("secret_header_triple_tap_zone")
                )
            }
        }

        // Complete Darkness Mode white screen flash / subtle ambient illumination overlay
        if (prefs.ownerChatShieldEnabled && prefs.darknessScreenFlashEnabled && !isPanicScratchpadVisible) {
            DarknessIlluminationOverlay(
                isFlashActive = isDarkFlashActive,
                isSubtleGlowActive = isDarkSubtleGlowActive
            )
        }

        if (isPanicScratchpadVisible) {
            StudyNotesScratchpadOverlay(
                onReturn = { isPanicScratchpadVisible = false }
            )
        }

        if (showOwnerShieldSettings) {
            OwnerPrivacyShieldDialog(
                viewModel = viewModel,
                onDismiss = { showOwnerShieldSettings = false }
            )
        }

        if (showOwnerFaceScanner) {
            OwnerFaceRegistrationDialog(
                onRegistered = {
                    manualTripleTapOverride = null
                    ownerShieldReason = PeepThreatReason.VERIFYING_OWNER
                },
                onDismiss = { showOwnerFaceScanner = false }
            )
        }

        // Full-screen floating particles for Animated & Musical Emojis
        com.arshfaris.xflox.ui.components.EmojiRainOverlay(
            burst = chatEmojiRainBurst,
            isLowRamDevice = false,
            onFinished = { chatEmojiRainBurst = null },
            modifier = Modifier.fillMaxSize()
        )

        // Bottom-anchored frosted-glass Attachment Slide-Out Drawer (rises smoothly from bottom input bar)
        AnimatedVisibility(
            visible = showAttachDialog,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.fillMaxSize()
        ) {
            BackHandler(enabled = showAttachDialog) { showAttachDialog = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showAttachDialog = false }
            )
        }

        AnimatedVisibility(
            visible = showAttachDialog,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it }
            ) + fadeIn(tween(200)),
            exit = slideOutVertically(
                animationSpec = tween(180),
                targetOffsetY = { it }
            ) + fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 12.dp, end = 12.dp, bottom = 74.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .shadow(
                        elevation = 22.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0xFF8B5CF6),
                        spotColor = Color(0xFF22D3EE)
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xF512182D),
                                Color(0xFA0B0F1F)
                            )
                        )
                    )
                    .border(
                        width = 1.25.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color(0xFF22D3EE).copy(alpha = 0.80f),
                                Color(0xFF8B5CF6).copy(alpha = 0.80f),
                                Color(0xFFFF2B9B).copy(alpha = 0.72f)
                            )
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .padding(16.dp)
                    .testTag("chat_bottom_attach_drawer")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Drag / sheet handle & header
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(width = 38.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Share & Chat Tools",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        IconButton(
                            onClick = { showAttachDialog = false },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close attachment panel",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Row 1: Photo, Video, Voice, Poll
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AttachBottomTile(
                            icon = Icons.Rounded.Image,
                            label = "Photo",
                            accent = NeonCyan,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                photoMessagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.VideoLibrary,
                            label = "Video",
                            accent = NeonMagenta,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                videoMessagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.Mic,
                            label = "Voice",
                            accent = NeonMint,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                requestVoiceNoteRecording()
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.Poll,
                            label = "Poll",
                            accent = Color(0xFF38BDF8),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_create_poll_button"),
                            onClick = {
                                showAttachDialog = false
                                showPollDialog = true
                            }
                        )
                    }

                    // Row 2: Schedule, Self-Destruct Timer, Chat Wallpaper, Anti-Screenshot
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AttachBottomTile(
                            icon = Icons.Rounded.Schedule,
                            label = "Schedule",
                            accent = NeonCyan,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_attach_schedule_button"),
                            onClick = {
                                showAttachDialog = false
                                showScheduleDialog = true
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.Timer,
                            label = "Timer (${SelfDestructOption.fromSeconds(mySettings.selfDestructSeconds).label})",
                            accent = NeonGold,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                showTimerDialog = true
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.Wallpaper,
                            label = "Wallpaper",
                            accent = NeonViolet,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                wallpaperPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        AttachBottomTile(
                            icon = Icons.Rounded.Security,
                            label = if (mySettings.antiScreenshot) "Shield: ON" else "Shield: OFF",
                            accent = if (mySettings.antiScreenshot) NeonMint else NeonOrange,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showAttachDialog = false
                                viewModel.toggleAntiScreenshot(peerUid)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showTimerDialog) {
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Self-Destruct Timer", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "New messages auto-delete after the selected duration:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    SelfDestructOption.entries.forEach { option ->
                        val selected = mySettings.selfDestructSeconds == option.seconds
                        Surface(
                            onClick = {
                                viewModel.updateSelfDestructTimer(peerUid, option.seconds)
                                showTimerDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) NeonMagenta.copy(alpha = 0.25f)
                            else Color.White.copy(alpha = 0.06f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (option == SelfDestructOption.OFF) "Off (Keep Messages)"
                                    else "Auto-delete after ${option.label}",
                                    color = TextPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                                if (selected) {
                                    Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimerDialog = false }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Clear Chat History?", color = TextPrimary) },
            text = {
                Text(
                    "All messages in this conversation will be permanently deleted.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearChatHistory(peerUid)
                        showClearConfirm = false
                    }
                ) {
                    Text("Clear All", color = NeonDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showStealthPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showStealthPinDialog = false
                stealthPinInput = ""
                stealthPinError = null
            },
            containerColor = GlassSurfaceElevated,
            title = { Text("Enter PIN", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stealthPinInput,
                        onValueChange = {
                            stealthPinInput = it.filter { ch -> ch.isDigit() }.take(8)
                            stealthPinError = null
                        },
                        singleLine = true,
                        placeholder = { Text("Vault PIN", color = TextSecondary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stealth_pin_input")
                    )
                    if (!stealthPinError.isNullOrBlank()) {
                        Text(
                            text = stealthPinError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonDanger
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            val outcome = viewModel.attemptPinUnlock(stealthPinInput)
                            if (outcome.success && !outcome.isDecoy) {
                                showStealthPinDialog = false
                                stealthPinInput = ""
                                stealthPinError = null
                            } else {
                                stealthPinError = "Incorrect PIN"
                            }
                        }
                    },
                    modifier = Modifier.testTag("stealth_pin_confirm_button")
                ) {
                    Text("Unlock", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showStealthPinDialog = false
                        stealthPinInput = ""
                        stealthPinError = null
                    }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showReportDialog) {
        val reasons = listOf("Abusive chat", "Harassment", "Spam / Scam", "Inappropriate content")
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = GlassSurfaceElevated,
            title = {
                Text(
                    text = "Report ${peer.displayName.ifBlank { "User" }}",
                    color = NeonOrange,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Select a reason to send this complaint to the Admin Control Center.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(reasons) { reason ->
                            FilterChip(
                                selected = reportReason == reason,
                                onClick = { reportReason = reason },
                                label = { Text(reason, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonOrange.copy(alpha = 0.24f),
                                    selectedLabelColor = NeonOrange
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it },
                        label = { Text("Details (optional)", color = TextSecondary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_user_details_input"),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.reportUser(
                            reportedUid = peerUid,
                            reason = reportReason,
                            details = reportDetails
                        )
                        showReportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                    modifier = Modifier.testTag("report_user_submit_button")
                ) {
                    Text("Submit Report", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }



    if (showVaultSetupForChat) {
        ChatLockVaultSettingsDialog(
            viewModel = viewModel,
            autoLockPeerUid = peerUid,
            onDismiss = {
                showVaultSetupForChat = false
                if (peerUid in viewModel.vaultState.value.lockedPeerUids) {
                    viewModel.lockVaultSession()
                    onBack()
                }
            }
        )
    }

    val previewVideoMode = previewCallIsVideo
    if (previewVideoMode != null) {
        Dialog(
            onDismissRequest = { previewCallIsVideo = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            LocalCallPreviewOverlay(
                userName = peer.displayName.ifBlank { "X Flox Member" },
                userPhotoUrl = peer.photoUrl,
                isVideo = previewVideoMode,
                onDismiss = { previewCallIsVideo = null }
            )
        }
    }

    // Instagram-style Long-Press Message Reaction & Action Menu Overlay
    val menuTarget = selectedMessage
    if (menuTarget != null) {
        val targetIsMine = menuTarget.senderUid == viewModel.currentUserId
        Dialog(
            onDismissRequest = { selectedMessage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            MessageLongPressActionOverlay(
                message = menuTarget,
                isMine = targetIsMine,
                myUid = viewModel.currentUserId,
                isCurrentUserFounder = isCurrentUserFounder,
                onDismiss = { selectedMessage = null },
                onReact = { emoji ->
                    viewModel.toggleMessageReaction(peerUid, menuTarget, emoji)
                    selectedMessage = null
                },
                onReply = {
                    replyTargetMessage = menuTarget
                    selectedMessage = null
                },
                onForward = {
                    forwardTargetMessage = menuTarget
                    selectedMessage = null
                },
                onCopy = {
                    val copyText = menuTarget.text.ifBlank {
                        menuTarget.imageUrl.ifBlank { menuTarget.videoUrl.ifBlank { menuTarget.audioUrl } }
                    }
                    if (copyText.isNotBlank()) {
                        clipboardManager.setText(AnnotatedString(copyText))
                        viewModel.postStatusMessage("Copied to clipboard")
                    }
                    selectedMessage = null
                },
                onTranslate = {
                    viewModel.translateChatMessage(menuTarget)
                    selectedMessage = null
                },
                onTogglePin = {
                    viewModel.toggleMessagePinned(peerUid, menuTarget)
                    selectedMessage = null
                },
                onDeleteForMe = {
                    viewModel.deleteMessageForMe(menuTarget.id)
                    selectedMessage = null
                },
                onDeleteForEveryone = {
                    viewModel.deleteMessageForEveryone(peerUid, menuTarget.id)
                    selectedMessage = null
                },
                onShare = {
                    val shareText = messagePreviewLabel(menuTarget)
                    runCatching {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share message"))
                    }
                    selectedMessage = null
                }
            )
        }
    }

    // Forward Message Dialog (Real targets: Personal Notes + Mutual friends)
    val toForward = forwardTargetMessage
    if (toForward != null) {
        val mutualTargets = remember(users, floxing, floxers, viewModel.currentUserId, currentUserProfile) {
            buildList {
                val selfId = currentUserProfile.uid.ifBlank { viewModel.currentUserId }
                if (selfId.isNotBlank()) {
                    add(currentUserProfile.copy(uid = selfId, displayName = "${currentUserProfile.displayName.ifBlank { "You" }} (Saved Notes)"))
                }
                addAll(
                    users.filter {
                        it.uid != viewModel.currentUserId && !it.isSuspended && it.uid in floxing && it.uid in floxers
                    }
                )
            }
        }
        AlertDialog(
            onDismissRequest = { forwardTargetMessage = null },
            containerColor = GlassSurfaceElevated,
            title = { Text("Forward message", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = messagePreviewLabel(toForward),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    HorizontalDivider(color = GlassBorderLight)
                    mutualTargets.forEach { target ->
                        Surface(
                            onClick = {
                                viewModel.forwardMessage(target.uid, toForward)
                                forwardTargetMessage = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatar(photoUrl = target.photoUrl, displayName = target.displayName, size = 36.dp)
                                Text(
                                    text = target.displayName,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send",
                                    tint = NeonMagenta,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { forwardTargetMessage = null }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }

    if (showPollDialog) {
        CreateChatPollDialog(
            onCreatePoll = { question, options ->
                viewModel.sendPollMessage(peerUid, question, options)
                showPollDialog = false
            },
            onDismiss = { showPollDialog = false }
        )
    }

    if (showScheduleDialog) {
        ScheduleMessageDialog(
            peerName = peer.displayName.ifBlank { "Friend" },
            initialText = messageDraft,
            onSchedule = { text, deliverAtMillis ->
                viewModel.scheduleTextMessage(peerUid, text, deliverAtMillis)
                if (text == messageDraft.trim()) {
                    messageDraft = ""
                }
                showScheduleDialog = false
            },
            onDismiss = { showScheduleDialog = false }
        )
    }

    if (showPendingScheduledDialog) {
        PendingScheduledMessagesDialog(
            peerName = peer.displayName.ifBlank { "Friend" },
            records = peerScheduled,
            onSendNow = { record -> viewModel.sendScheduledMessageNow(record) },
            onCancel = { recordId -> viewModel.cancelScheduledMessage(recordId) },
            onDismiss = { showPendingScheduledDialog = false }
        )
    }

    if (showContactAlertDialog) {
        ContactAlertStyleDialog(
            peerName = peer.displayName.ifBlank { "Friend" },
            currentStyle = prefs.contactAlertStyles[peerUid],
            onSave = { edgeColorId, vibrationId ->
                viewModel.setContactAlertStyle(peerUid, edgeColorId, vibrationId)
                showContactAlertDialog = false
            },
            onReset = {
                viewModel.clearContactAlertStyle(peerUid)
                showContactAlertDialog = false
            },
            onDismiss = { showContactAlertDialog = false }
        )
    }

    val viewingMedia = activeMediaViewer
    if (viewingMedia != null) {
        FullScreenMediaViewerDialog(
            media = viewingMedia,
            onDismiss = { activeMediaViewer = null }
        )
    }

    val openPeerStory = viewingPeerStory
    if (openPeerStory != null) {
        StoryViewerDialog(
            story = openPeerStory,
            currentUserId = viewModel.currentUserId,
            allUsers = users,
            onViewed = { viewModel.recordStoryView(it) },
            onDismiss = { viewingPeerStory = null }
        )
    }

    if (showPeerProfileDialog) {
        OtherUserProfileDialog(
            targetUid = peerUid,
            viewModel = viewModel,
            onOpenChat = { showPeerProfileDialog = false },
            onDismiss = { showPeerProfileDialog = false }
        )
    }
}

@Composable
private fun NeonMutualLockBanner(
    peerName: String,
    followStatus: FollowStatus,
    isBlockedByMe: Boolean,
    blockedByPeer: Boolean,
    onFollowAction: () -> Unit,
    onUnblockAction: () -> Unit
) {
    val glowBorder = Brush.horizontalGradient(listOf(NeonOrange, NeonMagenta, NeonViolet))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp)
            .shadow(18.dp, RoundedCornerShape(22.dp), ambientColor = NeonMagenta, spotColor = NeonOrange)
            .clip(RoundedCornerShape(22.dp))
            .background(GlassSurface.copy(alpha = 0.94f))
            .border(1.5.dp, glowBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
            .testTag("mutual_lock_banner")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isBlockedByMe || blockedByPeer) Icons.Rounded.Block else Icons.Rounded.Lock,
                contentDescription = null,
                tint = NeonMagenta,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = when {
                    isBlockedByMe -> "You blocked $peerName"
                    blockedByPeer -> "Messaging unavailable"
                    else -> "Flox each other to unlock chat"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    isBlockedByMe -> "Unblock to restore messaging and calling."
                    blockedByPeer -> "This user has restricted messages and calls."
                    followStatus == FollowStatus.FOLLOW_BACK -> "$peerName floxed you! Tap Flox Back to unlock chat & HD calls."
                    followStatus == FollowStatus.FOLLOWING -> "Waiting for $peerName to Flox Back."
                    else -> "Messages and HD audio/video calls unlock only when both users flox each other."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            if (isBlockedByMe) {
                Button(
                    onClick = onUnblockAction,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint)
                ) {
                    Text("Unblock User", color = CosmicBgTop, fontWeight = FontWeight.Bold)
                }
            } else if (!blockedByPeer && (followStatus == FollowStatus.FOLLOW_BACK || followStatus == FollowStatus.NONE)) {
                Button(
                    onClick = onFollowAction,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("lock_banner_follow_back_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(XfloxPrimaryButtonGradient, RoundedCornerShape(16.dp))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (followStatus == FollowStatus.FOLLOW_BACK) "Flox Back" else "Floxer",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeToReplyBubbleWrapper(
    messageId: String,
    onReply: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val maxDragPx = remember(density) { with(density) { 72.dp.toPx() } }
    val triggerThresholdPx = remember(density) { with(density) { 52.dp.toPx() } }
    val haptic = LocalHapticFeedback.current
    var dragOffsetPx by remember(messageId) { mutableFloatStateOf(0f) }
    var triggeredHaptic by remember(messageId) { mutableStateOf(false) }
    val animatedOffsetPx by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swipe_reply_offset"
    )
    val iconProgress = (animatedOffsetPx / triggerThresholdPx).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(messageId) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffsetPx >= triggerThresholdPx) {
                            onReply()
                        }
                        dragOffsetPx = 0f
                        triggeredHaptic = false
                    },
                    onDragCancel = {
                        dragOffsetPx = 0f
                        triggeredHaptic = false
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (dragAmount > 0f || dragOffsetPx > 0f) {
                            val next = (dragOffsetPx + dragAmount).coerceIn(0f, maxDragPx)
                            dragOffsetPx = next
                            if (!triggeredHaptic && next >= triggerThresholdPx) {
                                triggeredHaptic = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }
                )
            }
    ) {
        if (iconProgress > 0.05f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 6.dp)
                    .size(32.dp)
                    .alpha(iconProgress)
                    .clip(CircleShape)
                    .background(Color(0xFF141E38))
                    .border(1.dp, NeonCyan.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "Swipe to reply",
                    tint = NeonCyan,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    isOwnerSender: Boolean = false,
    liquidTheme: LiquidChatTheme = LiquidChatTheme.SAPPHIRE_AURA,
    founderUid: String = "",
    myUid: String,
    nowMillis: Long,
    translation: String?,
    isTranslating: Boolean,
    onClearTranslation: () -> Unit,
    voiceTranscript: String?,
    isTranscribing: Boolean,
    onTranscribeVoice: () -> Unit,
    onVotePoll: (Int) -> Unit,
    onLongPress: () -> Unit,
    onDoubleTap: () -> Unit,
    onReactionTap: (String) -> Unit,
    onOpenMedia: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (isMine) 20.dp else 6.dp,
            bottomEnd = if (isMine) 6.dp else 20.dp
        )
        Column(
            modifier = Modifier
                .widthIn(max = 286.dp)
                .shadow(
                    elevation = if (isOwnerSender || isMine) 12.dp else 8.dp,
                    shape = bubbleShape,
                    ambientColor = when {
                        isOwnerSender -> ObsidianGoldPalette.GoldPrimary.copy(alpha = 0.45f)
                        isMine -> NeonMagenta.copy(alpha = 0.42f)
                        else -> NeonCyan.copy(alpha = 0.24f)
                    },
                    spotColor = when {
                        isOwnerSender -> ObsidianGoldPalette.GoldBright.copy(alpha = 0.40f)
                        isMine -> NeonCyan.copy(alpha = 0.35f)
                        else -> NeonViolet.copy(alpha = 0.22f)
                    }
                )
                .clip(bubbleShape)
                .combinedClickable(
                    onClick = {},
                    onDoubleClick = onDoubleTap,
                    onLongClick = onLongPress
                )
                .background(
                    when {
                        isOwnerSender -> ObsidianGoldPalette.BubbleGradient
                        isMine -> Brush.linearGradient(
                            listOf(
                                liquidTheme.outgoingStart,
                                liquidTheme.outgoingEnd
                            )
                        )
                        else -> Brush.linearGradient(
                            listOf(
                                liquidTheme.incomingStart,
                                liquidTheme.incomingEnd
                            )
                        )
                    }
                )
                .border(
                    width = if (isOwnerSender || isMine || message.isVanish) 1.25.dp else 1.0.dp,
                    brush = when {
                        message.isVanish -> Brush.linearGradient(
                            listOf(
                                NeonCyan.copy(alpha = 0.85f),
                                NeonViolet.copy(alpha = 0.85f),
                                Color(0xFF6366F1).copy(alpha = 0.85f)
                            )
                        )
                        isOwnerSender -> ObsidianGoldPalette.GoldLinearBrush
                        isMine -> Brush.linearGradient(
                            listOf(
                                liquidTheme.outgoingBorder,
                                liquidTheme.glowSecondary.copy(alpha = 0.85f)
                            )
                        )
                        else -> Brush.linearGradient(
                            listOf(
                                liquidTheme.incomingBorder,
                                liquidTheme.glowPrimary.copy(alpha = 0.35f)
                            )
                        )
                    },
                    shape = bubbleShape
                )
                .padding(horizontal = 15.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isOwnerSender) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ObsidianGoldPalette.ObsidianCard.copy(alpha = 0.92f))
                        .border(0.75.dp, ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GoldenCrownGlyph(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Owner",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = ObsidianGoldPalette.GoldBright
                    )
                }
            }
            if (message.replyToText.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.75f))
                    )
                    Text(
                        text = message.replyToText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (message.pinned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Pinned",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = NeonCyan
                    )
                }
            }
            if (isRenderableMediaUrl(message.imageUrl)) {
                var retryNonce by remember(message.id, message.imageUrl) { mutableIntStateOf(0) }
                val photoModel = remember(message.imageUrl, retryNonce) {
                    if (retryNonce == 0 || message.imageUrl.startsWith("data:", ignoreCase = true)) {
                        message.imageUrl.trim()
                    } else {
                        val sep = if (message.imageUrl.contains('?')) '&' else '?'
                        "${message.imageUrl.trim()}${sep}xflox_retry=$retryNonce"
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E1629))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = { onOpenMedia(message.imageUrl, false) },
                            onDoubleClick = onDoubleTap,
                            onLongClick = onLongPress
                        )
                        .testTag("chat_photo_bubble_${message.id}")
                ) {
                    SubcomposeAsyncImage(
                        model = photoModel,
                        contentDescription = "Photo message — tap to zoom",
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF0E1A30), Color(0xFF1A1033))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = NeonCyan,
                                    strokeWidth = 2.2.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        },
                        error = {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF141B2D))
                                    .clickable { retryNonce += 1 }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BrokenImage,
                                    contentDescription = "Photo failed to load",
                                    tint = NeonMagenta,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Couldn't load photo",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Retry loading photo",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Tap to retry",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            if (isRenderableMediaUrl(message.videoUrl)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A1020))
                        .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = { onOpenMedia(message.videoUrl, true) },
                            onDoubleClick = onDoubleTap,
                            onLongClick = onLongPress
                        )
                        .testTag("chat_video_bubble_${message.id}")
                ) {
                    ChatVideoThumbnail(
                        videoUrl = message.videoUrl,
                        contentDescription = "Video message thumbnail",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.34f))
                    )
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonCyan, NeonMagenta)))
                                .border(1.2.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play video message",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.58f)
                        ) {
                            Text(
                                text = "Video • Tap to play",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            if (message.audioUrl.isNotBlank()) {
                VoiceMessagePlayerRow(
                    audioUrl = message.audioUrl,
                    durationSec = message.audioDurationSec,
                    isMine = isMine,
                    transcript = voiceTranscript,
                    isTranscribing = isTranscribing,
                    onTranscribe = onTranscribeVoice
                )
            }
            if (message.pollQuestion.isNotBlank() && message.pollOptions.isNotEmpty()) {
                ChatPollBubbleContent(
                    message = message,
                    myUid = myUid,
                    onVoteOption = onVotePoll
                )
            }
            if (message.text.isNotBlank()) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                    color = Color.White
                )
            }
            if (isTranslating || !translation.isNullOrBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(0.7.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                            Text(
                                text = if (isTranslating) "Translating..." else "AI Translation",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                color = NeonCyan
                            )
                        }
                        if (!isTranslating) {
                            Text(
                                text = "Hide",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary,
                                modifier = Modifier.clickable(onClick = onClearTranslation)
                            )
                        }
                    }
                    if (!translation.isNullOrBlank()) {
                        Text(
                            text = translation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0F2FE)
                        )
                    }
                }
            }
            if (message.expiresAt > 0L) {
                val remainingSec = ((message.expiresAt - nowMillis) / 1000L).coerceAtLeast(0L)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = NeonGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Self-destructs in ${remainingSec}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonGold
                    )
                }
            }
        }

        // Real emoji reaction pills attached cleanly right under the bubble
        val founderCrowned = hasFounderCrownReaction(message.reactions, founderUid.ifBlank { null })
        if (message.reactions.isNotEmpty()) {
            val grouped = message.reactions.entries.groupBy { it.value }
            Row(
                modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (founderCrowned) {
                    LikedByFounderPill()
                }
                grouped.forEach { (emoji, entries) ->
                    val reactedByMe = entries.any { it.key == myUid }
                    Surface(
                        onClick = { onReactionTap(emoji) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (reactedByMe) Color(0xFF4F46E5).copy(alpha = 0.35f) else Color(0xFF191E30),
                        modifier = Modifier.border(
                            0.9.dp,
                            if (reactedByMe) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.18f),
                            RoundedCornerShape(999.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(text = emoji, fontSize = 13.sp)
                            if (entries.size > 1) {
                                Text(
                                    text = entries.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        if (message.createdAt > 0L) {
            Row(
                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (message.isVanish) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Vanish message",
                        tint = NeonViolet,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Vanish •",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFC4B5FD)
                    )
                }
                Text(
                    text = formatBubbleTime(message.createdAt),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = Color(0xFF7D89A4)
                )
                if (isMine) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = "Delivered",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FrostedHeaderCallCapsule(
    enabled: Boolean,
    callsLocked: Boolean,
    audioTint: Color = Color(0xFF00F5FF),
    videoTint: Color = Color(0xFFFF2E93),
    onAudioCall: () -> Unit,
    onVideoCall: () -> Unit
) {
    val capsuleShape = RoundedCornerShape(999.dp)
    Box(
        modifier = Modifier
            .width(114.dp)
            .height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        // Sleek frosted dark-glass pill visual with luminous neon cyan-magenta border glow
        Box(
            modifier = Modifier
                .width(112.dp)
                .height(44.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = capsuleShape,
                    ambientColor = NeonMagenta,
                    spotColor = NeonCyan
                )
                .clip(capsuleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEE18213A),
                            Color(0xF00D1224),
                            Color(0xF5070A15)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            NeonCyan.copy(alpha = if (enabled) 0.98f else 0.35f),
                            NeonViolet.copy(alpha = if (enabled) 0.88f else 0.30f),
                            NeonMagenta.copy(alpha = if (enabled) 0.98f else 0.35f)
                        )
                    ),
                    shape = capsuleShape
                )
        ) {
            // Subtle top inner glass specular rim inside capsule
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 1.5.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(capsuleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(topStart = 999.dp, bottomStart = 999.dp))
                    .clickable(enabled = enabled, onClick = onAudioCall)
                    .testTag("chat_audio_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled) Brush.verticalGradient(
                                listOf(
                                    Color(0xFF38BDF8).copy(alpha = 0.28f),
                                    Color(0xFF1E3A8A).copy(alpha = 0.22f)
                                )
                            ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .then(
                            if (enabled) Modifier.border(
                                width = 0.7.dp,
                                color = Color.White.copy(alpha = 0.22f),
                                shape = CircleShape
                            ) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    GlossyMetallicIcon(
                        imageVector = if (callsLocked) Icons.Rounded.PhoneDisabled else Icons.Rounded.Call,
                        contentDescription = "Audio Call",
                        metallicBrush = if (enabled) {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    audioTint,
                                    audioTint
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(48f, 48f)
                            )
                        } else {
                            Brush.linearGradient(listOf(TextSecondary.copy(0.4f), TextSecondary.copy(0.4f)))
                        },
                        iconSize = 22.dp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xFF93C5FD).copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(topEnd = 999.dp, bottomEnd = 999.dp))
                    .clickable(enabled = enabled, onClick = onVideoCall)
                    .testTag("chat_video_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (enabled) Brush.verticalGradient(
                                listOf(
                                    Color(0xFFA855F7).copy(alpha = 0.30f),
                                    Color(0xFF1E40AF).copy(alpha = 0.22f)
                                )
                            ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .then(
                            if (enabled) Modifier.border(
                                width = 0.7.dp,
                                color = Color.White.copy(alpha = 0.22f),
                                shape = CircleShape
                            ) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    GlossyMetallicIcon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "Video Call",
                        metallicBrush = if (enabled) {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    videoTint,
                                    videoTint
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(50f, 50f)
                            )
                        } else {
                            Brush.linearGradient(listOf(TextSecondary.copy(0.4f), TextSecondary.copy(0.4f)))
                        },
                        iconSize = 23.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun GlossyMetallicIcon(
    imageVector: ImageVector,
    contentDescription: String,
    metallicBrush: Brush,
    iconSize: Dp
) {
    Box(contentAlignment = Alignment.Center) {
        // Subtle dark bevel shadow below for 3D embossed depth
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = Color(0x88030714),
            modifier = Modifier
                .padding(top = 1.6.dp)
                .size(iconSize)
        )
        // Metallic multi-stop gradient shader icon
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = metallicBrush,
                        blendMode = BlendMode.SrcAtop
                    )
                }
        )
    }
}

private fun formatStreamDayTime(millis: Long): String {
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = timeFmt.format(Date(millis))
    val msgCal = Calendar.getInstance().apply { timeInMillis = millis }
    val nowCal = Calendar.getInstance()
    val sameYear = msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
    return when {
        sameYear && msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) ->
            "Today • $timeStr"
        sameYear && msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) - 1 ->
            "Yesterday • $timeStr"
        else -> SimpleDateFormat("d MMM • h:mm a", Locale.getDefault()).format(Date(millis))
    }
}

private fun formatBubbleTime(millis: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
}

private fun messagePreviewLabel(message: ChatMessage): String = when {
    message.pollQuestion.isNotBlank() -> "Poll: ${message.pollQuestion}"
    message.text.isNotBlank() -> message.text
    message.imageUrl.isNotBlank() -> "Photo"
    message.videoUrl.isNotBlank() -> "Video"
    message.audioUrl.isNotBlank() -> "Voice message (${message.audioDurationSec}s)"
    else -> "Message"
}

private fun formatMessageHeaderTimestamp(millis: Long): String {
    if (millis <= 0L) return "RECENT"
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = timeFmt.format(Date(millis))
    val msgCal = Calendar.getInstance().apply { timeInMillis = millis }
    val nowCal = Calendar.getInstance()
    val sameYear = msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
    return when {
        sameYear && msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) ->
            "TODAY $timeStr"
        sameYear && msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) - 1 ->
            "YESTERDAY $timeStr"
        else -> {
            val dateFmt = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault())
            dateFmt.format(Date(millis)).uppercase(Locale.getDefault())
        }
    }
}

@Composable
private fun MessageLongPressActionOverlay(
    message: ChatMessage,
    isMine: Boolean,
    myUid: String,
    isCurrentUserFounder: Boolean = false,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onForward: () -> Unit,
    onCopy: () -> Unit,
    onTranslate: () -> Unit,
    onTogglePin: () -> Unit,
    onDeleteForMe: () -> Unit,
    onDeleteForEveryone: () -> Unit,
    onShare: () -> Unit
) {
    val primaryEmojis = if (isCurrentUserFounder) {
        listOf(FOUNDER_CROWN_REACTION, "❤️", "😂", "🕋", "🕌", "🤲")
    } else {
        listOf("❤️", "😂", "😮", "🕋", "🕌", "🤲")
    }
    val extraEmojis = listOf("🔥", "✨", "☪️", "📿", "💯", "🎉")
    var showExtraEmojis by remember { mutableStateOf(false) }
    var showMoreActions by remember { mutableStateOf(false) }
    val myCurrentReaction = message.reactions[myUid]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.70f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Reaction Pill (exact Instagram screenshot look!)
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF23252F).copy(alpha = 0.96f),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(30.dp))
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(30.dp))
                    .clickable(enabled = false) {}
                    .testTag("message_reaction_bar")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tap to react • + for more",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Color(0xFFA8B0C2)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        primaryEmojis.forEach { emoji ->
                            val isSelected = myCurrentReaction == emoji
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) NeonMagenta.copy(alpha = 0.3f) else Color.Transparent)
                                    .clickable { onReact(emoji) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 24.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { showExtraEmojis = !showExtraEmojis },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "More emojis",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    if (showExtraEmojis) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            extraEmojis.forEach { emoji ->
                                val isSelected = myCurrentReaction == emoji
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) NeonCyan.copy(alpha = 0.3f) else Color.Transparent)
                                        .clickable { onReact(emoji) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 23.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Highlighted selected message preview bubble
            val previewText = messagePreviewLabel(message)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isMine) Brush.linearGradient(
                            listOf(Color(0xE0553AA8), Color(0xE0414BC4), Color(0xDA2F51B0))
                        ) else Brush.linearGradient(
                            listOf(Color(0xD81B2133), Color(0xCC131826))
                        )
                    )
                    .border(
                        width = 0.9.dp,
                        color = if (isMine) Color(0xFF38BDF8).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(enabled = false) {}
            ) {
                Text(
                    text = previewText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }

            // Instagram-exact Action Menu Card (Timestamp + Reply, Forward, Copy, Translate, Pin, Unsend, More)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF20222C).copy(alpha = 0.96f),
                modifier = Modifier
                    .widthIn(min = 230.dp, max = 268.dp)
                    .shadow(20.dp, RoundedCornerShape(22.dp))
                    .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
                    .testTag("message_action_menu")
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = formatMessageHeaderTimestamp(message.createdAt),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color(0xFFA0A8BA),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                    MessageContextActionRow(
                        icon = Icons.AutoMirrored.Rounded.Reply,
                        label = "Reply",
                        onClick = onReply
                    )
                    MessageContextActionRow(
                        icon = Icons.AutoMirrored.Rounded.Send,
                        label = "Forward",
                        onClick = onForward
                    )
                    MessageContextActionRow(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy",
                        onClick = onCopy
                    )
                    MessageContextActionRow(
                        icon = Icons.Rounded.Translate,
                        label = "Translate",
                        onClick = onTranslate
                    )
                    MessageContextActionRow(
                        icon = Icons.Rounded.PushPin,
                        label = if (message.pinned) "Unpin" else "Pin",
                        onClick = onTogglePin
                    )
                    MessageContextActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "Delete for Me",
                        tint = Color(0xFFFCA5A5),
                        onClick = onDeleteForMe
                    )
                    if (isMine || isCurrentUserFounder) {
                        MessageContextActionRow(
                            icon = Icons.AutoMirrored.Rounded.Undo,
                            label = "Delete for Everyone",
                            tint = Color(0xFFFF5C72),
                            onClick = onDeleteForEveryone
                        )
                    }
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    MessageContextActionRow(
                        icon = Icons.Rounded.MoreHoriz,
                        label = "More",
                        trailingArrow = true,
                        onClick = { showMoreActions = !showMoreActions }
                    )
                    if (showMoreActions) {
                        MessageContextActionRow(
                            icon = Icons.Rounded.Share,
                            label = "Share externally",
                            tint = NeonCyan,
                            onClick = onShare
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageContextActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    trailingArrow: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = tint,
            modifier = Modifier.weight(1f)
        )
        if (trailingArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF9AA3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun VoiceRecordingComposerBar(
    seconds: Int,
    amplitudes: List<Float>,
    onCancel: () -> Unit,
    onSend: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "rec_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "rec_dot"
    )
    val displayBars = remember(amplitudes) {
        if (amplitudes.isEmpty()) {
            List(22) { 0.16f }
        } else if (amplitudes.size < 22) {
            List(22 - amplitudes.size) { 0.12f } + amplitudes
        } else {
            amplitudes.takeLast(22)
        }
    }
    val formatted = "%d:%02d".format(seconds / 60, seconds % 60)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF1F1228).copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .border(1.2.dp, NeonDanger.copy(alpha = 0.65f), RoundedCornerShape(30.dp))
            .testTag("voice_recording_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("voice_recording_cancel")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Cancel recording",
                    tint = NeonDanger
                )
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(NeonDanger)
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                displayBars.forEach { normAmp ->
                    val barHeight = (normAmp.coerceIn(0.1f, 1f) * 28f).coerceIn(4f, 28f)
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(barHeight.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Brush.verticalGradient(listOf(NeonCyan, NeonMagenta)))
                    )
                }
            }
            IconButton(
                onClick = onSend,
                modifier = Modifier.testTag("voice_recording_send")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(XfloxPrimaryButtonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send voice message",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceMessagePlayerRow(
    audioUrl: String,
    durationSec: Int,
    isMine: Boolean,
    transcript: String? = null,
    isTranscribing: Boolean = false,
    onTranscribe: () -> Unit = {}
) {
    var isPlaying by remember(audioUrl) { mutableStateOf(false) }
    var isPreparing by remember(audioUrl) { mutableStateOf(false) }
    var progress by remember(audioUrl) { mutableStateOf(0f) }
    var elapsedSec by remember(audioUrl) { mutableIntStateOf(0) }
    var playbackSpeed by remember(audioUrl) { mutableFloatStateOf(1.0f) }
    var mediaPlayer by remember(audioUrl) { mutableStateOf<MediaPlayer?>(null) }

    fun applySpeedToPlayer(mp: MediaPlayer?, speed: Float) {
        if (mp != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
            }
        }
    }

    fun cyclePlaybackSpeed() {
        val next = when {
            playbackSpeed < 1.25f -> 1.5f
            playbackSpeed < 1.75f -> 2.0f
            else -> 1.0f
        }
        playbackSpeed = next
        if (isPlaying) {
            applySpeedToPlayer(mediaPlayer, next)
        }
    }

    DisposableEffect(audioUrl) {
        onDispose {
            mediaPlayer?.let {
                runCatching { if (it.isPlaying) it.stop() }
                runCatching { it.release() }
            }
            mediaPlayer = null
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying) {
            val mp = mediaPlayer ?: break
            val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(1)
            val pos = runCatching { mp.currentPosition }.getOrDefault(0)
            progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            elapsedSec = pos / 1000
            delay(120L)
        }
    }

    fun togglePlayback() {
        val current = mediaPlayer
        if (current != null) {
            if (isPlaying) {
                runCatching { current.pause() }
                isPlaying = false
            } else {
                applySpeedToPlayer(current, playbackSpeed)
                runCatching { current.start() }
                isPlaying = true
            }
            return
        }
        isPreparing = true
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener {
                    isPreparing = false
                    applySpeedToPlayer(it, playbackSpeed)
                    it.start()
                    isPlaying = true
                }
                setOnCompletionListener {
                    isPlaying = false
                    progress = 0f
                    elapsedSec = 0
                    runCatching { it.seekTo(0) }
                }
                setOnErrorListener { failedPlayer, _, _ ->
                    isPreparing = false
                    isPlaying = false
                    runCatching { failedPlayer.release() }
                    mediaPlayer = null
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            isPreparing = false
            isPlaying = false
        }
    }

    val displaySeconds = if (isPlaying || elapsedSec > 0) elapsedSec else durationSec.coerceAtLeast(0)
    val timeLabel = "%d:%02d".format(displaySeconds / 60, displaySeconds % 60)
    val waveHeights = listOf(8, 15, 20, 12, 22, 16, 10, 20, 14, 18, 11, 16, 9, 14, 19, 13)
    val speedLabel = when {
        playbackSpeed >= 1.9f -> "2x"
        playbackSpeed >= 1.4f -> "1.5x"
        else -> "1x"
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { togglePlayback() },
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF8B5CF6).copy(alpha = 0.42f),
                                    Color(0xFF38BDF8).copy(alpha = 0.35f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (isPlaying) Color(0xFF38BDF8) else Color(0xFFA855F7).copy(alpha = 0.7f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    waveHeights.forEachIndexed { idx, h ->
                        val threshold = idx.toFloat() / waveHeights.size.toFloat()
                        val active = threshold <= progress
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(h.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (active) Color(0xFF38BDF8)
                                    else Color.White.copy(alpha = 0.34f)
                                )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPreparing) "Loading voice..." else "Voice note • $timeLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = Color(0xFFB4C0DA)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (playbackSpeed > 1.05f) NeonViolet.copy(alpha = 0.32f)
                                    else Color.White.copy(alpha = 0.12f)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = if (playbackSpeed > 1.05f) NeonViolet else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .clickable { cyclePlaybackSpeed() }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("voice_playback_speed_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = speedLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = if (playbackSpeed > 1.05f) NeonCyan else Color.White
                            )
                        }
                        if (transcript == null) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.7.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isTranscribing, onClick = onTranscribe)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isTranscribing) "Transcribing..." else "Transcribe",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = NeonCyan
                                )
                            }
                        }
                    }
                }
            }
        }
        if (!transcript.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(0.7.dp, NeonMint.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = NeonMint, modifier = Modifier.size(12.dp))
                    Text(
                        text = "AI Transcript",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = NeonMint
                    )
                }
                Text(
                    text = transcript,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}

@Composable
private fun AttachBottomTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier.heightIn(min = 78.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.10f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AiSmartRepliesBar(
    replies: List<String>,
    isLoading: Boolean,
    onGenerate: () -> Unit,
    onSelectReply: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "smart_reply_trigger") {
            Surface(
                onClick = onGenerate,
                shape = RoundedCornerShape(999.dp),
                color = Color(0xCC1E1B3A),
                border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan))),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chat_smart_replies_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = NeonCyan, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        text = if (isLoading) "Thinking..." else "Smart Replies",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
        items(replies.size, key = { "reply_$it" }) { idx ->
            val suggestion = replies[idx]
            FilterChip(
                selected = false,
                onClick = { onSelectReply(suggestion) },
                label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color(0xD8151B2E),
                    labelColor = Color(0xFFE0F2FE)
                ),
                border = BorderStroke(0.8.dp, NeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("smart_reply_chip_$idx")
            )
        }
    }
}

@Composable
private fun ChatPollBubbleContent(
    message: ChatMessage,
    myUid: String,
    onVoteOption: (Int) -> Unit
) {
    val totalVotes = message.pollVotes.size
    val myVote = message.pollVotes[myUid]
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_poll_${message.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Rounded.Poll, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
            Text(
                text = message.pollQuestion,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        message.pollOptions.forEachIndexed { idx, optionText ->
            val optionVotes = message.pollVotes.values.count { it == idx }
            val ratio = if (totalVotes > 0) optionVotes.toFloat() / totalVotes.toFloat() else 0f
            val selectedByMe = myVote == idx
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.30f))
                    .border(
                        width = if (selectedByMe) 1.3.dp else 0.8.dp,
                        color = if (selectedByMe) NeonCyan else Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onVoteOption(idx) }
                    .testTag("poll_option_${message.id}_$idx")
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .fillMaxWidth(ratio.coerceIn(0f, 1f))
                        .background(
                            if (selectedByMe) NeonCyan.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f)
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selectedByMe) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Voted", tint = NeonCyan, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedByMe) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (totalVotes > 0) "${(ratio * 100).toInt()}% ($optionVotes)" else "0",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selectedByMe) NeonCyan else Color(0xFFA7B3CE)
                    )
                }
            }
        }
        Text(
            text = "$totalVotes total vote${if (totalVotes == 1) "" else "s"} • Tap to vote",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color(0xFF9FB4D6)
        )
    }
}

@Composable
private fun CreateChatPollDialog(
    onCreatePoll: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }

    val optionsList = listOf(opt1.trim(), opt2.trim(), opt3.trim()).filter { it.isNotBlank() }
    val valid = question.trim().isNotBlank() && optionsList.size >= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = { Text("Create Live Poll", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it.take(140) },
                    label = { Text("Poll Question") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("poll_question_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = opt1,
                    onValueChange = { opt1 = it.take(60) },
                    label = { Text("Option 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("poll_option_1_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonMagenta,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = opt2,
                    onValueChange = { opt2 = it.take(60) },
                    label = { Text("Option 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("poll_option_2_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonMagenta,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = opt3,
                    onValueChange = { opt3 = it.take(60) },
                    label = { Text("Option 3 (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("poll_option_3_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = { onCreatePoll(question.trim(), optionsList) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier.testTag("poll_send_button")
            ) {
                Text("Send Poll", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleMessageDialog(
    peerName: String,
    initialText: String,
    onSchedule: (String, Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf(initialText) }
    var selectedDelayMinutes by remember { mutableLongStateOf(5L) }
    var customTimestampMs by remember { mutableStateOf<Long?>(null) }

    val quickDelayOptions = listOf(
        1L to "1 min",
        5L to "5 min",
        15L to "15 min",
        30L to "30 min",
        60L to "1 hr",
        180L to "3 hrs",
        720L to "12 hrs"
    )

    val effectiveDeliverAt = customTimestampMs ?: (System.currentTimeMillis() + selectedDelayMinutes * 60_000L)
    val previewTimeLabel = remember(effectiveDeliverAt) {
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(effectiveDeliverAt))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NeonCyan)
                Column {
                    Text("Schedule Message", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("To $peerName", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(1000) },
                    label = { Text("Message to deliver automatically") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_message_text_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Text(
                    text = "Quick Delivery Delay",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickDelayOptions.forEach { (mins, label) ->
                        val isSelected = customTimestampMs == null && selectedDelayMinutes == mins
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                customTimestampMs = null
                                selectedDelayMinutes = mins
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.24f),
                                selectedLabelColor = NeonCyan
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("schedule_preset_$mins")
                        )
                    }
                }

                Surface(
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = effectiveDeliverAt
                        }
                        android.app.TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                val picked = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                                    set(Calendar.MINUTE, minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                if (picked.timeInMillis <= System.currentTimeMillis() + 30_000L) {
                                    picked.add(Calendar.DAY_OF_YEAR, 1)
                                }
                                customTimestampMs = picked.timeInMillis
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            false
                        ).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("schedule_custom_time_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Scheduled Delivery Time", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(previewTimeLabel, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = NeonCyan)
                        }
                        Text("Pick Time", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = NeonMagenta)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = text.trim().isNotBlank(),
                onClick = { onSchedule(text.trim(), effectiveDeliverAt) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("schedule_confirm_button")
            ) {
                Text("Schedule Send", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun PendingScheduledMessagesDialog(
    peerName: String,
    records: List<ScheduledMessageRecord>,
    onSendNow: (ScheduledMessageRecord) -> Unit,
    onCancel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NeonCyan)
                Text("Scheduled Queue ($peerName)", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (records.isEmpty()) {
                    Text("No scheduled messages pending.", color = TextSecondary)
                } else {
                    records.forEach { rec ->
                        val timeText = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(Date(rec.scheduledAt))
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(rec.text, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("Sends at $timeText", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { onCancel(rec.id) },
                                        modifier = Modifier.testTag("cancel_scheduled_${rec.id}")
                                    ) {
                                        Text("Cancel", color = NeonDanger)
                                    }
                                    TextButton(
                                        onClick = { onSendNow(rec) },
                                        modifier = Modifier.testTag("send_now_scheduled_${rec.id}")
                                    ) {
                                        Text("Send Now", color = NeonMint, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = NeonCyan)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ContactAlertStyleDialog(
    peerName: String,
    currentStyle: ContactAlertStyle?,
    onSave: (edgeColorId: String, vibrationId: String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedColor by remember(currentStyle) {
        mutableStateOf(ContactEdgeColorPreset.fromId(currentStyle?.edgeColorId))
    }
    var selectedVibration by remember(currentStyle) {
        mutableStateOf(ContactVibrationPreset.fromId(currentStyle?.vibrationId))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = NeonMagenta)
                Column {
                    Text("VIP Light & Vibration", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Custom alert for $peerName", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edge Lighting Color",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ContactEdgeColorPreset.entries.forEach { preset ->
                        val active = selectedColor == preset
                        val pColor = Color(preset.primaryArgb.toInt())
                        val sColor = Color(preset.secondaryArgb.toInt())
                        Surface(
                            onClick = { selectedColor = preset },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) pColor.copy(alpha = 0.22f) else GlassSurface,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                brush = Brush.horizontalGradient(listOf(pColor, sColor))
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("vip_color_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(pColor, sColor)))
                                )
                                Text(
                                    text = preset.label,
                                    color = if (active) Color.White else TextSecondary,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = GlassBorderLight)

                Text(
                    text = "Vibration Rhythm (Tap to Preview)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContactVibrationPreset.entries.forEach { vib ->
                        val active = selectedVibration == vib
                        Surface(
                            onClick = {
                                selectedVibration = vib
                                CallRingtoneManager.previewCustomVibration(context, vib)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) NeonMagenta.copy(alpha = 0.20f) else GlassSurface,
                            border = BorderStroke(1.dp, if (active) NeonMagenta else GlassBorderLight.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("vip_vib_${vib.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Vibration,
                                        contentDescription = null,
                                        tint = if (active) NeonMagenta else NeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = vib.label,
                                        color = TextPrimary,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                                if (active) {
                                    Text("SELECTED", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedColor.id, selectedVibration.id) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("vip_alert_save_button")
            ) {
                Text("Save VIP Alert", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (currentStyle != null) {
                    TextButton(onClick = onReset) {
                        Text("Reset", color = NeonOrange)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        }
    )
}

