package com.arshfaris.xflox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.isVipActive

// Exclusive Multi-Color Premium Founder/Admin palette: Red, Blue, Green, White, Black
private val FounderRed = Color(0xFFEF4444)
private val FounderBlue = Color(0xFF2563EB)
private val FounderGreen = Color(0xFF22C55E)
private val FounderWhite = Color(0xFFFFFFFF)
private val FounderBlack = Color(0xFF0A0A0D)

// Yellow verification tick palette for normal users
private val YellowTickCore = Color(0xFFFACC15)
private val YellowTickGlow = Color(0xFFEAB308)
private val YellowTickInk = Color(0xFF1A1400)

fun isFounderAdminEmail(email: String?): Boolean =
    AppConfig.isFounderAdminEmail(email)

fun isFounderAdminProfile(user: UserProfile?): Boolean =
    user != null && AppConfig.isFounderAdminEmail(user.email)

/**
 * Permanent, exclusive glowing Multi-Color Premium Founder/Admin Badge
 * blending Red, Blue, Green, White, and Black luxury accents.
 * Strictly granted ONLY to arshfaris23@gmail.com.
 */
@Composable
fun FounderAdminMultiColorBadge(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    showLabel: Boolean = false
) {
    val ringBrush = Brush.sweepGradient(
        listOf(
            FounderRed,
            FounderBlue,
            FounderGreen,
            FounderWhite,
            FounderBlack,
            FounderRed
        )
    )
    val glowBrush = Brush.linearGradient(
        listOf(FounderRed, FounderBlue, FounderGreen)
    )

    if (showLabel) {
        Row(
            modifier = modifier
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = FounderBlue.copy(alpha = 0.6f),
                    spotColor = FounderRed.copy(alpha = 0.6f)
                )
                .clip(RoundedCornerShape(50))
                .background(FounderBlack.copy(alpha = 0.94f))
                .border(width = 1.4.dp, brush = ringBrush, shape = RoundedCornerShape(50))
                .padding(horizontal = 7.dp, vertical = 2.dp)
                .testTag("founder_admin_badge"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FounderBadgeDisc(size = size, ringBrush = ringBrush, glowBrush = glowBrush)
            Text(
                text = "FOUNDER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                ),
                color = FounderWhite
            )
        }
    } else {
        FounderBadgeDisc(
            size = size,
            ringBrush = ringBrush,
            glowBrush = glowBrush,
            modifier = modifier.testTag("founder_admin_badge")
        )
    }
}

@Composable
private fun FounderBadgeDisc(
    size: Dp,
    ringBrush: Brush,
    glowBrush: Brush,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = FounderGreen.copy(alpha = 0.65f),
                spotColor = FounderRed.copy(alpha = 0.65f)
            )
            .clip(CircleShape)
            .background(ringBrush)
            .padding(1.8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size - 3.6.dp)
                .clip(CircleShape)
                .background(FounderBlack)
                .border(0.6.dp, FounderWhite.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size - 6.dp)
                    .clip(CircleShape)
                    .background(glowBrush.let { Brush.radialGradient(listOf(FounderWhite.copy(alpha = 0.25f), Color.Transparent)) }),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Founder & Admin Verified Badge",
                    tint = FounderWhite,
                    modifier = Modifier.size((size * 0.68f).coerceAtLeast(10.dp))
                )
            }
        }
    }
}

/**
 * Yellow verification tick granted to normal users via Rewarded Video Ad
 * or manually from the Admin Panel (arshfaris23@gmail.com).
 */
@Composable
fun YellowVerifiedTickBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 5.dp,
                shape = CircleShape,
                ambientColor = YellowTickGlow.copy(alpha = 0.55f),
                spotColor = YellowTickCore.copy(alpha = 0.55f)
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFEF08A), YellowTickCore, YellowTickGlow)
                )
            )
            .border(0.8.dp, FounderWhite.copy(alpha = 0.8f), CircleShape)
            .testTag("yellow_verified_badge"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Yellow Tick Verified",
            tint = YellowTickInk,
            modifier = Modifier.size((size * 0.68f).coerceAtLeast(9.dp))
        )
    }
}

/**
 * Renders the appropriate verification badge for any user:
 * - Exclusive Golden Crown + VIP Verified Check ONLY for arshfaris23@gmail.com
 * - Yellow Tick for active VIP verified users
 * - Nothing by default for normal unverified users.
 */
@Composable
fun UserVerificationBadge(
    user: UserProfile?,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    showFounderLabel: Boolean = false
) {
    when {
        isFounderAdminProfile(user) -> {
            if (showFounderLabel) {
                Row(
                    modifier = modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    FounderCrownVerifiedBadge(size = size)
                    FounderAdminMultiColorBadge(
                        size = size,
                        showLabel = true
                    )
                }
            } else {
                FounderCrownVerifiedBadge(
                    modifier = modifier,
                    size = size
                )
            }
        }
        user?.isVipActive == true -> {
            YellowVerifiedTickBadge(
                modifier = modifier,
                size = size
            )
        }
        else -> Unit
    }
}
