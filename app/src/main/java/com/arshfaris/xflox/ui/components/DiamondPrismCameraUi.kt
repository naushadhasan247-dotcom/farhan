package com.arshfaris.xflox.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.camera.DiamondFilterShader
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.model.CaptureDestination
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.TextPrimary
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val PrismDarkFill = Color(0xFF0A0F1D)
private val PrismCyan = Color(0xFF00F5FF)
private val PrismMagenta = Color(0xFFFF007F)
private val PrismViolet = Color(0xFFA855F7)

/**
 * Sharp diamond-cut crystal shape used for the right-edge FX nodes and bottom V-wing filter prisms.
 */
val DiamondPrismShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.5f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.5f)
    close()
}

/**
 * Subtle glowing white/pearl radial border overlay acting as a front-screen studio ring light
 * in dark environments.
 */
@Composable
fun FrontScreenRingLightOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = tween(durationMillis = 240),
        label = "ringLightAlpha"
    )
    if (alpha <= 0.01f) return

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
    ) {
        val w = size.width
        val h = size.height
        val strokePx = (minOf(w, h) * 0.055f).coerceAtLeast(24f)

        // Bright warm-pearl perimeter glow illuminating the user's face evenly
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Transparent,
                    Color(0xFFFFF8F2).copy(alpha = 0.24f),
                    Color(0xFFFFFFFF).copy(alpha = 0.88f)
                ),
                center = Offset(w * 0.5f, h * 0.44f),
                radius = maxOf(w, h) * 0.64f
            )
        )
        drawRoundRect(
            color = Color(0xFFFFFAF5).copy(alpha = 0.94f),
            topLeft = Offset(strokePx * 0.22f, strokePx * 0.22f),
            size = Size(w - strokePx * 0.44f, h - strokePx * 0.44f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(strokePx * 1.4f, strokePx * 1.4f),
            style = Stroke(width = strokePx * 0.42f)
        )
    }
}

/**
 * Top Dynamic Island camera bar:
 * - Left: sleek `✕` frosted-glass orb
 * - Center: floating Dynamic Island capsule (`X FLOX • 🎵 Select Audio` or active song title)
 * - Right: `Ring ⚡ Flip` dual orb (screen ring-light toggle + camera flip)
 */
