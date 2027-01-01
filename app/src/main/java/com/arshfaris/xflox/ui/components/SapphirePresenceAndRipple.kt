package com.arshfaris.xflox.ui.components

import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val EmeraldOnlineGreen = Color(0xFF10B981)
val EmeraldOnlineBright = Color(0xFF34D399)
val SapphireGlassDeep = Color(0xFF061326)
val SapphireGlassCard = Color(0xCC0C213D)

/**
 * 5 Fluid Liquid-Glass Chat Themes selectable anytime from "Change Chat Theme 🎨"
 * inside the Chat header's three-dot menu (`⋮`).
 */
enum class LiquidChatTheme(
    val id: String,
    val displayName: String,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val headerFill: Color,
    val incomingStart: Color,
    val incomingEnd: Color,
    val incomingBorder: Color,
    val outgoingStart: Color,
    val outgoingEnd: Color,
    val outgoingBorder: Color,
    val sendGradStart: Color,
    val sendGradEnd: Color,
    val audioIconColor: Color,
    val videoIconColor: Color
) {
    SAPPHIRE_AURA(
        id = "sapphire_aura",
        displayName = "Sapphire Aura",
        bgTop = Color(0xFF040D1E),
        bgMid = Color(0xFF081B36),
        bgBottom = Color(0xFF030A18),
        glowPrimary = Color(0xFF00F5FF),
        glowSecondary = Color(0xFF8B5CF6),
        headerFill = Color(0xDB091A33),
        incomingStart = Color(0xCC0E223D),
        incomingEnd = Color(0xD809172B),
        incomingBorder = Color(0x8038BDF8),
        outgoingStart = Color(0xE60891B2),
        outgoingEnd = Color(0xE67C3AED),
        outgoingBorder = Color(0xCC00F5FF),
        sendGradStart = Color(0xFF00F5FF),
        sendGradEnd = Color(0xFFA855F7),
        audioIconColor = Color(0xFF00F5FF),
        videoIconColor = Color(0xFFFF2E93)
    ),
    AQUA_OCEAN(
        id = "aqua_ocean",
        displayName = "Aqua Ocean",
        bgTop = Color(0xFF021621),
        bgMid = Color(0xFF052B3B),
        bgBottom = Color(0xFF020F17),
        glowPrimary = Color(0xFF00E5FF),
        glowSecondary = Color(0xFF10B981),
        headerFill = Color(0xDB062838),
        incomingStart = Color(0xCC0A2E3F),
        incomingEnd = Color(0xD8051E2B),
        incomingBorder = Color(0x8022D3EE),
        outgoingStart = Color(0xE60284C7),
        outgoingEnd = Color(0xE60D9488),
        outgoingBorder = Color(0xCC67E8F9),
        sendGradStart = Color(0xFF00E5FF),
        sendGradEnd = Color(0xFF10B981),
        audioIconColor = Color(0xFF22D3EE),
        videoIconColor = Color(0xFF34D399)
    ),
    CYBER_NEON(
        id = "cyber_neon",
        displayName = "Cyber Neon",
        bgTop = Color(0xFF0B0520),
        bgMid = Color(0xFF150A35),
        bgBottom = Color(0xFF060312),
        glowPrimary = Color(0xFF00F5FF),
        glowSecondary = Color(0xFFFF007F),
        headerFill = Color(0xDB130A2E),
        incomingStart = Color(0xCC1C123B),
        incomingEnd = Color(0xD80E0822),
        incomingBorder = Color(0x8000F5FF),
        outgoingStart = Color(0xE606B6D4),
        outgoingEnd = Color(0xE6DB2777),
        outgoingBorder = Color(0xCCFF007F),
        sendGradStart = Color(0xFF00F5FF),
        sendGradEnd = Color(0xFFFF007F),
        audioIconColor = Color(0xFF00F5FF),
        videoIconColor = Color(0xFFFF007F)
    ),
    OBSIDIAN_GOLD(
        id = "obsidian_gold",
        displayName = "Obsidian Gold",
        bgTop = Color(0xFF0B0A07),
        bgMid = Color(0xFF1A140A),
        bgBottom = Color(0xFF050403),
        glowPrimary = Color(0xFFF5D06F),
        glowSecondary = Color(0xFFD97706),
        headerFill = Color(0xDB181209),
        incomingStart = Color(0xCC241C10),
        incomingEnd = Color(0xD8140F08),
        incomingBorder = Color(0x80F5D06F),
        outgoingStart = Color(0xE6854D0E),
        outgoingEnd = Color(0xE6452605),
        outgoingBorder = Color(0xCCFDE68A),
        sendGradStart = Color(0xFFFDE68A),
        sendGradEnd = Color(0xFFD97706),
        audioIconColor = Color(0xFFF5D06F),
        videoIconColor = Color(0xFFFB923C)
    ),
    AURORA_VIOLET(
        id = "aurora_violet",
        displayName = "Aurora Violet",
        bgTop = Color(0xFF110720),
        bgMid = Color(0xFF210E3A),
        bgBottom = Color(0xFF090314),
        glowPrimary = Color(0xFFC084FC),
        glowSecondary = Color(0xFFEC4899),
        headerFill = Color(0xDB1D0C33),
        incomingStart = Color(0xCC291445),
        incomingEnd = Color(0xD8160A29),
        incomingBorder = Color(0x80C084FC),
        outgoingStart = Color(0xE67E22CE),
        outgoingEnd = Color(0xE6BE185D),
        outgoingBorder = Color(0xCCE879F9),
        sendGradStart = Color(0xFFC084FC),
        sendGradEnd = Color(0xFFFF2E93),
        audioIconColor = Color(0xFF67E8F9),
        videoIconColor = Color(0xFFF472B6)
    );

    companion object {
        fun fromId(id: String?): LiquidChatTheme =
            entries.firstOrNull { it.id == id } ?: SAPPHIRE_AURA
    }
}

