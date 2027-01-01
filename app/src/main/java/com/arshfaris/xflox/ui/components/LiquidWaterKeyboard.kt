package com.arshfaris.xflox.ui.components

import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3 Switchable 3D Liquid Water-Droplet Keyboard Themes for X Flox Chat & Search.
 */
enum class LiquidKeyboardTheme(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val bgTop: Color,
    val bgBottom: Color,
    val waveColor1: Color,
    val waveColor2: Color,
    val keyFillTop: Color,
    val keyFillBottom: Color,
    val keyBorderTop: Color,
    val keyBorderBottom: Color,
    val accentColor: Color,
    val rippleColor: Color,
    val keyTextColor: Color,
    val actionGradStart: Color,
    val actionGradEnd: Color
) {
    AQUA_SPLASH(
        id = "aqua_splash",
        displayName = "Aqua Splash Liquid",
        shortLabel = "Aqua",
        bgTop = Color(0xFF041A2E),
        bgBottom = Color(0xFF020C18),
        waveColor1 = Color(0xFF00E5FF),
        waveColor2 = Color(0xFF0284C7),
        keyFillTop = Color(0x4567E8F9),
        keyFillBottom = Color(0x2E0E4D73),
        keyBorderTop = Color(0xCCE0F7FF),
        keyBorderBottom = Color(0x7000E5FF),
        accentColor = Color(0xFF00F5FF),
        rippleColor = Color(0xFF7DD3FC),
        keyTextColor = Color(0xFFF0FDFF),
        actionGradStart = Color(0xFF00F5FF),
        actionGradEnd = Color(0xFF0EA5E9)
    ),
    NEON_CYBER(
        id = "neon_cyber",
        displayName = "Neon Cyber Pulse",
        shortLabel = "Cyber",
        bgTop = Color(0xFF0B0724),
        bgBottom = Color(0xFF050412),
        waveColor1 = Color(0xFFFF007F),
        waveColor2 = Color(0xFF00F5FF),
        keyFillTop = Color(0x3838BDF8),
        keyFillBottom = Color(0x38701A75),
        keyBorderTop = Color(0xCC00F5FF),
        keyBorderBottom = Color(0xAAFF007F),
        accentColor = Color(0xFFFF2E93),
        rippleColor = Color(0xFF00F5FF),
        keyTextColor = Color(0xFFFFFFFF),
        actionGradStart = Color(0xFF00F5FF),
        actionGradEnd = Color(0xFFFF007F)
    ),
    MIDNIGHT_GOLD(
        id = "midnight_gold",
        displayName = "Midnight Obsidian Gold",
        shortLabel = "Gold",
        bgTop = Color(0xFF14110A),
        bgBottom = Color(0xFF060504),
        waveColor1 = Color(0xFFF5D06F),
        waveColor2 = Color(0xFFD97706),
        keyFillTop = Color(0x3D4A3A1E),
        keyFillBottom = Color(0x4D17130C),
        keyBorderTop = Color(0xCCFFE8A3),
        keyBorderBottom = Color(0x88D97706),
        accentColor = Color(0xFFF5D06F),
        rippleColor = Color(0xFFFBBF24),
        keyTextColor = Color(0xFFFFFBEB),
        actionGradStart = Color(0xFFFDE68A),
        actionGradEnd = Color(0xFFD97706)
    );

    companion object {
        fun fromId(id: String?): LiquidKeyboardTheme =
            entries.firstOrNull { it.id == id } ?: AQUA_SPLASH
    }
}

private const val PREF_NAME = "xflox_liquid_ui"
private const val KEY_KEYBOARD_THEME = "liquid_keyboard_theme_id"

fun loadSavedLiquidKeyboardTheme(context: Context): LiquidKeyboardTheme {
    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return LiquidKeyboardTheme.fromId(prefs.getString(KEY_KEYBOARD_THEME, LiquidKeyboardTheme.AQUA_SPLASH.id))
}

fun saveLiquidKeyboardTheme(context: Context, theme: LiquidKeyboardTheme) {
    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_KEYBOARD_THEME, theme.id)
        .apply()
}

