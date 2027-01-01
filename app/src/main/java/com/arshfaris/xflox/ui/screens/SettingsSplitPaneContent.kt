package com.arshfaris.xflox.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.data.SavedAccountEntry
import com.arshfaris.xflox.data.SupabaseSessionStore
import com.arshfaris.xflox.model.ChatVaultState
import com.arshfaris.xflox.model.MyAppListing
import com.arshfaris.xflox.model.SecretMediaVaultState
import com.arshfaris.xflox.model.UserAppPreferences
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.security.AppDisguiseMode
import com.arshfaris.xflox.security.LocalDeviceBatteryStatus
import com.arshfaris.xflox.security.LocalSmartPowerSaveActive
import com.arshfaris.xflox.security.SecurityShieldState
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.OrigamiFoldedHeroPolygonCard
import com.arshfaris.xflox.ui.components.OrigamiGhostVanishGraphic
import com.arshfaris.xflox.ui.components.OrigamiGlowingChartEyeGraphic
import com.arshfaris.xflox.ui.components.OrigamiGlowingWaveBellGraphic
import com.arshfaris.xflox.ui.components.OrigamiObsidianBackdrop
import com.arshfaris.xflox.ui.components.OrigamiObsidianPalette
import com.arshfaris.xflox.ui.components.OrigamiPillToggle
import com.arshfaris.xflox.ui.components.OrigamiRibbonSide
import com.arshfaris.xflox.ui.components.OrigamiWaveRibbonCard
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import com.arshfaris.xflox.ui.theme.XfloxAppTheme
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SettingsSplitPaneContent(
    context: Context,
    viewModel: XfloxViewModel,
    profile: UserProfile,
    prefs: UserAppPreferences,
    vaultState: ChatVaultState,
    secretMediaVaultState: SecretMediaVaultState,
    securityShieldState: SecurityShieldState,
    floxersCount: Int,
    floxingCount: Int,
    visitorsCount: Int,
    myApps: List<MyAppListing>,
    isAdminUser: Boolean,
    isOwnerProfile: Boolean,
    showSearchBar: Boolean,
    searchQuery: String,
    backupStatusNote: String?,
    onBackToProfile: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenSecurityShield: () -> Unit,
    onOpenActiveDevices: () -> Unit,
    onOpenVaultSettings: () -> Unit,
    onOpenSecretMediaVault: () -> Unit,
    onOpenAppDisguise: () -> Unit,
    onOpenStoryPrivacy: () -> Unit,
    onOpenProfileVisitors: () -> Unit,
    onOpenVipAlerts: () -> Unit,
    onOpenActiveSheet: (ActiveSettingsSheet) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onOpenXai: () -> Unit,
    onOpenMyApps: () -> Unit,
    onOpenAccountSwitcher: () -> Unit,
    onSignOut: () -> Unit
) {
    var showBirthdays by remember { mutableStateOf(false) }
    if (showBirthdays) {
        BirthdayReminderDialog(onDismiss = { showBirthdays = false })
    }

    fun matchesQuery(title: String, subtitle: String = ""): Boolean {
        if (searchQuery.isBlank()) return true
        return title.contains(searchQuery, ignoreCase = true) ||
            subtitle.contains(searchQuery, ignoreCase = true)
    }

    val sessionStore = remember(context) { SupabaseSessionStore(context) }
    var savedAccounts by remember { mutableStateOf<List<SavedAccountEntry>>(emptyList()) }
    LaunchedEffect(profile.uid) {
        savedAccounts = runCatching { sessionStore.loadSavedAccounts() }.getOrDefault(emptyList())
    }

    val resolvedHandle = remember(profile.handle, profile.displayName, profile.shortCode, isOwnerProfile) {
        val clean = profile.handle.trim().removePrefix("@")
        val finalHandle = when {
            clean.isNotBlank() -> clean
            isOwnerProfile -> "arsh_faris23"
            profile.displayName.isNotBlank() -> profile.displayName.trim().lowercase().replace(" ", "_")
            profile.shortCode.isNotBlank() -> profile.shortCode.lowercase()
            else -> "member"
        }
        "@$finalHandle"
    }

    val avatarStack = remember(profile.uid, profile.photoUrl, profile.displayName, savedAccounts) {
        val list = mutableListOf<Pair<String, String>>()
        list.add(profile.photoUrl to profile.displayName)
        savedAccounts.filter { it.session.userId != profile.uid }.forEach { entry ->
            if (list.size < 3) {
                val label = entry.session.fullName.ifBlank { entry.session.username }
                list.add(entry.session.avatarUrl to label)
            }
        }
        list.take(3)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        OrigamiObsidianBackdrop(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP HEADER: Back Arrow | Centered "SETTINGS & PRIVACY" + "ACCOUNT // PREFERENCES" | Search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackToProfile,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to profile",
                        tint = OrigamiObsidianPalette.WarmGold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "SETTINGS & PRIVACY",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 1.1.sp
                        ),
                        color = OrigamiObsidianPalette.TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ACCOUNT // PREFERENCES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp
                        ),
                        color = OrigamiObsidianPalette.VioletLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                IconButton(
                    onClick = onToggleSearch,
                    modifier = Modifier.testTag("settings_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search settings",
                        tint = OrigamiObsidianPalette.WarmGold
                    )
                }
            }

            AnimatedVisibility(visible = showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search settings, privacy, security...", color = OrigamiObsidianPalette.TextMuted) },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = OrigamiObsidianPalette.WarmGold
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .typingLoveBubbleAnchor(searchQuery)
                        .testTag("settings_search_input"),
                    colors = dialogFieldColors()
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // 2. TOP FOLDED FACETED POLYGON CARD (Profile Header + 2 Wing Toggles)
                if (searchQuery.isBlank() || matchesQuery("Private Account Activity Status $resolvedHandle Personal Account Settings")) {
                    item(key = "origami_hero_polygon") {
                        OrigamiFoldedHeroPolygonCard(
                            photoUrl = profile.photoUrl,
                            displayName = profile.displayName.ifBlank {
                                resolvedHandle.removePrefix("@").ifBlank { "Member" }
                            },
                            handleText = resolvedHandle,
                            subtitle = "Personal & Account Settings",
                            isVerified = profile.isVipActive || isOwnerProfile || isAdminUser || resolvedHandle == "@arsh_faris23",
                            privateAccountEnabled = prefs.privateAccountEnabled,
                            onPrivateAccountChange = { viewModel.setPrivateAccountEnabled(it) },
                            activityStatusEnabled = profile.showOnlineStatus,
                            onActivityStatusChange = { viewModel.setShowOnlineStatus(it) },
                            onProfileClick = onOpenEditProfile
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                // 3. FLOWING 3D FOLDED SMOKED-GLASS RIBBON CARDS (Alternating Wave Cascade)
                if (matchesQuery("ACCOUNTS CENTER", "Password security personal details add account switch")) {
                    item(key = "ribbon_accounts_center") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.LEFT,
                            title = "ACCOUNTS CENTER",
                            accentEdge = OrigamiObsidianPalette.WarmGold,
                            testTag = "settings_add_account",
                            onClick = onOpenAccountSwitcher
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 3 overlapping circular profile avatars
                                    Box(modifier = Modifier.width(68.dp).height(30.dp)) {
                                        for (slot in 0 until 3) {
                                            val item = avatarStack.getOrNull(slot)
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = (slot * 18).dp)
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF1D1F2A))
                                                    .border(1.3.dp, Color(0xFF0E0F15), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (item != null && item.first.isNotBlank()) {
                                                    UserAvatar(
                                                        photoUrl = item.first,
                                                        displayName = item.second,
                                                        size = 26.dp
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Person,
                                                        contentDescription = null,
                                                        tint = OrigamiObsidianPalette.TextSilver.copy(alpha = 0.78f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // "+ Add" pill
                                    Box(
                                        modifier = Modifier
                                            .height(26.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        OrigamiObsidianPalette.WarmGoldLight,
                                                        OrigamiObsidianPalette.WarmGold
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+ Add",
                                            color = Color(0xFF191204),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Text(
                                    text = "Password, security, personal details",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = OrigamiObsidianPalette.TextSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (matchesQuery("PASSWORD & SECURITY", "2FA Active Where you're logged in devices")) {
                    item(key = "ribbon_password_security") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.RIGHT,
                            title = "PASSWORD & SECURITY",
                            accentEdge = OrigamiObsidianPalette.NeonViolet,
                            testTag = "settings_active_devices",
                            onClick = onOpenActiveDevices,
                            modifier = Modifier.offset(y = (-8).dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .drawBehind {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    0.0f to OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.48f),
                                                    1.0f to Color.Transparent
                                                ),
                                                radius = size.minDimension * 0.78f
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fingerprint,
                                        contentDescription = "2FA Security",
                                        tint = OrigamiObsidianPalette.VioletLight,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (securityShieldState.isAccountFrozen) "Account Frozen" else "2FA Active",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = OrigamiObsidianPalette.TextWhite,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Where you're logged in",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = OrigamiObsidianPalette.TextSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (matchesQuery("NOTIFICATIONS", "Push Email SMS On alerts")) {
                    item(key = "ribbon_notifications") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.LEFT,
                            title = "NOTIFICATIONS",
                            accentEdge = OrigamiObsidianPalette.WarmGold,
                            testTag = "settings_notifications",
                            onClick = {
                                viewModel.setPushEmailSmsNotificationsEnabled(!prefs.pushEmailSmsNotificationsEnabled)
                            },
                            modifier = Modifier.offset(y = (-12).dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OrigamiGlowingWaveBellGraphic()
                                Text(
                                    text = "Push, Email & SMS: ${if (prefs.pushEmailSmsNotificationsEnabled) "On" else "Off"}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = OrigamiObsidianPalette.TextSilver,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (matchesQuery("TIME SPENT & INSIGHTS", "Daily Avg 1h 45m dashboard visitors")) {
                    item(key = "ribbon_time_spent") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.RIGHT,
                            title = "TIME SPENT & INSIGHTS",
                            accentEdge = OrigamiObsidianPalette.WarmGold,
                            testTag = "settings_time_spent",
                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.YOUR_DASHBOARD) },
                            modifier = Modifier.offset(y = (-16).dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OrigamiGlowingChartEyeGraphic()
                                Text(
                                    text = "$visitorsCount Profile View${if (visitorsCount == 1) "" else "s"} • Live",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = OrigamiObsidianPalette.TextSilver,
                                    maxLines = 1,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }

                if (matchesQuery("STORY, LIVE & CLOSE FRIENDS", "Hide story Close Friends ring")) {
                    item(key = "ribbon_story_privacy") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.LEFT,
                            title = "STORY, LIVE & CLOSE FRIENDS",
                            accentEdge = OrigamiObsidianPalette.WarmGold,
                            testTag = "settings_story_privacy",
                            onClick = onOpenStoryPrivacy,
                            modifier = Modifier.offset(y = (-20).dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .drawBehind {
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        0.0f to Color.White.copy(alpha = 0.20f),
                                                        1.0f to Color.Transparent
                                                    ),
                                                    radius = size.minDimension * 0.72f
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VisibilityOff,
                                            contentDescription = "Hide story",
                                            tint = OrigamiObsidianPalette.TextWhite,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .drawBehind {
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        0.0f to OrigamiObsidianPalette.WarmGold.copy(alpha = 0.42f),
                                                        1.0f to Color.Transparent
                                                    ),
                                                    radius = size.minDimension * 0.74f
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.StarBorder,
                                            contentDescription = "Close Friends",
                                            tint = OrigamiObsidianPalette.WarmGoldLight,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Hide story • Close Friends",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = OrigamiObsidianPalette.TextSilver,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (matchesQuery("MESSAGES & STORY REPLIES", "Vanish mode Replies")) {
                    item(key = "ribbon_messages_replies") {
                        OrigamiWaveRibbonCard(
                            side = OrigamiRibbonSide.RIGHT,
                            title = "MESSAGES & STORY REPLIES",
                            accentEdge = OrigamiObsidianPalette.WarmGold,
                            testTag = "settings_messages_replies",
                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.PRIVACY_CENTER) },
                            modifier = Modifier.offset(y = (-24).dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OrigamiGhostVanishGraphic()
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .drawBehind {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    0.0f to OrigamiObsidianPalette.WarmGold.copy(alpha = 0.65f),
                                                    1.0f to Color.Transparent
                                                ),
                                                radius = size.minDimension * 1.3f
                                            )
                                        }
                                        .clip(CircleShape)
                                        .background(OrigamiObsidianPalette.WarmGoldLight)
                                )
                                Text(
                                    text = "Vanish mode • Replies",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = OrigamiObsidianPalette.TextSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 4. CONTINUATION BELOW THE 6 CORE WAVE RIBBONS (All Xflox Owner, Vault, Theme & Account Controls)
                if ((isOwnerProfile || isAdminUser) &&
                    matchesQuery("Owner Founder Core Ghost Stealth Mode Admin Dashboard Control Center")
                ) {
                    item(key = "origami_owner_controls") {
                        OrigamiUtilityGlassSection(
                            title = "FOUNDER CORE • OWNER CONTROLS",
                            accent = OrigamiObsidianPalette.WarmGold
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
                                    Icon(
                                        imageVector = Icons.Rounded.VisibilityOff,
                                        contentDescription = null,
                                        tint = OrigamiObsidianPalette.WarmGoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Ghost / Stealth Mode",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = OrigamiObsidianPalette.TextWhite
                                        )
                                        Text(
                                            text = if (prefs.ownerGhostModeEnabled) "Active • Online hidden" else "Live presence active",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OrigamiObsidianPalette.TextMuted
                                        )
                                    }
                                }
                                OrigamiPillToggle(
                                    checked = prefs.ownerGhostModeEnabled,
                                    onCheckedChange = { viewModel.setOwnerGhostModeEnabled(it) },
                                    activeGlowColor = OrigamiObsidianPalette.WarmGold,
                                    activeThumbLight = OrigamiObsidianPalette.WarmGoldLight,
                                    testTag = "settings_owner_ghost_mode"
                                )
                            }
                            if (isAdminUser) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onOpenAdminPanel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_control_center_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .background(ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = "Admin Dashboard",
                                            tint = Color(0xFF1A1200),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Launch Admin Dashboard",
                                            color = Color(0xFF1A1200),
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (matchesQuery("Security Shield Vault Lock Secret Media Profile Visitors App Disguise Panic Shake Change Password Blocked Users Birthday Reminder")) {
                    item(key = "origami_security_vault_controls") {
                        OrigamiUtilityGlassSection(
                            title = "VAULT LOCK & SECURITY SHIELD",
                            accent = OrigamiObsidianPalette.NeonViolet
                        ) {
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Security,
                                title = "Security Shield (Anti-Hack)",
                                subtitle = "${securityShieldState.trustedDevices.size} trusted devices • Audit & Panic Lock",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_security_shield",
                                onClick = onOpenSecurityShield
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.LockReset,
                                title = "Change Password",
                                subtitle = "Update your account password",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_change_password",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.CHANGE_PASSWORD) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Block,
                                title = "Blocked Users",
                                subtitle = "Manage & unblock restricted accounts",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_blocked_users",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.BLOCKED_ACCOUNTS) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Shield,
                                title = "Chat Lock & Vault Security",
                                subtitle = if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                    "Active • ${vaultState.lockedPeerUids.size} locked chats"
                                } else {
                                    "Fingerprint, PIN & Intruder Selfie"
                                },
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_chat_lock_vault",
                                onClick = onOpenVaultSettings
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Lock,
                                title = "Secret Media Vault",
                                subtitle = "${if (secretMediaVaultState.hasPassword) "Locked" else "Tap to protect"} • ${secretMediaVaultState.items.size} saved",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_secret_media_vault",
                                onClick = onOpenSecretMediaVault
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Visibility,
                                title = "Profile Visitors",
                                subtitle = "$visitorsCount visit${if (visitorsCount == 1) "" else "s"} • Who opened your profile",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_profile_visitors",
                                onClick = onOpenProfileVisitors
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Cake,
                                title = "Birthday Reminder",
                                subtitle = "Doston ke birthday yaad rakhein",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_birthday_reminder",
                                onClick = { showBirthdays = true }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Vibration,
                                title = "App Disguise & Panic Shake",
                                subtitle = AppDisguiseMode.fromId(prefs.appDisguiseModeId).label,
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_app_disguise",
                                onClick = onOpenAppDisguise
                            )
                        }
                    }
                }

                if (matchesQuery("Themes Wallpaper Data Saver Battery Backup XAI My Apps Help Support Log Out")) {
                    item(key = "origami_apps_tools_controls") {
                        val activeTheme = XfloxAppTheme.fromId(prefs.appThemeId)
                        val batteryStatus = LocalDeviceBatteryStatus.current
                        val powerSaveNow = LocalSmartPowerSaveActive.current
                        val lastBackupSummary = remember(prefs.lastBackupTimestampMs, prefs.lastBackupMessageCount, backupStatusNote) {
                            backupStatusNote ?: if (prefs.lastBackupTimestampMs > 0L) {
                                val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                "Last: ${fmt.format(Date(prefs.lastBackupTimestampMs))} • ${prefs.lastBackupMessageCount} msgs"
                            } else {
                                "AES-256-GCM encrypted backup"
                            }
                        }
                        OrigamiUtilityGlassSection(
                            title = "THEMES, DATA SAVER, XAI & APPS",
                            accent = OrigamiObsidianPalette.WarmGold
                        ) {
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "Dark Neon Themes",
                                subtitle = activeTheme.label,
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_app_theme",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.APPEARANCE_THEME) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.PhotoLibrary,
                                title = "Chat & Settings Wallpaper",
                                subtitle = if (prefs.customWallpaperPath.isNotBlank()) "Active in Chats & Settings only" else "Gallery background & blur (Chats & Settings)",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_custom_wallpaper",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.CUSTOM_WALLPAPER) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.DataUsage,
                                title = "Data Usage & Media Quality",
                                subtitle = if (prefs.dataSaverEnabled) "Data Saver ON (${prefs.videoReelsQuality})" else "Quality: ${prefs.videoReelsQuality}",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "toggle_data_saver",
                                onClick = { viewModel.setDataSaver(!prefs.dataSaverEnabled) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.BatterySaver,
                                title = "Smart Battery Saver",
                                subtitle = if (powerSaveNow) "Active (${batteryStatus.levelPercent}%)" else "Battery: ${batteryStatus.levelPercent}%",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_smart_battery_saver",
                                onClick = { viewModel.setSmartBatterySaverEnabled(!prefs.smartBatterySaverEnabled) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Backup,
                                title = "Encrypted Chat Backup",
                                subtitle = lastBackupSummary,
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_export_backup_button",
                                onClick = onExportBackup
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "XAI Support Assistant",
                                subtitle = "Smart AI Assistant",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "xai_assistant_button",
                                onClick = onOpenXai
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Calculate,
                                title = "AI Voice Calculator",
                                subtitle = "Speak or type math",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_ai_calculator",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.CALCULATOR) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Storefront,
                                title = "My Apps • App Store",
                                subtitle = if (myApps.isEmpty()) "Browse creator apps" else "${myApps.size} creator apps ready",
                                accent = OrigamiObsidianPalette.NeonViolet,
                                testTag = "settings_my_apps_button",
                                onClick = onOpenMyApps
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                title = "Help & Support",
                                subtitle = "Tickets & Live Support Chat",
                                accent = OrigamiObsidianPalette.WarmGold,
                                testTag = "settings_help_support",
                                onClick = { onOpenActiveSheet(ActiveSettingsSheet.HELP_SUPPORT) }
                            )
                            OrigamiUtilityDivider()
                            OrigamiUtilityActionRow(
                                icon = Icons.Rounded.Info,
                                title = "About & Permissions",
                                subtitle = "$floxersCount floxers • $floxingCount floxing",
                                accent = OrigamiObsidianPalette.TextSilver,
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                }
                            )
                        }
                    }

                    item(key = "origami_sign_out") {
                        var showDisconnectConfirm by remember { mutableStateOf(false) }

                        Surface(
                            onClick = { showDisconnectConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .heightIn(min = 66.dp)
                                .testTag("sign_out_button"),
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xEC160C14),
                            border = BorderStroke(
                                1.2.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFFFF3B6B).copy(alpha = 0.85f),
                                        OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.65f),
                                        OrigamiObsidianPalette.WarmGold.copy(alpha = 0.55f)
                                    )
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0x33FF2E63),
                                                Color(0x1FA855F7),
                                                Color(0x140A0A0F)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Color(0xFFFF3B6B).copy(alpha = 0.38f), Color(0xFF280D1B))
                                            )
                                        )
                                        .border(1.dp, Color(0xFFFF6B93).copy(alpha = 0.72f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PowerSettingsNew,
                                        contentDescription = "Terminate X Flox Session",
                                        tint = Color(0xFFFF88A8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "DISCONNECT NODE",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.2.sp
                                        ),
                                        color = Color(0xFFFF9DB6)
                                    )
                                    Text(
                                        text = "Terminate active X FLOX session on this device",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = OrigamiObsidianPalette.TextSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0x3DFF2E63))
                                        .border(0.8.dp, Color(0xFFFF4D7D).copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = Color(0xFFFFB3C6),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "LOGOUT",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = Color(0xFFFFD6E0)
                                        )
                                    }
                                }
                            }
                        }

                        if (showDisconnectConfirm) {
                            AlertDialog(
                                onDismissRequest = { showDisconnectConfirm = false },
                                containerColor = Color(0xFF14131E),
                                icon = {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x33FF2E63))
                                            .border(1.dp, Color(0xFFFF4D7D).copy(alpha = 0.7f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PowerSettingsNew,
                                            contentDescription = null,
                                            tint = Color(0xFFFF88A8)
                                        )
                                    }
                                },
                                title = {
                                    Text(
                                        text = "Disconnect X FLOX Node?",
                                        color = OrigamiObsidianPalette.TextWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Text(
                                        text = "Your active session ($resolvedHandle) will be securely locked and signed out from this device. Encrypted local backups stay preserved.",
                                        color = OrigamiObsidianPalette.TextSilver
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            showDisconnectConfirm = false
                                            onSignOut()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("confirm_disconnect_logout_button")
                                    ) {
                                        Text("Confirm Disconnect", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    TextButton(
                                        onClick = { showDisconnectConfirm = false },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Stay Connected", color = OrigamiObsidianPalette.WarmGoldLight)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrigamiUtilityGlassSection(
    title: String,
    accent: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 7.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xE8161720),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.14f),
                    OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.36f)
                )
            )
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = accent,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

@Composable
private fun OrigamiUtilityActionRow(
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
            .heightIn(min = 52.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.42f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = OrigamiObsidianPalette.TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = OrigamiObsidianPalette.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = accent.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun OrigamiUtilityDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.07f),
        thickness = 0.75.dp
    )
}
