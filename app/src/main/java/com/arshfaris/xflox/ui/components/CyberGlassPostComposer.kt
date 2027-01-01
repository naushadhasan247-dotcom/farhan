package com.arshfaris.xflox.ui.components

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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.arshfaris.xflox.data.LocationPlace
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private val CyberObsidianBg = Color(0xFF060913)
private val CyberGlassCard = Color(0xCC0D1326)
private val CyberCyan = Color(0xFF00F0FF)
private val CyberMagenta = Color(0xFFFF00E5)

/**
 * Shared futuristic dark cyber-glass creation composer for New Post, New Story, and New Reel.
 * Keeps the glowing cyan-to-magenta Post ✦ bottom dock permanently pinned with safe insets.
 */
@Composable
fun CyberGlassPostComposer(
    modeTitle: String,
    primaryActionLabel: String = "Post",
    caption: String,
    onCaptionChange: (String) -> Unit,
    captionPlaceholder: String = "Write a caption or #hashtags...",
    selectedMusic: MusicAttachment?,
    audience: String, // "public" or "inner_circle"
    onAudienceChange: (String) -> Unit,
    hiddenCount: Int,
    onOpenHideFrom: () -> Unit,
    selectedLocation: LocationPlace?,
    taggedCount: Int,
    textOverlays: List<ComposerTextOverlay>,
    onUpdateOverlayOffset: (id: String, xFrac: Float, yFrac: Float) -> Unit,
    onRemoveOverlay: (id: String) -> Unit,
    onOpenTextEditor: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenTagPeople: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onClearLocation: () -> Unit,
    onOpenOnlineMusic: () -> Unit,
    onOpenDeviceAudio: () -> Unit,
    onDiscard: () -> Unit,
    onSubmit: () -> Unit,
    isPublishing: Boolean = false,
    publishEnabled: Boolean = true,
    statusBanner: String? = null,
    headerExtraSlot: (@Composable () -> Unit)? = null,
    previewBottomRightBadge: (@Composable () -> Unit)? = null,
    mediaPreviewContent: @Composable BoxScope.() -> Unit
) {
    val neonRimBrush = remember {
        Brush.linearGradient(
            colors = listOf(CyberCyan, Color(0xFF7B61FF), CyberMagenta)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070C1A),
                        CyberObsidianBg,
                        Color(0xFF090817)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Floating Frosted-Glass Pill Header
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CyberGlassCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("cyber_composer_header")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDiscard,
                        modifier = Modifier.testTag("cyber_composer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = modeTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Glowing X FLOX badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF070B18),
                        border = BorderStroke(
                            1.2.dp,
                            Brush.horizontalGradient(listOf(CyberCyan, CyberMagenta))
                        ),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "X",
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "FLOX",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            )
                        }
                    }
                }
            }

            // Optional compact extra switcher (e.g. Post / Story / Reel tabs)
            if (headerExtraSlot != null) {
                headerExtraSlot()
            }

            // 2. Large Vertical Rounded Media Preview Card with Neon Rim Border
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 180.dp)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = CyberCyan,
                        spotColor = CyberMagenta
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A0F20))
                    .border(
                        width = 1.8.dp,
                        brush = neonRimBrush,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .testTag("cyber_composer_media_preview")
            ) {
                val containerWidthPx = with(LocalDensity.current) { maxWidth.toPx().coerceAtLeast(1f) }
                val containerHeightPx = with(LocalDensity.current) { maxHeight.toPx().coerceAtLeast(1f) }

                // User's captured or selected photo/video content
                mediaPreviewContent()

                // Subtle bottom readability gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f))
                            )
                        )
                )

                // Top-left metadata pills (Location / Tagged People)
                if (selectedLocation != null || taggedCount > 0) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selectedLocation != null) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xCC0A1124),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .clickable { onOpenLocationPicker() }
                                    .testTag("composer_location_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = selectedLocation.name,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear location",
                                        tint = TextSecondary,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { onClearLocation() }
                                    )
                                }
                            }
                        }

                        if (taggedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xCC0A1124),
                                border = BorderStroke(1.dp, CyberMagenta.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .clickable { onOpenTagPeople() }
                                    .testTag("composer_tagged_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAddAlt1,
                                        contentDescription = null,
                                        tint = CyberMagenta,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "$taggedCount tagged",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Draggable Text Overlays (Aa)
                textOverlays.forEach { overlay ->
                    var offsetX by remember(overlay.id) { mutableFloatStateOf(overlay.offsetXFraction * containerWidthPx) }
                    var offsetY by remember(overlay.id) { mutableFloatStateOf(overlay.offsetYFraction * containerHeightPx) }
                    val overlayColor = Color(overlay.colorArgb.toInt())

                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                            .pointerInput(overlay.id) {
                                detectDragGestures(
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        offsetX = (offsetX + dragAmount.x).coerceIn(
                                            -containerWidthPx * 0.42f,
                                            containerWidthPx * 0.42f
                                        )
                                        offsetY = (offsetY + dragAmount.y).coerceIn(
                                            -containerHeightPx * 0.42f,
                                            containerHeightPx * 0.42f
                                        )
                                    },
                                    onDragEnd = {
                                        onUpdateOverlayOffset(
                                            overlay.id,
                                            offsetX / containerWidthPx,
                                            offsetY / containerHeightPx
                                        )
                                    }
                                )
                            }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, overlayColor.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = overlay.text,
                                    color = overlayColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = overlayFontFamily(overlay.fontStyleIndex),
                                    fontStyle = overlayFontStyle(overlay.fontStyleIndex),
                                    maxLines = 2
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove text overlay",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onRemoveOverlay(overlay.id) }
                                )
                            }
                        }
                    }
                }

                // Right-Edge Vertical Frosted-Glass Tool Rail (4 Glowing Icons)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0x9E0D1326),
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(CyberCyan.copy(alpha = 0.65f), CyberMagenta.copy(alpha = 0.65f))
                        )
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                        .testTag("cyber_composer_tool_rail")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Text (Aa)
                        IconButton(
                            onClick = onOpenTextEditor,
                            modifier = Modifier.testTag("tool_rail_text_button")
                        ) {
                            Text(
                                text = "Aa",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // AI Filters (Sparkle)
                        IconButton(
                            onClick = onOpenFilters,
                            modifier = Modifier.testTag("tool_rail_filters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AI Filters",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Tag People
                        IconButton(
                            onClick = onOpenTagPeople,
                            modifier = Modifier.testTag("tool_rail_tag_people_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAddAlt1,
                                contentDescription = "Tag People",
                                tint = if (taggedCount > 0) CyberMagenta else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Real Location / Maps
                        IconButton(
                            onClick = onOpenLocationPicker,
                            modifier = Modifier.testTag("tool_rail_location_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Add Location",
                                tint = if (selectedLocation != null) CyberCyan else Color(0xFFE9A8FF),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Bottom-Left Floating Holographic Music Sticker
                HolographicVinylMusicSticker(
                    music = selectedMusic,
                    onClick = onOpenOnlineMusic,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .testTag("cyber_music_sticker")
                )

                // Optional bottom-right action badge (e.g. Pro Edit / Retake)
                if (previewBottomRightBadge != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        previewBottomRightBadge()
                    }
                }
            }

            // 3. Dual Music Switcher Row (Strictly "Online Music" — NO "500+")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenOnlineMusic,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD90A1426),
                    border = BorderStroke(1.3.dp, CyberCyan.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("composer_online_music_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Online Music",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onOpenDeviceAudio,
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xD9150E26),
                    border = BorderStroke(1.3.dp, CyberMagenta.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("composer_device_audio_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = CyberMagenta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Device Audio",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4. Single-Row Audience & Stealth Hide Bar
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = CyberGlassCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val isPublic = audience == "public"
                    Surface(
                        onClick = { onAudienceChange("public") },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isPublic) CyberCyan.copy(alpha = 0.18f) else Color.Transparent,
                        border = BorderStroke(
                            1.1.dp,
                            if (isPublic) CyberCyan else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(0.92f)
                            .heightIn(min = 48.dp)
                            .testTag("audience_public_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = if (isPublic) CyberCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Public",
                                color = if (isPublic) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    val isInner = audience == "inner_circle"
                    Surface(
                        onClick = { onAudienceChange("inner_circle") },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isInner) Color(0xFF10B981).copy(alpha = 0.18f) else Color.Transparent,
                        border = BorderStroke(
                            1.1.dp,
                            if (isInner) Color(0xFF10B981) else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(1.08f)
                            .heightIn(min = 48.dp)
                            .testTag("audience_inner_circle_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (isInner) Color(0xFF34D399) else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Inner Circle",
                                color = if (isInner) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenHideFrom,
                        shape = RoundedCornerShape(999.dp),
                        color = if (hiddenCount > 0) CyberMagenta.copy(alpha = 0.18f) else Color.Transparent,
                        border = BorderStroke(
                            1.1.dp,
                            if (hiddenCount > 0) CyberMagenta else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .weight(1.12f)
                            .heightIn(min = 48.dp)
                            .testTag("audience_hide_from_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = CyberMagenta,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hide From",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (hiddenCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(CyberMagenta),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = hiddenCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Sleek Dark-Glass Caption Input
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CyberGlassCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (caption.isEmpty()) {
                        Text(
                            text = captionPlaceholder,
                            color = TextSecondary.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    BasicTextField(
                        value = caption,
                        onValueChange = { if (it.length <= 500) onCaptionChange(it) },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(CyberCyan),
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cyber_composer_caption_input")
                    )
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                Text(
                    text = statusBanner,
                    color = CyberCyan,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // 6. Pinned Bottom Action Dock (Never Cut Off)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onDiscard,
                    shape = CircleShape,
                    color = Color(0xE6101628),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("cyber_composer_discard_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Discard",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Wide glowing Cyan-to-Magenta gradient pill button: Post ✦
                val buttonEnabled = publishEnabled && !isPublishing
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .shadow(
                            elevation = if (buttonEnabled) 18.dp else 4.dp,
                            shape = RoundedCornerShape(999.dp),
                            ambientColor = CyberCyan,
                            spotColor = CyberMagenta
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (buttonEnabled) {
                                Brush.horizontalGradient(
                                    colors = listOf(CyberCyan, Color(0xFF8A6CFF), CyberMagenta)
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF283249), Color(0xFF283249))
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (buttonEnabled) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(999.dp)
                        )
                        .clickable(enabled = buttonEnabled, onClick = onSubmit)
                        .testTag("cyber_composer_post_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPublishing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Uploading...",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = primaryActionLabel,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                            NeonDiamondStarIcon(
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating translucent frosted-glass holographic music card with spinning neon vinyl disc
 * and live animated equalizer waveform bars.
 */
@Composable
fun HolographicVinylMusicSticker(
    music: MusicAttachment?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "holoMusicSticker")
    val spinDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylSpin"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAnim"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color(0x9E101930),
        border = BorderStroke(
            1.1.dp,
            Brush.linearGradient(
                listOf(CyberCyan.copy(alpha = 0.7f), CyberMagenta.copy(alpha = 0.6f))
            )
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
    ) {
        Column(
            modifier = Modifier
                .width(196.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Animated neon waveform bars + floating ♪ note
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp)
                ) {
                    val barCount = 19
                    val gap = 3.dp.toPx()
                    val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
                    val isActive = music != null
                    for (i in 0 until barCount) {
                        val centerWeight = 1f - abs(i - barCount / 2f) / (barCount / 2f + 1f)
                        val wave = if (isActive) {
                            (0.24f + 0.76f * abs(sin(wavePhase + i * 0.55f))) * (0.45f + 0.55f * centerWeight)
                        } else {
                            0.22f + 0.3f * centerWeight
                        }
                        val barHeight = (size.height * wave).coerceAtLeast(3.dp.toPx())
                        val x = i * (barWidth + gap)
                        val y = (size.height - barHeight) / 2f
                        val barColor = if (i < barCount * 0.65f) CyberCyan else Color(0xFFD68FFF)
                        drawRoundRect(
                            color = barColor.copy(alpha = if (isActive) 0.92f else 0.5f),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFFDAA2FF),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Spinning vinyl disc + track title & subtitle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .rotate(if (music != null) spinDeg else 0f)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(Color(0xFF1F2B47), CyberCyan.copy(alpha = 0.7f), Color(0xFF1F2B47), CyberMagenta.copy(alpha = 0.7f), Color(0xFF1F2B47))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!music?.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = music?.artworkUrl,
                            contentDescription = music?.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, CyberCyan, CircleShape)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = music?.title?.ifBlank { "Add Music" } ?: "Tap to Add Music",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = music?.artist?.ifBlank { "Selected Soundtrack" } ?: "Online or Device Audio",
                        color = Color(0xFFBAC6E2),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Sleek minimalist geometric 4-point neon diamond-star icon (✦) drawn cleanly with Compose Canvas.
 */
@Composable
fun NeonDiamondStarIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val inner = w * 0.19f

        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx + inner * 0.25f, cy - inner * 0.25f, w, cy)
            quadraticTo(cx + inner * 0.25f, cy + inner * 0.25f, cx, h)
            quadraticTo(cx - inner * 0.25f, cy + inner * 0.25f, 0f, cy)
            quadraticTo(cx - inner * 0.25f, cy - inner * 0.25f, cx, 0f)
            close()
        }

        // Soft glowing fill
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                listOf(Color.White, Color(0xFFD6FFFF), Color(0xFFFFD6FB))
            )
        )
        // Crisp geometric edge highlight
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 1.dp.toPx())
        )
        // Tiny secondary accent sparkle top-right
        val sx = w * 0.84f
        val sy = h * 0.16f
        val sr = w * 0.10f
        val miniStar = Path().apply {
            moveTo(sx, sy - sr)
            lineTo(sx + sr * 0.35f, sy - sr * 0.35f)
            lineTo(sx + sr, sy)
            lineTo(sx + sr * 0.35f, sy + sr * 0.35f)
            lineTo(sx, sy + sr)
            lineTo(sx - sr * 0.35f, sy + sr * 0.35f)
            lineTo(sx - sr, sy)
            lineTo(sx - sr * 0.35f, sy - sr * 0.35f)
            close()
        }
        drawPath(path = miniStar, color = Color.White.copy(alpha = 0.92f))
    }
}
