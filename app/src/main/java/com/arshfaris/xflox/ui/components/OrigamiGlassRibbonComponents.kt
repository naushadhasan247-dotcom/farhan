package com.arshfaris.xflox.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.ui.theme.LocalXfloxWallpaperState
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object OrigamiObsidianPalette {
    val BgTop = Color(0xFF060811)
    val BgMid = Color(0xFF0B0E1A)
    val BgBottom = Color(0xFF05070E)

    val GlassTop = Color(0xEC181D31)
    val GlassMid = Color(0xEB0E1222)
    val GlassBottom = Color(0xF0080B14)

    // Mapped to Electric Iridescent Chrome (Cyan -> Violet -> Magenta) for cohesive dark-obsidian styling
    val WarmGoldLight = Color(0xFF9BF6FF)
    val WarmGold = Color(0xFF00F5FF)
    val WarmGoldDeep = Color(0xFF0EA5E9)

    val VioletLight = Color(0xFFF0ABFC)
    val NeonViolet = Color(0xFFA855F7)
    val DeepViolet = Color(0xFFD946EF)

    val TextWhite = Color(0xFFF8FAFC)
    val TextSilver = Color(0xFFB4BCD0)
    val TextMuted = Color(0xFF838CA5)
}

internal enum class OrigamiRibbonSide {
    LEFT,
    RIGHT
}

/**
 * Full-screen dark obsidian-purple-gold origami canvas backdrop with diagonal fold planes
 * and subtle golden & violet edge light reflections matching the reference composition.
 */
@Composable
internal fun OrigamiObsidianBackdrop(modifier: Modifier = Modifier) {
    val wallpaper = LocalXfloxWallpaperState.current
    val hasActiveWallpaper = remember(wallpaper.path) {
        wallpaper.path.isNotBlank() && File(wallpaper.path).exists()
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val baseAlpha = if (hasActiveWallpaper) 0.72f else 1f

        drawRect(
            brush = Brush.verticalGradient(
                0.0f to OrigamiObsidianPalette.BgTop.copy(alpha = baseAlpha),
                0.48f to OrigamiObsidianPalette.BgMid.copy(alpha = baseAlpha),
                1.0f to OrigamiObsidianPalette.BgBottom.copy(alpha = baseAlpha)
            )
        )

        // Subtle electric cyan top-left volumetric glow
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to OrigamiObsidianPalette.WarmGold.copy(alpha = 0.11f),
                0.55f to OrigamiObsidianPalette.WarmGoldDeep.copy(alpha = 0.03f),
                1.0f to Color.Transparent,
                center = Offset(w * 0.14f, h * 0.16f),
                radius = w * 0.68f
            ),
            center = Offset(w * 0.14f, h * 0.16f),
            radius = w * 0.68f
        )

        // Subtle luminous magenta-violet right volumetric glow
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to OrigamiObsidianPalette.DeepViolet.copy(alpha = 0.12f),
                0.55f to OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.04f),
                1.0f to Color.Transparent,
                center = Offset(w * 0.88f, h * 0.42f),
                radius = w * 0.74f
            ),
            center = Offset(w * 0.88f, h * 0.42f),
            radius = w * 0.74f
        )

        // Subtle liquid chrome silk wave ribbon sweeps behind the card cascade
        val bgRibbon1 = Path().apply {
            moveTo(0f, h * 0.34f)
            cubicTo(w * 0.36f, h * 0.30f, w * 0.62f, h * 0.42f, w, h * 0.37f)
            lineTo(w, h * 0.47f)
            cubicTo(w * 0.58f, h * 0.52f, w * 0.34f, h * 0.40f, 0f, h * 0.44f)
            close()
        }
        drawPath(
            path = bgRibbon1,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF0E1729).copy(alpha = 0.46f),
                    Color(0xFF1E1432).copy(alpha = 0.36f),
                    Color(0xFF0B0E18).copy(alpha = 0.52f)
                )
            )
        )

        val bgRibbon2 = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.32f, h * 0.56f, w * 0.66f, h * 0.68f, w, h * 0.63f)
            lineTo(w, h * 0.74f)
            cubicTo(w * 0.64f, h * 0.79f, w * 0.32f, h * 0.67f, 0f, h * 0.72f)
            close()
        }
        drawPath(
            path = bgRibbon2,
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF12182C).copy(alpha = 0.44f),
                    Color(0xFF231336).copy(alpha = 0.34f),
                    Color(0xFF090C16).copy(alpha = 0.48f)
                )
            )
        )
    }
}

