package com.arshfaris.xflox.camera

import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Modular ML Kit face-tracked AR accessories rendered identically on:
 * 1) Live CameraX preview
 * 2) Captured JPEG photos
 * 3) Recorded Media3 MP4 videos
 *
 * Includes Sunglasses, Cute Cat Ears & Nose, Neon Crown, Party Glasses, and Masquerade Mask.
 * All accessories follow head tilt (`rollDeg`), yaw perspective, and facial expressions (`smilingProb`, `mouthOpenRatio`).
 */
internal object ArFaceAccessoriesRenderer {

    private fun mapNormPoint(
        norm: PointF,
        frameW: Int,
        frameH: Int,
        canvasW: Float,
        canvasH: Float,
        cropMatch: Boolean
    ): PointF {
        if (!cropMatch || frameW <= 0 || frameH <= 0) {
            return PointF(norm.x * canvasW, norm.y * canvasH)
        }
        val fw = frameW.toFloat()
        val fh = frameH.toFloat()
        val frameAspect = fw / fh
        val viewAspect = canvasW / canvasH.coerceAtLeast(1f)
        val scale: Float
        val offsetX: Float
        val offsetY: Float
        if (frameAspect > viewAspect) {
            scale = canvasH / fh
            offsetX = (canvasW - fw * scale) * 0.5f
            offsetY = 0f
        } else {
            scale = canvasW / fw
            offsetX = 0f
            offsetY = (canvasH - fh * scale) * 0.5f
        }
        return PointF(offsetX + norm.x * fw * scale, offsetY + norm.y * fh * scale)
    }

