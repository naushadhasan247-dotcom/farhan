package com.arshfaris.xflox.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.Alignment
import com.arshfaris.xflox.model.formatCompactCount
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.arshfaris.xflox.ads.AdManager
import com.arshfaris.xflox.model.effectiveXfxId
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.ui.components.Cyber3DNeonBadge
import com.arshfaris.xflox.ui.components.CyberGlassPillToggle
import com.arshfaris.xflox.ui.components.FollowedByFounderBadge
import com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.FounderTitlePill
import com.arshfaris.xflox.ui.components.FullScreenMediaViewerDialog
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.GlowingVipTickBadge
import com.arshfaris.xflox.ui.components.GradientHeaderTitle
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.IridescentChromePalette
import com.arshfaris.xflox.ui.components.IridescentChromePillButton
import com.arshfaris.xflox.ui.components.IridescentLiquidChromeAvatarRing
import com.arshfaris.xflox.ui.components.IridescentLiquidWavePodRow
import com.arshfaris.xflox.ui.components.IridescentObsidianBackdrop
import com.arshfaris.xflox.ui.components.IridescentObsidianCard
import com.arshfaris.xflox.ui.components.IridescentSmokedGlassPillButton
import com.arshfaris.xflox.ui.components.MediaViewerPayload
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.OrganicTelemetryPodData
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.isFounderAdminEmail
import com.arshfaris.xflox.ui.components.isFounderAdminProfile
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel

@Composable
fun ProfileSettingsScreen(
    viewModel: XfloxViewModel,
    onSignOut: () -> Unit,
    onOpenChat: (String) -> Unit = {},
    onOpenAccountSwitcher: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val profile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val floxers by viewModel.floxers.collectAsStateWithLifecycle()
    val floxing by viewModel.floxing.collectAsStateWithLifecycle()
    val feedPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    val closeFriends by viewModel.closeFriends.collectAsStateWithLifecycle()
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val secretMediaVaultState by viewModel.secretMediaVaultState.collectAsStateWithLifecycle()
    val isAdminUser by viewModel.isAdminUser.collectAsStateWithLifecycle()
    val myApps by viewModel.myApps.collectAsStateWithLifecycle()
    val founderFloxingUids by viewModel.founderFloxingUids.collectAsStateWithLifecycle()
    val profileVisitors by viewModel.profileVisitors.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshProfileVisitors()
    }

    val myPosts = remember(feedPosts, profile.uid) {
        feedPosts.filter { it.authorUid == profile.uid }
    }
    val myReels = remember(reels, profile.uid) {
        reels.filter { it.authorUid == profile.uid }
    }

    var showAllSettings by remember { mutableStateOf(false) }
    var selectedProfileTab by remember { mutableStateOf(0) } // 0 = Posts, 1 = Reels, 2 = Saved
    var selectedCollectionFilter by remember { mutableStateOf("All") }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var showStoryCreator by remember { mutableStateOf(false) }
    var activeMediaViewer by remember { mutableStateOf<MediaViewerPayload?>(null) }
    var showCloseFriendsDialog by remember { mutableStateOf(false) }
    var showStoryPrivacyDialog by remember { mutableStateOf(false) }
    var showProfileVisitorsDialog by remember { mutableStateOf(false) }
    var showVipAlertsSheet by remember { mutableStateOf(false) }
    var vipPickerTarget by remember { mutableStateOf<com.arshfaris.xflox.model.UserProfile?>(null) }
    var showVaultSettings by remember { mutableStateOf(false) }
    var showSecurityShield by remember { mutableStateOf(false) }
    var showActiveDevicesDialog by remember { mutableStateOf(false) }
    var showSecretMediaVault by remember { mutableStateOf(false) }
    val securityManager = remember(context) { com.arshfaris.xflox.security.AntiHackSecurityManager(context) }
    val securitySessionStore = remember(context) { com.arshfaris.xflox.data.SupabaseSessionStore(context) }
    var currentAccessToken by remember { mutableStateOf("") }
    LaunchedEffect(showSecurityShield) {
        if (showSecurityShield) {
            currentAccessToken = securitySessionStore.loadSession()?.accessToken.orEmpty()
        }
    }
    val securityShieldState by remember(securityManager, viewModel.currentUserId) {
        securityManager.observeSecurityShield(viewModel.currentUserId)
    }.collectAsStateWithLifecycle(initialValue = com.arshfaris.xflox.security.SecurityShieldState())
    var showAppDisguiseDialog by remember { mutableStateOf(false) }
    var showBackupPassphraseDialog by remember { mutableStateOf(false) }
    var isExportBackupFlow by remember { mutableStateOf(true) }
    var isBackupWorking by remember { mutableStateOf(false) }
    var backupDialogError by remember { mutableStateOf<String?>(null) }
    var pendingBackupPassphrase by remember { mutableStateOf<String?>(null) }
    var pendingRestoreBytes by remember { mutableStateOf<ByteArray?>(null) }
    var backupStatusNote by remember { mutableStateOf<String?>(null) }
    val settingsScope = rememberCoroutineScope()

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { targetUri ->
        val passphrase = pendingBackupPassphrase
        pendingBackupPassphrase = null
        if (targetUri == null || passphrase.isNullOrBlank()) {
            showBackupPassphraseDialog = false
            return@rememberLauncherForActivityResult
        }
        settingsScope.launch {
            isBackupWorking = true
            backupDialogError = null
            val res = viewModel.exportEncryptedChatBackup(passphrase)
            res.fold(
                onSuccess = { (bytes, count) ->
                    val writeOk = runCatching {
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                                out.write(bytes)
                                out.flush()
                            } ?: error("Unable to open destination file")
                        }
                    }
                    writeOk.onSuccess {
                        backupStatusNote = "Encrypted backup saved ($count messages)"
                        showBackupPassphraseDialog = false
                    }.onFailure { err ->
                        backupDialogError = err.localizedMessage ?: "Failed to write backup file"
                    }
                },
                onFailure = { err ->
                    backupDialogError = err.localizedMessage ?: "Failed to encrypt backup"
                }
            )
            isBackupWorking = false
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { sourceUri ->
        if (sourceUri == null) return@rememberLauncherForActivityResult
        settingsScope.launch {
            val readRes = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                        ?: error("Unable to read backup file")
                }
            }
            readRes.onSuccess { bytes ->
                pendingRestoreBytes = bytes
                isExportBackupFlow = false
                backupDialogError = null
                showBackupPassphraseDialog = true
            }.onFailure { err ->
                backupStatusNote = err.localizedMessage ?: "Could not open backup file"
            }
        }
    }
    var showXaiAssistant by remember { mutableStateOf(false) }
    var showLiveSupportChat by remember { mutableStateOf(false) }
    var showMyAppsStore by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf<ActiveSettingsSheet?>(null) }
    var connectionsSheetMode by remember { mutableStateOf<ConnectionsSheetMode?>(null) }
    var inspectedUserUid by remember { mutableStateOf<String?>(null) }

    val hasAnyProfileOverlayOpen = showAdminPanel ||
        showEditDialog ||
        activeSheet != null ||
        showSecurityShield ||
        showActiveDevicesDialog ||
        showVaultSettings ||
        showSecretMediaVault ||
        showAppDisguiseDialog ||
        showCloseFriendsDialog ||
        showStoryPrivacyDialog ||
        showProfileVisitorsDialog ||
        showVipAlertsSheet ||
        showXaiAssistant ||
        showLiveSupportChat ||
        showMyAppsStore ||
        showStoryCreator ||
        activeMediaViewer != null ||
        connectionsSheetMode != null ||
        inspectedUserUid != null ||
        showAllSettings

    BackHandler(enabled = hasAnyProfileOverlayOpen) {
        when {
            activeMediaViewer != null -> activeMediaViewer = null
            showAdminPanel -> showAdminPanel = false
            showEditDialog -> showEditDialog = false
            activeSheet != null -> activeSheet = null
            showSecurityShield -> showSecurityShield = false
            showActiveDevicesDialog -> showActiveDevicesDialog = false
            showVaultSettings -> showVaultSettings = false
            showSecretMediaVault -> showSecretMediaVault = false
            showAppDisguiseDialog -> showAppDisguiseDialog = false
            showCloseFriendsDialog -> showCloseFriendsDialog = false
            showStoryPrivacyDialog -> showStoryPrivacyDialog = false
            showProfileVisitorsDialog -> showProfileVisitorsDialog = false
            showVipAlertsSheet -> showVipAlertsSheet = false
            showXaiAssistant -> showXaiAssistant = false
            showLiveSupportChat -> showLiveSupportChat = false
            showMyAppsStore -> showMyAppsStore = false
            showStoryCreator -> showStoryCreator = false
            inspectedUserUid != null -> inspectedUserUid = null
            connectionsSheetMode != null -> connectionsSheetMode = null
            showAllSettings -> {
                showAllSettings = false
                showSearchBar = false
                searchQuery = ""
            }
        }
    }

    fun matchesQuery(title: String, subtitle: String = ""): Boolean {
        if (searchQuery.isBlank()) return true
        return title.contains(searchQuery, ignoreCase = true) ||
            subtitle.contains(searchQuery, ignoreCase = true)
    }

    fun shareProfileInvite() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Join me on X Flox (${profile.handle.ifBlank { profile.shortCode }}) for mutual-follow encrypted chats, 24h Stories & HD calls!"
            )
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share X Flox Profile"))
    }

    val isOwnerProfile = isFounderAdminProfile(profile) || isAdminUser
    val isFollowedByFounder = !isOwnerProfile && profile.uid in founderFloxingUids
    val animatedObsidianBg by animateColorAsState(
        targetValue = if (!showAllSettings) IridescentChromePalette.ObsidianBgTop.copy(alpha = 0.88f) else Color.Transparent,
        animationSpec = tween(durationMillis = 420),
        label = "ownProfileObsidianBg"
    )
    val animatedHeaderAccent by animateColorAsState(
        targetValue = if (!showAllSettings) IridescentChromePalette.TextCrisp else TextPrimary,
        animationSpec = tween(durationMillis = 420),
        label = "ownProfileGoldHeader"
    )

    CosmicBackdrop(
        modifier = Modifier.fillMaxSize(),
        allowCustomWallpaper = showAllSettings
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(animatedObsidianBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (!showAllSettings) {
                IridescentObsidianBackdrop(modifier = Modifier.fillMaxSize())
            }
            if (!showAllSettings) {
            // Instagram-inspired Clean Profile View with Explicit Settings Gear & Arrow
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile Top Bar: [+] | username ⌄ | [Settings Gear]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { showStoryCreator = true },
                        modifier = Modifier.testTag("profile_top_add_story")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, GlassBorderLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add story",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenAccountSwitcher() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("profile_username_switcher_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val rawHandle = profile.handle.trim().removePrefix("@")
                            .ifBlank { profile.displayName.ifBlank { profile.shortCode } }
                        Text(
                            text = "@$rawHandle",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = animatedHeaderAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isOwnerProfile) {
                            FounderCrownVerifiedBadge(size = 18.dp)
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = if (isOwnerProfile) ObsidianGoldPalette.GoldPrimary else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Prominent glowing Settings Icon Button to reveal ALL settings
                    IconButton(
                        onClick = { showAllSettings = true },
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = NeonCyan,
                                    spotColor = NeonMagenta
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(NeonCyan.copy(alpha = 0.25f), NeonMagenta.copy(alpha = 0.28f))
                                    )
                                )
                                .border(
                                    1.2.dp,
                                    Brush.linearGradient(listOf(NeonCyan, NeonMagenta)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open all settings",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Soft 3D Dark-Obsidian Frosted Glass Profile Hero Card
                IridescentObsidianCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    borderWidth = 1.25.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clickable { showStoryCreator = true },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isOwnerProfile) {
                                    FounderAnimatedGoldAvatarRing(avatarSize = 76.dp) {
                                        UserAvatar(
                                            photoUrl = profile.photoUrl,
                                            displayName = profile.displayName,
                                            size = 76.dp
                                        )
                                    }
                                } else {
                                    IridescentLiquidChromeAvatarRing(avatarSize = 76.dp) {
                                        UserAvatar(
                                            photoUrl = profile.photoUrl,
                                            displayName = profile.displayName,
                                            size = 76.dp
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(IridescentChromePalette.ChromeLinearBrush)
                                        .border(2.dp, IridescentChromePalette.ObsidianBgTop, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add story",
                                        tint = Color(0xFF060811),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = profile.displayName.ifBlank { "X Flox User" },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        ),
                                        color = IridescentChromePalette.TextCrisp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isOwnerProfile) {
                                        FounderCrownVerifiedBadge(size = 18.dp)
                                    } else if (profile.isVipActive) {
                                        GlowingVipTickBadge(size = 18.dp)
                                    } else if (profile.faceVerified) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified Blue Tick",
                                            tint = Color(0xFF38BDF8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (isOwnerProfile) {
                                    FounderTitlePill()
                                } else if (isFollowedByFounder) {
                                    FollowedByFounderBadge()
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val xfxIdLabel = profile.effectiveXfxId
                                    Surface(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(xfxIdLabel))
                                            viewModel.postStatusMessage("Copied $xfxIdLabel")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xB80E1220),
                                        border = BorderStroke(1.dp, IridescentChromePalette.ChromeSubtleBorderBrush),
                                        modifier = Modifier
                                            .heightIn(min = 32.dp)
                                            .testTag("copy_id_button")
                                    ) {
                                        Text(
                                            text = "XFX ID: $xfxIdLabel  •  ${com.arshfaris.xflox.model.tr("Copy")}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = IridescentChromePalette.ChromeCyan,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = prefs.accountType.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = IridescentChromePalette.ChromeMagenta
                                    )
                                }
                            }
                        }

                        if (profile.bio.isNotBlank()) {
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IridescentChromePalette.TextSoft
                            )
                        }
                    }
                }

                // 3 Curved Organic Telemetry Pods connected by Liquid-Chrome Silk Wave (keeping floxers/floxing!)
                val totalFloxersText = formatCompactCount(
                    viewModel.totalFloxersFor(
                        user = profile,
                        realFloxersOverride = floxers.size
                    )
                )
                val totalFloxingText = formatCompactCount(
                    viewModel.totalFloxingFor(
                        user = profile,
                        localFloxingCount = floxing.size
                    )
                )
                IridescentLiquidWavePodRow(
                    pods = listOf(
                        OrganicTelemetryPodData(
                            label = "POSTS",
                            value = formatCompactCount(myPosts.size + myReels.size),
                            accent = IridescentChromePalette.ChromeCyan,
                            testTag = "profile_posts_stat",
                            onClick = { selectedProfileTab = 0 }
                        ),
                        OrganicTelemetryPodData(
                            label = "FLOXERS",
                            value = totalFloxersText,
                            accent = IridescentChromePalette.ChromeViolet,
                            testTag = "profile_floxers_button",
                            onClick = { connectionsSheetMode = ConnectionsSheetMode.FOLLOWERS }
                        ),
                        OrganicTelemetryPodData(
                            label = "FLOXING",
                            value = totalFloxingText,
                            accent = IridescentChromePalette.ChromeMagenta,
                            testTag = "profile_floxing_button",
                            onClick = { connectionsSheetMode = ConnectionsSheetMode.FOLLOWING }
                        )
                    )
                )

                // Action Buttons Row: Edit Profile (Iridescent Chrome Pill) | Share Profile (Smoked Glass) | Views | Settings ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IridescentChromePillButton(
                        text = com.arshfaris.xflox.model.tr("Edit profile"),
                        onClick = { showEditDialog = true },
                        modifier = Modifier.weight(1f),
                        testTag = "edit_profile_button"
                    )

                    IridescentSmokedGlassPillButton(
                        text = com.arshfaris.xflox.model.tr("Share profile"),
                        onClick = { shareProfileInvite() },
                        modifier = Modifier.weight(1f),
                        testTag = "share_profile_button"
                    )

                    OutlinedButton(
                        onClick = { showProfileVisitorsDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_visitors_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NeonGold.copy(alpha = 0.12f)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Profile Visitors",
                            tint = NeonGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCompactCount(profileVisitors.size),
                            color = NeonGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { showAllSettings = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_settings_arrow_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NeonCyan.copy(alpha = 0.14f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "All Settings",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Rewarded-Ad-Powered Glowing Yellow VIP Tick Card
                VipYellowTickCard(
                    vipUntilMs = profile.vipUntil,
                    viewModel = viewModel,
                    testTag = "profile_get_vip_card"
                )

                // Quick Shortcut Banner to Full Settings
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAllSettings = true }
                        .testTag("settings_shortcut_card"),
                    cornerRadius = 16.dp,
                    borderBrush = Brush.horizontalGradient(
                        listOf(NeonCyan.copy(alpha = 0.4f), NeonMagenta.copy(alpha = 0.4f))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Cyber3DNeonBadge(
                            icon = Icons.Rounded.Shield,
                            accent = NeonCyan
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "All Settings & Privacy",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Vault Lock, XAI, Data Saver, Help & Log Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open settings",
                            tint = NeonCyan
                        )
                    }
                }

                // Close Friends Quick Manager Card
                val closeFriendAccent = Color(0xFF10B981)
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCloseFriendsDialog = true }
                        .testTag("manage_close_friends_button"),
                    cornerRadius = 16.dp,
                    borderBrush = Brush.horizontalGradient(
                        listOf(closeFriendAccent.copy(alpha = 0.55f), NeonCyan.copy(alpha = 0.4f))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Cyber3DNeonBadge(
                            icon = Icons.Rounded.Star,
                            accent = closeFriendAccent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Close Friends List",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "${closeFriends.size} close friend${if (closeFriends.size == 1) "" else "s"} • Private green story ring",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Manage Close Friends",
                            tint = closeFriendAccent
                        )
                    }
                }

                // My Apps • App Store Quick Card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMyAppsStore = true }
                        .testTag("profile_my_apps_button"),
                    cornerRadius = 16.dp,
                    borderBrush = Brush.horizontalGradient(
                        listOf(NeonCyan.copy(alpha = 0.6f), NeonMagenta.copy(alpha = 0.55f))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Cyber3DNeonBadge(
                            icon = Icons.Rounded.Storefront,
                            accent = NeonCyan
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "My Apps • App Store",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = if (myApps.isEmpty()) {
                                    "Creator apps & instant APK installer"
                                } else {
                                    "${myApps.size} app${if (myApps.size == 1) "" else "s"} available • Tap to browse"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open My Apps Store",
                            tint = NeonCyan
                        )
                    }
                }

                // Posts / Reels / Saved Switcher Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    ProfileMediaTab(
                        icon = Icons.Rounded.GridOn,
                        label = "Posts",
                        selected = selectedProfileTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedProfileTab = 0 }
                    )
                    ProfileMediaTab(
                        icon = Icons.Rounded.Movie,
                        label = "Reels",
                        selected = selectedProfileTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedProfileTab = 1 }
                    )
                    ProfileMediaTab(
                        icon = Icons.Rounded.Bookmark,
                        label = "Saved",
                        selected = selectedProfileTab == 2,
                        modifier = Modifier.weight(1f).testTag("profile_tab_saved"),
                        onClick = { selectedProfileTab = 2 }
                    )
                }

                val collectionNames = remember(savedItems) {
                    listOf("All") + savedItems.values.map { it.collectionName }.filter { it.isNotBlank() }.distinct().sorted()
                }
                if (selectedProfileTab == 2 && savedItems.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(collectionNames, key = { it }) { col ->
                            val selected = col == selectedCollectionFilter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCollectionFilter = col },
                                label = { Text(col) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = GlassSurface,
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                    labelColor = TextSecondary,
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }
                }

                // 3-Column Media Grid (Real user posts, reels & saved collections)
                val postLookup = remember(feedPosts) { feedPosts.associateBy { it.id } }
                val reelLookup = remember(reels) { reels.associateBy { it.id } }
                val gridItems = when (selectedProfileTab) {
                    0 -> myPosts.map { Triple(it.id, it.mediaUrl, it.isVideo) }
                    1 -> myReels.map { Triple(it.id, it.videoUrl, true) }
                    else -> {
                        val filteredSaved = savedItems.values
                            .filter { selectedCollectionFilter == "All" || it.collectionName == selectedCollectionFilter }
                            .sortedByDescending { it.savedAt }
                        filteredSaved.mapNotNull { item ->
                            if (item.isReel) {
                                reelLookup[item.id]?.let { Triple(it.id, it.videoUrl, true) }
                            } else {
                                postLookup[item.id]?.let { Triple(it.id, it.mediaUrl, it.isVideo) }
                            }
                        }
                    }
                }

                if (gridItems.isEmpty()) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when (selectedProfileTab) {
                                    0 -> Icons.Rounded.GridOn
                                    1 -> Icons.Rounded.Movie
                                    else -> Icons.Rounded.Bookmark
                                },
                                contentDescription = null,
                                tint = NeonMagenta.copy(alpha = 0.8f),
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = when (selectedProfileTab) {
                                    0 -> "No posts yet"
                                    1 -> "No reels yet"
                                    else -> "No saved items yet"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = if (selectedProfileTab == 2) {
                                    "Tap the bookmark icon on any post or reel to organize your Collections."
                                } else {
                                    "Use the + orb below to capture and share your first moment."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        gridItems.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowItems.forEach { (_, mediaUrl, isVideo) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(0.5.dp, GlassBorderLight.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                            .clickable(enabled = mediaUrl.isNotBlank()) {
                                                activeMediaViewer = MediaViewerPayload(
                                                    url = mediaUrl,
                                                    isVideo = isVideo,
                                                    title = profile.displayName.ifBlank { profile.handle }
                                                )
                                            }
                                    ) {
                                        AsyncImage(
                                            model = mediaUrl,
                                            contentDescription = if (isVideo) "User video post" else "User photo post",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (isVideo) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.55f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Holographic Liquid-Glass Split-Pane Settings Screen (18% Rotary Command Dial | 82% Floating Capsules)
            SettingsSplitPaneContent(
                context = context,
                viewModel = viewModel,
                profile = profile,
                prefs = prefs,
                vaultState = vaultState,
                secretMediaVaultState = secretMediaVaultState,
                securityShieldState = securityShieldState,
                floxersCount = viewModel.totalFloxersFor(user = profile, realFloxersOverride = floxers.size).toInt(),
                floxingCount = viewModel.totalFloxingFor(user = profile, localFloxingCount = floxing.size).toInt(),
                visitorsCount = profileVisitors.size,
                myApps = myApps,
                isAdminUser = isAdminUser,
                isOwnerProfile = isOwnerProfile,
                showSearchBar = showSearchBar,
                searchQuery = searchQuery,
                backupStatusNote = backupStatusNote,
                onBackToProfile = {
                    showAllSettings = false
                    showSearchBar = false
                    searchQuery = ""
                },
                onToggleSearch = {
                    showSearchBar = !showSearchBar
                    if (!showSearchBar) searchQuery = ""
                },
                onSearchQueryChange = { searchQuery = it },
                onOpenEditProfile = { showEditDialog = true },
                onOpenAdminPanel = { showAdminPanel = true },
                onOpenSecurityShield = { showSecurityShield = true },
                onOpenActiveDevices = { showActiveDevicesDialog = true },
                onOpenVaultSettings = { showVaultSettings = true },
                onOpenSecretMediaVault = { showSecretMediaVault = true },
                onOpenAppDisguise = { showAppDisguiseDialog = true },
                onOpenStoryPrivacy = { showStoryPrivacyDialog = true },
                onOpenProfileVisitors = { showProfileVisitorsDialog = true },
                onOpenVipAlerts = { showVipAlertsSheet = true },
                onOpenActiveSheet = { sheet -> activeSheet = sheet },
                onExportBackup = {
                    isExportBackupFlow = true
                    backupDialogError = null
                    showBackupPassphraseDialog = true
                },
                onRestoreBackup = {
                    openBackupLauncher.launch(arrayOf("*/*"))
                },
                onOpenXai = { showXaiAssistant = true },
                onOpenMyApps = { showMyAppsStore = true },
                onOpenAccountSwitcher = onOpenAccountSwitcher,
                onSignOut = onSignOut
            )
        }
        }
    }

    if (showStoryPrivacyDialog) {
        StoryPrivacyDialog(
            viewModel = viewModel,
            onDismiss = { showStoryPrivacyDialog = false }
        )
    }
    if (showProfileVisitorsDialog) {
        ProfileVisitorsDialog(
            viewModel = viewModel,
            onSelectVisitor = { visitorUid ->
                showProfileVisitorsDialog = false
                inspectedUserUid = visitorUid
            },
            onDismiss = { showProfileVisitorsDialog = false }
        )
    }

    if (showEditDialog) {
        EditProfileDialog(viewModel = viewModel, onDismiss = { showEditDialog = false })
    }
    if (showStoryCreator) {
        StoryCreatorDialog(viewModel = viewModel, onDismiss = { showStoryCreator = false })
    }
    if (showActiveDevicesDialog) {
        ActiveDevicesDialog(
            viewModel = viewModel,
            onDismiss = { showActiveDevicesDialog = false }
        )
    }
    if (showSecurityShield) {
        SecurityShieldDashboardDialog(
            userId = viewModel.currentUserId,
            accessToken = currentAccessToken,
            onPanicLocked = { notice ->
                showSecurityShield = false
                viewModel.postStatusMessage(notice)
                onSignOut()
            },
            onDismiss = { showSecurityShield = false }
        )
    }
    if (showVaultSettings) {
        ChatLockVaultSettingsDialog(
            viewModel = viewModel,
            onDismiss = { showVaultSettings = false }
        )
    }
    if (showSecretMediaVault) {
        SecretMediaVaultDialog(
            viewModel = viewModel,
            onDismiss = { showSecretMediaVault = false }
        )
    }
    if (showAppDisguiseDialog) {
        AppDisguiseDialog(
            currentModeId = prefs.appDisguiseModeId,
            onSelectMode = { mode -> viewModel.setAppDisguiseMode(mode) },
            onDismiss = { showAppDisguiseDialog = false }
        )
    }
    if (showBackupPassphraseDialog) {
        BackupPassphraseDialog(
            isExport = isExportBackupFlow,
            isWorking = isBackupWorking,
            errorText = backupDialogError,
            onSubmit = { passphrase ->
                if (isExportBackupFlow) {
                    pendingBackupPassphrase = passphrase
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                    exportBackupLauncher.launch("xflox_backup_$stamp.xfloxbak")
                } else {
                    val bytes = pendingRestoreBytes
                    if (bytes == null) {
                        backupDialogError = "No backup file selected"
                        return@BackupPassphraseDialog
                    }
                    settingsScope.launch {
                        isBackupWorking = true
                        backupDialogError = null
                        val res = viewModel.restoreEncryptedChatBackup(bytes, passphrase)
                        res.fold(
                            onSuccess = { restoredCount ->
                                backupStatusNote = "Restored $restoredCount messages from backup"
                                pendingRestoreBytes = null
                                showBackupPassphraseDialog = false
                            },
                            onFailure = { err ->
                                backupDialogError = err.localizedMessage ?: "Restore failed"
                            }
                        )
                        isBackupWorking = false
                    }
                }
            },
            onDismiss = {
                pendingBackupPassphrase = null
                pendingRestoreBytes = null
                backupDialogError = null
                showBackupPassphraseDialog = false
            }
        )
    }
    if (showXaiAssistant) {
        XaiSupportAssistantDialog(
            viewModel = viewModel,
            onOpenLiveSupport = {
                showXaiAssistant = false
                showLiveSupportChat = true
            },
            onDismiss = { showXaiAssistant = false }
        )
    }
    if (showLiveSupportChat) {
        LiveSupportChatDialog(
            viewModel = viewModel,
            threadUid = viewModel.currentUserId,
            onDismiss = { showLiveSupportChat = false }
        )
    }
    if (showMyAppsStore) {
        MyAppsStoreDialog(
            viewModel = viewModel,
            onDismiss = { showMyAppsStore = false }
        )
    }
    if (showAdminPanel && isAdminUser) {
        AdminControlCenterDialog(
            viewModel = viewModel,
            onDismiss = { showAdminPanel = false }
        )
    }
    if (showCloseFriendsDialog) {
        val candidateUsers = remember(allUsers, profile.uid) {
            allUsers.filter { it.uid != profile.uid && !it.isSuspended }
        }
        AlertDialog(
            onDismissRequest = { showCloseFriendsDialog = false },
            containerColor = com.arshfaris.xflox.ui.theme.GlassSurfaceElevated,
            title = { Text("Close Friends", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (candidateUsers.isEmpty()) {
                        Text(
                            text = "No users found",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    } else {
                        candidateUsers.forEach { user ->
                            val isSelected = user.uid in closeFriends
                            Surface(
                                onClick = { viewModel.toggleCloseFriend(user.uid) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Color(0xFF10B981).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF10B981) else GlassBorderLight.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UserAvatar(photoUrl = user.photoUrl, displayName = user.displayName, size = 36.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.displayName.ifBlank { "X Flox User" },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = user.handle.ifBlank { user.shortCode },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                                        contentDescription = if (isSelected) "In Close Friends" else "Add to Close Friends",
                                        tint = if (isSelected) Color(0xFF10B981) else TextSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCloseFriendsDialog = false }) {
                    Text("Done", color = NeonCyan)
                }
            }
        )
    }
    if (showVipAlertsSheet) {
        val candidateUsers = remember(allUsers, profile.uid) {
            allUsers.filter { it.uid != profile.uid && !it.isSuspended }
        }
        AlertDialog(
            onDismissRequest = { showVipAlertsSheet = false },
            containerColor = com.arshfaris.xflox.ui.theme.GlassSurfaceElevated,
            title = {
                Column {
                    Text("VIP Friend Light & Vibe", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Set custom edge light colors & vibrations per friend",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (candidateUsers.isEmpty()) {
                        Text(
                            text = "No friends available yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        candidateUsers.forEach { friend ->
                            val style = prefs.contactAlertStyles[friend.uid]
                            val edgePreset = style?.let { com.arshfaris.xflox.model.ContactEdgeColorPreset.fromId(it.edgeColorId) }
                            val vibPreset = style?.let { com.arshfaris.xflox.model.ContactVibrationPreset.fromId(it.vibrationId) }
                            val borderTint = edgePreset?.let { Color(it.primaryArgb.toInt()) } ?: GlassBorderLight.copy(alpha = 0.35f)
                            Surface(
                                onClick = { vipPickerTarget = friend },
                                shape = RoundedCornerShape(14.dp),
                                color = if (style != null) borderTint.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, borderTint),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UserAvatar(photoUrl = friend.photoUrl, displayName = friend.displayName, size = 36.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = friend.displayName.ifBlank { "X Flox User" },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (edgePreset != null && vibPreset != null) {
                                                "${edgePreset.label} • ${vibPreset.label}"
                                            } else {
                                                "Standard alert • Tap to customize"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (edgePreset != null) borderTint else TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Customize alert",
                                        tint = if (edgePreset != null) borderTint else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVipAlertsSheet = false }) {
                    Text("Done", color = NeonCyan)
                }
            }
        )
    }
    val vipTarget = vipPickerTarget
    if (vipTarget != null) {
        ContactAlertStyleDialog(
            peerName = vipTarget.displayName.ifBlank { "Friend" },
            currentStyle = prefs.contactAlertStyles[vipTarget.uid],
            onSave = { edgeColorId, vibrationId ->
                viewModel.setContactAlertStyle(vipTarget.uid, edgeColorId, vibrationId)
                vipPickerTarget = null
            },
            onReset = {
                viewModel.clearContactAlertStyle(vipTarget.uid)
                vipPickerTarget = null
            },
            onDismiss = { vipPickerTarget = null }
        )
    }
    val sheet = activeSheet
    if (sheet != null) {
        SettingsHubDialogHost(
            sheet = sheet,
            viewModel = viewModel,
            onOpenLiveSupport = { showLiveSupportChat = true },
            onOpenXai = { showXaiAssistant = true },
            onDismiss = { activeSheet = null }
        )
    }
    val openConnectionsMode = connectionsSheetMode
    if (openConnectionsMode != null) {
        FloxersFloxingSheet(
            targetUid = profile.uid,
            initialMode = openConnectionsMode,
            viewModel = viewModel,
            onSelectUserProfile = { clickedUid ->
                connectionsSheetMode = null
                inspectedUserUid = clickedUid
            },
            onDismiss = { connectionsSheetMode = null }
        )
    }
    val targetOtherUid = inspectedUserUid
    if (targetOtherUid != null) {
        OtherUserProfileDialog(
            targetUid = targetOtherUid,
            viewModel = viewModel,
            onOpenChat = { peerUid ->
                inspectedUserUid = null
                onOpenChat(peerUid)
            },
            onDismiss = { inspectedUserUid = null }
        )
    }

    val viewingMedia = activeMediaViewer
    if (viewingMedia != null) {
        FullScreenMediaViewerDialog(
            media = viewingMedia,
            onDismiss = { activeMediaViewer = null }
        )
    }
}

@Composable
internal fun VipYellowTickCard(
    vipUntilMs: Long,
    viewModel: XfloxViewModel,
    testTag: String
) {
    val context = LocalContext.current
    val activity = remember(context) {
        var c: android.content.Context? = context
        while (c is android.content.ContextWrapper) {
            if (c is android.app.Activity) break
            c = c.baseContext
        }
        c as? android.app.Activity
    }
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var adStatus by remember { mutableStateOf<String?>(null) }
    var isClaiming by remember { mutableStateOf(false) }

    LaunchedEffect(vipUntilMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            kotlinx.coroutines.delay(1_000L)
        }
    }

    val remainingMs = (vipUntilMs - nowMs).coerceAtLeast(0L)
    val isActive = remainingMs > 0L
    val remainingLabel = remember(remainingMs) {
        com.arshfaris.xflox.model.ProgressiveVipTickPolicy.formatActiveTimer(remainingMs)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFFFFD60A).copy(alpha = if (isActive) 0.90f else 0.55f),
                    NeonCyan.copy(alpha = 0.55f),
                    Color(0xFFFF9F1C).copy(alpha = 0.70f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xF2171204),
                            Color(0xED131826),
                            Color(0xF20B1020)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0x55FFD60A), Color(0x18FFD60A))
                            )
                        )
                        .border(1.dp, Color(0x88FFD60A), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    GlowingVipTickBadge(size = 24.dp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isActive) "Yellow Tick Active: $remainingLabel" else "Unlock Yellow Tick",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFFD60A)
                    )
                    Text(
                        text = if (isActive) {
                            "Watch another real video ad to add +1 day or +2 days"
                        } else {
                            "1st ad: 24h • 2nd ad: 48h • 3rd+: +1d / +2d each"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) NeonMint else TextSecondary
                    )
                }
            }
            if (!adStatus.isNullOrBlank()) {
                Text(
                    text = adStatus.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
            }
            androidx.compose.material3.Button(
                enabled = !isClaiming,
                onClick = {
                    val host = activity
                    if (host == null) {
                        adStatus = "Unable to open ad from this view"
                        return@Button
                    }
                    isClaiming = true
                    adStatus = "Loading rewarded video ad..."
                    AdManager.showFirstConfiguredRewarded(
                        activity = host,
                        onReward = {
                            adStatus = "Activating VIP Yellow Tick..."
                            viewModel.claimVipTickReward { res ->
                                isClaiming = false
                                adStatus = if (res.isSuccess) "VIP Yellow Tick unlocked!" else res.exceptionOrNull()?.localizedMessage
                            }
                        },
                        onStatus = { status ->
                            adStatus = status
                            if (!status.startsWith("Loading", ignoreCase = true)) {
                                isClaiming = false
                            }
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("${testTag}_watch_ad_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFFFD60A), Color(0xFFFF9F1C))),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            isClaiming -> "Loading Reward..."
                            isActive -> "Watch Ad to Extend VIP"
                            else -> "Watch Ad • Unlock Yellow Tick"
                        },
                        color = Color(0xFF1A1200),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = accent.copy(alpha = 0.14f),
                spotColor = accent.copy(alpha = 0.18f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xD90D1221),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.52f),
                    Color.White.copy(alpha = 0.12f),
                    Color(0xFFFFD60A).copy(alpha = 0.18f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 3.5.dp, height = 13.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(accent)
                )
                Text(
                    text = com.arshfaris.xflox.model.tr(title),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    ),
                    color = accent
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Cyber3DNeonBadge(icon = icon, accent = accent)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = com.arshfaris.xflox.model.tr(title),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Text(
                text = com.arshfaris.xflox.model.tr(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary.copy(alpha = 0.88f)
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = accent.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Cyber3DNeonBadge(icon = icon, accent = if (checked) accent else TextSecondary)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = com.arshfaris.xflox.model.tr(title),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Text(
                text = com.arshfaris.xflox.model.tr(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary.copy(alpha = 0.88f)
            )
        }
        CyberGlassPillToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            accentStart = accent,
            accentEnd = NeonGold,
            testTag = testTag
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.07f),
        thickness = 0.75.dp,
        modifier = Modifier.padding(horizontal = 18.dp)
    )
}

@Composable
private fun ProfileStatColumn(
    countText: String,
    label: String,
    testTag: String? = null,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (onClick != null) {
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                } else {
                    Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = countText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary
        )
        Text(
            text = com.arshfaris.xflox.model.tr(label),
            style = MaterialTheme.typography.labelSmall,
            color = if (onClick != null) NeonCyan else TextSecondary
        )
    }
}

@Composable
private fun ProfileMediaTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = com.arshfaris.xflox.model.tr(label),
                tint = if (selected) NeonCyan else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = com.arshfaris.xflox.model.tr(label),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TextPrimary else TextSecondary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    if (selected) Brush.horizontalGradient(listOf(NeonCyan, NeonMagenta))
                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                )
        )
    }
}