/**
 * Top 3D Folded Faceted Polygon Hero Card with integrated stepped wing toggles
 * ("PRIVATE ACCOUNT" in warm gold on the left, "ACTIVITY STATUS" in neon violet on the right).
 */
@Composable
internal fun OrigamiFoldedHeroPolygonCard(
    photoUrl: String,
    displayName: String,
    handleText: String,
    subtitle: String,
    isVerified: Boolean,
    privateAccountEnabled: Boolean,
    onPrivateAccountChange: (Boolean) -> Unit,
    activityStatusEnabled: Boolean,
    onActivityStatusChange: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        // Multi-faceted 3D origami polygon geometry drawn behind the hero content
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val headerBottom = h * 0.62f

            // Ambient shadow under the faceted origami structure
            drawRoundRect(
                brush = Brush.radialGradient(
                    0.0f to Color.Black.copy(alpha = 0.68f),
                    1.0f to Color.Transparent,
                    center = Offset(w * 0.50f, h * 0.56f),
                    radius = w * 0.62f
                ),
                topLeft = Offset(0f, h * 0.10f),
                size = Size(w, h * 0.88f),
                cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx())
            )

            // Main outer faceted polygon silhouette
            val heroShell = Path().apply {
                moveTo(0f, h * 0.16f)
                lineTo(w * 0.18f, 0f)
                lineTo(w * 0.52f, h * 0.08f)
                lineTo(w * 0.86f, h * 0.03f)
                lineTo(w, h * 0.24f)
                lineTo(w, h * 0.50f)
                lineTo(w * 0.90f, headerBottom)
                lineTo(w * 0.06f, headerBottom + h * 0.03f)
                lineTo(0f, h * 0.52f)
                close()
            }
            drawPath(
                path = heroShell,
                brush = Brush.linearGradient(
                    0.0f to Color(0xFF17223B),
                    0.42f to Color(0xFF0E1324),
                    0.82f to Color(0xFF1E1334),
                    1.0f to Color(0xFF090C16)
                )
            )

            // Facet 1: Top-left sunlit obsidian triangle catching warm gold rim light
            val topLeftFacet = Path().apply {
                moveTo(0f, h * 0.16f)
                lineTo(w * 0.18f, 0f)
                lineTo(w * 0.36f, h * 0.26f)
                lineTo(0f, h * 0.34f)
                close()
            }
            drawPath(
                path = topLeftFacet,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF3E404E), Color(0xFF21232E)),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.36f, h * 0.34f)
                )
            )

            // Facet 2: Center valley fold shadow plane
            val centerValleyFacet = Path().apply {
                moveTo(w * 0.18f, 0f)
                lineTo(w * 0.52f, h * 0.08f)
                lineTo(w * 0.48f, headerBottom)
                lineTo(w * 0.36f, h * 0.26f)
                close()
            }
            drawPath(
                path = centerValleyFacet,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF262834), Color(0xFF14161F))
                )
            )

            // Facet 3: Right origami crystal wing with violet reflection
            val rightWingFacet = Path().apply {
                moveTo(w * 0.66f, h * 0.06f)
                lineTo(w * 0.86f, h * 0.03f)
                lineTo(w, h * 0.24f)
                lineTo(w * 0.90f, h * 0.46f)
                lineTo(w * 0.68f, h * 0.32f)
                close()
            }
            drawPath(
                path = rightWingFacet,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF3B364C), Color(0xFF221F30), Color(0xFF14141D))
                )
            )

            // Crisp specular facet crease lines
            drawLine(
                brush = Brush.linearGradient(
                    listOf(
                        OrigamiObsidianPalette.WarmGoldLight.copy(alpha = 0.85f),
                        OrigamiObsidianPalette.WarmGold.copy(alpha = 0.22f)
                    )
                ),
                start = Offset(0f, h * 0.16f),
                end = Offset(w * 0.18f, 0f),
                strokeWidth = 1.6.dp.toPx()
            )
            drawLine(
                brush = Brush.linearGradient(
                    listOf(
                        OrigamiObsidianPalette.WarmGold.copy(alpha = 0.65f),
                        Color.White.copy(alpha = 0.15f),
                        OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.55f)
                    )
                ),
                start = Offset(w * 0.18f, 0f),
                end = Offset(w * 0.86f, h * 0.03f),
                strokeWidth = 1.1.dp.toPx()
            )
            drawLine(
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f),
                        OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.72f)
                    )
                ),
                start = Offset(w * 0.86f, h * 0.03f),
                end = Offset(w, h * 0.24f),
                strokeWidth = 1.4.dp.toPx()
            )
            // Internal origami ridge line
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(w * 0.36f, h * 0.26f),
                end = Offset(w * 0.88f, h * 0.45f),
                strokeWidth = 1.dp.toPx()
            )

            // Bottom-left folded ribbon wing ("PRIVATE ACCOUNT")
            val leftWingTop = h * 0.58f
            val leftWingBottom = h * 0.84f
            val leftWing = Path().apply {
                moveTo(0f, leftWingTop)
                lineTo(w * 0.52f, leftWingTop)
                cubicTo(w * 0.58f, leftWingTop, w * 0.62f, leftWingBottom, w * 0.54f, leftWingBottom)
                lineTo(w * 0.05f, leftWingBottom)
                lineTo(0f, leftWingBottom - 10.dp.toPx())
                close()
            }
            drawPath(
                path = leftWing,
                brush = Brush.verticalGradient(
                    listOf(Color(0xF2141E33), Color(0xF50A0E1A))
                )
            )
            drawPath(
                path = leftWing,
                brush = Brush.horizontalGradient(
                    listOf(
                        OrigamiObsidianPalette.WarmGold.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.30f),
                        OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.65f)
                    )
                ),
                style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round)
            )

            // Bottom-right stepped folded ribbon wing ("ACTIVITY STATUS")
            val rightWingTop = h * 0.72f
            val rightWingBottom = h * 0.99f
            val rightWing = Path().apply {
                moveTo(w * 0.44f, rightWingTop)
                lineTo(w, rightWingTop - 4.dp.toPx())
                lineTo(w, rightWingBottom)
                lineTo(w * 0.46f, rightWingBottom)
                cubicTo(w * 0.39f, rightWingBottom, w * 0.39f, rightWingTop, w * 0.44f, rightWingTop)
                close()
            }
            drawPath(
                path = rightWing,
                brush = Brush.verticalGradient(
                    listOf(Color(0xF41E1638), Color(0xF60A0B18))
                )
            )
            drawPath(
                path = rightWing,
                brush = Brush.horizontalGradient(
                    listOf(
                        OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.68f),
                        Color.White.copy(alpha = 0.28f),
                        OrigamiObsidianPalette.DeepViolet.copy(alpha = 0.92f)
                    )
                ),
                style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 6.dp)
        ) {
            // Profile Header Row inside the top faceted polygon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("settings_hero_profile_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OrigamiGoldRingAvatar(
                    photoUrl = photoUrl,
                    displayName = displayName,
                    size = 62.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = handleText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = OrigamiObsidianPalette.TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isVerified) {
                            OrigamiGoldenVerifiedBadge(size = 20.dp)
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp
                        ),
                        color = OrigamiObsidianPalette.TextSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Stepped Folded Ribbon Toggles (Left: PRIVATE ACCOUNT | Right: ACTIVITY STATUS)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
            ) {
                // Left Wing Toggle: PRIVATE ACCOUNT (Warm Gold)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 18.dp, top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PRIVATE ACCOUNT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.7.sp
                        ),
                        color = OrigamiObsidianPalette.TextWhite,
                        maxLines = 1
                    )
                    OrigamiPillToggle(
                        checked = privateAccountEnabled,
                        onCheckedChange = onPrivateAccountChange,
                        activeGlowColor = OrigamiObsidianPalette.WarmGold,
                        activeThumbLight = OrigamiObsidianPalette.WarmGoldLight,
                        testTag = "settings_private_account"
                    )
                }

                // Right Stepped Wing Toggle: ACTIVITY STATUS (Neon Violet)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ACTIVITY STATUS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.7.sp
                        ),
                        color = OrigamiObsidianPalette.TextWhite,
                        maxLines = 1
                    )
                    OrigamiPillToggle(
                        checked = activityStatusEnabled,
                        onCheckedChange = onActivityStatusChange,
                        activeGlowColor = OrigamiObsidianPalette.NeonViolet,
                        activeThumbLight = OrigamiObsidianPalette.VioletLight,
                        testTag = "settings_online_last_seen"
                    )
                }
            }
        }
    }
}

