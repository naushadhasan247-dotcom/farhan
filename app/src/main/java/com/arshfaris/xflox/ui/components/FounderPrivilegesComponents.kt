package com.arshfaris.xflox.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val FOUNDER_CROWN_REACTION = "👑"

object ObsidianGoldPalette {
    val ObsidianBg = Color(0xFF070709)
    val ObsidianSurface = Color(0xFF121115)
    val ObsidianCard = Color(0xFF1A1712)
    val ObsidianBorder = Color(0xFF3E3115)
    val GoldBright = Color(0xFFFFE066)
    val GoldLight = GoldBright
    val GoldPrimary = Color(0xFFF5C542)
    val GoldDeep = Color(0xFFB8860B)
    val GoldInk = Color(0xFF1C1400)
    val GoldGlow = Color(0x66F5C542)
    val EmeraldLive = Color(0xFF22C55E)

    val GoldSweepBrush: Brush
        get() = Brush.sweepGradient(
            listOf(
                GoldDeep,
                GoldPrimary,
                GoldBright,
                Color(0xFFFFFFFF),
                GoldPrimary,
                GoldDeep
            )
        )

    val GoldLinearBrush: Brush
        get() = Brush.linearGradient(
            listOf(GoldBright, GoldPrimary, GoldDeep)
        )

    val BubbleGradient: Brush
        get() = Brush.linearGradient(
            listOf(
                Color(0xFF2A210B),
                Color(0xFF18140B),
                Color(0xFF0F0D0A)
            )
        )
}

fun hasFounderCrownReaction(
    reactions: Map<String, String>,
    founderUid: String?
): Boolean {
    if (reactions.isEmpty()) return false
    if (!founderUid.isNullOrBlank()) {
        return reactions[founderUid] == FOUNDER_CROWN_REACTION
    }
    return false
}

/**
 * Animated rotating golden ring with a crisp golden crown perched above the avatar.
 * Displayed exclusively around arshfaris23@gmail.com's profile picture across the app.
 */
@Composable
fun FounderAnimatedGoldAvatarRing(
    avatarSize: Dp,
    modifier: Modifier = Modifier,
    ringWidth: Dp = 2.8.dp,
    showCrownOnTop: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "founder_gold_ring")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_angle"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_glow"
    )

    val outerSize = avatarSize + (ringWidth * 2) + 5.dp
    val crownSize = (avatarSize * 0.34f).coerceIn(13.dp, 26.dp)

    Box(
        modifier = modifier
            .size(outerSize)
            .testTag("founder_gold_avatar_ring"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient golden aura
        Box(
            modifier = Modifier
                .size(outerSize)
                .alpha(glowPulse)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = ObsidianGoldPalette.GoldPrimary,
                    spotColor = ObsidianGoldPalette.GoldBright
                )
                .clip(CircleShape)
                .background(Color.Transparent)
        )
        // Rotating metallic gold ring
        Canvas(
            modifier = Modifier
                .size(outerSize)
                .rotate(angle)
        ) {
            val strokePx = ringWidth.toPx()
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        ObsidianGoldPalette.GoldDeep,
                        ObsidianGoldPalette.GoldPrimary,
                        ObsidianGoldPalette.GoldBright,
                        Color.White,
                        ObsidianGoldPalette.GoldPrimary,
                        ObsidianGoldPalette.GoldDeep
                    )
                ),
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                radius = (size.minDimension - strokePx) / 2f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
        // Dark obsidian separator + avatar slot
        Box(
            modifier = Modifier
                .size(avatarSize + 3.dp)
                .clip(CircleShape)
                .background(ObsidianGoldPalette.ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
        if (showCrownOnTop) {
            GoldenCrownGlyph(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -(crownSize * 0.42f))
                    .size(crownSize)
            )
        }
    }
}

/**
 * Custom crisp vector golden crown icon with tiny jewel highlights.
 */
