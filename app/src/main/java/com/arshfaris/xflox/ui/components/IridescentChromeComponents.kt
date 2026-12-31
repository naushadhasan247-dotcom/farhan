package com.arshfaris.xflox.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Unified Soft 3D Dark-Obsidian Neumorphic & Luminous Iridescent Chrome Design System
 * shared across Reels, User Profile, Settings & Privacy, and XFLOX Sovereign Owner Admin Panel.
 */
object IridescentChromePalette {
    val ObsidianBgTop = Color(0xFF060811)
    val ObsidianBgMid = Color(0xFF0B0E1A)
    val ObsidianBgBottom = Color(0xFF05070E)

    val FrostedGlass = Color(0xD90D1120)
    val FrostedGlassStrong = Color(0xEC0B0F1C)
    val FrostedGlassElevated = Color(0xE6141A2E)
    val SmokedGlass = Color(0xB80E1220)

    val ChromeCyan = Color(0xFF00F5FF)
    val ChromeIce = Color(0xFF9BF6FF)
    val ChromeViolet = Color(0xFFA855F7)
    val ChromeMagenta = Color(0xFFD946EF)
    val ChromePink = Color(0xFFFF3CAC)
    val ChromeSilver = Color(0xFFE2E8F0)
    val EmeraldGlow = Color(0xFF22C55E)
    val WarmGold = Color(0xFFFFD666)
    val DangerRose = Color(0xFFFB7185)

    val TextCrisp = Color(0xFFF8FAFC)
    val TextSoft = Color(0xFFB4BCD0)
    val TextMuted = Color(0xFF7D859B)

    val ChromeLinearBrush = Brush.horizontalGradient(
        listOf(ChromeCyan, ChromeViolet, ChromeMagenta)
    )

    val ChromeBorderBrush = Brush.linearGradient(
        listOf(
            ChromeCyan.copy(alpha = 0.85f),
            ChromeSilver.copy(alpha = 0.45f),
            ChromeViolet.copy(alpha = 0.68f),
            ChromeMagenta.copy(alpha = 0.88f)
        )
    )

    val ChromeSubtleBorderBrush = Brush.linearGradient(
        listOf(
            ChromeCyan.copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.16f),
            ChromeMagenta.copy(alpha = 0.50f)
        )
    )

    val ChromeSweepBrush = Brush.sweepGradient(
        listOf(ChromeCyan, ChromeIce, ChromeViolet, ChromeMagenta, ChromePink, ChromeCyan)
    )

    val ChromeWaveBrush = Brush.horizontalGradient(
        listOf(
            ChromeCyan.copy(alpha = 0.85f),
            ChromeSilver.copy(alpha = 0.65f),
            ChromeViolet.copy(alpha = 0.80f),
            ChromeMagenta.copy(alpha = 0.90f),
            ChromeCyan.copy(alpha = 0.72f)
        )
    )

    val ObsidianBackdropBrush = Brush.verticalGradient(
        listOf(ObsidianBgTop, ObsidianBgMid, ObsidianBgBottom)
    )

    val ObsidianCardFillBrush = Brush.verticalGradient(
        listOf(Color(0xE8161B2E), Color(0xEB0D1120), Color(0xF0090C16))
    )
}

/**
 * Full-bleed dark-obsidian ambient backdrop with subtle cyan/magenta volumetric light pools
 * and whisper-soft liquid silk contour lines.
 */
