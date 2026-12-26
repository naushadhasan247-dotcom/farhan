package com.arshfaris.xflox.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.arshfaris.xflox.model.CameraFilterPreset
import com.arshfaris.xflox.model.loadOrientedBitmap
import com.arshfaris.xflox.media.DevicePerformanceOptimizer
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.ui.components.MusicPickerDialog
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

data class ProEditorResult(
    val mediaUri: Uri,
    val filter: CameraFilterPreset,
    val filterIntensity: Float,
    val music: MusicAttachment?,
    val captionSummary: String,
    val speedMultiplier: Float,
    val transitionStyle: String,
    val trimStartFraction: Float,
    val trimEndFraction: Float,
    val splitPointFraction: Float?,
    val originalVolume: Float,
    val musicVolume: Float,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float,
    val aspectRatioLabel: String,
    val autoBeatSync: Boolean,
    val overlayText: String,
    val stickers: List<String>,
    val bakedPhotoApplied: Boolean = false
)

private data class PlacedSticker(
    val id: Long,
    val glyph: String,
    var offsetX: Float = 0f,
    var offsetY: Float = 0f,
    var scale: Float = 1f,
    var rotation: Float = 0f
)

private val EditorNeonColors = listOf(
    Color.White,
    Color(0xFF00F0FF),
    Color(0xFFFF2EC7),
    Color(0xFFFFD600),
    Color(0xFF39FF14),
    Color(0xFFFF5E3A),
    Color(0xFF0F172A)
)