/**
 * 3D Origami Smoked-Glass Alternating Wave Ribbon Card.
 * Alternates LEFT and RIGHT with curved S-wave geometry, gold-to-violet rim highlights,
 * recessed fold shadow behind the card, and deep obsidian smoked-glass interior.
 */
@Composable
internal fun OrigamiWaveRibbonCard(
    side: OrigamiRibbonSide,
    title: String,
    accentEdge: Color = OrigamiObsidianPalette.WarmGold,
    onClick: () -> Unit,
    testTag: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isLeft = side == OrigamiRibbonSide.LEFT
    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                .fillMaxWidth(0.70f)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .drawBehind {
                    drawOrigamiRibbonShell(
                        isLeft = isLeft,
                        accentEdge = accentEdge
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(
                    start = if (isLeft) 18.dp else 30.dp,
                    end = if (isLeft) 28.dp else 16.dp,
                    top = 14.dp,
                    bottom = 14.dp
                )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = OrigamiObsidianPalette.TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(modifier = Modifier.fillMaxWidth(), content = content)
            }
        }
    }
}

private fun DrawScope.drawOrigamiRibbonShell(
    isLeft: Boolean,
    accentEdge: Color
) {
    val w = size.width
    val h = size.height
    val corner = 24.dp.toPx()

    // Subtle folded ribbon tail connecting across behind the card
    val underTail = Path().apply {
        if (isLeft) {
            moveTo(w * 0.45f, h * 0.84f)
            cubicTo(w * 0.82f, h * 0.88f, w * 1.12f, h * 1.08f, w * 1.38f, h * 1.02f)
            lineTo(w * 1.38f, h * 1.24f)
            cubicTo(w * 1.04f, h * 1.28f, w * 0.72f, h * 1.06f, w * 0.34f, h * 0.98f)
            close()
        } else {
            moveTo(w * 0.55f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.88f, -w * 0.12f, h * 1.08f, -w * 0.38f, h * 1.02f)
            lineTo(-w * 0.38f, h * 1.24f)
            cubicTo(-w * 0.04f, h * 1.28f, w * 0.28f, h * 1.06f, w * 0.66f, h * 0.98f)
            close()
        }
    }
    drawPath(
        path = underTail,
        brush = Brush.linearGradient(
            listOf(Color(0xBB191A23), Color(0x99232032), Color(0xAA101118))
        )
    )

    // Cast shadow beneath main smoked-glass ribbon
    val shadowPath = buildRibbonCardPath(w, h, corner, isLeft, offsetY = 5.dp.toPx())
    drawPath(
        path = shadowPath,
        color = Color.Black.copy(alpha = 0.55f)
    )

    // Main 3D smoked-glass ribbon body
    val bodyPath = buildRibbonCardPath(w, h, corner, isLeft, offsetY = 0f)
    drawPath(
        path = bodyPath,
        brush = Brush.linearGradient(
            0.0f to OrigamiObsidianPalette.GlassTop,
            0.48f to OrigamiObsidianPalette.GlassMid,
            1.0f to OrigamiObsidianPalette.GlassBottom,
            start = if (isLeft) Offset(0f, 0f) else Offset(w, 0f),
            end = if (isLeft) Offset(w, h) else Offset(0f, h)
        )
    )

    // Soft internal top glass sheen + diagonal origami fold plane highlight
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            0.0f to Color.White.copy(alpha = 0.11f),
            0.35f to Color.Transparent,
            1.0f to Color.Black.copy(alpha = 0.18f)
        )
    )
    val foldCrease = Path().apply {
        if (isLeft) {
            moveTo(0f, h * 0.12f)
            cubicTo(w * 0.34f, h * 0.08f, w * 0.68f, h * 0.38f, w * 0.92f, h * 0.62f)
        } else {
            moveTo(w, h * 0.12f)
            cubicTo(w * 0.66f, h * 0.08f, w * 0.32f, h * 0.38f, w * 0.08f, h * 0.62f)
        }
    }
    drawPath(
        path = foldCrease,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                OrigamiObsidianPalette.WarmGoldLight.copy(alpha = 0.16f),
                OrigamiObsidianPalette.VioletLight.copy(alpha = 0.14f),
                Color.Transparent
            )
        ),
        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
    )

    // Luminous iridescent cyan-violet-magenta chrome edge bevel
    drawPath(
        path = bodyPath,
        brush = Brush.linearGradient(
            colors = if (isLeft) {
                listOf(
                    OrigamiObsidianPalette.WarmGold.copy(alpha = 0.88f),
                    Color.White.copy(alpha = 0.32f),
                    accentEdge.copy(alpha = 0.65f),
                    OrigamiObsidianPalette.DeepViolet.copy(alpha = 0.78f)
                )
            } else {
                listOf(
                    OrigamiObsidianPalette.WarmGold.copy(alpha = 0.82f),
                    Color.White.copy(alpha = 0.32f),
                    OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.76f),
                    OrigamiObsidianPalette.DeepViolet.copy(alpha = 0.90f)
                )
            },
            start = if (isLeft) Offset(0f, 0f) else Offset(0f, h * 0.2f),
            end = Offset(w, h)
        ),
        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun buildRibbonCardPath(
    w: Float,
    h: Float,
    corner: Float,
    isLeft: Boolean,
    offsetY: Float
): Path = Path().apply {
    if (isLeft) {
        moveTo(0f, 0f + offsetY)
        lineTo(w - corner * 1.45f, 0f + offsetY)
        cubicTo(
            w - corner * 0.35f, 0f + offsetY,
            w, corner * 0.65f + offsetY,
            w - corner * 0.18f, h * 0.52f + offsetY
        )
        cubicTo(
            w - corner * 0.32f, h * 0.86f + offsetY,
            w - corner * 0.90f, h + offsetY,
            w - corner * 1.65f, h + offsetY
        )
        lineTo(0f, h + offsetY)
        close()
    } else {
        moveTo(w, 0f + offsetY)
        lineTo(corner * 1.55f, 0f + offsetY)
        cubicTo(
            corner * 0.42f, 0f + offsetY,
            0f, corner * 0.62f + offsetY,
            corner * 0.16f, h * 0.52f + offsetY
        )
        cubicTo(
            corner * 0.30f, h * 0.86f + offsetY,
            corner * 0.88f, h + offsetY,
            corner * 1.65f, h + offsetY
        )
        lineTo(w, h + offsetY)
        close()
    }
}

