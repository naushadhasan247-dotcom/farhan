package com.arshfaris.xflox.ui.components

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

private enum class WatchDisplayLanguage(
    val shortBadge: String,
    val isRtl: Boolean
) {
    ENGLISH("EN", false),
    HINDI("हि", false),
    URDU("اردو", true)
}

private val ENGLISH_DAYS = arrayOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
)
private val ENGLISH_MONTHS = arrayOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)
private val ENGLISH_MONTHS_FULL = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val HINDI_DAYS = arrayOf(
    "रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"
)
private val HINDI_MONTHS = arrayOf(
    "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
    "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर"
)

private val URDU_DAYS = arrayOf(
    "اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ"
)
private val URDU_MONTHS = arrayOf(
    "جنوری", "فروری", "مارچ", "اپریل", "مئی", "جون",
    "جولائی", "اگست", "ستمبر", "اکتوبر", "نومبر", "دسمبر"
)

private fun formatDateLine(calendar: Calendar, lang: WatchDisplayLanguage): String {
    val dow = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val dom = calendar.get(Calendar.DAY_OF_MONTH)
    val month = calendar.get(Calendar.MONTH).coerceIn(0, 11)
    val year = calendar.get(Calendar.YEAR)
    return when (lang) {
        WatchDisplayLanguage.ENGLISH -> "${ENGLISH_DAYS[dow]}, $dom ${ENGLISH_MONTHS[month]} $year"
        WatchDisplayLanguage.HINDI -> "${HINDI_DAYS[dow]}, $dom ${HINDI_MONTHS[month]} $year"
        WatchDisplayLanguage.URDU -> "${URDU_DAYS[dow]}، $dom ${URDU_MONTHS[month]} $year"
    }
}

private fun buildTtsAnnouncement(calendar: Calendar, lang: WatchDisplayLanguage): String {
    val hour12Raw = calendar.get(Calendar.HOUR)
    val hour12 = if (hour12Raw == 0) 12 else hour12Raw
    val minute = calendar.get(Calendar.MINUTE)
    val isPm = calendar.get(Calendar.AM_PM) == Calendar.PM
    val dow = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val dom = calendar.get(Calendar.DAY_OF_MONTH)
    val month = calendar.get(Calendar.MONTH).coerceIn(0, 11)
    val year = calendar.get(Calendar.YEAR)
    val minStr = if (minute < 10) "0$minute" else "$minute"

    return when (lang) {
        WatchDisplayLanguage.ENGLISH -> {
            val period = if (isPm) "PM" else "AM"
            "It is $hour12:$minStr $period, ${ENGLISH_DAYS[dow]}, $dom ${ENGLISH_MONTHS_FULL[month]} $year"
        }
        WatchDisplayLanguage.HINDI -> {
            val period = if (calendar.get(Calendar.HOUR_OF_DAY) < 12) "सुबह"
            else if (calendar.get(Calendar.HOUR_OF_DAY) < 16) "दोपहर"
            else if (calendar.get(Calendar.HOUR_OF_DAY) < 20) "शाम"
            else "रात"
            "अभी $period के $hour12 बजकर $minute मिनट हुए हैं, दिन ${HINDI_DAYS[dow]}, $dom ${HINDI_MONTHS[month]} $year"
        }
        WatchDisplayLanguage.URDU -> {
            val period = if (calendar.get(Calendar.HOUR_OF_DAY) < 12) "صبح"
            else if (calendar.get(Calendar.HOUR_OF_DAY) < 17) "دوپہر"
            else if (calendar.get(Calendar.HOUR_OF_DAY) < 20) "شام"
            else "رات"
            "اس وقت $period کے $hour12 بج کر $minute منٹ ہوئے ہیں، دن ${URDU_DAYS[dow]}، $dom ${URDU_MONTHS[month]} $year"
        }
    }
}

