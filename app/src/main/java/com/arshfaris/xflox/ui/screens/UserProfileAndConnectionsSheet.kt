package com.arshfaris.xflox.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PeopleOutline
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.arshfaris.xflox.model.FollowStatus
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.computeChatId
import com.arshfaris.xflox.model.effectiveXfxId
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.model.formatCompactCount
import com.arshfaris.xflox.ui.components.ChatVideoThumbnail
import com.arshfaris.xflox.ui.components.FollowActionButton
import com.arshfaris.xflox.ui.components.FullScreenMediaViewerDialog
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.IridescentChromePalette
import com.arshfaris.xflox.ui.components.IridescentLiquidChromeAvatarRing
import com.arshfaris.xflox.ui.components.IridescentLiquidWavePodRow
import com.arshfaris.xflox.ui.components.IridescentObsidianBackdrop
import com.arshfaris.xflox.ui.components.IridescentObsidianCard
import com.arshfaris.xflox.ui.components.MediaViewerPayload
import com.arshfaris.xflox.ui.components.OrganicTelemetryPodData
import com.arshfaris.xflox.ui.components.TypingBubbleOverlayHost
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel

enum class ConnectionsSheetMode(val title: String, val emptyMessage: String) {
    FOLLOWERS("Floxers", "No Floxers yet"),
    FOLLOWING("Floxing", "Not floxing anyone yet")
}

