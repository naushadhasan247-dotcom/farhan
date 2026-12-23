package com.arshfaris.xflox.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arshfaris.xflox.media.DevicePerformanceOptimizer
import com.arshfaris.xflox.security.LocalSmartPowerSaveActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val AquaticObsidian = Color(0xFF02040A)
private val AquaticIce = Color(0xFFF6FAFF)

/**
 * Distinct exotic bioluminescent water palettes ("अलग-अलग खतरनाक वाटर")
 * used across Home, Profile, Settings, Reels, Dock, and Keyboard typing strip.
 */
enum class WaterColorTheme(
    val label: String,
    val deepBase: Color,
    val waveBack: Color,
    val waveMid: Color,
    val waveFront: Color,
    val foamCrest: Color,
    val streamEdge: Color,
    val bubbleTint: Color,
    val sheenTint: Color
) {
    EMERALD_CORAL(
        label = "Emerald Coral Reef",
        deepBase = Color(0xFF031919),
        waveBack = Color(0xFF00B894),
        waveMid = Color(0xFF00E5B0),
        waveFront = Color(0xFFFF4D8D),
        foamCrest = Color(0xFFFFF3C4),
        streamEdge = Color(0xFF00F5C4),
        bubbleTint = Color(0xFF6EFAD8),
        sheenTint = Color(0xFFFFB74D)
    ),
    ROYAL_AURORA(
        label = "Royal Aurora",
        deepBase = Color(0xFF0F0622),
        waveBack = Color(0xFF7B2FF7),
        waveMid = Color(0xFF00D4FF),
        waveFront = Color(0xFFFF2E97),
        foamCrest = Color(0xFFFFE1F0),
        streamEdge = Color(0xFFC084FC),
        bubbleTint = Color(0xFF7CE8FF),
        sheenTint = Color(0xFFFF8EC7)
    ),
    NEON_LAGOON(
        label = "Neon Lagoon",
        deepBase = Color(0xFF021524),
        waveBack = Color(0xFF00A8E8),
        waveMid = Color(0xFF00F5A0),
        waveFront = Color(0xFFFFC83D),
        foamCrest = Color(0xFFE8FFF8),
        streamEdge = Color(0xFF00E6C3),
        bubbleTint = Color(0xFF7DFFB3),
        sheenTint = Color(0xFFFFDF70)
    ),
    CRIMSON_ABYSS(
        label = "Crimson Sunset Abyss",
        deepBase = Color(0xFF1A0510),
        waveBack = Color(0xFFD91E5B),
        waveMid = Color(0xFFFF6B35),
        waveFront = Color(0xFF9D4EDD),
        foamCrest = Color(0xFFFFE6D5),
        streamEdge = Color(0xFFFF4D7D),
        bubbleTint = Color(0xFFFFA585),
        sheenTint = Color(0xFFFFC857)
    )
}

internal data class MiniFishSpec(
    val depthYFrac: Float,
    val lengthDp: Float,
    val speedMul: Float,
    val phaseOffset: Float,
    val movingRight: Boolean,
    val bodyColor: Color,
    val finColor: Color,
    val bellyColor: Color,
    val stripeColor: Color,
    val hasStripes: Boolean,
    val bobAmpDp: Float,
    val wagFreq: Float
)

internal data class AmbientDripSpec(
    val xFrac: Float,
    val startYFrac: Float,
    val targetYFrac: Float,
    val phaseOffset: Float,
    val sizeDp: Float,
    val accentColor: Color
)

private data class ClearBubbleSpec(
    val xFrac: Float,
    val phaseOffset: Float,
    val speedMul: Float,
    val radiusDp: Float,
    val driftAmpDp: Float,
    val tint: Color
)

// Vibrant, unmistakable, larger tropical & neon crystal fish species!
private val ColorfulTropicalFish = listOf(
    // 1. Clownfish Orange & Pearl-White Stripes
    MiniFishSpec(
        depthYFrac = 0.20f, lengthDp = 34f, speedMul = 0.78f, phaseOffset = 0.12f,
        movingRight = true,
        bodyColor = Color(0xFFFF6A1A), finColor = Color(0xFFFFB703), bellyColor = Color(0xFFFFE5B8),
        stripeColor = Color(0xFFFFFFFF), hasStripes = true, bobAmpDp = 4.2f, wagFreq = 2.6f
    ),
    // 2. Electric Coral-Pink Betta with Violet Ribbon Fins
    MiniFishSpec(
        depthYFrac = 0.34f, lengthDp = 40f, speedMul = 0.90f, phaseOffset = 0.54f,
        movingRight = false,
        bodyColor = Color(0xFFFF2B88), finColor = Color(0xFF9D4EDD), bellyColor = Color(0xFFFFB3D4),
        stripeColor = Color(0xFF00F2FF), hasStripes = true, bobAmpDp = 4.8f, wagFreq = 2.3f
    ),
    // 3. Emerald-Mint Tropical Angelfish
    MiniFishSpec(
        depthYFrac = 0.48f, lengthDp = 32f, speedMul = 1.08f, phaseOffset = 0.30f,
        movingRight = true,
        bodyColor = Color(0xFF00F5A0), finColor = Color(0xFF00D9F5), bellyColor = Color(0xFFE0FFF5),
        stripeColor = Color(0xFF0B3D3E), hasStripes = true, bobAmpDp = 3.8f, wagFreq = 3.0f
    ),
    // 4. Sovereign Golden Royal Tang
    MiniFishSpec(
        depthYFrac = 0.62f, lengthDp = 42f, speedMul = 0.72f, phaseOffset = 0.74f,
        movingRight = false,
        bodyColor = Color(0xFFFFD026), finColor = Color(0xFFFF7A00), bellyColor = Color(0xFFFFF6C2),
        stripeColor = Color(0xFF2B6BFF), hasStripes = true, bobAmpDp = 4.6f, wagFreq = 2.4f
    ),
    // 5. Royal Violet-Gold Discus
    MiniFishSpec(
        depthYFrac = 0.74f, lengthDp = 31f, speedMul = 1.02f, phaseOffset = 0.06f,
        movingRight = true,
        bodyColor = Color(0xFFA855F7), finColor = Color(0xFFFFD166), bellyColor = Color(0xFFF3D9FF),
        stripeColor = Color(0xFF45E6FF), hasStripes = true, bobAmpDp = 4.0f, wagFreq = 2.9f
    ),
    // 6. Fiery Ruby-Scarlet Koi
    MiniFishSpec(
        depthYFrac = 0.84f, lengthDp = 38f, speedMul = 0.84f, phaseOffset = 0.44f,
        movingRight = false,
        bodyColor = Color(0xFFFF3158), finColor = Color(0xFFFFC83D), bellyColor = Color(0xFFFFE5EC),
        stripeColor = Color(0xFFFFFFFF), hasStripes = true, bobAmpDp = 4.0f, wagFreq = 2.5f
    ),
    // 7. Neon Sapphire-Turquoise Tang
    MiniFishSpec(
        depthYFrac = 0.89f, lengthDp = 28f, speedMul = 1.18f, phaseOffset = 0.86f,
        movingRight = true,
        bodyColor = Color(0xFF2589FF), finColor = Color(0xFF00F5D4), bellyColor = Color(0xFFD6F3FF),
        stripeColor = Color(0xFFFFE066), hasStripes = true, bobAmpDp = 3.4f, wagFreq = 3.3f
    ),
    // 8. Sunset Tangerine-Rose Butterfly
    MiniFishSpec(
        depthYFrac = 0.27f, lengthDp = 29f, speedMul = 1.15f, phaseOffset = 0.63f,
        movingRight = false,
        bodyColor = Color(0xFFFF8833), finColor = Color(0xFFFF2E97), bellyColor = Color(0xFFFFECD1),
        stripeColor = Color(0xFF00F5D4), hasStripes = false, bobAmpDp = 3.5f, wagFreq = 3.1f
    ),
    // 9. Neon Lime-Aqua Guppy
    MiniFishSpec(
        depthYFrac = 0.93f, lengthDp = 26f, speedMul = 1.24f, phaseOffset = 0.92f,
        movingRight = false,
        bodyColor = Color(0xFF56FF7A), finColor = Color(0xFF00C2FF), bellyColor = Color(0xFFE9FFED),
        stripeColor = Color(0xFFFFD026), hasStripes = false, bobAmpDp = 3.0f, wagFreq = 3.6f
    )
)