@Composable
fun DynamicIslandCameraTopBar(
    selectedMusic: MusicAttachment?,
    ringLightEnabled: Boolean,
    onCloseClick: () -> Unit,
    onAudioClick: () -> Unit,
    onToggleRingLight: () -> Unit,
    onFlipCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringBorderColor by animateColorAsState(
        targetValue = if (ringLightEnabled) Color(0xFFFFF3C4) else PrismCyan.copy(alpha = 0.55f),
        label = "ringBorder"
    )
    val musicLabel = remember(selectedMusic) {
        if (selectedMusic == null) "Select Audio"
        else selectedMusic.title.take(16)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: sleek ✕ frosted-glass orb
        IconButton(
            onClick = onCloseClick,
            modifier = Modifier
                .size(48.dp)
                .testTag("camera_close_orb")
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrismDarkFill.copy(alpha = 0.72f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(PrismCyan.copy(alpha = 0.7f), PrismMagenta.copy(alpha = 0.6f))),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close camera",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Center: Floating Dynamic Island capsule
        Surface(
            onClick = onAudioClick,
            shape = RoundedCornerShape(999.dp),
            color = PrismDarkFill.copy(alpha = 0.80f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(PrismCyan.copy(alpha = 0.85f), PrismViolet.copy(alpha = 0.85f), PrismMagenta.copy(alpha = 0.85f)))
            ),
            shadowElevation = 10.dp,
            modifier = Modifier
                .weight(1f, fill = false)
                .padding(horizontal = 6.dp)
                .heightIn(min = 48.dp)
                .testTag("camera_dynamic_island_audio")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "X FLOX",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = PrismCyan,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "•",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp
                )
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Audio",
                    tint = if (selectedMusic != null) PrismMagenta else Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = musicLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right: Dual orb (Ring ⚡ Flip)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PrismDarkFill.copy(alpha = 0.74f))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(ringBorderColor, PrismMagenta.copy(alpha = 0.72f))),
                    shape = RoundedCornerShape(999.dp)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleRingLight,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("camera_ring_light_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LightMode,
                    contentDescription = if (ringLightEnabled) "Turn off ring light" else "Turn on ring light",
                    tint = if (ringLightEnabled) Color(0xFFFFF3C4) else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(
                        Brush.verticalGradient(listOf(PrismCyan.copy(alpha = 0.35f), PrismMagenta.copy(alpha = 0.55f)))
                    )
            )
            IconButton(
                onClick = onFlipCamera,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("camera_flip_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cameraswitch,
                    contentDescription = "Flip camera",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Ultra-thin vertical neon laser gesture track on the left edge (`+85% GLOW`).
 * Zero bulky slider boxes — synced smoothly to vertical swipe gestures anywhere on the preview.
 */
@Composable
fun BeautyLaserGestureTrack(
    fairGlowPercent: Float,
    isAdjusting: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = fairGlowPercent.coerceIn(0f, 1f)
    val glowPct = (clamped * 100f).roundToInt()
    val trackAlpha by animateFloatAsState(
        targetValue = if (isAdjusting) 1f else 0.78f,
        animationSpec = tween(180),
        label = "laserAlpha"
    )

    Column(
        modifier = modifier
            .graphicsLayer { alpha = trackAlpha }
            .testTag("beauty_laser_track"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Minimal floating percentage chip
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PrismDarkFill.copy(alpha = 0.68f))
                .border(
                    width = 0.8.dp,
                    brush = Brush.linearGradient(listOf(PrismCyan, PrismMagenta)),
                    shape = RoundedCornerShape(999.dp)
                )
                .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
            Text(
                text = "+$glowPct% GLOW",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                ),
                color = PrismCyan,
                maxLines = 1,
                softWrap = false
            )
        }

        // Ultra-thin vertical neon laser bar with diamond indicator node
        Canvas(
            modifier = Modifier
                .width(24.dp)
                .height(168.dp)
        ) {
            val cx = size.width * 0.5f
            val h = size.height
            val pad = 8f
            val usableH = h - pad * 2f
            val nodeY = pad + usableH * (1f - clamped)

            // Dim background laser rail
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = Offset(cx, pad),
                end = Offset(cx, h - pad),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
            // Soft outer neon bloom
            drawLine(
                brush = Brush.verticalGradient(listOf(PrismCyan, PrismMagenta)),
                start = Offset(cx, nodeY),
                end = Offset(cx, h - pad),
                strokeWidth = if (isAdjusting) 9f else 6f,
                alpha = 0.34f,
                cap = StrokeCap.Round
            )
            // Razor-sharp active neon core
            drawLine(
                brush = Brush.verticalGradient(listOf(PrismCyan, PrismMagenta)),
                start = Offset(cx, nodeY),
                end = Offset(cx, h - pad),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
            // Tiny glowing diamond handle on the laser line
            val r = if (isAdjusting) 8.5f else 6.5f
            val diamond = Path().apply {
                moveTo(cx, nodeY - r)
                lineTo(cx + r, nodeY)
                lineTo(cx, nodeY + r)
                lineTo(cx - r, nodeY)
                close()
            }
            drawPath(path = diamond, color = Color.White)
            drawPath(path = diamond, color = PrismCyan, style = Stroke(width = 2f))
        }
    }
}

/**
 * Right-edge column of floating diamond-cut dark crystal nodes with neon cyan-magenta edges
 * for Fair, Bokeh (DSLR background blur), Timer, and Speed (`1x` / `0.5x` / `2x`).
 */
@Composable
fun DiamondCrystalFxRail(
    fairActive: Boolean,
    bokehActive: Boolean,
    timerSeconds: Int,
    captureSpeed: Float,
    onToggleFair: () -> Unit,
    onToggleBokeh: () -> Unit,
    onCycleTimer: () -> Unit,
    onCycleSpeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timerLabel = if (timerSeconds == 0) "Timer" else "${timerSeconds}s"
    val speedLabel = when {
        captureSpeed < 0.75f -> "0.5x"
        captureSpeed > 1.5f -> "2x"
        else -> "1x"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DiamondCrystalNode(
            icon = Icons.Rounded.AutoAwesome,
            label = "Fair",
            active = fairActive,
            activeTint = PrismCyan,
            testTag = "camera_fx_fair",
            onClick = onToggleFair
        )
        DiamondCrystalNode(
            icon = Icons.Rounded.BlurOn,
            label = "Bokeh",
            active = bokehActive,
            activeTint = PrismMagenta,
            testTag = "camera_fx_bokeh",
            onClick = onToggleBokeh
        )
        DiamondCrystalNode(
            icon = Icons.Rounded.Timer,
            label = timerLabel,
            active = timerSeconds > 0,
            activeTint = PrismCyan,
            testTag = "camera_fx_timer",
            onClick = onCycleTimer
        )
        DiamondCrystalNode(
            icon = Icons.Rounded.Speed,
            label = speedLabel,
            active = abs(captureSpeed - 1f) > 0.1f,
            activeTint = PrismMagenta,
            testTag = "camera_fx_speed",
            onClick = onCycleSpeed
        )
    }
}

@Composable
private fun DiamondCrystalNode(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeTint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(54.dp)
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .graphicsLayer {
                    shadowElevation = if (active) 12f else 6f
                    shape = DiamondPrismShape
                    clip = true
                }
                .background(
                    if (active) {
                        Brush.linearGradient(
                            listOf(activeTint.copy(alpha = 0.36f), PrismDarkFill.copy(alpha = 0.88f))
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(PrismDarkFill.copy(alpha = 0.78f), Color(0xFF141B31).copy(alpha = 0.78f))
                        )
                    }
                )
                .border(
                    width = if (active) 1.6.dp else 1.dp,
                    brush = if (active) {
                        Brush.linearGradient(listOf(PrismCyan, PrismMagenta))
                    } else {
                        Brush.linearGradient(listOf(PrismCyan.copy(alpha = 0.45f), PrismMagenta.copy(alpha = 0.45f)))
                    },
                    shape = DiamondPrismShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeTint else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (active) activeTint else Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Sweeping V-wing arc of scrollable **diamond-shaped filter prisms** where EVERY diamond displays
 * the real-time live camera thumbnail preview with that specific filter shader applied.
 */
@Composable
fun DiamondVWingFilterCarousel(
    selectedShader: DiamondFilterShader,
    fairGlowPercent: Float,
    livePreviewBitmap: ImageBitmap?,
    onSelectShader: (DiamondFilterShader) -> Unit,
    modifier: Modifier = Modifier
) {
    val shaders = remember { DiamondFilterShader.entries }
    val listState = rememberLazyListState()
    val selectedIdx = shaders.indexOf(selectedShader).coerceAtLeast(0)

    LaunchedEffect(selectedIdx) {
        val visible = listState.layoutInfo.visibleItemsInfo
        if (visible.none { it.index == selectedIdx }) {
            listState.animateScrollToItem((selectedIdx - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .testTag("diamond_vwing_carousel"),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(shaders, key = { _, s -> s.name }) { idx, shader ->
                val isSelected = shader == selectedShader
                // Subtle V-wing vertical arc relative to the active filter prism
                val dist = abs(idx - selectedIdx).coerceAtMost(4)
                val arcOffsetY = (-(dist * 6)).dp
                val prismSize = if (isSelected) 66.dp else (54.dp - (dist * 2).coerceAtMost(6).dp)

                Box(
                    modifier = Modifier
                        .offset { IntOffset(0, arcOffsetY.roundToPx()) }
                        .size(prismSize.coerceAtLeast(48.dp))
                        .clickable { onSelectShader(shader) }
                        .testTag("diamond_filter_${shader.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    DiamondLivePreviewFrame(
                        shader = shader,
                        fairGlowPercent = fairGlowPercent,
                        livePreviewBitmap = livePreviewBitmap,
                        isSelected = isSelected,
                        size = prismSize.coerceAtLeast(48.dp)
                    )
                }
            }
        }

        // Crisp glowing name pill for the currently active diamond shader
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(PrismDarkFill.copy(alpha = 0.72f))
                .border(
                    width = 0.9.dp,
                    brush = Brush.linearGradient(listOf(PrismCyan.copy(alpha = 0.7f), selectedShader.accentColor.copy(alpha = 0.9f))),
                    shape = RoundedCornerShape(999.dp)
                )
                .padding(horizontal = 12.dp, vertical = 3.dp)
        ) {
            Text(
                text = selectedShader.displayName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun DiamondLivePreviewFrame(
    shader: DiamondFilterShader,
    fairGlowPercent: Float,
    livePreviewBitmap: ImageBitmap?,
    isSelected: Boolean,
    size: Dp
) {
    val shaderColorFilter = remember(shader, fairGlowPercent) {
        shader.toComposeColorFilter(fairGlow = fairGlowPercent * 0.85f, intensity = 1f)
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                shadowElevation = if (isSelected) 16f else 6f
                shape = DiamondPrismShape
                clip = true
            }
            .background(
                Brush.linearGradient(listOf(shader.swatchTop, shader.swatchBottom))
            )
            .border(
                width = if (isSelected) 2.2.dp else 1.1.dp,
                brush = if (isSelected) {
                    Brush.linearGradient(listOf(PrismCyan, Color.White, PrismMagenta))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), shader.accentColor.copy(alpha = 0.65f)))
                },
                shape = DiamondPrismShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (livePreviewBitmap != null) {
            Image(
                bitmap = livePreviewBitmap,
                contentDescription = "${shader.displayName} live preview",
                contentScale = ContentScale.Crop,
                colorFilter = shaderColorFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Clean luminous swatch until first live frame arrives
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(
                                shader.swatchTop.copy(alpha = 0.92f),
                                shader.swatchBottom.copy(alpha = 0.95f)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Multi-ring glowing frosted glass turbine shutter button with animated cyan-magenta blade arcs.
 */
@Composable
fun GlassTurbineShutterButton(
    isVideoMode: Boolean,
    isRecording: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "turbineSpin")
    val spinDeg by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isRecording) 1800 else 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinDeg"
    )

    Box(
        modifier = modifier
            .size(76.dp)
            .shadow(
                elevation = 16.dp,
                shape = CircleShape,
                ambientColor = if (isRecording) NeonDanger else PrismCyan,
                spotColor = PrismMagenta
            )
            .clip(CircleShape)
            .background(PrismDarkFill.copy(alpha = 0.42f))
            .clickable(onClick = onClick)
            .testTag("camera_shutter_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val outerR = minOf(w, h) * 0.46f

            // Outer glowing frosted rim
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(PrismCyan, PrismMagenta, PrismViolet, PrismCyan),
                    center = Offset(cx, cy)
                ),
                radius = outerR,
                style = Stroke(width = 4.2f)
            )

            // Rotating glass turbine arc blades
            val bladeR = outerR * 0.84f
            val arcRect = Size(bladeR * 2f, bladeR * 2f)
            val arcTopLeft = Offset(cx - bladeR, cy - bladeR)
            val bladeCount = 6
            for (i in 0 until bladeCount) {
                val start = spinDeg + i * (360f / bladeCount)
                val color = if (isRecording) {
                    NeonDanger
                } else if (i % 2 == 0) {
                    PrismCyan
                } else {
                    PrismMagenta
                }
                drawArc(
                    color = color.copy(alpha = 0.82f),
                    startAngle = start,
                    sweepAngle = 32f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRect,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }

            // Inner lens reflection dots
            val rad = Math.toRadians(spinDeg.toDouble()).toFloat()
            val dotR = outerR * 0.66f
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = 2.2f,
                center = Offset(cx + cos(rad) * dotR, cy + sin(rad) * dotR)
            )
        }

        // Crisp inner shutter core
        Box(
            modifier = Modifier
                .size(if (isRecording) 34.dp else 46.dp)
                .clip(if (isRecording) RoundedCornerShape(10.dp) else CircleShape)
                .background(
                    when {
                        isRecording -> Brush.linearGradient(listOf(NeonDanger, Color(0xFFFF3B6B)))
                        isVideoMode -> Brush.linearGradient(listOf(PrismMagenta, Color(0xFFFF4D94)))
                        else -> Brush.radialGradient(listOf(Color.White, Color(0xFFE0F7FF)))
                    }
                )
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.85f),
                    shape = if (isRecording) RoundedCornerShape(10.dp) else CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isRecording) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = "Stop recording",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            } else if (isVideoMode) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = "Record video",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Bottom dock:
 * - Left: Gallery preview thumbnail button
 * - Center: Glowing Glass Turbine Shutter
 * - Right: `Filters` grid button + compact Photo/Video toggle
 * - Bottom bar: Minimal `STORY | REEL | POST` switcher
 */
@Composable
fun DiamondCameraBottomDock(
    destination: CaptureDestination,
    isVideoMode: Boolean,
    isRecording: Boolean,
    galleryThumb: ImageBitmap?,
    onOpenGallery: () -> Unit,
    onShutterClick: () -> Unit,
    onOpenFiltersGrid: () -> Unit,
    onToggleVideoMode: () -> Unit,
    onSelectDestination: (CaptureDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Gallery preview thumbnail
            Surface(
                onClick = onOpenGallery,
                shape = RoundedCornerShape(14.dp),
                color = PrismDarkFill.copy(alpha = 0.78f),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(listOf(PrismCyan.copy(alpha = 0.75f), PrismMagenta.copy(alpha = 0.55f)))
                ),
                modifier = Modifier
                    .size(50.dp)
                    .testTag("create_gallery_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (galleryThumb != null) {
                        Image(
                            bitmap = galleryThumb,
                            contentDescription = "Open Gallery",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Open Gallery",
                            tint = PrismCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Center: Glass Turbine Shutter Button
            GlassTurbineShutterButton(
                isVideoMode = isVideoMode,
                isRecording = isRecording,
                onClick = onShutterClick
            )

            // Right: Filters grid button
            Surface(
                onClick = onOpenFiltersGrid,
                shape = RoundedCornerShape(14.dp),
                color = PrismDarkFill.copy(alpha = 0.78f),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(listOf(PrismMagenta.copy(alpha = 0.75f), PrismCyan.copy(alpha = 0.55f)))
                ),
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("camera_filters_grid_button")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "All 20 Filters",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PrismCyan,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Minimal STORY | REEL | POST mode switcher + Photo/Video icon pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(PrismDarkFill.copy(alpha = 0.70f))
                    .border(
                        width = 0.9.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val ordered = listOf(
                    CaptureDestination.STORY to "STORY",
                    CaptureDestination.REELS to "REEL",
                    CaptureDestination.FEED to "POST"
                )
                ordered.forEach { (dest, label) ->
                    val active = destination == dest
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onSelectDestination(dest) }
                            .padding(horizontal = 12.dp)
                            .testTag("create_dest_${dest.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.sp,
                                    letterSpacing = 1.1.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium
                                ),
                                color = if (active) Color.White else Color.White.copy(alpha = 0.56f),
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (active) 22.dp else 0.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Brush.horizontalGradient(listOf(PrismCyan, PrismMagenta)))
                            )
                        }
                    }
                }
            }

            if (destination != CaptureDestination.REELS) {
                Surface(
                    onClick = onToggleVideoMode,
                    shape = CircleShape,
                    color = PrismDarkFill.copy(alpha = 0.72f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isVideoMode) PrismMagenta else PrismCyan.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("capture_mode_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isVideoMode) Icons.Rounded.Videocam else Icons.Rounded.CameraAlt,
                            contentDescription = if (isVideoMode) "Switch to Photo" else "Switch to Video",
                            tint = if (isVideoMode) PrismMagenta else PrismCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean translucent dark-glass modal grid displaying all 20 named face-glow & DSLR shaders
 * with live face diamond previews.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiamondFiltersGridSheet(
    selectedShader: DiamondFilterShader,
    fairGlowPercent: Float,
    livePreviewBitmap: ImageBitmap?,
    onSelectShader: (DiamondFilterShader) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A0E1B),
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Skin Glow & DSLR Shaders",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "${DiamondFilterShader.entries.size} Presets",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrismCyan
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("diamond_filters_grid"),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(DiamondFilterShader.entries, key = { it.name }) { shader ->
                    val isSelected = shader == selectedShader
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectShader(shader)
                                onDismiss()
                            }
                            .testTag("grid_filter_${shader.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DiamondLivePreviewFrame(
                            shader = shader,
                            fairGlowPercent = fairGlowPercent,
                            livePreviewBitmap = livePreviewBitmap,
                            isSelected = isSelected,
                            size = 62.dp
                        )
                        Text(
                            text = shader.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) PrismCyan else Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
