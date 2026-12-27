package com.arshfaris.xflox.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Luxury 3D Animated Analog Watch with brushed titanium lugs, knurled 3 o'clock crown,
 * 60-tick precision minute track, crisp 1–12 dial numerals, faceted sword hands,
 * sapphire crystal glare, and smooth real-time sweep synced to the device clock.
 */
@Composable
fun XfloxAnalogWatch3D(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "X Flox live analog clock"
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(100L)
        }
    }

    val dialNumberPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isSubpixelText = true
        }
    }

    val calendar = remember { Calendar.getInstance() }
    calendar.timeInMillis = nowMillis
    val hour = calendar.get(Calendar.HOUR)
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val millis = calendar.get(Calendar.MILLISECOND)

    val secExact = second + millis / 1000f
    val minExact = minute + secExact / 60f
    val hourExact = hour + minExact / 60f

    val timeLabel = remember(hour, minute) {
        val h12 = if (hour == 0) 12 else hour
        "%d:%02d".format(h12, minute)
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = "$contentDescription ($timeLabel)" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val center = Offset(cx, cy)
        val radius = minOf(w, h) / 2f

        // 1. Soft outer neon ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0x5500F0FF),
                0.68f to Color(0x33FF1E86),
                1.0f to Color.Transparent,
                center = center,
                radius = radius * 1.18f
            ),
            radius = radius * 1.18f,
            center = center
        )

        // 1b. Brushed titanium top & bottom strap lugs + 3 o'clock winding crown
        val lugWidth = radius * 0.46f
        val lugHeight = radius * 0.24f
        val lugBrush = Brush.horizontalGradient(
            listOf(Color(0xFF1C2436), Color(0xFFBBD0EE), Color(0xFF33415C))
        )
        drawRoundRect(
            brush = lugBrush,
            topLeft = Offset(cx - lugWidth / 2f, cy - radius * 0.99f),
            size = Size(lugWidth, lugHeight),
            cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f)
        )
        drawRoundRect(
            brush = lugBrush,
            topLeft = Offset(cx - lugWidth / 2f, cy + radius * 0.99f - lugHeight),
            size = Size(lugWidth, lugHeight),
            cornerRadius = CornerRadius(radius * 0.08f, radius * 0.08f)
        )
        // 3 o'clock knurled crown
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFE6F1FF), Color(0xFF64748B), Color(0xFF0F172A))
            ),
            topLeft = Offset(cx + radius * 0.86f, cy - radius * 0.13f),
            size = Size(radius * 0.13f, radius * 0.26f),
            cornerRadius = CornerRadius(radius * 0.05f, radius * 0.05f)
        )

        // 2. 3D Outer Metallic/Neon Bezel
        val bezelRadius = radius * 0.90f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF00F0FF),
                    Color(0xFFE6F1FF),
                    Color(0xFF394661),
                    Color(0xFF0B1020),
                    Color(0xFFFF1E86)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            radius = bezelRadius,
            center = center
        )

        // 3. Recessed gunmetal inner bezel chapter ring
        val innerBezelRadius = radius * 0.82f
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF080D1B), Color(0xFF28344E), Color(0xFF090E1C)),
                start = Offset(w, 0f),
                end = Offset(0f, h)
            ),
            radius = innerBezelRadius,
            center = center
        )

        // 4. Deep sapphire watch face with radial depth
        val dialRadius = radius * 0.76f
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF1D2C4D),
                0.55f to Color(0xFF0C1427),
                1.0f to Color(0xFF04070F),
                center = Offset(cx - dialRadius * 0.18f, cy - dialRadius * 0.22f),
                radius = dialRadius * 1.25f
            ),
            radius = dialRadius,
            center = center
        )

        // Subtle inner neon rim glow on dial edge
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0x9900F0FF),
                    Color(0x448B5CF6),
                    Color(0x99FF1E86),
                    Color(0x4400F0FF),
                    Color(0x9900F0FF)
                ),
                center = center
            ),
            radius = dialRadius,
            center = center,
            style = Stroke(width = (radius * 0.030f).coerceAtLeast(1f))
        )

        // 5. All 60 precision minute & hour ticks
        for (i in 0 until 60) {
            val isHourTick = i % 5 == 0
            val isQuarterTick = i % 15 == 0
            val ang = (i * 6f - 90f) * (PI / 180.0)
            val rStart = when {
                isQuarterTick -> dialRadius * 0.84f
                isHourTick -> dialRadius * 0.87f
                else -> dialRadius * 0.92f
            }
            val rEnd = dialRadius * 0.96f
            drawLine(
                color = when {
                    isQuarterTick -> Color(0xFF00F0FF)
                    isHourTick -> Color(0xE6FFFFFF)
                    else -> Color(0x55A5B4FC)
                },
                start = Offset(
                    cx + (cos(ang) * rStart).toFloat(),
                    cy + (sin(ang) * rStart).toFloat()
                ),
                end = Offset(
                    cx + (cos(ang) * rEnd).toFloat(),
                    cy + (sin(ang) * rEnd).toFloat()
                ),
                strokeWidth = when {
                    isQuarterTick -> (radius * 0.044f).coerceAtLeast(1.4f)
                    isHourTick -> (radius * 0.028f).coerceAtLeast(0.95f)
                    else -> (radius * 0.014f).coerceAtLeast(0.55f)
                },
                cap = StrokeCap.Round
            )
        }

        // 6. Crisp 1–12 Dial Numerals
        val numRadius = dialRadius * 0.66f
        val textSizePx = (radius * 0.24f).coerceAtLeast(8.2f)
        dialNumberPaint.textSize = textSizePx
        val metrics = dialNumberPaint.fontMetrics
        val textCenterOffset = -(metrics.ascent + metrics.descent) / 2f

        val native = drawContext.canvas.nativeCanvas
        for (n in 1..12) {
            val ang = (n * 30f - 90f) * (PI / 180.0)
            val nx = cx + (cos(ang) * numRadius).toFloat()
            val ny = cy + (sin(ang) * numRadius).toFloat() + textCenterOffset
            dialNumberPaint.color = if (n == 12 || n == 3 || n == 6 || n == 9) {
                android.graphics.Color.rgb(0, 240, 255)
            } else {
                android.graphics.Color.rgb(240, 246, 255)
            }
            native.drawText(n.toString(), nx, ny, dialNumberPaint)
        }

        // 7. Helper to draw a 3D faceted sword watch hand with drop shadow
        fun drawSwordHand(
            degreesFromTop: Float,
            lengthFactor: Float,
            tailFactor: Float,
            halfWidthPx: Float,
            brushColors: List<Color>
        ) {
            val rad = (degreesFromTop - 90f) * (PI / 180.0)
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val perpX = -sinA
            val perpY = cosA
            val tip = Offset(cx + cosA * (dialRadius * lengthFactor), cy + sinA * (dialRadius * lengthFactor))
            val tail = Offset(cx - cosA * (dialRadius * tailFactor), cy - sinA * (dialRadius * tailFactor))
            val midLen = dialRadius * (lengthFactor * 0.24f)
            val shoulderL = Offset(cx + cosA * midLen + perpX * halfWidthPx, cy + sinA * midLen + perpY * halfWidthPx)
            val shoulderR = Offset(cx + cosA * midLen - perpX * halfWidthPx, cy + sinA * midLen - perpY * halfWidthPx)
            val shadowOffset = Offset(radius * 0.024f, radius * 0.032f)

            val shadowPath = Path().apply {
                moveTo(tail.x + shadowOffset.x, tail.y + shadowOffset.y)
                lineTo(shoulderL.x + shadowOffset.x, shoulderL.y + shadowOffset.y)
                lineTo(tip.x + shadowOffset.x, tip.y + shadowOffset.y)
                lineTo(shoulderR.x + shadowOffset.x, shoulderR.y + shadowOffset.y)
                close()
            }
            drawPath(path = shadowPath, color = Color(0x8A000000))

            val bladePath = Path().apply {
                moveTo(tail.x, tail.y)
                lineTo(shoulderL.x, shoulderL.y)
                lineTo(tip.x, tip.y)
                lineTo(shoulderR.x, shoulderR.y)
                close()
            }
            drawPath(
                path = bladePath,
                brush = Brush.linearGradient(colors = brushColors, start = tail, end = tip)
            )
        }

        // Hour sword hand (brushed platinum + gold tip)
        drawSwordHand(
            degreesFromTop = hourExact * 30f,
            lengthFactor = 0.46f,
            tailFactor = 0.12f,
            halfWidthPx = (radius * 0.056f).coerceAtLeast(1.4f),
            brushColors = listOf(Color(0xFF94A3B8), Color(0xFFFFFFFF), Color(0xFFFFE59E))
        )

        // Minute sword hand (electric cyan-platinum)
        drawSwordHand(
            degreesFromTop = minExact * 6f,
            lengthFactor = 0.69f,
            tailFactor = 0.14f,
            halfWidthPx = (radius * 0.042f).coerceAtLeast(1.1f),
            brushColors = listOf(Color(0xFF38BDF8), Color(0xFFCCFBFF), Color(0xFF00F0FF))
        )

        // Second hand (glowing neon magenta sweep needle)
        val secRad = (secExact * 6f - 90f) * (PI / 180.0)
        val secCos = cos(secRad).toFloat()
        val secSin = sin(secRad).toFloat()
        val secTip = Offset(cx + secCos * (dialRadius * 0.80f), cy + secSin * (dialRadius * 0.80f))
        val secTail = Offset(cx - secCos * (dialRadius * 0.24f), cy - secSin * (dialRadius * 0.24f))
        drawLine(
            color = Color(0xFFFF2E88),
            start = secTail,
            end = secTip,
            strokeWidth = (radius * 0.032f).coerceAtLeast(1.0f),
            cap = StrokeCap.Round
        )

        // 8. 3D Center Crown Cap
        drawCircle(
            color = Color(0xFF0A0F1D),
            radius = (radius * 0.105f).coerceAtLeast(2.8f),
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, Color(0xFF00F0FF), Color(0xFFFF1E86)),
                center = Offset(cx - radius * 0.025f, cy - radius * 0.025f),
                radius = (radius * 0.095f).coerceAtLeast(2.5f)
            ),
            radius = (radius * 0.072f).coerceAtLeast(1.9f),
            center = center
        )

        // 9. Curved Sapphire Glass Specular Sheen (top-left arc)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0x3EFFFFFF),
                    Color(0x12FFFFFF),
                    Color.Transparent
                ),
                start = Offset(cx - dialRadius, cy - dialRadius),
                end = Offset(cx + dialRadius * 0.3f, cy + dialRadius * 0.2f)
            ),
            radius = dialRadius * 0.96f,
            center = center
        )
    }
}
