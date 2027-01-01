package com.arshfaris.xflox.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

enum class CaptureDestination(val label: String) {
    FEED("Feed"),
    REELS("Reels"),
    STORY("Story")
}

enum class FilterCategory(val label: String) {
    ALL("All"),
    BEAUTY_GLOW("Beauty & Glow"),
    NEON_AR("Cyber & AR"),
    CINEMATIC_FX("FX & Viral"),
    AESTHETIC("Aesthetic"),
    VIBRANT("Vibrant"),
    CINEMA_RETRO("Cinema & Film")
}

/**
 * Curated 29 Pro Beauty, Smooth Skin, Cyberpunk Neon, AR Glow, and Cinema LUT presets
 * with real-time intensity (0%..100%), soft skin-glow bloom, light leaks, film grain,
 * VHS 90s scanlines/date stamp, anamorphic lens flare, and beat-reactive glitch RGB split.
 */
enum class CameraFilterPreset(
    val displayName: String,
    val category: FilterCategory,
    val matrixValues: FloatArray,
    val overlayTint: Color,
    val overlayAlpha: Float,
    val glowAccent: Color,
    val vignetteAlpha: Float = 0f,
    val leakColor: Color = Color.Transparent,
    val leakAlpha: Float = 0f,
    val bloomColor: Color = Color.Transparent,
    val bloomAlpha: Float = 0f,
    val isSoftSkin: Boolean = false,
    val hasFilmGrain: Boolean = false,
    val hasScanlines: Boolean = false,
    val hasDateStamp: Boolean = false,
    val hasChromaticSplit: Boolean = false,
    val isBeatReactiveGlitch: Boolean = false,
    val hasAnamorphicFlare: Boolean = false,
    val previewSwatchTop: Color = Color(0xFFFFFFFF),
    val previewSwatchBottom: Color = Color(0xFF0F172A)
) {
    ORIGINAL(
        displayName = "Original",
        category = FilterCategory.ALL,
        matrixValues = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.Transparent,
        overlayAlpha = 0f,
        glowAccent = Color(0xFF00F2FF),
        previewSwatchTop = Color(0xFF94A3B8),
        previewSwatchBottom = Color(0xFF1E293B)
    ),

    SMOOTH(
        displayName = "Smooth",
        category = FilterCategory.BEAUTY_GLOW,
        matrixValues = floatArrayOf(
            0.990f, -0.014f, -0.001f, 0f, 11.1f,
            -0.004f, 0.965f, -0.001f, 0f, 11.1f,
            -0.004f, -0.014f, 0.963f, 0f, 11.1f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFEDF5),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFFF9A8D4),
        vignetteAlpha = 0.04f,
        bloomColor = Color(0xFFFFF5F8),
        bloomAlpha = 0.12f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFFF1F6),
        previewSwatchBottom = Color(0xFFF472B6)
    ),

    WARM(
        displayName = "Warm",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.172f, -0.063f, -0.006f, 0f, -1.8f,
            -0.018f, 1.053f, -0.006f, 0f, -1.8f,
            -0.016f, -0.055f, 1.029f, 0f, -1.8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF59E0B),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFFFBBF24),
        vignetteAlpha = 0.08f,
        leakColor = Color(0xFFFB923C),
        leakAlpha = 0.14f,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFFD97706)
    ),

    COOL(
        displayName = "Cool",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            0.998f, -0.028f, -0.003f, 0f, -4.1f,
            -0.009f, 1.052f, -0.003f, 0f, -4.1f,
            -0.009f, -0.032f, 1.154f, 0f, -4.1f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF38BDF8),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFF00F2FF),
        vignetteAlpha = 0.08f,
        bloomColor = Color(0xFFE0F2FE),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFBAE6FD),
        previewSwatchBottom = Color(0xFF0369A1)
    ),

    VINTAGE(
        displayName = "Vintage",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            1.12f, 0.10f, 0.04f, 0f, 12f,
            0.06f, 1.04f, 0.04f, 0f, 8f,
            0.02f, 0.06f, 0.88f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFD97706),
        overlayAlpha = 0.10f,
        glowAccent = Color(0xFFFCD34D),
        vignetteAlpha = 0.22f,
        leakColor = Color(0xFFFB923C),
        leakAlpha = 0.14f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFF78350F)
    ),

    VIVID(
        displayName = "Vivid",
        category = FilterCategory.VIBRANT,
        matrixValues = floatArrayOf(
            1.318f, -0.216f, -0.022f, 0f, -10.2f,
            -0.064f, 1.166f, -0.022f, 0f, -10.2f,
            -0.064f, -0.216f, 1.361f, 0f, -10.2f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF22D3EE),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFF38BDF8),
        vignetteAlpha = 0.08f,
        previewSwatchTop = Color(0xFF22D3EE),
        previewSwatchBottom = Color(0xFFF43F5E)
    ),

    BW(
        displayName = "B&W",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0.33f, 0.59f, 0.11f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.Transparent,
        overlayAlpha = 0f,
        glowAccent = Color(0xFFE2E8F0),
        vignetteAlpha = 0.26f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF0F172A)
    ),

    NEON_GLOW(
        displayName = "Neon Glow",
        category = FilterCategory.NEON_AR,
        matrixValues = floatArrayOf(
            1.18f, -0.04f, 0.22f, 0f, 4f,
            -0.04f, 1.14f, 0.18f, 0f, 6f,
            0.22f, 0.18f, 1.44f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF00F2FF),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFFFF007F),
        vignetteAlpha = 0.18f,
        leakColor = Color(0xFFFF007F),
        leakAlpha = 0.20f,
        bloomColor = Color(0xFF00F2FF),
        bloomAlpha = 0.24f,
        hasChromaticSplit = true,
        previewSwatchTop = Color(0xFF00F2FF),
        previewSwatchBottom = Color(0xFFFF007F)
    ),

    // -------------------------------------------------------------------------
    // Pro Beauty, Smooth Skin, Cyberpunk Neon & AR Glow Studio Presets
    // -------------------------------------------------------------------------

    PORCELAIN_BEAUTY(
        displayName = "Porcelain Beauty",
        category = FilterCategory.BEAUTY_GLOW,
        // Airbrushed radiant complexion + luminous rose-pearl highlights
        matrixValues = floatArrayOf(
            1.14f, 0.06f, 0.04f, 0f, 18f,
            0.04f, 1.12f, 0.04f, 0f, 16f,
            0.04f, 0.05f, 1.15f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFE4EF),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFFF9A8D4),
        vignetteAlpha = 0.05f,
        bloomColor = Color(0xFFFFF5F8),
        bloomAlpha = 0.30f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFFF1F6),
        previewSwatchBottom = Color(0xFFF472B6)
    ),

    SILK_SKIN_GLOW(
        displayName = "Silk Skin",
        category = FilterCategory.BEAUTY_GLOW,
        // Warm champagne skin smoothing with studio beauty keylight bloom
        matrixValues = floatArrayOf(
            1.18f, 0.07f, 0.02f, 0f, 16f,
            0.04f, 1.10f, 0.03f, 0f, 12f,
            0.01f, 0.03f, 1.04f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFED7AA),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFFDBA74),
        vignetteAlpha = 0.06f,
        bloomColor = Color(0xFFFFFBEB),
        bloomAlpha = 0.28f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFEF3C7),
        previewSwatchBottom = Color(0xFFEA580C)
    ),

    NATURAL_HD(
        displayName = "Natural HD",
        category = FilterCategory.BEAUTY_GLOW,
        // Clean editorial clarity + balanced warm skin luminance & subtle soft glow
        matrixValues = floatArrayOf(
            1.10f, 0.03f, 0.01f, 0f, 10f,
            0.02f, 1.09f, 0.02f, 0f, 9f,
            0.01f, 0.02f, 1.08f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFF8F0),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF67E8F9),
        vignetteAlpha = 0.04f,
        bloomColor = Color(0xFFFFFFFF),
        bloomAlpha = 0.22f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF38BDF8)
    ),

    CYBER_NEON_VIOLET(
        displayName = "Cyber Violet",
        category = FilterCategory.NEON_AR,
        // High-voltage magenta/violet night LUT with electric cyan shadows
        matrixValues = floatArrayOf(
            1.20f, -0.06f, 0.26f, 0f, -4f,
            -0.08f, 1.02f, 0.22f, 0f, -2f,
            0.24f, 0.14f, 1.46f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFA855F7),
        overlayAlpha = 0.11f,
        glowAccent = Color(0xFFE879F9),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFF22D3EE),
        leakAlpha = 0.18f,
        bloomColor = Color(0xFFD946EF),
        bloomAlpha = 0.20f,
        hasScanlines = true,
        previewSwatchTop = Color(0xFFE879F9),
        previewSwatchBottom = Color(0xFF3B0764)
    ),

    DIAMOND_AR_HALO(
        displayName = "Diamond AR",
        category = FilterCategory.NEON_AR,
        // Crisp crystalline sapphire highlights + AR halo bloom
        matrixValues = floatArrayOf(
            1.08f, 0.04f, 0.14f, 0f, 12f,
            0.04f, 1.16f, 0.16f, 0f, 14f,
            0.12f, 0.16f, 1.38f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF38BDF8),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFF7DD3FC),
        vignetteAlpha = 0.08f,
        bloomColor = Color(0xFFE0F2FE),
        bloomAlpha = 0.26f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFE0F2FE),
        previewSwatchBottom = Color(0xFF0284C7)
    ),

    BLADE_RUNNER_2099(
        displayName = "Blade 2099",
        category = FilterCategory.NEON_AR,
        // Rain-slicked neon amber highlights + deep cyber cyan shadows
        matrixValues = floatArrayOf(
            1.28f, -0.04f, -0.08f, 0f, 8f,
            0.04f, 1.06f, 0.10f, 0f, -2f,
            -0.08f, 0.14f, 1.34f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF0891B2),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFF00F5FF),
        vignetteAlpha = 0.28f,
        leakColor = Color(0xFFFF7A18),
        leakAlpha = 0.22f,
        hasScanlines = true,
        hasAnamorphicFlare = true,
        previewSwatchTop = Color(0xFF00F5FF),
        previewSwatchBottom = Color(0xFF9A3412)
    ),

    HOLOGRAM_PRISM(
        displayName = "Prism AR",
        category = FilterCategory.NEON_AR,
        // Holographic chromatic edge split + iridescent AR glow
        matrixValues = floatArrayOf(
            1.16f, 0.02f, 0.12f, 0f, 6f,
            0.02f, 1.18f, 0.10f, 0f, 8f,
            0.14f, 0.12f, 1.34f, 0f, 16f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF67E8F9),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFF472B6),
        vignetteAlpha = 0.14f,
        leakColor = Color(0xFFC084FC),
        leakAlpha = 0.18f,
        bloomColor = Color(0xFF38BDF8),
        bloomAlpha = 0.20f,
        hasChromaticSplit = true,
        previewSwatchTop = Color(0xFF67E8F9),
        previewSwatchBottom = Color(0xFFA855F7)
    ),

    AURORA_GLOW(
        displayName = "Aurora Glow",
        category = FilterCategory.VIBRANT,
        // Northern-lights emerald + neon violet luminescence
        matrixValues = floatArrayOf(
            0.98f, 0.04f, 0.10f, 0f, 4f,
            0.06f, 1.26f, 0.10f, 0f, 10f,
            0.10f, 0.14f, 1.28f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF10B981),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFF34D399),
        vignetteAlpha = 0.10f,
        leakColor = Color(0xFF8B5CF6),
        leakAlpha = 0.16f,
        bloomColor = Color(0xFFA7F3D0),
        bloomAlpha = 0.18f,
        previewSwatchTop = Color(0xFF34D399),
        previewSwatchBottom = Color(0xFF4C1D95)
    ),

    AESTHETIC_MOODY(
        displayName = "Aesthetic Moody",
        category = FilterCategory.AESTHETIC,
        // Dark teal shadows & warm flattering skin tones for Reels
        matrixValues = floatArrayOf(
            1.14f, -0.02f, -0.06f, 0f, -6f,
            -0.02f, 1.06f, 0.08f, 0f, -4f,
            -0.04f, 0.10f, 1.18f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF0F766E),
        overlayAlpha = 0.10f,
        glowAccent = Color(0xFF2DD4BF),
        vignetteAlpha = 0.28f,
        leakColor = Color(0xFFEA580C),
        leakAlpha = 0.10f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFF2DD4BF),
        previewSwatchBottom = Color(0xFF134E4A)
    ),

    SOFT_PEACH(
        displayName = "Peach Glow",
        category = FilterCategory.BEAUTY_GLOW,
        // Dreamy pink/peach beauty glow with smooth skin softening
        matrixValues = floatArrayOf(
            1.18f, 0.08f, 0.02f, 0f, 18f,
            0.04f, 1.04f, 0.04f, 0f, 12f,
            0.02f, 0.04f, 1.02f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFDA4AF),
        overlayAlpha = 0.12f,
        glowAccent = Color(0xFFFB7185),
        vignetteAlpha = 0.06f,
        bloomColor = Color(0xFFFFE4E6),
        bloomAlpha = 0.26f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFECDD3),
        previewSwatchBottom = Color(0xFFFB7185)
    ),

    RIO_DE_JANEIRO(
        displayName = "Rio de Janeiro",
        category = FilterCategory.VIBRANT,
        // Tropical saturation + sunny radiant glow
        matrixValues = floatArrayOf(
            1.28f, 0.04f, -0.04f, 0f, 10f,
            0.04f, 1.24f, -0.02f, 0f, 8f,
            -0.06f, 0.04f, 1.18f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFBBF24),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFF34D399),
        vignetteAlpha = 0.08f,
        leakColor = Color(0xFF10B981),
        leakAlpha = 0.14f,
        bloomColor = Color(0xFFFEF08A),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFFDE047),
        previewSwatchBottom = Color(0xFF059669)
    ),

    // -------------------------------------------------------------------------
    // 5 Pro Cinematic & Viral Reels Filters (Special Effects)
    // -------------------------------------------------------------------------

    VHS_90S_CAMCORDER(
        displayName = "VHS 90s",
        category = FilterCategory.CINEMATIC_FX,
        // Retro camcorder color bleed, lifted shadows, scanlines, date stamp & chromatic split
        matrixValues = floatArrayOf(
            1.10f, 0.10f, 0.04f, 0f, 16f,
            0.04f, 1.00f, 0.08f, 0f, 14f,
            0.04f, 0.08f, 0.88f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF59E0B),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFACC15),
        vignetteAlpha = 0.28f,
        leakColor = Color(0xFFEF4444),
        leakAlpha = 0.14f,
        hasFilmGrain = true,
        hasScanlines = true,
        hasDateStamp = true,
        hasChromaticSplit = true,
        previewSwatchTop = Color(0xFFFDE047),
        previewSwatchBottom = Color(0xFF7F1D1D)
    ),

    NEON_CYBERPUNK_NIGHT(
        displayName = "Neon Cyber",
        category = FilterCategory.CINEMATIC_FX,
        // Deep purple / electric cyan neon night look for viral Reels
        matrixValues = floatArrayOf(
            1.12f, -0.08f, 0.28f, 0f, -6f,
            -0.06f, 1.04f, 0.24f, 0f, -2f,
            0.22f, 0.16f, 1.44f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFA855F7),
        overlayAlpha = 0.10f,
        glowAccent = Color(0xFF00F5FF),
        vignetteAlpha = 0.26f,
        leakColor = Color(0xFFEC4899),
        leakAlpha = 0.22f,
        bloomColor = Color(0xFF22D3EE),
        bloomAlpha = 0.16f,
        hasScanlines = true,
        previewSwatchTop = Color(0xFF00F5FF),
        previewSwatchBottom = Color(0xFF6B21A8)
    ),

    GOLDEN_SUNSET_CINEMATIC(
        displayName = "Golden Sunset",
        category = FilterCategory.CINEMATIC_FX,
        // Anamorphic warm flare + rich cinema shadows
        matrixValues = floatArrayOf(
            1.30f, 0.14f, -0.02f, 0f, 12f,
            0.06f, 1.08f, -0.02f, 0f, 4f,
            -0.04f, 0.02f, 0.72f, 0f, -12f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFEA580C),
        overlayAlpha = 0.09f,
        glowAccent = Color(0xFFF59E0B),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFFFBBF24),
        leakAlpha = 0.24f,
        bloomColor = Color(0xFFFED7AA),
        bloomAlpha = 0.20f,
        hasAnamorphicFlare = true,
        previewSwatchTop = Color(0xFFFEF08A),
        previewSwatchBottom = Color(0xFF9A3412)
    ),

    GLITCH_RGB_SPLIT(
        displayName = "Glitch RGB",
        category = FilterCategory.CINEMATIC_FX,
        // Rhythmic beat-reactive digital glitch & RGB chromatic split
        matrixValues = floatArrayOf(
            1.22f, -0.06f, 0.08f, 0f, 0f,
            -0.04f, 1.12f, 0.06f, 0f, -2f,
            0.08f, -0.02f, 1.28f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF00F5FF),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFFF007F),
        vignetteAlpha = 0.20f,
        hasScanlines = true,
        hasChromaticSplit = true,
        isBeatReactiveGlitch = true,
        previewSwatchTop = Color(0xFF00F5FF),
        previewSwatchBottom = Color(0xFFFF007F)
    ),

    FILM_GRAIN_35MM(
        displayName = "Film 35mm",
        category = FilterCategory.CINEMATIC_FX,
        // Authentic Kodak 35mm motion picture grade with organic grain & soft vignette
        matrixValues = floatArrayOf(
            1.14f, 0.06f, -0.02f, 0f, 8f,
            0.02f, 1.08f, 0.02f, 0f, 6f,
            -0.02f, 0.06f, 0.94f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFD97706),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFDE68A),
        vignetteAlpha = 0.30f,
        leakColor = Color(0xFFB45309),
        leakAlpha = 0.14f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFF292524)
    ),

    // -------------------------------------------------------------------------
    // Additional Aesthetic, Vibrant & Cinema Studio Presets (Total: 27 / 26 LUTs)
    // -------------------------------------------------------------------------

    LOS_ANGELES(
        displayName = "Los Angeles",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.22f, 0.10f, 0.00f, 0f, 16f,
            0.05f, 1.10f, 0.02f, 0f, 10f,
            0.00f, 0.02f, 0.80f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF9800),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFFFB74D),
        vignetteAlpha = 0.12f,
        leakColor = Color(0xFFFFA726),
        leakAlpha = 0.20f,
        bloomColor = Color(0xFFFFF3E0),
        bloomAlpha = 0.14f,
        previewSwatchTop = Color(0xFFFDE047),
        previewSwatchBottom = Color(0xFFEA580C)
    ),

    TOKYO(
        displayName = "Tokyo",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            1.08f, -0.06f, 0.18f, 0f, -8f,
            -0.04f, 1.06f, 0.18f, 0f, 2f,
            0.16f, 0.12f, 1.34f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF00E5FF),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF00F5FF),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFFFF007F),
        leakAlpha = 0.18f,
        previewSwatchTop = Color(0xFF00F5FF),
        previewSwatchBottom = Color(0xFF831843)
    ),

    OSLO(
        displayName = "Oslo",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.14f, 0.06f, 0.03f, 0f, 16f,
            0.05f, 1.02f, 0.08f, 0f, 16f,
            0.04f, 0.10f, 1.18f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF0FDFA),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF7DD3FC),
        vignetteAlpha = 0.02f,
        bloomColor = Color(0xFFF8FAFC),
        bloomAlpha = 0.18f,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF38BDF8)
    ),

    VINTAGE_1998(
        displayName = "Vintage 1998",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            1.04f, 0.10f, 0.04f, 0f, 20f,
            0.05f, 0.98f, 0.06f, 0f, 16f,
            0.02f, 0.08f, 0.80f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF59E0B),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFFBBF24),
        vignetteAlpha = 0.28f,
        leakColor = Color(0xFFFF6D00),
        leakAlpha = 0.22f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFF78350F)
    ),

    NOIR_PRO(
        displayName = "Noir Pro",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            0.38f, 0.70f, 0.18f, 0f, -18f,
            0.38f, 0.70f, 0.18f, 0f, -18f,
            0.38f, 0.70f, 0.18f, 0f, -18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.Transparent,
        overlayAlpha = 0f,
        glowAccent = Color(0xFFE2E8F0),
        vignetteAlpha = 0.34f,
        previewSwatchTop = Color(0xFFF1F5F9),
        previewSwatchBottom = Color(0xFF090D16)
    ),

    CLASSIC_BW(
        displayName = "Classic B&W",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0.33f, 0.59f, 0.11f, 0f, -4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF1F2937),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFFCBD5E1),
        vignetteAlpha = 0.22f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFE2E8F0),
        previewSwatchBottom = Color(0xFF1E293B)
    ),

    GOLDEN_HOUR(
        displayName = "Golden Hour",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.26f, 0.12f, 0.02f, 0f, 20f,
            0.06f, 1.12f, 0.02f, 0f, 12f,
            -0.02f, 0.02f, 0.76f, 0f, -10f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFB300),
        overlayAlpha = 0.10f,
        glowAccent = Color(0xFFFFC107),
        vignetteAlpha = 0.14f,
        leakColor = Color(0xFFFF8F00),
        leakAlpha = 0.26f,
        bloomColor = Color(0xFFFFECB3),
        bloomAlpha = 0.22f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFEF08A),
        previewSwatchBottom = Color(0xFFD97706)
    ),

    SOLAR_POP(
        displayName = "Solar Pop",
        category = FilterCategory.VIBRANT,
        matrixValues = floatArrayOf(
            1.32f, 0.06f, -0.06f, 0f, 6f,
            0.04f, 1.18f, -0.04f, 0f, 4f,
            -0.08f, -0.02f, 1.08f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFB923C),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFF97316),
        vignetteAlpha = 0.08f,
        previewSwatchTop = Color(0xFFFDBA74),
        previewSwatchBottom = Color(0xFFEA580C)
    ),

    EMERALD_FRESH(
        displayName = "Emerald",
        category = FilterCategory.VIBRANT,
        matrixValues = floatArrayOf(
            0.96f, 0.02f, -0.04f, 0f, 2f,
            0.04f, 1.24f, 0.04f, 0f, 6f,
            -0.02f, 0.08f, 1.18f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF10B981),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF34D399),
        vignetteAlpha = 0.10f,
        previewSwatchTop = Color(0xFF6EE7B7),
        previewSwatchBottom = Color(0xFF047857)
    ),

    DREAM_PASTEL(
        displayName = "Dream Pastel",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.08f, 0.08f, 0.08f, 0f, 20f,
            0.06f, 1.06f, 0.10f, 0f, 20f,
            0.08f, 0.08f, 1.18f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFE9D5FF),
        overlayAlpha = 0.11f,
        glowAccent = Color(0xFFC084FC),
        vignetteAlpha = 0.04f,
        bloomColor = Color(0xFFFAF5FF),
        bloomAlpha = 0.22f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFF5D0FE),
        previewSwatchBottom = Color(0xFF9333EA)
    ),

    WARM_AMBER(
        displayName = "Warm Amber",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            1.20f, 0.10f, 0.00f, 0f, 12f,
            0.06f, 1.04f, 0.00f, 0f, 6f,
            -0.02f, 0.02f, 0.78f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFD97706),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFF59E0B),
        vignetteAlpha = 0.22f,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFFCD34D),
        previewSwatchBottom = Color(0xFF78350F)
    ),

    VELVET_PORTRAIT(
        displayName = "Velvet Portrait",
        category = FilterCategory.BEAUTY_GLOW,
        matrixValues = floatArrayOf(
            1.14f, 0.06f, 0.02f, 0f, 14f,
            0.03f, 1.07f, 0.03f, 0f, 10f,
            0.04f, 0.02f, 1.09f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF4B6C2),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFF472B6),
        vignetteAlpha = 0.16f,
        bloomColor = Color(0xFFFFEDF3),
        bloomAlpha = 0.24f,
        isSoftSkin = true,
        previewSwatchTop = Color(0xFFFBCFE8),
        previewSwatchBottom = Color(0xFF831843)
    ),

    TEAL_ORANGE_CINEMA(
        displayName = "Teal & Orange Cinema",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            1.28f, -0.06f, -0.10f, 0f, 10f,
            0.02f, 1.04f, 0.04f, 0f, -2f,
            -0.14f, 0.12f, 1.24f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF0E7490),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFF22D3EE),
        vignetteAlpha = 0.28f,
        leakColor = Color(0xFFFF7A18),
        leakAlpha = 0.16f,
        hasAnamorphicFlare = true,
        previewSwatchTop = Color(0xFFFB923C),
        previewSwatchBottom = Color(0xFF0F766E)
    ),

    SOFT_CREAM(
        displayName = "Soft Cream",
        category = FilterCategory.BEAUTY_GLOW,
        matrixValues = floatArrayOf(
            0.913f, 0.041f, 0.004f, 0f, 19.0f,
            0.012f, 0.914f, 0.004f, 0f, 19.0f,
            0.012f, 0.039f, 0.852f, 0f, 19.0f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFF1E0),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFFFF7ED),
        vignetteAlpha = 0.0f,
        isSoftSkin = true,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFFFF7ED),
        previewSwatchBottom = Color(0xFFD6B89C)
    ),

    ROSY_BLUSH(
        displayName = "Rosy Blush",
        category = FilterCategory.BEAUTY_GLOW,
        matrixValues = floatArrayOf(
            1.051f, -0.043f, -0.004f, 0f, 9.8f,
            -0.012f, 0.987f, -0.004f, 0f, 9.8f,
            -0.012f, -0.040f, 0.988f, 0f, 9.8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF8FB1),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFFFE4EC),
        vignetteAlpha = 0.0f,
        isSoftSkin = true,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFFFE4EC),
        previewSwatchBottom = Color(0xFFF472B6)
    ),

    HONEY_SKIN(
        displayName = "Honey Skin",
        category = FilterCategory.BEAUTY_GLOW,
        matrixValues = floatArrayOf(
            1.149f, -0.076f, -0.008f, 0f, 2.7f,
            -0.021f, 1.039f, -0.007f, 0f, 2.7f,
            -0.020f, -0.068f, 1.043f, 0f, 2.7f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF6B35C),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFDE3B4),
        vignetteAlpha = 0.06f,
        isSoftSkin = true,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFFDE3B4),
        previewSwatchBottom = Color(0xFFB7791F)
    ),

    CRISP_POP(
        displayName = "Crisp Pop",
        category = FilterCategory.VIBRANT,
        matrixValues = floatArrayOf(
            1.337f, -0.179f, -0.018f, 0f, -15.9f,
            -0.053f, 1.211f, -0.018f, 0f, -15.9f,
            -0.053f, -0.179f, 1.373f, 0f, -15.9f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF3BA7FF),
        overlayAlpha = 0.03f,
        glowAccent = Color(0xFF7DD3FC),
        vignetteAlpha = 0.08f,
        isSoftSkin = false,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFF7DD3FC),
        previewSwatchBottom = Color(0xFFF97316)
    ),

    SUN_KISSED(
        displayName = "Sun Kissed",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            1.271f, -0.115f, -0.012f, 0f, -1.4f,
            -0.031f, 1.092f, -0.011f, 0f, -1.4f,
            -0.028f, -0.096f, 1.080f, 0f, -1.4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF9F45),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFFED7AA),
        vignetteAlpha = 0.1f,
        isSoftSkin = false,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFFED7AA),
        previewSwatchBottom = Color(0xFFEA580C)
    ),

    FADED_FILM(
        displayName = "Faded Film",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            0.729f, 0.139f, 0.014f, 0f, 25.9f,
            0.040f, 0.806f, 0.014f, 0f, 25.9f,
            0.039f, 0.132f, 0.667f, 0f, 25.9f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFC9A27E),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFE7D8C9),
        vignetteAlpha = 0.14f,
        isSoftSkin = false,
        hasFilmGrain = true,
        previewSwatchTop = Color(0xFFE7D8C9),
        previewSwatchBottom = Color(0xFF6B5B4D)
    ),

    MOCHA(
        displayName = "Mocha",
        category = FilterCategory.AESTHETIC,
        matrixValues = floatArrayOf(
            0.978f, 0.147f, 0.015f, 0f, -10.7f,
            0.041f, 1.006f, 0.014f, 0f, -10.7f,
            0.038f, 0.126f, 0.817f, 0f, -10.7f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF8B5E3C),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFD6B294),
        vignetteAlpha = 0.18f,
        isSoftSkin = false,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFD6B294),
        previewSwatchBottom = Color(0xFF4A2C1A)
    ),

    MOONLIGHT(
        displayName = "Moonlight",
        category = FilterCategory.CINEMA_RETRO,
        matrixValues = floatArrayOf(
            0.694f, 0.269f, 0.027f, 0f, -14.8f,
            0.089f, 0.981f, 0.030f, 0f, -14.8f,
            0.098f, 0.329f, 0.783f, 0f, -14.8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF3B5BA9),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFBFD0FF),
        vignetteAlpha = 0.2f,
        isSoftSkin = false,
        hasFilmGrain = false,
        previewSwatchTop = Color(0xFFBFD0FF),
        previewSwatchBottom = Color(0xFF1E2A52)
    );

    fun scaledMatrixValues(intensity: Float = 1f): FloatArray {
        val alpha = intensity.coerceIn(0f, 1f)
        if (alpha <= 0.001f) {
            return floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        }
        if (alpha >= 0.999f) return matrixValues
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        return FloatArray(20) { i ->
            identity[i] + (matrixValues[i] - identity[i]) * alpha
        }
    }

    /**
     * Converts the 4x5 Android ColorMatrix (with 0..255 offsets) into a column-major
     * 4x4 OpenGL homogeneous matrix compatible with Media3 `RgbMatrix`.
     */
    fun toOpenGl4x4Matrix(intensity: Float = 1f): FloatArray {
        val m = scaledMatrixValues(intensity)
        return floatArrayOf(
            m[0], m[5], m[10], 0f,
            m[1], m[6], m[11], 0f,
            m[2], m[7], m[12], 0f,
            m[4] / 255f, m[9] / 255f, m[14] / 255f, 1f
        )
    }

    fun toComposeColorFilter(intensity: Float = 1f): ColorFilter? {
        if (this == ORIGINAL || intensity <= 0.01f) return null
        return ColorFilter.colorMatrix(ComposeColorMatrix(scaledMatrixValues(intensity)))
    }

    companion object {
        const val BAKED_PREFIX = "Baked: "

        fun fromName(raw: String?): CameraFilterPreset {
            val clean = raw?.trim().orEmpty()
            if (clean.isEmpty() || clean.startsWith(BAKED_PREFIX, ignoreCase = true)) {
                return ORIGINAL
            }
            if (clean.equals("Paris", ignoreCase = true) || clean.equals("Paris Glow", ignoreCase = true) || clean.equals("Paris Glow Beauty", ignoreCase = true)) return PORCELAIN_BEAUTY
            if (clean.equals("Clarendon", ignoreCase = true)) return TEAL_ORANGE_CINEMA
            if (clean.equals("Juno", ignoreCase = true)) return SOLAR_POP
            if (clean.equals("Lark", ignoreCase = true)) return OSLO
            if (clean.equals("Gingham", ignoreCase = true)) return VINTAGE_1998
            if (clean.equals("Valencia", ignoreCase = true)) return GOLDEN_HOUR
            if (clean.equals("Moon", ignoreCase = true)) return NOIR_PRO
            if (clean.equals("VHS 90s Camcorder", ignoreCase = true) || clean.equals("Vintage 1998 Film", ignoreCase = true) || clean.equals("Vintage 90s", ignoreCase = true)) return VHS_90S_CAMCORDER
            if (clean.equals("Neon Cyberpunk Night", ignoreCase = true) || clean.equals("Cyberpunk Neon 2077", ignoreCase = true)) return NEON_CYBERPUNK_NIGHT
            if (clean.equals("Golden Sunset Cinematic", ignoreCase = true) || clean.equals("Golden Hour Pro", ignoreCase = true)) return GOLDEN_SUNSET_CINEMATIC
            if (clean.equals("Glitch & RGB Split", ignoreCase = true)) return GLITCH_RGB_SPLIT
            if (clean.equals("Film Grain 35mm", ignoreCase = true)) return FILM_GRAIN_35MM
            if (clean.equals("Tokyo Night", ignoreCase = true)) return TOKYO
            if (clean.equals("Soft Peach", ignoreCase = true) || clean.equals("Peach Glow", ignoreCase = true)) return SOFT_PEACH
            if (clean.equals("Natural HD", ignoreCase = true)) return NATURAL_HD
            if (clean.equals("Moody Dark", ignoreCase = true)) return AESTHETIC_MOODY
            if (clean.equals("Smooth", ignoreCase = true)) return SMOOTH
            if (clean.equals("Warm", ignoreCase = true)) return WARM
            if (clean.equals("Cool", ignoreCase = true)) return COOL
            if (clean.equals("Vintage", ignoreCase = true)) return VINTAGE
            if (clean.equals("Vivid", ignoreCase = true)) return VIVID
            if (clean.equals("B&W", ignoreCase = true) || clean.equals("BW", ignoreCase = true) || clean.equals("B&W Noir", ignoreCase = true)) return BW
            if (clean.equals("Neon Glow", ignoreCase = true)) return NEON_GLOW
            return entries.firstOrNull {
                it.displayName.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
            } ?: ORIGINAL
        }

        fun badgeLabel(raw: String?): String {
            val clean = raw?.trim().orEmpty()
            return if (clean.startsWith(BAKED_PREFIX, ignoreCase = true)) {
                clean.removePrefix(BAKED_PREFIX).trim()
            } else {
                clean
            }
        }
    }
}

