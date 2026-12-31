package com.arshfaris.xflox.camera

import android.graphics.Bitmap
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
import com.arshfaris.xflox.model.ArFaceFilter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Shared 2D/AR overlay & radial lens-warp renderer used across:
 * 1) Live CameraX Viewfinder (Compose Canvas `drawIntoCanvas`)
 * 2) Captured JPEG Photo Baking
 * 3) Media3 Video Frame Baking (`CanvasOverlay`)
 *
 * All coordinates are mapped with exact FILL_CENTER aspect-fill parity so live preview
 * and baked outputs align cleanly with zero stretched-box drift.
 */
object ArFaceCanvasRenderer {

    private fun mapNormPointToCanvas(
        norm: PointF,
        frameW: Int,
        frameH: Int,
        canvasW: Float,
        canvasH: Float,
        centerCropMatch: Boolean
    ): PointF {
        if (!centerCropMatch || frameW <= 0 || frameH <= 0) {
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

    private fun eyeSpanPx(
        face: TrackedFaceState,
        canvasW: Float,
        canvasH: Float,
        centerCropMatch: Boolean
    ): Float {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, centerCropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, centerCropMatch)
        return hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)
    }

    fun centeredFallbackFace(frameW: Int = 720, frameH: Int = 1280): TrackedFaceState {
        return TrackedFaceState(
            trackingId = -1,
            frameWidth = frameW,
            frameHeight = frameH,
            leftEye = PointF(0.39f, 0.39f),
            rightEye = PointF(0.61f, 0.39f),
            noseTip = PointF(0.50f, 0.45f),
            mouthCenter = PointF(0.50f, 0.51f),
            mouthBottom = PointF(0.50f, 0.535f),
            leftCheek = PointF(0.36f, 0.46f),
            rightCheek = PointF(0.64f, 0.46f),
            foreheadCenter = PointF(0.50f, 0.285f),
            crownCenter = PointF(0.50f, 0.23f),
            leftTemple = PointF(0.30f, 0.35f),
            rightTemple = PointF(0.70f, 0.35f),
            faceCenter = PointF(0.50f, 0.43f),
            faceWidthNorm = 0.44f,
            faceHeightNorm = 0.34f,
            eyeDistanceNorm = 0.22f,
            rollDeg = 0f,
            yawDeg = 0f,
            mouthOpenRatio = 0.04f,
            smilingProb = 0.65f,
            eyesOpenProb = 1f
        )
    }

