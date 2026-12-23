package com.arshfaris.xflox.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class LoveBubbleKind(val glyph: String) {
    RED_HEART("❤️"),
    SPARKLE_HEART("💖"),
    ROSE("🌹"),
    TWO_HEARTS("💕"),
    GROWING_HEART("💗"),
    SPARKLES("✨"),
    TULIP("🌷")
}

data class TypingBubbleParticle(
    val id: Long,
    val kind: LoveBubbleKind,
    val startX: Float,
    val startY: Float,
    val radiusDp: Float,
    val riseSpeedDpPerSec: Float,
    val driftSpeedDpPerSec: Float,
    val wobbleAmpDp: Float,
    val wobblePhase: Float,
    val createdAtMs: Long,
    val lifeMs: Long,
    val rimVariant: Int
)

/**
 * Pure Kotlin math & lifecycle engine for glowing glass love/heart/rose typing bubbles.
 */
object TypingBubbleEngine {
    const val MAX_ACTIVE_PARTICLES = 48
    private var nextId = 1L

    fun spawnBurst(
        anchorX: Float,
        anchorY: Float,
        count: Int = 2,
        nowMs: Long,
        random: Random = Random.Default
    ): List<TypingBubbleParticle> {
        val kinds = LoveBubbleKind.entries
        val safeCount = count.coerceIn(1, 5)
        return List(safeCount) { idx ->
            val kind = kinds[random.nextInt(kinds.size)]
            val xSpread = (random.nextFloat() - 0.5f) * 86f
            TypingBubbleParticle(
                id = nextId++,
                kind = kind,
                startX = anchorX + xSpread,
                startY = anchorY - random.nextFloat() * 14f,
                radiusDp = 13f + random.nextFloat() * 8f,
                riseSpeedDpPerSec = 58f + random.nextFloat() * 44f + (idx * 6f),
                driftSpeedDpPerSec = (random.nextFloat() - 0.5f) * 26f,
                wobbleAmpDp = 6f + random.nextFloat() * 9f,
                wobblePhase = random.nextFloat() * (2f * PI.toFloat()),
                createdAtMs = nowMs,
                lifeMs = 1200L + random.nextLong(480L),
                rimVariant = random.nextInt(3)
            )
        }
    }

    fun progressAt(particle: TypingBubbleParticle, nowMs: Long): Float {
        if (particle.lifeMs <= 0L) return 1f
        return ((nowMs - particle.createdAtMs).toFloat() / particle.lifeMs.toFloat()).coerceIn(0f, 1f)
    }

    fun isAlive(particle: TypingBubbleParticle, nowMs: Long): Boolean {
        return (nowMs - particle.createdAtMs) < particle.lifeMs
    }

    fun alphaAt(progress: Float): Float {
        return when {
            progress < 0.14f -> (progress / 0.14f).coerceIn(0f, 1f)
            progress > 0.65f -> (1f - ((progress - 0.65f) / 0.35f)).coerceIn(0f, 1f)
            else -> 1f
        }
    }

    fun scaleAt(progress: Float): Float {
        return when {
            progress < 0.16f -> 0.55f + (progress / 0.16f) * 0.50f
            progress < 0.35f -> 1.05f - ((progress - 0.16f) / 0.19f) * 0.05f
            else -> 1f + ((progress - 0.35f) * 0.16f)
        }
    }

    fun positionAt(particle: TypingBubbleParticle, nowMs: Long, density: Float): Offset {
        val elapsedSec = ((nowMs - particle.createdAtMs).coerceAtLeast(0L)).toFloat() / 1000f
        val wobblePx = sin((elapsedSec * 4.2f) + particle.wobblePhase) * particle.wobbleAmpDp * density
        val x = particle.startX + (particle.driftSpeedDpPerSec * density * elapsedSec) + wobblePx
        val y = particle.startY - (particle.riseSpeedDpPerSec * density * elapsedSec)
        return Offset(x, y)
    }
}

class TypingBubbleController {
    val particles = mutableStateListOf<TypingBubbleParticle>()
    var hostOriginInRoot by mutableStateOf(Offset.Zero)
    var lastBurstMs by mutableLongStateOf(0L)
    var waterThemeIndex by mutableIntStateOf(0)