@Composable
fun UnfollowConfirmDialog(
    user: UserProfile,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val label = user.handle.ifBlank { user.displayName.ifBlank { "this user" } }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UserAvatar(
                    photoUrl = user.photoUrl,
                    displayName = user.displayName.ifBlank { label },
                    size = 42.dp
                )
                Text(
                    text = "Unfloxer $label?",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Text(
                text = "Your Floxing count and their Floxers count will update immediately. Private chat & HD calls require mutual Flox.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = NeonDanger),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_unfollow_button")
            ) {
                Text("Unfloxer", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun FloxersFloxingSheet(
    targetUid: String,
    initialMode: ConnectionsSheetMode,
    viewModel: XfloxViewModel,
    onSelectUserProfile: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val floxerCountsMap by viewModel.userFloxerCounts.collectAsStateWithLifecycle()
    val myUid = viewModel.currentUserId
    val myFloxers by viewModel.floxers.collectAsStateWithLifecycle()
    val myFloxing by viewModel.floxing.collectAsStateWithLifecycle()

    val targetFloxers by remember(targetUid) {
        viewModel.observeFloxersForUser(targetUid)
    }.collectAsStateWithLifecycle(initialValue = emptySet())

    val targetFloxing by remember(targetUid) {
        viewModel.observeFloxingForUser(targetUid)
    }.collectAsStateWithLifecycle(initialValue = emptySet())

    LaunchedEffect(targetUid) {
        viewModel.refreshConnectionsFromCustomServer(targetUid)
    }

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingUnfollowUser by remember { mutableStateOf<UserProfile?>(null) }

    val usersByUid = remember(allUsers) { allUsers.associateBy { it.uid } }
    val activeUidSet = if (mode == ConnectionsSheetMode.FOLLOWERS) targetFloxers else targetFloxing

    val listedUsers = remember(activeUidSet, usersByUid, searchQuery) {
        activeUidSet
            .map { uid ->
                usersByUid[uid] ?: UserProfile(
                    uid = uid,
                    displayName = "Xflox User",
                    handle = ""
                )
            }
            .filter { user ->
                searchQuery.isBlank() ||
                    user.displayName.contains(searchQuery, ignoreCase = true) ||
                    user.handle.contains(searchQuery, ignoreCase = true) ||
                    user.effectiveXfxId.contains(searchQuery, ignoreCase = true)
            }
            .sortedBy { it.displayName.lowercase() }
    }

    val targetProfile = usersByUid[targetUid]
    val headerOwnerLabel = if (targetUid == myUid) {
        "Your"
    } else {
        targetProfile?.handle?.ifBlank { targetProfile.displayName } ?: "User"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        TypingBubbleOverlayHost {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.74f))
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(min = 380.dp, max = 680.dp)
                    .testTag("connections_sheet_${mode.name.lowercase()}"),
                cornerRadius = 24.dp,
                borderBrush = Brush.linearGradient(
                    listOf(NeonCyan.copy(alpha = 0.65f), NeonViolet.copy(alpha = 0.45f), NeonMagenta.copy(alpha = 0.65f))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$headerOwnerLabel ${mode.title}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Live synced counts • Tap any profile to inspect",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("connections_sheet_close")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close list",
                                tint = TextPrimary
                            )
                        }
                    }

                    // Mode switcher tabs (Floxers | Floxing) with live counts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val targetTotalFloxers = if (targetProfile != null) {
                            viewModel.totalFloxersFor(
                                user = targetProfile,
                                realFloxersOverride = targetFloxers.size,
                                floxerCountsMap = floxerCountsMap
                            )
                        } else {
                            targetFloxers.size.toLong()
                        }
                        ConnectionsModeTab(
                            label = "Floxers (${formatCompactCount(targetTotalFloxers)})",
                            selected = mode == ConnectionsSheetMode.FOLLOWERS,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("connections_tab_floxers"),
                            onClick = { mode = ConnectionsSheetMode.FOLLOWERS }
                        )
                        val targetTotalFloxing = if (targetProfile != null) {
                            viewModel.totalFloxingFor(
                                user = targetProfile,
                                localFloxingCount = targetFloxing.size
                            )
                        } else {
                            targetFloxing.size.toLong()
                        }
                        ConnectionsModeTab(
                            label = "Floxing (${formatCompactCount(targetTotalFloxing)})",
                            selected = mode == ConnectionsSheetMode.FOLLOWING,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("connections_tab_floxing"),
                            onClick = { mode = ConnectionsSheetMode.FOLLOWING }
                        )
                    }

                    // Search bar
                    if (activeUidSet.size > 2 || searchQuery.isNotBlank()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search name or username", color = TextSecondary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .typingLoveBubbleAnchor(searchQuery)
                                .testTag("connections_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = GlassBorderLight,
                                focusedContainerColor = GlassSurface.copy(alpha = 0.72f),
                                unfocusedContainerColor = GlassSurface.copy(alpha = 0.45f),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    // User list or empty state
                    if (listedUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(min = 210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PeopleOutline,
                                    contentDescription = null,
                                    tint = NeonCyan.copy(alpha = 0.8f),
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No matching users" else mode.emptyMessage,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (mode == ConnectionsSheetMode.FOLLOWERS) {
                                        "When people follow this account, they'll appear here live."
                                    } else {
                                        "Accounts followed by this profile appear here live."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(listedUsers, key = { it.uid }) { user ->
                                val isSelf = user.uid == myUid
                                val followStatus = when {
                                    isSelf -> FollowStatus.MUTUAL
                                    user.uid in myFloxing && user.uid in myFloxers -> FollowStatus.MUTUAL
                                    user.uid in myFloxing -> FollowStatus.FOLLOWING
                                    user.uid in myFloxers -> FollowStatus.FOLLOW_BACK
                                    else -> FollowStatus.NONE
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(0.8.dp, GlassBorderLight.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                        .clickable {
                                            if (!isSelf) onSelectUserProfile(user.uid)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("connection_row_${user.uid}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val isConnFounder = com.arshfaris.xflox.ui.components.isFounderAdminProfile(user)
                                    if (isConnFounder) {
                                        com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing(
                                            avatarSize = 46.dp,
                                            ringWidth = 2.dp
                                        ) {
                                            UserAvatar(
                                                photoUrl = user.photoUrl,
                                                displayName = user.displayName,
                                                size = 46.dp
                                            )
                                        }
                                    } else {
                                        UserAvatar(
                                            photoUrl = user.photoUrl,
                                            displayName = user.displayName,
                                            size = 46.dp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = user.displayName.ifBlank { "Xflox User" },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isConnFounder) com.arshfaris.xflox.ui.components.ObsidianGoldPalette.GoldBright else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isConnFounder) {
                                                com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge(size = 15.dp)
                                            } else if (user.isVipActive) {
                                                com.arshfaris.xflox.ui.components.GlowingVipTickBadge(size = 15.dp)
                                            } else if (user.faceVerified) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = "Verified",
                                                    tint = Color(0xFF38BDF8),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        val cardTotalFloxers = viewModel.totalFloxersFor(
                                            user = user,
                                            floxerCountsMap = floxerCountsMap
                                        )
                                        Text(
                                            text = "@${user.handle.trim().removePrefix("@").ifBlank { user.effectiveXfxId }} • ${formatCompactCount(cardTotalFloxers)} floxers",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!isSelf && followStatus == FollowStatus.FOLLOW_BACK) {
                                            Text(
                                                text = "Floxes you",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonOrange
                                            )
                                        } else if (!isSelf && followStatus == FollowStatus.MUTUAL) {
                                            Text(
                                                text = "Mutual Flox",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonMint
                                            )
                                        }
                                    }
                                    if (!isSelf) {
                                        FollowActionButton(
                                            status = followStatus,
                                            onClick = {
                                                if (followStatus == FollowStatus.FOLLOWING || followStatus == FollowStatus.MUTUAL) {
                                                    pendingUnfollowUser = user
                                                } else {
                                                    viewModel.toggleFollow(user.uid)
                                                }
                                            },
                                            testTag = "connection_follow_${user.uid}"
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.08f)
                                        ) {
                                            Text(
                                                text = "You",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

    val toUnfollow = pendingUnfollowUser
    if (toUnfollow != null) {
        UnfollowConfirmDialog(
            user = toUnfollow,
            onConfirm = {
                viewModel.toggleFollow(toUnfollow.uid)
                pendingUnfollowUser = null
            },
            onDismiss = { pendingUnfollowUser = null }
        )
    }
}

@Composable
fun OtherUserProfileDialog(
    targetUid: String,
    viewModel: XfloxViewModel,
    onOpenChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val feedPosts by viewModel.feedPosts.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val myUid = viewModel.currentUserId
    val myFloxers by viewModel.floxers.collectAsStateWithLifecycle()
    val myFloxing by viewModel.floxing.collectAsStateWithLifecycle()
    val founderFloxingUids by viewModel.founderFloxingUids.collectAsStateWithLifecycle()

    val targetFloxers by remember(targetUid) {
        viewModel.observeFloxersForUser(targetUid)
    }.collectAsStateWithLifecycle(initialValue = emptySet())

    val targetFloxing by remember(targetUid) {
        viewModel.observeFloxingForUser(targetUid)
    }.collectAsStateWithLifecycle(initialValue = emptySet())

    LaunchedEffect(targetUid) {
        viewModel.logProfileVisit(targetUid)
        viewModel.refreshConnectionsFromCustomServer(targetUid)
    }

    val user = remember(allUsers, targetUid) {
        allUsers.firstOrNull { it.uid == targetUid } ?: UserProfile(
            uid = targetUid,
            displayName = "Xflox Creator",
            handle = ""
        )
    }

    val isTargetFounder = com.arshfaris.xflox.ui.components.isFounderAdminProfile(user)
    val isFollowedByFounder = !isTargetFounder && (targetUid in founderFloxingUids)
    val animatedBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (isTargetFounder) {
            com.arshfaris.xflox.ui.components.ObsidianGoldPalette.ObsidianBg
        } else {
            CosmicBgTop.copy(alpha = 0.96f)
        },
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 480),
        label = "profile_bg_theme"
    )
    val animatedAccent by androidx.compose.animation.animateColorAsState(
        targetValue = if (isTargetFounder) {
            com.arshfaris.xflox.ui.components.ObsidianGoldPalette.GoldPrimary
        } else {
            NeonCyan
        },
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 480),
        label = "profile_accent_theme"
    )

    val userPosts = remember(feedPosts, targetUid) { feedPosts.filter { it.authorUid == targetUid } }
    val userReels = remember(reels, targetUid) { reels.filter { it.authorUid == targetUid } }

    val isSelf = targetUid == myUid
    val sharedChatId = remember(myUid, targetUid) { computeChatId(myUid, targetUid) }
    val chatMessages by remember(sharedChatId, isSelf) {
        if (isSelf || myUid.isBlank() || targetUid.isBlank()) {
            kotlinx.coroutines.flow.flowOf(emptyList())
        } else {
            viewModel.observeChatMessages(sharedChatId)
        }
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val sharedMediaItems = remember(chatMessages) {
        chatMessages
            .mapNotNull { msg ->
                when {
                    msg.videoUrl.isNotBlank() -> Triple(msg.id, msg.videoUrl, true)
                    msg.imageUrl.isNotBlank() -> Triple(msg.id, msg.imageUrl, false)
                    else -> null
                }
            }
            .reversed()
    }
    val followStatus = when {
        isSelf -> FollowStatus.MUTUAL
        targetUid in myFloxing && targetUid in myFloxers -> FollowStatus.MUTUAL
        targetUid in myFloxing -> FollowStatus.FOLLOWING
        targetUid in myFloxers -> FollowStatus.FOLLOW_BACK
        else -> FollowStatus.NONE
    }
    val isMutual = followStatus == FollowStatus.MUTUAL

    var selectedTab by remember { mutableIntStateOf(0) }
    var connectionsMode by remember { mutableStateOf<ConnectionsSheetMode?>(null) }
    var activeNestedUserUid by remember { mutableStateOf<String?>(null) }
    var showUnfollowConfirm by remember { mutableStateOf(false) }
    var activeMediaViewer by remember { mutableStateOf<MediaViewerPayload?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(IridescentChromePalette.ObsidianBgTop)
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            IridescentObsidianBackdrop(modifier = Modifier.fillMaxSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GlassSurface.copy(alpha = 0.85f))
                            .border(1.dp, animatedAccent.copy(alpha = 0.65f), CircleShape)
                            .testTag("other_profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = user.handle.trim().removePrefix("@").ifBlank { user.displayName.ifBlank { user.shortCode } },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isTargetFounder) com.arshfaris.xflox.ui.components.ObsidianGoldPalette.GoldBright else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isTargetFounder) {
                            com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge(size = 20.dp)
                        } else if (user.isVipActive) {
                            com.arshfaris.xflox.ui.components.GlowingVipTickBadge(size = 20.dp)
                        } else if (user.faceVerified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified Blue Tick",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Avatar + Identity Frosted Dark-Obsidian Card
                var profilePresenceNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(user.uid, user.isOnline, user.lastSeen, user.showOnlineStatus) {
                    while (true) {
                        profilePresenceNowMs = System.currentTimeMillis()
                        kotlinx.coroutines.delay(1_000L)
                    }
                }
                val visiblePresence = viewModel.resolveVisiblePresenceFor(user, profilePresenceNowMs)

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
                            Box(contentAlignment = Alignment.Center) {
                                if (isTargetFounder) {
                                    com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing(
                                        avatarSize = 76.dp,
                                        ringWidth = 3.dp
                                    ) {
                                        UserAvatar(
                                            photoUrl = user.photoUrl,
                                            displayName = user.displayName,
                                            size = 76.dp
                                        )
                                    }
                                } else {
                                    IridescentLiquidChromeAvatarRing(avatarSize = 76.dp) {
                                        UserAvatar(
                                            photoUrl = user.photoUrl,
                                            displayName = user.displayName,
                                            size = 76.dp
                                        )
                                    }
                                }
                                if (visiblePresence.visible && visiblePresence.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(IridescentChromePalette.ObsidianBgTop)
                                            .padding(3.dp)
                                            .clip(CircleShape)
                                            .background(IridescentChromePalette.EmeraldGlow)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = user.displayName.ifBlank { "Xflox Creator" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = IridescentChromePalette.TextCrisp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isTargetFounder) {
                                    com.arshfaris.xflox.ui.components.FounderTitlePill()
                                } else if (isFollowedByFounder) {
                                    com.arshfaris.xflox.ui.components.FollowedByFounderBadge()
                                }
                                if (visiblePresence.visible && visiblePresence.label.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (visiblePresence.isOnline) IridescentChromePalette.EmeraldGlow
                                                    else TextSecondary.copy(alpha = 0.6f)
                                                )
                                        )
                                        Text(
                                            text = visiblePresence.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (visiblePresence.isOnline) IridescentChromePalette.EmeraldGlow else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val xfxIdLabel = user.effectiveXfxId
                                    Surface(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(xfxIdLabel))
                                            viewModel.postStatusMessage("Copied $xfxIdLabel")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xB80E1220),
                                        border = BorderStroke(1.dp, IridescentChromePalette.ChromeSubtleBorderBrush)
                                    ) {
                                        Text(
                                            text = "XFX ID: $xfxIdLabel",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = IridescentChromePalette.ChromeCyan,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    if (!isSelf && followStatus == FollowStatus.FOLLOW_BACK) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = NeonOrange.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "Floxes you",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = NeonOrange,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    } else if (!isSelf && isMutual) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = NeonMint.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "Mutual Flox",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = NeonMint,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (user.bio.isNotBlank()) {
                            Text(
                                text = user.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IridescentChromePalette.TextSoft
                            )
                        }
                    }
                }

                // 3 Curved Organic Telemetry Pods (keeping floxers/floxing branding!)
                val totalFloxersCount = viewModel.totalFloxersFor(
                    user = user,
                    realFloxersOverride = targetFloxers.size
                )
                val totalFloxingCount = viewModel.totalFloxingFor(
                    user = user,
                    localFloxingCount = targetFloxing.size
                )
                IridescentLiquidWavePodRow(
                    pods = listOf(
                        OrganicTelemetryPodData(
                            label = com.arshfaris.xflox.model.tr("posts").uppercase(),
                            value = formatCompactCount(userPosts.size + userReels.size),
                            accent = IridescentChromePalette.ChromeCyan,
                            testTag = "other_profile_posts_stat",
                            onClick = { selectedTab = 0 }
                        ),
                        OrganicTelemetryPodData(
                            label = com.arshfaris.xflox.model.tr("floxers").uppercase(),
                            value = formatCompactCount(totalFloxersCount),
                            accent = IridescentChromePalette.ChromeViolet,
                            testTag = "other_profile_floxers_button",
                            onClick = { connectionsMode = ConnectionsSheetMode.FOLLOWERS }
                        ),
                        OrganicTelemetryPodData(
                            label = com.arshfaris.xflox.model.tr("floxing").uppercase(),
                            value = formatCompactCount(totalFloxingCount),
                            accent = IridescentChromePalette.ChromeMagenta,
                            testTag = "other_profile_floxing_button",
                            onClick = { connectionsMode = ConnectionsSheetMode.FOLLOWING }
                        )
                    )
                )

                // Follow / Follow Back / Floxing + Message buttons
                if (!isSelf) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FollowActionButton(
                            status = followStatus,
                            onClick = {
                                if (followStatus == FollowStatus.FOLLOWING || followStatus == FollowStatus.MUTUAL) {
                                    showUnfollowConfirm = true
                                } else {
                                    viewModel.toggleFollow(targetUid)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "other_profile_follow_button"
                        )
                        OutlinedButton(
                            onClick = {
                                if (isMutual) {
                                    onDismiss()
                                    onOpenChat(targetUid)
                                } else {
                                    viewModel.postStatusMessage("Flox each other to unlock chat & HD calls.")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("other_profile_message_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isMutual) NeonCyan.copy(alpha = 0.75f) else GlassBorderLight
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isMutual) NeonCyan.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f)
                            )
                        ) {
                            Icon(
                                imageVector = if (isMutual) Icons.Rounded.ChatBubble else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isMutual) NeonCyan else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isMutual) com.arshfaris.xflox.model.tr("Message") else com.arshfaris.xflox.model.tr("Locked"),
                                color = if (isMutual) NeonCyan else TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Posts | Reels | Shared Media Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OtherProfileTab(
                        icon = Icons.Rounded.GridOn,
                        label = "Posts (${userPosts.size})",
                        selected = selectedTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )
                    OtherProfileTab(
                        icon = Icons.Rounded.Movie,
                        label = "Reels (${userReels.size})",
                        selected = selectedTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                    if (!isSelf) {
                        OtherProfileTab(
                            icon = Icons.Rounded.PermMedia,
                            label = "Shared (${sharedMediaItems.size})",
                            selected = selectedTab == 2,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = 2 }
                        )
                    }
                }

                val gridItems = remember(selectedTab, userPosts, userReels, sharedMediaItems) {
                    when (selectedTab) {
                        0 -> userPosts.map { Triple(it.id, it.mediaUrl, it.isVideo) }
                        1 -> userReels.map { Triple(it.id, it.videoUrl, true) }
                        else -> sharedMediaItems
                    }
                }

                if (gridItems.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when (selectedTab) {
                                    0 -> Icons.Rounded.GridOn
                                    1 -> Icons.Rounded.Movie
                                    else -> Icons.Rounded.PermMedia
                                },
                                contentDescription = null,
                                tint = NeonMagenta.copy(alpha = 0.8f),
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = when (selectedTab) {
                                    0 -> "No posts yet"
                                    1 -> "No reels yet"
                                    else -> "No shared media yet"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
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
                                                    title = user.displayName.ifBlank { user.handle }
                                                )
                                            }
                                    ) {
                                        if (isVideo && selectedTab == 2) {
                                            ChatVideoThumbnail(
                                                videoUrl = mediaUrl,
                                                contentDescription = "Shared video",
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            AsyncImage(
                                                model = mediaUrl,
                                                contentDescription = if (isVideo) "Creator reel" else "Creator media",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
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
        }
    }

    if (showUnfollowConfirm) {
        UnfollowConfirmDialog(
            user = user,
            onConfirm = {
                viewModel.toggleFollow(targetUid)
                showUnfollowConfirm = false
            },
            onDismiss = { showUnfollowConfirm = false }
        )
    }

    val openMode = connectionsMode
    if (openMode != null) {
        FloxersFloxingSheet(
            targetUid = targetUid,
            initialMode = openMode,
            viewModel = viewModel,
            onSelectUserProfile = { clickedUid ->
                connectionsMode = null
                activeNestedUserUid = clickedUid
            },
            onDismiss = { connectionsMode = null }
        )
    }

    val nestedUid = activeNestedUserUid
    if (nestedUid != null) {
        OtherUserProfileDialog(
            targetUid = nestedUid,
            viewModel = viewModel,
            onOpenChat = { peerUid ->
                activeNestedUserUid = null
                onDismiss()
                onOpenChat(peerUid)
            },
            onDismiss = { activeNestedUserUid = null }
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
private fun ConnectionsModeTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.28f), NeonMagenta.copy(alpha = 0.28f)))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) NeonCyan.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ClickableStatBlock(
    countText: String,
    label: String,
    testTag: String,
    onClick: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = countText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (onClick != null) NeonCyan else TextSecondary
        )
    }
}

@Composable
private fun OtherProfileTab(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
                contentDescription = label,
                tint = if (selected) NeonCyan else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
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