    fun drawArEffectsOnCanvas(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        faces: List<TrackedFaceState>,
        filter: ArFaceFilter,
        animPhase: Float,
        centerCropMatch: Boolean = true
    ) {
        if (filter == ArFaceFilter.NONE) return
        val renderFaces = if (faces.isNotEmpty()) faces else listOf(centeredFallbackFace())

        for (face in renderFaces) {
            when (filter) {
                ArFaceFilter.CUTE_PUPPY -> drawPuppyFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.CYBER_VISOR -> drawCyberVisorFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.HEART_CROWN -> drawHeartCrownFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.SPARKLE_GLAM -> drawSparkleGlamFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.BIG_EYES -> drawBigEyesComicShimmer(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.BUTTERFLY_CROWN -> {
                    ArFaceExtendedRenderers.drawButterflyCrownFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                    drawButterflyAuraParticles(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                }
                ArFaceFilter.ANIME_FACE -> ArFaceExtendedRenderers.drawAnimeFaceFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.DEVIL_HORNS -> ArFaceExtendedRenderers.drawDevilHornsFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.FLOWER_CROWN -> ArFaceExtendedRenderers.drawFlowerCrownFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.THUG_LIFE_SHADES -> ArFaceExtendedRenderers.drawPixelThugLifeShadesFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.AVIATOR_SHADES -> ArFaceAccessoriesRenderer.drawAviatorShadesFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.CUTE_CAT -> ArFaceAccessoriesRenderer.drawCuteCatFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.NEON_CROWN -> ArFaceAccessoriesRenderer.drawNeonCrownFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.PARTY_GLASSES -> ArFaceAccessoriesRenderer.drawPartyGlassesFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.NEON_MASK -> ArFaceAccessoriesRenderer.drawNeonFaceMaskFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.HEART_EYES -> ArFaceAccessoriesRenderer.drawHeartEyesAndBlushFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.BUNNY_EARS -> ArFaceAccessoriesRenderer.drawBunnyEarsFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.ANGEL_HALO -> ArFaceAccessoriesRenderer.drawAngelHaloFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.GLOWING_EYES -> ArFaceAccessoriesRenderer.drawGlowingEyesFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.PARTICLE_AURA -> ArFaceAccessoriesRenderer.drawParticleAuraFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.GOLD_BEAUTY_24K -> drawGoldBeauty24kFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.GLITCH_MATRIX -> drawGlitchMatrixFilter(canvas, canvasW, canvasH, face, animPhase, centerCropMatch)
                ArFaceFilter.NONE -> Unit
            }
        }
    }

    private fun drawPuppyFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPointToCanvas(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val mouthBottom = mapNormPointToCanvas(face.mouthBottom, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lt = mapNormPointToCanvas(face.leftTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rt = mapNormPointToCanvas(face.rightTemple, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)

        val earW = span * 0.62f
        val earH = span * 0.96f
        val earBounce = sin(animPhase * 2f * PI.toFloat()) * 4f

        val outerEarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, -earH * 0.5f, 0f, earH * 0.5f, Color.rgb(166, 108, 62), Color.rgb(98, 56, 28), Shader.TileMode.CLAMP)
        }
        val innerEarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 178, 176)
        }

        // Left & Right floppy puppy ears
        for ((anchor, side) in listOf(lt to -1f, rt to 1f)) {
            canvas.save()
            canvas.translate(anchor.x + side * span * 0.14f, anchor.y - span * 0.12f)
            canvas.rotate(face.rollDeg + side * (22f + earBounce))
            val outerRect = RectF(-earW * 0.5f, -earH * 0.25f, earW * 0.5f, earH * 0.75f)
            canvas.drawOval(outerRect, outerEarPaint)
            val innerRect = RectF(-earW * 0.28f, -earH * 0.08f, earW * 0.28f, earH * 0.56f)
            canvas.drawOval(innerRect, innerEarPaint)
            canvas.restore()
        }

        // Glossy puppy nose + highlight
        canvas.save()
        canvas.translate(nose.x, nose.y)
        canvas.rotate(face.rollDeg)
        val noseW = span * 0.44f
        val noseH = span * 0.30f
        val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                0f, -noseH * 0.15f, noseW * 0.65f,
                intArrayOf(Color.rgb(66, 48, 42), Color.rgb(24, 16, 14)),
                null, Shader.TileMode.CLAMP
            )
        }
        val nosePath = Path().apply {
            moveTo(-noseW * 0.5f, -noseH * 0.18f)
            quadTo(0f, -noseH * 0.55f, noseW * 0.5f, -noseH * 0.18f)
            quadTo(noseW * 0.46f, noseH * 0.42f, 0f, noseH * 0.52f)
            quadTo(-noseW * 0.46f, noseH * 0.42f, -noseW * 0.5f, -noseH * 0.18f)
            close()
        }
        canvas.drawPath(nosePath, nosePaint)
        val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(175, 255, 255, 255) }
        canvas.drawOval(RectF(-noseW * 0.20f, -noseH * 0.26f, -noseW * 0.02f, -noseH * 0.10f), specularPaint)
        canvas.restore()

        // Cute animated pink puppy tongue — grows playfully when mouth opens or smiling
        val mouthTrigger = face.mouthOpenRatio > 0.13f || face.smilingProb > 0.52f
        val pantFactor = if (mouthTrigger) {
            1.0f + 0.24f * sin(animPhase * 4f * PI.toFloat()) + (face.mouthOpenRatio * 1.35f).coerceIn(0.1f, 0.65f)
        } else {
            0.55f + 0.12f * sin(animPhase * 3f * PI.toFloat())
        }
        val tongueW = span * (if (mouthTrigger) 0.40f else 0.30f)
        val tongueH = span * 0.44f * pantFactor
        canvas.save()
        canvas.translate(mouthBottom.x, mouthBottom.y - span * 0.05f)
        canvas.rotate(face.rollDeg)
        val tonguePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, tongueH, Color.rgb(255, 118, 152), Color.rgb(255, 160, 184), Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(RectF(-tongueW * 0.5f, 0f, tongueW * 0.5f, tongueH), tongueW * 0.48f, tongueW * 0.48f, tonguePaint)
        val creasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(140, 210, 56, 98)
            strokeWidth = maxOf(2f, span * 0.03f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(0f, tongueH * 0.14f, 0f, tongueH * 0.68f, creasePaint)
        canvas.restore()
    }

    private fun drawCyberVisorFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val crown = mapNormPointToCanvas(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)
        val eyeMidX = (le.x + re.x) * 0.5f
        val eyeMidY = (le.y + re.y) * 0.5f

        val visorW = span * 2.18f
        val visorH = span * 0.66f

        // 1. Glowing futuristic Cyberpunk Visor Glasses
        canvas.save()
        canvas.translate(eyeMidX, eyeMidY)
        canvas.rotate(face.rollDeg)

        val visorRect = RectF(-visorW * 0.5f, -visorH * 0.5f, visorW * 0.5f, visorH * 0.5f)
        val visorPath = Path().apply {
            moveTo(visorRect.left + visorW * 0.06f, visorRect.top)
            lineTo(visorRect.right - visorW * 0.06f, visorRect.top)
            lineTo(visorRect.right, visorRect.top + visorH * 0.35f)
            lineTo(visorRect.right - visorW * 0.11f, visorRect.bottom)
            lineTo(visorW * 0.12f, visorRect.bottom)
            lineTo(0f, visorRect.bottom - visorH * 0.28f)
            lineTo(-visorW * 0.12f, visorRect.bottom)
            lineTo(visorRect.left + visorW * 0.11f, visorRect.bottom)
            lineTo(visorRect.left, visorRect.top + visorH * 0.35f)
            close()
        }

        val lensFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                visorRect.left, 0f, visorRect.right, visorRect.bottom,
                intArrayOf(
                    Color.argb(185, 0, 245, 255),
                    Color.argb(165, 108, 42, 232),
                    Color.argb(185, 255, 0, 127)
                ),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(visorPath, lensFill)

        // Glowing neon border
        val neonGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3f, span * 0.045f)
            color = Color.rgb(0, 245, 255)
            maskFilter = BlurMaskFilter(maxOf(4f, span * 0.08f), BlurMaskFilter.Blur.SOLID)
        }
        canvas.drawPath(visorPath, neonGlow)

        // Moving futuristic HUD scan reflection
        val shineOffset = ((animPhase * 1.4f) % 1f) * visorW - visorW * 0.5f
        val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(110, 255, 255, 255)
            strokeWidth = maxOf(4f, span * 0.07f)
        }
        canvas.save()
        canvas.clipPath(visorPath)
        canvas.drawLine(shineOffset - visorH * 0.3f, visorRect.top, shineOffset + visorH * 0.4f, visorRect.bottom, shinePaint)
        canvas.restore()
        canvas.restore()

        // 2. Neon Cyber Crown floating above forehead
        val bobY = sin(animPhase * 2f * PI.toFloat()) * (span * 0.04f)
        canvas.save()
        canvas.translate(crown.x, crown.y - span * 0.14f + bobY)
        canvas.rotate(face.rollDeg)
        val cw = span * 1.38f
        val ch = span * 0.54f
        val crownPath = Path().apply {
            moveTo(-cw * 0.5f, ch * 0.35f)
            lineTo(-cw * 0.42f, -ch * 0.40f)
            lineTo(-cw * 0.18f, ch * 0.05f)
            lineTo(0f, -ch * 0.62f)
            lineTo(cw * 0.18f, ch * 0.05f)
            lineTo(cw * 0.42f, -ch * 0.40f)
            lineTo(cw * 0.5f, ch * 0.35f)
            close()
        }
        val crownFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(-cw * 0.5f, 0f, cw * 0.5f, 0f, Color.argb(180, 0, 245, 255), Color.argb(185, 255, 0, 127), Shader.TileMode.CLAMP)
        }
        val crownStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(3f, span * 0.036f)
            color = Color.WHITE
        }
        canvas.drawPath(crownPath, crownFill)
        canvas.drawPath(crownPath, crownStroke)
        canvas.restore()
    }

    private fun drawHeartCrownFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val lc = mapNormPointToCanvas(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPointToCanvas(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val forehead = mapNormPointToCanvas(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpanPx(face, canvasW, canvasH, cropMatch)

        // Soft airbrushed pink cheek blush
        val blushRadius = span * 0.38f
        for (pt in listOf(lc, rc)) {
            val blushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    pt.x, pt.y, blushRadius,
                    intArrayOf(
                        Color.argb(135, 255, 92, 148),
                        Color.argb(55, 255, 128, 171),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(pt.x, pt.y, blushRadius, blushPaint)
        }

        // Orbiting halo of 5 floating pink hearts above head
        canvas.save()
        canvas.translate(forehead.x, forehead.y)
        canvas.rotate(face.rollDeg)
        val angles = listOf(-0.92f, -0.46f, 0f, 0.46f, 0.92f)
        for ((idx, baseAng) in angles.withIndex()) {
            val bob = sin((animPhase * 2f * PI + idx * 0.9).toFloat()) * (span * 0.06f)
            val rx = sin(baseAng) * span * 0.88f
            val ry = -cos(baseAng) * span * 0.34f - span * 0.14f + bob
            val heartSize = span * (if (idx == 2) 0.30f else 0.23f)
            drawHeart(canvas, rx, ry, heartSize, Color.rgb(255, 77, 157), Color.rgb(255, 170, 212))
        }
        canvas.restore()
    }

    private fun drawHeart(canvas: Canvas, cx: Float, cy: Float, size: Float, primary: Int, highlight: Int) {
        val path = Path().apply {
            moveTo(cx, cy + size * 0.35f)
            cubicTo(cx - size * 0.65f, cy - size * 0.05f, cx - size * 0.52f, cy - size * 0.62f, cx, cy - size * 0.22f)
            cubicTo(cx + size * 0.52f, cy - size * 0.62f, cx + size * 0.65f, cy - size * 0.05f, cx, cy + size * 0.35f)
            close()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx, cy - size * 0.5f, cx, cy + size * 0.4f, highlight, primary, Shader.TileMode.CLAMP)
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(1.5f, size * 0.07f)
            color = Color.argb(180, 255, 255, 255)
        }
        canvas.drawPath(path, paint)
        canvas.drawPath(path, border)
    }

    private fun drawSparkleGlamFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fc = mapNormPointToCanvas(face.faceCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lc = mapNormPointToCanvas(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPointToCanvas(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fh = mapNormPointToCanvas(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)

        // Radiant soft-focus porcelain beauty aura centered on face
        val auraRadius = span * 1.65f
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                fc.x, fc.y, auraRadius,
                intArrayOf(
                    Color.argb(62, 255, 246, 232),
                    Color.argb(28, 255, 224, 240),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(fc.x, fc.y, auraRadius, auraPaint)

        // Glittering animated 4-point star sparkles around eyes, cheeks & brow
        val sparkles = listOf(
            PointF(le.x - span * 0.45f, le.y - span * 0.20f) to 0.20f,
            PointF(re.x + span * 0.45f, re.y - span * 0.16f) to 0.24f,
            PointF(fh.x + span * 0.18f, fh.y - span * 0.10f) to 0.18f,
            PointF(lc.x - span * 0.22f, lc.y + span * 0.08f) to 0.16f,
            PointF(rc.x + span * 0.22f, rc.y + span * 0.10f) to 0.17f
        )
        for ((idx, item) in sparkles.withIndex()) {
            val pt = item.first
            val pulse = 0.60f + 0.40f * sin((animPhase * 2f * PI + idx * 1.35).toFloat())
            val starRadius = span * item.second * pulse
            drawFourPointStar(canvas, pt.x, pt.y, starRadius, Color.rgb(255, 245, 200))
        }
    }

    private fun drawFourPointStar(canvas: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        val inner = r * 0.22f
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
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(145, Color.red(color), Color.green(color), Color.blue(color))
            maskFilter = BlurMaskFilter(maxOf(2f, r * 0.35f), BlurMaskFilter.Blur.NORMAL)
        }
        val core = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.WHITE
        }
        canvas.drawPath(path, glow)
        canvas.drawPath(path, core)
    }

    private fun drawGoldBeauty24kFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val lc = mapNormPointToCanvas(face.leftCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val rc = mapNormPointToCanvas(face.rightCheek, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val nose = mapNormPointToCanvas(face.noseTip, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fh = mapNormPointToCanvas(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fc = mapNormPointToCanvas(face.faceCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)

        // 1. Warm 24K golden keylight skin aura
        val auraRadius = span * 1.72f
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                fc.x, fc.y, auraRadius,
                intArrayOf(
                    Color.argb(66, 255, 226, 138),
                    Color.argb(26, 212, 175, 55),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(fc.x, fc.y, auraRadius, auraPaint)

        // 2. Sculpted 3D metallic gold cheekbone highlighter & temple contour arcs
        val cheekRadius = span * 0.42f
        for (cheek in listOf(lc, rc)) {
            val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cheek.x, cheek.y - span * 0.06f, cheekRadius,
                    intArrayOf(
                        Color.argb(128, 255, 232, 145),
                        Color.argb(56, 212, 175, 55),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawCircle(cheek.x, cheek.y - span * 0.06f, cheekRadius, shimmerPaint)
        }

        // 3. Nose-bridge 24K highlight beam + Cupid's bow specular dot
        val eyeMidX = (le.x + re.x) * 0.5f
        val eyeMidY = (le.y + re.y) * 0.5f
        val bridgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                eyeMidX, eyeMidY, nose.x, nose.y,
                Color.argb(115, 255, 244, 194),
                Color.argb(150, 245, 208, 111),
                Shader.TileMode.CLAMP
            )
            strokeWidth = maxOf(3f, span * 0.065f)
            strokeCap = Paint.Cap.ROUND
            maskFilter = BlurMaskFilter(maxOf(2.5f, span * 0.045f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawLine(eyeMidX, eyeMidY + span * 0.04f, nose.x, nose.y, bridgePaint)
        canvas.drawCircle(
            nose.x, nose.y - span * 0.02f, span * 0.055f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 255, 250, 224) }
        )

        // 4. Orbiting 24K gold dust stars around brow, temples & cheeks
        val dustSpots = listOf(
            PointF(fh.x - span * 0.45f, fh.y + span * 0.04f) to 0.14f,
            PointF(fh.x + span * 0.45f, fh.y + span * 0.02f) to 0.16f,
            PointF(lc.x - span * 0.20f, lc.y - span * 0.10f) to 0.13f,
            PointF(rc.x + span * 0.20f, rc.y - span * 0.10f) to 0.13f
        )
        for ((idx, spot) in dustSpots.withIndex()) {
            val pulse = 0.65f + 0.35f * sin((animPhase * 2f * PI + idx * 1.15).toFloat())
            drawFourPointStar(
                canvas,
                spot.first.x,
                spot.first.y,
                span * spot.second * pulse,
                Color.rgb(245, 208, 111)
            )
        }
    }

    private fun drawBigEyesComicShimmer(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        // Subtle anime specular sparkle dot over the warped comic eyes
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)
        val pulse = 0.78f + 0.22f * sin(animPhase * 2f * PI.toFloat())
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(165, 255, 255, 255) }
        for (eye in listOf(le, re)) {
            canvas.drawCircle(eye.x - span * 0.06f, eye.y - span * 0.06f, span * 0.045f * pulse, dotPaint)
        }
    }

    /**
     * Real-time radial barrel-bulge pixel distortion around detected eye centers
     * for Snapchat-style Funny Big Eyes / Warp Lens. Works on both live camera preview
     * bitmaps (480x640) AND captured full-res JPEG / video frames!
     */
    fun applyBigEyesWarpToBitmap(
        source: Bitmap,
        faces: List<TrackedFaceState>,
        bulgeStrength: Float = 0.56f
    ): Bitmap {
        if (faces.isEmpty()) {
            return source.copy(Bitmap.Config.ARGB_8888, false)
        }
        val w = source.width
        val h = source.height
        val srcPixels = IntArray(w * h)
        source.getPixels(srcPixels, 0, w, 0, 0, w, h)
        val dstPixels = srcPixels.copyOf()

        for (face in faces) {
            val leX = face.leftEye.x * w
            val leY = face.leftEye.y * h
            val reX = face.rightEye.x * w
            val reY = face.rightEye.y * h
            val eyeDist = hypot(reX - leX, reY - leY).coerceAtLeast(24f)
            val radius = eyeDist * 0.44f
            val rSq = radius * radius

            for (center in listOf(PointF(leX, leY), PointF(reX, reY))) {
                val minX = (center.x - radius).toInt().coerceIn(0, w - 1)
                val maxX = (center.x + radius).toInt().coerceIn(0, w - 1)
                val minY = (center.y - radius).toInt().coerceIn(0, h - 1)
                val maxY = (center.y + radius).toInt().coerceIn(0, h - 1)

                for (y in minY..maxY) {
                    val dy = y - center.y
                    val dySq = dy * dy
                    val rowOffset = y * w
                    for (x in minX..maxX) {
                        val dx = x - center.x
                        val distSq = dx * dx + dySq
                        if (distSq < rSq && distSq > 0.5f) {
                            val dist = sqrt(distSq)
                            val normDist = dist / radius
                            // Radial magnification curve (inverse mapping samples closer to eye center)
                            val srcScale = normDist.pow(bulgeStrength)
                            val sx = (center.x + dx * srcScale).roundToInt().coerceIn(0, w - 1)
                            val sy = (center.y + dy * srcScale).roundToInt().coerceIn(0, h - 1)
                            dstPixels[rowOffset + x] = srcPixels[sy * w + sx]
                        }
                    }
                }
            }
        }
        return Bitmap.createBitmap(dstPixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun drawButterflyAuraParticles(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val fc = mapNormPointToCanvas(face.faceCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = eyeSpanPx(face, canvasW, canvasH, cropMatch)
        val orbitRx = span * 1.48f
        val orbitRy = span * 1.18f
        val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 10) {
            val angle = (animPhase * 2f * PI + i * (2f * PI / 10.0)).toFloat()
            val px = fc.x + cos(angle) * orbitRx
            val py = fc.y + sin(angle) * orbitRy - span * 0.16f + sin(angle * 2f) * (span * 0.08f)
            val pulse = 0.55f + 0.45f * sin((animPhase * 4f * PI + i).toFloat())
            val isCyan = i % 3 == 0
            val isMagenta = i % 3 == 1
            val colorInt = when {
                isCyan -> Color.rgb(0, 245, 255)
                isMagenta -> Color.rgb(255, 118, 224)
                else -> Color.rgb(255, 224, 130)
            }
            particlePaint.color = Color.argb((180 * pulse).toInt().coerceIn(45, 220), Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
            canvas.drawCircle(px, py, maxOf(2.5f, span * 0.038f * pulse), particlePaint)
            if (i % 2 == 0) {
                drawFourPointStar(canvas, px, py, span * 0.095f * pulse, colorInt)
            }
        }
    }

    private fun drawGlitchMatrixFilter(
        canvas: Canvas,
        canvasW: Float,
        canvasH: Float,
        face: TrackedFaceState,
        animPhase: Float,
        cropMatch: Boolean
    ) {
        val le = mapNormPointToCanvas(face.leftEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val re = mapNormPointToCanvas(face.rightEye, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fc = mapNormPointToCanvas(face.faceCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val fh = mapNormPointToCanvas(face.foreheadCenter, face.frameWidth, face.frameHeight, canvasW, canvasH, cropMatch)
        val span = hypot(re.x - le.x, re.y - le.y).coerceAtLeast(48f)

        // 1. Floating neon matrix digital rain columns framing the face
        val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = maxOf(14f, span * 0.14f)
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
        }
        val glyphs = arrayOf("0", "1", "X", "F", "7", "A", "9", "Z")
        val colOffsets = floatArrayOf(-1.62f, -1.24f, 1.24f, 1.62f)
        for ((ci, ox) in colOffsets.withIndex()) {
            val baseX = fc.x + ox * span
            for (r in 0 until 7) {
                val fall = ((animPhase + ci * 0.19f + r * 0.14f) % 1f)
                val py = fh.y - span * 0.55f + fall * span * 2.45f
                val alpha = (sin(fall * PI).toFloat() * 210f).toInt().coerceIn(0, 220)
                val isCyan = (ci + r) % 2 == 0
                glyphPaint.color = if (isCyan) {
                    Color.argb(alpha, 0, 245, 255)
                } else {
                    Color.argb(alpha, 255, 0, 148)
                }
                val ch = glyphs[(r + ci * 3 + (animPhase * 8f).toInt()) % glyphs.size]
                canvas.drawText(ch, baseX, py, glyphPaint)
            }
        }

        // 2. RGB split horizontal glitch bars sweeping across the face
        val barPaint = Paint()
        val glitchShift = sin(animPhase * 6f * PI.toFloat()) * (span * 0.12f)
        val barRects = listOf(
            -0.36f to 0.055f,
            0.04f to 0.042f,
            0.48f to 0.048f
        )
        for ((idx, pair) in barRects.withIndex()) {
            val by = fc.y + pair.first * span
            val bh = maxOf(3f, pair.second * span)
            val bw = span * 2.25f
            barPaint.color = Color.argb(72, 0, 245, 255)
            canvas.drawRect(fc.x - bw * 0.5f + glitchShift * (idx + 1) * 0.4f, by, fc.x + bw * 0.5f + glitchShift * (idx + 1) * 0.4f, by + bh, barPaint)
            barPaint.color = Color.argb(66, 255, 0, 127)
            canvas.drawRect(fc.x - bw * 0.5f - glitchShift * (idx + 1) * 0.4f, by + bh * 0.4f, fc.x + bw * 0.5f - glitchShift * (idx + 1) * 0.4f, by + bh * 1.35f, barPaint)
        }

        // 3. Holo AR targeting brackets around eyes & face frame
        val boxW = span * 1.25f
        val boxH = span * 1.38f
        val cornerLen = span * 0.28f
        val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2.8f, span * 0.036f)
            strokeCap = Paint.Cap.ROUND
            color = Color.argb(225, 0, 245, 255)
            maskFilter = BlurMaskFilter(maxOf(2f, span * 0.03f), BlurMaskFilter.Blur.SOLID)
        }
        canvas.save()
        canvas.translate(fc.x, fc.y)
        canvas.rotate(face.rollDeg)
        val l = -boxW
        val r = boxW
        val t = -boxH * 0.85f
        val b = boxH * 0.72f
        // Top-left & Bottom-right cyan, Top-right & Bottom-left magenta
        canvas.drawLine(l, t, l + cornerLen, t, bracketPaint)
        canvas.drawLine(l, t, l, t + cornerLen, bracketPaint)
        canvas.drawLine(r, b, r - cornerLen, b, bracketPaint)
        canvas.drawLine(r, b, r, b - cornerLen, bracketPaint)
        bracketPaint.color = Color.argb(225, 255, 0, 148)
        canvas.drawLine(r, t, r - cornerLen, t, bracketPaint)
        canvas.drawLine(r, t, r, t + cornerLen, bracketPaint)
        canvas.drawLine(l, b, l + cornerLen, b, bracketPaint)
        canvas.drawLine(l, b, l, b - cornerLen, bracketPaint)
        canvas.restore()

        // 4. Dual eye cyber reticle rings with RGB offset
        val ringR = span * 0.24f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, span * 0.025f)
        }
        for (eye in listOf(le, re)) {
            ringPaint.color = Color.argb(190, 0, 245, 255)
            canvas.drawCircle(eye.x + glitchShift * 0.14f, eye.y, ringR, ringPaint)
            ringPaint.color = Color.argb(165, 255, 0, 127)
            canvas.drawCircle(eye.x - glitchShift * 0.14f, eye.y, ringR * 0.78f, ringPaint)
        }
    }
}
