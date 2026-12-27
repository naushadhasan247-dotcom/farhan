package com.arshfaris.xflox.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.model.FollowStatus
import com.arshfaris.xflox.model.ReelItem
import com.arshfaris.xflox.model.cleanDisplayUsername
import com.arshfaris.xflox.model.formatCompactCount
import com.arshfaris.xflox.notifications.NotificationHelper
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ReelsFeedTab(val label: String) {
    FOR_YOU("FOR YOU"),
    FOLLOWING("FOLLOWING")
}

private val LiquidDarkGlass = Color(0xBD0A0C12)
private val HairlineGoldBorder = Brush.linearGradient(
    listOf(
        ObsidianGoldPalette.GoldBright.copy(alpha = 0.72f),
        ObsidianGoldPalette.GoldDeep.copy(alpha = 0.28f),
        ObsidianGoldPalette.GoldPrimary.copy(alpha = 0.65f)
    )
)

@Composable
fun ReelsLiquidGoldTopBar(
    selectedTab: ReelsFeedTab,
    onSelectTab: (ReelsFeedTab) -> Unit,
    onBackHome: () -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Left: Metallic Gold X FLOX Logo (acts as Home return)
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onBackHome)
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("reels_back_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Custom crossed X metallic gold monogram
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .semantics { contentDescription = "Back to X Flox Home" }
            ) {
                val stroke = 2.6.dp.toPx()
                drawLine(
                    brush = ObsidianGoldPalette.GoldLinearBrush,
                    start = Offset(2f, 2f),
                    end = Offset(size.width - 2f, size.height - 2f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = ObsidianGoldPalette.GoldLinearBrush,
                    start = Offset(size.width - 2f, 2f),
                    end = Offset(2f, size.height - 2f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            Text(
                text = "FLOX",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                    brush = ObsidianGoldPalette.GoldLinearBrush
                ),
                maxLines = 1
            )
        }

        // Center: Frosted Dark-Glass Segmented Pill ("FOR YOU | FOLLOWING")
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(999.dp))
                .background(LiquidDarkGlass)
                .border(0.9.dp, HairlineGoldBorder, RoundedCornerShape(999.dp))
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            ReelsFeedTab.entries.forEach { tab ->
                val active = tab == selectedTab
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) ObsidianGoldPalette.GoldPrimary.copy(alpha = 0.24f)
                            else Color.Transparent
                        )
                        .then(
                            if (active) {
                                Modifier.border(
                                    width = 0.75.dp,
                                    color = ObsidianGoldPalette.GoldBright.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(999.dp)
                                )
                            } else Modifier
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("reels_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            fontSize = 11.sp
                        ),
                        color = if (active) ObsidianGoldPalette.GoldBright else Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Right: Gold-ring '+' Create Orb (36.dp visual diameter inside 48.dp hit target)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenCreate)
                .testTag("reels_create_shortcut"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LiquidDarkGlass)
                    .border(1.2.dp, ObsidianGoldPalette.GoldLinearBrush, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Upload Reel",
                    tint = ObsidianGoldPalette.GoldBright,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Compact Bottom-Left Frosted Dark-Glass Creator Card matching the reference layout:
 * - Gold-ring circular avatar
 * - Verified @username + one-tap ⚡ FLOX toggle
 * - Authentic caption with gold #hashtag highlights (completely omitted when blank)
 * - Rotating gold audio vinyl disc with real audio attribution
 */
@Composable
fun ReelsCreatorGlassCard(
    reel: ReelItem,
    resolvedHandle: String,
    isAuthorFounder: Boolean,
    isAuthorVip: Boolean,
    isOwnReel: Boolean,
    followStatus: FollowStatus,
    isPlaying: Boolean,
    onOpenAuthorProfile: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanHandle = resolvedHandle.cleanDisplayUsername()
        .takeUnless { NotificationHelper.looksLikeRawUidOrHex(it, reel.authorUid) }
        .orEmpty()
        .ifBlank {
            reel.authorName.trim()
                .takeUnless { NotificationHelper.looksLikeRawUidOrHex(it, reel.authorUid) }
                ?.lowercase(Locale.US)
                ?.replace(Regex("[^a-z0-9._]"), "")
                .orEmpty()
                .ifBlank { "xflox_creator" }
        }
    val atUsername = "@$cleanHandle"

    Surface(
        modifier = modifier.widthIn(max = 222.dp),
        shape = RoundedCornerShape(18.dp),
        color = LiquidDarkGlass,
        border = BorderStroke(0.9.dp, HairlineGoldBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.6.dp, ObsidianGoldPalette.GoldSweepBrush, CircleShape)
                        .padding(2.dp)
                        .clickable(onClick = onOpenAuthorProfile)
                        .testTag("reel_rail_avatar_${reel.authorUid}"),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatar(
                        photoUrl = reel.authorPhotoUrl,
                        displayName = cleanHandle,
                        size = 34.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAuthorProfile)
                            .testTag("reel_author_${reel.authorUid}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = atUsername,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isAuthorFounder) {
                            FounderCrownVerifiedBadge(size = 14.dp)
                        } else if (isAuthorVip) {
                            GlowingVipTickBadge(size = 14.dp)
                        } else {
                            // Crisp metallic gold verified check badge
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianGoldPalette.GoldLinearBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Verified Creator",
                                    tint = ObsidianGoldPalette.GoldInk,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }

                    if (!isOwnReel) {
                        val isFloxing = followStatus == FollowStatus.FOLLOWING || followStatus == FollowStatus.MUTUAL
                        val pillBg = if (isFloxing) {
                            Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF111827)))
                        } else {
                            ObsidianGoldPalette.GoldLinearBrush
                        }
                        val label = when (followStatus) {
                            FollowStatus.MUTUAL -> "MUTUAL"
                            FollowStatus.FOLLOWING -> "FLOXING"
                            FollowStatus.FOLLOW_BACK -> "FLOX BACK"
                            FollowStatus.NONE -> "FLOX"
                        }
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .background(pillBg)
                                .then(
                                    if (isFloxing) {
                                        Modifier.border(
                                            0.8.dp,
                                            ObsidianGoldPalette.GoldBright.copy(alpha = 0.55f),
                                            RoundedCornerShape(999.dp)
                                        )
                                    } else Modifier
                                )
                                .clickable(onClick = onToggleFollow)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .testTag("reel_follow_${reel.authorUid}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFloxing) Icons.Rounded.Check else Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = if (isFloxing) ObsidianGoldPalette.GoldBright else ObsidianGoldPalette.GoldInk,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = if (isFloxing) ObsidianGoldPalette.GoldBright else ObsidianGoldPalette.GoldInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Authentic caption (strictly omitted when empty)
            if (reel.caption.isNotBlank()) {
                val annotatedCaption = remember(reel.caption) {
                    buildAnnotatedString {
                        val words = reel.caption.trim().split(" ")
                        words.forEachIndexed { idx, token ->
                            if (idx > 0) append(" ")
                            if (token.startsWith("#") && token.length > 1) {
                                withStyle(
                                    SpanStyle(
                                        color = ObsidianGoldPalette.GoldBright,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(token)
                                }
                            } else {
                                withStyle(SpanStyle(color = Color.White.copy(alpha = 0.92f))) {
                                    append(token)
                                }
                            }
                        }
                    }
                }
                Text(
                    text = annotatedCaption,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Rotating Metallic Gold Audio Disc + Audio Source
            val discTransition = rememberInfiniteTransition(label = "reelGoldDiscSpin")
            val rotation by discTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 4200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "discAngle"
            )
            val audioLabel = if (reel.musicTitle.isNotBlank()) {
                if (reel.musicArtist.isNotBlank()) "${reel.musicTitle} • ${reel.musicArtist}"
                else reel.musicTitle
            } else {
                "Original Audio • $cleanHandle"
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(if (isPlaying) rotation else 0f)
                ) {
                    drawCircle(brush = ObsidianGoldPalette.GoldSweepBrush)
                    drawCircle(
                        color = Color(0xFF14110B),
                        radius = size.minDimension * 0.34f
                    )
                    drawCircle(
                        color = ObsidianGoldPalette.GoldBright,
                        radius = size.minDimension * 0.12f
                    )
                }
                Text(
                    text = audioLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Exact "Bottom-Right Liquid-Glass Micro-Arc" Cluster:
 * ALL 4 circular dark-glass buttons share the exact same compact `36.dp` diameter:
 * - Main corner button (`36.dp`): 3D Gold Infinity / Vortex Loop Icon (replaces Heart)
 * - Outer Arc buttons (`36.dp` each): Sonic Comment Wave, Warp Share Arrow, Vault Save Bookmark
 * Each wraps its `36.dp` visual orb in a `48.dp` accessible tap target.
 */
@kotlin.OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReelsMicroArcCluster(
    reelId: String,
    likesCount: Int,
    commentCount: Int,
    isLiked: Boolean,
    isSaved: Boolean,
    showLikeCount: Boolean,
    onToggleLike: () -> Unit,
    onLongPressLike: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenShareOptions: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val orbDiameter = 36.dp
    val hitTarget = 48.dp
    var boostBurstActive by remember(reelId) { mutableStateOf(false) }

    LaunchedEffect(isLiked) {
        if (isLiked) {
            boostBurstActive = true
            delay(480L)
            boostBurstActive = false
        }
    }
    val boostScale by animateFloatAsState(
        targetValue = if (boostBurstActive) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "infinityBoostScale"
    )

    // Container sized to prevent any overlap between the 48.dp hit targets along the arc
    Box(
        modifier = modifier.size(width = 166.dp, height = 172.dp)
    ) {
        val cornerCenterX = 136.dp
        val cornerCenterY = 128.dp
        val arcRadius = 94.dp

        // Hairline gold quarter-circle arc behind the 3 outer orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = cornerCenterX.toPx()
            val cy = cornerCenterY.toPx()
            val r = arcRadius.toPx()
            drawArc(
                brush = Brush.sweepGradient(
                    colorStops = arrayOf(
                        0.48f to ObsidianGoldPalette.GoldBright.copy(alpha = 0.14f),
                        0.62f to ObsidianGoldPalette.GoldBright.copy(alpha = 0.48f),
                        0.76f to ObsidianGoldPalette.GoldBright.copy(alpha = 0.16f)
                    ),
                    center = Offset(cx, cy)
                ),
                startAngle = 178f,
                sweepAngle = 94f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Helper positions along quarter-circle arc:
        // Comment (-90 deg -> directly above corner), Share (-135 deg -> diagonal), Save (-176 deg -> left)
        val commentCenter = Offset(136f, 34f)
        val shareCenter = Offset(
            136f + (94f * cos(Math.toRadians(-135.0))).toFloat(),
            128f + (94f * sin(Math.toRadians(-135.0))).toFloat()
        )
        val saveCenter = Offset(
            136f + (94f * cos(Math.toRadians(-176.0))).toFloat(),
            128f + (94f * sin(Math.toRadians(-176.0))).toFloat()
        )

        // 1. Top Arc Orb (36.dp): Sonic Comment Wave
        MicroArcOrbWithCount(
            centerX = commentCenter.x.dp,
            centerY = commentCenter.y.dp,
            orbSize = orbDiameter,
            hitSize = hitTarget,
            countText = formatCompactCount(commentCount),
            isHighlighted = commentCount > 0,
            contentDescription = "Comments ($commentCount)",
            testTag = "reel_comment_$reelId",
            onClick = onOpenComments
        ) {
            SonicWaveGlyph(
                tint = Color.White,
                goldHighlight = ObsidianGoldPalette.GoldBright,
                modifier = Modifier.size(18.dp)
            )
        }

        // 2. Middle Diagonal Arc Orb (36.dp): Warp Share Arrow
        MicroArcOrbWithCount(
            centerX = shareCenter.x.dp,
            centerY = shareCenter.y.dp,
            orbSize = orbDiameter,
            hitSize = hitTarget,
            countText = "Share",
            isHighlighted = false,
            contentDescription = "Share Reel",
            testTag = "reel_share_$reelId",
            onClick = onOpenShareOptions
        ) {
            WarpShareArrowGlyph(
                tint = ObsidianGoldPalette.GoldBright,
                modifier = Modifier.size(17.dp)
            )
        }

        // 3. Bottom-Left Arc Orb (36.dp): Vault Save Bookmark
        MicroArcOrbWithCount(
            centerX = saveCenter.x.dp,
            centerY = saveCenter.y.dp,
            orbSize = orbDiameter,
            hitSize = hitTarget,
            countText = if (isSaved) "Saved" else "Save",
            isHighlighted = isSaved,
            contentDescription = if (isSaved) "Remove saved reel" else "Save reel",
            testTag = "reel_save_$reelId",
            onClick = onToggleSave
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = if (isSaved) ObsidianGoldPalette.GoldBright else Color.White,
                modifier = Modifier.size(17.dp)
            )
        }

        // 4. Main Corner Button (EXACT SAME 36.dp SIZE): 3D Gold Infinity / Vortex Loop
        Column(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (cornerCenterX - hitTarget / 2).roundToPx(),
                        y = (cornerCenterY - hitTarget / 2).roundToPx()
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(hitTarget)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Boost reel like, long press for reactions" }
                    .combinedClickable(
                        role = Role.Button,
                        onClick = onToggleLike,
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongPressLike()
                        }
                    )
                    .testTag("reel_like_$reelId"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(orbDiameter)
                        .scale(boostScale)
                        .shadow(
                            elevation = if (isLiked) 10.dp else 4.dp,
                            shape = CircleShape,
                            ambientColor = ObsidianGoldPalette.GoldPrimary,
                            spotColor = ObsidianGoldPalette.GoldBright
                        )
                        .clip(CircleShape)
                        .background(
                            if (isLiked) {
                                Brush.radialGradient(
                                    listOf(
                                        ObsidianGoldPalette.GoldPrimary.copy(alpha = 0.34f),
                                        LiquidDarkGlass
                                    )
                                )
                            } else {
                                Brush.verticalGradient(listOf(LiquidDarkGlass, Color(0xD9050609)))
                            }
                        )
                        .border(
                            width = if (isLiked) 1.3.dp else 0.9.dp,
                            brush = if (isLiked) ObsidianGoldPalette.GoldLinearBrush else HairlineGoldBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    GoldInfinityVortexGlyph(
                        boosted = isLiked,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (showLikeCount) {
                Text(
                    text = formatCompactCount(likesCount),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp
                    ),
                    color = if (isLiked) ObsidianGoldPalette.GoldBright else Color.White,
                    modifier = Modifier.offset(y = (-4).dp)
                )
            }
        }
    }
}

@Composable
private fun MicroArcOrbWithCount(
    centerX: Dp,
    centerY: Dp,
    orbSize: Dp,
    hitSize: Dp,
    countText: String,
    isHighlighted: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.offset {
            IntOffset(
                x = (centerX - hitSize / 2).roundToPx(),
                y = (centerY - hitSize / 2).roundToPx()
            )
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(hitSize)
                .clip(CircleShape)
                .semantics { this.contentDescription = contentDescription }
                .clickable(role = Role.Button, onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .shadow(4.dp, CircleShape, ambientColor = Color.Black, spotColor = ObsidianGoldPalette.GoldDeep)
                    .clip(CircleShape)
                    .background(LiquidDarkGlass)
                    .border(
                        width = if (isHighlighted) 1.15.dp else 0.85.dp,
                        brush = if (isHighlighted) ObsidianGoldPalette.GoldLinearBrush else HairlineGoldBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
        }
        if (countText.isNotBlank()) {
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = if (isHighlighted) ObsidianGoldPalette.GoldBright else Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                modifier = Modifier.offset(y = (-5).dp)
            )
        }
    }
}

@Composable
private fun GoldInfinityVortexGlyph(
    boosted: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.5f
        val rx = w * 0.22f
        val ry = h * 0.23f
        val path = Path().apply {
            moveTo(w * 0.5f, cy)
            cubicTo(w * 0.5f - rx * 0.75f, cy - ry * 1.45f, w * 0.08f, cy - ry * 1.2f, w * 0.12f, cy)
            cubicTo(w * 0.16f, cy + ry * 1.25f, w * 0.5f - rx * 0.75f, cy + ry * 1.45f, w * 0.5f, cy)
            cubicTo(w * 0.5f + rx * 0.75f, cy - ry * 1.45f, w * 0.92f, cy - ry * 1.2f, w * 0.88f, cy)
            cubicTo(w * 0.84f, cy + ry * 1.25f, w * 0.5f + rx * 0.75f, cy + ry * 1.45f, w * 0.5f, cy)
        }
        // Subtle 3D outer metallic rim + luminous inner highlight
        drawPath(
            path = path,
            color = ObsidianGoldPalette.GoldDeep.copy(alpha = if (boosted) 0.95f else 0.7f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            brush = ObsidianGoldPalette.GoldLinearBrush,
            style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        if (boosted) {
            drawCircle(
                color = Color.White,
                radius = 1.4.dp.toPx(),
                center = Offset(w * 0.28f, cy - ry * 0.55f)
            )
            drawCircle(
                color = Color.White,
                radius = 1.4.dp.toPx(),
                center = Offset(w * 0.74f, cy + ry * 0.55f)
            )
        }
    }
}

@Composable
private fun SonicWaveGlyph(
    tint: Color,
    goldHighlight: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barHeights = floatArrayOf(0.36f, 0.72f, 0.94f, 0.64f, 0.38f)
        val count = barHeights.size
        val step = size.width / count
        val strokeW = 1.8.dp.toPx()
        for (i in 0 until count) {
            val x = step * (i + 0.5f)
            val bh = size.height * barHeights[i]
            val top = (size.height - bh) * 0.5f
            drawLine(
                color = if (i == 2) goldHighlight else tint,
                start = Offset(x, top),
                end = Offset(x, top + bh),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun WarpShareArrowGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.80f)
            quadraticTo(w * 0.24f, h * 0.38f, w * 0.76f, h * 0.38f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        val head = Path().apply {
            moveTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.86f, h * 0.38f)
            lineTo(w * 0.56f, h * 0.58f)
        }
        drawPath(
            path = head,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Interactive Razor-Thin Metallic Gold Seek Bar + mm:ss / mm:ss Timecode synced to ExoPlayer.
 */
@Composable
fun ReelsGoldSeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeekToMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDur = durationMs.coerceAtLeast(0L)
    val baseFraction = if (safeDur > 0L) (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f) else 0f
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(baseFraction) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }

    val displayFraction = if (isDragging) dragFraction else baseFraction
    val displayPosMs = if (isDragging && safeDur > 0L) (dragFraction * safeDur).toLong() else positionMs.coerceAtLeast(0L)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(safeDur) {
                    detectTapGestures { offset ->
                        if (safeDur > 0L) {
                            val frac = (offset.x / barWidthPx).coerceIn(0f, 1f)
                            onSeekToMs((frac * safeDur).toLong())
                        }
                    }
                }
                .pointerInput(safeDur) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragFraction = (offset.x / barWidthPx).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (safeDur > 0L) {
                                onSeekToMs((dragFraction * safeDur).toLong())
                            }
                            isDragging = false
                        },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                        }
                    )
                }
                .testTag("reel_gold_seekbar"),
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val trackH = 2.4.dp.toPx()
                val cy = size.height * 0.5f
                drawLine(
                    color = Color.White.copy(alpha = 0.24f),
                    start = Offset(0f, cy),
                    end = Offset(size.width, cy),
                    strokeWidth = trackH,
                    cap = StrokeCap.Round
                )
                val fillW = (size.width * displayFraction).coerceIn(0f, size.width)
                if (fillW > 0.5f) {
                    drawLine(
                        brush = ObsidianGoldPalette.GoldLinearBrush,
                        start = Offset(0f, cy),
                        end = Offset(fillW, cy),
                        strokeWidth = trackH,
                        cap = StrokeCap.Round
                    )
                }
                val thumbR = if (isDragging) 5.5.dp.toPx() else 4.dp.toPx()
                drawCircle(
                    color = ObsidianGoldPalette.GoldBright,
                    radius = thumbR,
                    center = Offset(fillW, cy)
                )
            }
        }

        val timeText = if (safeDur > 0L) {
            "${formatSeekTime(displayPosMs)} / ${formatSeekTime(safeDur)}"
        } else {
            "0:00 / --:--"
        }
        Text(
            text = timeText,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.80f),
            maxLines = 1
        )
    }
}

fun formatSeekTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
