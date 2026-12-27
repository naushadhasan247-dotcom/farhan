package com.arshfaris.xflox.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.TextSecondary
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class AnimatedEmojiCategory(val label: String) {
    ISLAMIC_URDU("Islamic & Urdu"),
    STICKERS_3D("3D Stickers"),
    MUSICAL_BURST("Music & FX")
}

enum class AnimatedChatEmojiKind(
    val emoji: String,
    val label: String,
    val accent: Color,
    val burstEmojis: List<String>,
    val soundKey: String,
    val hapticPattern: LongArray,
    val category: AnimatedEmojiCategory = AnimatedEmojiCategory.MUSICAL_BURST,
    val isTextSticker: Boolean = false
) {
    // --- Islamic & Urdu Emojis + Greeting Stickers ---
    KAABA(
        emoji = "🕋",
        label = "Makka",
        accent = NeonGold,
        burstEmojis = listOf("🕋", "🕌", "✨", "🤲"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 40, 50, 40),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    MASJID(
        emoji = "🕌",
        label = "Madina",
        accent = NeonMint,
        burstEmojis = listOf("🕌", "🌙", "☪️", "✨"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    DUA_HANDS(
        emoji = "🤲",
        label = "Ameen",
        accent = Color(0xFF38BDF8),
        burstEmojis = listOf("🤲", "🌙", "✨", "🕋"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    TASBIH(
        emoji = "📿",
        label = "Tasbih",
        accent = NeonMint,
        burstEmojis = listOf("📿", "☪️", "✨", "💚"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 25, 35, 25),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    QURAN(
        emoji = "📖",
        label = "Quran",
        accent = NeonGold,
        burstEmojis = listOf("📖", "✨", "🌙", "💚"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    CRESCENT_STAR(
        emoji = "☪️",
        label = "Hilal",
        accent = NeonCyan,
        burstEmojis = listOf("☪️", "🌙", "⭐", "✨"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 30, 40, 30),
        category = AnimatedEmojiCategory.ISLAMIC_URDU
    ),
    URDU_SALAM(
        emoji = "السلام علیکم 🕌",
        label = "Salam",
        accent = NeonMint,
        burstEmojis = listOf("🕌", "🤲", "✨", "🌹"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 40, 50, 40),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),
    URDU_MASHAALLAH(
        emoji = "ماشاءاللہ ✨",
        label = "MashaAllah",
        accent = NeonGold,
        burstEmojis = listOf("✨", "🌙", "💖", "🌹"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),
    URDU_INSHAALLAH(
        emoji = "ان شاء اللہ 🤲",
        label = "InshaAllah",
        accent = NeonCyan,
        burstEmojis = listOf("🤲", "🌙", "✨", "💚"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),
    URDU_SUBHANALLAH(
        emoji = "سبحان اللہ 🕋",
        label = "SubhanAllah",
        accent = NeonGold,
        burstEmojis = listOf("🕋", "✨", "🌙", "💎"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 40, 50, 40),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),
    URDU_ALHAMDULILLAH(
        emoji = "الحمدللہ 💚",
        label = "Alhamdulillah",
        accent = NeonMint,
        burstEmojis = listOf("🤲", "💚", "✨", "🌸"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 45, 35),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),
    URDU_JUMMA(
        emoji = "جمعہ مبارک 🌙",
        label = "Jumma",
        accent = NeonMagenta,
        burstEmojis = listOf("🕌", "🌙", "🌹", "✨"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 45, 55, 45),
        category = AnimatedEmojiCategory.ISLAMIC_URDU,
        isTextSticker = true
    ),

    // --- 3D Animated Motion Stickers ---
    STICKER_3D_HEART(
        emoji = "💖",
        label = "3D Love",
        accent = Color(0xFFFF4D8D),
        burstEmojis = listOf("💖", "💘", "✨", "❤️"),
        soundKey = "heartbeat",
        hapticPattern = longArrayOf(0, 45, 70, 55),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),
    STICKER_3D_CROWN(
        emoji = "👑",
        label = "3D Crown",
        accent = NeonGold,
        burstEmojis = listOf("👑", "✨", "💛", "💎"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 40, 50, 40),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),
    STICKER_3D_NOOR(
        emoji = "🌙",
        label = "3D Noor",
        accent = NeonCyan,
        burstEmojis = listOf("🌙", "🕋", "🕌", "✨"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 40, 50, 40),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),
    STICKER_3D_FIRE(
        emoji = "🔥",
        label = "3D Blaze",
        accent = NeonOrange,
        burstEmojis = listOf("🔥", "⚡", "💥", "🧡"),
        soundKey = "fire",
        hapticPattern = longArrayOf(0, 55, 35, 45),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),
    STICKER_3D_ROCKET(
        emoji = "🚀",
        label = "3D Boost",
        accent = Color(0xFF38BDF8),
        burstEmojis = listOf("🚀", "⚡", "🌌", "✨"),
        soundKey = "synth",
        hapticPattern = longArrayOf(0, 35, 45, 55),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),
    STICKER_3D_LAUGH(
        emoji = "🤣",
        label = "3D Haha",
        accent = NeonGold,
        burstEmojis = listOf("🤣", "😂", "✨", "🎉"),
        soundKey = "drum",
        hapticPattern = longArrayOf(0, 30, 30, 45),
        category = AnimatedEmojiCategory.STICKERS_3D
    ),

    // --- Classic Musical & Burst ---
    BEATING_HEART(
        emoji = "❤️",
        label = "Heart",
        accent = Color(0xFFFF3366),
        burstEmojis = listOf("❤️", "💗", "💖"),
        soundKey = "heartbeat",
        hapticPattern = longArrayOf(0, 45, 70, 55)
    ),
    SPARKLING_HEART(
        emoji = "💖",
        label = "Sparkle",
        accent = Color(0xFFFF55AA),
        burstEmojis = listOf("💖", "💕", "✨"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 35, 50, 35)
    ),
    LOVE_BURST(
        emoji = "😍",
        label = "Love Burst",
        accent = NeonMagenta,
        burstEmojis = listOf("😍", "❤️", "💘", "💞"),
        soundKey = "sparkle",
        hapticPattern = longArrayOf(0, 40, 40, 40, 40, 60)
    ),
    FIRE(
        emoji = "🔥",
        label = "Fire",
        accent = NeonOrange,
        burstEmojis = listOf("🔥", "⚡", "💥"),
        soundKey = "fire",
        hapticPattern = longArrayOf(0, 60, 35, 45)
    ),
    KISS(
        emoji = "💋",
        label = "Kiss",
        accent = Color(0xFFFF4D8D),
        burstEmojis = listOf("💋", "💖", "😘"),
        soundKey = "chime",
        hapticPattern = longArrayOf(0, 50, 60, 35)
    ),
    GUITAR(
        emoji = "🎸",
        label = "Guitar",
        accent = NeonCyan,
        burstEmojis = listOf("🎸", "🎵", "🎶", "⚡"),
        soundKey = "guitar",
        hapticPattern = longArrayOf(0, 30, 40, 30)
    ),
    HEADPHONES(
        emoji = "🎧",
        label = "Vibe",
        accent = NeonMint,
        burstEmojis = listOf("🎧", "🎵", "🎶", "✨"),
        soundKey = "synth",
        hapticPattern = longArrayOf(0, 35, 45, 35)
    ),
    DRUMS(
        emoji = "🥁",
        label = "Beat",
        accent = NeonGold,
        burstEmojis = listOf("🥁", "🔥", "🎶", "💥"),
        soundKey = "drum",
        hapticPattern = longArrayOf(0, 55, 55, 55, 55, 70)
    )
}

/**
 * Built-in zero-asset SoundPool synthesizer generating crisp offline WAV effects
 * for beating hearts, fire, kisses, guitar plucks, synth chords, and drum beats.
 */
object ChatEmojiSoundEngine {
    @Volatile
    private var soundPool: SoundPool? = null
    private val loadedIds = mutableMapOf<String, Int>()
    private val lock = Any()

    private fun ensureInitialized(context: Context): SoundPool? {
        val existing = soundPool
        if (existing != null) return existing
        return synchronized(lock) {
            soundPool ?: runCatching {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val sp = SoundPool.Builder()
                    .setMaxStreams(4)
                    .setAudioAttributes(attrs)
                    .build()
                val cacheDir = File(context.applicationContext.cacheDir, "xflox_emoji_sfx").apply {
                    mkdirs()
                }
                val specs = mapOf(
                    "heartbeat" to synthesizeHeartbeatWav(),
                    "sparkle" to synthesizeToneBurstWav(listOf(880.0, 1174.66, 1567.98), 0.24),
                    "chime" to synthesizeToneBurstWav(listOf(659.25, 987.77, 1318.51), 0.26),
                    "fire" to synthesizeFireWhooshWav(),
                    "guitar" to synthesizePluckWav(329.63, 0.36),
                    "synth" to synthesizeToneBurstWav(listOf(261.63, 329.63, 392.0, 523.25), 0.34),
                    "drum" to synthesizeDrumBeatWav()
                )
                specs.forEach { (key, bytes) ->
                    val f = File(cacheDir, "$key.wav")
                    if (!f.exists() || f.length() != bytes.size.toLong()) {
                        FileOutputStream(f).use { it.write(bytes) }
                    }
                    loadedIds[key] = sp.load(f.absolutePath, 1)
                }
                soundPool = sp
                sp
            }.getOrNull()
        }
    }

    fun playFeedback(context: Context, kind: AnimatedChatEmojiKind) {
        runCatching {
            val sp = ensureInitialized(context)
            val sid = loadedIds[kind.soundKey]
            if (sp != null && sid != null && sid > 0) {
                sp.play(sid, 0.42f, 0.42f, 1, 0, 1.0f)
            }
        }
        runCatching {
            val appCtx = context.applicationContext
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(kind.hapticPattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(kind.hapticPattern, -1)
                }
            }
        }
    }

    private const val SAMPLE_RATE = 22_050

    private fun wrapWav(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val buf = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray())
        buf.putInt(36 + dataSize)
        buf.put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray())
        buf.putInt(16)
        buf.putShort(1) // PCM
        buf.putShort(1) // Mono
        buf.putInt(SAMPLE_RATE)
        buf.putInt(SAMPLE_RATE * 2)
        buf.putShort(2)
        buf.putShort(16)
        buf.put("data".toByteArray())
        buf.putInt(dataSize)
        samples.forEach { buf.putShort(it) }
        return buf.array()
    }

    private fun synthesizeHeartbeatWav(): ByteArray {
        val n = (SAMPLE_RATE * 0.36).toInt()
        val s = ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val lub = if (t < 0.12) sin(2 * PI * 68.0 * t) * exp(-28.0 * t) else 0.0
            val dubT = t - 0.15
            val dub = if (dubT >= 0.0 && dubT < 0.14) sin(2 * PI * 54.0 * dubT) * exp(-24.0 * dubT) * 0.85 else 0.0
            ((lub + dub) * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return wrapWav(s)
    }

    private fun synthesizeToneBurstWav(freqs: List<Double>, durationSec: Double): ByteArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val s = ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            var acc = 0.0
            freqs.forEachIndexed { idx, f ->
                val delay = idx * 0.035
                if (t >= delay) {
                    val lt = t - delay
                    acc += sin(2 * PI * f * lt) * exp(-10.0 * lt)
                }
            }
            ((acc / freqs.size.coerceAtLeast(1)) * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return wrapWav(s)
    }

    private fun synthesizeFireWhooshWav(): ByteArray {
        val n = (SAMPLE_RATE * 0.25).toInt()
        var seed = 1337L
        val s = ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            val noise = ((seed.toDouble() / 0x7fffffffL) * 2.0 - 1.0)
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0)
            val lowTone = sin(2 * PI * (120.0 + t * 240.0) * t) * 0.35
            ((noise * 0.45 + lowTone) * env * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return wrapWav(s)
    }

    private fun synthesizePluckWav(baseFreq: Double, durationSec: Double): ByteArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val s = ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val wave = sin(2 * PI * baseFreq * t) * 0.6 +
                sin(2 * PI * baseFreq * 2.0 * t) * 0.25 +
                sin(2 * PI * baseFreq * 3.0 * t) * 0.15
            val env = exp(-7.5 * t)
            (wave * env * 20000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return wrapWav(s)
    }

    private fun synthesizeDrumBeatWav(): ByteArray {
        val n = (SAMPLE_RATE * 0.30).toInt()
        val s = ShortArray(n) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val hit1 = if (t < 0.12) sin(2 * PI * (150.0 * exp(-18.0 * t) + 52.0) * t) * exp(-22.0 * t) else 0.0
            val t2 = t - 0.14
            val hit2 = if (t2 >= 0.0 && t2 < 0.14) sin(2 * PI * (140.0 * exp(-16.0 * t2) + 48.0) * t2) * exp(-20.0 * t2) * 0.9 else 0.0
            ((hit1 + hit2) * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return wrapWav(s)
    }
}

/**
 * Interactive Animated, Islamic/Urdu & 3D Stickers Emoji Tray displayed cleanly above the chat composer bar.
 */
@Composable
fun ChatAnimatedEmojiTray(
    visible: Boolean,
    onEmojiTap: (AnimatedChatEmojiKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCategory = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(AnimatedEmojiCategory.ISLAMIC_URDU)
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(200)) { it / 2 } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(160)) { it / 2 } + fadeOut(tween(140)),
        modifier = modifier
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "chat_emoji_pulse")
        val heartPulse by pulseTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.16f,
            animationSpec = infiniteRepeatable(
                animation = tween(560, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "heart_pulse"
        )
        val sticker3DFlip by pulseTransition.animateFloat(
            initialValue = -16f,
            targetValue = 16f,
            animationSpec = infiniteRepeatable(
                animation = tween(920, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sticker_3d_flip"
        )
        val sticker3DBounce by pulseTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(680, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sticker_3d_bounce"
        )

        val visibleItems = androidx.compose.runtime.remember(selectedCategory.value) {
            AnimatedChatEmojiKind.entries.filter { it.category == selectedCategory.value }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("chat_animated_emoji_tray"),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xE80A1120),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.55f), NeonMagenta.copy(alpha = 0.55f)))
            ),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(AnimatedEmojiCategory.entries) { category ->
                        val isSelected = selectedCategory.value == category
                        Surface(
                            onClick = { selectedCategory.value = category },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) NeonCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NeonCyan else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("emoji_tab_${category.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) NeonCyan else TextSecondary
                                )
                            }
                        }
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleItems) { kind ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onEmojiTap(kind) }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .heightIn(min = 48.dp)
                                .testTag("animated_emoji_${kind.name.lowercase()}")
                        ) {
                            if (kind.isTextSticker) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = kind.accent.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, kind.accent.copy(alpha = 0.65f)),
                                    modifier = Modifier.heightIn(min = 46.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = kind.emoji,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                val is3D = kind.category == AnimatedEmojiCategory.STICKERS_3D
                                Surface(
                                    shape = CircleShape,
                                    color = kind.accent.copy(alpha = if (is3D) 0.24f else 0.16f),
                                    border = BorderStroke(
                                        width = if (is3D) 1.5.dp else 1.dp,
                                        color = kind.accent.copy(alpha = if (is3D) 0.85f else 0.55f)
                                    ),
                                    shadowElevation = if (is3D) 8.dp else 0.dp,
                                    modifier = Modifier
                                        .size(if (is3D) 52.dp else 46.dp)
                                        .graphicsLayer {
                                            if (is3D) {
                                                rotationY = sticker3DFlip
                                                translationY = sticker3DBounce
                                                cameraDistance = 12f * density
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = kind.emoji,
                                            fontSize = if (is3D) 26.sp else 22.sp,
                                            modifier = Modifier.graphicsLayer {
                                                if (kind == AnimatedChatEmojiKind.BEATING_HEART ||
                                                    kind == AnimatedChatEmojiKind.SPARKLING_HEART ||
                                                    is3D
                                                ) {
                                                    scaleX = heartPulse
                                                    scaleY = heartPulse
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            Text(
                                text = kind.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
