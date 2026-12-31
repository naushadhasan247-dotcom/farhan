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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import kotlin.math.cos
import kotlin.math.sin

enum class ReelsFeedTab(val label: String) {
    FOR_YOU("FOR YOU"),
    FOLLOWING("FLOXING")
}

private val LiquidObsidianGlass = Color(0xCC0A0D18)
private val ChromeBorderBrush = Brush.linearGradient(
    listOf(
        IridescentChromePalette.ChromeCyan.copy(alpha = 0.85f),
        IridescentChromePalette.ChromeSilver.copy(alpha = 0.35f),
        IridescentChromePalette.ChromeMagenta.copy(alpha = 0.85f)
    )
)

@Composable
fun ReelsLiquidGoldTopBar(
    selectedTab: ReelsFeedTab,
    onSelectTab: (ReelsFeedTab) -> Unit,
    onBackHome: () -> Unit,
    onOpenCreate: () -> Unit,
    onOpenQualitySettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Left: Iridescent Chrome X FLOX Logo (acts as Home return)
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onBackHome)
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("reels_back_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .semantics { contentDescription = "Back to X Flox Home" }
            ) {
                val stroke = 2.7.dp.toPx()
                drawLine(
                    brush = IridescentChromePalette.ChromeLinearBrush,
                    start = Offset(2f, 2f),
                    end = Offset(size.width - 2f, size.height - 2f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = IridescentChromePalette.ChromeLinearBrush,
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
                    brush = IridescentChromePalette.ChromeLinearBrush
                ),
                maxLines = 1
            )
        }

        // Center: Frosted Dark-Obsidian Segmented Pill ("FOR YOU | FLOXING")
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(999.dp))
                .background(LiquidObsidianGlass)
                .border(1.dp, ChromeBorderBrush, RoundedCornerShape(999.dp))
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
                            if (active) {
                                Brush.horizontalGradient(
                                    listOf(
                                        IridescentChromePalette.ChromeCyan.copy(alpha = 0.24f),
                                        IridescentChromePalette.ChromeMagenta.copy(alpha = 0.26f)
                                    )
                                )
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .then(
                            if (active) {
                                Modifier.border(
                                    width = 0.9.dp,
                                    brush = IridescentChromePalette.ChromeLinearBrush,
                                    shape = RoundedCornerShape(999.dp)
                                )
                            } else Modifier
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .testTag("reels_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                            letterSpacing = 0.45.sp,
                            fontSize = 10.5.sp
                        ),
                        color = if (active) Color.White else Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Right: Compact Quality Gear Icon + '+' Create Orb (both 34.dp inside 48.dp hit targets)
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenQualitySettings)
                    .testTag("reels_quality_gear_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LiquidObsidianGlass)
                        .border(1.1.dp, ChromeBorderBrush, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Video quality and playback settings",
                        tint = IridescentChromePalette.ChromeCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenCreate)
                    .testTag("reels_create_shortcut"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LiquidObsidianGlass)
                        .border(1.2.dp, IridescentChromePalette.ChromeLinearBrush, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Upload Reel",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact Bottom-Left Frosted Dark-Obsidian Creator Card with Iridescent Chrome border:
 * - Liquid-chrome circular avatar ring
 * - Verified @username + one-tap ⚡ FLOX / FLOXING / FLOX BACK toggle
 * - Authentic caption with cyan #hashtag highlights (strictly omitted when empty)
 * - Rotating iridescent chrome audio disc with real audio attribution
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
        modifier = modifier
            .widthIn(max = 224.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = IridescentChromePalette.ChromeCyan.copy(alpha = 0.25f),
                spotColor = IridescentChromePalette.ChromeMagenta.copy(alpha = 0.30f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = LiquidObsidianGlass,
        border = BorderStroke(1.1.dp, ChromeBorderBrush)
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
                        .border(1.8.dp, IridescentChromePalette.ChromeSweepBrush, CircleShape)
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
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(IridescentChromePalette.ChromeLinearBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Verified Creator",
                                    tint = Color(0xFF05070E),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }

                    if (!isOwnReel) {
                        val isFloxing = followStatus == FollowStatus.FOLLOWING || followStatus == FollowStatus.MUTUAL
                        val pillBg = if (isFloxing) {
                            Brush.horizontalGradient(listOf(Color(0xFF1A2035), Color(0xFF0E1220)))
                        } else {
                            IridescentChromePalette.ChromeLinearBrush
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
                                            0.9.dp,
                                            IridescentChromePalette.ChromeCyan.copy(alpha = 0.70f),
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
                                    tint = if (isFloxing) IridescentChromePalette.ChromeCyan else Color(0xFF05070E),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.45.sp
                                    ),
                                    color = if (isFloxing) IridescentChromePalette.ChromeCyan else Color(0xFF05070E),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (reel.caption.isNotBlank()) {
                val annotatedCaption = remember(reel.caption) {
                    buildAnnotatedString {
                        val words = reel.caption.trim().split(" ")
                        words.forEachIndexed { idx, token ->
                            if (idx > 0) append(" ")
                            if (token.startsWith("#") && token.length > 1) {
                                withStyle(
                                    SpanStyle(
                                        color = IridescentChromePalette.ChromeCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(token)
                                }
                            } else {
                                withStyle(SpanStyle(color = Color.White.copy(alpha = 0.93f))) {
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

            val discTransition = rememberInfiniteTransition(label = "reelChromeDiscSpin")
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
                    drawCircle(brush = IridescentChromePalette.ChromeSweepBrush)
                    drawCircle(
                        color = Color(0xFF0A0D18),
                        radius = size.minDimension * 0.34f
                    )
                    drawCircle(
                        color = IridescentChromePalette.ChromeCyan,
                        radius = size.minDimension * 0.12f
                    )
                }
                Text(
                    text = audioLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact Right-Side Luminous Iridescent Chrome Micro-Arc Cluster:
 * ALL 4 circular dark-obsidian orbs share the exact balanced `38.dp` visual diameter (inside `48.dp` hit target):
 * - Audio-wave/Comments, Share, Save, and balanced-size 3D iridescent infinity-loop Like button.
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
    val orbDiameter = 38.dp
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

    Box(
        modifier = modifier.size(width = 166.dp, height = 172.dp)
    ) {
        val cornerCenterX = 136.dp
        val cornerCenterY = 128.dp
        val arcRadius = 94.dp

        // Iridescent cyan→magenta liquid chrome arc connecting the orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = cornerCenterX.toPx()
            val cy = cornerCenterY.toPx()
            val r = arcRadius.toPx()
            drawArc(
                brush = Brush.sweepGradient(
                    colorStops = arrayOf(
                        0.48f to IridescentChromePalette.ChromeCyan.copy(alpha = 0.25f),
                        0.62f to IridescentChromePalette.ChromeViolet.copy(alpha = 0.58f),
                        0.76f to IridescentChromePalette.ChromeMagenta.copy(alpha = 0.35f)
                    ),
                    center = Offset(cx, cy)
                ),
                startAngle = 178f,
                sweepAngle = 94f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        val commentCenter = Offset(136f, 34f)
        val shareCenter = Offset(
            136f + (94f * cos(Math.toRadians(-135.0))).toFloat(),
            128f + (94f * sin(Math.toRadians(-135.0))).toFloat()
        )
        val saveCenter = Offset(
            136f + (94f * cos(Math.toRadians(-176.0))).toFloat(),
            128f + (94f * sin(Math.toRadians(-176.0))).toFloat()
        )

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
                highlight = IridescentChromePalette.ChromeCyan,
                modifier = Modifier.size(18.dp)
            )
        }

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
                tint = IridescentChromePalette.ChromeCyan,
                modifier = Modifier.size(17.dp)
            )
        }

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
                tint = if (isSaved) IridescentChromePalette.ChromeCyan else Color.White,
                modifier = Modifier.size(17.dp)
            )
        }

        // Balanced-size 3D Iridescent Infinity-Loop Like button (exact same 38.dp diameter)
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
                            elevation = if (isLiked) 12.dp else 5.dp,
                            shape = CircleShape,
                            ambientColor = IridescentChromePalette.ChromeCyan,
                            spotColor = IridescentChromePalette.ChromeMagenta
                        )
                        .clip(CircleShape)
                        .background(
                            if (isLiked) {
                                Brush.radialGradient(
                                    listOf(
                                        IridescentChromePalette.ChromeMagenta.copy(alpha = 0.36f),
                                        LiquidObsidianGlass
                                    )
                                )
                            } else {
                                Brush.verticalGradient(listOf(LiquidObsidianGlass, Color(0xE605070E)))
                            }
                        )
                        .border(
                            width = if (isLiked) 1.4.dp else 1.dp,
                            brush = if (isLiked) IridescentChromePalette.ChromeLinearBrush else ChromeBorderBrush,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ChromeInfinityVortexGlyph(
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
                    color = if (isLiked) IridescentChromePalette.ChromeCyan else Color.White,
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
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = IridescentChromePalette.ChromeCyan.copy(alpha = 0.25f),
                        spotColor = IridescentChromePalette.ChromeMagenta.copy(alpha = 0.25f)
                    )
                    .clip(CircleShape)
                    .background(LiquidObsidianGlass)
                    .border(
                        width = if (isHighlighted) 1.3.dp else 1.dp,
                        brush = if (isHighlighted) IridescentChromePalette.ChromeLinearBrush else ChromeBorderBrush,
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
                color = if (isHighlighted) IridescentChromePalette.ChromeCyan else Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                modifier = Modifier.offset(y = (-5).dp)
            )
        }
    }
}

@Composable
private fun ChromeInfinityVortexGlyph(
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
        drawPath(
            path = path,
            color = IridescentChromePalette.ChromeMagenta.copy(alpha = if (boosted) 0.72f else 0.35f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            brush = IridescentChromePalette.ChromeLinearBrush,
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
    highlight: Color,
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
                color = if (i == 2) highlight else tint,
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
 * Interactive Iridescent Cyan→Magenta Progress Scrubber + mm:ss / mm:ss Timecode.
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
                val trackH = 2.6.dp.toPx()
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
                        brush = IridescentChromePalette.ChromeLinearBrush,
                        start = Offset(0f, cy),
                        end = Offset(fillW, cy),
                        strokeWidth = trackH,
                        cap = StrokeCap.Round
                    )
                }
                val thumbR = if (isDragging) 6.dp.toPx() else 4.5.dp.toPx()
                drawCircle(
                    color = IridescentChromePalette.ChromeMagenta.copy(alpha = 0.45f),
                    radius = thumbR * 1.7f,
                    center = Offset(fillW, cy)
                )
                drawCircle(
                    color = Color.White,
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
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}

private data class ReelQualityOption(
    val key: String,
    val title: String,
    val subtitle: String
)

private val ReelQualityOptions = listOf(
    ReelQualityOption("AUTO", "Auto (Recommended)", "Adapts smoothly to your live connection"),
    ReelQualityOption("1080P", "1080p Full HD (High Quality)", "Sharpest detail & crisp textures"),
    ReelQualityOption("720P", "720p HD", "Balanced sharpness & fast loading"),
    ReelQualityOption("480P", "480p", "Standard quality with lower data"),
    ReelQualityOption("360P", "360p", "Smooth playback on slower networks"),
    ReelQualityOption("240P", "240p", "Minimal data consumption"),
    ReelQualityOption("144P", "144p (Data Saver)", "Ultra-low bandwidth mode")
)

private val ReelPlaybackSpeeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)

/**
 * Frosted Dark-Obsidian Glass "VIDEO QUALITY & PLAYBACK" Bottom Sheet
 * opened from the top-right Quality Gear icon inside Reels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsQualityPlaybackSheet(
    selectedQuality: String,
    highQualityOnWifi: Boolean,
    playbackSpeed: Float,
    onSelectQuality: (String) -> Unit,
    onToggleHighQualityOnWifi: (Boolean) -> Unit,
    onSelectPlaybackSpeed: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IridescentChromePalette.FrostedGlassStrong,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    IridescentChromePalette.ChromeCyan.copy(alpha = 0.25f),
                                    IridescentChromePalette.ChromeMagenta.copy(alpha = 0.28f)
                                )
                            )
                        )
                        .border(1.dp, IridescentChromePalette.ChromeBorderBrush, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HighQuality,
                        contentDescription = null,
                        tint = IridescentChromePalette.ChromeCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "VIDEO QUALITY & PLAYBACK",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = IridescentChromePalette.TextCrisp
                    )
                    Text(
                        text = "Switches stream resolution smoothly without restarting",
                        style = MaterialTheme.typography.labelSmall,
                        color = IridescentChromePalette.TextSoft
                    )
                }
            }

            // Wi-Fi High Quality Toggle
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = IridescentChromePalette.SmokedGlass,
                border = BorderStroke(1.dp, IridescentChromePalette.ChromeSubtleBorderBrush),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = IridescentChromePalette.ChromeCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Always Play High Quality on Wi-Fi",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = IridescentChromePalette.TextCrisp
                        )
                        Text(
                            text = "Automatically stream 1080p HD on Wi-Fi networks",
                            style = MaterialTheme.typography.labelSmall,
                            color = IridescentChromePalette.TextSoft
                        )
                    }
                    IridescentGlowingToggle(
                        checked = highQualityOnWifi,
                        onCheckedChange = onToggleHighQualityOnWifi,
                        activeColor = IridescentChromePalette.ChromeCyan,
                        testTag = "reels_hq_wifi_toggle"
                    )
                }
            }

            // Playback Speed Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = IridescentChromePalette.ChromeMagenta,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "PLAYBACK SPEED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = IridescentChromePalette.TextSoft
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReelPlaybackSpeeds.forEach { spd ->
                        val active = kotlin.math.abs(playbackSpeed - spd) < 0.01f
                        val label = if (spd == 1.0f) "1x" else if (spd == 2.0f) "2x" else "${spd}x"
                        Surface(
                            onClick = { onSelectPlaybackSpeed(spd) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) IridescentChromePalette.ChromeMagenta.copy(alpha = 0.24f) else IridescentChromePalette.SmokedGlass,
                            border = BorderStroke(
                                width = if (active) 1.25.dp else 0.9.dp,
                                brush = if (active) IridescentChromePalette.ChromeLinearBrush else IridescentChromePalette.ChromeSubtleBorderBrush
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("reels_speed_${label}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else IridescentChromePalette.TextSoft,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Streaming Quality Selector
            Text(
                text = "STREAMING QUALITY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                ),
                color = IridescentChromePalette.TextSoft
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val normalizedCurrent = when (selectedQuality.uppercase()) {
                    "HIGH_1080P" -> "1080P"
                    "DATA_SAVER_480P" -> "480P"
                    else -> selectedQuality.uppercase()
                }
                ReelQualityOptions.forEach { option ->
                    val selected = normalizedCurrent == option.key
                    Surface(
                        onClick = { onSelectQuality(option.key) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            Color(0xFF161D34)
                        } else {
                            IridescentChromePalette.SmokedGlass
                        },
                        border = BorderStroke(
                            width = if (selected) 1.3.dp else 0.8.dp,
                            brush = if (selected) IridescentChromePalette.ChromeLinearBrush else IridescentChromePalette.ChromeSubtleBorderBrush
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("reels_quality_${option.key.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) IridescentChromePalette.ChromeCyan else IridescentChromePalette.TextCrisp
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IridescentChromePalette.TextSoft
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = IridescentChromePalette.ChromeCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatSeekTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