private const val CHAT_THEME_PREFS = "xflox_liquid_ui"

fun loadSavedLiquidChatTheme(context: Context, peerUid: String): LiquidChatTheme {
    val prefs = context.getSharedPreferences(CHAT_THEME_PREFS, Context.MODE_PRIVATE)
    val perChat = prefs.getString("chat_theme_$peerUid", null)
    val globalFallback = prefs.getString("chat_theme_default", LiquidChatTheme.SAPPHIRE_AURA.id)
    return LiquidChatTheme.fromId(perChat ?: globalFallback)
}

fun saveLiquidChatTheme(context: Context, peerUid: String, theme: LiquidChatTheme) {
    context.getSharedPreferences(CHAT_THEME_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString("chat_theme_$peerUid", theme.id)
        .putString("chat_theme_default", theme.id)
        .apply()
}

/**
 * Crisp emerald green `ONLINE` badge matching the Sapphire Frosted-Glass reference design.
 */
@Composable
fun OnlineEmeraldBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(999.dp), ambientColor = EmeraldOnlineGreen, spotColor = EmeraldOnlineBright)
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF059669), EmeraldOnlineGreen)))
            .border(0.8.dp, Color(0xFF6EE7B7), RoundedCornerShape(999.dp))
            .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = if (compact) 1.dp else 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "ONLINE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 7.sp else 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            ),
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Animated pulsing `•••• Typing...` badge used on Home avatars, Chat Inbox cards, and Chat Header.
 */
