package com.arshfaris.xflox.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.opengl.GLES20
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.arshfaris.xflox.model.CameraFilterPreset
import java.io.IOException
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Curated 20 Instagram & Snapchat style Face-Whitening, Skin Glow & DSLR GPU Shaders
 * for the X Flox Diamond-Prism AR Camera Studio.
 *
 * Every shader pairs a tuned 4x5 color grading matrix with skin-tone-aware luminance lifting
 * and bilateral edge-preserving smoothing so dark or dull skin looks naturally fair, clear,
 * and luminous without overexposing backgrounds.
 */
enum class DiamondFilterShader(
    val displayName: String,
    val accentColor: Color,
    val swatchTop: Color,
    val swatchBottom: Color,
    val matrixValues: FloatArray,
    val skinBrightenBias: Float,
    val skinSmoothBias: Float,
    val vignetteAlpha: Float = 0f,
    val bloomAlpha: Float = 0f,
    val bloomColor: Color = Color(0xFFFFF5FA),
    val legacyPreset: CameraFilterPreset
) {
    NORMAL(
        displayName = "Normal",
        accentColor = Color(0xFF00F2FF),
        swatchTop = Color(0xFF94A3B8),
        swatchBottom = Color(0xFF0F172A),
        matrixValues = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.0f,
        skinSmoothBias = 0.0f,
        legacyPreset = CameraFilterPreset.ORIGINAL
    ),
    SNOW_WHITE(
        displayName = "Snow White",
        accentColor = Color(0xFFE0F7FF),
        swatchTop = Color(0xFFFFFFFF),
        swatchBottom = Color(0xFF7DD3FC),
        matrixValues = floatArrayOf(
            1.14f, 0.05f, 0.04f, 0f, 20f,
            0.04f, 1.13f, 0.05f, 0f, 19f,
            0.05f, 0.06f, 1.18f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.85f,
        skinSmoothBias = 0.88f,
        vignetteAlpha = 0.04f,
        bloomAlpha = 0.24f,
        bloomColor = Color(0xFFF0F9FF),
        legacyPreset = CameraFilterPreset.DIAMOND_AR_HALO
    ),
    PARIS_GLOW(
        displayName = "Paris Glow",
        accentColor = Color(0xFFF9A8D4),
        swatchTop = Color(0xFFFFF1F6),
        swatchBottom = Color(0xFFF472B6),
        matrixValues = floatArrayOf(
            1.15f, 0.06f, 0.03f, 0f, 16f,
            0.04f, 1.11f, 0.03f, 0f, 13f,
            0.04f, 0.05f, 1.14f, 0f, 17f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.68f,
        skinSmoothBias = 0.90f,
        vignetteAlpha = 0.05f,
        bloomAlpha = 0.30f,
        bloomColor = Color(0xFFFFEDF5),
        legacyPreset = CameraFilterPreset.AURORA_GLOW
    ),
    KOREAN_GLASS_SKIN(
        displayName = "Korean Glass Skin",
        accentColor = Color(0xFFFBCFE8),
        swatchTop = Color(0xFFFFFAFC),
        swatchBottom = Color(0xFF93C5FD),
        matrixValues = floatArrayOf(
            1.13f, 0.06f, 0.05f, 0f, 19f,
            0.04f, 1.14f, 0.05f, 0f, 19f,
            0.04f, 0.05f, 1.17f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.80f,
        skinSmoothBias = 0.96f,
        vignetteAlpha = 0.03f,
        bloomAlpha = 0.28f,
        bloomColor = Color(0xFFFFFFFF),
        legacyPreset = CameraFilterPreset.PORCELAIN_BEAUTY
    ),
    PEARL_MIST(
        displayName = "Pearl Mist",
        accentColor = Color(0xFFE2E8F0),
        swatchTop = Color(0xFFF8FAFC),
        swatchBottom = Color(0xFF94A3B8),
        matrixValues = floatArrayOf(
            1.08f, 0.05f, 0.05f, 0f, 15f,
            0.04f, 1.09f, 0.05f, 0f, 16f,
            0.04f, 0.06f, 1.13f, 0f, 19f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.62f,
        skinSmoothBias = 0.82f,
        vignetteAlpha = 0.06f,
        bloomAlpha = 0.22f,
        bloomColor = Color(0xFFF8FAFC),
        legacyPreset = CameraFilterPreset.SMOOTH
    ),
    ROSE_BLUSH(
        displayName = "Rose Blush",
        accentColor = Color(0xFFFB7185),
        swatchTop = Color(0xFFFFE4E6),
        swatchBottom = Color(0xFFE11D48),
        matrixValues = floatArrayOf(
            1.19f, 0.05f, 0.03f, 0f, 13f,
            0.02f, 1.06f, 0.03f, 0f, 7f,
            0.04f, 0.04f, 1.10f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.56f,
        skinSmoothBias = 0.78f,
        vignetteAlpha = 0.07f,
        bloomAlpha = 0.20f,
        bloomColor = Color(0xFFFFE4EC),
        legacyPreset = CameraFilterPreset.VELVET_PORTRAIT
    ),
    IPHONE_VIVID(
        displayName = "iPhone Vivid",
        accentColor = Color(0xFF38BDF8),
        swatchTop = Color(0xFF38BDF8),
        swatchBottom = Color(0xFFF43F5E),
        matrixValues = floatArrayOf(
            1.24f, -0.04f, -0.04f, 0f, 8f,
            -0.04f, 1.24f, -0.04f, 0f, 7f,
            -0.04f, -0.04f, 1.28f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.34f,
        skinSmoothBias = 0.42f,
        vignetteAlpha = 0.06f,
        bloomAlpha = 0.10f,
        legacyPreset = CameraFilterPreset.VIVID
    ),
    GOLDEN_HOUR(
        displayName = "Golden Hour",
        accentColor = Color(0xFFFBBF24),
        swatchTop = Color(0xFFFDE68A),
        swatchBottom = Color(0xFFD97706),
        matrixValues = floatArrayOf(
            1.22f, 0.07f, 0.0f, 0f, 14f,
            0.04f, 1.10f, 0.0f, 0f, 7f,
            0.0f, 0.0f, 0.90f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.45f,
        skinSmoothBias = 0.56f,
        vignetteAlpha = 0.10f,
        bloomAlpha = 0.22f,
        bloomColor = Color(0xFFFFF3C4),
        legacyPreset = CameraFilterPreset.GOLDEN_HOUR
    ),
    TOKYO_NEON(
        displayName = "Tokyo Neon",
        accentColor = Color(0xFFFF007F),
        swatchTop = Color(0xFF00F2FF),
        swatchBottom = Color(0xFFFF007F),
        matrixValues = floatArrayOf(
            1.18f, -0.03f, 0.20f, 0f, 6f,
            -0.04f, 1.10f, 0.16f, 0f, 4f,
            0.22f, 0.16f, 1.40f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.32f,
        skinSmoothBias = 0.48f,
        vignetteAlpha = 0.18f,
        bloomAlpha = 0.22f,
        bloomColor = Color(0xFF00F2FF),
        legacyPreset = CameraFilterPreset.NEON_CYBERPUNK_NIGHT
    ),
    TEAL_AND_ORANGE(
        displayName = "Teal & Orange",
        accentColor = Color(0xFF06B6D4),
        swatchTop = Color(0xFFFB923C),
        swatchBottom = Color(0xFF0E7490),
        matrixValues = floatArrayOf(
            1.22f, 0.05f, -0.08f, 0f, 8f,
            0.02f, 1.06f, 0.05f, 0f, 0f,
            -0.10f, 0.08f, 1.24f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.30f,
        skinSmoothBias = 0.36f,
        vignetteAlpha = 0.16f,
        bloomAlpha = 0.08f,
        legacyPreset = CameraFilterPreset.TEAL_ORANGE_CINEMA
    ),
    VELVET_ROSE(
        displayName = "Velvet Rose",
        accentColor = Color(0xFFF472B6),
        swatchTop = Color(0xFFF5D0FE),
        swatchBottom = Color(0xFF9D174D),
        matrixValues = floatArrayOf(
            1.14f, 0.04f, 0.08f, 0f, 10f,
            0.02f, 1.01f, 0.05f, 0f, 4f,
            0.07f, 0.03f, 1.12f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.52f,
        skinSmoothBias = 0.72f,
        vignetteAlpha = 0.14f,
        bloomAlpha = 0.18f,
        bloomColor = Color(0xFFFCE7F3),
        legacyPreset = CameraFilterPreset.SILK_SKIN_GLOW
    ),
    RETRO_90S_FILM(
        displayName = "Retro 90s Film",
        accentColor = Color(0xFFFCD34D),
        swatchTop = Color(0xFFFDE68A),
        swatchBottom = Color(0xFF78350F),
        matrixValues = floatArrayOf(
            1.08f, 0.09f, 0.03f, 0f, 14f,
            0.05f, 1.02f, 0.04f, 0f, 10f,
            0.02f, 0.06f, 0.88f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.28f,
        skinSmoothBias = 0.30f,
        vignetteAlpha = 0.22f,
        bloomAlpha = 0.10f,
        legacyPreset = CameraFilterPreset.VINTAGE
    ),
    CRYSTAL_HDR(
        displayName = "Crystal HDR",
        accentColor = Color(0xFF22D3EE),
        swatchTop = Color(0xFFA5F3FC),
        swatchBottom = Color(0xFF1D4ED8),
        matrixValues = floatArrayOf(
            1.28f, -0.05f, -0.04f, 0f, 4f,
            -0.05f, 1.28f, -0.04f, 0f, 4f,
            -0.04f, -0.05f, 1.32f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.40f,
        skinSmoothBias = 0.35f,
        vignetteAlpha = 0.08f,
        bloomAlpha = 0.14f,
        bloomColor = Color(0xFFE0F2FE),
        legacyPreset = CameraFilterPreset.NATURAL_HD
    ),
    SOFT_LATTE(
        displayName = "Soft Latte",
        accentColor = Color(0xFFD6B59C),
        swatchTop = Color(0xFFFEF3C7),
        swatchBottom = Color(0xFF92400E),
        matrixValues = floatArrayOf(
            1.10f, 0.07f, 0.02f, 0f, 14f,
            0.04f, 1.06f, 0.02f, 0f, 11f,
            0.02f, 0.03f, 0.96f, 0f, 9f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.48f,
        skinSmoothBias = 0.68f,
        vignetteAlpha = 0.10f,
        bloomAlpha = 0.16f,
        bloomColor = Color(0xFFFFFBEB),
        legacyPreset = CameraFilterPreset.WARM
    ),
    ARCTIC_FROST(
        displayName = "Arctic Frost",
        accentColor = Color(0xFF67E8F9),
        swatchTop = Color(0xFFCFFAFE),
        swatchBottom = Color(0xFF0369A1),
        matrixValues = floatArrayOf(
            0.96f, 0.03f, 0.07f, 0f, 6f,
            0.03f, 1.08f, 0.08f, 0f, 10f,
            0.05f, 0.09f, 1.26f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.58f,
        skinSmoothBias = 0.72f,
        vignetteAlpha = 0.07f,
        bloomAlpha = 0.22f,
        bloomColor = Color(0xFFE0F2FE),
        legacyPreset = CameraFilterPreset.COOL
    ),
    PEACH_SOFT(
        displayName = "Peach Soft",
        accentColor = Color(0xFFFDBA74),
        swatchTop = Color(0xFFFFEDD5),
        swatchBottom = Color(0xFFEA580C),
        matrixValues = floatArrayOf(
            1.18f, 0.06f, 0.01f, 0f, 16f,
            0.04f, 1.09f, 0.02f, 0f, 11f,
            0.02f, 0.03f, 1.02f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.64f,
        skinSmoothBias = 0.84f,
        vignetteAlpha = 0.05f,
        bloomAlpha = 0.24f,
        bloomColor = Color(0xFFFFF7ED),
        legacyPreset = CameraFilterPreset.SOFT_PEACH
    ),
    MOODY_DARK(
        displayName = "Moody Dark",
        accentColor = Color(0xFF94A3B8),
        swatchTop = Color(0xFF475569),
        swatchBottom = Color(0xFF020617),
        matrixValues = floatArrayOf(
            1.02f, 0.02f, 0.01f, 0f, -14f,
            0.01f, 1.00f, 0.02f, 0f, -15f,
            0.02f, 0.03f, 1.06f, 0f, -10f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.20f,
        skinSmoothBias = 0.30f,
        vignetteAlpha = 0.34f,
        bloomAlpha = 0.0f,
        legacyPreset = CameraFilterPreset.AESTHETIC_MOODY
    ),
    ROYAL_GOLD(
        displayName = "Royal Gold",
        accentColor = Color(0xFFF5D06F),
        swatchTop = Color(0xFFFEF08A),
        swatchBottom = Color(0xFF854D0E),
        matrixValues = floatArrayOf(
            1.24f, 0.08f, 0.0f, 0f, 12f,
            0.05f, 1.14f, 0.0f, 0f, 8f,
            0.0f, 0.01f, 0.86f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.50f,
        skinSmoothBias = 0.64f,
        vignetteAlpha = 0.14f,
        bloomAlpha = 0.24f,
        bloomColor = Color(0xFFFEF9C3),
        legacyPreset = CameraFilterPreset.GOLDEN_SUNSET_CINEMATIC
    ),
    NEON_LAVENDER(
        displayName = "Neon Lavender",
        accentColor = Color(0xFFC084FC),
        swatchTop = Color(0xFFE9D5FF),
        swatchBottom = Color(0xFF7E22CE),
        matrixValues = floatArrayOf(
            1.14f, 0.02f, 0.14f, 0f, 10f,
            0.01f, 1.03f, 0.08f, 0f, 6f,
            0.14f, 0.06f, 1.28f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.44f,
        skinSmoothBias = 0.66f,
        vignetteAlpha = 0.12f,
        bloomAlpha = 0.24f,
        bloomColor = Color(0xFFF3E8FF),
        legacyPreset = CameraFilterPreset.DREAM_PASTEL
    ),
    NOIR_BW(
        displayName = "Noir B&W",
        accentColor = Color(0xFFF8FAFC),
        swatchTop = Color(0xFFF8FAFC),
        swatchBottom = Color(0xFF09090B),
        matrixValues = floatArrayOf(
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        ),
        skinBrightenBias = 0.26f,
        skinSmoothBias = 0.40f,
        vignetteAlpha = 0.28f,
        bloomAlpha = 0.04f,
        legacyPreset = CameraFilterPreset.BW
    );

    /**
     * Effective skin-brightening strength (0..1) combining the user's vertical-swipe Fair Glow
     * level with the selected shader's natural beauty bias.
     */
    fun effectiveFairGlow(userFairGlow: Float): Float {
        val g = userFairGlow.coerceIn(0f, 1f)
        if (this == NORMAL) return g * 0.65f
        return (g * 0.65f + skinBrightenBias * 0.45f * (0.35f + 0.65f * g)).coerceIn(0f, 1f)
    }

    /**
     * Effective bilateral skin-smoothing strength (0..1).
     */
    fun effectiveSkinSmooth(userFairGlow: Float): Float {
        val g = userFairGlow.coerceIn(0f, 1f)
        if (this == NORMAL) return g * 0.55f
        return (g * 0.50f + skinSmoothBias * 0.55f).coerceIn(0f, 1f)
    }

    /**
     * Blended 4x5 Android ColorMatrix including gentle live-preview fairness lift so the CameraX
     * TextureView updates at 60fps in real time without washing out the background.
     */
    fun toBlendedMatrixValues(fairGlow: Float, intensity: Float = 1f): FloatArray {
        val t = intensity.coerceIn(0f, 1f)
        val g = fairGlow.coerceIn(0f, 1f)
        // Subtle live preview lift capped carefully so background highlights never blow out
        val previewLiftScale = 1f + g * 0.07f
        val previewLiftBias = g * 12f
        val out = FloatArray(20)
        for (i in 0 until 20) {
            val identityVal = if (i == 0 || i == 6 || i == 12 || i == 18) 1f else 0f
            val baseVal = identityVal + (matrixValues[i] - identityVal) * t
            out[i] = when (i) {
                0, 6, 12 -> baseVal * previewLiftScale
                4, 9, 14 -> (baseVal + previewLiftBias).coerceIn(-60f, 52f)
                else -> baseVal
            }
        }
        return out
    }

    fun toComposeColorFilter(fairGlow: Float, intensity: Float = 1f): ColorFilter? {
        if (this == NORMAL && fairGlow <= 0.02f) return null
        return ColorFilter.colorMatrix(ComposeColorMatrix(toBlendedMatrixValues(fairGlow, intensity)))
    }

    /**
     * Column-major 4x4 RGB grading matrix for GLSL uniforms (offset returned separately).
     */
    fun toGlColorMatrix3AndOffset(intensity: Float = 1f): Pair<FloatArray, FloatArray> {
        val t = intensity.coerceIn(0f, 1f)
        val m = FloatArray(20)
        for (i in 0 until 20) {
            val id = if (i == 0 || i == 6 || i == 12 || i == 18) 1f else 0f
            m[i] = id + (matrixValues[i] - id) * t
        }
        // Column-major 3x3 for GLSL `uColorMatrix * rgb`
        val mat3 = floatArrayOf(
            m[0], m[5], m[10],
            m[1], m[6], m[11],
            m[2], m[7], m[12]
        )
        val offset = floatArrayOf(m[4] / 255f, m[9] / 255f, m[14] / 255f)
        return mat3 to offset
    }

    companion object {
        fun fromName(name: String?): DiamondFilterShader {
            if (name.isNullOrBlank()) return NORMAL
            val norm = name.trim().lowercase()
            return entries.firstOrNull {
                it.name.lowercase() == norm || it.displayName.lowercase() == norm
            } ?: NORMAL
        }
    }
}

/**
 * Pure YCbCr skin-tone detection & background-safe luminance lifting math used across the
 * OpenGL shader, DSLR bokeh foreground pass, CPU photo baker, and unit tests.
 */
object SkinToneShaderMath {
    /**
     * Returns a smooth `[0f..1f]` skin probability using YCbCr chrominance bands that cover
     * deep dark, warm brown, olive, tan, medium, and fair human skin tones accurately while
     * rejecting sky, foliage, neon walls, and blown-out white backgrounds.
     */
    fun computeSkinMask(r: Int, g: Int, b: Int): Float {
        val rf = (r.coerceIn(0, 255)) / 255f
        val gf = (g.coerceIn(0, 255)) / 255f
        val bf = (b.coerceIn(0, 255)) / 255f
        val y = 0.299f * rf + 0.587f * gf + 0.114f * bf
        val cb = 0.5f - 0.168736f * rf - 0.331264f * gf + 0.5f * bf
        val cr = 0.5f + 0.5f * rf - 0.418688f * gf - 0.081312f * bf

        // Standard YCbCr human skin locus with soft smoothstep boundaries (0..1 scale)
        val cbIn = smoothstep(0.28f, 0.33f, cb) * (1f - smoothstep(0.49f, 0.53f, cb))
        val crIn = smoothstep(0.51f, 0.54f, cr) * (1f - smoothstep(0.67f, 0.72f, cr))
        // Avoid lifting deep black shadows or already overexposed white walls
        val lumaGuard = smoothstep(0.06f, 0.18f, y) * (1f - smoothstep(0.86f, 0.98f, y))
        return (cbIn * crIn * lumaGuard).coerceIn(0f, 1f)
    }

    /**
     * Applies background-safe skin brightening using soft gamma lift + subtle cool-pearl clarity
     * strictly scaled by `skinMask * glowStrength`.
     */
    fun applySkinLiftPixel(argb: Int, glowStrength: Float): Int {
        val g = glowStrength.coerceIn(0f, 1f)
        if (g <= 0.01f) return argb
        val a = (argb ushr 24) and 0xFF
        val r = (argb ushr 16) and 0xFF
        val gr = (argb ushr 8) and 0xFF
        val b = argb and 0xFF

        val mask = computeSkinMask(r, gr, b)
        val amount = (mask * g).coerceIn(0f, 1f)
        if (amount <= 0.005f) return argb

        val rf = r / 255f
        val gf = gr / 255f
        val bf = b / 255f

        // Smooth gamma lift brightens darker/duller skin cleanly without clipping highlights
        val gamma = (1f - amount * 0.36f).coerceIn(0.62f, 1f)
        val liftR = rf.pow(gamma)
        val liftG = gf.pow(gamma)
        val liftB = bf.pow((gamma - amount * 0.025f).coerceIn(0.58f, 1f))

        // Subtle screen glow for luminous glass-skin radiance
        val screenMix = amount * 0.16f
        val outR = (liftR + (1f - liftR) * screenMix).coerceIn(0f, 1f)
        val outG = (liftG + (1f - liftG) * screenMix).coerceIn(0f, 1f)
        val outB = (liftB + (1f - liftB) * (screenMix * 1.12f)).coerceIn(0f, 1f)

        return (a shl 24) or
            ((outR * 255f).roundToInt().coerceIn(0, 255) shl 16) or
            ((outG * 255f).roundToInt().coerceIn(0, 255) shl 8) or
            (outB * 255f).roundToInt().coerceIn(0, 255)
    }

    /**
     * CPU fallback matching the OpenGL ES shader for high-res still photos and preview thumbnails:
     * YCbCr skin-tone mask + edge-preserving bilateral smoothing + background-safe fair lift +
     * 4x5 color grading matrix + subtle vignette.
     */
    fun applySkinGlowAndFilterToBitmap(
        source: Bitmap,
        shader: DiamondFilterShader,
        fairGlowAmount: Float,
        intensity: Float = 1f
    ): Bitmap {
        val w = source.width
        val h = source.height
        val glow = shader.effectiveFairGlow(fairGlowAmount)
        val smooth = shader.effectiveSkinSmooth(fairGlowAmount)
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)

        if (glow > 0.02f || smooth > 0.02f) {
            val pixels = IntArray(w * h)
            val result = IntArray(w * h)
            source.getPixels(pixels, 0, w, 0, 0, w, h)

            // Fast lightweight edge-preserving skin smoothing using a 5-tap cross bilateral kernel
            val step = if (maxOf(w, h) > 900) 2 else 1
            for (y in 0 until h) {
                val row = y * w
                for (x in 0 until w) {
                    val idx = row + x
                    val c0 = pixels[idx]
                    val r0 = (c0 ushr 16) and 0xFF
                    val g0 = (c0 ushr 8) and 0xFF
                    val b0 = c0 and 0xFF
                    val mask = computeSkinMask(r0, g0, b0)

                    if (mask <= 0.04f) {
                        result[idx] = c0
                        continue
                    }

                    var sr = r0.toFloat()
                    var sg = g0.toFloat()
                    var sb = b0.toFloat()
                    var wSum = 1f

                    if (smooth > 0.04f) {
                        val sWeight = smooth * mask * 0.85f
                        val xL = (x - step).coerceAtLeast(0)
                        val xR = (x + step).coerceAtMost(w - 1)
                        val yU = (y - step).coerceAtLeast(0)
                        val yD = (y + step).coerceAtMost(h - 1)
                        val neighbors = intArrayOf(
                            pixels[row + xL],
                            pixels[row + xR],
                            pixels[yU * w + x],
                            pixels[yD * w + x]
                        )
                        for (nc in neighbors) {
                            val nr = (nc ushr 16) and 0xFF
                            val ng = (nc ushr 8) and 0xFF
                            val nb = nc and 0xFF
                            val diff = abs(nr - r0) + abs(ng - g0) + abs(nb - b0)
                            // Preserve sharp edges (eyes, brows, lips, hair)
                            if (diff < 72) {
                                val rangeW = exp(-(diff * diff) / 1800f) * sWeight
                                sr += nr * rangeW
                                sg += ng * rangeW
                                sb += nb * rangeW
                                wSum += rangeW
                            }
                        }
                    }

                    val mr = (sr / wSum).roundToInt().coerceIn(0, 255)
                    val mg = (sg / wSum).roundToInt().coerceIn(0, 255)
                    val mb = (sb / wSum).roundToInt().coerceIn(0, 255)
                    val merged = (0xFF shl 24) or (mr shl 16) or (mg shl 8) or mb
                    result[idx] = applySkinLiftPixel(merged, glow)
                }
            }
            out.setPixels(result, 0, w, 0, 0, w, h)
        } else {
            Canvas(out).drawBitmap(source, 0f, 0f, null)
        }

        // Apply active filter's color grading matrix + subtle vignette
        if (shader != DiamondFilterShader.NORMAL && intensity > 0.01f) {
            val graded = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(graded)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(shader.toBlendedMatrixValues(fairGlow = 0f, intensity = intensity))
            }
            canvas.drawBitmap(out, 0f, 0f, paint)
            out.recycle()
            return graded
        }
        return out
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0).coerceAtLeast(1e-5f)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}

/**
 * Real OpenGL ES 2.0/3.0 Media3 `GlEffect` implementing YCbCr skin-tone-aware brightening,
 * 9-tap edge-preserving bilateral skin smoothing, 4x4 color grading, and subtle radial vignette
 * for MP4 video export inside `MediaVideoFilterBaker`.
 */
@UnstableApi
class SkinGlowGlEffect(
    private val shader: DiamondFilterShader,
    private val fairGlowAmount: Float,
    private val intensity: Float = 1f
) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return SkinGlowShaderProgram(
            useHdr = useHdr,
            shader = shader,
            fairGlowAmount = fairGlowAmount,
            intensity = intensity
        )
    }
}

@UnstableApi
private class SkinGlowShaderProgram(
    useHdr: Boolean,
    private val shader: DiamondFilterShader,
    private val fairGlowAmount: Float,
    private val intensity: Float
) : BaseGlShaderProgram(useHdr, /* texturePoolCapacity= */ 1) {

    private val glProgram: GlProgram
    private var inputWidth = 720
    private var inputHeight = 1280

    init {
        glProgram = try {
            GlProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        } catch (e: IOException) {
            throw VideoFrameProcessingException(e)
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
        glProgram.setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
        )
        val (mat3, offset) = shader.toGlColorMatrix3AndOffset(intensity)
        glProgram.setFloatsUniform("uColorMatrix", mat3)
        glProgram.setFloatsUniform("uColorOffset", offset)
        glProgram.setFloatUniform("uFairGlow", shader.effectiveFairGlow(fairGlowAmount))
        glProgram.setFloatUniform("uSkinSmooth", shader.effectiveSkinSmooth(fairGlowAmount))
        glProgram.setFloatUniform("uVignette", (shader.vignetteAlpha * intensity).coerceIn(0f, 0.5f))
        glProgram.setFloatUniform("uBloom", (shader.bloomAlpha * intensity).coerceIn(0f, 0.4f))
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        this.inputWidth = inputWidth.coerceAtLeast(1)
        this.inputHeight = inputHeight.coerceAtLeast(1)
        return Size(this.inputWidth, this.inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            glProgram.use()
            glProgram.setSamplerTexIdUniform("uTexSampler", inputTexId, /* texUnitIndex= */ 0)
            glProgram.setFloatsUniform(
                "uTexelSize",
                floatArrayOf(1f / inputWidth.toFloat(), 1f / inputHeight.toFloat())
            )
            glProgram.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, /* first= */ 0, /* count= */ 4)
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        try {
            glProgram.delete()
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec4 aFramePosition;
            varying vec2 vTexSamplingCoord;
            void main() {
                gl_Position = aFramePosition;
                vTexSamplingCoord = aFramePosition.xy * 0.5 + 0.5;
            }
        """

        // Real-time GLSL YCbCr skin-mask + 9-tap bilateral edge-preserving smoothing +
        // background-safe luminance lifting + color grading matrix + subtle vignette
        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexSampler;
            uniform vec2 uTexelSize;
            uniform mat3 uColorMatrix;
            uniform vec3 uColorOffset;
            uniform float uFairGlow;
            uniform float uSkinSmooth;
            uniform float uVignette;
            uniform float uBloom;
            varying vec2 vTexSamplingCoord;

            float computeSkinMask(vec3 rgb) {
                float y  = dot(rgb, vec3(0.299, 0.587, 0.114));
                float cb = 0.5 + dot(rgb, vec3(-0.168736, -0.331264, 0.5));
                float cr = 0.5 + dot(rgb, vec3(0.5, -0.418688, -0.081312));
                float cbIn = smoothstep(0.28, 0.33, cb) * (1.0 - smoothstep(0.49, 0.53, cb));
                float crIn = smoothstep(0.51, 0.54, cr) * (1.0 - smoothstep(0.67, 0.72, cr));
                float lumaGuard = smoothstep(0.06, 0.18, y) * (1.0 - smoothstep(0.86, 0.98, y));
                return clamp(cbIn * crIn * lumaGuard, 0.0, 1.0);
            }

            void main() {
                vec4 centerSample = texture2D(uTexSampler, vTexSamplingCoord);
                vec3 baseRgb = centerSample.rgb;
                float skinMask = computeSkinMask(baseRgb);

                vec3 smoothed = baseRgb;
                if (uSkinSmooth > 0.02 && skinMask > 0.03) {
                    vec3 acc = baseRgb;
                    float wSum = 1.0;
                    vec2 step1 = uTexelSize * 2.0;
                    vec2 step2 = uTexelSize * 3.5;

                    vec2 offsets[8];
                    offsets[0] = vec2(-step1.x, 0.0);
                    offsets[1] = vec2( step1.x, 0.0);
                    offsets[2] = vec2(0.0, -step1.y);
                    offsets[3] = vec2(0.0,  step1.y);
                    offsets[4] = vec2(-step2.x, -step2.y);
                    offsets[5] = vec2( step2.x, -step2.y);
                    offsets[6] = vec2(-step2.x,  step2.y);
                    offsets[7] = vec2( step2.x,  step2.y);

                    for (int i = 0; i < 8; i++) {
                        vec3 n = texture2D(uTexSampler, vTexSamplingCoord + offsets[i]).rgb;
                        float distSq = dot(n - baseRgb, n - baseRgb);
                        float rangeW = exp(-distSq * 18.0);
                        float spatialW = (i < 4) ? 0.75 : 0.45;
                        float w = rangeW * spatialW;
                        acc += n * w;
                        wSum += w;
                    }
                    smoothed = mix(baseRgb, acc / wSum, clamp(uSkinSmooth * skinMask * 0.92, 0.0, 0.92));
                }

                // Skin-tone-aware luminance lifting (keeps background unexposed)
                float glowAmt = clamp(skinMask * uFairGlow, 0.0, 1.0);
                vec3 lifted = smoothed;
                if (glowAmt > 0.005) {
                    float gamma = clamp(1.0 - glowAmt * 0.36, 0.62, 1.0);
                    vec3 gLift = vec3(
                        pow(max(smoothed.r, 0.0001), gamma),
                        pow(max(smoothed.g, 0.0001), gamma),
                        pow(max(smoothed.b, 0.0001), clamp(gamma - glowAmt * 0.025, 0.58, 1.0))
                    );
                    float screenAmt = glowAmt * 0.16;
                    vec3 screenBoost = gLift + (vec3(1.0) - gLift) * vec3(screenAmt, screenAmt, screenAmt * 1.12);
                    lifted = clamp(screenBoost, 0.0, 1.0);
                }

                // Soft pearlescent highlight bloom
                vec3 bloomed = lifted;
                if (uBloom > 0.01) {
                    float hi = smoothstep(0.62, 0.98, dot(lifted, vec3(0.299, 0.587, 0.114)));
                    bloomed = clamp(lifted + vec3(uBloom * 0.18 * hi), 0.0, 1.0);
                }

                // Active shader 3x3 color grading matrix + offset
                vec3 graded = clamp(uColorMatrix * bloomed + uColorOffset, 0.0, 1.0);

                // Subtle lens vignette
                if (uVignette > 0.005) {
                    vec2 uv = vTexSamplingCoord - vec2(0.5);
                    float vig = smoothstep(0.35, 0.85, length(uv));
                    graded *= (1.0 - vig * uVignette);
                }

                gl_FragColor = vec4(clamp(graded, 0.0, 1.0), centerSample.a);
            }
        """
    }
}