private val HINDI_ENGLISH_LEXICON = listOf(
    "ho", "hai", "to", "kya", "bhai", "yaar", "haan", "nahi", "theek", "aaj",
    "kal", "abhi", "kar", "karo", "mera", "tera", "tum", "main", "hum", "bhi",
    "sab", "bahut", "mast", "badiya", "chalo", "milte", "sun", "bolo", "dekh", "love",
    "good", "nice", "cool", "hey", "hello", "bro", "thanks", "thank", "you", "ok",
    "okay", "please", "sorry", "call", "video", "reel", "post", "story", "photo", "send",
    "awesome", "fire", "vibe", "glow", "filter", "night", "morning", "friends", "online", "typing",
    "suno", "batao", "kaise", "kaisa", "kahan", "kab", "kyun", "acha", "accha", "shukriya"
)

/**
 * Lightweight smart Hindi/English (Hinglish + English) word prediction pills along the keyboard top row.
 */
fun predictHindiEnglishWords(currentText: String): List<String> {
    val trailing = currentText.substringAfterLast(' ').trim().lowercase()
    if (trailing.isEmpty()) {
        return listOf("ho", "hai", "to", "kya", "bhai", "hey")
    }
    val matches = HINDI_ENGLISH_LEXICON.filter { it.startsWith(trailing) && it != trailing }
    val fallback = listOf("ho", "hai", "to", "kya", "nice", "mast")
    return (matches + fallback).distinct().take(4)
}

private data class SplashRipple(
    val id: Long,
    val centerXFraction: Float,
    val centerYFraction: Float,
    val color: Color
)

/**
 * Custom ultra-responsive 3D Liquid Water-Droplet In-App Keyboard with:
 * - 3 switchable themes (`Aqua Splash Liquid`, `Neon Cyber Pulse`, `Midnight Obsidian Gold`)
 * - Animated crashing liquid wave backdrop
 * - 3D translucent water-droplet glass keys with specular highlight
 * - Realistic expanding water-ripple splash animation on every press
 * - Soft haptic feedback
 * - Smart Hindi/English word prediction pills (`ho`, `hai`, `to`)
 * - Quick toggle button to switch back to the system keyboard anytime
 */