@Composable
fun GoldenCrownGlyph(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val crownPath = Path().apply {
            moveTo(w * 0.12f, h * 0.80f)
            lineTo(w * 0.06f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.56f)
            lineTo(w * 0.94f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.80f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                listOf(
                    ObsidianGoldPalette.GoldBright,
                    ObsidianGoldPalette.GoldPrimary,
                    ObsidianGoldPalette.GoldDeep
                )
            )
        )
        drawPath(
            path = crownPath,
            color = ObsidianGoldPalette.ObsidianBg,
            style = Stroke(width = (w * 0.06f).coerceAtLeast(1f))
        )
        drawCircle(
            color = Color.White,
            radius = (w * 0.06f).coerceAtLeast(1.2f),
            center = Offset(w * 0.50f, h * 0.18f)
        )
        drawCircle(
            color = ObsidianGoldPalette.GoldBright,
            radius = (w * 0.05f).coerceAtLeast(1f),
            center = Offset(w * 0.08f, h * 0.30f)
        )
        drawCircle(
            color = ObsidianGoldPalette.GoldBright,
            radius = (w * 0.05f).coerceAtLeast(1f),
            center = Offset(w * 0.92f, h * 0.30f)
        )
        drawLine(
            color = ObsidianGoldPalette.GoldBright,
            start = Offset(w * 0.16f, h * 0.88f),
            end = Offset(w * 0.84f, h * 0.88f),
            strokeWidth = (h * 0.10f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Compact golden crown + glowing VIP verified checkmark pair for arshfaris23@gmail.com.
 */
@Composable
fun FounderCrownVerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    Row(
        modifier = modifier.testTag("founder_crown_verified_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        GoldenCrownGlyph(modifier = Modifier.size(size))
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = 5.dp,
                    shape = CircleShape,
                    ambientColor = ObsidianGoldPalette.GoldPrimary,
                    spotColor = ObsidianGoldPalette.GoldBright
                )
                .clip(CircleShape)
                .background(ObsidianGoldPalette.GoldLinearBrush)
                .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "Xflox Official Founder Verified",
                tint = ObsidianGoldPalette.GoldInk,
                modifier = Modifier.size((size * 0.72f).coerceAtLeast(10.dp))
            )
        }
    }
}

/**
 * Highlighted "Founder & Owner of Xflox" pill displayed below arshfaris23@gmail.com's name.
 */
@Composable
fun FounderTitlePill(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(50),
                ambientColor = ObsidianGoldPalette.GoldGlow,
                spotColor = ObsidianGoldPalette.GoldGlow
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        ObsidianGoldPalette.ObsidianCard,
                        Color(0xFF2B210B),
                        ObsidianGoldPalette.ObsidianCard
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = ObsidianGoldPalette.GoldLinearBrush,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .testTag("founder_title_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GoldenCrownGlyph(modifier = Modifier.size(14.dp))
        Text(
            text = "Founder & Owner of Xflox",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp
            ),
            color = ObsidianGoldPalette.GoldBright
        )
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = ObsidianGoldPalette.GoldPrimary,
            modifier = Modifier.size(13.dp)
        )
    }
}

/**
 * Honor badge shown on any user's profile when arshfaris23@gmail.com follows them.
 */
@Composable
fun FollowedByFounderBadge(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianGoldPalette.ObsidianCard.copy(alpha = 0.95f))
            .border(
                width = 1.dp,
                brush = ObsidianGoldPalette.GoldLinearBrush,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("followed_by_founder_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        GoldenCrownGlyph(modifier = Modifier.size(13.dp))
        Text(
            text = "Followed by Xflox Founder",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            ),
            color = ObsidianGoldPalette.GoldBright
        )
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Founder Endorsed",
            tint = ObsidianGoldPalette.GoldPrimary,
            modifier = Modifier.size(12.dp)
        )
    }
}

/**
 * Subtle pulsing pill shown at the top of Home and Chat feeds when Founder is active.
 */
@Composable
fun FounderOnlinePulsePill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "founder_online_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(
                width = 1.dp,
                brush = ObsidianGoldPalette.GoldLinearBrush,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .testTag("founder_online_pill"),
        color = ObsidianGoldPalette.ObsidianCard.copy(alpha = 0.94f),
        shape = RoundedCornerShape(50),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier.size(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(ObsidianGoldPalette.EmeraldLive.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ObsidianGoldPalette.EmeraldLive)
                )
            }
            GoldenCrownGlyph(modifier = Modifier.size(13.dp))
            Text(
                text = "Founder is Online",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                ),
                color = ObsidianGoldPalette.GoldBright
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "View Founder Profile",
                tint = ObsidianGoldPalette.GoldPrimary,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

/**
 * Tiny "Official Creator" label used on the pinned Founder row in Search.
 */
@Composable
fun OfficialCreatorChip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianGoldPalette.ObsidianCard)
            .border(0.9.dp, ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .testTag("official_creator_chip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        GoldenCrownGlyph(modifier = Modifier.size(10.dp))
        Text(
            text = "Official Creator",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = ObsidianGoldPalette.GoldBright
        )
    }
}

/**
 * Compact "Liked by Founder" pill rendered when arshfaris23@gmail.com reacts with the Crown.
 */
@Composable
fun LikedByFounderPill(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianGoldPalette.ObsidianCard)
            .border(0.8.dp, ObsidianGoldPalette.GoldLinearBrush, RoundedCornerShape(50))
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .testTag("liked_by_founder_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = FOUNDER_CROWN_REACTION,
            fontSize = 10.sp
        )
        Text(
            text = "Liked by Founder",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = ObsidianGoldPalette.GoldBright
        )
    }
}
