package com.arshfaris.xflox.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PermDeviceInformation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.model.ChatVaultState
import com.arshfaris.xflox.model.MyAppListing
import com.arshfaris.xflox.model.SecretMediaVaultState
import com.arshfaris.xflox.model.UserAppPreferences
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.formatCompactCount
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.security.AppDisguiseMode
import com.arshfaris.xflox.security.LocalDeviceBatteryStatus
import com.arshfaris.xflox.security.LocalSmartPowerSaveActive
import com.arshfaris.xflox.security.SecurityShieldState
import com.arshfaris.xflox.ui.components.Cyber3DNeonBadge
import com.arshfaris.xflox.ui.components.CyberGlassPillToggle
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.GlowingVipTickBadge
import com.arshfaris.xflox.ui.components.GoldenCrownGlyph
import com.arshfaris.xflox.ui.components.GradientHeaderTitle
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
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
import com.arshfaris.xflox.ui.theme.XfloxAppTheme
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private data class DialNodeSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val listItemKey: String
)

private val MoltenGold = Color(0xFFFFD60A)
private val ElectricViolet = Color(0xFFA855F7)

@Composable
internal fun SettingsSplitPaneContent(
    context: Context,
    viewModel: XfloxViewModel,
    profile: UserProfile,
    prefs: UserAppPreferences,
    vaultState: ChatVaultState,
    secretMediaVaultState: SecretMediaVaultState,
    securityShieldState: SecurityShieldState,
    followersCount: Int,
    followingCount: Int,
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
    fun matchesQuery(title: String, subtitle: String = ""): Boolean {
        if (searchQuery.isBlank()) return true
        return title.contains(searchQuery, ignoreCase = true) ||
            subtitle.contains(searchQuery, ignoreCase = true)
    }

    val shimmerTransition = rememberInfiniteTransition(label = "liquid_glass_shimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer_offset"
    )
    val pulseAlpha by shimmerTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "founder_pulse"
    )

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val showOwnerSection = (isOwnerProfile || isAdminUser) && (
        searchQuery.isBlank() ||
            matchesQuery("Owner Core Founder Pulse Ghost Stealth Mode Admin Dashboard Control Center", "ban unban users")
        )
    val showAccountsSection = searchQuery.isBlank() || matchesQuery(
        "Accounts & Devices",
        "profile vip yellow tick switch add account 5 accounts active devices remote logout"
    )
    val showPrivacySection = listOf(
        matchesQuery("Online & Last Seen", "online offline last seen privacy status"),
        matchesQuery("Story Privacy", "hide story close friends green ring"),
        matchesQuery("Profile Visitors", "who viewed my profile visitors vip"),
        matchesQuery("Security Shield (Anti-Hack)", "trusted devices audit panic lock"),
        matchesQuery("Owner-Only Anti-Peeping Shield", "face match darkness flash triple tap"),
        matchesQuery("Chat Lock & Vault Security", "biometric fingerprint pin intruder selfie"),
        matchesQuery("Secret Media Vault", "private hidden gallery password"),
        matchesQuery("Emergency Shake-to-Hide (Panic Gesture)", "shake double scratchpad"),
        matchesQuery("App Icon & Name Disguise", "calculator disguise stealth")
    ).any { it }

    val showMediaSection = listOf(
        matchesQuery("Reels Edge Glow"),
        matchesQuery("Beat-Reactive Edge Glow"),
        matchesQuery("Call Flash Alert"),
        matchesQuery("Message Flash Alert"),
        matchesQuery("VIP Friend Light & Vibe"),
        matchesQuery("Dark Neon Themes", "AMOLED Cyberpunk Matrix Crimson Midnight"),
        matchesQuery("Set Custom Chat/App Wallpaper", "background photo blur dim"),
        matchesQuery("Touchless Air Gestures", "palm wave fist thumbs up"),
        matchesQuery("In-Call Voice Changer", "bass robot chipmunk"),
        matchesQuery("Watch Together / Screen Share"),
        matchesQuery("Smart Battery & Data Saver Mode", "performance battery 20%"),
        matchesQuery("Encrypted Local Chat Backup", "export restore backup"),
        matchesQuery("Hidden Words", "filtered words"),
        matchesQuery("Follow & Invite Friends"),
        matchesQuery("Favorites"),
        matchesQuery("Muted Accounts"),
        matchesQuery("Content Preferences"),
        matchesQuery("Like & Share Counts"),
        matchesQuery("Device Permissions"),
        matchesQuery("Archiving & Downloading"),
        matchesQuery("Accessibility"),
        matchesQuery("Language & Translations"),
        matchesQuery("Data Usage & Media Quality", "data saver"),
        matchesQuery("Reels Voice & Hand Gesture"),
        matchesQuery("Supervision for Teen Accounts")
    ).any { it }

    val showAppsSection = listOf(
        matchesQuery("Your Dashboard"),
        matchesQuery("Account Type & Tools"),
        matchesQuery("Orders & Payments"),
        matchesQuery("Help & Support"),
        matchesQuery("XAI Support Assistant", "Gemini AI"),
        matchesQuery("AI Voice Calculator", "calculator hisaab mic math"),
        matchesQuery("My Apps • App Store", "creator apps apk"),
        matchesQuery("Privacy Center"),
        matchesQuery("Account Status"),
        matchesQuery("About X Flox"),
        matchesQuery("Log Out")
    ).any { it } || searchQuery.isBlank()

    val itemKeyOrder = remember(showOwnerSection, showAccountsSection, showPrivacySection, showMediaSection, showAppsSection) {
        buildList {
            if (showOwnerSection) add("section_owner")
            if (showAccountsSection) add("section_accounts")
            if (showPrivacySection) add("section_privacy")
            if (showMediaSection) add("section_media")
            if (showAppsSection) add("section_apps")
        }
    }

    val dialNodes = remember(showOwnerSection, showAccountsSection, showPrivacySection, showMediaSection, showAppsSection) {
        buildList {
            if (showOwnerSection) {
                add(DialNodeSpec("owner", "OWNER", Icons.Rounded.Star, MoltenGold, "section_owner"))
            }
            if (showAccountsSection) {
                add(DialNodeSpec("accounts", "ACCOUNTS", Icons.Rounded.Person, NeonCyan, "section_accounts"))
            }
            if (showPrivacySection) {
                add(DialNodeSpec("security", "SECURITY", Icons.Rounded.Lock, NeonCyan, "section_privacy"))
                add(DialNodeSpec("privacy", "PRIVACY", Icons.Rounded.Shield, NeonMint, "section_privacy"))
            }
            if (showMediaSection) {
                add(DialNodeSpec("chat", "CHAT", Icons.Rounded.AutoAwesome, ElectricViolet, "section_media"))
            } else if (showAppsSection) {
                add(DialNodeSpec("chat", "CHAT", Icons.Rounded.Storefront, ElectricViolet, "section_apps"))
            }
        }
    }

    val activeDialId by remember(itemKeyOrder) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val visibleKey = itemKeyOrder.getOrNull(firstIdx)
            dialNodes.firstOrNull { it.listItemKey == visibleKey }?.id ?: dialNodes.firstOrNull()?.id.orEmpty()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(top = 8.dp)
    ) {
        // Top Header with Back & Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToProfile,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(CircleShape)
                    .background(GlassSurface.copy(alpha = 0.50f))
                    .border(1.dp, GlassBorderLight, CircleShape)
                    .testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to profile",
                    tint = TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                GradientHeaderTitle(text = "SETTINGS & PRIVACY")
                Text(
                    text = "COMMAND INTERFACE // v2.4",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = NeonCyan.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleSearch,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GlassSurface.copy(alpha = 0.50f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), CircleShape)
                    .testTag("settings_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search settings",
                    tint = NeonCyan
                )
            }
        }

        AnimatedVisibility(visible = showSearchBar) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search settings, privacy, XAI...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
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

        // Split-Pane Body: 18% Left Command Dial | 82% Right Liquid-Glass Capsules
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 6.dp),
            verticalAlignment = Alignment.Top
        ) {
            // LEFT PANE (18%): Vertical Rotary Command Dial
            Column(
                modifier = Modifier
                    .weight(0.18f)
                    .fillMaxHeight()
                    .padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 120.dp)
                    .drawBehind {
                        val centerX = size.width * 0.5f
                        drawLine(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    MoltenGold.copy(alpha = 0.35f),
                                    NeonCyan.copy(alpha = 0.45f),
                                    ElectricViolet.copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            ),
                            start = Offset(centerX, 16f),
                            end = Offset(centerX, size.height - 16f),
                            strokeWidth = 3f
                        )
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
            ) {
                dialNodes.forEachIndexed { idx, node ->
                    val selected = node.id == activeDialId
                    // Subtle arc horizontal stagger for curved rotary dial feel
                    val arcInset = when {
                        dialNodes.size >= 4 && (idx == 0 || idx == dialNodes.lastIndex) -> 6.dp
                        else -> 0.dp
                    }
                    Column(
                        modifier = Modifier
                            .padding(start = arcInset)
                            .widthIn(min = 52.dp)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                val targetIndex = itemKeyOrder.indexOf(node.listItemKey)
                                if (targetIndex >= 0) {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(targetIndex)
                                    }
                                }
                            }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("settings_dial_node_${node.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selected) 40.dp else 34.dp)
                                .shadow(
                                    elevation = if (selected) 14.dp else 2.dp,
                                    shape = CircleShape,
                                    ambientColor = node.accent,
                                    spotColor = node.accent
                                )
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        Brush.radialGradient(
                                            listOf(node.accent.copy(alpha = 0.36f), Color(0xFF0A0F1F))
                                        )
                                    } else {
                                        Brush.radialGradient(
                                            listOf(Color(0xE00C1324), Color(0xE0070B16))
                                        )
                                    }
                                )
                                .border(
                                    width = if (selected) 1.6.dp else 0.9.dp,
                                    color = if (selected) node.accent else node.accent.copy(alpha = 0.35f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = node.icon,
                                contentDescription = node.label,
                                tint = if (selected) node.accent else TextSecondary,
                                modifier = Modifier.size(if (selected) 19.dp else 16.dp)
                            )
                        }
                        Text(
                            text = node.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 0.2.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            ),
                            color = if (selected) node.accent else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // RIGHT PANE (82%): Floating Translucent Liquid-Glass Capsules
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(0.82f)
                    .fillMaxHeight()
                    .padding(end = 12.dp, start = 2.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 188.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. OWNER CORE HERO CARD (Molten Gold)
                if (showOwnerSection) {
                    item(key = "section_owner") {
                        HolographicLiquidGlassCapsule(
                            title = "XFLOX FOUNDER CORE • OWNER EXCLUSIVE",
                            accent = MoltenGold,
                            shimmerProgress = shimmerOffset
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(ObsidianGoldPalette.ObsidianCard)
                                            .border(1.3.dp, ObsidianGoldPalette.GoldLinearBrush, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GoldenCrownGlyph(modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Founder Core",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = MoltenGold
                                            )
                                            FounderCrownVerifiedBadge(size = 15.dp)
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .alpha(pulseAlpha)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (prefs.ownerGhostModeEnabled) NeonViolet else Color(0xFF22C55E)
                                                    )
                                            )
                                            Text(
                                                text = if (prefs.ownerGhostModeEnabled) {
                                                    "Founder Pulse: GHOST STEALTH"
                                                } else {
                                                    "Founder Pulse: ONLINE"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (prefs.ownerGhostModeEnabled) Color(0xFFC4B5FD) else Color(0xFF4ADE80)
                                            )
                                        }
                                    }
                                }

                                LiquidGlassSwitchRow(
                                    icon = Icons.Rounded.VisibilityOff,
                                    title = "Ghost / Stealth Mode",
                                    subtitle = "Browse profiles & chats without showing Online or Seen",
                                    checked = prefs.ownerGhostModeEnabled,
                                    accent = MoltenGold,
                                    testTag = "settings_owner_ghost_mode",
                                    onCheckedChange = { viewModel.setOwnerGhostModeEnabled(it) }
                                )

                                if (isAdminUser) {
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
                }

                // 2. ACCOUNTS & DEVICES (Neon Cyan)
                if (showAccountsSection) {
                    item(key = "section_accounts") {
                        HolographicLiquidGlassCapsule(
                            title = "5-ACCOUNT SWITCHER & DEVICES",
                            accent = NeonCyan,
                            shimmerProgress = shimmerOffset
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    UserAvatar(
                                        photoUrl = profile.photoUrl,
                                        displayName = profile.displayName,
                                        size = 46.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = profile.displayName.ifBlank { "X Flox User" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (profile.isVipActive) GlowingVipTickBadge(size = 15.dp)
                                        }
                                        Text(
                                            text = "@${profile.handle.trim().removePrefix("@").ifBlank { profile.displayName }} • ${profile.shortCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onOpenEditProfile,
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, NeonGold.copy(alpha = 0.65f)),
                                        contentPadding = PaddingValues(horizontal = 10.dp)
                                    ) {
                                        Text("Edit", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                }

                                Box(modifier = Modifier.padding(horizontal = 10.dp)) {
                                    VipYellowTickCard(
                                        vipUntilMs = profile.vipUntil,
                                        viewModel = viewModel,
                                        testTag = "settings_get_vip_card"
                                    )
                                }

                                CapsuleDivider()
                                LiquidGlassActionRow(
                                    icon = Icons.Rounded.PersonAdd,
                                    title = "Add / Switch Account",
                                    subtitle = "Switch or add up to 5 accounts",
                                    accent = NeonCyan,
                                    testTag = "settings_add_account",
                                    onClick = onOpenAccountSwitcher
                                )
                                CapsuleDivider()
                                LiquidGlassActionRow(
                                    icon = Icons.Rounded.Devices,
                                    title = "Active Devices",
                                    subtitle = "View logged-in phones & log out remotely",
                                    accent = NeonMint,
                                    testTag = "settings_active_devices",
                                    onClick = onOpenActiveDevices
                                )
                            }
                        }
                    }
                }

                // 3. PRIVACY & SECURITY (Neon Cyan)
                if (showPrivacySection) {
                    item(key = "section_privacy") {
                        HolographicLiquidGlassCapsule(
                            title = "SECURITY, ONLINE & STORY PRIVACY",
                            accent = NeonCyan,
                            shimmerProgress = shimmerOffset
                        ) {
                            Column {
                                if (matchesQuery("Online & Last Seen", "online offline last seen privacy status")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.Visibility,
                                        title = "Online & Last Seen",
                                        subtitle = if (isOwnerProfile) {
                                            "Show Online & exact Last Seen to users (Founder always sees status unless Ghost Mode is ON)"
                                        } else {
                                            "Visible to others (if OFF, you also cannot see others' Online & Last Seen)"
                                        },
                                        checked = profile.showOnlineStatus,
                                        accent = NeonMint,
                                        testTag = "settings_online_last_seen",
                                        onCheckedChange = { viewModel.setShowOnlineStatus(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Story Privacy", "hide story close friends green ring")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.VisibilityOff,
                                        title = "Story Privacy",
                                        subtitle = "Hide Story From ${profile.hiddenStoryUsers.size} • Close Friends green ring",
                                        accent = NeonCyan,
                                        testTag = "settings_story_privacy",
                                        onClick = onOpenStoryPrivacy
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Profile Visitors", "who viewed my profile visitors vip")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Visibility,
                                        title = "Profile Visitors",
                                        subtitle = "$visitorsCount visit${if (visitorsCount == 1) "" else "s"} • Who opened your profile",
                                        accent = NeonGold,
                                        testTag = "settings_profile_visitors",
                                        onClick = onOpenProfileVisitors
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Security Shield (Anti-Hack)", "trusted devices audit panic lock")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Security,
                                        title = "Security Shield (Anti-Hack)",
                                        subtitle = buildString {
                                            if (securityShieldState.isAccountFrozen) {
                                                append("ACCOUNT FROZEN")
                                            } else {
                                                append("${securityShieldState.trustedDevices.size} trusted devices")
                                                if (securityShieldState.pendingApprovals.isNotEmpty()) {
                                                    append(" • ${securityShieldState.pendingApprovals.size} approval pending")
                                                } else {
                                                    append(" • Audit log & Panic Lock")
                                                }
                                            }
                                        },
                                        accent = when {
                                            securityShieldState.isAccountFrozen -> NeonDanger
                                            securityShieldState.pendingApprovals.isNotEmpty() -> NeonOrange
                                            else -> NeonMint
                                        },
                                        testTag = "settings_security_shield",
                                        onClick = onOpenSecurityShield
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Owner-Only Anti-Peeping Shield", "face match darkness flash triple tap")) {
                                    val activeGuards = buildList {
                                        add("Face Match")
                                        if (prefs.darknessScreenFlashEnabled) add("Darkness Flash")
                                        if (prefs.secretHeaderTripleTapEnabled) add("Triple-Tap")
                                    }
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Security,
                                        title = "Owner-Only Anti-Peeping Shield",
                                        subtitle = if (prefs.ownerChatShieldEnabled) {
                                            "ON (Lock-Free) • ${activeGuards.joinToString(" • ")}"
                                        } else {
                                            "Lock-free face match • Darkness flash • Triple-tap backup"
                                        },
                                        accent = if (prefs.ownerChatShieldEnabled) NeonMint else NeonCyan,
                                        testTag = "settings_owner_shield",
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.OWNER_PRIVACY_SHIELD) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Chat Lock & Vault Security", "biometric fingerprint pin intruder selfie")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Shield,
                                        title = "Chat Lock & Vault Security",
                                        subtitle = if (vaultState.isConfigured && vaultState.pinHash.isNotBlank()) {
                                            "Active • ${vaultState.lockedPeerUids.size} locked chats"
                                        } else {
                                            "Fingerprint, Voice Passphrase, PIN & Intruder Selfie"
                                        },
                                        accent = NeonCyan,
                                        testTag = "settings_chat_lock_vault",
                                        onClick = onOpenVaultSettings
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Secret Media Vault", "private hidden gallery password")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Lock,
                                        title = "Secret Media Vault",
                                        subtitle = "${if (secretMediaVaultState.hasPassword) "Password Locked" else "Tap to set password"} • ${secretMediaVaultState.items.size} saved",
                                        accent = NeonMagenta,
                                        testTag = "settings_secret_media_vault",
                                        onClick = onOpenSecretMediaVault
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Emergency Shake-to-Hide (Panic Gesture)", "shake double scratchpad")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.Vibration,
                                        title = "Emergency Shake-to-Hide (Panic Gesture)",
                                        subtitle = "Double-shake to hide chat",
                                        checked = prefs.emergencyShakeToHideEnabled,
                                        accent = if (prefs.emergencyShakeToHideEnabled) NeonMint else NeonOrange,
                                        testTag = "settings_emergency_shake_to_hide",
                                        onCheckedChange = { viewModel.setEmergencyShakeToHideEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("App Icon & Name Disguise", "calculator disguise stealth")) {
                                    val disguiseMode = AppDisguiseMode.fromId(prefs.appDisguiseModeId)
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = "App Icon & Name Disguise",
                                        subtitle = disguiseMode.label,
                                        accent = if (disguiseMode == AppDisguiseMode.DEFAULT) NeonCyan else NeonOrange,
                                        testTag = "settings_app_disguise",
                                        onClick = onOpenAppDisguise
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. CHAT & MEDIA (Electric Violet)
                if (showMediaSection) {
                    item(key = "section_media") {
                        HolographicLiquidGlassCapsule(
                            title = "VANISH MODE, THEMES & APP CONTROLS",
                            accent = ElectricViolet,
                            shimmerProgress = shimmerOffset
                        ) {
                            Column {
                                // Smart Lighting & Flash Alerts
                                if (matchesQuery("Reels Edge Glow")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = "Reels Edge Glow",
                                        subtitle = "Neon cyan & magenta border on Reels, calls & chats",
                                        checked = prefs.reelsEdgeGlowEnabled,
                                        accent = NeonCyan,
                                        testTag = "settings_reels_edge_glow",
                                        onCheckedChange = { viewModel.setReelsEdgeGlowEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Beat-Reactive Edge Glow")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.GraphicEq,
                                        title = "Beat-Reactive Edge Glow",
                                        subtitle = "Sync neon screen border pulse to Reels & music beats",
                                        checked = prefs.beatReactiveEdgeGlowEnabled,
                                        accent = ElectricViolet,
                                        testTag = "settings_beat_reactive_edge_glow",
                                        onCheckedChange = { viewModel.setBeatReactiveEdgeGlowEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Call Flash Alert")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.FlashOn,
                                        title = "Call Flash Alert",
                                        subtitle = "Blink rear LED flash during incoming calls",
                                        checked = prefs.callFlashAlertEnabled,
                                        accent = NeonMagenta,
                                        testTag = "settings_call_flash_alert",
                                        onCheckedChange = { viewModel.setCallFlashAlertEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Message Flash Alert")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.NotificationsActive,
                                        title = "Message Flash Alert",
                                        subtitle = "Quick 3-flash rear LED burst on new messages",
                                        checked = prefs.messageFlashAlertEnabled,
                                        accent = NeonMint,
                                        testTag = "settings_message_flash_alert",
                                        onCheckedChange = { viewModel.setMessageFlashAlertEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("VIP Friend Light & Vibe")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Vibration,
                                        title = "VIP Friend Light & Vibe",
                                        subtitle = "${prefs.contactAlertStyles.size} custom friend alerts",
                                        accent = NeonMagenta,
                                        testTag = "settings_vip_friend_alerts",
                                        onClick = onOpenVipAlerts
                                    )
                                    CapsuleDivider()
                                }

                                // Themes & Wallpaper
                                val activeTheme = XfloxAppTheme.fromId(prefs.appThemeId)
                                if (matchesQuery("Dark Neon Themes", "AMOLED Cyberpunk Matrix Crimson Midnight")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = "Dark Neon Themes (6 Modes)",
                                        subtitle = "${activeTheme.label} • ${activeTheme.description}",
                                        accent = activeTheme.primaryAccent,
                                        testTag = "settings_app_theme",
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.APPEARANCE_THEME) }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        XfloxAppTheme.entries.forEach { mode ->
                                            val isSelected = activeTheme == mode
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { viewModel.setAppTheme(mode.id) }
                                                    .testTag("settings_quick_theme_${mode.id}"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(mode.bgTop)
                                                        .border(
                                                            width = if (isSelected) 2.2.dp else 1.dp,
                                                            brush = Brush.linearGradient(
                                                                if (isSelected) listOf(mode.primaryAccent, mode.secondaryAccent)
                                                                else listOf(GlassBorderLight, GlassBorderLight)
                                                            ),
                                                            shape = CircleShape
                                                        )
                                                        .padding(3.5.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clip(CircleShape)
                                                            .background(
                                                                Brush.linearGradient(
                                                                    listOf(mode.primaryAccent, mode.secondaryAccent)
                                                                )
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Set Custom Chat/App Wallpaper", "background photo blur dim")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.PhotoLibrary,
                                        title = "Set Custom Chat/App Wallpaper",
                                        subtitle = if (prefs.customWallpaperPath.isNotBlank()) {
                                            "Photo active • ${prefs.wallpaperBlurDp.toInt()}dp blur"
                                        } else {
                                            "Pick gallery photo, blur/dimness or reset"
                                        },
                                        accent = activeTheme.secondaryAccent,
                                        testTag = "settings_custom_wallpaper",
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.CUSTOM_WALLPAPER) }
                                    )
                                    CapsuleDivider()
                                }

                                // Air Gestures & Call Effects
                                if (matchesQuery("Touchless Air Gestures", "palm wave fist thumbs up")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.AutoAwesome,
                                        title = "Master Air Gestures",
                                        subtitle = if (prefs.touchlessAirGesturesEnabled) "Hands-free front camera active" else "Control chats hands-free",
                                        checked = prefs.touchlessAirGesturesEnabled,
                                        accent = NeonCyan,
                                        testTag = "settings_air_gestures_master",
                                        onCheckedChange = { viewModel.setTouchlessAirGesturesEnabled(it) }
                                    )
                                    if (prefs.touchlessAirGesturesEnabled) {
                                        CapsuleDivider()
                                        LiquidGlassSwitchRow(
                                            icon = Icons.Rounded.SwipeRight,
                                            title = "Open Palm Wave",
                                            subtitle = "Wave to switch chat",
                                            checked = prefs.airGesturePalmWaveEnabled,
                                            accent = NeonCyan,
                                            testTag = "settings_air_gesture_palm_wave",
                                            onCheckedChange = { viewModel.setAirGesturePalmWaveEnabled(it) }
                                        )
                                        CapsuleDivider()
                                        LiquidGlassSwitchRow(
                                            icon = Icons.Rounded.Mic,
                                            title = "Closed Fist Voice Note",
                                            subtitle = "Hold to record • Open to send",
                                            checked = prefs.airGestureClosedFistEnabled,
                                            accent = NeonMagenta,
                                            testTag = "settings_air_gesture_closed_fist",
                                            onCheckedChange = { viewModel.setAirGestureClosedFistEnabled(it) }
                                        )
                                        CapsuleDivider()
                                        LiquidGlassSwitchRow(
                                            icon = Icons.Rounded.ThumbUp,
                                            title = "Thumbs Up Like",
                                            subtitle = "Send Like reaction",
                                            checked = prefs.airGestureThumbsUpEnabled,
                                            accent = NeonMint,
                                            testTag = "settings_air_gesture_thumbs_up",
                                            onCheckedChange = { viewModel.setAirGestureThumbsUpEnabled(it) }
                                        )
                                    }
                                    CapsuleDivider()
                                }
                                if (matchesQuery("In-Call Voice Changer", "bass robot chipmunk")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.GraphicEq,
                                        title = "In-Call Voice Changer",
                                        subtitle = "Normal • Bass • Robot • Chipmunk",
                                        checked = prefs.callVoiceChangerEnabled,
                                        accent = ElectricViolet,
                                        testTag = "settings_call_voice_changer",
                                        onCheckedChange = { viewModel.setCallVoiceChangerEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Watch Together / Screen Share")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.Videocam,
                                        title = "Watch Together / Screen Share",
                                        subtitle = "In-call screen share",
                                        checked = prefs.callWatchTogetherEnabled,
                                        accent = NeonCyan,
                                        testTag = "settings_call_watch_together",
                                        onCheckedChange = { viewModel.setCallWatchTogetherEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }

                                // Smart Battery & Encrypted Backup
                                if (matchesQuery("Smart Battery & Data Saver Mode", "performance battery 20%")) {
                                    val batteryStatus = LocalDeviceBatteryStatus.current
                                    val powerSaveNow = LocalSmartPowerSaveActive.current
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.BatterySaver,
                                        title = "Smart Battery & Data Saver Mode",
                                        subtitle = if (powerSaveNow) {
                                            "ACTIVE NOW (${batteryStatus.levelPercent}%)"
                                        } else {
                                            "Battery: ${batteryStatus.levelPercent}% • Auto below 20%"
                                        },
                                        checked = prefs.smartBatterySaverEnabled,
                                        accent = if (powerSaveNow) NeonOrange else NeonMint,
                                        testTag = "settings_smart_battery_saver",
                                        onCheckedChange = { viewModel.setSmartBatterySaverEnabled(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Encrypted Local Chat Backup", "export restore backup")) {
                                    val lastBackupSummary = remember(prefs.lastBackupTimestampMs, prefs.lastBackupMessageCount, backupStatusNote) {
                                        backupStatusNote ?: if (prefs.lastBackupTimestampMs > 0L) {
                                            val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                            "Last: ${fmt.format(Date(prefs.lastBackupTimestampMs))} • ${prefs.lastBackupMessageCount} msgs"
                                        } else {
                                            "AES-256-GCM local backup (.xfloxbak)"
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Cyber3DNeonBadge(icon = Icons.Rounded.Backup, accent = NeonCyan)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Encrypted Local Chat Backup",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = lastBackupSummary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (backupStatusNote != null) NeonMint else TextSecondary
                                                )
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                onClick = onExportBackup,
                                                shape = RoundedCornerShape(12.dp),
                                                color = NeonCyan.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("settings_export_backup_button")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("Export", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                }
                                            }
                                            Surface(
                                                onClick = onRestoreBackup,
                                                shape = RoundedCornerShape(12.dp),
                                                color = NeonMint.copy(alpha = 0.14f),
                                                border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("settings_restore_backup_button")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(Icons.Rounded.CloudDownload, null, tint = NeonMint, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Restore", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                }
                                            }
                                        }
                                    }
                                    CapsuleDivider()
                                }

                                // Interactions & App Media
                                if (matchesQuery("Hidden Words", "filtered words")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.FilterList,
                                        title = "Hidden Words",
                                        subtitle = "${prefs.hiddenWords.size} filtered terms",
                                        accent = NeonCyan,
                                        testTag = "settings_hidden_words",
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.HIDDEN_WORDS) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Follow & Invite Friends")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Share,
                                        title = "Follow & Invite Friends",
                                        subtitle = "Share X Flox invite link",
                                        accent = NeonMagenta,
                                        testTag = "settings_invite_friends",
                                        onClick = {
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Join me on X Flox (${profile.handle.ifBlank { profile.shortCode }}) for mutual-follow encrypted chats, 24h Stories & HD calls!"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, "Invite Friends to X Flox"))
                                        }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Favorites")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.StarBorder,
                                        title = "Favorites",
                                        subtitle = "${prefs.favoritesUids.size} creators prioritized",
                                        accent = NeonGold,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.FAVORITES) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Muted Accounts")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.AutoMirrored.Rounded.VolumeOff,
                                        title = "Muted Accounts",
                                        subtitle = "${prefs.mutedUids.size} muted profiles",
                                        accent = NeonOrange,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.MUTED_ACCOUNTS) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Content Preferences")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Tune,
                                        title = "Content Preferences",
                                        subtitle = prefs.contentPreferenceMode,
                                        accent = NeonCyan,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.CONTENT_PREFERENCES) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Like & Share Counts")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.FavoriteBorder,
                                        title = "Like & Share Counts",
                                        subtitle = "Show like counts on Reels",
                                        checked = prefs.showLikeShareCounts,
                                        accent = NeonMagenta,
                                        testTag = "toggle_like_counts",
                                        onCheckedChange = { viewModel.setShowLikeShareCounts(it) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Device Permissions")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.PermDeviceInformation,
                                        title = "Device Permissions",
                                        subtitle = "Android system app permissions",
                                        accent = NeonMint,
                                        testTag = "settings_device_permissions",
                                        onClick = {
                                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                data = Uri.fromParts("package", context.packageName, null)
                                            }
                                            context.startActivity(intent)
                                        }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Archiving & Downloading")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Archive,
                                        title = "Archiving & Downloading",
                                        subtitle = if (prefs.allowDownloads) "Downloads enabled" else "Downloads off",
                                        accent = NeonCyan,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.ARCHIVING_DOWNLOADS) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Accessibility")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.AccessibilityNew,
                                        title = "Accessibility",
                                        subtitle = if (prefs.highContrastCaptions) "High-contrast captions on" else "Standard captions",
                                        accent = NeonMint,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.ACCESSIBILITY) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Language & Translations")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.Language,
                                        title = "Language & Translations",
                                        subtitle = prefs.languageLabel,
                                        accent = NeonCyan,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.LANGUAGE) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Data Usage & Media Quality", "data saver video reels quality 480p 1080p auto")) {
                                    LiquidGlassSwitchRow(
                                        icon = Icons.Rounded.DataUsage,
                                        title = "Data Usage & Media Quality",
                                        subtitle = if (prefs.dataSaverEnabled) "Data Saver ON" else "Adaptive streaming",
                                        checked = prefs.dataSaverEnabled,
                                        accent = NeonOrange,
                                        testTag = "toggle_data_saver",
                                        onCheckedChange = { viewModel.setDataSaver(it) }
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Video & Reels Quality",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(
                                                "AUTO" to "Auto",
                                                "DATA_SAVER_480P" to "Data Saver 480p",
                                                "HIGH_1080P" to "High Quality 1080p"
                                            ).forEach { (key, label) ->
                                                val selected = prefs.videoReelsQuality.equals(key, ignoreCase = true)
                                                Surface(
                                                    onClick = { viewModel.setVideoReelsQuality(key) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (selected) NeonCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selected) NeonCyan else GlassBorderLight.copy(alpha = 0.4f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("reels_quality_${key.lowercase()}")
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                                fontSize = 10.5.sp
                                                            ),
                                                            color = if (selected) Color.White else TextSecondary,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 2
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Reels Voice & Hand Gesture")) {
                                    val voiceLabel = if (prefs.reelsVoiceControlEnabled) "Voice ON" else "Voice OFF"
                                    val gestureLabel = if (prefs.reelsHandGestureEnabled) "Gesture ON" else "Gesture OFF"
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.RecordVoiceOver,
                                        title = "Reels Voice & Hand Gesture",
                                        subtitle = "$voiceLabel • $gestureLabel",
                                        accent = NeonCyan,
                                        testTag = "settings_reels_hands_free",
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.REELS_HANDS_FREE) }
                                    )
                                    CapsuleDivider()
                                }
                                if (matchesQuery("Supervision for Teen Accounts")) {
                                    LiquidGlassActionRow(
                                        icon = Icons.Rounded.FamilyRestroom,
                                        title = "Supervision for Teen Accounts",
                                        subtitle = if (prefs.teenSupervisionEnabled) "Teen Safety Guard active" else "Family safety",
                                        accent = NeonMint,
                                        onClick = { onOpenActiveSheet(ActiveSettingsSheet.TEEN_SUPERVISION) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. APPS, INSIGHTS & AI (Electric Violet)
                if (showAppsSection) {
                    item(key = "section_apps") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HolographicLiquidGlassCapsule(
                                title = "APPS, XAI & INSIGHTS",
                                accent = ElectricViolet,
                                shimmerProgress = shimmerOffset
                            ) {
                                Column {
                                    if (matchesQuery("Your Dashboard")) {
                                        val dashFollowersText = formatCompactCount(
                                            viewModel.totalFollowersFor(profile, realFollowersOverride = followersCount)
                                        )
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Analytics,
                                            title = "Your Dashboard",
                                            subtitle = "$dashFollowersText followers • ${formatCompactCount(followingCount)} following",
                                            accent = NeonOrange,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.YOUR_DASHBOARD) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("Account Type & Tools")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Badge,
                                            title = "Account Type & Tools",
                                            subtitle = "${prefs.accountType} Account",
                                            accent = NeonMagenta,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.ACCOUNT_TYPE) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("Orders & Payments")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Payment,
                                            title = "Orders & Payments",
                                            subtitle = "Creator payouts & billing",
                                            accent = NeonGold,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.ORDERS_PAYMENTS) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("Help & Support")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                            title = "Help & Support",
                                            subtitle = "Tickets & Live Support Chat",
                                            accent = NeonMint,
                                            testTag = "settings_help_support",
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.HELP_SUPPORT) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("XAI Support Assistant", "Gemini AI")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.AutoAwesome,
                                            title = "XAI Support Assistant",
                                            subtitle = "Smart AI Assistant",
                                            accent = NeonCyan,
                                            testTag = "xai_assistant_button",
                                            onClick = onOpenXai
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("AI Voice Calculator", "calculator hisaab mic math")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Calculate,
                                            title = "AI Voice Calculator",
                                            subtitle = "Speak or type math • Speaks answer",
                                            accent = NeonMint,
                                            testTag = "settings_ai_calculator",
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.CALCULATOR) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("My Apps • App Store", "creator apps apk")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Storefront,
                                            title = "My Apps • App Store",
                                            subtitle = if (myApps.isEmpty()) "Browse & install creator apps" else "${myApps.size} creator app${if (myApps.size == 1) "" else "s"} ready",
                                            accent = NeonMagenta,
                                            testTag = "settings_my_apps_button",
                                            onClick = onOpenMyApps
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("Privacy Center")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.PrivacyTip,
                                            title = "Privacy Center",
                                            subtitle = "Encryption & timers",
                                            accent = NeonCyan,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.PRIVACY_CENTER) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("Account Status")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.VerifiedUser,
                                            title = "Account Status",
                                            subtitle = if (profile.isSuspended) "Suspended" else "In good standing",
                                            accent = NeonMint,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.ACCOUNT_STATUS) }
                                        )
                                        CapsuleDivider()
                                    }
                                    if (matchesQuery("About X Flox")) {
                                        LiquidGlassActionRow(
                                            icon = Icons.Rounded.Info,
                                            title = "About X Flox",
                                            subtitle = "Version 1.0",
                                            accent = ElectricViolet,
                                            onClick = { onOpenActiveSheet(ActiveSettingsSheet.ABOUT_XFLOX) }
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("sign_out_button"),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, NeonDanger.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = NeonDanger)
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = com.arshfaris.xflox.model.tr("Log Out"),
                                    color = NeonDanger,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HolographicLiquidGlassCapsule(
    title: String,
    accent: Color,
    shimmerProgress: Float,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = accent.copy(alpha = 0.16f),
                spotColor = accent.copy(alpha = 0.20f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xD90B1020),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.14f),
                    accent.copy(alpha = 0.28f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val x = size.width * shimmerProgress
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.06f),
                                accent.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            start = Offset(x - 120f, 0f),
                            end = Offset(x + 120f, size.height)
                        ),
                        start = Offset(x, 0f),
                        end = Offset(x + 80f, size.height),
                        strokeWidth = 110f
                    )
                }
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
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
                            letterSpacing = 1.sp
                        ),
                        color = accent
                    )
                }
                content()
            }
        }
    }
}

@Composable
private fun LiquidGlassActionRow(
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
            .heightIn(min = 56.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Cyber3DNeonBadge(icon = icon, accent = accent)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = com.arshfaris.xflox.model.tr(title),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Text(
                text = com.arshfaris.xflox.model.tr(subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.88f)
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
private fun LiquidGlassSwitchRow(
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
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Cyber3DNeonBadge(icon = icon, accent = if (checked) accent else TextSecondary)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = com.arshfaris.xflox.model.tr(title),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Text(
                text = com.arshfaris.xflox.model.tr(subtitle),
                style = MaterialTheme.typography.labelSmall,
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
private fun CapsuleDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.07f),
        thickness = 0.75.dp,
        modifier = Modifier.padding(horizontal = 14.dp)
    )
}