@Composable
fun PulsingTypingBadge(
    modifier: Modifier = Modifier,
    label: String = "Typing...",
    dotColor: Color = Color(0xFF00F5FF),
    compact: Boolean = false
) {
    val inf = rememberInfiniteTransition(label = "typingDots")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "typingPhase"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (compact) Color(0xE0061B30) else Color.Transparent)
            .then(
                if (compact) Modifier
                    .border(0.8.dp, dotColor.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        repeat(4) { i ->
            val bounce = 0.45f + 0.55f * ((sin(phase - i * 0.65f) + 1f) * 0.5f)
            Box(
                modifier = Modifier
                    .size(if (compact) 3.dp else 4.dp)
                    .graphicsLayer {
                        scaleX = bounce
                        scaleY = bounce
                        alpha = 0.4f + bounce * 0.6f
                    }
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = if (compact) "Typing" else label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 7.sp else 11.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = dotColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Glowing 4-point neon diamond-star `✦` vector glyph for the Chat Send button and Messages header.
 */
@Composable
fun DiamondStarSendGlyph(
    tint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = minOf(size.width, size.height) * 0.46f
        val inner = r * 0.28f
        val star = Path().apply {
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
        drawPath(path = star, color = tint)
    }
}

/**
 * Liquid-wave ambient glow rendered right above the chat composer when typing is active.
 */
@Composable
fun LiquidWaveTypingGlow(
    active: Boolean,
    primaryColor: Color = Color(0xFF00F5FF),
    secondaryColor: Color = Color(0xFFA855F7),
    modifier: Modifier = Modifier
) {
    if (!active) return
    val inf = rememberInfiniteTransition(label = "liquidTypingGlow")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glowWavePhase"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(0f, h)
            var x = 0f
            while (x <= w + 16f) {
                val y = h * 0.55f + sin(x * 0.03f + phase) * 6f
                lineTo(x, y)
                x += 16f
            }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = wave,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, primaryColor.copy(alpha = 0.28f), secondaryColor.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        val crest = Path().apply {
            var x = 0f
            moveTo(0f, h * 0.55f + sin(phase) * 6f)
            while (x <= w + 16f) {
                lineTo(x, h * 0.55f + sin(x * 0.03f + phase) * 6f)
                x += 16f
            }
        }
        drawPath(
            path = crest,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, primaryColor.copy(alpha = 0.85f), secondaryColor.copy(alpha = 0.85f), Color.Transparent)
            ),
            style = Stroke(width = 2.2f)
        )
    }
}

/**
 * Sapphire Frosted-Glass Search Bar radiating smooth concentric water-ripple waves
 * with floating micro-bubbles when tapped or typed into (`"Search friends or vibes..."`).
 */
@Composable
fun SapphireWaterRippleSearchBar(
    query: String,
    placeholder: String = "Search friends or vibes...",
    useCustomKeyboard: Boolean,
    isFocusedOrActive: Boolean,
    onQueryChange: (String) -> Unit,
    onTapActivate: () -> Unit,
    onToggleKeyboardMode: () -> Unit,
    onSearchAction: () -> Unit = {},
    testTag: String = "sapphire_search_input",
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "searchRipple")
    val ripplePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (query.isNotEmpty() || isFocusedOrActive) 1800 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripplePhase"
    )

    Box(modifier = modifier.fillMaxWidth()) {
        // Concentric water-ripple wave & floating micro-bubbles radiating behind the frosted search bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.Center)
        ) {
            val activeBoost = if (query.isNotEmpty() || isFocusedOrActive) 1f else 0.35f
            val cx = size.width * 0.54f
            val cy = size.height * 0.5f
            for (ring in 0..2) {
                val rp = (ripplePhase + ring * 0.33f) % 1f
                val radius = 26f + rp * (size.height * 1.15f)
                val alpha = (1f - rp) * 0.38f * activeBoost
                drawCircle(
                    color = Color(0xFF7DD3FC).copy(alpha = alpha),
                    radius = radius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.0f * (1f - rp * 0.5f))
                )
            }
            // Floating water micro-bubbles around the search glass
            for (b in 0..5) {
                val angle = b * (PI.toFloat() / 3f) + ripplePhase * 1.4f
                val bx = cx + cos(angle) * (46f + b * 14f)
                val by = cy + sin(angle) * (18f + (b % 3) * 8f)
                drawCircle(
                    color = Color(0xFFE0F7FF).copy(alpha = 0.25f * activeBoost),
                    radius = 2.5f + (b % 3) * 1.5f,
                    center = Offset(bx, by)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color(0xD8081B33),
            border = BorderStroke(
                width = if (isFocusedOrActive || query.isNotEmpty()) 1.4.dp else 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color(0xFF00F5FF).copy(alpha = if (isFocusedOrActive || query.isNotEmpty()) 0.95f else 0.55f),
                        Color(0xFFBAE6FD).copy(alpha = 0.6f),
                        Color(0xFF38BDF8).copy(alpha = 0.72f)
                    )
                )
            ),
            shadowElevation = if (isFocusedOrActive) 14.dp else 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(onClick = onTapActivate)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF00F5FF),
                    modifier = Modifier.size(21.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .clickable(onClick = onTapActivate),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9BB6D6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (useCustomKeyboard) {
                        Text(
                            text = query,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(Color(0xFF00F5FF)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("${testTag}_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = Color(0xFF9BB6D6),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleKeyboardMode,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("${testTag}_kb_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = if (useCustomKeyboard) "Switch to system keyboard" else "Use Liquid keyboard",
                        tint = if (useCustomKeyboard) Color(0xFF00F5FF) else Color(0xFF9BB6D6),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Horizontal `Online Now` strip matching the Sapphire Frosted-Glass Messages reference:
 * `+ New story/vibe` orb + active online users with glowing emerald ring + green `ONLINE` badge
 * (or pulsing `•••• Typing...` badge when typing to you).
 */
@Composable
fun ChatListOnlineNowRow(
    onlinePeers: List<UserProfile>,
    typingPeerUids: Set<String>,
    onNewStoryVibe: () -> Unit,
    onOpenPeerChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Online Now",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            ),
            color = Color(0xFFD8E8FF),
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 6.dp)
        ) {
            item(key = "online_new_vibe") {
                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clickable(onClick = onNewStoryVibe)
                        .testTag("online_new_story_vibe"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0xB80E223D))
                            .border(1.2.dp, Color(0x8838BDF8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New story or vibe",
                            tint = Color(0xFFD8E8FF),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "New vibe",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = Color(0xFFA8C1DF),
                        maxLines = 1
                    )
                }
            }
            items(onlinePeers.take(12), key = { "online_now_${it.uid}" }) { peer ->
                val isTyping = peer.uid in typingPeerUids
                Column(
                    modifier = Modifier
                        .width(66.dp)
                        .clickable { onOpenPeerChat(peer.uid) }
                        .testTag("online_now_peer_${peer.uid}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.size(width = 64.dp, height = 60.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = if (isTyping) Color(0xFF00F5FF) else EmeraldOnlineGreen,
                                    spotColor = if (isTyping) Color(0xFF00F5FF) else EmeraldOnlineBright
                                )
                                .clip(CircleShape)
                                .border(
                                    width = 2.2.dp,
                                    color = if (isTyping) Color(0xFF00F5FF) else EmeraldOnlineBright,
                                    shape = CircleShape
                                )
                                .padding(2.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            UserAvatar(
                                photoUrl = peer.photoUrl,
                                displayName = peer.displayName,
                                size = 50.dp
                            )
                        }
                        if (isTyping) {
                            PulsingTypingBadge(
                                compact = true,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 3.dp)
                            )
                        } else {
                            OnlineEmeraldBadge(
                                compact = true,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .offset(y = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = peer.displayName.substringBefore(" ").ifBlank { peer.handle },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color(0xFFEAF2FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Dialog presenting all 5 fluid liquid-glass chat themes (`Change Chat Theme 🎨`).
 */
@Composable
fun LiquidChatThemePickerDialog(
    currentTheme: LiquidChatTheme,
    onSelectTheme: (LiquidChatTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF071326),
        titleContentColor = TextPrimary,
        title = {
            Text(
                text = "Change Chat Theme 🎨",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidChatTheme.entries.forEach { candidate ->
                    val selected = candidate == currentTheme
                    Surface(
                        onClick = {
                            onSelectTheme(candidate)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = candidate.headerFill,
                        border = BorderStroke(
                            width = if (selected) 1.8.dp else 1.dp,
                            brush = Brush.horizontalGradient(listOf(candidate.outgoingStart, candidate.outgoingEnd))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("chat_theme_option_${candidate.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(candidate.outgoingStart, candidate.outgoingEnd)))
                                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                )
                                Text(
                                    text = candidate.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = candidate.glowPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color(0xFF00F5FF))
            }
        }
    )
}