    fun burstAt(rootX: Float, rootY: Float, charDelta: Int = 1) {
        val localX = rootX - hostOriginInRoot.x
        val localY = rootY - hostOriginInRoot.y
        val now = System.currentTimeMillis()
        lastBurstMs = now
        waterThemeIndex = (waterThemeIndex + 1) % WaterColorTheme.entries.size
        val burstCount = if (charDelta > 2) 3 else 2
        val spawned = TypingBubbleEngine.spawnBurst(
            anchorX = localX,
            anchorY = localY,
            count = burstCount,
            nowMs = now
        )
        particles.addAll(spawned)
        if (particles.size > TypingBubbleEngine.MAX_ACTIVE_PARTICLES) {
            val trimCount = particles.size - TypingBubbleEngine.MAX_ACTIVE_PARTICLES
            repeat(trimCount) {
                if (particles.isNotEmpty()) particles.removeAt(0)
            }
        }
    }

    fun pruneExpired(nowMs: Long) {
        var i = particles.lastIndex
        while (i >= 0) {
            if (!TypingBubbleEngine.isAlive(particles[i], nowMs)) {
                particles.removeAt(i)
            }
            i--
        }
    }
}

val LocalTypingBubbleController = compositionLocalOf<TypingBubbleController?> { null }

/**
 * Wraps screens or dialogs so translucent glass love/heart/rose bubbles float freely
 * above scrolled text fields without getting clipped.
 */
