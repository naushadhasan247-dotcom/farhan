package com.arshfaris.xflox.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arshfaris.xflox.ads.OwnerAdShieldMode
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.formatCompactCount
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.ui.components.GlowingVipTickBadge
import com.arshfaris.xflox.ui.components.GoldenCrownGlyph
import com.arshfaris.xflox.ui.components.IridescentChromePalette
import com.arshfaris.xflox.ui.components.IridescentLiquidWavePodRow
import com.arshfaris.xflox.ui.components.IridescentObsidianBackdrop
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.OrganicTelemetryPodData
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel

private val SovereignCarbonBg = Color(0xFF060811)
private val SovereignGlassCard = Color(0xE00C1020)
private val SovereignGold = Color(0xFFD946EF)
private val SovereignGoldSoft = Color(0xFFA855F7)
private val SovereignCyan = Color(0xFF00F5FF)
private val SovereignEmerald = Color(0xFF22C55E)

@Composable
fun SovereignAdminCoreDialog(
    viewModel: XfloxViewModel,
    onDismiss: () -> Unit
) {
    val isStrictAdmin = remember(viewModel) { viewModel.isStrictStoreAdmin() }
    if (!isStrictAdmin) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }

    LaunchedEffect(Unit) {
        viewModel.refreshAdminDashboard()
    }

    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val allReels by viewModel.reels.collectAsStateWithLifecycle()
    val adminSnapshot by viewModel.adminSnapshot.collectAsStateWithLifecycle()
    val banUpdatingUids by viewModel.banUpdatingUids.collectAsStateWithLifecycle()
    val floxerCountUpdatingUids by viewModel.floxerCountUpdatingUids.collectAsStateWithLifecycle()
    val isRealtimeConnected by viewModel.isSupabaseRealtimeConnected.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val updatePolicy by viewModel.appUpdateConfig.collectAsStateWithLifecycle()
    val adWatchLogs by viewModel.adWatchLogs.collectAsStateWithLifecycle()
    val ownerProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()

    val adShieldMode = remember(prefs.ownerAdShieldMode) {
        OwnerAdShieldMode.fromKey(prefs.ownerAdShieldMode)
    }
    val selectedCrownLayout = remember(prefs.ownerCrownLayout) {
        com.arshfaris.xflox.ui.components.OwnerCrownLayout.fromKey(prefs.ownerCrownLayout)
    }

    // 0 = USERS | 1 = REELS STUDIO | 2 = MODERATION | 3 = VAULT | 4 = LIVE AD WATCHERS
    var activeTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var autoModerationEnabled by remember { mutableStateOf(true) }
    var reportBlockEnabled by remember { mutableStateOf(true) }

    var activeReplyThreadUid by remember { mutableStateOf<String?>(null) }
    var activeReplyTitle by remember { mutableStateOf<String?>(null) }
    var editingFloxersUser by remember { mutableStateOf<UserProfile?>(null) }
    var showPublishAppDialog by remember { mutableStateOf(false) }
    var directTargetUserIdInput by remember { mutableStateOf("") }

    // Reels Studio state
    var selectedReelVideoUri by remember { mutableStateOf<Uri?>(null) }
    var reelVideoUrl by remember { mutableStateOf("") }
    var reelCaption by remember { mutableStateOf("") }
    var reelMusicTitle by remember { mutableStateOf("") }
    var reelMusicArtist by remember { mutableStateOf("") }

    val reelVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedReelVideoUri = uri
            reelVideoUrl = ""
        }
    }

    val totalUsersCount = if (adminSnapshot.totalUsers > 0) adminSnapshot.totalUsers else allUsers.size
    val bannedUsersCount = if (adminSnapshot.totalUsers > 0) adminSnapshot.bannedUsers else allUsers.count { it.isSuspended }
    val activeUsersCount = (totalUsersCount - bannedUsersCount).coerceAtLeast(0)

    val filteredUsers = remember(allUsers, search) {
        if (search.isBlank()) allUsers
        else allUsers.filter { u ->
            u.displayName.contains(search, ignoreCase = true) ||
                u.handle.contains(search, ignoreCase = true) ||
                u.shortCode.contains(search, ignoreCase = true) ||
                u.uid.contains(search, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SovereignCarbonBg)
        ) {
            IridescentObsidianBackdrop(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Iridescent Crown Emblem, XFLOX SOVEREIGN, // OWNER PANEL
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(16.dp, CircleShape, ambientColor = SovereignCyan, spotColor = SovereignGold)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(SovereignCyan.copy(alpha = 0.24f), Color(0xFF141129))
                                )
                            )
                            .border(1.8.dp, IridescentChromePalette.ChromeSweepBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        GoldenCrownGlyph(modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "XFLOX SOVEREIGN",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp
                            ),
                            color = IridescentChromePalette.TextCrisp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SovereignCyan.copy(alpha = 0.16f), SovereignGold.copy(alpha = 0.16f))
                                    )
                                )
                                .border(1.dp, IridescentChromePalette.ChromeSubtleBorderBrush, RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isRealtimeConnected) SovereignEmerald else SovereignCyan)
                            )
                            Text(
                                text = "// OWNER PANEL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = IridescentChromePalette.ChromeIce,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.refreshAdminDashboard() },
                        modifier = Modifier.testTag("admin_refresh_button")
                    ) {
                        if (adminSnapshot.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SovereignCyan
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Sovereign Core", tint = SovereignCyan)
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("admin_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Sovereign Admin Panel", tint = TextPrimary)
                    }
                }

                // 3-Pod Organic Liquid-Chrome Silk Wave Telemetry Row (Real live Firebase / Supabase counts)
                IridescentLiquidWavePodRow(
                    pods = listOf(
                        OrganicTelemetryPodData(
                            label = "ACTIVE USERS",
                            value = formatCompactCount(activeUsersCount.toLong()),
                            accent = SovereignCyan
                        ),
                        OrganicTelemetryPodData(
                            label = "REELS LIVE",
                            value = formatCompactCount(allReels.size.toLong()),
                            accent = SovereignGold
                        ),
                        OrganicTelemetryPodData(
                            label = "AD SHIELD",
                            value = if (adShieldMode == OwnerAdShieldMode.ADS_OFF) "ADS OFF" else "LIVE",
                            accent = SovereignEmerald,
                            compactValue = true,
                            badgeIcon = Icons.Rounded.Shield
                        )
                    )
                )

                // Owner Ad Shield Bar (1-click toggle: LIVE ADS vs ADS OFF — real production AdMob only)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SovereignGlassCard,
                    border = BorderStroke(1.1.dp, IridescentChromePalette.ChromeSubtleBorderBrush),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = SovereignEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "OWNER AD SHIELD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = SovereignEmerald
                                )
                                Text(
                                    text = if (adShieldMode == OwnerAdShieldMode.ADS_OFF) {
                                        "Production ads paused • Hidden"
                                    } else {
                                        "Live production AdMob active"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SovereignShieldChip(
                                label = "LIVE ADS",
                                selected = adShieldMode == OwnerAdShieldMode.LIVE_ADS,
                                accent = SovereignCyan,
                                testTag = "owner_shield_test_ads",
                                onClick = { viewModel.setOwnerAdShieldMode(OwnerAdShieldMode.LIVE_ADS) }
                            )
                            SovereignShieldChip(
                                label = "ADS OFF",
                                selected = adShieldMode == OwnerAdShieldMode.ADS_OFF,
                                accent = SovereignGold,
                                testTag = "owner_shield_ads_off",
                                onClick = { viewModel.setOwnerAdShieldMode(OwnerAdShieldMode.ADS_OFF) }
                            )
                        }
                    }
                }

                // 5-Tab Floating Iridescent Pill Switcher: USERS | AD WATCHERS | REELS STUDIO | MOD | VAULT
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        0 to "USERS",
                        4 to "LIVE AD WATCHERS",
                        1 to "REELS STUDIO",
                        2 to "MOD",
                        3 to "VAULT"
                    )
                    items(tabs, key = { it.first }) { (tabIdx, title) ->
                        val selected = activeTab == tabIdx
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(
                                            listOf(SovereignCyan.copy(alpha = 0.28f), SovereignGold.copy(alpha = 0.30f))
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            listOf(Color(0xCC0D1120), Color(0xCC0D1120))
                                        )
                                    }
                                )
                                .border(
                                    width = if (selected) 1.3.dp else 1.dp,
                                    brush = if (selected) {
                                        IridescentChromePalette.ChromeBorderBrush
                                    } else {
                                        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.10f)))
                                    },
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .clickable { activeTab = tabIdx }
                                .padding(horizontal = 16.dp)
                                .testTag("sovereign_tab_$tabIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = if (selected) IridescentChromePalette.TextCrisp else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Tab Body
                when (activeTab) {
                    // 0 = USERS
                    0 -> {
                        SovereignGlassCard(borderColor = SovereignGold.copy(alpha = 0.55f)) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "1-CLICK USER ID SUSPEND / RESTORE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.6.sp
                                    ),
                                    color = SovereignGold
                                )
                                OutlinedTextField(
                                    value = directTargetUserIdInput,
                                    onValueChange = { directTargetUserIdInput = it },
                                    placeholder = { Text("Paste User UID, @handle, or XF-ID...", color = TextSecondary) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = dialogFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_direct_user_id_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SovereignActionButton(
                                        icon = Icons.Rounded.Block,
                                        label = "Suspend User",
                                        accent = NeonDanger,
                                        enabled = directTargetUserIdInput.isNotBlank(),
                                        modifier = Modifier.weight(1f),
                                        testTag = "admin_direct_suspend_button",
                                        onClick = { viewModel.toggleUserSuspended(directTargetUserIdInput, true) }
                                    )
                                    SovereignActionButton(
                                        icon = Icons.Rounded.CheckCircle,
                                        label = "Restore / Unsuspend",
                                        accent = SovereignEmerald,
                                        enabled = directTargetUserIdInput.isNotBlank(),
                                        modifier = Modifier.weight(1f),
                                        testTag = "admin_direct_restore_button",
                                        onClick = { viewModel.toggleUserSuspended(directTargetUserIdInput, false) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("Search @username, UID or XF-ID...", color = TextSecondary) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SovereignCyan) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = dialogFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_user_search_input")
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (filteredUsers.isEmpty()) {
                                item {
                                    SovereignGlassCard(borderColor = SovereignCyan.copy(alpha = 0.35f)) {
                                        Text(
                                            text = "No matching users found.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredUsers, key = { it.uid }) { user ->
                                    val isSelf = user.uid == viewModel.currentUserId
                                    val isUpdatingBan = user.uid in banUpdatingUids
                                    val handleLabel = user.handle.trim().removePrefix("@").ifBlank { "user" }
                                    val xfId = user.shortCode.ifBlank { "XF-${user.uid.take(5).uppercase()}" }

                                    SovereignGlassCard(
                                        borderColor = when {
                                            isSelf -> SovereignGold.copy(alpha = 0.65f)
                                            user.isSuspended -> NeonDanger.copy(alpha = 0.6f)
                                            else -> SovereignCyan.copy(alpha = 0.32f)
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                UserAvatar(photoUrl = user.photoUrl, displayName = user.displayName, size = 44.dp)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = user.displayName.ifBlank { "@$handleLabel" },
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = TextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        if (user.isVipActive) {
                                                            GlowingVipTickBadge(size = 15.dp)
                                                        }
                                                    }
                                                    Text(
                                                        text = "@$handleLabel • $xfId",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SovereignCyan,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(
                                                            when {
                                                                isSelf -> SovereignGold.copy(alpha = 0.16f)
                                                                user.isSuspended -> NeonDanger.copy(alpha = 0.18f)
                                                                else -> SovereignEmerald.copy(alpha = 0.16f)
                                                            }
                                                        )
                                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = when {
                                                            isSelf -> "OWNER"
                                                            user.isSuspended -> "BANNED"
                                                            else -> "ACTIVE"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Black
                                                        ),
                                                        color = when {
                                                            isSelf -> SovereignGold
                                                            user.isSuspended -> NeonDanger
                                                            else -> SovereignEmerald
                                                        }
                                                    )
                                                }
                                            }

                                            // 4 Action Buttons: Chat | Tick | Boost | Ban
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                SovereignActionButton(
                                                    icon = Icons.Rounded.ChatBubble,
                                                    label = "Chat",
                                                    accent = SovereignCyan,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "admin_chat_${user.uid}",
                                                    onClick = {
                                                        activeReplyThreadUid = user.uid
                                                        activeReplyTitle = "Support • @$handleLabel"
                                                    }
                                                )
                                                SovereignActionButton(
                                                    icon = Icons.Rounded.Verified,
                                                    label = if (user.isVipActive) "Revoke" else "Tick",
                                                    accent = SovereignGold,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "admin_grant_vip_${user.uid}",
                                                    onClick = {
                                                        if (user.isVipActive) {
                                                            viewModel.adminRevokeVip(user.uid)
                                                        } else {
                                                            viewModel.adminGrantVip24h(user.uid)
                                                        }
                                                    }
                                                )
                                                SovereignActionButton(
                                                    icon = Icons.Rounded.TrendingUp,
                                                    label = "Boost",
                                                    accent = SovereignEmerald,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "admin_edit_floxers_${user.uid}",
                                                    onClick = { editingFloxersUser = user }
                                                )
                                                SovereignActionButton(
                                                    icon = if (user.isSuspended) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                                    label = if (isSelf) "Owner" else if (isUpdatingBan) "..." else if (user.isSuspended) "Restore" else "Suspend",
                                                    accent = if (isSelf) SovereignGold else if (user.isSuspended) SovereignEmerald else NeonDanger,
                                                    enabled = !isSelf && !isUpdatingBan,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "admin_ban_button_${user.uid}",
                                                    onClick = { viewModel.toggleUserSuspended(user.uid, !user.isSuspended) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 1 = REELS STUDIO
                    1 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                SovereignGlassCard(borderColor = SovereignGold.copy(alpha = 0.55f)) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = SovereignGold)
                                            Text(
                                                text = "PUBLISH FEATURED REEL",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = SovereignGold
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                reelVideoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_pick_reel_video_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, SovereignCyan.copy(alpha = 0.65f))
                                        ) {
                                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = SovereignCyan)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = if (selectedReelVideoUri != null) "Video Selected (.mp4)" else "Pick .mp4 from Gallery",
                                                color = SovereignCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        OutlinedTextField(
                                            value = reelVideoUrl,
                                            onValueChange = { reelVideoUrl = it },
                                            label = { Text("Or Direct .mp4 Video URL") },
                                            singleLine = true,
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = dialogFieldColors(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_reel_url_input")
                                        )
                                        OutlinedTextField(
                                            value = reelCaption,
                                            onValueChange = { reelCaption = it },
                                            label = { Text("Caption & Hashtags") },
                                            minLines = 2,
                                            maxLines = 3,
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = dialogFieldColors(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_reel_caption_input")
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = reelMusicTitle,
                                                onValueChange = { reelMusicTitle = it },
                                                label = { Text("Music Tag") },
                                                singleLine = true,
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = dialogFieldColors(),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = reelMusicArtist,
                                                onValueChange = { reelMusicArtist = it },
                                                label = { Text("Artist") },
                                                singleLine = true,
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = dialogFieldColors(),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        val canPublish = !isBusy && (selectedReelVideoUri != null || reelVideoUrl.isNotBlank())
                                        Button(
                                            enabled = canPublish,
                                            onClick = {
                                                val pickedUri = selectedReelVideoUri
                                                val taggedCaption = reelCaption.trim().let { c ->
                                                    if (c.contains("#featured", ignoreCase = true)) c
                                                    else if (c.isBlank()) "#featured" else "$c #featured"
                                                }
                                                if (pickedUri != null) {
                                                    val music = if (reelMusicTitle.isNotBlank()) {
                                                        MusicAttachment(
                                                            title = reelMusicTitle.trim(),
                                                            artist = reelMusicArtist.trim(),
                                                            audioUrlOrUri = "",
                                                            isLocalFile = false
                                                        )
                                                    } else null
                                                    viewModel.uploadAndPublishReel(
                                                        videoUri = pickedUri,
                                                        caption = taggedCaption,
                                                        music = music,
                                                        onComplete = {
                                                            selectedReelVideoUri = null
                                                            reelVideoUrl = ""
                                                            reelCaption = ""
                                                            reelMusicTitle = ""
                                                            reelMusicArtist = ""
                                                        }
                                                    )
                                                } else {
                                                    viewModel.publishFeaturedReelFromUrl(
                                                        videoUrl = reelVideoUrl,
                                                        caption = taggedCaption,
                                                        musicTitle = reelMusicTitle,
                                                        musicArtist = reelMusicArtist,
                                                        onComplete = {
                                                            reelVideoUrl = ""
                                                            reelCaption = ""
                                                            reelMusicTitle = ""
                                                            reelMusicArtist = ""
                                                        }
                                                    )
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 50.dp)
                                                .testTag("admin_publish_featured_reel_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 50.dp)
                                                    .background(ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(14.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isBusy) "Publishing Reel..." else "PUBLISH TO SUPABASE",
                                                    color = Color(0xFF1A1200),
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "LIVE REELS (${allReels.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = SovereignCyan,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            items(allReels, key = { "admin_reel_${it.id}" }) { reel ->
                                SovereignGlassCard(borderColor = SovereignCyan.copy(alpha = 0.3f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = SovereignGold)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = reel.caption.ifBlank { "Featured Reel" },
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${reel.likes.size} likes • ${reel.authorName.ifBlank { "Creator" }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.adminDeleteReel(reel.id) },
                                            modifier = Modifier.testTag("admin_delete_reel_${reel.id}")
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete reel", tint = NeonDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2 = MODERATION
                    2 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                SovereignGlassCard(borderColor = SovereignEmerald.copy(alpha = 0.48f)) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Auto NSFW / Abuse Filter",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "Flags abusive messages, handles & spam automatically",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            Switch(
                                                checked = autoModerationEnabled,
                                                onCheckedChange = {
                                                    autoModerationEnabled = it
                                                    viewModel.adminToggleAutoModeration(it)
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedTrackColor = SovereignEmerald.copy(alpha = 0.45f),
                                                    checkedThumbColor = SovereignEmerald
                                                )
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Report & Block Active",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "${adminSnapshot.totalBlocks} active blocks logged",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            Switch(
                                                checked = reportBlockEnabled,
                                                onCheckedChange = { reportBlockEnabled = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedTrackColor = SovereignCyan.copy(alpha = 0.45f),
                                                    checkedThumbColor = SovereignCyan
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Text(
                                    text = "FLAGGED CONTENT QUEUE (${adminSnapshot.reports.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = NeonDanger
                                )
                            }

                            if (adminSnapshot.reports.isEmpty()) {
                                item {
                                    SovereignGlassCard(borderColor = SovereignEmerald.copy(alpha = 0.35f)) {
                                        Text(
                                            text = "Queue clean — zero flagged reports pending review.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SovereignEmerald,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(adminSnapshot.reports, key = { it.id }) { report ->
                                    SovereignGlassCard(borderColor = NeonDanger.copy(alpha = 0.5f)) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = report.reason.ifBlank { "Flagged Content" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeonDanger
                                            )
                                            if (report.details.isNotBlank()) {
                                                Text(
                                                    text = report.details,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextPrimary
                                                )
                                            }
                                            Text(
                                                text = "Reported UID: ${report.reportedUid}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3 = VAULT
                    3 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                SovereignGlassCard(borderColor = SovereignGold.copy(alpha = 0.6f)) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "OWNER VAULT & TEST CONTROLS",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = SovereignGold
                                        )
                                        Button(
                                            onClick = { viewModel.adminUnlockOwnerVipTestMode() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("vault_unlock_vip_test_mode"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .background(ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(14.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "1-Click Unlock VIP Yellow Tick (Test Mode)",
                                                    color = Color(0xFF1A1200),
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { showPublishAppDialog = true },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("admin_add_app_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, SovereignCyan.copy(alpha = 0.7f))
                                        ) {
                                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = SovereignCyan)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Publish App to My Apps Store", color = SovereignCyan, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                SovereignGlassCard(borderColor = SovereignCyan.copy(alpha = 0.4f)) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Security, contentDescription = null, tint = SovereignEmerald)
                                            Text(
                                                text = "SYSTEM STATUS",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                color = SovereignEmerald
                                            )
                                        }
                                        Text(
                                            text = "Realtime Sync: ${if (isRealtimeConnected) "CONNECTED" else "SYNCING"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Active Users: $activeUsersCount • Banned: $bannedUsersCount • Messages: ${adminSnapshot.totalMessages}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Active VIP: ${adminSnapshot.activeVipUsers} • VIP Ads Today: ${adminSnapshot.vipAdsToday}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SovereignGold
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = SovereignCyan, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "Update Policy: v${updatePolicy.latestVersionName} • ${if (updatePolicy.forceUpdate) "FORCE ON" else "Optional"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SovereignCyan
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                SovereignGlassCard(borderColor = SovereignGold.copy(alpha = 0.55f)) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "ROYAL CROWN LAYOUT (ARSH FARIS)",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.6.sp
                                            ),
                                            color = SovereignGold
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(com.arshfaris.xflox.ui.components.OwnerCrownLayout.entries) { layoutOption ->
                                                val chosen = selectedCrownLayout == layoutOption
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = if (chosen) SovereignGold.copy(alpha = 0.16f) else Color(0xFF0A0F1D),
                                                    border = BorderStroke(
                                                        width = if (chosen) 1.5.dp else 1.dp,
                                                        color = if (chosen) SovereignGold else Color.White.copy(alpha = 0.14f)
                                                    ),
                                                    modifier = Modifier
                                                        .clickable { viewModel.setOwnerCrownLayout(layoutOption.key) }
                                                        .testTag("owner_crown_option_${layoutOption.key.lowercase()}")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing(
                                                            avatarSize = 44.dp,
                                                            ringWidth = 2.5.dp,
                                                            crownLayout = layoutOption
                                                        ) {
                                                            UserAvatar(
                                                                photoUrl = ownerProfile.photoUrl,
                                                                displayName = ownerProfile.displayName.ifBlank { "Owner" },
                                                                size = 44.dp
                                                            )
                                                        }
                                                        Text(
                                                            text = layoutOption.label,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = if (chosen) SovereignGold else TextPrimary,
                                                            maxLines = 1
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

                    // 4 = LIVE AD WATCHERS
                    4 -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                SovereignGlassCard(borderColor = SovereignGold.copy(alpha = 0.55f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "LIVE AD WATCHERS",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = SovereignGold
                                            )
                                            Text(
                                                text = "${adWatchLogs.size} total logged completions • Ads Today: ${adminSnapshot.vipAdsToday}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = SovereignGold)
                                    }
                                }
                            }

                            if (adWatchLogs.isEmpty()) {
                                item {
                                    SovereignGlassCard(borderColor = SovereignCyan.copy(alpha = 0.35f)) {
                                        Text(
                                            text = "No completed rewarded video ad watches logged yet. Entries appear here in real time as users finish watching ads.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            } else {
                                items(adWatchLogs, key = { it.id.ifBlank { "${it.uid}_${it.watchedAt}" } }) { entry ->
                                    val liveUser = allUsers.firstOrNull { it.uid == entry.uid }
                                    val isSelf = entry.uid == viewModel.currentUserId
                                    val isBanned = liveUser?.isSuspended == true
                                    val isUpdatingBan = entry.uid in banUpdatingUids
                                    val vipUntil = liveUser?.vipUntil ?: entry.vipUntilAfter
                                    val remainingMs = (vipUntil - System.currentTimeMillis()).coerceAtLeast(0L)
                                    val timeLabel = remember(entry.watchedAt) {
                                        java.text.SimpleDateFormat("MMM dd, hh:mm a", java.util.Locale.getDefault())
                                            .format(java.util.Date(entry.watchedAt))
                                    }
                                    SovereignGlassCard(
                                        borderColor = if (isBanned) NeonDanger.copy(alpha = 0.65f) else SovereignGold.copy(alpha = 0.45f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "@${entry.handle.ifBlank { "user" }} • ${entry.shortCode.ifBlank { "XF" }}",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "$timeLabel • Ad #${entry.totalAdsWatched} (+${entry.rewardHours}h) • ${entry.adNetwork}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SovereignCyan,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = if (remainingMs > 0L) {
                                                        com.arshfaris.xflox.model.ProgressiveVipTickPolicy.formatActiveTimer(remainingMs)
                                                    } else {
                                                        "Expired"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (remainingMs > 0L) SovereignGold else TextSecondary
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                SovereignActionButton(
                                                    icon = Icons.Rounded.Verified,
                                                    label = "+24h",
                                                    accent = SovereignGold,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "ad_watcher_grant_${entry.uid}",
                                                    onClick = { viewModel.adminGrantVip24h(entry.uid) }
                                                )
                                                SovereignActionButton(
                                                    icon = Icons.Rounded.Delete,
                                                    label = "Revoke",
                                                    accent = SovereignGoldSoft,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "ad_watcher_revoke_${entry.uid}",
                                                    onClick = { viewModel.adminRevokeVip(entry.uid) }
                                                )
                                                SovereignActionButton(
                                                    icon = if (isBanned) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                                    label = if (isSelf) "Safe" else if (isUpdatingBan) "..." else if (isBanned) "Unban" else "Block / Ban",
                                                    accent = if (isSelf) SovereignGold else if (isBanned) SovereignEmerald else NeonDanger,
                                                    enabled = !isSelf && !isUpdatingBan,
                                                    modifier = Modifier.weight(1f),
                                                    testTag = "ad_watcher_ban_${entry.uid}",
                                                    onClick = { viewModel.toggleUserSuspended(entry.uid, !isBanned) }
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
        }
    }

    val replyTarget = activeReplyThreadUid
    if (replyTarget != null) {
        LiveSupportChatDialog(
            viewModel = viewModel,
            threadUid = replyTarget,
            titleOverride = activeReplyTitle,
            onDismiss = { activeReplyThreadUid = null }
        )
    }

    if (showPublishAppDialog && isStrictAdmin) {
        AdminPublishAppDialog(
            viewModel = viewModel,
            onDismiss = { showPublishAppDialog = false }
        )
    }

    val editTarget = editingFloxersUser
    if (editTarget != null) {
        val realFollows = adminSnapshot.userActivity[editTarget.uid]?.floxersCount ?: 0
        val isSavingCount = editTarget.uid in floxerCountUpdatingUids
        var countInput by remember(editTarget.uid, editTarget.floxersCount) {
            mutableStateOf(editTarget.floxersCount.toString())
        }
        val parsedCount = countInput.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val combinedTotal = (parsedCount + realFollows).coerceAtLeast(0L)

        AlertDialog(
            onDismissRequest = { if (!isSavingCount) editingFloxersUser = null },
            containerColor = GlassSurfaceElevated,
            title = {
                Text("Boost Floxers", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${editTarget.displayName} (@${editTarget.handle.removePrefix("@")})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SovereignCyan
                    )
                    OutlinedTextField(
                        value = countInput,
                        onValueChange = { raw -> countInput = raw.filter { it.isDigit() }.take(12) },
                        label = { Text("Base floxers_count") },
                        singleLine = true,
                        enabled = !isSavingCount,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = dialogFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_floxers_count_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0L to "0", 10_000L to "10K", 100_000L to "100K", 1_000_000L to "1M").forEach { (presetVal, label) ->
                            item {
                                AssistChip(
                                    onClick = { if (!isSavingCount) countInput = presetVal.toString() },
                                    label = { Text(label, fontWeight = FontWeight.Bold) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = SovereignCarbonBg,
                                        labelColor = SovereignCyan
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSavingCount,
                    onClick = {
                        viewModel.adminUpdateFloxersCount(editTarget.uid, parsedCount)
                        editingFloxersUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("admin_save_floxers_count_button")
                ) {
                    Text(
                        text = if (isSavingCount) "Saving..." else "Save (${formatCompactCount(combinedTotal)})",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSavingCount,
                    onClick = { editingFloxersUser = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SovereignTelemetryCard(
    label: String,
    value: String,
    accent: Color,
    compactValue: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SovereignGlassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                ),
                color = accent.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = if (compactValue) {
                    MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, fontSize = 11.sp)
                } else {
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                },
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SovereignShieldChip(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (selected) accent else Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black
                ),
                color = if (selected) accent else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SovereignGlassCard(
    borderColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SovereignGlassCard,
        border = BorderStroke(
            width = 1.1.dp,
            brush = Brush.linearGradient(
                listOf(
                    borderColor.copy(alpha = 0.85f),
                    IridescentChromePalette.ChromeSilver.copy(alpha = 0.25f),
                    IridescentChromePalette.ChromeMagenta.copy(alpha = 0.50f)
                )
            )
        ),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
private fun SovereignActionButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    enabled: Boolean = true,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = if (enabled) 0.13f else 0.05f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (enabled) 0.55f else 0.2f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accent else TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = if (enabled) accent else TextSecondary.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}