/**
 * Draws atmospheric filter finishes (tint, soft bloom, light leaks, anamorphic flare,
 * VHS 90s scanlines + date stamp, RGB split chromatic bars, organic 35mm film grain, and vignette)
 * onto any [Canvas] for photo/video baking.
 */
fun drawFilterAtmosphereOnCanvas(
    canvas: Canvas,
    width: Int,
    height: Int,
    preset: CameraFilterPreset,
    intensity: Float,
    seed: Int = 1998
) {
    val alphaScale = intensity.coerceIn(0f, 1f)
    if (preset == CameraFilterPreset.ORIGINAL || alphaScale <= 0.01f) return

    val wf = width.toFloat()
    val hf = height.toFloat()

    if (preset.overlayAlpha > 0f && preset.overlayTint != Color.Transparent) {
        val tintPaint = Paint().apply {
            val c = preset.overlayTint
            color = android.graphics.Color.argb(
                (preset.overlayAlpha * alphaScale * 255).toInt().coerceIn(0, 255),
                (c.red * 255).toInt().coerceIn(0, 255),
                (c.green * 255).toInt().coerceIn(0, 255),
                (c.blue * 255).toInt().coerceIn(0, 255)
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, tintPaint)
    }

    if (preset.bloomAlpha > 0f && preset.bloomColor != Color.Transparent) {
        val c = preset.bloomColor
        val centerAlpha = (preset.bloomAlpha * alphaScale * 255).toInt().coerceIn(0, 145)
        val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                wf * 0.5f,
                hf * 0.40f,
                maxOf(wf, hf) * 0.72f,
                intArrayOf(
                    android.graphics.Color.argb(
                        centerAlpha,
                        (c.red * 255).toInt().coerceIn(0, 255),
                        (c.green * 255).toInt().coerceIn(0, 255),
                        (c.blue * 255).toInt().coerceIn(0, 255)
                    ),
                    android.graphics.Color.TRANSPARENT
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, bloomPaint)
    }

    if (preset.leakAlpha > 0f && preset.leakColor != Color.Transparent) {
        val lc = preset.leakColor
        val ga = preset.glowAccent
        val la = (preset.leakAlpha * alphaScale * 255).toInt().coerceIn(0, 165)
        val leakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, wf, hf,
                intArrayOf(
                    android.graphics.Color.argb(
                        la,
                        (lc.red * 255).toInt().coerceIn(0, 255),
                        (lc.green * 255).toInt().coerceIn(0, 255),
                        (lc.blue * 255).toInt().coerceIn(0, 255)
                    ),
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb(
                        (la * 0.65f).toInt().coerceIn(0, 140),
                        (ga.red * 255).toInt().coerceIn(0, 255),
                        (ga.green * 255).toInt().coerceIn(0, 255),
                        (ga.blue * 255).toInt().coerceIn(0, 255)
                    )
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, leakPaint)
    }

    // Anamorphic warm horizontal sunset lens flare
    if (preset.hasAnamorphicFlare) {
        val flareY = hf * 0.34f
        val flareH = maxOf(28f, hf * 0.08f)
        val flareAlpha = (115 * alphaScale).toInt().coerceIn(0, 150)
        val flarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, flareY, wf, flareY,
                intArrayOf(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb((flareAlpha * 0.65f).toInt(), 251, 146, 60),
                    android.graphics.Color.argb(flareAlpha, 254, 240, 138),
                    android.graphics.Color.argb((flareAlpha * 0.65f).toInt(), 251, 146, 60),
                    android.graphics.Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, flareY - flareH * 0.5f, wf, flareY + flareH * 0.5f, flarePaint)
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb((130 * alphaScale).toInt(), 255, 251, 235)
            strokeWidth = maxOf(2f, hf * 0.004f)
        }
        canvas.drawLine(wf * 0.08f, flareY, wf * 0.92f, flareY, streakPaint)
    }

    // Subtle chromatic RGB edge split / glitch bars
    if (preset.hasChromaticSplit) {
        val rng = Random(seed + 77)
        val stripW = (wf * 0.035f * alphaScale).coerceAtLeast(4f)
        val edgeAlpha = (62 * alphaScale).toInt().coerceIn(10, 96)
        canvas.drawRect(0f, 0f, stripW, hf, Paint().apply {
            color = android.graphics.Color.argb(edgeAlpha, 255, 0, 95)
        })
        canvas.drawRect(wf - stripW, 0f, wf, hf, Paint().apply {
            color = android.graphics.Color.argb(edgeAlpha, 0, 245, 255)
        })
        if (preset.isBeatReactiveGlitch) {
            val barCount = 4
            for (b in 0 until barCount) {
                val by = rng.nextFloat() * hf
                val bh = (hf * (0.012f + rng.nextFloat() * 0.025f))
                val isCyan = b % 2 == 0
                val barPaint = Paint().apply {
                    color = if (isCyan) {
                        android.graphics.Color.argb((74 * alphaScale).toInt(), 0, 245, 255)
                    } else {
                        android.graphics.Color.argb((74 * alphaScale).toInt(), 255, 0, 127)
                    }
                }
                canvas.drawRect(0f, by, wf, (by + bh).coerceAtMost(hf), barPaint)
            }
        }
    }

    // CRT / VHS retro horizontal scanlines
    if (preset.hasScanlines) {
        val step = maxOf(4f, hf / 150f)
        val lineAlpha = (30 * alphaScale).toInt().coerceIn(6, 48)
        val scanPaint = Paint().apply {
            color = android.graphics.Color.argb(lineAlpha, 0, 0, 0)
            strokeWidth = maxOf(1f, step * 0.30f)
        }
        var y = 0f
        while (y < hf) {
            canvas.drawLine(0f, y, wf, y, scanPaint)
            y += step
        }
    }

    if (preset.hasFilmGrain) {
        val rng = Random(seed)
        val speckCount = ((width * height) / 460).coerceIn(240, 3000)
        val speckPaint = Paint().apply { strokeWidth = maxOf(1f, minOf(wf, hf) / 460f) }
        val maxAlpha = (40 * alphaScale).toInt().coerceIn(8, 52)
        for (i in 0 until speckCount) {
            val gx = rng.nextFloat() * wf
            val gy = rng.nextFloat() * hf
            val bright = rng.nextBoolean()
            val a = rng.nextInt(maxAlpha / 2, maxAlpha + 1)
            speckPaint.color = if (bright) {
                android.graphics.Color.argb(a, 255, 244, 224)
            } else {
                android.graphics.Color.argb(a, 26, 18, 12)
            }
            canvas.drawPoint(gx, gy, speckPaint)
        }
    }

    // Retro VHS 90s Camcorder date stamp & PLAY indicator
    if (preset.hasDateStamp) {
        val textSizePx = maxOf(18f, minOf(wf, hf) * 0.036f)
        val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb((225 * alphaScale).toInt(), 255, 243, 196)
            textSize = textSizePx
            typeface = android.graphics.Typeface.MONOSPACE
            setShadowLayer(4f, 1.5f, 1.5f, android.graphics.Color.BLACK)
        }
        canvas.drawText("PLAY ▸", wf * 0.06f, hf * 0.12f, stampPaint)
        val dateText = "98.07.14"
        val tw = stampPaint.measureText(dateText)
        canvas.drawText(dateText, wf - tw - wf * 0.06f, hf * 0.89f, stampPaint)
    }

    if (preset.vignetteAlpha > 0f) {
        val edgeAlpha = (preset.vignetteAlpha * alphaScale * 255).toInt().coerceIn(0, 195)
        val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                wf / 2f,
                hf / 2f,
                maxOf(wf, hf) * 0.76f,
                intArrayOf(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb(edgeAlpha, 0, 0, 0)
                ),
                floatArrayOf(0f, 0.54f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, wf, hf, vignettePaint)
    }
}

