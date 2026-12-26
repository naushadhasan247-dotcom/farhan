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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Luxury 3D Animated Analog Watch with crisp 1–12 dial numerals,
 * metallic/neon bezel depth, sapphire glass specular reflection, and
 * real-time Hour, Minute, and Second hands synced to the device clock.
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
            // Sync smoothly to quarter-second intervals for mechanical sweep with ultra-low CPU
            delay(250L)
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

        // 2. 3D Outer Metallic/Neon Bezel
        val bezelRadius = radius * 0.96f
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

        // 3. Recessed gunmetal inner bezel ring
        val innerBezelRadius = radius * 0.87f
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
        val dialRadius = radius * 0.81f
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF1A2744),
                0.58f to Color(0xFF0C1427),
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
            style = Stroke(width = (radius * 0.032f).coerceAtLeast(1f))
        )

        // 5. Precision minute/hour ticks
        for (i in 0 until 60) {
            val isHourTick = i % 5 == 0
            if (isHourTick) {
                val ang = (i * 6f - 90f) * (PI / 180.0)
                val rStart = dialRadius * 0.89f
                val rEnd = dialRadius * 0.96f
                drawLine(
                    color = if (i % 15 == 0) Color(0xFF00F0FF) else Color(0xCCFFFFFF),
                    start = Offset(
                        cx + (cos(ang) * rStart).toFloat(),
                        cy + (sin(ang) * rStart).toFloat()
                    ),
                    end = Offset(
                        cx + (cos(ang) * rEnd).toFloat(),
                        cy + (sin(ang) * rEnd).toFloat()
                    ),
                    strokeWidth = if (i % 15 == 0) (radius * 0.045f).coerceAtLeast(1.4f) else (radius * 0.028f).coerceAtLeast(0.9f),
                    cap = StrokeCap.Round
                )
            }
        }

        // 6. Crisp 1–12 Dial Numerals
        val numRadius = dialRadius * 0.68f
        val textSizePx = (radius * 0.255f).coerceAtLeast(8.5f)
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

        // 7. Helper to draw a 3D shadowed watch hand
        fun drawHand(
            degreesFromTop: Float,
            lengthFactor: Float,
            tailFactor: Float,
            strokePx: Float,
            color: Color
        ) {
            val rad = (degreesFromTop - 90f) * (PI / 180.0)
            val cosA = cos(rad).toFloat()
            val sinA = sin(rad).toFloat()
            val tip = Offset(cx + cosA * (dialRadius * lengthFactor), cy + sinA * (dialRadius * lengthFactor))
            val tail = Offset(cx - cosA * (dialRadius * tailFactor), cy - sinA * (dialRadius * tailFactor))
            val shadowOffset = Offset(radius * 0.025f, radius * 0.032f)
            drawLine(
                color = Color(0x88000000),
                start = tail + shadowOffset,
                end = tip + shadowOffset,
                strokeWidth = strokePx * 1.15f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = tail,
                end = tip,
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        // Hour hand (brushed platinum/white)
        drawHand(
            degreesFromTop = hourExact * 30f,
            lengthFactor = 0.45f,
            tailFactor = 0.12f,
            strokePx = (radius * 0.095f).coerceAtLeast(2.2f),
            color = Color(0xFFF5F8FF)
        )

        // Minute hand (electric cyan-silver)
        drawHand(
            degreesFromTop = minExact * 6f,
            lengthFactor = 0.67f,
            tailFactor = 0.14f,
            strokePx = (radius * 0.068f).coerceAtLeast(1.7f),
            color = Color(0xFF7CF4FF)
        )

        // Second hand (glowing neon magenta/crimson)
        drawHand(
            degreesFromTop = secExact * 6f,
            lengthFactor = 0.78f,
            tailFactor = 0.22f,
            strokePx = (radius * 0.038f).coerceAtLeast(1.1f),
            color = Color(0xFFFF2E88)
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
                    Color(0x38FFFFFF),
                    Color(0x10FFFFFF),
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
