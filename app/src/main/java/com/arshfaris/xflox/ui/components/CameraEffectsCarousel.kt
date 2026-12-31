package com.arshfaris.xflox.ui.components

import android.graphics.Paint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.CrueltyFree
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.camera.ArFaceCanvasRenderer
import com.arshfaris.xflox.camera.TrackedFaceState
import com.arshfaris.xflox.model.ArFaceFilter
import com.arshfaris.xflox.model.CameraFilterPreset
import com.arshfaris.xflox.model.FilterCategory
import com.arshfaris.xflox.model.SnapseedAdjustments
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

enum class StudioEffectDeckMode(val label: String) {
    COLOR_LUTS("Filters"),
    AR_LENSES("AR Lenses")
}

/**
 * Live atmospheric grading overlay matching photo/video baking parity:
 * soft glow bloom, warm light leaks, anamorphic golden sunset flare,
 * retro VHS 90s scanlines + date stamp, beat-reactive Glitch & RGB Split,
 * organic 35mm film grain animation, and vignette.
 */
@Composable
fun InstagramFilterAtmosphereOverlay(
    filter: CameraFilterPreset,
    intensity: Float = 1f,
    applyFallbackTint: Boolean = false,
    beatEnergy: Float = 0f
) {
    val alphaScale = intensity.coerceIn(0f, 1f)
    val smoothOverlayColor by animateColorAsState(
        targetValue = when {
            filter.overlayAlpha > 0f && filter.overlayTint != Color.Transparent ->
                filter.overlayTint.copy(alpha = filter.overlayAlpha * alphaScale)
            applyFallbackTint && filter == CameraFilterPreset.NOIR_PRO ->
                Color(0xFF0B0D12).copy(alpha = 0.24f * alphaScale)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 180),
        label = "filterOverlayTint"
    )
    val smoothBloomAlpha by animateFloatAsState(
        targetValue = if (filter.bloomAlpha > 0f && filter.bloomColor != Color.Transparent) {
            filter.bloomAlpha * alphaScale
        } else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "filterBloomAlpha"
    )
    val smoothBloomColor by animateColorAsState(
        targetValue = if (filter.bloomColor != Color.Transparent) filter.bloomColor else Color.White,
        animationSpec = tween(durationMillis = 180),
        label = "filterBloomColor"
    )
    val smoothLeakAlpha by animateFloatAsState(
        targetValue = if (filter.leakAlpha > 0f && filter.leakColor != Color.Transparent) {
            filter.leakAlpha * alphaScale
        } else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "filterLeakAlpha"
    )
    val smoothVignetteAlpha by animateFloatAsState(
        targetValue = (filter.vignetteAlpha * alphaScale).coerceIn(0f, 0.45f),
        animationSpec = tween(durationMillis = 180),
        label = "filterVignetteAlpha"
    )

    if (smoothOverlayColor.alpha > 0.002f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(smoothOverlayColor)
        )
    }
    if (smoothBloomAlpha > 0.002f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            smoothBloomColor.copy(alpha = smoothBloomAlpha),
                            smoothBloomColor.copy(alpha = smoothBloomAlpha * 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
    // Live skin-smoothing radiant keylight glow for Beauty & Glow presets
    if (filter.isSoftSkin && alphaScale > 0.04f) {
        val skinGlowAlpha = (0.14f * alphaScale).coerceIn(0f, 0.18f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFBF7).copy(alpha = skinGlowAlpha),
                            filter.glowAccent.copy(alpha = skinGlowAlpha * 0.32f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
    if (smoothLeakAlpha > 0.002f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            filter.leakColor.copy(alpha = smoothLeakAlpha),
                            Color.Transparent,
                            filter.glowAccent.copy(alpha = smoothLeakAlpha * 0.65f)
                        ),
                        start = Offset.Zero,
                        end = Offset(1200f, 1800f)
                    )
                )
        )
    }
    // Anamorphic warm horizontal lens flare for Golden Sunset Cinematic
    if (filter.hasAnamorphicFlare && alphaScale > 0.04f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val flareY = size.height * 0.34f
            val flareH = (size.height * 0.09f).coerceAtLeast(32f)
            val fa = (0.46f * alphaScale).coerceIn(0f, 0.55f)
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFB923C).copy(alpha = fa * 0.65f),
                        Color(0xFFFEF08A).copy(alpha = fa),
                        Color(0xFFFB923C).copy(alpha = fa * 0.65f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(0f, flareY - flareH * 0.5f),
                size = androidx.compose.ui.geometry.Size(size.width, flareH)
            )
            drawLine(
                color = Color(0xFFFFFBEB).copy(alpha = (0.55f * alphaScale).coerceIn(0f, 0.65f)),
                start = Offset(size.width * 0.06f, flareY),
                end = Offset(size.width * 0.94f, flareY),
                strokeWidth = 3.2f
            )
        }
    }

    // Subtle chromatic RGB edge split & beat-reactive digital glitch slices
    if (filter.hasChromaticSplit && alphaScale > 0.04f) {
        val glitchTransition = rememberInfiniteTransition(label = "glitchTick")
        val gTick by glitchTransition.animateFloat(
            initialValue = 0f,
            targetValue = 24f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "glitchPhase"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val energyBoost = 1f + beatEnergy.coerceIn(0f, 1f) * 1.1f
            val stripW = (size.width * 0.028f * alphaScale * energyBoost).coerceAtLeast(4f)
            val edgeAlpha = (0.22f * alphaScale * energyBoost).coerceIn(0.05f, 0.42f)
            drawRect(
                color = Color(0xFFFF005F).copy(alpha = edgeAlpha),
                topLeft = Offset.Zero,
                size = androidx.compose.ui.geometry.Size(stripW, size.height)
            )
            drawRect(
                color = Color(0xFF00F5FF).copy(alpha = edgeAlpha),
                topLeft = Offset(size.width - stripW, 0f),
                size = androidx.compose.ui.geometry.Size(stripW, size.height)
            )
            if (filter.isBeatReactiveGlitch) {
                val rng = Random(707 + gTick.toInt())
                val bars = if (beatEnergy > 0.45f) 6 else 3
                for (b in 0 until bars) {
                    val by = rng.nextFloat() * size.height
                    val bh = size.height * (0.010f + rng.nextFloat() * 0.026f * energyBoost)
                    val isCyan = b % 2 == 0
                    drawRect(
                        color = (if (isCyan) Color(0xFF00F5FF) else Color(0xFFFF007F))
                            .copy(alpha = (0.18f * alphaScale * energyBoost).coerceIn(0.06f, 0.36f)),
                        topLeft = Offset(0f, by),
                        size = androidx.compose.ui.geometry.Size(size.width, bh)
                    )
                }
            }
        }
    }

    // CRT / VHS retro horizontal scanlines
    if (filter.hasScanlines && alphaScale > 0.04f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = (size.height / 140f).coerceAtLeast(5f)
            val la = (0.13f * alphaScale).coerceIn(0.02f, 0.20f)
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = la),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = (step * 0.28f).coerceAtLeast(1.1f)
                )
                y += step
            }
        }
    }

    if (filter.hasFilmGrain && alphaScale > 0.05f) {
        val grainTransition = rememberInfiniteTransition(label = "vhsGrainTick")
        val tick by grainTransition.animateFloat(
            initialValue = 0f,
            targetValue = 16f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vhsGrainPhase"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val seed = tick.toInt()
            val rng = Random(1998 + seed)
            val specks = 300
            val a = (0.15f * alphaScale).coerceIn(0.02f, 0.22f)
            for (i in 0 until specks) {
                val gx = rng.nextFloat() * size.width
                val gy = rng.nextFloat() * size.height
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFFFF4DC).copy(alpha = a) else Color(0xFF1A120B).copy(alpha = a),
                    radius = 1.6f,
                    center = Offset(gx, gy)
                )
            }
        }
    }

    // VHS 90s camcorder PLAY + date stamp overlay
    if (filter.hasDateStamp && alphaScale > 0.08f) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "PLAY ▸",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFFFFF3C4).copy(alpha = (0.86f * alphaScale).coerceIn(0f, 0.92f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 22.dp, top = 74.dp)
            )
            Text(
                text = "98.07.14",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFFFFF3C4).copy(alpha = (0.86f * alphaScale).coerceIn(0f, 0.92f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 22.dp, bottom = 265.dp)
            )
        }
    }

    if (smoothVignetteAlpha > 0.002f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = smoothVignetteAlpha)
                        )
                    )
                )
        )
    }
}

