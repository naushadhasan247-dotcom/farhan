package com.arshfaris.xflox.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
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

enum class CaptureDestination(val label: String) {
    FEED("Feed"),
    REELS("Reels"),
    STORY("Story")
}

enum class FilterCategory(val label: String) {
    ALL("All"),
    BEAUTY("White & Beauty"),
    CYBER_NEON("Cyber Neon"),
    CINEMA("Cinema"),
    STUDIO("Studio"),
    MOOD("Mood"),
    RETRO("Retro")
}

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
    val previewSwatchTop: Color = Color(0xFFFFFFFF),
    val previewSwatchBottom: Color = Color(0xFF0F172A)
) {
    ORIGINAL(
        displayName = "Original",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.Transparent,
        overlayAlpha = 0f,
        glowAccent = Color(0xFF00F2FF),
        vignetteAlpha = 0f,
        previewSwatchTop = Color(0xFF94A3B8),
        previewSwatchBottom = Color(0xFF1E293B)
    ),

    // --- Snapchat / K-Beauty Luminous White & Porcelain Skin Filters ---
    SNOW_WHITE(
        displayName = "Snow White",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.16f, 0.02f, 0.02f, 0f, 16f,
            0.02f, 1.18f, 0.03f, 0f, 18f,
            0.03f, 0.04f, 1.24f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.White,
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFF8FAFC),
        vignetteAlpha = 0.06f,
        bloomColor = Color(0xFFF0F9FF),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFFFFFFF),
        previewSwatchBottom = Color(0xFFCBD5E1)
    ),
    FAIR_GLOW(
        displayName = "Fair Glow",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.18f, 0.04f, 0.01f, 0f, 16f,
            0.03f, 1.14f, 0.02f, 0f, 13f,
            0.01f, 0.02f, 1.12f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFF5F2),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFFFE4E6),
        vignetteAlpha = 0.05f,
        bloomColor = Color(0xFFFFF1EB),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFFFF1F2),
        previewSwatchBottom = Color(0xFFFDA4AF)
    ),
    PEARL_MIST(
        displayName = "Pearl Mist",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.09f, 0.04f, 0.04f, 0f, 20f,
            0.03f, 1.10f, 0.04f, 0f, 20f,
            0.04f, 0.05f, 1.15f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF1F5F9),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFE2E8F0),
        vignetteAlpha = 0.08f,
        bloomColor = Color.White,
        bloomAlpha = 0.18f,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF94A3B8)
    ),
    CRYSTAL_WHITE(
        displayName = "Crystal",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.22f, -0.02f, 0.02f, 0f, 10f,
            -0.01f, 1.24f, 0.04f, 0f, 12f,
            0.01f, 0.04f, 1.30f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFE0F2FE),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFF7DD3FC),
        vignetteAlpha = 0.08f,
        bloomColor = Color(0xFFE0F2FE),
        bloomAlpha = 0.13f,
        previewSwatchTop = Color(0xFFF0F9FF),
        previewSwatchBottom = Color(0xFF38BDF8)
    ),
    PARIS_SOFT(
        displayName = "Paris",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.20f, 0.05f, 0.03f, 0f, 22f,
            0.02f, 1.15f, 0.04f, 0f, 18f,
            0.05f, 0.04f, 1.24f, 0f, 28f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFCE7F3),
        overlayAlpha = 0.08f,
        glowAccent = Color(0xFFF9A8D4),
        vignetteAlpha = 0.06f,
        bloomColor = Color(0xFFFFF0F7),
        bloomAlpha = 0.22f,
        previewSwatchTop = Color(0xFFFDF2F8),
        previewSwatchBottom = Color(0xFFF472B6)
    ),
    OSLO_AIRY(
        displayName = "Oslo",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.16f, 0.04f, 0.02f, 0f, 20f,
            0.02f, 1.20f, 0.03f, 0f, 22f,
            0.02f, 0.05f, 1.28f, 0f, 28f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF0FDFA),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF99F6E4),
        vignetteAlpha = 0f,
        bloomColor = Color(0xFFF0FDFA),
        bloomAlpha = 0.18f,
        previewSwatchTop = Color(0xFFF0FDFA),
        previewSwatchBottom = Color(0xFF2DD4BF)
    ),
    SEOUL_GLASS(
        displayName = "Seoul Glass",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.24f, 0.04f, 0.04f, 0f, 24f,
            0.03f, 1.22f, 0.05f, 0f, 24f,
            0.05f, 0.06f, 1.32f, 0f, 32f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF5F3FF),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFD8B4FE),
        vignetteAlpha = 0f,
        bloomColor = Color(0xFFF8FAFC),
        bloomAlpha = 0.25f,
        previewSwatchTop = Color(0xFFFAF5FF),
        previewSwatchBottom = Color(0xFFC084FC)
    ),
    MILK_TEA(
        displayName = "Milk Tea",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.14f, 0.07f, 0.02f, 0f, 20f,
            0.04f, 1.09f, 0.02f, 0f, 16f,
            0.02f, 0.04f, 0.98f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFEF3C7),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFDE68A),
        vignetteAlpha = 0.08f,
        bloomColor = Color(0xFFFFFBEB),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFFFFBEB),
        previewSwatchBottom = Color(0xFFD97706)
    ),

    // --- Studio & Editorial Filters ---
    NEON_CYBER(
        displayName = "Neon Cyber",
        category = FilterCategory.STUDIO,
        matrixValues = floatArrayOf(
            1.18f, -0.06f, 0.14f, 0f, -6f,
            -0.04f, 1.12f, 0.18f, 0f, 6f,
            0.14f, 0.10f, 1.34f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF00F5FF),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFF00F5FF),
        vignetteAlpha = 0.22f,
        leakColor = Color(0xFFFF007F),
        leakAlpha = 0.14f,
        previewSwatchTop = Color(0xFF00F2FF),
        previewSwatchBottom = Color(0xFFFF2B9B)
    ),
    GOLDEN_HOUR(
        displayName = "Golden Hour",
        category = FilterCategory.STUDIO,
        matrixValues = floatArrayOf(
            1.24f, 0.10f, 0f, 0f, 16f,
            0.05f, 1.10f, 0f, 0f, 10f,
            0f, 0f, 0.80f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF7A18),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFFB74D),
        vignetteAlpha = 0.14f,
        leakColor = Color(0xFFFFB347),
        leakAlpha = 0.16f,
        previewSwatchTop = Color(0xFFFDE047),
        previewSwatchBottom = Color(0xFFEA580C)
    ),
    VIVID_POP(
        displayName = "Vivid Pop",
        category = FilterCategory.STUDIO,
        matrixValues = floatArrayOf(
            1.30f, -0.10f, -0.06f, 0f, -2f,
            -0.08f, 1.28f, -0.06f, 0f, -2f,
            -0.06f, -0.08f, 1.34f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF007F),
        overlayAlpha = 0.03f,
        glowAccent = Color(0xFFFF2E93),
        vignetteAlpha = 0.12f,
        previewSwatchTop = Color(0xFFFF4D8D),
        previewSwatchBottom = Color(0xFF6366F1)
    ),
    DREAMY_GLOW(
        displayName = "Dreamy Glow",
        category = FilterCategory.MOOD,
        matrixValues = floatArrayOf(
            1.08f, 0.06f, 0.08f, 0f, 18f,
            0.04f, 1.06f, 0.08f, 0f, 14f,
            0.08f, 0.06f, 1.18f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFA855F7),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFC084FC),
        vignetteAlpha = 0.12f,
        leakColor = Color(0xFF818CF8),
        leakAlpha = 0.14f,
        bloomColor = Color(0xFFF3E8FF),
        bloomAlpha = 0.16f,
        previewSwatchTop = Color(0xFFE9D5FF),
        previewSwatchBottom = Color(0xFF7C3AED)
    ),
    COOL_AQUA(
        displayName = "Cool Aqua",
        category = FilterCategory.MOOD,
        matrixValues = floatArrayOf(
            0.90f, 0.02f, 0.10f, 0f, 2f,
            0.04f, 1.16f, 0.12f, 0f, 10f,
            0.06f, 0.14f, 1.28f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF00F5FF),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFF38BDF8),
        vignetteAlpha = 0.12f,
        previewSwatchTop = Color(0xFFBAE6FD),
        previewSwatchBottom = Color(0xFF0284C7)
    ),
    SUNSET_ROSE(
        displayName = "Sunset Rose",
        category = FilterCategory.MOOD,
        matrixValues = floatArrayOf(
            1.26f, 0.04f, 0.10f, 0f, 14f,
            0.02f, 0.98f, 0.06f, 0f, 6f,
            0.08f, 0.04f, 1.18f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF007F),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFF5E9C),
        vignetteAlpha = 0.16f,
        leakColor = Color(0xFFFF6B00),
        leakAlpha = 0.12f,
        previewSwatchTop = Color(0xFFFDA4AF),
        previewSwatchBottom = Color(0xFF9D174D)
    ),
    VINTAGE_FILM(
        displayName = "Vintage Film",
        category = FilterCategory.MOOD,
        matrixValues = floatArrayOf(
            1.02f, 0.14f, 0.04f, 0f, 12f,
            0.06f, 0.96f, 0.04f, 0f, 8f,
            0.02f, 0.08f, 0.76f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF59E0B),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFCD34D),
        vignetteAlpha = 0.24f,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFF78350F)
    ),
    NOIR_BW(
        displayName = "Noir B&W",
        category = FilterCategory.STUDIO,
        matrixValues = floatArrayOf(
            0.34f, 0.62f, 0.16f, 0f, -8f,
            0.34f, 0.62f, 0.16f, 0f, -8f,
            0.34f, 0.62f, 0.16f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color.Transparent,
        overlayAlpha = 0f,
        glowAccent = Color(0xFFE2E8F0),
        vignetteAlpha = 0.26f,
        previewSwatchTop = Color(0xFFE2E8F0),
        previewSwatchBottom = Color(0xFF090D16)
    ),

    // --- Additional Luminous White & Beauty ---
    PORCELAIN(
        displayName = "Porcelain",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.21f, 0.03f, 0.04f, 0f, 22f,
            0.03f, 1.20f, 0.05f, 0f, 20f,
            0.04f, 0.05f, 1.26f, 0f, 26f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFFF8FA),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFDE8F3),
        vignetteAlpha = 0.04f,
        bloomColor = Color.White,
        bloomAlpha = 0.22f,
        previewSwatchTop = Color(0xFFFFFFFF),
        previewSwatchBottom = Color(0xFFF9A8D4)
    ),
    CLOUD_GLOW(
        displayName = "Cloud Glow",
        category = FilterCategory.BEAUTY,
        matrixValues = floatArrayOf(
            1.15f, 0.04f, 0.05f, 0f, 24f,
            0.04f, 1.18f, 0.05f, 0f, 24f,
            0.06f, 0.06f, 1.26f, 0f, 30f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFEFF6FF),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFBAE6FD),
        bloomColor = Color(0xFFF0F9FF),
        bloomAlpha = 0.24f,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF93C5FD)
    ),

    // --- Cyber Neon & Futuristic ---
    CYBER_PUNK(
        displayName = "Cyber Punk",
        category = FilterCategory.CYBER_NEON,
        matrixValues = floatArrayOf(
            1.28f, -0.10f, 0.20f, 0f, -6f,
            -0.06f, 1.04f, 0.22f, 0f, 4f,
            0.22f, 0.12f, 1.38f, 0f, 16f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFF0080),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF00F0FF),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFF00F0FF),
        leakAlpha = 0.18f,
        previewSwatchTop = Color(0xFF00F0FF),
        previewSwatchBottom = Color(0xFFFF007F)
    ),
    SYNTHWAVE(
        displayName = "Synthwave",
        category = FilterCategory.CYBER_NEON,
        matrixValues = floatArrayOf(
            1.24f, 0.02f, 0.22f, 0f, 8f,
            -0.04f, 0.96f, 0.18f, 0f, -4f,
            0.24f, 0.08f, 1.34f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFA855F7),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFD946EF),
        vignetteAlpha = 0.20f,
        leakColor = Color(0xFFFB7185),
        leakAlpha = 0.16f,
        previewSwatchTop = Color(0xFFEC4899),
        previewSwatchBottom = Color(0xFF4C1D95)
    ),
    TOXIC_MINT(
        displayName = "Toxic Mint",
        category = FilterCategory.CYBER_NEON,
        matrixValues = floatArrayOf(
            0.86f, 0.04f, 0.06f, 0f, -4f,
            0.08f, 1.28f, 0.12f, 0f, 12f,
            0.04f, 0.14f, 1.18f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF10B981),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFF34D399),
        vignetteAlpha = 0.20f,
        leakColor = Color(0xFF00F2FF),
        leakAlpha = 0.12f,
        previewSwatchTop = Color(0xFF6EE7B7),
        previewSwatchBottom = Color(0xFF064E3B)
    ),
    ULTRA_VIOLET(
        displayName = "Ultra Violet",
        category = FilterCategory.CYBER_NEON,
        matrixValues = floatArrayOf(
            1.14f, 0.04f, 0.26f, 0f, 4f,
            -0.02f, 0.96f, 0.16f, 0f, 2f,
            0.22f, 0.12f, 1.42f, 0f, 22f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF7C3AED),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFFA78BFA),
        vignetteAlpha = 0.22f,
        bloomColor = Color(0xFFDDD6FE),
        bloomAlpha = 0.14f,
        previewSwatchTop = Color(0xFFC4B5FD),
        previewSwatchBottom = Color(0xFF3B0764)
    ),
    HOLO_PRISM(
        displayName = "Holo Prism",
        category = FilterCategory.CYBER_NEON,
        matrixValues = floatArrayOf(
            1.16f, 0.08f, 0.14f, 0f, 12f,
            0.06f, 1.18f, 0.16f, 0f, 14f,
            0.14f, 0.12f, 1.32f, 0f, 20f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF38BDF8),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFF67E8F9),
        vignetteAlpha = 0.10f,
        leakColor = Color(0xFFF472B6),
        leakAlpha = 0.16f,
        bloomColor = Color(0xFFE0F2FE),
        bloomAlpha = 0.15f,
        previewSwatchTop = Color(0xFF67E8F9),
        previewSwatchBottom = Color(0xFFA855F7)
    ),

    // --- Cinema Looks ---
    TEAL_ORANGE(
        displayName = "Teal & Orange",
        category = FilterCategory.CINEMA,
        matrixValues = floatArrayOf(
            1.28f, 0.06f, -0.06f, 0f, 8f,
            0.02f, 1.08f, 0.06f, 0f, 2f,
            -0.08f, 0.14f, 1.24f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF0EA5E9),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFFF97316),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFFFB923C),
        leakAlpha = 0.12f,
        previewSwatchTop = Color(0xFFFB923C),
        previewSwatchBottom = Color(0xFF0F766E)
    ),
    MIDNIGHT_BLUE(
        displayName = "Midnight Blue",
        category = FilterCategory.CINEMA,
        matrixValues = floatArrayOf(
            0.88f, 0.02f, 0.10f, 0f, -6f,
            0.02f, 0.98f, 0.14f, 0f, 0f,
            0.08f, 0.16f, 1.32f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF1D4ED8),
        overlayAlpha = 0.07f,
        glowAccent = Color(0xFF60A5FA),
        vignetteAlpha = 0.28f,
        previewSwatchTop = Color(0xFF60A5FA),
        previewSwatchBottom = Color(0xFF0B132B)
    ),
    BLOCKBUSTER(
        displayName = "Blockbuster",
        category = FilterCategory.CINEMA,
        matrixValues = floatArrayOf(
            1.24f, -0.04f, -0.04f, 0f, -4f,
            -0.02f, 1.18f, 0.02f, 0f, -2f,
            -0.04f, 0.06f, 1.26f, 0f, 4f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF0284C7),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFF38BDF8),
        vignetteAlpha = 0.28f,
        previewSwatchTop = Color(0xFFBAE6FD),
        previewSwatchBottom = Color(0xFF111827)
    ),
    WARM_AMBER(
        displayName = "Warm Amber",
        category = FilterCategory.CINEMA,
        matrixValues = floatArrayOf(
            1.26f, 0.08f, 0.02f, 0f, 12f,
            0.04f, 1.10f, 0.02f, 0f, 6f,
            0f, 0.02f, 0.84f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFF59E0B),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFBBF24),
        vignetteAlpha = 0.20f,
        leakColor = Color(0xFFF59E0B),
        leakAlpha = 0.14f,
        previewSwatchTop = Color(0xFFFCD34D),
        previewSwatchBottom = Color(0xFF92400E)
    ),
    VELVET_DARK(
        displayName = "Velvet Dark",
        category = FilterCategory.CINEMA,
        matrixValues = floatArrayOf(
            1.14f, -0.04f, 0.04f, 0f, -12f,
            -0.04f, 1.06f, 0.04f, 0f, -12f,
            0.04f, 0.04f, 1.20f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF881337),
        overlayAlpha = 0.06f,
        glowAccent = Color(0xFFFB7185),
        vignetteAlpha = 0.34f,
        previewSwatchTop = Color(0xFFF43F5E),
        previewSwatchBottom = Color(0xFF09050F)
    ),

    // --- Studio & Editorial Extra ---
    CHROME_LUX(
        displayName = "Chrome Lux",
        category = FilterCategory.STUDIO,
        matrixValues = floatArrayOf(
            1.18f, 0.06f, 0.06f, 0f, 4f,
            0.06f, 1.18f, 0.06f, 0f, 4f,
            0.06f, 0.08f, 1.24f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFE2E8F0),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFFF1F5F9),
        vignetteAlpha = 0.16f,
        previewSwatchTop = Color(0xFFF8FAFC),
        previewSwatchBottom = Color(0xFF334155)
    ),
    EMERALD_MIST(
        displayName = "Emerald Mist",
        category = FilterCategory.MOOD,
        matrixValues = floatArrayOf(
            0.94f, 0.06f, 0.04f, 0f, 4f,
            0.04f, 1.18f, 0.08f, 0f, 10f,
            0.04f, 0.10f, 1.10f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF059669),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFF34D399),
        vignetteAlpha = 0.16f,
        bloomColor = Color(0xFFD1FAE5),
        bloomAlpha = 0.12f,
        previewSwatchTop = Color(0xFFA7F3D0),
        previewSwatchBottom = Color(0xFF065F46)
    ),

    // --- Retro & Analog Film ---
    POLAROID_77(
        displayName = "Polaroid 77",
        category = FilterCategory.RETRO,
        matrixValues = floatArrayOf(
            1.10f, 0.08f, 0.02f, 0f, 14f,
            0.04f, 1.06f, 0.06f, 0f, 10f,
            0.02f, 0.08f, 0.90f, 0f, 12f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFEF08A),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFFDE047),
        vignetteAlpha = 0.22f,
        bloomColor = Color(0xFFFFFBEB),
        bloomAlpha = 0.14f,
        previewSwatchTop = Color(0xFFFEF08A),
        previewSwatchBottom = Color(0xFF713F12)
    ),
    KODAK_GOLD(
        displayName = "Kodak Gold",
        category = FilterCategory.RETRO,
        matrixValues = floatArrayOf(
            1.22f, 0.10f, 0.02f, 0f, 10f,
            0.06f, 1.12f, 0.02f, 0f, 6f,
            0f, 0.04f, 0.82f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFFBBF24),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFF59E0B),
        vignetteAlpha = 0.20f,
        leakColor = Color(0xFFFB923C),
        leakAlpha = 0.14f,
        previewSwatchTop = Color(0xFFFDE047),
        previewSwatchBottom = Color(0xFFB45309)
    ),
    SEPIA_WASH(
        displayName = "Sepia Wash",
        category = FilterCategory.RETRO,
        matrixValues = floatArrayOf(
            0.44f, 0.72f, 0.18f, 0f, 10f,
            0.36f, 0.64f, 0.15f, 0f, 4f,
            0.26f, 0.50f, 0.12f, 0f, -6f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFFD97706),
        overlayAlpha = 0.05f,
        glowAccent = Color(0xFFFCD34D),
        vignetteAlpha = 0.28f,
        previewSwatchTop = Color(0xFFFDE68A),
        previewSwatchBottom = Color(0xFF451A03)
    ),
    DISPOSABLE(
        displayName = "Disposable",
        category = FilterCategory.RETRO,
        matrixValues = floatArrayOf(
            1.14f, 0.04f, 0.04f, 0f, 8f,
            0.04f, 1.16f, 0.04f, 0f, 10f,
            0.02f, 0.08f, 0.94f, 0f, 14f,
            0f, 0f, 0f, 1f, 0f
        ),
        overlayTint = Color(0xFF4ADE80),
        overlayAlpha = 0.04f,
        glowAccent = Color(0xFF86EFAC),
        vignetteAlpha = 0.24f,
        leakColor = Color(0xFFF97316),
        leakAlpha = 0.16f,
        previewSwatchTop = Color(0xFF86EFAC),
        previewSwatchBottom = Color(0xFF14532D)
    );

    fun scaledMatrixValues(intensity: Float = 1f): FloatArray {
        val alpha = intensity.coerceIn(0f, 1f)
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

    fun toComposeColorFilter(intensity: Float = 1f): ColorFilter? {
        if (this == ORIGINAL || intensity <= 0.01f) return null
        return ColorFilter.colorMatrix(ComposeColorMatrix(scaledMatrixValues(intensity)))
    }

    companion object {
        fun fromName(raw: String?): CameraFilterPreset =
            entries.firstOrNull {
                it.displayName.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            } ?: ORIGINAL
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
    if (scaledBitmap !== output) {
        scaledBitmap.recycle()
    }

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
        canvas.drawRect(0f, 0f, targetW.toFloat(), targetH.toFloat(), tintPaint)
    }

    // Soft radiant porcelain bloom sheen for white/beauty Snapchat filters
    if (preset.bloomAlpha > 0f && preset.bloomColor != Color.Transparent) {
        val cx = targetW / 2f
        val cy = targetH * 0.42f
        val radius = maxOf(targetW, targetH) * 0.72f
        val c = preset.bloomColor
        val centerAlpha = (preset.bloomAlpha * alphaScale * 255).toInt().coerceIn(0, 130)
        val bloomPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                cy,
                radius,
                intArrayOf(
                    android.graphics.Color.argb(
                        centerAlpha,
                        (c.red * 255).toInt(),
                        (c.green * 255).toInt(),
                        (c.blue * 255).toInt()
                    ),
                    android.graphics.Color.TRANSPARENT
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, targetW.toFloat(), targetH.toFloat(), bloomPaint)
    }

    if (preset.vignetteAlpha > 0f) {
        val cx = targetW / 2f
        val cy = targetH / 2f
        val radius = maxOf(targetW, targetH) * 0.75f
        val edgeAlpha = (preset.vignetteAlpha * alphaScale * 255).toInt().coerceIn(0, 180)
        val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                cy,
                radius,
                intArrayOf(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb(edgeAlpha, 0, 0, 0)
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, targetW.toFloat(), targetH.toFloat(), vignettePaint)
    }

    val outFile = File(context.cacheDir, "xflox_filtered_${System.currentTimeMillis()}.jpg")
    FileOutputStream(outFile).use { stream ->
        output.compress(Bitmap.CompressFormat.JPEG, 92, stream)
    }
    output.recycle()
    Uri.fromFile(outFile)
}

private fun loadOrientedBitmap(context: Context, uri: Uri): Bitmap? {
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