    private fun eyeSpan(le: PointF, re: PointF): Float =
        hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)

    // -------------------------------------------------------------------------
    // 1. SLEEK MIRRORED AVIATOR SUNGLASSES
    // -------------------------------------------------------------------------
    fun drawAviatorShadesFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val midX = (le.x + re.x) * 0.5f
        val midY = (le.y + re.y) * 0.5f

        canvas.save()
        canvas.translate(midX, midY)
        canvas.rotate(face.rollDeg)

        val frameGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3.5f, span * 0.055f)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                -span, -span * 0.2f, span, span * 0.4f,
                intArrayOf(Color.rgb(255, 224, 130), Color.rgb(198, 146, 56), Color.rgb(255, 236, 179)),
                null, Shader.TileMode.CLAMP
            )
        }
        val lensW = span * 0.78f
        val lensH = span * 0.62f
        val offset = span * 0.50f
        val sweep = sin(animPhase * 2f * PI.toFloat()) * lensW * 0.35f

        // Brow bar + nose bridge
        canvas.drawLine(-offset * 0.6f, -lensH * 0.42f, offset * 0.6f, -lensH * 0.42f, frameGold)
        val bridgePath = Path().apply {
            moveTo(-span * 0.14f, -lensH * 0.14f)
            quadTo(0f, -lensH * 0.34f, span * 0.14f, -lensH * 0.14f)
        }
        canvas.drawPath(bridgePath, frameGold)

        // Left & right teardrop mirrored lenses
        for (side in listOf(-1f, 1f)) {
            val cx = side * offset
            val path = Path().apply {
                moveTo(cx - lensW * 0.48f, -lensH * 0.32f)
                quadTo(cx, -lensH * 0.46f, cx + lensW * 0.48f, -lensH * 0.30f)
                cubicTo(
                    cx + lensW * 0.56f, lensH * 0.25f,
                    cx + lensW * 0.22f, lensH * 0.58f,
                    cx - lensW * 0.04f, lensH * 0.54f
                )
                cubicTo(
                    cx - lensW * 0.44f, lensH * 0.48f,
                    cx - lensW * 0.56f, lensH * 0.08f,
                    cx - lensW * 0.48f, -lensH * 0.32f
                )
                close()
            }
            val lensFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cx - lensW * 0.5f, -lensH * 0.45f,
                    cx + lensW * 0.5f, lensH * 0.55f,
                    intArrayOf(
                        Color.argb(238, 12, 22, 42),
                        Color.argb(228, 14, 116, 144),
                        Color.argb(235, 30, 58, 138)
                    ),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(path, lensFill)

            // Animated sky reflection glare stripe
            canvas.save()
            canvas.clipPath(path)
            val glarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    cx + sweep - lensW * 0.24f, -lensH * 0.5f,
                    cx + sweep + lensW * 0.16f, lensH * 0.5f,
                    intArrayOf(Color.TRANSPARENT, Color.argb(120, 224, 242, 254), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(cx - lensW, -lensH, cx + lensW, lensH, glarePaint)
            canvas.restore()

            canvas.drawPath(path, frameGold)
        }

        // Temple arms
        canvas.drawLine(-offset - lensW * 0.46f, -lensH * 0.26f, -span * 1.15f, -lensH * 0.28f, frameGold)
        canvas.drawLine(offset + lensW * 0.46f, -lensH * 0.26f, span * 1.15f, -lensH * 0.28f, frameGold)

        // Subtle animated sparkle glint on upper-right frame corner
        val glintPulse = 0.55f + 0.45f * sin(animPhase * 2f * PI.toFloat())
        drawStar(canvas, offset + lensW * 0.42f, -lensH * 0.34f, maxOf(7f, span * 0.14f * glintPulse), Color.rgb(255, 248, 200))

        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 2. CUTE CAT EARS, PINK NOSE & TWITCHING WHISKERS
    // -------------------------------------------------------------------------
    fun drawCuteCatFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPoint(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lt = mapNormPoint(face.leftTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rt = mapNormPoint(face.rightTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lc = mapNormPoint(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPoint(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val smileBoost = face.smilingProb * 0.14f
        val twitch = sin(animPhase * 4f * PI.toFloat()) * (3.5f + face.smilingProb * 5f)

        // Rosy blush intensifies with smiles
        for (cheek in listOf(lc, rc)) {
            val blush = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cheek.x, cheek.y, span * (0.28f + smileBoost),
                    intArrayOf(
                        Color.argb((72 + face.smilingProb * 80).toInt().coerceIn(0, 165), 255, 118, 168),
                        Color.TRANSPARENT
                    ),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cheek.x, cheek.y, span * (0.28f + smileBoost), blush)
        }

        // Pointed plush cat ears on temples
        val earW = span * 0.56f
        val earH = span * 0.78f
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -earH, 0f, 0f, Color.rgb(42, 34, 52), Color.rgb(18, 16, 26), Shader.TileMode.CLAMP)
        }
        val earRim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2.5f, span * 0.032f)
            color = Color.rgb(244, 114, 182)
            strokeJoin = Paint.Join.ROUND
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -earH * 0.8f, 0f, -earH * 0.1f, Color.rgb(255, 172, 208), Color.rgb(236, 72, 153), Shader.TileMode.CLAMP)
        }

        for ((anchor, side) in listOf(lt to -1f, rt to 1f)) {
            canvas.save()
            canvas.translate(anchor.x + side * span * 0.04f, anchor.y + span * 0.08f)
            canvas.rotate(face.rollDeg + side * (16f + twitch * 0.45f))
            val outer = Path().apply {
                moveTo(-earW * 0.52f, earH * 0.08f)
                quadTo(-earW * 0.36f, -earH * 0.56f, side * earW * 0.08f, -earH * 0.96f)
                quadTo(earW * 0.42f, -earH * 0.48f, earW * 0.52f, earH * 0.08f)
                close()
            }
            val inner = Path().apply {
                moveTo(-earW * 0.28f, -earH * 0.02f)
                quadTo(-earW * 0.16f, -earH * 0.42f, side * earW * 0.06f, -earH * 0.68f)
                quadTo(earW * 0.24f, -earH * 0.40f, earW * 0.28f, -earH * 0.02f)
                close()
            }
            canvas.drawPath(outer, outerPaint)
            canvas.drawPath(inner, innerPaint)
            canvas.drawPath(outer, earRim)
            canvas.restore()
        }

        // Cute pink heart-shaped nose + twitching whiskers
        canvas.save()
        canvas.translate(nose.x, nose.y)
        canvas.rotate(face.rollDeg)
        val nw = span * 0.28f
        val nh = span * 0.22f
        val nosePath = Path().apply {
            moveTo(0f, nh * 0.52f)
            cubicTo(-nw * 0.6f, nh * 0.15f, -nw * 0.58f, -nh * 0.55f, 0f, -nh * 0.22f)
            cubicTo(nw * 0.58f, -nh * 0.55f, nw * 0.6f, nh * 0.15f, 0f, nh * 0.52f)
            close()
        }
        val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 130, 178)
        }
        canvas.drawPath(nosePath, nosePaint)
        canvas.drawCircle(-nw * 0.16f, -nh * 0.16f, maxOf(2f, nw * 0.12f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 255, 255, 255) })

        val whiskerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, span * 0.026f)
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(230, 255, 255, 255)
        }
        val wAngles = listOf(-0.22f, 0.0f, 0.24f)
        for (side in listOf(-1f, 1f)) {
            for ((idx, ang) in wAngles.withIndex()) {
                val len = span * (if (idx == 1) 0.72f else 0.60f)
                val sx = side * span * 0.22f
                val sy = nh * 0.2f + (idx - 1) * span * 0.08f
                val wy = sy + sin(ang + twitch * 0.02f) * len * 0.55f
                canvas.drawLine(sx, sy, sx + side * len, wy, whiskerPaint)
            }
        }
        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 3. ELECTRIC NEON CROWN
    // -------------------------------------------------------------------------
    fun drawNeonCrownFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val forehead = mapNormPoint(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val bob = sin(animPhase * 2f * PI.toFloat()) * span * 0.045f

        canvas.save()
        canvas.translate(forehead.x, forehead.y - span * 0.36f + bob)
        canvas.rotate(face.rollDeg)

        val cw = span * 1.48f
        val ch = span * 0.74f
        val crownPath = Path().apply {
            moveTo(-cw * 0.5f, ch * 0.35f)
            lineTo(-cw * 0.56f, -ch * 0.36f)
            lineTo(-cw * 0.24f, -ch * 0.02f)
            lineTo(0f, -ch * 0.72f)
            lineTo(cw * 0.24f, -ch * 0.02f)
            lineTo(cw * 0.56f, -ch * 0.36f)
            lineTo(cw * 0.5f, ch * 0.35f)
            close()
        }
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(8f, span * 0.10f)
            color = Color.argb(150, 0, 245, 255)
            maskFilter = BlurMaskFilter(maxOf(6f, span * 0.12f), BlurMaskFilter.Blur.NORMAL)
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -cw * 0.5f, -ch * 0.7f, cw * 0.5f, ch * 0.4f,
                intArrayOf(
                    Color.argb(185, 0, 245, 255),
                    Color.argb(175, 168, 85, 247),
                    Color.argb(185, 255, 0, 128)
                ),
                null, Shader.TileMode.CLAMP
            )
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3f, span * 0.042f)
            strokeJoin = Paint.Join.ROUND
            color = Color.WHITE
        }
        canvas.drawPath(crownPath, glowPaint)
        canvas.drawPath(crownPath, fillPaint)
        canvas.drawPath(crownPath, strokePaint)

        // Glowing crown tip orbs
        val tips = listOf(
            PointF(-cw * 0.56f, -ch * 0.36f) to Color.rgb(0, 245, 255),
            PointF(0f, -ch * 0.72f) to Color.rgb(255, 215, 0),
            PointF(cw * 0.56f, -ch * 0.36f) to Color.rgb(255, 0, 128)
        )
        for ((pt, col) in tips) {
            val pulse = 1f + 0.2f * sin(animPhase * 4f * PI.toFloat())
            val r = maxOf(4f, span * 0.068f * pulse)
            canvas.drawCircle(pt.x, pt.y, r * 1.9f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(120, Color.red(col), Color.green(col), Color.blue(col))
                maskFilter = BlurMaskFilter(r, BlurMaskFilter.Blur.NORMAL)
            })
            canvas.drawCircle(pt.x, pt.y, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        }

        // Smile sparkle burst around crown
        if (face.smilingProb > 0.45f) {
            val sr = span * (0.08f + face.smilingProb * 0.08f)
            drawStar(canvas, -cw * 0.38f, -ch * 0.65f, sr, Color.rgb(0, 245, 255))
            drawStar(canvas, cw * 0.42f, -ch * 0.62f, sr * 0.9f, Color.rgb(255, 0, 128))
        }
        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 4. RETRO DISCO PARTY GLASSES (SHUTTER SHADES + CONFETTI)
    // -------------------------------------------------------------------------
    fun drawPartyGlassesFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val midX = (le.x + re.x) * 0.5f
        val midY = (le.y + re.y) * 0.5f

        canvas.save()
        canvas.translate(midX, midY)
        canvas.rotate(face.rollDeg)

        val frameW = span * 1.96f
        val frameH = span * 0.64f
        val rainbow = LinearGradient(
            -frameW * 0.5f, 0f, frameW * 0.5f, 0f,
            intArrayOf(Color.rgb(255, 46, 136), Color.rgb(250, 204, 21), Color.rgb(0, 245, 255), Color.rgb(168, 85, 247)),
            null, Shader.TileMode.CLAMP
        )
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(7f, span * 0.08f)
            color = Color.argb(130, 250, 204, 21)
            maskFilter = BlurMaskFilter(maxOf(4f, span * 0.08f), BlurMaskFilter.Blur.NORMAL)
        }
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(4f, span * 0.055f)
            shader = rainbow
        }
        val fillShutter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(195, 18, 12, 34)
        }
        val slatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = rainbow
            strokeWidth = maxOf(2.8f, span * 0.036f)
            strokeCap = Paint.Cap.ROUND
        }

        for (side in listOf(-1f, 1f)) {
            val rect = RectF(
                side * span * 0.48f - span * 0.42f,
                -frameH * 0.44f,
                side * span * 0.48f + span * 0.42f,
                frameH * 0.44f
            )
            canvas.drawRoundRect(rect, span * 0.2f, span * 0.2f, glow)
            canvas.drawRoundRect(rect, span * 0.2f, span * 0.2f, fillShutter)
            for (s in -2..2) {
                val y = s * (frameH * 0.14f)
                canvas.drawLine(rect.left + span * 0.06f, y, rect.right - span * 0.06f, y, slatPaint)
            }
            canvas.drawRoundRect(rect, span * 0.2f, span * 0.2f, framePaint)
        }
        // Bridge
        canvas.drawLine(-span * 0.08f, -frameH * 0.1f, span * 0.08f, -frameH * 0.1f, framePaint)

        // Orbiting confetti sparkles
        val colors = listOf(Color.rgb(255, 46, 136), Color.rgb(250, 204, 21), Color.rgb(0, 245, 255), Color.rgb(16, 185, 129))
        for (i in 0 until 6) {
            val angle = animPhase * 2f * PI.toFloat() + i * (PI.toFloat() / 3f)
            val rx = cos(angle) * span * 1.15f
            val ry = sin(angle) * span * 0.48f - span * 0.22f
            drawStar(canvas, rx, ry, maxOf(6f, span * 0.09f), colors[i % colors.size])
        }

        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 5. FUN CYBER MASQUERADE FACE MASK (EXPRESSIVE)
    // -------------------------------------------------------------------------
    fun drawNeonFaceMaskFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPoint(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val midX = (le.x + re.x) * 0.5f
        val midY = (le.y + re.y) * 0.5f

        canvas.save()
        canvas.translate(midX, midY + span * 0.02f)
        canvas.rotate(face.rollDeg)

        val mw = span * 1.98f
        val mh = span * 0.92f
        val maskPath = Path().apply {
            moveTo(0f, -mh * 0.24f)
            cubicTo(mw * 0.24f, -mh * 0.62f, mw * 0.54f, -mh * 0.50f, mw * 0.54f, -mh * 0.06f)
            cubicTo(mw * 0.46f, mh * 0.46f, mw * 0.20f, mh * 0.36f, 0f, mh * 0.16f)
            cubicTo(-mw * 0.20f, mh * 0.36f, -mw * 0.46f, mh * 0.46f, -mw * 0.54f, -mh * 0.06f)
            cubicTo(-mw * 0.54f, -mh * 0.50f, -mw * 0.24f, -mh * 0.62f, 0f, -mh * 0.24f)
            close()
        }
        val maskFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                -mw * 0.5f, -mh * 0.5f, mw * 0.5f, mh * 0.5f,
                intArrayOf(
                    Color.argb(215, 76, 29, 149),
                    Color.argb(215, 190, 24, 93),
                    Color.argb(215, 14, 116, 144)
                ),
                null, Shader.TileMode.CLAMP
            )
        }
        val maskBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3f, span * 0.042f)
            color = Color.rgb(253, 224, 71)
        }

        // Subtract eye holes cleanly with EVEN_ODD path fill
        maskPath.fillType = Path.FillType.EVEN_ODD
        for (side in listOf(-1f, 1f)) {
            val ex = side * span * 0.48f
            val erW = span * 0.28f
            val erH = span * (0.14f + 0.06f * face.eyesOpenProb)
            maskPath.addOval(RectF(ex - erW, -erH, ex + erW, erH), Path.Direction.CW)
        }
        canvas.drawPath(maskPath, maskFill)
        canvas.drawPath(maskPath, maskBorder)

        // Forehead diamond gem pulsing with expression
        val gemScale = 1f + face.smilingProb * 0.35f + 0.12f * sin(animPhase * 4f * PI.toFloat())
        val gr = span * 0.14f * gemScale
        val gemPath = Path().apply {
            moveTo(0f, -mh * 0.18f - gr)
            lineTo(gr * 0.72f, -mh * 0.18f)
            lineTo(0f, -mh * 0.18f + gr)
            lineTo(-gr * 0.72f, -mh * 0.18f)
            close()
        }
        canvas.drawPath(gemPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(0, 245, 255) })
        canvas.drawPath(gemPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.WHITE
        })

        // Cheek shimmer swirls when smiling
        val shimmerAlpha = (95 + face.smilingProb * 135).toInt().coerceIn(0, 240)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(shimmerAlpha, 253, 224, 71) }
        for (side in listOf(-1f, 1f)) {
            canvas.drawCircle(side * span * 0.68f, span * 0.16f, maxOf(3f, span * 0.036f), dotPaint)
            canvas.drawCircle(side * span * 0.80f, span * 0.04f, maxOf(2.5f, span * 0.028f), dotPaint)
        }

        // Playful smile sparkle below nose
        if (face.mouthOpenRatio > 0.2f || face.smilingProb > 0.55f) {
            val offsetY = (nose.y - midY).coerceIn(span * 0.28f, span * 0.65f)
            drawStar(canvas, -span * 0.55f, offsetY + span * 0.1f, span * 0.10f, Color.rgb(255, 118, 168))
            drawStar(canvas, span * 0.55f, offsetY + span * 0.1f, span * 0.10f, Color.rgb(0, 245, 255))
        }

        canvas.restore()
    }

    private fun drawStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        if (r <= 1f) return
        val inner = r * 0.26f
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + r, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + r)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - r, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
        canvas.drawCircle(cx, cy, maxOf(1.5f, r * 0.18f), Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.WHITE })
    }

    // -------------------------------------------------------------------------
    // 6. HEART EYES & BLUSH (Sparkling Floating Hearts + Rosy Cheeks)
    // -------------------------------------------------------------------------
    fun drawHeartEyesAndBlushFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lc = mapNormPoint(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPoint(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val pulse = 1f + 0.12f * sin(animPhase * 4f * PI.toFloat()) + face.smilingProb * 0.10f

        // Soft glowing rosy cheek blush
        for (cheek in listOf(lc, rc)) {
            val br = span * (0.36f + face.smilingProb * 0.08f)
            val blush = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cheek.x, cheek.y, br,
                    intArrayOf(
                        Color.argb(145, 255, 82, 140),
                        Color.argb(55, 255, 138, 180),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cheek.x, cheek.y, br, blush)
        }

        // Glossy beating heart directly over each eye
        for (eye in listOf(le, re)) {
            canvas.save()
            canvas.translate(eye.x, eye.y)
            canvas.rotate(face.rollDeg)
            val hs = span * 0.54f * pulse
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(120, 255, 46, 120)
                maskFilter = BlurMaskFilter(maxOf(4f, hs * 0.25f), BlurMaskFilter.Blur.NORMAL)
            }
            val heartPath = buildHeartPath(0f, 0f, hs)
            canvas.drawPath(heartPath, glow)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, -hs * 0.5f, 0f, hs * 0.4f,
                    intArrayOf(Color.rgb(255, 175, 205), Color.rgb(255, 46, 120), Color.rgb(190, 18, 60)),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(heartPath, fill)
            // Specular highlight dot
            canvas.drawOval(
                RectF(-hs * 0.26f, -hs * 0.28f, -hs * 0.08f, -hs * 0.14f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(215, 255, 255, 255) }
            )
            canvas.restore()
        }

        // Floating mini sparkle hearts drifting around temples
        val midX = (le.x + re.x) * 0.5f
        val midY = (le.y + re.y) * 0.5f
        for (i in 0 until 4) {
            val side = if (i % 2 == 0) -1f else 1f
            val p = (animPhase + i * 0.25f) % 1f
            val hx = midX + side * (span * (0.90f + (i / 2) * 0.22f))
            val hy = midY - p * span * 1.1f
            val alpha = ((1f - p) * 230).toInt().coerceIn(0, 230)
            val mini = buildHeartPath(hx, hy, span * 0.18f)
            canvas.drawPath(mini, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(alpha, 255, 105, 165)
            })
        }
    }

    private fun buildHeartPath(cx: Float, cy: Float, size: Float): Path = Path().apply {
        moveTo(cx, cy + size * 0.36f)
        cubicTo(cx - size * 0.68f, cy - size * 0.06f, cx - size * 0.54f, cy - size * 0.64f, cx, cy - size * 0.22f)
        cubicTo(cx + size * 0.54f, cy - size * 0.64f, cx + size * 0.68f, cy - size * 0.06f, cx, cy + size * 0.36f)
        close()
    }

    // -------------------------------------------------------------------------
    // 7. BUNNY EARS & WHISKERS (Animated Tall Bunny Ears + Cute Nose)
    // -------------------------------------------------------------------------
    fun drawBunnyEarsFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPoint(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lt = mapNormPoint(face.leftTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rt = mapNormPoint(face.rightTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lc = mapNormPoint(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPoint(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val earBounce = sin(animPhase * 2f * PI.toFloat()) * (5f + face.smilingProb * 4f)

        // Soft peach-pink cheek blush
        for (cheek in listOf(lc, rc)) {
            canvas.drawCircle(
                cheek.x, cheek.y, span * 0.30f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cheek.x, cheek.y, span * 0.30f,
                        intArrayOf(Color.argb(115, 255, 168, 198), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                }
            )
        }

        // Tall plush white bunny ears with pink inner canal
        val earW = span * 0.48f
        val earH = span * 1.48f
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -earH, 0f, 0f, Color.rgb(255, 255, 255), Color.rgb(241, 245, 249), Shader.TileMode.CLAMP)
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -earH * 0.85f, 0f, -earH * 0.08f, Color.rgb(255, 182, 208), Color.rgb(244, 114, 182), Shader.TileMode.CLAMP)
        }
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, span * 0.024f)
            color = Color.argb(160, 244, 114, 182)
        }

        for ((anchor, side) in listOf(lt to -1f, rt to 1f)) {
            canvas.save()
            canvas.translate(anchor.x + side * span * 0.02f, anchor.y + span * 0.08f)
            // One ear tilts gently outward, animating bounce
            val tilt = if (side < 0f) -14f - earBounce * 0.7f else 18f + earBounce
            canvas.rotate(face.rollDeg + tilt)
            val outer = RectF(-earW * 0.5f, -earH, earW * 0.5f, earH * 0.06f)
            val inner = RectF(-earW * 0.28f, -earH * 0.84f, earW * 0.28f, -earH * 0.06f)
            canvas.drawOval(outer, outerPaint)
            canvas.drawOval(outer, rimPaint)
            canvas.drawOval(inner, innerPaint)
            canvas.restore()
        }

        // Cute pink bunny button nose + delicate white whiskers
        canvas.save()
        canvas.translate(nose.x, nose.y)
        canvas.rotate(face.rollDeg)
        val nw = span * 0.30f
        val nh = span * 0.22f
        canvas.drawOval(RectF(-nw * 0.5f, -nh * 0.45f, nw * 0.5f, nh * 0.55f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 142, 184)
        })
        canvas.drawCircle(-nw * 0.16f, -nh * 0.12f, maxOf(2f, nw * 0.13f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 255, 255, 255)
        })
        val whiskerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, span * 0.024f)
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(235, 255, 255, 255)
        }
        for (side in listOf(-1f, 1f)) {
            for (idx in -1..1) {
                val sx = side * span * 0.22f
                val sy = nh * 0.2f + idx * span * 0.08f
                val ex = side * span * 0.88f
                val ey = sy + idx * span * 0.16f
                canvas.drawLine(sx, sy, ex, ey, whiskerPaint)
            }
        }
        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 8. ANGEL HALO & SPARKLES (Golden Glowing Ring Above Head)
    // -------------------------------------------------------------------------
    fun drawAngelHaloFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val crown = mapNormPoint(face.crownCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val bob = sin(animPhase * 2f * PI.toFloat()) * span * 0.06f

        canvas.save()
        canvas.translate(crown.x, crown.y - span * 0.24f + bob)
        canvas.rotate(face.rollDeg)

        val hw = span * 1.18f
        val hh = span * 0.30f
        val haloRect = RectF(-hw * 0.5f, -hh * 0.5f, hw * 0.5f, hh * 0.5f)

        // Radiant soft heavenly aura behind halo
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                0f, 0f, hw * 0.95f,
                intArrayOf(
                    Color.argb(120, 255, 250, 205),
                    Color.argb(48, 253, 224, 71),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(0f, 0f, hw * 0.95f, auraPaint)

        // Outer diffused golden glow ring
        val glowRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(10f, span * 0.14f)
            color = Color.argb(185, 253, 224, 71)
            maskFilter = BlurMaskFilter(maxOf(6f, span * 0.16f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawOval(haloRect, glowRing)

        // Crisp metallic gold-white ring core
        val coreRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(4f, span * 0.055f)
            shader = LinearGradient(
                -hw * 0.5f, -hh * 0.5f, hw * 0.5f, hh * 0.5f,
                intArrayOf(Color.rgb(255, 255, 240), Color.rgb(250, 204, 21), Color.rgb(255, 251, 235), Color.rgb(234, 179, 8)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawOval(haloRect, coreRing)

        // Floating golden star sparkles orbiting the halo
        val starCoords = listOf(
            PointF(-hw * 0.58f, -hh * 0.45f) to 0.14f,
            PointF(hw * 0.62f, -hh * 0.35f) to 0.16f,
            PointF(0f, -hh * 1.10f) to 0.13f,
            PointF(-hw * 0.34f, hh * 0.85f) to 0.10f,
            PointF(hw * 0.36f, hh * 0.90f) to 0.11f
        )
        for ((idx, item) in starCoords.withIndex()) {
            val pulse = 0.55f + 0.45f * sin((animPhase * 2f * PI + idx * 1.25).toFloat())
            drawStar(canvas, item.first.x, item.first.y, span * item.second * pulse, Color.rgb(255, 243, 176))
        }

        canvas.restore()
    }

    // -------------------------------------------------------------------------
    // 9. ELECTRIC GLOWING EYES (ML Kit eye-landmark energy irises + flare)
    // -------------------------------------------------------------------------
    fun drawGlowingEyesFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val pulse = 0.85f + 0.25f * sin(animPhase * 2f * PI.toFloat())
        val radius = span * 0.26f * pulse

        for (eye in listOf(le, re)) {
            val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    eye.x, eye.y, radius * 2.1f,
                    intArrayOf(
                        Color.argb(215, 0, 245, 255),
                        Color.argb(120, 168, 85, 247),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(eye.x, eye.y, radius * 2.1f, halo)

            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(245, 232, 255, 255)
                maskFilter = BlurMaskFilter(maxOf(4f, radius * 0.35f), BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(eye.x, eye.y, radius * 0.45f, core)

            // Crisp horizontal cyber flare streak
            val streak = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = maxOf(2f, radius * 0.14f)
                strokeCap = Paint.Cap.ROUND
                shader = LinearGradient(
                    eye.x - radius * 2.0f, eye.y,
                    eye.x + radius * 2.0f, eye.y,
                    intArrayOf(Color.TRANSPARENT, Color.argb(220, 125, 249, 255), Color.TRANSPARENT),
                    null, Shader.TileMode.CLAMP
                )
            }
            canvas.drawLine(eye.x - radius * 2.0f, eye.y, eye.x + radius * 2.0f, eye.y, streak)
        }
    }

    // -------------------------------------------------------------------------
    // 10. HOLOGRAPHIC PARTICLE AURA (orbiting neon energy motes around face)
    // -------------------------------------------------------------------------
    fun drawParticleAuraFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPoint(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPoint(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPoint(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpan(le, re)
        val centerX = (le.x + re.x) * 0.5f
        val centerY = ((le.y + re.y) * 0.5f + nose.y) * 0.5f
        val rx = span * 1.45f
        val ry = span * 1.95f

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3f, span * 0.045f)
            color = Color.argb(95, 232, 121, 249)
            maskFilter = BlurMaskFilter(maxOf(8f, span * 0.14f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawOval(RectF(centerX - rx, centerY - ry, centerX + rx, centerY + ry), ringPaint)

        val palette = intArrayOf(
            Color.rgb(0, 245, 255),
            Color.rgb(232, 121, 249),
            Color.rgb(253, 224, 71),
            Color.rgb(52, 211, 153)
        )
        val count = 18
        for (i in 0 until count) {
            val angle = animPhase * 2f * PI.toFloat() + (i * 2f * PI.toFloat() / count)
            val wobble = 0.90f + 0.16f * sin(angle * 3f + animPhase * 6.28f)
            val px = centerX + cos(angle) * rx * wobble
            val py = centerY + sin(angle) * ry * wobble - (sin(animPhase * 4f * PI.toFloat() + i) * span * 0.08f)
            val dotR = maxOf(3.5f, span * (0.045f + 0.03f * (i % 3)))
            val color = palette[i % palette.size]
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = Color.argb(140, Color.red(color), Color.green(color), Color.blue(color))
                maskFilter = BlurMaskFilter(dotR * 1.6f, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawCircle(px, py, dotR * 1.4f, glow)
            val core = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
            canvas.drawCircle(px, py, dotR * 0.65f, core)
        }
    }
}