private val DefaultAmbientDrips = listOf(
    AmbientDripSpec(0.05f, 0.00f, 0.92f, 0.04f, 2.8f, Color(0xFF6EFAD8)),
    AmbientDripSpec(0.15f, 0.03f, 0.88f, 0.27f, 2.5f, Color(0xFFFF85B3)),
    AmbientDripSpec(0.28f, 0.00f, 0.84f, 0.52f, 2.7f, Color(0xFFFFDF70)),
    AmbientDripSpec(0.41f, 0.02f, 0.90f, 0.74f, 2.8f, Color(0xFF00F2FF)),
    AmbientDripSpec(0.55f, 0.00f, 0.86f, 0.16f, 2.5f, Color(0xFF00F5A0)),
    AmbientDripSpec(0.69f, 0.02f, 0.91f, 0.43f, 2.9f, AquaticIce),
    AmbientDripSpec(0.83f, 0.00f, 0.89f, 0.67f, 2.7f, Color(0xFFA855F7)),
    AmbientDripSpec(0.95f, 0.01f, 0.93f, 0.89f, 3.0f, Color(0xFFFF6B35)),
    AmbientDripSpec(0.03f, 0.30f, 0.95f, 0.61f, 2.6f, Color(0xFF00F5C4)),
    AmbientDripSpec(0.97f, 0.25f, 0.96f, 0.11f, 2.8f, Color(0xFFFF4D8D)),
    AmbientDripSpec(0.10f, 0.50f, 0.94f, 0.39f, 2.5f, Color(0xFFFFD166)),
    AmbientDripSpec(0.90f, 0.46f, 0.95f, 0.81f, 2.6f, Color(0xFF45E6FF))
)

private val DefaultRisingBubbles = listOf(
    ClearBubbleSpec(0.06f, 0.03f, 0.95f, 4.4f, 7f, Color(0xFF00F5C4)),
    ClearBubbleSpec(0.13f, 0.36f, 1.15f, 3.0f, 6f, Color(0xFFFF8EC7)),
    ClearBubbleSpec(0.21f, 0.68f, 0.84f, 5.4f, 9f, Color(0xFFFFDF70)),
    ClearBubbleSpec(0.30f, 0.19f, 1.25f, 3.2f, 5f, Color(0xFF45E6FF)),
    ClearBubbleSpec(0.38f, 0.54f, 0.92f, 4.8f, 8f, Color(0xFF00F5A0)),
    ClearBubbleSpec(0.47f, 0.82f, 1.08f, 3.6f, 6f, AquaticIce),
    ClearBubbleSpec(0.56f, 0.11f, 0.88f, 5.2f, 8f, Color(0xFFFF4D8D)),
    ClearBubbleSpec(0.64f, 0.45f, 1.20f, 3.1f, 5f, Color(0xFF00E5B0)),
    ClearBubbleSpec(0.72f, 0.74f, 0.96f, 4.6f, 7f, Color(0xFFA855F7)),
    ClearBubbleSpec(0.80f, 0.28f, 1.12f, 3.8f, 6f, Color(0xFFFFB74D)),
    ClearBubbleSpec(0.88f, 0.62f, 0.86f, 5.6f, 9f, Color(0xFF00F2FF)),
    ClearBubbleSpec(0.94f, 0.08f, 1.18f, 4.0f, 6f, Color(0xFFFF6B35)),
    ClearBubbleSpec(0.09f, 0.87f, 1.02f, 3.4f, 5f, AquaticIce),
    ClearBubbleSpec(0.25f, 0.41f, 1.30f, 2.8f, 4f, Color(0xFF00F5A0)),
    ClearBubbleSpec(0.51f, 0.63f, 1.05f, 4.1f, 7f, Color(0xFFFFD026)),
    ClearBubbleSpec(0.76f, 0.91f, 0.90f, 4.9f, 8f, Color(0xFFFF4D8D)),
    ClearBubbleSpec(0.91f, 0.33f, 1.22f, 3.3f, 5f, Color(0xFF6EFAD8)),
    ClearBubbleSpec(0.43f, 0.23f, 1.10f, 3.7f, 6f, Color(0xFFC084FC))
)

data class AquaticClockState(
    val waterPhase: Float,
    val dripClock: Float,
    val bubbleClock: Float,
    val fishSwimClock: Float,
    val breath: Float
)

@Composable
fun rememberAquaticClockState(
    waterDurationMs: Int = 3400,
    dripDurationMs: Int = 3200,
    bubbleDurationMs: Int = 6000,
    fishDurationMs: Int = 10400
): AquaticClockState {
    val isSmartPowerSave = LocalSmartPowerSaveActive.current
    val transition = rememberInfiniteTransition(label = "liquid_crystal_aquatic")
    val waterPhaseRaw by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = waterDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aquatic_water_phase"
    )
    val dripClockRaw by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = dripDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aquatic_drip_clock"
    )
    val bubbleClockRaw by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = bubbleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aquatic_bubble_clock"
    )
    val fishClockRaw by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = fishDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aquatic_fish_clock"
    )
    val breathRaw by transition.animateFloat(
        initialValue = 0.76f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aquatic_breath"
    )

    return if (isSmartPowerSave) {
        AquaticClockState(
            waterPhase = 0.9f,
            dripClock = 0.45f,
            bubbleClock = 0.50f,
            fishSwimClock = 0.35f,
            breath = 0.88f
        )
    } else {
        AquaticClockState(
            waterPhase = waterPhaseRaw,
            dripClock = dripClockRaw,
            bubbleClock = bubbleClockRaw,
            fishSwimClock = fishClockRaw,
            breath = breathRaw
        )
    }
}

/**
 * Full-screen pinned liquid aquarium backdrop featuring vibrant multi-color waves,
 * side-edge flowing liquid streams, rising translucent bubbles, falling teardrop drips,
 * and larger colorful tropical/neon swimming fish.
 */