/**
 * Custom sleek glowing oval pill toggle matching the reference's warm-gold and neon-violet switches,
 * while guaranteeing a minimum 48dp interactive touch target.
 */
@Composable
internal fun OrigamiPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeGlowColor: Color,
    activeThumbLight: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "origamiToggleThumb"
    )
    val trackFill by animateColorAsState(
        targetValue = if (checked) activeGlowColor.copy(alpha = 0.30f) else Color(0xCC181A24),
        label = "origamiToggleTrack"
    )
    val borderTint by animateColorAsState(
        targetValue = if (checked) activeGlowColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.28f),
        label = "origamiToggleBorder"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .semantics {
                toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
            }
            .clickable(
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackFill)
                .border(1.2.dp, borderTint, RoundedCornerShape(999.dp))
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 3.dp)
                    .size(20.dp)
                    .drawBehind {
                        if (checked) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to activeGlowColor.copy(alpha = 0.65f),
                                    1.0f to Color.Transparent
                                ),
                                radius = size.minDimension * 0.95f
                            )
                        }
                    }
                    .clip(CircleShape)
                    .background(
                        if (checked) {
                            Brush.radialGradient(
                                listOf(Color.White, activeThumbLight, activeGlowColor),
                                center = Offset(6f, 6f),
                                radius = 26f
                            )
                        } else {
                            Brush.radialGradient(
                                listOf(Color(0xFFB5B9C9), Color(0xFF6B7082))
                            )
                        }
                    )
            )
        }
    }
}