private fun pickBestLocale(tts: TextToSpeech, lang: WatchDisplayLanguage): Locale {
    val candidates = when (lang) {
        WatchDisplayLanguage.ENGLISH -> listOf(Locale("en", "IN"), Locale.US, Locale.ENGLISH)
        WatchDisplayLanguage.HINDI -> listOf(Locale("hi", "IN"), Locale("en", "IN"), Locale.US)
        WatchDisplayLanguage.URDU -> listOf(Locale("ur", "PK"), Locale("ur", "IN"), Locale("hi", "IN"), Locale.ENGLISH)
    }
    for (loc in candidates) {
        val status = runCatching { tts.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (status >= TextToSpeech.LANG_AVAILABLE) {
            return loc
        }
    }
    return Locale.ENGLISH
}

/**
 * Premium 3D Digital Number Watch Capsule for the X FLOX top-left header.
 * Features live 3D glowing digital numerals with blinking neon colon + seconds,
 * automatic 3-second rotating trilingual Date & Day display (English, Hindi, RTL Urdu),
 * and tap-to-speak Android TextToSpeech voice announcements with an active neon pulse glow.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun XfloxDigitalWatch3DCapsule(
    modifier: Modifier = Modifier,
    contentDescription: String = "X Flox 3D digital watch. Tap to hear time and date."
) {
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var activeLangIndex by remember { mutableIntStateOf(0) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var lastSpokenLang by remember { mutableStateOf<WatchDisplayLanguage?>(null) }

    // Live 500ms tick drives both blinking neon colon and crisp seconds update
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(500L)
        }
    }

    // Rotate English -> Hindi -> Urdu automatically every 3 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000L)
            activeLangIndex = (activeLangIndex + 1) % WatchDisplayLanguage.entries.size
        }
    }

    // Managed built-in Android TextToSpeech lifecycle
    DisposableEffect(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.setSpeechRate(0.95f)
                instance?.setPitch(1.0f)
                instance?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeaking = true
                    }

                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        isSpeaking = false
                    }
                })
                ttsReady = true
            }
        }
        ttsEngine = instance
        onDispose {
            runCatching {
                instance?.stop()
                instance?.shutdown()
            }
            ttsEngine = null
            ttsReady = false
            isSpeaking = false
        }
    }

    val calendar = remember { Calendar.getInstance() }
    calendar.timeInMillis = nowMillis
    val hour12Raw = calendar.get(Calendar.HOUR)
    val hour12 = if (hour12Raw == 0) 12 else hour12Raw
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val isPm = calendar.get(Calendar.AM_PM) == Calendar.PM
    val colonVisible = (nowMillis / 500L) % 2L == 0L

    val hourText = "%02d".format(hour12)
    val minText = "%02d".format(minute)
    val secText = "%02d".format(second)
    val amPmText = if (isPm) "PM" else "AM"

    val activeLang = WatchDisplayLanguage.entries[activeLangIndex]
    val englishDate = formatDateLine(calendar, WatchDisplayLanguage.ENGLISH)

    val infiniteTransition = rememberInfiniteTransition(label = "watchNeonPulse")
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking) 520 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "watchPulse"
    )
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "watchBorderShimmer"
    )

    val shape = RoundedCornerShape(14.dp)
    val cyanColor = Color(0xFF00F2FF)
    val magentaColor = Color(0xFFFF1E8E)
    val violetColor = Color(0xFF9B5CFF)
    val borderBrush = Brush.linearGradient(
        colors = if (isSpeaking) {
            listOf(
                cyanColor.copy(alpha = 0.78f + 0.22f * pulseFactor),
                Color.White.copy(alpha = 0.65f + 0.30f * pulseFactor),
                magentaColor.copy(alpha = 0.78f + 0.22f * pulseFactor)
            )
        } else {
            listOf(
                cyanColor.copy(alpha = 0.85f),
                violetColor.copy(alpha = 0.62f + 0.28f * pulseFactor),
                magentaColor.copy(alpha = 0.85f)
            )
        },
        start = Offset(x = shimmerShift * 80f, y = 0f),
        end = Offset(x = 260f + shimmerShift * 80f, y = 120f)
    )

    fun speakNow() {
        val tts = ttsEngine ?: return
        if (!ttsReady) return
        if (isSpeaking) {
            runCatching { tts.stop() }
            isSpeaking = false
            return
        }
        val langToSpeak = activeLang
        lastSpokenLang = langToSpeak
        val speakCalendar = Calendar.getInstance()
        val chosenLocale = pickBestLocale(tts, langToSpeak)
        runCatching { tts.language = chosenLocale }

        // If device TTS only supports English when Urdu/Hindi was active, fall back cleanly to English speech
        val announcementLang = when {
            langToSpeak == WatchDisplayLanguage.ENGLISH -> WatchDisplayLanguage.ENGLISH
            chosenLocale.language.equals("ur", ignoreCase = true) -> WatchDisplayLanguage.URDU
            chosenLocale.language.equals("hi", ignoreCase = true) -> WatchDisplayLanguage.HINDI
            else -> WatchDisplayLanguage.ENGLISH
        }
        val spokenText = buildTtsAnnouncement(speakCalendar, announcementLang)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        isSpeaking = true
        runCatching {
            tts.speak(spokenText, TextToSpeech.QUEUE_FLUSH, params, "xflox_watch_${System.currentTimeMillis()}")
        }.onFailure {
            isSpeaking = false
        }
    }

    val digitStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Black,
        fontSize = 13.5.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum",
        shadow = Shadow(
            color = if (isSpeaking) magentaColor.copy(alpha = 0.95f) else cyanColor.copy(alpha = 0.85f),
            offset = Offset(0f, 1.2f),
            blurRadius = if (isSpeaking) 11f else 7f
        )
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (isSpeaking) (10.dp + (4.dp * pulseFactor)) else 8.dp,
                shape = shape,
                ambientColor = if (isSpeaking) magentaColor else cyanColor,
                spotColor = if (isSpeaking) cyanColor else magentaColor
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xE8161E34),
                        Color(0xF0090D1B),
                        Color(0xF505070F)
                    )
                )
            )
            .border(
                width = if (isSpeaking) 1.6.dp else 1.2.dp,
                brush = borderBrush,
                shape = shape
            )
            .drawWithContent {
                drawContent()
                // Subtle top-edge 3D glass specular bevel sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = if (isSpeaking) 0.22f else 0.14f),
                        0.42f to Color.White.copy(alpha = 0.02f),
                        1.0f to Color.Transparent
                    ),
                    topLeft = Offset(1.5f, 1f),
                    size = Size(size.width - 3f, size.height * 0.46f),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = cyanColor.copy(alpha = 0.35f)),
                onClick = { speakNow() }
            )
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .semantics {
                this.contentDescription = "$contentDescription $hourText:$minText $amPmText, $englishDate"
            }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Line 1: Crisp 3D glowing digital numbers + blinking colon + seconds + AM/PM + TTS pulse icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Text(
                    text = hourText,
                    style = digitStyle,
                    color = Color(0xFFFFFFFF),
                    maxLines = 1
                )
                Text(
                    text = ":",
                    style = digitStyle,
                    color = if (colonVisible) cyanColor else cyanColor.copy(alpha = 0.18f),
                    maxLines = 1
                )
                Text(
                    text = minText,
                    style = digitStyle,
                    color = Color(0xFFE6FBFF),
                    maxLines = 1
                )
                Text(
                    text = ":$secText",
                    style = digitStyle.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            color = magentaColor.copy(alpha = 0.85f),
                            offset = Offset(0f, 1f),
                            blurRadius = 6f
                        )
                    ),
                    color = magentaColor,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 1.dp, top = 1.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(cyanColor.copy(alpha = 0.16f))
                        .border(0.6.dp, cyanColor.copy(alpha = 0.48f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 3.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = amPmText,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cyanColor,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = if (isSpeaking) magentaColor else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(11.dp)
                        .graphicsLayer {
                            val s = if (isSpeaking) 1.0f + 0.25f * pulseFactor else 1.0f
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // Line 2: Smooth auto-rotating trilingual Date & Day ticker (EN -> HI -> UR RTL) every 3 seconds
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (isSpeaking && lastSpokenLang == activeLang) magentaColor.copy(alpha = 0.35f)
                            else violetColor.copy(alpha = 0.28f)
                        )
                        .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = activeLang.shortBadge,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE9D5FF),
                        maxLines = 1
                    )
                }

                AnimatedContent(
                    targetState = activeLang,
                    transitionSpec = {
                        (slideInVertically(
                            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                        ) { fullHeight -> fullHeight } +
                            androidx.compose.animation.scaleIn(
                                initialScale = 0.86f,
                                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                            ) +
                            fadeIn(tween(300)))
                            .togetherWith(
                                slideOutVertically(
                                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                                ) { fullHeight -> -fullHeight } +
                                    androidx.compose.animation.scaleOut(
                                        targetScale = 0.86f,
                                        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                                    ) +
                                    fadeOut(tween(240))
                            )
                    },
                    modifier = Modifier.weight(1f),
                    label = "trilingualDateFlip"
                ) { lang ->
                    val dateText = formatDateLine(calendar, lang)
                    val layoutDir = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                        Text(
                            text = dateText,
                            fontSize = if (lang == WatchDisplayLanguage.URDU) 9.sp else 8.6.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when (lang) {
                                WatchDisplayLanguage.ENGLISH -> Color(0xFFD6EEFF)
                                WatchDisplayLanguage.HINDI -> Color(0xFFFFD6EC)
                                WatchDisplayLanguage.URDU -> Color(0xFFD8F5FF)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            textAlign = if (lang.isRtl) TextAlign.End else TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .basicMarquee(iterations = Int.MAX_VALUE, velocity = 24.dp)
                        )
                    }
                }
            }
        }
    }
}