@Composable
fun LiquidCrystalAquaticBackdrop(
    modifier: Modifier = Modifier,
    waterHeightFraction: Float = 0.25f,
    dripCount: Int = 10,
    fishCount: Int = 7,
    bubbleCount: Int = 14,
    showSideRails: Boolean = true,
    fullHeightWater: Boolean = true,
    sideStreams: Boolean = true,
    colorTheme: WaterColorTheme = WaterColorTheme.EMERALD_CORAL,
    fishSizeScale: Float = 1.0f,
    intensity: Float = 1.0f
) {
    val context = LocalContext.current
    val isLowRamBudget = androidx.compose.runtime.remember(context) {
        DevicePerformanceOptimizer.isLowRamOrBudget(context)
    }
    val effectiveFishCount = if (isLowRamBudget) minOf(fishCount, 5) else fishCount
    val effectiveBubbleCount = if (isLowRamBudget) minOf(bubbleCount, 9) else bubbleCount
    val effectiveDripCount = if (isLowRamBudget) minOf(dripCount, 6) else dripCount
    val clock = rememberAquaticClockState()
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val clampedFraction = waterHeightFraction.coerceIn(0.14f, 0.46f)
        val oceanTop = h * (1f - clampedFraction)

        if (fullHeightWater) {
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to colorTheme.deepBase.copy(alpha = 0.38f * intensity),
                    0.34f to colorTheme.waveBack.copy(alpha = 0.12f * intensity * clock.breath),
                    0.68f to colorTheme.waveMid.copy(alpha = 0.14f * intensity * clock.breath),
                    1.0f to colorTheme.deepBase.copy(alpha = 0.48f * intensity)
                ),
                size = size
            )
            drawFullHeightWaterCaustics(
                waterPhase = clock.waterPhase,
                breath = clock.breath,
                theme = colorTheme,
                intensity = intensity
            )
        }

        if (sideStreams) {
            drawSideEdgeWaterStreams(
                waterPhase = clock.waterPhase,
                bubbleClock = clock.bubbleClock,
                breath = clock.breath,
                theme = colorTheme,
                intensity = intensity
            )
        }

        if (showSideRails) {
            val railBrushL = Brush.verticalGradient(
                listOf(
                    colorTheme.foamCrest.copy(alpha = 0.56f * intensity),
                    colorTheme.waveMid.copy(alpha = 0.62f * intensity),
                    colorTheme.waveFront.copy(alpha = 0.56f * intensity),
                    colorTheme.streamEdge.copy(alpha = 0.58f * intensity)
                )
            )
            val railBrushR = Brush.verticalGradient(
                listOf(
                    colorTheme.waveFront.copy(alpha = 0.56f * intensity),
                    colorTheme.streamEdge.copy(alpha = 0.58f * intensity),
                    colorTheme.waveBack.copy(alpha = 0.62f * intensity),
                    colorTheme.foamCrest.copy(alpha = 0.54f * intensity)
                )
            )
            drawLine(railBrushL, Offset(1.dp.toPx(), 0f), Offset(1.dp.toPx(), h), strokeWidth = 1.4.dp.toPx())
            drawLine(railBrushR, Offset(w - 1.dp.toPx(), 0f), Offset(w - 1.dp.toPx(), h), strokeWidth = 1.4.dp.toPx())
        }

        drawGlassPrismSheen(clock.dripClock, clock.breath, colorTheme, alphaScale = 0.90f * intensity)

        drawAquaticWaveLayers(
            oceanTop = oceanTop,
            waterPhase = clock.waterPhase,
            breath = clock.breath,
            theme = colorTheme,
            intensity = intensity
        )

        val fishBandTop = if (fullHeightWater) h * 0.10f else oceanTop
        val fishBandDepth = (h - fishBandTop - 12.dp.toPx()).coerceAtLeast(1f)
        drawSwimmingMiniFishSchool(
            oceanTop = fishBandTop,
            oceanDepth = fishBandDepth,
            swimClock = clock.fishSwimClock,
            waterPhase = clock.waterPhase,
            breath = clock.breath,
            fishCount = effectiveFishCount,
            sizeScale = fishSizeScale,
            intensity = intensity
        )

        drawFullHeightRisingBubbles(
            bubbleClock = clock.bubbleClock,
            waterPhase = clock.waterPhase,
            bubbleCount = effectiveBubbleCount,
            fullHeight = fullHeightWater,
            oceanTop = oceanTop,
            theme = colorTheme,
            intensity = intensity
        )

        drawAmbientWaterDrips(
            dripClock = clock.dripClock,
            breath = clock.breath,
            dripCount = effectiveDripCount,
            waterSurfaceY = oceanTop + (h - oceanTop) * 0.30f,
            theme = colorTheme,
            intensity = intensity
        )
    }
}

/**
 * Lightweight pinned foreground water overlay for scrollable screens (Home, Reels, Settings, Profile).
 */
@Composable
fun LiquidCrystalForegroundDrips(
    modifier: Modifier = Modifier,
    edgeOnly: Boolean = true,
    showSideStreams: Boolean = false,
    showEdgeBubbles: Boolean = true,
    colorTheme: WaterColorTheme = WaterColorTheme.EMERALD_CORAL,
    intensity: Float = 0.78f
) {
    val context = LocalContext.current
    val isLowRamBudget = androidx.compose.runtime.remember(context) {
        DevicePerformanceOptimizer.isLowRamOrBudget(context)
    }
    val drips = androidx.compose.runtime.remember(edgeOnly, colorTheme, isLowRamBudget) {
        val base = if (edgeOnly) {
            listOf(
                AmbientDripSpec(0.025f, 0.00f, 0.94f, 0.04f, 2.9f, colorTheme.foamCrest),
                AmbientDripSpec(0.975f, 0.01f, 0.95f, 0.38f, 3.0f, colorTheme.waveMid),
                AmbientDripSpec(0.046f, 0.22f, 0.92f, 0.64f, 2.5f, colorTheme.waveFront),
                AmbientDripSpec(0.954f, 0.19f, 0.93f, 0.16f, 2.5f, colorTheme.bubbleTint),
                AmbientDripSpec(0.032f, 0.50f, 0.96f, 0.86f, 2.7f, colorTheme.streamEdge),
                AmbientDripSpec(0.968f, 0.46f, 0.96f, 0.52f, 2.7f, colorTheme.sheenTint)
            )
        } else {
            DefaultAmbientDrips
        }
        if (isLowRamBudget) base.take(4) else base
    }
    val edgeBubbles = androidx.compose.runtime.remember(showEdgeBubbles, colorTheme, isLowRamBudget) {
        if (!showEdgeBubbles) {
            emptyList()
        } else {
            val base = listOf(
                ClearBubbleSpec(0.04f, 0.10f, 1.15f, 4.0f, 5f, colorTheme.bubbleTint),
                ClearBubbleSpec(0.07f, 0.55f, 0.92f, 3.0f, 6f, colorTheme.foamCrest),
                ClearBubbleSpec(0.03f, 0.81f, 1.24f, 4.5f, 5f, colorTheme.waveFront),
                ClearBubbleSpec(0.96f, 0.22f, 1.08f, 4.2f, 5f, colorTheme.waveMid),
                ClearBubbleSpec(0.93f, 0.67f, 0.96f, 3.1f, 6f, colorTheme.sheenTint),
                ClearBubbleSpec(0.97f, 0.90f, 1.22f, 4.4f, 4f, colorTheme.bubbleTint)
            )
            if (isLowRamBudget) base.take(4) else base
        }
    }
    val clock = rememberAquaticClockState(waterDurationMs = 3600, dripDurationMs = 3100, bubbleDurationMs = 5600)
    Canvas(modifier = modifier.fillMaxSize()) {
        if (showSideStreams) {
            drawSideEdgeWaterStreams(
                waterPhase = clock.waterPhase,
                bubbleClock = clock.bubbleClock,
                breath = clock.breath,
                theme = colorTheme,
                intensity = intensity * 0.90f
            )
        }

        drawAmbientWaterDripList(
            drips = drips,
            dripClock = clock.dripClock,
            breath = clock.breath,
            waterSurfaceY = size.height * 0.94f,
            theme = colorTheme,
            intensity = intensity
        )

        if (edgeBubbles.isNotEmpty()) {
            drawBubbleSpecList(
                bubbles = edgeBubbles,
                bubbleClock = clock.bubbleClock,
                waterPhase = clock.waterPhase,
                topY = size.height * 0.04f,
                bottomY = size.height * 0.95f,
                intensity = intensity * 0.95f
            )
        }
    }
}