@Composable
internal fun OrigamiGoldRingAvatar(
    photoUrl: String,
    displayName: String,
    size: Dp = 62.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to OrigamiObsidianPalette.WarmGold.copy(alpha = 0.36f),
                        0.72f to OrigamiObsidianPalette.WarmGoldDeep.copy(alpha = 0.14f),
                        1.0f to Color.Transparent
                    ),
                    radius = this.size.minDimension * 0.64f
                )
            }
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(
                        OrigamiObsidianPalette.WarmGold,
                        OrigamiObsidianPalette.WarmGoldLight,
                        OrigamiObsidianPalette.NeonViolet,
                        OrigamiObsidianPalette.DeepViolet,
                        OrigamiObsidianPalette.WarmGold
                    )
                )
            )
            .padding(2.8.dp)
            .clip(CircleShape)
            .background(Color(0xFF060811)),
        contentAlignment = Alignment.Center
    ) {
        UserAvatar(
            photoUrl = photoUrl,
            displayName = displayName,
            size = size - 6.dp
        )
    }
}

@Composable
internal fun OrigamiGoldenVerifiedBadge(size: Dp = 20.dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rOuter = this.size.minDimension * 0.48f
            val rInner = this.size.minDimension * 0.38f
            val points = 16
            val seal = Path()
            for (i in 0 until points) {
                val angle = (i * (360.0 / points) - 90.0) * (PI / 180.0)
                val rad = if (i % 2 == 0) rOuter else rInner
                val x = center.x + (cos(angle) * rad).toFloat()
                val y = center.y + (sin(angle) * rad).toFloat()
                if (i == 0) seal.moveTo(x, y) else seal.lineTo(x, y)
            }
            seal.close()
            drawPath(
                path = seal,
                brush = Brush.linearGradient(
                    listOf(
                        IridescentChromePalette.ChromeCyan,
                        IridescentChromePalette.ChromeViolet,
                        IridescentChromePalette.ChromeMagenta
                    )
                )
            )
        }
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Verified",
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