@Composable
fun IridescentObsidianBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(brush = IridescentChromePalette.ObsidianBackdropBrush)

        drawCircle(
            brush = Brush.radialGradient(
                0f to IridescentChromePalette.ChromeCyan.copy(alpha = 0.10f),
                0.55f to IridescentChromePalette.ChromeCyan.copy(alpha = 0.03f),
                1f to Color.Transparent,
                center = Offset(w * 0.12f, h * 0.14f),
                radius = w * 0.72f
            ),
            center = Offset(w * 0.12f, h * 0.14f),
            radius = w * 0.72f
        )

        drawCircle(
            brush = Brush.radialGradient(
                0f to IridescentChromePalette.ChromeMagenta.copy(alpha = 0.11f),
                0.55f to IridescentChromePalette.ChromeViolet.copy(alpha = 0.04f),
                1f to Color.Transparent,
                center = Offset(w * 0.88f, h * 0.42f),
                radius = w * 0.76f
            ),
            center = Offset(w * 0.88f, h * 0.42f),
            radius = w * 0.76f
        )

        // Subtle liquid chrome silk wave ribbon in the background
        val wave1 = Path().apply {
            moveTo(-w * 0.05f, h * 0.30f)
            cubicTo(w * 0.28f, h * 0.24f, w * 0.62f, h * 0.38f, w * 1.05f, h * 0.31f)
        }
        drawPath(
            path = wave1,
            brush = Brush.horizontalGradient(
                listOf(
                    IridescentChromePalette.ChromeCyan.copy(alpha = 0.16f),
                    IridescentChromePalette.ChromeViolet.copy(alpha = 0.14f),
                    IridescentChromePalette.ChromeMagenta.copy(alpha = 0.16f)
                )
            ),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        )

        val wave2 = Path().apply {
            moveTo(-w * 0.05f, h * 0.68f)
            cubicTo(w * 0.34f, h * 0.60f, w * 0.66f, h * 0.74f, w * 1.05f, h * 0.66f)
        }
        drawPath(
            path = wave2,
            brush = Brush.horizontalGradient(
                listOf(
                    IridescentChromePalette.ChromeMagenta.copy(alpha = 0.12f),
                    IridescentChromePalette.ChromeCyan.copy(alpha = 0.14f),
                    IridescentChromePalette.ChromeViolet.copy(alpha = 0.12f)
                )
            ),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Soft 3D Dark-Obsidian Frosted Glass Card with glowing electric iridescent chrome border.
 */
@Composable
fun IridescentObsidianCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.15.dp,
    borderBrush: Brush = IridescentChromePalette.ChromeBorderBrush,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = IridescentChromePalette.ChromeCyan.copy(alpha = 0.35f),
                spotColor = IridescentChromePalette.ChromeMagenta.copy(alpha = 0.40f)
            )
            .clip(shape)
            .background(IridescentChromePalette.ObsidianCardFillBrush)
            .border(borderWidth, borderBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Liquid-chrome circular avatar ring with crisp inner obsidian bevel.
 */
@Composable
fun IridescentLiquidChromeAvatarRing(
    avatarSize: Dp,
    ringWidth: Dp = 2.6.dp,
    animate: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val rotation: Float = if (animate) {
        val transition = rememberInfiniteTransition(label = "iridescentAvatarRing")
        val deg by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ringDeg"
        )
        deg
    } else 0f

    val outerSize = avatarSize + ringWidth * 2 + 8.dp
    Box(
        modifier = Modifier.size(outerSize),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(rotation)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = IridescentChromePalette.ChromeCyan,
                    spotColor = IridescentChromePalette.ChromeMagenta
                )
                .clip(CircleShape)
                .background(IridescentChromePalette.ChromeSweepBrush)
        )
        Box(
            modifier = Modifier
                .size(avatarSize + 6.dp)
                .clip(CircleShape)
                .background(IridescentChromePalette.ObsidianBgTop)
                .padding(3.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

data class OrganicTelemetryPodData(
    val label: String,
    val value: String,
    val accent: Color,
    val compactValue: Boolean = false,
    val badgeIcon: ImageVector? = null,
    val testTag: String = "",
    val onClick: (() -> Unit)? = null
)

/**
 * Signature element shared by User Profile and Sovereign Owner Admin Panel:
 * Three curved organic circular telemetry pods nested inside a glowing liquid-chrome silk wave trough.
 */
@Composable
fun IridescentLiquidWavePodRow(
    pods: List<OrganicTelemetryPodData>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(114.dp),
        contentAlignment = Alignment.Center
    ) {
        // Flowing liquid-chrome silk wave trough cradling the 3 organic pods
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padX = 8.dp.toPx()

            val silkShell = Path().apply {
                moveTo(padX, h * 0.50f)
                cubicTo(padX, h * 0.14f, w * 0.22f, h * 0.06f, w * 0.34f, h * 0.16f)
                cubicTo(w * 0.44f, h * 0.24f, w * 0.56f, h * 0.24f, w * 0.66f, h * 0.16f)
                cubicTo(w * 0.78f, h * 0.06f, w - padX, h * 0.14f, w - padX, h * 0.50f)
                cubicTo(w - padX, h * 0.86f, w * 0.78f, h * 0.94f, w * 0.66f, h * 0.84f)
                cubicTo(w * 0.56f, h * 0.76f, w * 0.44f, h * 0.76f, w * 0.34f, h * 0.84f)
                cubicTo(w * 0.22f, h * 0.94f, padX, h * 0.86f, padX, h * 0.50f)
                close()
            }

            // Outer ambient holographic sheen
            drawPath(
                path = silkShell,
                brush = Brush.horizontalGradient(
                    listOf(
                        IridescentChromePalette.ChromeCyan.copy(alpha = 0.22f),
                        IridescentChromePalette.ChromeViolet.copy(alpha = 0.20f),
                        IridescentChromePalette.ChromeMagenta.copy(alpha = 0.24f)
                    )
                )
            )
            // Sculpted liquid-chrome rim stroke
            drawPath(
                path = silkShell,
                brush = IridescentChromePalette.ChromeWaveBrush,
                style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
            // Inner silk specular contour
            val upperSilk = Path().apply {
                moveTo(padX + 12.dp.toPx(), h * 0.28f)
                cubicTo(w * 0.28f, h * 0.06f, w * 0.42f, h * 0.26f, w * 0.50f, h * 0.22f)
                cubicTo(w * 0.58f, h * 0.18f, w * 0.74f, h * 0.08f, w - padX - 12.dp.toPx(), h * 0.28f)
            }
            drawPath(
                path = upperSilk,
                color = Color.White.copy(alpha = 0.28f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            pods.take(3).forEachIndexed { idx, pod ->
                val podSize = if (idx == 1) 92.dp else 86.dp
                Box(
                    modifier = Modifier
                        .size(podSize)
                        .shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            ambientColor = pod.accent.copy(alpha = 0.45f),
                            spotColor = pod.accent.copy(alpha = 0.45f)
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    pod.accent.copy(alpha = 0.16f),
                                    Color(0xF00B0F1D),
                                    Color(0xF8060811)
                                )
                            )
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    pod.accent.copy(alpha = 0.90f),
                                    IridescentChromePalette.ChromeSilver.copy(alpha = 0.35f),
                                    IridescentChromePalette.ChromeMagenta.copy(alpha = 0.60f)
                                )
                            ),
                            shape = CircleShape
                        )
                        .then(
                            if (pod.onClick != null) {
                                Modifier.clickable(role = Role.Button, onClick = pod.onClick)
                            } else Modifier
                        )
                        .then(if (pod.testTag.isNotBlank()) Modifier.testTag(pod.testTag) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = pod.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (pod.label.length > 9) 7.5.sp else 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = IridescentChromePalette.TextSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = pod.value,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (pod.compactValue) 10.sp else 21.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = if (pod.compactValue) 0.2.sp else 0.sp
                            ),
                            color = pod.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        if (pod.badgeIcon != null) {
                            Icon(
                                imageVector = pod.badgeIcon,
                                contentDescription = null,
                                tint = pod.accent,
                                modifier = Modifier.size(13.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(pod.accent.copy(alpha = 0.9f))
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Glowing iridescent cyan→violet→magenta pill CTA button.
 */
@Composable
fun IridescentChromePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = IridescentChromePalette.ChromeCyan,
                spotColor = IridescentChromePalette.ChromeMagenta
            )
            .clip(shape)
            .background(IridescentChromePalette.ChromeLinearBrush)
            .border(1.dp, Color.White.copy(alpha = 0.42f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color(0xFF060811),
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.3.sp
                ),
                color = Color(0xFF05070E),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Dark smoked-glass pill button with subtle iridescent chrome rim.
 */
@Composable
fun IridescentSmokedGlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    accentColor: Color = IridescentChromePalette.TextCrisp,
    testTag: String = ""
) {
    val shape = RoundedCornerShape(999.dp)
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = IridescentChromePalette.SmokedGlass,
        border = BorderStroke(1.dp, IridescentChromePalette.ChromeSubtleBorderBrush)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(end = 5.dp)
                        .size(17.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Soft 3D glowing pill toggle for Settings & Privacy and Reels Video Quality controls.
 */
@Composable
fun IridescentGlowingToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeColor: Color = IridescentChromePalette.ChromeCyan,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iridescentToggleThumb"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) activeColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.24f),
        label = "iridescentToggleBorder"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 28.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (checked) {
                        Brush.horizontalGradient(
                            listOf(
                                activeColor.copy(alpha = 0.32f),
                                IridescentChromePalette.ChromeViolet.copy(alpha = 0.42f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xFF141928), Color(0xFF0E1220)))
                    }
                )
                .border(1.1.dp, borderColor, RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .shadow(
                        elevation = if (checked) 8.dp else 2.dp,
                        shape = CircleShape,
                        ambientColor = activeColor,
                        spotColor = activeColor
                    )
                    .clip(CircleShape)
                    .background(
                        if (checked) {
                            Brush.radialGradient(listOf(Color.White, activeColor))
                        } else {
                            Brush.radialGradient(listOf(Color(0xFFD1D5DB), Color(0xFF6B7280)))
                        }
                    )
            )
        }
    }
}