/**
 * Draws lush multi-color rolling waves, cascading waterfall streaks, and cute colorful
 * little fish weaving inside the bottom armored dock behind Home, Video, +, Chat & Profile.
 */
internal fun DrawScope.drawDockAquariumInterior(
    topY: Float,
    bottomY: Float,
    waterPhase: Float,
    fishSwimClock: Float,
    dripClock: Float,
    pulse: Float,
    theme: WaterColorTheme = WaterColorTheme.EMERALD_CORAL
) {
    val w = size.width
    val h = (bottomY - topY).coerceAtLeast(1f)

    // Deep exotic aquarium glass fill
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                theme.deepBase.copy(alpha = 0.78f),
                theme.waveBack.copy(alpha = 0.22f * pulse),
                theme.waveMid.copy(alpha = 0.28f * pulse),
                theme.deepBase.copy(alpha = 0.88f)
            ),
            startY = topY,
            endY = bottomY
        ),
        topLeft = Offset(0f, topY),
        size = Size(w, h)
    )

    // 3 cascading multi-color dock waves ("लहरें गिरना चाहिए")
    val waveDefs = listOf(
        Triple(0.28f, theme.waveBack, 1.0f),
        Triple(0.52f, theme.waveMid, -1.3f),
        Triple(0.76f, theme.waveFront, 1.65f)
    )
    for ((idx, def) in waveDefs.withIndex()) {
        val (levelFrac, color, speedDir) = def
        val y0 = topY + h * levelFrac
        val fill = Path()
        val crest = Path()
        fill.moveTo(0f, bottomY)
        val steps = 38
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val x = f * w
            val y = y0 +
                sin(f * 2f * PI.toFloat() * (2.0f + idx * 0.6f) + waterPhase * speedDir) * (4.5.dp.toPx()) +
                cos(f * 2f * PI.toFloat() * 4.2f - waterPhase * 1.4f * speedDir) * (2.0.dp.toPx())
            fill.lineTo(x, y)
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
        }
        fill.lineTo(w, bottomY)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(color.copy(alpha = 0.34f * pulse), theme.deepBase.copy(alpha = 0.48f)),
                startY = y0 - 6.dp.toPx(),
                endY = bottomY
            )
        )
        drawPath(
            path = crest,
            brush = Brush.horizontalGradient(
                listOf(
                    color.copy(alpha = 0.45f),
                    theme.foamCrest.copy(alpha = 0.85f * pulse),
                    color.copy(alpha = 0.68f),
                    theme.foamCrest.copy(alpha = 0.82f * pulse),
                    color.copy(alpha = 0.45f)
                )
            ),
            style = Stroke(width = 1.45.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Waterfall cascading micro-drips dropping inside the dock behind the tab icons
    val dripXs = floatArrayOf(0.11f, 0.24f, 0.37f, 0.63f, 0.76f, 0.89f)
    dripXs.forEachIndexed { idx, xFrac ->
        val t = (dripClock * 1.35f + idx * 0.17f) % 1f
        val x = w * xFrac
        val y = topY + t * h
        val alpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.82f * pulse
        drawLine(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, theme.foamCrest.copy(alpha = alpha * 0.55f)),
                startY = (y - 10.dp.toPx()).coerceAtLeast(topY),
                endY = y
            ),
            start = Offset(x, (y - 10.dp.toPx()).coerceAtLeast(topY)),
            end = Offset(x, y),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = theme.foamCrest.copy(alpha = alpha),
            radius = 1.8.dp.toPx(),
            center = Offset(x, y)
        )
    }

    // 5 colorful tiny swimming fish gliding across the bottom dock between Home, Video, +, Chat, Profile
    drawSwimmingMiniFishSchool(
        oceanTop = topY + h * 0.14f,
        oceanDepth = (h * 0.74f).coerceAtLeast(1f),
        swimClock = fishSwimClock,
        waterPhase = waterPhase,
        breath = pulse,
        fishCount = 5,
        sizeScale = 0.50f,
        intensity = 1.0f
    )
}

/**
 * Dramatic multi-color exotic water strip & BIG colorful swimming fish rendered directly
 * above the active keyboard whenever the user types in Search, Chat, Login, or Settings!
 */
internal fun DrawScope.drawKeyboardAquariumBand(
    topY: Float,
    heightPx: Float,
    waterPhase: Float,
    fishSwimClock: Float,
    bubbleClock: Float,
    intensity: Float,
    theme: WaterColorTheme
) {
    val w = size.width
    val bottomY = topY + heightPx

    // Smooth vertical fade into the screen above so it looks like living water rising off the keyboard
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.22f to theme.deepBase.copy(alpha = 0.42f * intensity),
            0.60f to theme.waveBack.copy(alpha = 0.28f * intensity),
            1.0f to theme.deepBase.copy(alpha = 0.85f * intensity)
        ),
        topLeft = Offset(0f, topY),
        size = Size(w, heightPx)
    )

    // 3 fierce multi-color waves surging right off the top edge of the keyboard
    val waveColors = listOf(
        Triple(0.24f, theme.waveBack, 1.1f),
        Triple(0.48f, theme.waveMid, -1.45f),
        Triple(0.72f, theme.waveFront, 1.85f)
    )
    waveColors.forEachIndexed { idx, (frac, color, dir) ->
        val y0 = topY + heightPx * frac
        val fill = Path()
        val crest = Path()
        fill.moveTo(0f, bottomY)
        val steps = 42
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val x = f * w
            val y = y0 +
                sin(f * 2f * PI.toFloat() * (1.8f + idx * 0.55f) + waterPhase * dir) * (8.5.dp.toPx()) +
                cos(f * 2f * PI.toFloat() * 3.8f - waterPhase * 1.6f * dir) * (4.dp.toPx())
            fill.lineTo(x, y)
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
        }
        fill.lineTo(w, bottomY)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(color.copy(alpha = 0.42f * intensity), theme.deepBase.copy(alpha = 0.58f * intensity)),
                startY = y0 - 10.dp.toPx(),
                endY = bottomY
            )
        )
        drawPath(
            path = crest,
            brush = Brush.horizontalGradient(
                listOf(
                    color.copy(alpha = 0.55f * intensity),
                    theme.foamCrest.copy(alpha = 0.96f * intensity),
                    theme.sheenTint.copy(alpha = 0.80f * intensity),
                    theme.foamCrest.copy(alpha = 0.94f * intensity),
                    color.copy(alpha = 0.55f * intensity)
                )
            ),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Rising sparkling neon bubbles popping upward off the keyboard top edge
    for (i in 0..10) {
        val t = (bubbleClock * 1.45f + i * 0.095f) % 1f
        val xFrac = (0.05f + i * 0.09f) % 0.96f
        val bx = w * xFrac + sin(waterPhase + i * 1.6f) * 8.dp.toPx()
        val by = bottomY - t * (heightPx * 1.15f)
        val br = (2.4f + (i % 3) * 1.4f).dp.toPx()
        val bAlpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.90f * intensity
        drawClearGlassBubble(
            center = Offset(bx, by),
            radius = br,
            tint = if (i % 3 == 0) theme.foamCrest else if (i % 2 == 0) theme.bubbleTint else theme.waveFront,
            alpha = bAlpha
        )
    }

    // BIG vibrant colorful tropical fish swimming right above the active keyboard!
    drawSwimmingMiniFishSchool(
        oceanTop = topY + heightPx * 0.14f,
        oceanDepth = (heightPx * 0.78f).coerceAtLeast(1f),
        swimClock = fishSwimClock,
        waterPhase = waterPhase,
        breath = 1.0f,
        fishCount = 5,
        sizeScale = 1.18f,
        intensity = intensity
    )
}

