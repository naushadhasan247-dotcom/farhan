package com.arshfaris.xflox.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arshfaris.xflox.ads.AdManager
import com.arshfaris.xflox.model.PresencePrivacyPolicy
import com.arshfaris.xflox.model.isVipActive
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.components.GlowingVipTickBadge
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.isFounderAdminProfile
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import kotlinx.coroutines.delay

@Composable
fun ProfileVisitorsDialog(
    viewModel: XfloxViewModel,
    onSelectVisitor: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) {
        var c: Context? = context
        while (c is ContextWrapper) {
            if (c is Activity) break
            c = c.baseContext
        }
        c as? Activity
    }

    val visitors by viewModel.profileVisitors.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val isAdminUser by viewModel.isAdminUser.collectAsStateWithLifecycle()

    val isOwnerOrAdmin = isFounderAdminProfile(currentUser) || isAdminUser
    val hasUnlockedAccess = isOwnerOrAdmin || currentUser.isVipActive
    val usersByUid = remember(users) { users.associateBy { it.uid } }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var adStatus by remember { mutableStateOf<String?>(null) }
    var isClaimingVip by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshProfileVisitors()
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(5_000L)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CosmicBgTop.copy(alpha = 0.97f))
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("profile_visitors_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profile Visitors",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isOwnerOrAdmin) ObsidianGoldPalette.GoldLight else TextPrimary
                        )
                        Text(
                            text = "${visitors.size} total visit${if (visitors.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                    IconButton(
                        onClick = { viewModel.refreshProfileVisitors() },
                        modifier = Modifier.testTag("profile_visitors_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh visitors",
                            tint = NeonCyan
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    borderBrush = Brush.horizontalGradient(
                        if (hasUnlockedAccess) listOf(NeonGold, NeonCyan)
                        else listOf(NeonViolet.copy(alpha = 0.7f), NeonMagenta.copy(alpha = 0.6f))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasUnlockedAccess) NeonGold.copy(alpha = 0.16f)
                                    else NeonViolet.copy(alpha = 0.18f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasUnlockedAccess) Icons.Rounded.Visibility else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (hasUnlockedAccess) NeonGold else NeonMagenta
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isOwnerOrAdmin -> "Founder Full Visitor Access"
                                    currentUser.isVipActive -> "VIP Badge Unlocked"
                                    else -> "Unlock Who Viewed Your Profile"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (hasUnlockedAccess) NeonGold else TextPrimary
                            )
                            Text(
                                text = if (hasUnlockedAccess) {
                                    "See everyone who opened your profile with exact timestamps."
                                } else {
                                    "${visitors.size} profile view${if (visitors.size == 1) "" else "s"} recorded • Activate VIP Yellow Tick to reveal names & photos."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (!hasUnlockedAccess) {
                    if (!adStatus.isNullOrBlank()) {
                        Text(
                            text = adStatus.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    Button(
                        enabled = !isClaimingVip,
                        onClick = {
                            val host = activity
                            if (host == null) {
                                adStatus = "Unable to load rewarded ad from this screen"
                                return@Button
                            }
                            isClaimingVip = true
                            adStatus = "Loading rewarded video ad..."
                            AdManager.showFirstConfiguredRewarded(
                                activity = host,
                                onReward = {
                                    adStatus = "Unlocking VIP Badge..."
                                    viewModel.claimVipTickReward { res ->
                                        isClaimingVip = false
                                        adStatus = if (res.isSuccess) {
                                            "VIP Badge active! Visitors unlocked."
                                        } else {
                                            res.exceptionOrNull()?.localizedMessage ?: "Failed to activate VIP"
                                        }
                                    }
                                },
                                onStatus = { status ->
                                    adStatus = status
                                    if (!status.startsWith("Loading", ignoreCase = true)) {
                                        isClaimingVip = false
                                    }
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_visitors_unlock_vip_button"),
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
                                text = if (isClaimingVip) "Loading VIP Reward..." else "Get VIP Badge to unlock",
                                color = Color(0xFF1A1200),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                if (visitors.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No profile visitors yet.\nVisits appear here when others inspect your profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("profile_visitors_list"),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(visitors, key = { "${it.viewerUid}_${it.viewedAt}" }) { visitor ->
                            val resolved = usersByUid[visitor.viewerUid]
                            val displayName = resolved?.displayName?.ifBlank { visitor.viewerName }
                                ?: visitor.viewerName.ifBlank { "X Flox Member" }
                            val photoUrl = resolved?.photoUrl?.ifBlank { visitor.viewerPhotoUrl }
                                ?: visitor.viewerPhotoUrl
                            val handle = resolved?.handle?.trim()?.removePrefix("@").orEmpty()
                            val isVisitorFounder = resolved != null && isFounderAdminProfile(resolved)
                            val visitedLabel = PresencePrivacyPolicy.formatExactElapsedLabel(
                                prefix = "Visited",
                                timestampMillis = visitor.viewedAt,
                                nowMillis = nowMs
                            ).ifBlank { "Visited just now" }

                            val blurModifier = if (!hasUnlockedAccess) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    Modifier.blur(10.dp).alpha(0.65f)
                                } else {
                                    Modifier.alpha(0.22f)
                                }
                            } else {
                                Modifier
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (hasUnlockedAccess) GlassBorderLight.copy(alpha = 0.4f)
                                    else NeonViolet.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .then(
                                        if (hasUnlockedAccess) {
                                            Modifier.clickable { onSelectVisitor(visitor.viewerUid) }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(blurModifier)
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UserAvatar(
                                            photoUrl = if (hasUnlockedAccess) photoUrl else "",
                                            displayName = if (hasUnlockedAccess) displayName else "?",
                                            size = 44.dp
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = if (hasUnlockedAccess) displayName else "X Flox Visitor",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (hasUnlockedAccess) {
                                                    if (isVisitorFounder) {
                                                        FounderCrownVerifiedBadge(size = 15.dp)
                                                    } else if (resolved?.isVipActive == true) {
                                                        GlowingVipTickBadge(size = 15.dp)
                                                    }
                                                }
                                            }
                                            if (hasUnlockedAccess && handle.isNotBlank()) {
                                                Text(
                                                    text = "@$handle",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NeonCyan,
                                                    maxLines = 1
                                                )
                                            }
                                            Text(
                                                text = visitedLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonMint
                                            )
                                        }
                                    }

                                    if (!hasUnlockedAccess) {
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .padding(end = 14.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Color(0xDD1A1104))
                                                .border(1.dp, NeonGold.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "VIP locked",
                                                tint = NeonGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "VIP Only",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = NeonGold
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