/**
 * Live 60fps Canvas AR face overlay driven by [FaceArEngine] normalized landmarks.
 */
@Composable
fun LiveArFaceOverlayCanvas(
    faces: List<TrackedFaceState>,
    arFilter: ArFaceFilter,
    centerCropMatch: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (arFilter == ArFaceFilter.NONE) return

    val infiniteTransition = rememberInfiniteTransition(label = "arFaceAnim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arPhase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawIntoCanvas { canvas ->
            ArFaceCanvasRenderer.drawArEffectsOnCanvas(
                canvas = canvas.nativeCanvas,
                canvasW = size.width,
                canvasH = size.height,
                faces = faces,
                filter = arFilter,
                animPhase = animPhase,
                centerCropMatch = centerCropMatch
            )
        }
    }
}

@Composable
fun FilterIntensitySliderBar(
    preset: CameraFilterPreset,
    intensity: Float,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    if (preset == CameraFilterPreset.ORIGINAL) return
    val pct = (intensity.coerceIn(0f, 1f) * 100).toInt()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, preset.glowAccent.copy(alpha = 0.36f), RoundedCornerShape(999.dp))
            .padding(start = 14.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${pct}%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = preset.glowAccent,
            modifier = Modifier
                .width(38.dp)
                .clickable { onIntensityChange(0.85f) }
                .semantics { contentDescription = "Reset filter intensity to 85%" }
        )
        Slider(
            value = intensity.coerceIn(0f, 1f),
            onValueChange = { onIntensityChange(it.coerceIn(0f, 1f)) },
            valueRange = 0f..1f,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 40.dp)
                .testTag("filter_intensity_slider"),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = preset.glowAccent,
                inactiveTrackColor = Color.White.copy(alpha = 0.24f)
            )
        )
    }
}