/**
 * Draws an expanding multi-color liquid water ripple ring + rising bubble splash burst radiating out
 * from the tapped coordinate (used on Home, Reels/Video & dock tab clicks).
 */
fun DrawScope.drawLiquidTapSplashBurst(
    origin: Offset,
    progress: Float,
    accentColor: Color = Color(0xFF00F5C4),
    secondaryColor: Color = Color(0xFFFF4D8D)
) {
    if (progress <= 0f || progress >= 1f) return
    val easeOut = 1f - (1f - progress) * (1f - progress)
    val fade = (1f - progress).coerceIn(0f, 1f)

    val r1 = (14f + easeOut * 72f).dp.toPx()
    val r2 = (8f + easeOut * 46f).dp.toPx()
    drawCircle(
        color = accentColor.copy(alpha = fade * 0.85f),
        radius = r1,
        center = origin,
        style = Stroke(width = (2.8f * fade + 0.6f).dp.toPx())
    )
    drawCircle(
        color = secondaryColor.copy(alpha = fade * 0.72f),
        radius = r2,
        center = origin,
        style = Stroke(width = (1.8f * fade + 0.5f).dp.toPx())
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                Color(0xFFFFF3C4).copy(alpha = fade * 0.42f),
                accentColor.copy(alpha = fade * 0.24f),
                Color.Transparent
            ),
            center = origin,
            radius = r1 * 0.92f
        ),
        center = origin,
        radius = r1 * 0.92f
    )

    val splashColors = listOf(
        Color(0xFFFF6A1A),
        Color(0xFF00F5A0),
        Color(0xFFFF2B88),
        Color(0xFFFFD026),
        Color(0xFF00F2FF),
        Color(0xFFA855F7),
        Color(0xFFFF3158),
        AquaticIce
    )
    val count = 8
    for (i in 0 until count) {
        val angle = (-PI * 0.12 - (i.toDouble() / (count - 1)) * (PI * 0.76)).toFloat()
        val speedMul = if (i % 2 == 0) 1.0f else 0.74f
        val dist = easeOut * 62.dp.toPx() * speedMul
        val bx = origin.x + cos(angle) * dist
        val by = origin.y + sin(angle) * dist - (easeOut * easeOut * 16.dp.toPx())
        val br = ((2.4f + (i % 3) * 1.2f) * (0.4f + fade * 0.6f)).dp.toPx()
        drawClearGlassBubble(
            center = Offset(bx, by),
            radius = br,
            tint = splashColors[i % splashColors.size],
            alpha = fade * 0.95f
        )
    }
}

private fun DrawScope.drawFullHeightWaterCaustics(
    waterPhase: Float,
    breath: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val levels = floatArrayOf(0.14f, 0.30f, 0.48f, 0.66f)
    levels.forEachIndexed { idx, frac ->
        val y0 = h * frac
        val dir = if (idx % 2 == 0) 1f else -1f
        val fill = Path()
        val crest = Path()
        val steps = 36
        fill.moveTo(0f, y0 + 28.dp.toPx())
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val x = f * w
            val y = y0 +
                sin(f * 2f * PI.toFloat() * (1.4f + idx * 0.25f) + waterPhase * dir + idx * 1.2f) * (10.dp.toPx()) +
                cos(f * 2f * PI.toFloat() * 3.0f - waterPhase * 1.2f * dir) * (4.dp.toPx())
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
            fill.lineTo(x, y)
        }
        fill.lineTo(w, y0 + 30.dp.toPx())
        fill.close()

        val tint = when (idx % 3) {
            0 -> theme.waveBack
            1 -> theme.waveMid
            else -> theme.waveFront
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(
                    tint.copy(alpha = 0.11f * breath * intensity),
                    theme.sheenTint.copy(alpha = 0.03f * intensity),
                    Color.Transparent
                ),
                startY = y0 - 12.dp.toPx(),
                endY = y0 + 30.dp.toPx()
            ),
            blendMode = BlendMode.Screen
        )
        drawPath(
            path = crest,
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    tint.copy(alpha = 0.30f * breath * intensity),
                    theme.foamCrest.copy(alpha = 0.26f * breath * intensity),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 1.3.dp.toPx())
        )
    }
}

private fun DrawScope.drawSideEdgeWaterStreams(
    waterPhase: Float,
    bubbleClock: Float,
    breath: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val streamWidth = 24.dp.toPx()

    drawRect(
        brush = Brush.horizontalGradient(
            listOf(
                theme.streamEdge.copy(alpha = 0.24f * breath * intensity),
                theme.waveFront.copy(alpha = 0.10f * breath * intensity),
                Color.Transparent
            ),
            startX = 0f,
            endX = streamWidth
        ),
        topLeft = Offset.Zero,
        size = Size(streamWidth, h)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                theme.waveMid.copy(alpha = 0.10f * breath * intensity),
                theme.waveFront.copy(alpha = 0.24f * breath * intensity)
            ),
            startX = w - streamWidth,
            endX = w
        ),
        topLeft = Offset(w - streamWidth, 0f),
        size = Size(streamWidth, h)
    )

    val leftWave = Path()
    val rightWave = Path()
    val steps = 40
    for (i in 0..steps) {
        val f = i / steps.toFloat()
        val y = f * h
        val dxL = 4.5.dp.toPx() +
            sin(f * 2f * PI.toFloat() * 3.0f - waterPhase * 1.4f) * 3.5.dp.toPx() +
            cos(f * 2f * PI.toFloat() * 5.2f + waterPhase * 1.1f) * 1.5.dp.toPx()
        val dxR = w - 4.5.dp.toPx() -
            sin(f * 2f * PI.toFloat() * 3.1f + waterPhase * 1.3f + 0.8f) * 3.5.dp.toPx() -
            cos(f * 2f * PI.toFloat() * 5.0f - waterPhase * 1.1f) * 1.5.dp.toPx()
        if (i == 0) {
            leftWave.moveTo(dxL, y)
            rightWave.moveTo(dxR, y)
        } else {
            leftWave.lineTo(dxL, y)
            rightWave.lineTo(dxR, y)
        }
    }
    drawPath(
        path = leftWave,
        brush = Brush.verticalGradient(
            listOf(
                theme.streamEdge.copy(alpha = 0.56f * breath * intensity),
                theme.waveMid.copy(alpha = 0.42f * intensity),
                theme.waveFront.copy(alpha = 0.58f * breath * intensity),
                theme.foamCrest.copy(alpha = 0.48f * intensity)
            )
        ),
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(
        path = rightWave,
        brush = Brush.verticalGradient(
            listOf(
                theme.foamCrest.copy(alpha = 0.48f * intensity),
                theme.waveFront.copy(alpha = 0.58f * breath * intensity),
                theme.waveBack.copy(alpha = 0.44f * intensity),
                theme.streamEdge.copy(alpha = 0.56f * breath * intensity)
            )
        ),
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
    )

    for (i in 0..3) {
        val t = (bubbleClock * 1.3f + i * 0.25f) % 1f
        val yL = t * h
        val yR = (1f - t) * h
        drawClearGlassBubble(
            center = Offset(5.dp.toPx() + sin(yL * 0.02f) * 2.dp.toPx(), yL),
            radius = 2.8.dp.toPx(),
            tint = theme.bubbleTint,
            alpha = 0.72f * intensity
        )
        drawClearGlassBubble(
            center = Offset(w - 5.dp.toPx() + cos(yR * 0.02f) * 2.dp.toPx(), yR),
            radius = 2.8.dp.toPx(),
            tint = theme.foamCrest,
            alpha = 0.72f * intensity
        )
    }
}

