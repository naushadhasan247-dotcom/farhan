package com.arshfaris.xflox.ui.screens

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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.arshfaris.xflox.data.OnlineMusicService
import com.arshfaris.xflox.data.OnlineMusicTrack
import com.arshfaris.xflox.media.MusicPlayerController
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonGold
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlinx.coroutines.launch

/**
 * Full-screen JioSaavn-style Music & Naat Sharif player synced with the foreground
 * [com.arshfaris.xflox.media.MusicPlaybackService] so audio continues playing in the
 * background and on the lock screen with MediaStyle notification controls.
 */
@Composable
fun MusicPlayerDialog(
    initialCategory: String = "Trending",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playback by MusicPlayerController.state.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf<List<OnlineMusicTrack>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun loadCategory(category: String) {
        selectedCategory = category
        scope.launch {
            isLoading = true
            errorMessage = null
            OnlineMusicService.searchCategory(category).fold(
                onSuccess = { list ->
                    tracks = list
                    if (list.isEmpty()) errorMessage = "No tracks found for $category."
                },
                onFailure = { err ->
                    errorMessage = err.localizedMessage ?: "Unable to load $category"
                }
            )
            isLoading = false
        }
    }

    fun runSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isBlank()) {
            loadCategory(selectedCategory)
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            OnlineMusicService.searchTracks(cleaned).fold(
                onSuccess = { list ->
                    tracks = list
                    if (list.isEmpty()) errorMessage = "No matching tracks for \"$cleaned\"."
                },
                onFailure = { err ->
                    errorMessage = err.localizedMessage ?: "Search failed"
                }
            )
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadCategory(selectedCategory)
    }

    val spinTransition = rememberInfiniteTransition(label = "disc_spin")
    val discAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }
        CosmicBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("music_player_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonCyan, NeonMagenta))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = Color.White)
                        }
                        Column {
                            Text(
                                text = "X Flox Music",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Background & Lock-Screen Player • Naat & Phonk",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("music_player_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Minimize player", tint = TextPrimary)
                    }
                }

                // Now Playing Hero Card
                val now = playback.currentTrack
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderBrush = Brush.linearGradient(listOf(NeonCyan, NeonViolet, NeonMagenta))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .shadow(18.dp, CircleShape, ambientColor = NeonCyan, spotColor = NeonMagenta)
                                .clip(CircleShape)
                                .rotate(if (playback.isPlaying) discAngle else 0f)
                                .background(Brush.sweepGradient(listOf(NeonCyan, NeonViolet, NeonMagenta, NeonCyan)))
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A1020)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (now != null && now.artworkUrl.isNotBlank()) {
                                AsyncImage(
                                    model = now.artworkUrl,
                                    contentDescription = now.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = now?.title ?: "Pick a Song, Phonk or Naat",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = now?.artist ?: "Tap any track below to play in background",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val totalMs = playback.durationMs.coerceAtLeast(1_000L)
                        val posMs = playback.positionMs.coerceIn(0L, totalMs)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Slider(
                                value = posMs.toFloat(),
                                onValueChange = { MusicPlayerController.seekTo(it.toLong()) },
                                valueRange = 0f..totalMs.toFloat(),
                                enabled = now != null,
                                colors = SliderDefaults.colors(
                                    thumbColor = NeonCyan,
                                    activeTrackColor = NeonMagenta,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = OnlineMusicService.formatPreviewDuration(posMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = OnlineMusicService.formatPreviewDuration(totalMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            IconButton(
                                enabled = now != null,
                                onClick = { MusicPlayerController.skipPrevious() },
                                modifier = Modifier.testTag("music_prev_button")
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            Surface(
                                onClick = {
                                    if (now != null) {
                                        MusicPlayerController.togglePlayPause()
                                    } else if (tracks.isNotEmpty()) {
                                        MusicPlayerController.playQueue(context, tracks, 0, selectedCategory)
                                    }
                                },
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(Brush.linearGradient(listOf(NeonCyan, NeonMagenta)), CircleShape)
                                    .testTag("music_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (playback.isBuffering && playback.isPlaying) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Icon(
                                            imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                enabled = now != null,
                                onClick = { MusicPlayerController.skipNext() },
                                modifier = Modifier.testTag("music_next_button")
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search songs, Phonk, Owais Raza Qadri...", color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                loadCategory(selectedCategory)
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch(searchQuery) }),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("music_player_search_input")
                )

                // Category tabs including Slowed & Phonk and Naat Sharif
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(OnlineMusicService.CURATED_CATEGORIES) { category ->
                        val isSelected = selectedCategory == category && searchQuery.isBlank()
                        val accent = when (category) {
                            "Slowed & Phonk" -> NeonMagenta
                            "Naat Sharif" -> NeonMint
                            else -> NeonCyan
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                searchQuery = ""
                                loadCategory(category)
                            },
                            label = {
                                Text(
                                    text = category,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.24f),
                                selectedLabelColor = Color.White,
                                labelColor = TextSecondary
                            ),
                            border = BorderStroke(1.dp, if (isSelected) accent else GlassBorderLight),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("music_cat_${category.lowercase().replace(" ", "_").replace("&", "and")}")
                        )
                    }
                }

                // Track list
                when {
                    isLoading -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = NeonCyan)
                        }
                    }
                    tracks.isEmpty() -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = errorMessage ?: "No songs loaded yet.",
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            itemsIndexed(tracks, key = { idx, t -> "${t.id}_$idx" }) { index, track ->
                                val isActiveTrack = playback.currentTrack?.id == track.id
                                Surface(
                                    onClick = {
                                        MusicPlayerController.playQueue(context, tracks, index, selectedCategory)
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isActiveTrack) NeonCyan.copy(alpha = 0.16f) else GlassSurface.copy(alpha = 0.65f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActiveTrack) NeonCyan else GlassBorderLight.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("music_track_${track.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF141B2D)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (track.artworkUrl.isNotBlank()) {
                                                AsyncImage(
                                                    model = track.artworkUrl,
                                                    contentDescription = track.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NeonGold)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = track.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isActiveTrack) NeonCyan else Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = track.artist,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (isActiveTrack && playback.isPlaying) {
                                            Icon(Icons.Rounded.GraphicEq, contentDescription = "Playing", tint = NeonMint)
                                        } else {
                                            Text(
                                                text = track.durationLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