@Composable
fun TypingBubbleOverlayHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val controller = remember { TypingBubbleController() }
    val textMeasurer = rememberTextMeasurer()
    var frameClockMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val glyphLayouts = remember(textMeasurer) {
        LoveBubbleKind.entries.associateWith { kind ->
            textMeasurer.measure(
                text = kind.glyph,
                style = TextStyle(fontSize = 14.sp)
            )
        }
    }

    val localDensity = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(localDensity)
    val isKeyboardVisible = imeBottomPx > 0
    val isTypingAquariumActive = isKeyboardVisible ||
        (frameClockMs - controller.lastBurstMs) < 3000L ||
        controller.particles.isNotEmpty()
    val typingAquaticClock = rememberAquaticClockState(
        waterDurationMs = 2400,
        dripDurationMs = 2200,
        bubbleDurationMs = 3800,
        fishDurationMs = 7600
    )

    LaunchedEffect(controller.particles.size > 0, isKeyboardVisible) {
        if (controller.particles.isEmpty() && !isKeyboardVisible) return@LaunchedEffect
        while (controller.particles.isNotEmpty() || isKeyboardVisible) {
            withFrameMillis {
                val now = System.currentTimeMillis()
                frameClockMs = now
                controller.pruneExpired(now)
            }
        }
    }

    CompositionLocalProvider(LocalTypingBubbleController provides controller) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    controller.hostOriginInRoot = coords.positionInRoot()
                }
        ) {
            content()

            // Dramatic multi-color water waves & BIG colorful fish surging right above the active keyboard while typing!
            if (isTypingAquariumActive) {
                val elapsedSinceType = (frameClockMs - controller.lastBurstMs).coerceAtLeast(0L)
                val bandAlpha = when {
                    isKeyboardVisible -> 0.96f
                    controller.lastBurstMs > 0L && elapsedSinceType < 2400L -> 0.94f
                    controller.lastBurstMs > 0L && elapsedSinceType < 3000L -> 1f - ((elapsedSinceType - 2400L) / 600f)
                    else -> 0f
                }.coerceIn(0f, 1f)
                if (bandAlpha > 0.02f) {
                    val activeKeyboardWater = WaterColorTheme.entries[controller.waterThemeIndex % WaterColorTheme.entries.size]
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .imePadding()
                            .fillMaxWidth()
                            .height(138.dp)
                            .zIndex(58f)
                    ) {
                        drawKeyboardAquariumBand(
                            topY = 0f,
                            heightPx = size.height,
                            waterPhase = typingAquaticClock.waterPhase,
                            fishSwimClock = typingAquaticClock.fishSwimClock,
                            bubbleClock = typingAquaticClock.bubbleClock,
                            intensity = bandAlpha,
                            theme = activeKeyboardWater
                        )
                    }
                }
            }

            if (controller.particles.isNotEmpty()) {
                val nowSnapshot = frameClockMs
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(60f)
                ) {
                    val particleSnapshot = controller.particles.toList()
                    for (p in particleSnapshot) {
                        val progress = TypingBubbleEngine.progressAt(p, nowSnapshot)
                        if (progress >= 1f) continue
                        val alpha = TypingBubbleEngine.alphaAt(progress)
                        if (alpha <= 0.01f) continue
                        val scale = TypingBubbleEngine.scaleAt(progress)
                        val center = TypingBubbleEngine.positionAt(p, nowSnapshot, density)
                        val radiusPx = p.radiusDp.dp.toPx() * scale

                        val rimPrimary = when (p.rimVariant) {
                            0 -> Color(0xFFFF4D9E)
                            1 -> NeonCyan
                            else -> NeonViolet
                        }
                        val rimSecondary = when (p.rimVariant) {
                            0 -> NeonCyan
                            1 -> NeonMagenta
                            else -> Color(0xFFFF7EB6)
                        }

                        // Soft neon halo around bubble
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    rimPrimary.copy(alpha = 0.28f * alpha),
                                    rimSecondary.copy(alpha = 0.12f * alpha),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = radiusPx * 1.48f
                            ),
                            radius = radiusPx * 1.48f,
                            center = center
                        )

                        // Translucent glass sphere fill
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f * alpha),
                                    rimPrimary.copy(alpha = 0.18f * alpha),
                                    Color(0xFF0E162B).copy(alpha = 0.26f * alpha)
                                ),
                                center = Offset(center.x - radiusPx * 0.28f, center.y - radiusPx * 0.28f),
                                radius = radiusPx * 1.15f
                            ),
                            radius = radiusPx,
                            center = center
                        )

                        // Iridescent neon rim ring
                        drawCircle(
                            brush = Brush.linearGradient(
                                listOf(
                                    rimPrimary.copy(alpha = 0.88f * alpha),
                                    Color.White.copy(alpha = 0.65f * alpha),
                                    rimSecondary.copy(alpha = 0.85f * alpha)
                                )
                            ),
                            radius = radiusPx,
                            center = center,
                            style = Stroke(width = 1.2.dp.toPx())
                        )

                        // Glass specular highlight dot
                        drawCircle(
                            color = Color.White.copy(alpha = 0.72f * alpha),
                            radius = radiusPx * 0.18f,
                            center = Offset(center.x - radiusPx * 0.36f, center.y - radiusPx * 0.38f)
                        )

                        val layoutResult = glyphLayouts[p.kind]
                        if (layoutResult != null) {
                            val textTopLeft = Offset(
                                x = center.x - layoutResult.size.width / 2f,
                                y = center.y - layoutResult.size.height / 2f
                            )
                            drawText(
                                textLayoutResult = layoutResult,
                                topLeft = textTopLeft,
                                alpha = alpha
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Emits glowing translucent heart / love / rose bubbles whenever characters are typed into [text].
 */
fun Modifier.typingLoveBubbleAnchor(
    text: String,
    biasRight: Float = 0.68f
): Modifier = composed {
    val controller = LocalTypingBubbleController.current
    var boundsInRoot by remember { mutableStateOf<Rect?>(null) }
    var previousLength by remember { mutableIntStateOf(text.length) }

    LaunchedEffect(text) {
        val currentLength = text.length
        if (currentLength > previousLength) {
            val rect = boundsInRoot
            if (rect != null && controller != null && !rect.isEmpty) {
                val frac = (0.28f + ((currentLength % 5) * 0.12f)).coerceIn(0.22f, biasRight)
                val anchorX = rect.left + rect.width * frac
                val anchorY = rect.top + rect.height * 0.35f
                controller.burstAt(
                    rootX = anchorX,
                    rootY = anchorY,
                    charDelta = currentLength - previousLength
                )
            }
        }
        previousLength = currentLength
    }

    onGloballyPositioned { coords ->
        boundsInRoot = coords.boundsInRoot()
    }
}