private fun DrawScope.drawFullHeightRisingBubbles(
    bubbleClock: Float,
    waterPhase: Float,
    bubbleCount: Int,
    fullHeight: Boolean,
    oceanTop: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    val active = DefaultRisingBubbles.take(bubbleCount.coerceIn(1, DefaultRisingBubbles.size))
    drawBubbleSpecList(
        bubbles = active.mapIndexed { idx, b ->
            if (idx % 3 == 0) b.copy(tint = theme.bubbleTint)
            else if (idx % 3 == 1) b.copy(tint = theme.waveFront)
            else b
        },
        bubbleClock = bubbleClock,
        waterPhase = waterPhase,
        topY = if (fullHeight) size.height * 0.03f else oceanTop,
        bottomY = size.height * 0.96f,
        intensity = intensity
    )
}

private fun DrawScope.drawBubbleSpecList(
    bubbles: List<ClearBubbleSpec>,
    bubbleClock: Float,
    waterPhase: Float,
    topY: Float,
    bottomY: Float,
    intensity: Float
) {
    val w = size.width
    val spanY = (bottomY - topY).coerceAtLeast(1f)
    for ((idx, b) in bubbles.withIndex()) {
        val t = (bubbleClock * b.speedMul + b.phaseOffset) % 1f
        val x = w * b.xFrac + sin(waterPhase * 1.2f + idx * 1.9f) * b.driftAmpDp.dp.toPx()
        val y = bottomY - t * spanY
        val alpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.85f * intensity
        if (alpha > 0.05f) {
            drawClearGlassBubble(
                center = Offset(x, y),
                radius = b.radiusDp.dp.toPx(),
                tint = b.tint,
                alpha = alpha
            )
        }
    }
}

private fun DrawScope.drawClearGlassBubble(
    center: Offset,
    radius: Float,
    tint: Color,
    alpha: Float
) {
    if (radius <= 0f || alpha <= 0.02f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                tint.copy(alpha = alpha * 0.16f),
                tint.copy(alpha = alpha * 0.40f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.2f
        ),
        center = center,
        radius = radius * 1.2f
    )
    drawCircle(
        color = AquaticIce.copy(alpha = alpha * 0.78f),
        radius = radius,
        center = center,
        style = Stroke(width = (radius * 0.16f).coerceIn(0.65.dp.toPx(), 1.35.dp.toPx()))
    )
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.96f),
        radius = (radius * 0.24f).coerceAtLeast(0.8f),
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.32f)
    )
    drawCircle(
        color = tint.copy(alpha = alpha * 0.72f),
        radius = (radius * 0.16f).coerceAtLeast(0.6f),
        center = Offset(center.x + radius * 0.30f, center.y + radius * 0.28f)
    )
}

/**
 * Draws lush, colorful tropical & neon fish swimming gracefully across a water band.
 * Supports [sizeScale] so Dock uses cute tiny colorful fish (`0.50f`), full screens use
 * rich visible fish (`1.0f`), and the Keyboard Typing Band shows BIG dramatic fish (`1.18f`).
 */
internal fun DrawScope.drawSwimmingMiniFishSchool(
    oceanTop: Float,
    oceanDepth: Float,
    swimClock: Float,
    waterPhase: Float,
    breath: Float,
    fishCount: Int = ColorfulTropicalFish.size,
    sizeScale: Float = 1.0f,
    intensity: Float = 1.0f
) {
    val w = size.width
    val active = ColorfulTropicalFish.take(fishCount.coerceIn(1, ColorfulTropicalFish.size))
    for ((idx, fish) in active.withIndex()) {
        val len = (fish.lengthDp * sizeScale).dp.toPx()
        val margin = len * 2.0f
        val span = w + margin * 2f
        val rawT = (swimClock * fish.speedMul + fish.phaseOffset) % 1f
        val cx = if (fish.movingRight) {
            -margin + rawT * span
        } else {
            w + margin - rawT * span
        }
        val bob = sin(waterPhase * 1.4f + idx * 1.7f) * (fish.bobAmpDp * sizeScale).dp.toPx()
        val cy = (oceanTop + oceanDepth * fish.depthYFrac + bob)
            .coerceIn(oceanTop + len * 0.32f, oceanTop + oceanDepth - len * 0.32f)
        val tailWag = sin(waterPhase * fish.wagFreq + idx * 2.1f) * (len * 0.26f)

        drawColorfulTropicalFish(
            center = Offset(cx, cy),
            length = len,
            facingRight = fish.movingRight,
            tailWag = tailWag,
            bodyColor = fish.bodyColor,
            finColor = fish.finColor,
            bellyColor = fish.bellyColor,
            stripeColor = fish.stripeColor,
            hasStripes = fish.hasStripes,
            alpha = (0.94f * breath * intensity).coerceIn(0f, 1f)
        )

        val dir = if (fish.movingRight) -1f else 1f
        val bubblePhase = (swimClock * 4.5f + idx * 0.31f) % 1f
        val bx = cx + dir * (len * 0.65f + bubblePhase * len * 0.85f)
        val by = cy - bubblePhase * (18.dp.toPx() * sizeScale.coerceAtLeast(0.6f))
        val br = ((1.6f + (1f - bubblePhase) * 1.6f) * sizeScale.coerceIn(0.65f, 1.25f)).dp.toPx()
        val bAlpha = sin(bubblePhase * PI.toFloat()).coerceIn(0f, 1f) * 0.78f * intensity
        if (bAlpha > 0.04f) {
            drawClearGlassBubble(Offset(bx, by), br, fish.finColor, bAlpha)
        }
    }
}

