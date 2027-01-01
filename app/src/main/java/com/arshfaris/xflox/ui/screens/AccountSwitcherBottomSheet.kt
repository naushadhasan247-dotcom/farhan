package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arshfaris.xflox.data.MAX_SAVED_ACCOUNTS
import com.arshfaris.xflox.data.SavedAccountEntry
import com.arshfaris.xflox.data.SavedAccountsPolicy
import com.arshfaris.xflox.ui.components.FounderAnimatedGoldAvatarRing
import com.arshfaris.xflox.ui.components.FounderCrownVerifiedBadge
import com.arshfaris.xflox.ui.components.ObsidianGoldPalette
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.components.isFounderAdminEmail
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient

/**
 * Instagram-style multi-account switcher modal bottom sheet supporting up to 5 encrypted saved accounts.
 * Triggered by tapping the top username dropdown on Profile or long-pressing the Profile dock tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSwitcherBottomSheet(
    accounts: List<SavedAccountEntry>,
    activeUserId: String,
    onSwitchAccount: (SavedAccountEntry) -> Unit,
    onAddAccount: () -> Unit,
    onRemoveAccount: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canAddMore = SavedAccountsPolicy.canAddAccount(accounts)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF7080D1B),
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Switch Account",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "${accounts.size}/$MAX_SAVED_ACCOUNTS saved accounts • instant passwordless switch",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_account_switcher_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close account switcher",
                        tint = TextSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(accounts, key = { it.session.userId }) { entry ->
                    val session = entry.session
                    val isActive = session.userId == activeUserId
                    val isOwner = isFounderAdminEmail(session.email)
                    val displayHandle = session.username.trim().removePrefix("@")
                        .ifBlank { "xflox_${session.userId.take(6).lowercase()}" }

                    Surface(
                        onClick = { onSwitchAccount(entry) },
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isOwner && isActive -> ObsidianGoldPalette.ObsidianCard
                            isActive -> Color(0xFF101C33)
                            else -> Color(0xFF0E1422)
                        },
                        border = BorderStroke(
                            width = if (isActive) 1.3.dp else 1.dp,
                            color = when {
                                isOwner -> ObsidianGoldPalette.GoldPrimary.copy(alpha = if (isActive) 0.85f else 0.45f)
                                isActive -> NeonCyan.copy(alpha = 0.78f)
                                else -> GlassBorderLight
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("account_switcher_row_${session.userId}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (isOwner) {
                                FounderAnimatedGoldAvatarRing(avatarSize = 44.dp) {
                                    UserAvatar(
                                        photoUrl = session.avatarUrl,
                                        displayName = session.displayName.ifBlank { displayHandle },
                                        size = 44.dp
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isActive) 1.6.dp else 1.dp,
                                            brush = Brush.linearGradient(listOf(NeonCyan, NeonMagenta)),
                                            shape = CircleShape
                                        )
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    UserAvatar(
                                        photoUrl = session.avatarUrl,
                                        displayName = session.displayName.ifBlank { displayHandle },
                                        size = 44.dp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "@$displayHandle",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isOwner) ObsidianGoldPalette.GoldLight else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isOwner) {
                                        FounderCrownVerifiedBadge(size = 15.dp)
                                    }
                                }
                                Text(
                                    text = session.displayName.ifBlank { "@$displayHandle" }
                                        .takeUnless { it.contains("@") && it.contains(".") }
                                        ?: "@$displayHandle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (entry.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan))
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                        .testTag("account_unread_badge_${session.userId}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (entry.unreadCount > 99) "99+" else entry.unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }

                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Active account",
                                    tint = if (isOwner) ObsidianGoldPalette.GoldPrimary else NeonCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                IconButton(
                                    onClick = { onRemoveAccount(session.userId) },
                                    modifier = Modifier.testTag("remove_account_${session.userId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove saved account",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onAddAccount,
                enabled = canAddMore,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("add_account_sheet_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = XfloxPrimaryButtonGradient,
                            shape = RoundedCornerShape(16.dp),
                            alpha = if (canAddMore) 1f else 0.42f
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (canAddMore) {
                            "+ Add Account (${accounts.size}/$MAX_SAVED_ACCOUNTS)"
                        } else {
                            "Maximum $MAX_SAVED_ACCOUNTS Accounts Saved"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