private val EditorFontStyles = listOf("Modern", "Bold", "Mono", "Serif")
private val EditorTransitions = listOf("None", "Fade", "Zoom", "Glitch", "Slide")
private val EditorSpeedOptions = listOf(0.5f, 1.0f, 1.5f, 2.0f)
private val EditorAspectRatios = listOf("9:16" to (9f / 16f), "4:5" to (4f / 5f), "1:1" to 1f)
private val EditorStickerPalette = listOf(
    "🔥", "❤️", "✨", "👑", "💯", "🎬", "🎵", "🌙", "🕌", "😎", "💫", "⚡", "🚀", "💖", "🎉", "🌸"
)

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun ProMediaEditorDialog(
    mediaUri: Uri,
    isVideo: Boolean,
    initialFilter: CameraFilterPreset = CameraFilterPreset.ORIGINAL,
    initialFilterIntensity: Float = 0.85f,
    initialMusic: MusicAttachment? = null,
    destinationLabel: String = "Reel",
    onApplyAndClose: (ProEditorResult) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeToolTab by remember { mutableIntStateOf(if (isVideo) 0 else 1) } // 0=Trim, 1=FX/Filter, 2=Adjust/Audio, 3=Text, 4=Stickers
    var selectedFilter by remember { mutableStateOf(initialFilter) }
    var filterIntensity by remember { mutableFloatStateOf(initialFilterIntensity) }
    var selectedMusic by remember { mutableStateOf(initialMusic) }
    var showMusicPicker by remember { mutableStateOf(false) }

    // Video tools
    var trimStart by remember { mutableFloatStateOf(0f) }
    var trimEnd by remember { mutableFloatStateOf(1f) }
    var splitMarker by remember { mutableStateOf<Float?>(null) }
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    var transitionStyle by remember { mutableStateOf("None") }
    var autoBeatSync by remember { mutableStateOf(false) }
    var originalVolume by remember { mutableFloatStateOf(1.0f) }
    var musicVolume by remember { mutableFloatStateOf(0.85f) }

    // Color adjustments
    var brightness by remember { mutableFloatStateOf(0f) } // -0.4..0.4
    var contrast by remember { mutableFloatStateOf(1f) } // 0.6..1.5
    var saturation by remember { mutableFloatStateOf(1f) } // 0.0..1.8
    var aspectLabel by remember { mutableStateOf("9:16") }

    // Text overlay
    var overlayText by remember { mutableStateOf("") }
    var overlayColor by remember { mutableStateOf(Color.White) }
    var overlayFontStyle by remember { mutableStateOf("Modern") }
    var overlayOffsetX by remember { mutableFloatStateOf(0f) }
    var overlayOffsetY by remember { mutableFloatStateOf(-40f) }
    var overlayScale by remember { mutableFloatStateOf(1f) }
    var overlayRotation by remember { mutableFloatStateOf(0f) }

    val placedStickers = remember { mutableStateListOf<PlacedSticker>() }
    var isExporting by remember { mutableStateOf(false) }

    // Subtle preview transition animation
    val pulseTransition = rememberInfiniteTransition(label = "editor_fx")
    val fxPulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (autoBeatSync) 650 else 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fx_pulse"
    )

    val combinedComposeFilter = remember(selectedFilter, filterIntensity, brightness, contrast, saturation) {
        buildCombinedComposeColorFilter(selectedFilter, filterIntensity, brightness, contrast, saturation)
    }

    val selectedAspectRatio = EditorAspectRatios.firstOrNull { it.first == aspectLabel }?.second ?: (9f / 16f)

    // Lightweight preview video player
    val videoPlayer = if (isVideo) {
        remember(mediaUri) {
            DevicePerformanceOptimizer.buildExoPlayer(context).apply {
                repeatMode = Player.REPEAT_MODE_ONE
                setMediaItem(MediaItem.fromUri(mediaUri))
                prepare()
                playWhenReady = true
            }
        }
    } else null

    DisposableEffect(videoPlayer) {
        onDispose {
            videoPlayer?.let { p ->
                runCatching { p.stop() }
                runCatching { p.release() }
            }
        }
    }

    DisposableEffect(videoPlayer, speedMultiplier, originalVolume) {
        videoPlayer?.let { p ->
            p.playbackParameters = PlaybackParameters(speedMultiplier)
            p.volume = originalVolume.coerceIn(0f, 1f)
        }
        onDispose {}
    }

    Dialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF05070E))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Studio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { if (!isExporting) onDismiss() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("pro_editor_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Editor", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Pro Studio Editor",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = buildString {
                            append(destinationLabel)
                            if (isVideo && speedMultiplier != 1.0f) append(" • ${speedMultiplier}x")
                            if (transitionStyle != "None") append(" • $transitionStyle")
                            if (autoBeatSync) append(" • Beat Sync")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }

                Button(
                    enabled = !isExporting,
                    onClick = {
                        scope.launch {
                            isExporting = true
                            val resultUri = if (!isVideo && (
                                    brightness != 0f || contrast != 1f || saturation != 1f ||
                                        overlayText.isNotBlank() || placedStickers.isNotEmpty() ||
                                        selectedFilter != CameraFilterPreset.ORIGINAL
                                    )
                            ) {
                                bakeEditedPhoto(
                                    context = context,
                                    sourceUri = mediaUri,
                                    filter = selectedFilter,
                                    filterIntensity = filterIntensity,
                                    brightness = brightness,
                                    contrast = contrast,
                                    saturation = saturation,
                                    overlayText = overlayText,
                                    overlayColor = overlayColor,
                                    overlayFontStyle = overlayFontStyle,
                                    overlayOffsetX = overlayOffsetX,
                                    overlayOffsetY = overlayOffsetY,
                                    overlayScale = overlayScale,
                                    stickers = placedStickers.toList()
                                ) ?: mediaUri
                            } else {
                                mediaUri
                            }
                            val bakedApplied = !isVideo && resultUri != mediaUri
                            val editNotes = buildList {
                                if (isVideo && (trimStart > 0.01f || trimEnd < 0.99f)) {
                                    add("Trim ${(trimStart * 100).roundToInt()}–${(trimEnd * 100).roundToInt()}%")
                                }
                                if (isVideo && speedMultiplier != 1.0f) add("${speedMultiplier}x")
                                if (isVideo && transitionStyle != "None") add(transitionStyle)
                                if (autoBeatSync) add("BeatSync")
                                if (overlayText.isNotBlank()) add(overlayText.trim().take(30))
                            }.joinToString(" • ")

                            isExporting = false
                            onApplyAndClose(
                                ProEditorResult(
                                    mediaUri = resultUri,
                                    filter = selectedFilter,
                                    filterIntensity = filterIntensity,
                                    music = selectedMusic,
                                    captionSummary = editNotes,
                                    speedMultiplier = speedMultiplier,
                                    transitionStyle = transitionStyle,
                                    trimStartFraction = trimStart,
                                    trimEndFraction = trimEnd,
                                    splitPointFraction = splitMarker,
                                    originalVolume = originalVolume,
                                    musicVolume = musicVolume,
                                    brightness = brightness,
                                    contrast = contrast,
                                    saturation = saturation,
                                    aspectRatioLabel = aspectLabel,
                                    autoBeatSync = autoBeatSync,
                                    overlayText = overlayText.trim(),
                                    stickers = placedStickers.map { it.glyph },
                                    bakedPhotoApplied = bakedApplied
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pro_editor_apply_button")
                ) {
                    Row(
                        modifier = Modifier
                            .background(XfloxPrimaryButtonGradient, RoundedCornerShape(999.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live Preview Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .aspectRatio(selectedAspectRatio, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.Black)
                        .border(1.dp, GlassBorderLight, RoundedCornerShape(22.dp))
                        .graphicsLayer {
                            when (transitionStyle) {
                                "Zoom" -> {
                                    val s = 1f + fxPulse * 0.05f
                                    scaleX = s
                                    scaleY = s
                                }
                                "Slide" -> translationX = (fxPulse - 0.5f) * 14f
                                "Glitch" -> translationX = if (fxPulse > 0.88f) 10f else 0f
                            }
                            if (transitionStyle == "Fade") {
                                alpha = 0.84f + fxPulse * 0.16f
                            }
                        }
                ) {
                    if (isVideo && videoPlayer != null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    useController = false
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    player = videoPlayer
                                }
                            },
                            update = { pv ->
                                pv.player = videoPlayer
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        // Lightweight live visual color tint preview on video
                        if (selectedFilter != CameraFilterPreset.ORIGINAL || brightness != 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        selectedFilter.glowAccent.copy(alpha = (filterIntensity * 0.14f).coerceIn(0f, 0.2f))
                                    )
                            )
                        }
                    } else {
                        AsyncImage(
                            model = mediaUri,
                            contentDescription = "Edited media preview",
                            contentScale = ContentScale.Crop,
                            colorFilter = combinedComposeFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Draggable / Pinchable / Rotatable Animated Text Overlay
                    if (overlayText.isNotBlank()) {
                        val fontFamily = when (overlayFontStyle) {
                            "Mono" -> FontFamily.Monospace
                            "Serif" -> FontFamily.Serif
                            else -> FontFamily.SansSerif
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset { IntOffset(overlayOffsetX.roundToInt(), overlayOffsetY.roundToInt()) }
                                .graphicsLayer {
                                    scaleX = overlayScale
                                    scaleY = overlayScale
                                    rotationZ = overlayRotation
                                }
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, rotation ->
                                        overlayOffsetX += pan.x
                                        overlayOffsetY += pan.y
                                        overlayScale = (overlayScale * zoom).coerceIn(0.6f, 2.8f)
                                        overlayRotation += rotation
                                    }
                                }
                                .background(Color.Black.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
                                .border(1.dp, overlayColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = overlayText,
                                color = overlayColor,
                                fontFamily = fontFamily,
                                fontWeight = if (overlayFontStyle == "Bold") FontWeight.Black else FontWeight.Bold,
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.alpha(if (autoBeatSync) 0.85f + fxPulse * 0.15f else 1f)
                            )
                        }
                    }

                    // Placed Stickers (draggable & pinchable)
                    placedStickers.forEachIndexed { idx, st ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset { IntOffset(st.offsetX.roundToInt(), st.offsetY.roundToInt()) }
                                .graphicsLayer {
                                    scaleX = st.scale
                                    scaleY = st.scale
                                    rotationZ = st.rotation
                                }
                                .pointerInput(st.id) {
                                    detectTransformGestures { _, pan, zoom, rotation ->
                                        placedStickers[idx] = st.copy(
                                            offsetX = st.offsetX + pan.x,
                                            offsetY = st.offsetY + pan.y,
                                            scale = (st.scale * zoom).coerceIn(0.6f, 3.0f),
                                            rotation = st.rotation + rotation
                                        )
                                    }
                                }
                        ) {
                            Text(text = st.glyph, fontSize = 42.sp)
                        }
                    }
                }
            }

            // Music / Naat Strip
            Surface(
                onClick = { showMusicPicker = true },
                shape = RoundedCornerShape(14.dp),
                color = if (selectedMusic != null) NeonMagenta.copy(alpha = 0.18f) else GlassSurface.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, if (selectedMusic != null) NeonCyan else GlassBorderLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .heightIn(min = 48.dp)
                    .testTag("pro_editor_music_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = if (selectedMusic != null) NeonCyan else NeonMagenta, modifier = Modifier.size(18.dp))
                    Text(
                        text = selectedMusic?.let { "${it.title} • ${it.artist}" } ?: "Add Music / Naat / Phonk Audio",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedMusic != null) {
                        IconButton(onClick = { selectedMusic = null }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove music", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Tool Content Dock
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0E1424),
                border = BorderStroke(1.dp, GlassBorderLight)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeToolTab) {
                        0 -> {
                            // Trim, Split, Speed Ramp, Auto-Beat Sync
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Trim ${(trimStart * 100).roundToInt()}% – ${(trimEnd * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonCyan
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = splitMarker?.let { "Split @ ${(it * 100).roundToInt()}%" } ?: "Split",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = NeonGold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(NeonGold.copy(alpha = 0.16f))
                                            .clickable {
                                                splitMarker = (trimStart + trimEnd) / 2f
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            RangeSlider(
                                value = trimStart..trimEnd,
                                onValueChange = { range ->
                                    if (range.endInclusive - range.start >= 0.08f) {
                                        trimStart = range.start
                                        trimEnd = range.endInclusive
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = NeonCyan,
                                    activeTrackColor = NeonCyan,
                                    inactiveTrackColor = GlassSurface
                                ),
                                modifier = Modifier.testTag("pro_editor_trim_slider")
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(EditorSpeedOptions, key = { it }) { spd ->
                                    FilterChip(
                                        selected = speedMultiplier == spd,
                                        onClick = { speedMultiplier = spd },
                                        label = { Text("${spd}x") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonMagenta.copy(alpha = 0.25f),
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(start = 6.dp)
                                    ) {
                                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = NeonMint, modifier = Modifier.size(16.dp))
                                        Text("Beat Sync", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                        Switch(
                                            checked = autoBeatSync,
                                            onCheckedChange = { autoBeatSync = it },
                                            colors = SwitchDefaults.colors(checkedTrackColor = NeonMint)
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Filters (25+ presets), Transitions & Aspect Ratio Crop
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(EditorAspectRatios, key = { it.first }) { (label, _) ->
                                    FilterChip(
                                        selected = aspectLabel == label,
                                        onClick = { aspectLabel = label },
                                        label = { Text(label) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(15.dp))
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                                if (isVideo) {
                                    items(EditorTransitions, key = { "tr_$it" }) { tr ->
                                        FilterChip(
                                            selected = transitionStyle == tr,
                                            onClick = { transitionStyle = tr },
                                            label = { Text("FX: $tr") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                                selectedLabelColor = NeonCyan
                                            ),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CameraFilterPreset.entries, key = { it.name }) { preset ->
                                    FilterChip(
                                        selected = selectedFilter == preset,
                                        onClick = { selectedFilter = preset },
                                        label = { Text(preset.displayName, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = GlassSurface,
                                            selectedContainerColor = preset.glowAccent.copy(alpha = 0.25f),
                                            labelColor = TextSecondary,
                                            selectedLabelColor = preset.glowAccent
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }

                        2 -> {
                            // Color Adjust + Volume Mixer
                            EditorSliderRow("Brightness", brightness, -0.35f..0.35f) { brightness = it }
                            EditorSliderRow("Contrast", contrast, 0.65f..1.45f) { contrast = it }
                            EditorSliderRow("Saturation", saturation, 0f..1.8f) { saturation = it }
                            if (isVideo) {
                                EditorSliderRow("Original Audio", originalVolume, 0f..1f) { originalVolume = it }
                                EditorSliderRow("Music / Naat Vol", musicVolume, 0f..1f) { musicVolume = it }
                            }
                        }

                        3 -> {
                            // Text & Animated Captions
                            OutlinedTextField(
                                value = overlayText,
                                onValueChange = { overlayText = it.take(80) },
                                label = { Text("Caption / Title overlay") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pro_editor_text_input"),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = GlassBorderLight,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorFontStyles.forEach { font ->
                                    FilterChip(
                                        selected = overlayFontStyle == font,
                                        onClick = { overlayFontStyle = font },
                                        label = { Text(font) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(EditorNeonColors, key = { it.toArgb() }) { col ->
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(col)
                                            .border(
                                                width = if (overlayColor == col) 3.dp else 1.dp,
                                                color = if (overlayColor == col) NeonCyan else GlassBorderLight,
                                                shape = CircleShape
                                            )
                                            .clickable { overlayColor = col }
                                    )
                                }
                            }
                        }

                        4 -> {
                            // Stickers & Emojis
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(EditorStickerPalette, key = { it }) { emoji ->
                                    Surface(
                                        onClick = {
                                            placedStickers += PlacedSticker(
                                                id = System.nanoTime(),
                                                glyph = emoji,
                                                offsetX = ((placedStickers.size % 3) - 1) * 55f,
                                                offsetY = ((placedStickers.size / 3) - 1) * 45f
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = GlassSurface,
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = emoji, fontSize = 26.sp)
                                        }
                                    }
                                }
                            }
                            if (placedStickers.isNotEmpty()) {
                                Text(
                                    text = "Drag/pinch stickers on preview • Tap to clear last (${placedStickers.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    modifier = Modifier
                                        .clickable { placedStickers.removeAt(placedStickers.lastIndex) }
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Tool Rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = buildList {
                    if (isVideo) add(Triple(0, "Trim", Icons.Rounded.ContentCut))
                    add(Triple(1, "Filters", Icons.Rounded.AutoFixHigh))
                    add(Triple(2, "Adjust", Icons.Rounded.Tune))
                    add(Triple(3, "Text", Icons.Rounded.TextFields))
                    add(Triple(4, "Stickers", Icons.Rounded.EmojiEmotions))
                }
                tabs.forEach { (idx, label, icon) ->
                    val selected = activeToolTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeToolTab = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("pro_editor_tab_${label.lowercase()}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) NeonCyan else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (selected) NeonCyan else TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showMusicPicker) {
        MusicPickerDialog(
            currentMusic = selectedMusic,
            onSelectMusic = { selectedMusic = it },
            onDismiss = { showMusicPicker = false }
        )
    }
}

@Composable
private fun EditorSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            modifier = Modifier.width(96.dp)
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = GlassSurface
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

private fun buildCombinedComposeColorFilter(
    preset: CameraFilterPreset,
    intensity: Float,
    brightness: Float,
    contrast: Float,
    saturation: Float
): ColorFilter {
    val cm = buildAndroidColorMatrix(preset, intensity, brightness, contrast, saturation)
    return ColorFilter.colorMatrix(ComposeColorMatrix(cm.array))
}

private fun buildAndroidColorMatrix(
    preset: CameraFilterPreset,
    intensity: Float,
    brightness: Float,
    contrast: Float,
    saturation: Float
): ColorMatrix {
    val result = ColorMatrix()
    if (preset != CameraFilterPreset.ORIGINAL && intensity > 0.01f) {
        result.set(preset.scaledMatrixValues(intensity))
    }

    // Contrast & Brightness
    val scale = contrast
    val translate = (brightness * 255f) + (1f - scale) * 128f
    val bc = ColorMatrix(
        floatArrayOf(
            scale, 0f, 0f, 0f, translate,
            0f, scale, 0f, 0f, translate,
            0f, 0f, scale, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    result.postConcat(bc)

    // Saturation
    if (kotlin.math.abs(saturation - 1f) > 0.01f) {
        val sat = ColorMatrix().apply { setSaturation(saturation) }
        result.postConcat(sat)
    }
    return result
}

private suspend fun bakeEditedPhoto(
    context: Context,
    sourceUri: Uri,
    filter: CameraFilterPreset,
    filterIntensity: Float,
    brightness: Float,
    contrast: Float,
    saturation: Float,
    overlayText: String,
    overlayColor: Color,
    overlayFontStyle: String,
    overlayOffsetX: Float,
    overlayOffsetY: Float,
    overlayScale: Float,
    stickers: List<PlacedSticker>
): Uri? = withContext(Dispatchers.IO) {
    try {
        val loaded = loadOrientedBitmap(context, sourceUri) ?: return@withContext null
        val maxSide = 1440
        val scale = minOf(1f, maxSide.toFloat() / maxOf(loaded.width, loaded.height).coerceAtLeast(1))
        val oriented = if (scale < 0.99f) {
            val matrix = Matrix().apply { postScale(scale, scale) }
            Bitmap.createBitmap(loaded, 0, 0, loaded.width, loaded.height, matrix, true).also {
                if (it !== loaded) loaded.recycle()
            }
        } else {
            loaded
        }

        val outBmp = Bitmap.createBitmap(oriented.width, oriented.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(
                buildAndroidColorMatrix(filter, filterIntensity, brightness, contrast, saturation)
            )
        }
        canvas.drawBitmap(oriented, 0f, 0f, paint)
        oriented.recycle()

        val cx = outBmp.width / 2f
        val cy = outBmp.height / 2f
        val scaleRatio = outBmp.width / 420f

        if (overlayText.isNotBlank()) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = overlayColor.toArgb()
                textSize = 22f * scaleRatio * overlayScale
                textAlign = Paint.Align.CENTER
                typeface = when (overlayFontStyle) {
                    "Mono" -> Typeface.MONOSPACE
                    "Serif" -> Typeface.SERIF
                    "Bold" -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    else -> Typeface.DEFAULT_BOLD
                }
                setShadowLayer(8f, 0f, 3f, android.graphics.Color.BLACK)
            }
            canvas.drawText(
                overlayText.trim(),
                cx + overlayOffsetX * scaleRatio * 0.55f,
                cy + overlayOffsetY * scaleRatio * 0.55f,
                textPaint
            )
        }

        stickers.forEach { st ->
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 44f * scaleRatio * st.scale
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                st.glyph,
                cx + st.offsetX * scaleRatio * 0.55f,
                cy + st.offsetY * scaleRatio * 0.55f,
                sp
            )
        }

        val outFile = File(context.cacheDir, "xflox_pro_edit_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            outBmp.compress(Bitmap.CompressFormat.JPEG, 92, fos)
        }
        outBmp.recycle()
        Uri.fromFile(outFile)
    } catch (t: Throwable) {
        Log.w("ProMediaEditor", "Failed to bake edited photo", t)
        null
    }
}