private fun DrawScope.drawColorfulTropicalFish(
    center: Offset,
    length: Float,
    facingRight: Boolean,
    tailWag: Float,
    bodyColor: Color,
    finColor: Color,
    bellyColor: Color,
    stripeColor: Color,
    hasStripes: Boolean,
    alpha: Float
) {
    val dir = if (facingRight) 1f else -1f
    val halfL = length * 0.5f
    val halfH = length * 0.30f

    // Vibrant bioluminescent outer halo so colorful fish really pop on dark glass
    drawCircle(
        brush = Brush.radialGradient(
            listOf(bodyColor.copy(alpha = alpha * 0.34f), finColor.copy(alpha = alpha * 0.14f), Color.Transparent),
            center = center,
            radius = length * 0.96f
        ),
        center = center,
        radius = length * 0.96f
    )

    // Flowing forked tail fin with bright color gradient
    val tailBaseX = center.x - dir * halfL * 0.70f
    val tailTipX = center.x - dir * (halfL * 1.44f)
    val tailPath = Path().apply {
        moveTo(tailBaseX, center.y)
        quadraticTo(
            center.x - dir * halfL * 1.06f,
            center.y - halfH * 0.62f + tailWag * 0.45f,
            tailTipX,
            center.y - halfH * 1.25f + tailWag
        )
        quadraticTo(
            center.x - dir * halfL * 1.00f,
            center.y + tailWag * 0.55f,
            tailTipX,
            center.y + halfH * 1.20f + tailWag
        )
        quadraticTo(
            center.x - dir * halfL * 1.06f,
            center.y + halfH * 0.62f + tailWag * 0.45f,
            tailBaseX,
            center.y
        )
        close()
    }
    drawPath(
        path = tailPath,
        brush = Brush.horizontalGradient(
            colors = if (facingRight) {
                listOf(finColor.copy(alpha = alpha * 0.88f), bodyColor.copy(alpha = alpha * 0.94f))
            } else {
                listOf(bodyColor.copy(alpha = alpha * 0.94f), finColor.copy(alpha = alpha * 0.88f))
            },
            startX = minOf(tailBaseX, tailTipX),
            endX = maxOf(tailBaseX, tailTipX)
        )
    )

    // Flowing upper dorsal sail fin
    val dorsalPath = Path().apply {
        moveTo(center.x + dir * halfL * 0.22f, center.y - halfH * 0.80f)
        quadraticTo(
            center.x - dir * halfL * 0.16f,
            center.y - halfH * 1.85f + tailWag * 0.20f,
            center.x - dir * halfL * 0.56f,
            center.y - halfH * 0.60f
        )
        close()
    }
    drawPath(path = dorsalPath, color = finColor.copy(alpha = alpha * 0.78f))

    // Lower anal fin for richer silhouette
    val analPath = Path().apply {
        moveTo(center.x - dir * halfL * 0.08f, center.y + halfH * 0.78f)
        quadraticTo(
            center.x - dir * halfL * 0.34f,
            center.y + halfH * 1.48f + tailWag * 0.16f,
            center.x - dir * halfL * 0.56f,
            center.y + halfH * 0.58f
        )
        close()
    }
    drawPath(path = analPath, color = finColor.copy(alpha = alpha * 0.68f))

    // Plump curved tropical fish body
    val noseX = center.x + dir * halfL * 0.98f
    val rearX = center.x - dir * halfL * 0.76f
    val bodyPath = Path().apply {
        moveTo(noseX, center.y)
        cubicTo(
            center.x + dir * halfL * 0.58f, center.y - halfH * 1.32f,
            center.x - dir * halfL * 0.34f, center.y - halfH * 1.12f,
            rearX, center.y + tailWag * 0.14f
        )
        cubicTo(
            center.x - dir * halfL * 0.34f, center.y + halfH * 1.12f,
            center.x + dir * halfL * 0.58f, center.y + halfH * 1.32f,
            noseX, center.y
        )
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                bodyColor.copy(alpha = alpha),
                bellyColor.copy(alpha = alpha * 0.92f),
                finColor.copy(alpha = alpha * 0.85f)
            ),
            startY = center.y - halfH,
            endY = center.y + halfH
        )
    )

    // Decorative tropical vertical bands/stripes on striped species
    if (hasStripes) {
        val stripePositions = floatArrayOf(0.18f, -0.18f, -0.48f)
        for (sp in stripePositions) {
            val sx = center.x + dir * halfL * sp
            val sh = halfH * (if (sp == 0.18f) 0.76f else if (sp == -0.18f) 0.78f else 0.54f)
            drawLine(
                color = stripeColor.copy(alpha = alpha * 0.80f),
                start = Offset(sx + dir * length * 0.03f, center.y - sh),
                end = Offset(sx - dir * length * 0.04f, center.y + sh),
                strokeWidth = (length * 0.085f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )
        }
    }

    // Crisp glowing rim outline
    drawPath(
        path = bodyPath,
        color = AquaticIce.copy(alpha = alpha * 0.68f),
        style = Stroke(width = (length * 0.025f).coerceIn(0.7.dp.toPx(), 1.35.dp.toPx()))
    )

    // Translucent pectoral side fin
    val pecPath = Path().apply {
        moveTo(center.x + dir * halfL * 0.24f, center.y + halfH * 0.08f)
        quadraticTo(
            center.x - dir * halfL * 0.12f,
            center.y + halfH * 0.95f,
            center.x - dir * halfL * 0.30f,
            center.y + halfH * 0.28f
        )
        close()
    }
    drawPath(path = pecPath, color = AquaticIce.copy(alpha = alpha * 0.62f))

    // Expressive ringed glossy eye
    val eyeCenter = Offset(center.x + dir * halfL * 0.50f, center.y - halfH * 0.16f)
    val eyeOuterR = (length * 0.085f).coerceAtLeast(1.6f)
    drawCircle(color = Color.White.copy(alpha = alpha * 0.92f), radius = eyeOuterR, center = eyeCenter)
    drawCircle(color = AquaticObsidian.copy(alpha = alpha), radius = eyeOuterR * 0.64f, center = Offset(eyeCenter.x + dir * eyeOuterR * 0.12f, eyeCenter.y))
    drawCircle(color = Color.White, radius = (eyeOuterR * 0.28f).coerceAtLeast(0.7f), center = Offset(eyeCenter.x + dir * eyeOuterR * 0.25f, eyeCenter.y - eyeOuterR * 0.25f))
}

private fun DrawScope.drawGlassPrismSheen(
    clock: Float,
    breath: Float,
    theme: WaterColorTheme,
    alphaScale: Float
) {
    val w = size.width
    val h = size.height
    val sweepX = w * (-0.2f + clock * 1.45f)
    val path = Path().apply {
        moveTo(sweepX - w * 0.08f, 0f)
        lineTo(sweepX + w * 0.04f, 0f)
        lineTo(sweepX - w * 0.14f, h)
        lineTo(sweepX - w * 0.26f, h)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                theme.foamCrest.copy(alpha = 0.04f * breath * alphaScale),
                theme.sheenTint.copy(alpha = 0.06f * breath * alphaScale),
                Color.Transparent
            ),
            startX = sweepX - w * 0.26f,
            endX = sweepX + w * 0.04f
        ),
        blendMode = BlendMode.Screen
    )
}