/**
 * Glowing gold-to-violet sine wave + bell accent for "NOTIFICATIONS".
 */
@Composable
internal fun OrigamiGlowingWaveBellGraphic(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
        ) {
            val w = size.width
            val h = size.height
            val midY = h * 0.52f
            val wave = Path().apply {
                moveTo(0f, midY)
                cubicTo(w * 0.14f, midY, w * 0.22f, h * 0.12f, w * 0.34f, h * 0.18f)
                cubicTo(w * 0.45f, h * 0.24f, w * 0.50f, h * 0.86f, w * 0.62f, h * 0.64f)
                cubicTo(w * 0.72f, h * 0.45f, w * 0.78f, h * 0.26f, w * 0.88f, h * 0.52f)
                cubicTo(w * 0.94f, h * 0.68f, w * 0.97f, midY, w, midY)
            }
            val waveBrush = Brush.horizontalGradient(
                listOf(
                    OrigamiObsidianPalette.WarmGoldLight,
                    OrigamiObsidianPalette.WarmGold,
                    OrigamiObsidianPalette.NeonViolet,
                    OrigamiObsidianPalette.VioletLight
                )
            )
            drawPath(
                path = wave,
                brush = waveBrush,
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                alpha = 0.24f
            )
            drawPath(
                path = wave,
                brush = waveBrush,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to OrigamiObsidianPalette.NeonViolet.copy(alpha = 0.42f),
                            1.0f to Color.Transparent
                        ),
                        radius = size.minDimension * 0.72f
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = null,
                tint = IridescentChromePalette.WarmGold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Glowing golden rising chart curve + glowing golden eye icon for "TIME SPENT & INSIGHTS".
 */
@Composable
internal fun OrigamiGlowingChartEyeGraphic(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
        ) {
            val w = size.width
            val h = size.height
            val curve = Path().apply {
                moveTo(w * 0.04f, h * 0.84f)
                cubicTo(w * 0.24f, h * 0.80f, w * 0.40f, h * 0.56f, w * 0.54f, h * 0.58f)
                cubicTo(w * 0.68f, h * 0.60f, w * 0.82f, h * 0.34f, w * 0.92f, h * 0.16f)
            }
            val goldBrush = Brush.horizontalGradient(
                listOf(
                    OrigamiObsidianPalette.WarmGoldDeep,
                    OrigamiObsidianPalette.WarmGold,
                    OrigamiObsidianPalette.WarmGoldLight
                )
            )
            drawPath(
                path = curve,
                brush = goldBrush,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                alpha = 0.22f
            )
            drawPath(
                path = curve,
                brush = goldBrush,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            val tip = Offset(w * 0.92f, h * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to OrigamiObsidianPalette.WarmGoldLight.copy(alpha = 0.78f),
                    1.0f to Color.Transparent,
                    center = tip,
                    radius = 10.dp.toPx()
                ),
                center = tip,
                radius = 10.dp.toPx()
            )
            drawCircle(
                color = OrigamiObsidianPalette.WarmGoldLight,
                radius = 3.2.dp.toPx(),
                center = tip
            )
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to OrigamiObsidianPalette.WarmGold.copy(alpha = 0.42f),
                            1.0f to Color.Transparent
                        ),
                        radius = size.minDimension * 0.75f
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Visibility,
                contentDescription = null,
                tint = OrigamiObsidianPalette.WarmGoldLight,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Glowing frosted ghost & chat vanish icon for "MESSAGES & STORY REPLIES".
 */
@Composable
internal fun OrigamiGhostVanishGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 48.dp, height = 34.dp)) {
        val cx = size.width * 0.48f
        val topY = size.height * 0.12f
        val bottomY = size.height * 0.88f
        val r = size.height * 0.34f

        // Motion vanish streaks
        drawLine(
            color = OrigamiObsidianPalette.TextSilver.copy(alpha = 0.55f),
            start = Offset(2.dp.toPx(), size.height * 0.38f),
            end = Offset(10.dp.toPx(), size.height * 0.38f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = OrigamiObsidianPalette.TextSilver.copy(alpha = 0.40f),
            start = Offset(0f, size.height * 0.54f),
            end = Offset(8.dp.toPx(), size.height * 0.54f),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = OrigamiObsidianPalette.TextSilver.copy(alpha = 0.55f),
            start = Offset(size.width * 0.74f, size.height * 0.42f),
            end = Offset(size.width * 0.94f, size.height * 0.42f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        val ghostPath = Path().apply {
            moveTo(cx - r, size.height * 0.52f)
            cubicTo(cx - r, topY, cx + r, topY, cx + r, size.height * 0.52f)
            lineTo(cx + r, bottomY)
            lineTo(cx + r * 0.45f, bottomY - 4.dp.toPx())
            lineTo(cx, bottomY)
            lineTo(cx - r * 0.45f, bottomY - 4.dp.toPx())
            lineTo(cx - r, bottomY)
            close()
        }
        drawPath(
            path = ghostPath,
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f))
            )
        )
        drawPath(
            path = ghostPath,
            color = OrigamiObsidianPalette.TextSilver.copy(alpha = 0.78f),
            style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
        )
        drawCircle(
            color = OrigamiObsidianPalette.TextWhite,
            radius = 1.7.dp.toPx(),
            center = Offset(cx - r * 0.34f, size.height * 0.42f)
        )
        drawCircle(
            color = OrigamiObsidianPalette.TextWhite,
            radius = 1.7.dp.toPx(),
            center = Offset(cx + r * 0.34f, size.height * 0.42f)
        )
    }
}