@Composable
fun StudioEffectModeSwitcher(
    deckMode: StudioEffectDeckMode,
    activeFilter: CameraFilterPreset,
    activeArFilter: ArFaceFilter,
    onSelectDeckMode: (StudioEffectDeckMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioEffectDeckMode.entries.forEach { mode ->
            val selected = deckMode == mode
            val hasBadge = when (mode) {
                StudioEffectDeckMode.COLOR_LUTS -> activeFilter != CameraFilterPreset.ORIGINAL
                StudioEffectDeckMode.AR_LENSES -> activeArFilter != ArFaceFilter.NONE
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selected) {
                            if (mode == StudioEffectDeckMode.AR_LENSES) NeonMagenta.copy(alpha = 0.86f)
                            else NeonCyan.copy(alpha = 0.86f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable { onSelectDeckMode(mode) }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("studio_deck_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = if (selected && mode == StudioEffectDeckMode.COLOR_LUTS) Color.Black else Color.White,
                        maxLines = 1
                    )
                    if (hasBadge && !selected) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (mode == StudioEffectDeckMode.AR_LENSES) NeonMagenta else NeonCyan
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterCategoryTabsRow(
    selectedCategory: FilterCategory,
    onSelectCategory: (FilterCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FilterCategory.entries, key = { it.name }) { category ->
            val selected = category == selectedCategory
            Box(
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selected) Color.White.copy(alpha = 0.24f)
                        else Color.Black.copy(alpha = 0.44f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelectCategory(category) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("filter_cat_${category.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = if (selected) Color.White else Color(0xFFB5C4DB),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Snapchat / Instagram style circular filter carousel with smooth tap & center-snap animation.
 */
@Composable
fun FilterCarouselRow(
    selectedFilter: CameraFilterPreset,
    selectedCategory: FilterCategory = FilterCategory.ALL,
    previewBitmap: ImageBitmap?,
    onSelectFilter: (CameraFilterPreset) -> Unit
) {
    val visibleFilters = remember(selectedCategory) {
        if (selectedCategory == FilterCategory.ALL) CameraFilterPreset.entries
        else CameraFilterPreset.entries.filter {
            it.category == selectedCategory || it == CameraFilterPreset.ORIGINAL
        }.distinct()
    }
    val listState = rememberLazyListState()
    LaunchedEffect(selectedFilter, selectedCategory) {
        val index = visibleFilters.indexOf(selectedFilter)
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(visibleFilters, key = { it.name }) { preset ->
            val selected = preset == selectedFilter
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.08f else 0.94f,
                label = "filterChipScale"
            )
            Column(
                modifier = Modifier
                    .width(70.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectFilter(preset) }
                    .padding(vertical = 2.dp, horizontal = 2.dp)
                    .testTag("filter_chip_${preset.name}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .shadow(
                            elevation = if (selected) 14.dp else 3.dp,
                            shape = CircleShape,
                            ambientColor = preset.glowAccent,
                            spotColor = preset.glowAccent
                        )
                        .clip(CircleShape)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            brush = if (selected) {
                                Brush.linearGradient(listOf(Color.White, preset.glowAccent))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.55f),
                                        Color.White.copy(alpha = 0.20f)
                                    )
                                )
                            },
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = preset.displayName,
                            contentScale = ContentScale.Crop,
                            colorFilter = preset.toComposeColorFilter(),
                            modifier = Modifier.fillMaxSize()
                        )
                        if (preset.overlayAlpha > 0f && preset.overlayTint != Color.Transparent) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(preset.overlayTint.copy(alpha = preset.overlayAlpha))
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (preset == CameraFilterPreset.PORCELAIN_BEAUTY || preset == CameraFilterPreset.OSLO) 0.85f else 0.42f),
                                            preset.previewSwatchTop,
                                            preset.previewSwatchBottom
                                        ),
                                        center = Offset(22f, 18f),
                                        radius = 120f
                                    )
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 10.dp, top = 8.dp)
                                    .size(12.dp, 6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.65f))
                            )
                        }
                    }
                }
                Text(
                    text = preset.displayName,
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Snapchat-style circular AR Face Lens carousel (Puppy Ears, Cyber Visor, Heart Crown,
 * Sparkle Glam, Big Eyes Warp, Golden Butterfly Crown, Anime Face, Neon Devil Horns,
 * 3D Flower Crown, and Pixel Thug Life Sunglasses).
 */
@Composable
fun ArLensCarouselRow(
    selectedArFilter: ArFaceFilter,
    onSelectArFilter: (ArFaceFilter) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedArFilter) {
        val index = ArFaceFilter.entries.indexOf(selectedArFilter)
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(ArFaceFilter.entries, key = { it.name }) { arLens ->
            val selected = arLens == selectedArFilter
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.09f else 0.94f,
                label = "arLensScale"
            )
            val lensIcon = when (arLens) {
                ArFaceFilter.NONE -> Icons.Rounded.Block
                ArFaceFilter.CUTE_PUPPY -> Icons.Rounded.Pets
                ArFaceFilter.CYBER_VISOR -> Icons.Rounded.Visibility
                ArFaceFilter.HEART_CROWN -> Icons.Rounded.Favorite
                ArFaceFilter.SPARKLE_GLAM -> Icons.Rounded.AutoAwesome
                ArFaceFilter.BIG_EYES -> Icons.Rounded.FaceRetouchingNatural
                ArFaceFilter.BUTTERFLY_CROWN -> Icons.Rounded.FlutterDash
                ArFaceFilter.ANIME_FACE -> Icons.Rounded.SentimentVerySatisfied
                ArFaceFilter.DEVIL_HORNS -> Icons.Rounded.Whatshot
                ArFaceFilter.FLOWER_CROWN -> Icons.Rounded.LocalFlorist
                ArFaceFilter.THUG_LIFE_SHADES -> Icons.Rounded.Style
                ArFaceFilter.AVIATOR_SHADES -> Icons.Rounded.WbSunny
                ArFaceFilter.CUTE_CAT -> Icons.Rounded.Pets
                ArFaceFilter.NEON_CROWN -> Icons.Rounded.WorkspacePremium
                ArFaceFilter.PARTY_GLASSES -> Icons.Rounded.Celebration
                ArFaceFilter.NEON_MASK -> Icons.Rounded.TheaterComedy
                ArFaceFilter.HEART_EYES -> Icons.Rounded.VolunteerActivism
                ArFaceFilter.BUNNY_EARS -> Icons.Rounded.CrueltyFree
                ArFaceFilter.ANGEL_HALO -> Icons.Rounded.Flare
                ArFaceFilter.GLOWING_EYES -> Icons.Rounded.RemoveRedEye
                ArFaceFilter.PARTICLE_AURA -> Icons.Rounded.BlurOn
                ArFaceFilter.GOLD_BEAUTY_24K -> Icons.Rounded.AutoAwesome
                ArFaceFilter.GLITCH_MATRIX -> Icons.Rounded.QrCodeScanner
            }
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectArFilter(arLens) }
                    .padding(vertical = 2.dp, horizontal = 2.dp)
                    .testTag("ar_lens_chip_${arLens.name}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .shadow(
                            elevation = if (selected) 16.dp else 3.dp,
                            shape = CircleShape,
                            ambientColor = arLens.accentColor,
                            spotColor = arLens.accentColor
                        )
                        .clip(CircleShape)
                        .border(
                            width = if (selected) 2.6.dp else 1.2.dp,
                            brush = Brush.linearGradient(
                                if (selected) listOf(Color.White, arLens.accentColor)
                                else listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.18f))
                            ),
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    arLens.badgeTop.copy(alpha = 0.92f),
                                    arLens.badgeBottom.copy(alpha = 0.96f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (arLens == ArFaceFilter.THUG_LIFE_SHADES) {
                        Canvas(
                            modifier = Modifier
                                .size(30.dp)
                                .semantics { contentDescription = arLens.displayName }
                        ) {
                            val pattern = listOf(
                                "BBBBBBBBBBBBBBBB",
                                "BWWBBBWWBWWBBBWB",
                                "BBWBBBWBBBWBBBWB",
                                ".BBBBB...BBBBB..",
                                "..BBB.....BBB..."
                            )
                            val cols = pattern[0].length
                            val rows = pattern.size
                            val px = size.width / cols
                            val topOffset = (size.height - rows * px) * 0.5f
                            for ((r, line) in pattern.withIndex()) {
                                for ((c, ch) in line.withIndex()) {
                                    if (ch == '.') continue
                                    drawRect(
                                        color = if (ch == 'W') Color.White else Color(0xFF0A0C10),
                                        topLeft = Offset(c * px, topOffset + r * px),
                                        size = androidx.compose.ui.geometry.Size(px + 0.5f, px + 0.5f)
                                    )
                                }
                            }
                            // Subtle golden pixel glint dot on corner
                            drawRect(
                                color = Color(0xFFFACC15),
                                topLeft = Offset((cols - 2) * px, topOffset - px * 1.1f),
                                size = androidx.compose.ui.geometry.Size(px * 1.4f, px * 1.4f)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = lensIcon,
                            contentDescription = arLens.displayName,
                            tint = when (arLens) {
                                ArFaceFilter.SPARKLE_GLAM,
                                ArFaceFilter.CUTE_PUPPY,
                                ArFaceFilter.BUTTERFLY_CROWN,
                                ArFaceFilter.CUTE_CAT,
                                ArFaceFilter.BUNNY_EARS,
                                ArFaceFilter.ANGEL_HALO,
                                ArFaceFilter.GOLD_BEAUTY_24K -> Color(0xFF1F160D)
                                else -> Color.White
                            },
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Text(
                    text = arLens.shortLabel,
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) arLens.accentColor else Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Live Compose Vignette / Highlight overlay paired with [SnapseedAdjustments.vignette].
 */
@Composable
fun SnapseedVignetteOverlay(
    vignette: Float,
    modifier: Modifier = Modifier
) {
    val v = vignette.coerceIn(-1f, 1f)
    if (abs(v) < 0.02f) return
    val edgeColor = if (v >= 0f) {
        Color.Black.copy(alpha = (v * 0.72f).coerceIn(0f, 0.78f))
    } else {
        Color(0xFFFFFAEE).copy(alpha = (abs(v) * 0.48f).coerceIn(0f, 0.52f))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        edgeColor
                    )
                )
            )
    )
}

/**
 * Compact Snapseed-grade Pro Tune slider panel for live viewfinder and review editing
 * (Photo & Video): Brightness, Contrast, Saturation, Structure, Warmth, Vignette.
 */
@Composable
fun SnapseedTuneSlidersPanel(
    adjustments: SnapseedAdjustments,
    onAdjustmentsChange: (SnapseedAdjustments) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldAccent = Color(0xFFF5D06F)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xCC0D1017))
            .border(1.dp, goldAccent.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Snapseed Tune",
                    tint = goldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Pro Tune (Photo & Video)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onAdjustmentsChange(SnapseedAdjustments()) },
                    modifier = Modifier.testTag("snapseed_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset Pro Tune adjustments",
                        tint = if (adjustments.isDefault) Color.White.copy(alpha = 0.42f) else goldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("snapseed_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Pro Tune",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        SnapseedSingleSliderRow(
            label = "Brightness",
            value = adjustments.brightness,
            accent = goldAccent,
            testTag = "snapseed_slider_brightness",
            onValueChange = { onAdjustmentsChange(adjustments.copy(brightness = it)) }
        )
        SnapseedSingleSliderRow(
            label = "Contrast",
            value = adjustments.contrast,
            accent = goldAccent,
            testTag = "snapseed_slider_contrast",
            onValueChange = { onAdjustmentsChange(adjustments.copy(contrast = it)) }
        )
        SnapseedSingleSliderRow(
            label = "Saturation",
            value = adjustments.saturation,
            accent = goldAccent,
            testTag = "snapseed_slider_saturation",
            onValueChange = { onAdjustmentsChange(adjustments.copy(saturation = it)) }
        )
        SnapseedSingleSliderRow(
            label = "Structure",
            value = adjustments.structure,
            accent = NeonCyan,
            testTag = "snapseed_slider_structure",
            onValueChange = { onAdjustmentsChange(adjustments.copy(structure = it)) }
        )
        SnapseedSingleSliderRow(
            label = "Warmth",
            value = adjustments.warmth,
            accent = goldAccent,
            testTag = "snapseed_slider_warmth",
            onValueChange = { onAdjustmentsChange(adjustments.copy(warmth = it)) }
        )
        SnapseedSingleSliderRow(
            label = "Vignette",
            value = adjustments.vignette,
            accent = goldAccent,
            testTag = "snapseed_slider_vignette",
            onValueChange = { onAdjustmentsChange(adjustments.copy(vignette = it)) }
        )
    }
}

@Composable
private fun SnapseedSingleSliderRow(
    label: String,
    value: Float,
    accent: Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    val pct = (value.coerceIn(-1f, 1f) * 100f).roundToInt()
    val signText = if (pct > 0) "+$pct" else "$pct"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFD5DCE9),
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            ),
            modifier = Modifier.width(68.dp),
            maxLines = 1
        )
        Slider(
            value = value.coerceIn(-1f, 1f),
            onValueChange = { onValueChange(it.coerceIn(-1f, 1f)) },
            valueRange = -1f..1f,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
        Text(
            text = signText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (pct == 0) Color.White.copy(alpha = 0.56f) else accent,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            textAlign = TextAlign.End,
            modifier = Modifier.width(34.dp),
            maxLines = 1
        )
    }
}