private fun DrawScope.drawAquaticWaveLayers(
    oceanTop: Float,
    waterPhase: Float,
    breath: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val depth = (h - oceanTop).coerceAtLeast(1f)

    fun buildWave(levelFrac: Float, amp1: Float, amp2: Float, f1: Float, f2: Float, phase: Float): Pair<Path, Path> {
        val fill = Path()
        val crest = Path()
        val y0 = oceanTop + depth * levelFrac
        fill.moveTo(0f, h)
        val steps = 42
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val x = f * w
            val y = y0 +
                sin(f * 2f * PI.toFloat() * f1 + phase) * amp1 +
                cos(f * 2f * PI.toFloat() * f2 - phase * 1.3f) * amp2
            fill.lineTo(x, y)
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
        }
        fill.lineTo(w, h)
        fill.close()
        return fill to crest
    }

    val (backFill, backCrest) = buildWave(0.14f, 7.5.dp.toPx(), 3.4.dp.toPx(), 1.6f, 3.1f, waterPhase * 0.8f)
    drawPath(
        path = backFill,
        brush = Brush.verticalGradient(
            listOf(
                theme.waveBack.copy(alpha = 0.24f * breath * intensity),
                theme.deepBase.copy(alpha = 0.42f * intensity),
                AquaticObsidian.copy(alpha = 0.56f * intensity)
            ),
            startY = oceanTop,
            endY = h
        )
    )
    drawPath(
        path = backCrest,
        brush = Brush.horizontalGradient(
            listOf(
                theme.waveBack.copy(alpha = 0.34f * intensity),
                theme.foamCrest.copy(alpha = 0.62f * breath * intensity),
                theme.waveMid.copy(alpha = 0.46f * intensity)
            )
        ),
        style = Stroke(width = 1.5.dp.toPx())
    )

    val (midFill, midCrest) = buildWave(0.40f, 9.dp.toPx(), 4.dp.toPx(), 2.2f, 4.1f, -waterPhase * 1.15f + 1.1f)
    drawPath(
        path = midFill,
        brush = Brush.verticalGradient(
            listOf(
                theme.waveMid.copy(alpha = 0.26f * breath * intensity),
                theme.waveFront.copy(alpha = 0.16f * breath * intensity),
                AquaticObsidian.copy(alpha = 0.48f * intensity)
            ),
            startY = oceanTop + depth * 0.3f,
            endY = h
        )
    )
    drawPath(
        path = midCrest,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                theme.foamCrest.copy(alpha = 0.72f * breath * intensity),
                theme.waveMid.copy(alpha = 0.58f * breath * intensity),
                theme.sheenTint.copy(alpha = 0.62f * breath * intensity),
                Color.Transparent
            )
        ),
        style = Stroke(width = 1.9.dp.toPx())
    )

    val (frontFill, frontCrest) = buildWave(0.68f, 8.dp.toPx(), 4.2.dp.toPx(), 2.7f, 5.2f, waterPhase * 1.5f + 2.2f)
    drawPath(
        path = frontFill,
        brush = Brush.verticalGradient(
            listOf(
                theme.waveFront.copy(alpha = 0.24f * breath * intensity),
                theme.deepBase.copy(alpha = 0.36f * intensity),
                AquaticObsidian.copy(alpha = 0.42f * intensity)
            ),
            startY = oceanTop + depth * 0.55f,
            endY = h
        )
    )
    drawPath(
        path = frontCrest,
        brush = Brush.horizontalGradient(
            listOf(
                theme.waveBack.copy(alpha = 0.42f * intensity),
                theme.foamCrest.copy(alpha = 0.90f * breath * intensity),
                theme.waveFront.copy(alpha = 0.72f * breath * intensity),
                theme.foamCrest.copy(alpha = 0.86f * breath * intensity),
                theme.waveMid.copy(alpha = 0.42f * intensity)
            )
        ),
        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawAmbientWaterDrips(
    dripClock: Float,
    breath: Float,
    dripCount: Int,
    waterSurfaceY: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    drawAmbientWaterDripList(
        drips = DefaultAmbientDrips.take(dripCount.coerceIn(1, DefaultAmbientDrips.size)),
        dripClock = dripClock,
        breath = breath,
        waterSurfaceY = waterSurfaceY,
        theme = theme,
        intensity = intensity
    )
}

private fun DrawScope.drawAmbientWaterDripList(
    drips: List<AmbientDripSpec>,
    dripClock: Float,
    breath: Float,
    waterSurfaceY: Float,
    theme: WaterColorTheme,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    for (d in drips) {
        val x = w * d.xFrac
        val yStart = h * d.startYFrac
        val yEnd = minOf(h * d.targetYFrac, waterSurfaceY).coerceAtLeast(yStart + 40.dp.toPx())
        val rBase = d.sizeDp.dp.toPx()
        val t = (dripClock + d.phaseOffset) % 1f

        when {
            t < 0.24f -> {
                val g = t / 0.24f
                drawAquaticTeardrop(
                    centerX = x,
                    topY = yStart,
                    width = rBase * (0.5f + g * 1.15f),
                    height = rBase * (0.65f + g * 1.8f),
                    alpha = (0.40f + g * 0.56f) * breath * intensity,
                    tint = d.accentColor,
                    midTint = theme.waveMid
                )
            }
            t < 0.84f -> {
                val f = (t - 0.24f) / 0.60f
                val grav = f * f
                val curY = yStart + grav * (yEnd - yStart)
                val streakLen = (12f + f * 30f).dp.toPx()
                val alpha = (0.92f - f * 0.14f) * breath * intensity
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, d.accentColor.copy(alpha = alpha * 0.56f)),
                        startY = (curY - streakLen).coerceAtLeast(yStart),
                        endY = curY
                    ),
                    start = Offset(x, (curY - streakLen).coerceAtLeast(yStart)),
                    end = Offset(x, curY),
                    strokeWidth = (1.2f - f * 0.25f).dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawAquaticTeardrop(
                    centerX = x,
                    topY = curY - rBase * 0.85f,
                    width = rBase * (1.7f - f * 0.22f),
                    height = rBase * (2.3f + f * 1.1f),
                    alpha = alpha,
                    tint = d.accentColor,
                    midTint = theme.waveMid
                )
            }
            else -> {
                val sp = (t - 0.84f) / 0.16f
                val fade = (1f - sp).coerceIn(0f, 1f) * intensity
                val rx = rBase * (1.0f + sp * 4.5f)
                val ry = rx * 0.26f
                drawOval(
                    color = d.accentColor.copy(alpha = fade * 0.78f),
                    topLeft = Offset(x - rx, yEnd - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (1.45f - sp * 0.7f).dp.toPx())
                )
                val sprayDx = (3.5f + sp * 10.5f).dp.toPx()
                val sprayDy = (sin(sp * PI.toFloat()) * 6.8f).dp.toPx()
                val microR = (1.4f * fade).dp.toPx().coerceAtLeast(0.5f)
                drawCircle(theme.foamCrest.copy(alpha = fade * 0.92f), microR, Offset(x - sprayDx, yEnd - sprayDy))
                drawCircle(theme.foamCrest.copy(alpha = fade * 0.92f), microR, Offset(x + sprayDx, yEnd - sprayDy * 0.8f))
            }
        }
    }
}

private fun DrawScope.drawAquaticTeardrop(
    centerX: Float,
    topY: Float,
    width: Float,
    height: Float,
    alpha: Float,
    tint: Color,
    midTint: Color
) {
    val halfW = width * 0.5f
    val bottomY = topY + height
    val bulbY = bottomY - halfW
    val path = Path().apply {
        moveTo(centerX, topY)
        cubicTo(
            centerX + halfW * 0.26f, topY + height * 0.34f,
            centerX + halfW, bulbY - halfW * 0.65f,
            centerX + halfW, bulbY
        )
        cubicTo(
            centerX + halfW, bottomY,
            centerX - halfW, bottomY,
            centerX - halfW, bulbY
        )
        cubicTo(
            centerX - halfW, bulbY - halfW * 0.65f,
            centerX - halfW * 0.26f, topY + height * 0.34f,
            centerX, topY
        )
        close()
    }
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tint.copy(alpha = alpha * 0.36f), Color.Transparent),
            center = Offset(centerX, bulbY),
            radius = width * 1.45f
        ),
        center = Offset(centerX, bulbY),
        radius = width * 1.45f
    )
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            listOf(
                tint.copy(alpha = alpha * 0.58f),
                midTint.copy(alpha = alpha * 0.68f),
                AquaticIce.copy(alpha = alpha * 0.94f)
            ),
            startY = topY,
            endY = bottomY
        )
    )
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.96f),
        center = Offset(centerX - halfW * 0.28f, bulbY - halfW * 0.12f),
        radius = (width * 0.18f).coerceAtLeast(0.8f)
    )
}
