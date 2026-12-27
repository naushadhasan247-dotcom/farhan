package com.arshfaris.xflox.model

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import kotlin.math.abs

/**
 * Snapseed-inspired non-destructive Pro Tune parameters that apply live to both
 * Camera/Review previews (Photos & Videos) and are permanently baked on export.
 *
 * Each value ranges smoothly from `-1f..1f` (`0f` = untouched neutral).
 */
data class SnapseedAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val structure: Float = 0f,
    val warmth: Float = 0f,
    val vignette: Float = 0f
) {
    val isDefault: Boolean
        get() = abs(brightness) < 0.01f &&
            abs(contrast) < 0.01f &&
            abs(saturation) < 0.01f &&
            abs(structure) < 0.01f &&
            abs(warmth) < 0.01f &&
            abs(vignette) < 0.01f

    val hasColorMatrixAdjustments: Boolean
        get() = abs(brightness) >= 0.01f ||
            abs(contrast) >= 0.01f ||
            abs(saturation) >= 0.01f ||
            abs(warmth) >= 0.01f

    /**
     * Pure-Kotlin 4x5 Android ColorMatrix (JVM unit-test safe, no native android.graphics dependency).
     */
    fun toColorMatrixValues(): FloatArray {
        val sat = (1f + saturation.coerceIn(-1f, 1f)).coerceIn(0f, 2f)
        val invSat = 1f - sat
        val rW = 0.213f * invSat
        val gW = 0.715f * invSat
        val bW = 0.072f * invSat

        val satMat = floatArrayOf(
            rW + sat, gW, bW, 0f, 0f,
            rW, gW + sat, bW, 0f, 0f,
            rW, gW, bW + sat, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        val c = (1f + contrast.coerceIn(-1f, 1f) * 0.65f).coerceIn(0.25f, 1.85f)
        val shift = 128f * (1f - c) + brightness.coerceIn(-1f, 1f) * 58f
        val warm = warmth.coerceIn(-1f, 1f)
        val rGain = (1f + warm * 0.18f).coerceIn(0.75f, 1.25f)
        val gGain = (1f + warm * 0.03f).coerceIn(0.90f, 1.08f)
        val bGain = (1f - warm * 0.18f).coerceIn(0.75f, 1.25f)

        val bcWarmMat = floatArrayOf(
            c * rGain, 0f, 0f, 0f, shift * rGain + warm * 10f,
            0f, c * gGain, 0f, 0f, shift * gGain,
            0f, 0f, c * bGain, 0f, shift * bGain - warm * 10f,
            0f, 0f, 0f, 1f, 0f
        )

        return multiplyColorMatrices(bcWarmMat, satMat)
    }

    fun combineWithPreset(
        preset: CameraFilterPreset,
        presetIntensity: Float
    ): FloatArray {
        val alphaScale = presetIntensity.coerceIn(0f, 1f)
        val presetMat = if (preset == CameraFilterPreset.ORIGINAL || alphaScale <= 0.01f) {
            identityMatrix()
        } else {
            preset.scaledMatrixValues(alphaScale)
        }
        if (!hasColorMatrixAdjustments) return presetMat
        return multiplyColorMatrices(toColorMatrixValues(), presetMat)
    }

    fun toOpenGl4x4Matrix(
        preset: CameraFilterPreset,
        presetIntensity: Float
    ): FloatArray {
        val m = combineWithPreset(preset, presetIntensity)
        return floatArrayOf(
            m[0], m[5], m[10], 0f,
            m[1], m[6], m[11], 0f,
            m[2], m[7], m[12], 0f,
            m[4] / 255f, m[9] / 255f, m[14] / 255f, 1f
        )
    }

    fun toComposeColorFilter(
        preset: CameraFilterPreset,
        presetIntensity: Float
    ): ColorFilter? {
        val hasPreset = preset != CameraFilterPreset.ORIGINAL && presetIntensity > 0.01f
        if (!hasPreset && !hasColorMatrixAdjustments) return null
        return ColorFilter.colorMatrix(ComposeColorMatrix(combineWithPreset(preset, presetIntensity)))
    }

    companion object {
        fun identityMatrix(): FloatArray = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        /**
         * Multiplies two 4x5 color matrices (`left * right`).
         */
        fun multiplyColorMatrices(left: FloatArray, right: FloatArray): FloatArray {
            val out = FloatArray(20)
            for (row in 0 until 4) {
                val rOff = row * 5
                for (col in 0 until 4) {
                    out[rOff + col] =
                        left[rOff + 0] * right[0 + col] +
                        left[rOff + 1] * right[5 + col] +
                        left[rOff + 2] * right[10 + col] +
                        left[rOff + 3] * right[15 + col]
                }
                out[rOff + 4] =
                    left[rOff + 0] * right[4] +
                    left[rOff + 1] * right[9] +
                    left[rOff + 2] * right[14] +
                    left[rOff + 3] * right[19] +
                    left[rOff + 4]
            }
            return out
        }

        /**
         * High-pass Snapseed Structure / micro-contrast pass for JPEG photo baking.
         */
        fun applyStructureToBitmap(source: Bitmap, structure: Float): Bitmap {
            val strength = structure.coerceIn(-1f, 1f)
            if (abs(strength) < 0.03f) return source

            val w = source.width
            val h = source.height
            val smallW = (w / 6).coerceAtLeast(16)
            val smallH = (h / 6).coerceAtLeast(16)
            val small = Bitmap.createScaledBitmap(source, smallW, smallH, true)
            val blurred = Bitmap.createScaledBitmap(small, w, h, true)
            if (small !== blurred) small.recycle()

            val srcPixels = IntArray(w * h)
            val blurPixels = IntArray(w * h)
            source.getPixels(srcPixels, 0, w, 0, 0, w, h)
            blurred.getPixels(blurPixels, 0, w, 0, 0, w, h)
            blurred.recycle()

            val detailGain = strength * 0.85f
            for (i in srcPixels.indices) {
                val s = srcPixels[i]
                val b = blurPixels[i]
                val sr = (s ushr 16) and 0xFF
                val sg = (s ushr 8) and 0xFF
                val sb = s and 0xFF

                val br = (b ushr 16) and 0xFF
                val bg = (b ushr 8) and 0xFF
                val bb = b and 0xFF

                val nr = (sr + (sr - br) * detailGain).toInt().coerceIn(0, 255)
                val ng = (sg + (sg - bg) * detailGain).toInt().coerceIn(0, 255)
                val nb = (sb + (sb - bb) * detailGain).toInt().coerceIn(0, 255)
                srcPixels[i] = (s and -0x1000000) or (nr shl 16) or (ng shl 8) or nb
            }
            return Bitmap.createBitmap(srcPixels, w, h, Bitmap.Config.ARGB_8888)
        }

        fun drawVignetteAndStructureOverlay(
            canvas: Canvas,
            width: Int,
            height: Int,
            adjustments: SnapseedAdjustments
        ) {
            val v = adjustments.vignette.coerceIn(-1f, 1f)
            if (abs(v) < 0.02f) return
            val wf = width.toFloat()
            val hf = height.toFloat()
            val edgeAlpha = (abs(v) * 195f).toInt().coerceIn(0, 215)
            val edgeColor = if (v >= 0f) {
                Color.argb(edgeAlpha, 0, 0, 0)
            } else {
                Color.argb((edgeAlpha * 0.65f).toInt(), 255, 250, 238)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    wf * 0.5f,
                    hf * 0.5f,
                    maxOf(wf, hf) * 0.72f,
                    intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, edgeColor),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, wf, hf, paint)
        }
    }
}