@Composable
fun LiquidWaterDropletKeyboard(
    visible: Boolean,
    text: String,
    actionLabel: String = "✦",
    onTextChange: (String) -> Unit,
    onActionClick: () -> Unit,
    onSwitchToSystemKeyboard: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var theme by remember { mutableStateOf(loadSavedLiquidKeyboardTheme(context)) }
    var showThemeStrip by remember { mutableStateOf(false) }
    var isUpperCase by remember { mutableStateOf(false) }
    var symbolMode by remember { mutableIntStateOf(0) } // 0 = ABC, 1 = 123, 2 = Emoji
    val activeRipples = remember { mutableStateListOf<SplashRipple>() }

    val inf = rememberInfiniteTransition(label = "liquidKbWave")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kbWavePhase"
    )

    val predictions = remember(text) { predictHindiEnglishWords(text) }

    fun spawnRipple(xFrac: Float, yFrac: Float) {
        val ripple = SplashRipple(
            id = System.nanoTime(),
            centerXFraction = xFrac,
            centerYFraction = yFrac,
            color = theme.rippleColor
        )
        activeRipples.add(ripple)
        if (activeRipples.size > 6) activeRipples.removeAt(0)
    }

    fun performKeyHaptic() {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
            .onFailure { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }

    fun applyPrediction(word: String) {
        performKeyHaptic()
        val lastSpace = text.lastIndexOf(' ')
        val updated = if (lastSpace == -1) "$word " else "${text.substring(0, lastSpace + 1)}$word "
        onTextChange(updated)
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(180)),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(150)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            theme.accentColor.copy(alpha = 0.72f),
                            theme.waveColor2.copy(alpha = 0.65f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
                .testTag("liquid_water_keyboard")
        ) {
            // Animated liquid crashing wave backdrop + splash ripple overlays
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { clip = true }
            ) {
                val w = size.width
                val h = size.height

                // Back liquid wave
                val wave1 = Path().apply {
                    moveTo(0f, h)
                    var x = 0f
                    while (x <= w + 24f) {
                        val y = h * 0.34f + sin(x * 0.015f + wavePhase) * 22f
                        lineTo(x, y)
                        x += 24f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wave1, color = theme.waveColor2.copy(alpha = 0.16f))

                // Front crashing wave crest
                val wave2 = Path().apply {
                    moveTo(0f, h)
                    var x = 0f
                    while (x <= w + 24f) {
                        val y = h * 0.56f + cos(x * 0.018f - wavePhase * 1.25f) * 18f
                        lineTo(x, y)
                        x += 24f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wave2, color = theme.waveColor1.copy(alpha = 0.14f))

                // Subtle floating specular water droplets in background
                for (i in 0..7) {
                    val bx = ((i * 137f + sin(wavePhase + i) * 18f) % w).let { if (it < 0) it + w else it }
                    val by = ((i * 71f + cos(wavePhase * 0.8f + i) * 14f) % h).let { if (it < 0) it + h else it }
                    drawCircle(
                        color = theme.rippleColor.copy(alpha = 0.14f),
                        radius = 4f + (i % 3) * 3f,
                        center = Offset(bx, by)
                    )
                }
            }

            // Key-press concentric water-ripple splash animation layer
            activeRipples.forEach { ripple ->
                SplashRippleBurst(
                    ripple = ripple,
                    onFinished = { activeRipples.remove(ripple) },
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Top Row: Smart Hindi/English Prediction Pills + 🎨 Theme Switcher + System Keyboard Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(predictions) { word ->
                            Surface(
                                onClick = { applyPrediction(word) },
                                shape = RoundedCornerShape(999.dp),
                                color = theme.keyFillTop,
                                border = BorderStroke(0.8.dp, theme.keyBorderTop.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .testTag("kb_predict_$word")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = theme.keyTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // 3-Theme Keyboard Switcher Pill (🎨 Theme)
                    Surface(
                        onClick = {
                            performKeyHaptic()
                            showThemeStrip = !showThemeStrip
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (showThemeStrip) theme.accentColor.copy(alpha = 0.25f) else theme.keyFillBottom,
                        border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .testTag("kb_theme_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Switch keyboard theme",
                                tint = theme.accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = theme.keyTextColor,
                                maxLines = 1
                            )
                        }
                    }

                    // Toggle to native Android System Keyboard anytime
                    Surface(
                        onClick = {
                            performKeyHaptic()
                            onSwitchToSystemKeyboard()
                        },
                        shape = CircleShape,
                        color = theme.keyFillBottom,
                        border = BorderStroke(0.9.dp, theme.keyBorderTop.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("kb_system_toggle_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = "Use system keyboard",
                                tint = theme.keyTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Hide / collapse keyboard
                    Surface(
                        onClick = {
                            performKeyHaptic()
                            onHide()
                        },
                        shape = CircleShape,
                        color = theme.keyFillBottom,
                        border = BorderStroke(0.9.dp, theme.keyBorderTop.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("kb_hide_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Hide keyboard",
                                tint = theme.keyTextColor.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Inline 3-Theme Switcher Strip when expanded
                AnimatedVisibility(visible = showThemeStrip) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiquidKeyboardTheme.entries.forEach { candidate ->
                            val selected = candidate == theme
                            Surface(
                                onClick = {
                                    performKeyHaptic()
                                    theme = candidate
                                    saveLiquidKeyboardTheme(context, candidate)
                                    spawnRipple(0.5f, 0.25f)
                                    showThemeStrip = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) candidate.accentColor.copy(alpha = 0.26f) else Color(0x66060A14),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.9.dp,
                                    color = if (selected) candidate.accentColor else candidate.accentColor.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 38.dp)
                                    .testTag("kb_theme_${candidate.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(candidate.actionGradStart, candidate.actionGradEnd)))
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = candidate.displayName.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (selected) candidate.accentColor else Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                when (symbolMode) {
                    2 -> {
                        val emojiRows = listOf(
                            listOf("😀", "😂", "😍", "🔥", "✨", "❤️", "🥳", "😎"),
                            listOf("🙌", "💯", "👑", "💎", "🎵", "💧", "🌊", "🤩"),
                            listOf("👍", "🙏", "🤗", "😘", "🥺", "🤣", "🎉", "⭐")
                        )
                        emojiRows.forEachIndexed { rowIdx, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                row.forEachIndexed { colIdx, emoji ->
                                    DropletKey(
                                        label = emoji,
                                        theme = theme,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        fontSize = 20,
                                        onClick = {
                                            performKeyHaptic()
                                            spawnRipple((colIdx + 0.5f) / row.size, 0.35f + rowIdx * 0.2f)
                                            onTextChange(text + emoji)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        val rows = listOf(
                            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                            listOf("@", "#", "₹", "_", "&", "-", "+", "(", ")", "/"),
                            listOf("*", "\"", "'", ":", ";", "!", "?")
                        )
                        rows.forEachIndexed { rowIdx, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (rowIdx == 2) {
                                    DropletKey(
                                        label = "ABC",
                                        theme = theme,
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(44.dp),
                                        fontSize = 12,
                                        onClick = {
                                            performKeyHaptic()
                                            symbolMode = 0
                                        }
                                    )
                                }
                                row.forEachIndexed { colIdx, key ->
                                    DropletKey(
                                        label = key,
                                        theme = theme,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        onClick = {
                                            performKeyHaptic()
                                            spawnRipple((colIdx + 0.5f) / row.size, 0.32f + rowIdx * 0.2f)
                                            onTextChange(text + key)
                                        }
                                    )
                                }
                                if (rowIdx == 2) {
                                    DropletIconKey(
                                        icon = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        theme = theme,
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(44.dp),
                                        onClick = {
                                            performKeyHaptic()
                                            if (text.isNotEmpty()) onTextChange(text.dropLast(1))
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        val row1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
                        val row2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
                        val row3 = listOf("z", "x", "c", "v", "b", "n", "m")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                        ) {
                            row1.forEachIndexed { colIdx, ch ->
                                val label = if (isUpperCase) ch.uppercase() else ch
                                DropletKey(
                                    label = label,
                                    theme = theme,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    onClick = {
                                        performKeyHaptic()
                                        spawnRipple((colIdx + 0.5f) / row1.size, 0.30f)
                                        onTextChange(text + label)
                                        if (isUpperCase) isUpperCase = false
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                        ) {
                            row2.forEachIndexed { colIdx, ch ->
                                val label = if (isUpperCase) ch.uppercase() else ch
                                DropletKey(
                                    label = label,
                                    theme = theme,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    onClick = {
                                        performKeyHaptic()
                                        spawnRipple((colIdx + 0.5f) / row2.size, 0.48f)
                                        onTextChange(text + label)
                                        if (isUpperCase) isUpperCase = false
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DropletIconKey(
                                icon = Icons.Rounded.KeyboardCapslock,
                                contentDescription = "Shift",
                                theme = theme,
                                active = isUpperCase,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(44.dp),
                                onClick = {
                                    performKeyHaptic()
                                    isUpperCase = !isUpperCase
                                    spawnRipple(0.08f, 0.68f)
                                }
                            )
                            row3.forEachIndexed { colIdx, ch ->
                                val label = if (isUpperCase) ch.uppercase() else ch
                                DropletKey(
                                    label = label,
                                    theme = theme,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    onClick = {
                                        performKeyHaptic()
                                        spawnRipple(0.18f + (colIdx + 0.5f) / 10f, 0.68f)
                                        onTextChange(text + label)
                                        if (isUpperCase) isUpperCase = false
                                    }
                                )
                            }
                            DropletIconKey(
                                icon = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Backspace",
                                theme = theme,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .height(44.dp)
                                    .testTag("kb_backspace_key"),
                                onClick = {
                                    performKeyHaptic()
                                    spawnRipple(0.92f, 0.68f)
                                    if (text.isNotEmpty()) onTextChange(text.dropLast(1))
                                }
                            )
                        }
                    }
                }

                // Bottom row: ?123 • Emoji • Liquid Spacebar • Period • Glowing ✦ Action Key
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DropletKey(
                        label = if (symbolMode == 1) "ABC" else "123",
                        theme = theme,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp),
                        fontSize = 12,
                        onClick = {
                            performKeyHaptic()
                            symbolMode = if (symbolMode == 1) 0 else 1
                            spawnRipple(0.08f, 0.88f)
                        }
                    )
                    DropletIconKey(
                        icon = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Emoji",
                        theme = theme,
                        active = symbolMode == 2,
                        modifier = Modifier
                            .weight(1.05f)
                            .height(44.dp),
                        onClick = {
                            performKeyHaptic()
                            symbolMode = if (symbolMode == 2) 0 else 2
                            spawnRipple(0.22f, 0.88f)
                        }
                    )
                    DropletKey(
                        label = "X FLOX • ${theme.shortLabel}",
                        theme = theme,
                        modifier = Modifier
                            .weight(4.1f)
                            .height(44.dp)
                            .testTag("kb_space_key"),
                        fontSize = 11,
                        subtleText = true,
                        onClick = {
                            performKeyHaptic()
                            spawnRipple(0.50f, 0.88f)
                            onTextChange("$text ")
                        }
                    )
                    DropletKey(
                        label = ".",
                        theme = theme,
                        modifier = Modifier
                            .weight(0.95f)
                            .height(44.dp),
                        fontSize = 18,
                        onClick = {
                            performKeyHaptic()
                            spawnRipple(0.76f, 0.88f)
                            onTextChange("$text.")
                        }
                    )
                    Surface(
                        onClick = {
                            performKeyHaptic()
                            spawnRipple(0.92f, 0.88f)
                            onActionClick()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(theme.actionGradStart, theme.actionGradEnd)))
                            .testTag("kb_action_key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = if (theme == LiquidKeyboardTheme.MIDNIGHT_GOLD) Color(0xFF1A1204) else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DropletKey(
    label: String,
    theme: LiquidKeyboardTheme,
    modifier: Modifier = Modifier,
    fontSize: Int = 17,
    subtleText: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = if (pressed) 0.92f else 1f
                scaleY = if (pressed) 0.92f else 1f
            }
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.verticalGradient(
                    if (pressed) {
                        listOf(theme.accentColor.copy(alpha = 0.52f), theme.waveColor2.copy(alpha = 0.45f))
                    } else {
                        listOf(theme.keyFillTop, theme.keyFillBottom)
                    }
                )
            )
            .border(
                width = if (pressed) 1.3.dp else 0.85.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        if (pressed) Color.White else theme.keyBorderTop,
                        theme.keyBorderBottom
                    )
                ),
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // 3D specular water-droplet top bubble reflection
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.5.dp, start = 4.dp, end = 4.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = if (pressed) 0.52f else 0.24f), Color.Transparent)
                    )
                )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = fontSize.sp,
                fontWeight = if (subtleText) FontWeight.Medium else FontWeight.SemiBold
            ),
            color = if (subtleText) theme.keyTextColor.copy(alpha = 0.72f) else theme.keyTextColor,
            maxLines = 1
        )
    }
}

@Composable
private fun DropletIconKey(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    theme: LiquidKeyboardTheme,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = if (pressed) 0.92f else 1f
                scaleY = if (pressed) 0.92f else 1f
            }
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.verticalGradient(
                    if (pressed || active) {
                        listOf(theme.accentColor.copy(alpha = 0.45f), theme.waveColor2.copy(alpha = 0.35f))
                    } else {
                        listOf(theme.keyFillTop.copy(alpha = 0.72f), theme.keyFillBottom)
                    }
                )
            )
            .border(
                width = if (pressed || active) 1.2.dp else 0.85.dp,
                brush = Brush.verticalGradient(listOf(theme.keyBorderTop, theme.keyBorderBottom)),
                shape = RoundedCornerShape(13.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) theme.accentColor else theme.keyTextColor,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SplashRippleBurst(
    ripple: SplashRipple,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = remember(ripple.id) { Animatable(0f) }
    LaunchedEffect(ripple.id) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 520, easing = LinearEasing))
        onFinished()
    }
    val p = progress.value
    Canvas(modifier = modifier) {
        val cx = size.width * ripple.centerXFraction
        val cy = size.height * ripple.centerYFraction
        val maxR = size.width * 0.24f
        val alpha = (1f - p).coerceIn(0f, 1f)

        // Outer concentric water ripple ring
        drawCircle(
            color = ripple.color.copy(alpha = alpha * 0.65f),
            radius = 12f + maxR * p,
            center = Offset(cx, cy),
            style = Stroke(width = 3.2f * (1f - p * 0.6f))
        )
        // Inner splash echo ring
        if (p > 0.14f) {
            val ip = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = (1f - ip) * 0.55f),
                radius = 6f + maxR * 0.62f * ip,
                center = Offset(cx, cy),
                style = Stroke(width = 2.0f)
            )
        }
        // Tiny water splash droplets flying radially outward
        for (i in 0..5) {
            val angle = i * (PI.toFloat() / 3f) + 0.3f
            val dist = 10f + maxR * 0.72f * p
            drawCircle(
                color = ripple.color.copy(alpha = alpha * 0.8f),
                radius = (3.5f * (1f - p * 0.6f)).coerceAtLeast(1f),
                center = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist)
            )
        }
    }
}