suspend fun bakeColorFilterToJpeg(
    context: Context,
    sourceUri: Uri,
    preset: CameraFilterPreset,
    intensity: Float = 1f
): Uri = withContext(Dispatchers.IO) {
    if (preset == CameraFilterPreset.ORIGINAL || intensity <= 0.01f) return@withContext sourceUri

    val alphaScale = intensity.coerceIn(0f, 1f)
    val decoded = loadOrientedBitmap(context, sourceUri) ?: return@withContext sourceUri
    val maxDim = 1600
    val scale = minOf(1f, maxDim.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1))
    val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
    val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)

    val scaledBitmap = if (scale < 0.99f) {
        Bitmap.createScaledBitmap(decoded, targetW, targetH, true).also {
            if (it !== decoded) decoded.recycle()
        }
    } else {
        decoded
    }

    val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(preset.scaledMatrixValues(alphaScale))
    }
    canvas.drawBitmap(scaledBitmap, 0f, 0f, paint)

    // Soft-focus dreamy glow pass for Paris skin-smoothing look
    if (preset.isSoftSkin) {
        val blurW = (targetW / 12).coerceAtLeast(16)
        val blurH = (targetH / 12).coerceAtLeast(16)
        val glowThumb = Bitmap.createScaledBitmap(output, blurW, blurH, true)
        val glowUp = Bitmap.createScaledBitmap(glowThumb, targetW, targetH, true)
        if (glowThumb !== glowUp) glowThumb.recycle()
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (48 * alphaScale).toInt().coerceIn(8, 56)
        }
        canvas.drawBitmap(glowUp, 0f, 0f, glowPaint)
        glowUp.recycle()
    }

    if (scaledBitmap !== output) {
        scaledBitmap.recycle()
    }

    drawFilterAtmosphereOnCanvas(
        canvas = canvas,
        width = targetW,
        height = targetH,
        preset = preset,
        intensity = alphaScale
    )

    val outFile = File(context.cacheDir, "xflox_filtered_${System.currentTimeMillis()}.jpg")
    FileOutputStream(outFile).use { stream ->
        output.compress(Bitmap.CompressFormat.JPEG, 92, stream)
    }
    output.recycle()
    Uri.fromFile(outFile)
}

fun loadOrientedBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val src = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = true
            }
        } else {
            val raw = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return null
            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }
            if (!matrix.isIdentity) {
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }
        }
    } catch (_: Exception) {
        null
    }
}
