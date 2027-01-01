package com.arshfaris.xflox.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arshfaris.xflox.data.LocationPlace
import com.arshfaris.xflox.data.LocationPlacesService
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.formatAtUsername
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonViolet
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ComposerTextOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val colorArgb: Long = 0xFFFFFFFFL,
    val fontStyleIndex: Int = 0, // 0=Cyber Bold, 1=Classic Serif, 2=Mono Neon, 3=Italic Glow
    val offsetXFraction: Float = 0.0f,
    val offsetYFraction: Float = 0.0f
)

val OverlayNeonColors: List<Color> = listOf(
    Color.White,
    Color(0xFF00F0FF),
    Color(0xFFFF00E5),
    Color(0xFF9B5CFF),
    Color(0xFF34D399),
    Color(0xFFFBBF24),
    Color(0xFFFB7185)
)

fun overlayFontFamily(index: Int): FontFamily = when (index) {
    1 -> FontFamily.Serif
    2 -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}

fun overlayFontStyle(index: Int): FontStyle = if (index == 3) FontStyle.Italic else FontStyle.Normal

@Composable
fun LocationPickerDialog(
    selectedPlace: LocationPlace?,
    onSelectLocation: (LocationPlace?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var gpsPlaces by remember { mutableStateOf<List<LocationPlace>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<LocationPlace>>(emptyList()) }
    var isLoadingGps by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun loadLiveGps() {
        scope.launch {
            isLoadingGps = true
            statusMessage = null
            LocationPlacesService.fetchCurrentGpsLocation(context).fold(
                onSuccess = { places ->
                    gpsPlaces = places
                    if (places.isEmpty()) {
                        statusMessage = "No nearby address found. Try searching a city or landmark."
                    }
                },
                onFailure = { err ->
                    statusMessage = err.message ?: "Unable to fetch GPS location."
                }
            )
            isLoadingGps = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            loadLiveGps()
        } else {
            statusMessage = "Location permission denied. You can still search places manually below."
        }
    }

    LaunchedEffect(Unit) {
        if (LocationPlacesService.hasLocationPermission(context)) {
            loadLiveGps()
        }
    }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        delay(380L)
        isSearching = true
        statusMessage = null
        LocationPlacesService.searchPlacesNominatim(q).fold(
            onSuccess = { places ->
                searchResults = places
                if (places.isEmpty()) {
                    statusMessage = "No places found for \"$q\"."
                }
            },
            onFailure = { err ->
                statusMessage = err.message ?: "Search unavailable. Check your internet connection."
            }
        )
        isSearching = false
    }

    val displayedPlaces = if (searchQuery.trim().length >= 2) searchResults else gpsPlaces

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color(0xFA0B1020),
                border = BorderStroke(
                    1.2.dp,
                    Brush.horizontalGradient(listOf(NeonCyan, NeonViolet, NeonMagenta))
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .navigationBarsPadding()
                    .testTag("location_picker_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonCyan, NeonMagenta))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White)
                            }
                            Column {
                                Text(
                                    text = "Add Location",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Real GPS or search any city, area, or landmark",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("location_picker_close")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close location picker", tint = TextSecondary)
                        }
                    }

                    // Live GPS button
                    Surface(
                        onClick = {
                            if (LocationPlacesService.hasLocationPermission(context)) {
                                loadLiveGps()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = NeonCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("location_use_gps_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isLoadingGps) {
                                CircularProgressIndicator(
                                    color = NeonCyan,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = NeonCyan)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isLoadingGps) "Detecting live GPS location..." else "Use Live GPS Location",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Fetches exact city, area & nearby landmarks",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    // Search places via OpenStreetMap Nominatim
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search city, cafe, landmark...", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            val q = searchQuery.trim()
                            if (q.length >= 2) {
                                scope.launch {
                                    isSearching = true
                                    LocationPlacesService.searchPlacesNominatim(q).onSuccess {
                                        searchResults = it
                                    }.onFailure {
                                        statusMessage = it.message ?: "Location search failed."
                                    }
                                    isSearching = false
                                }
                            }
                        }),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    if (selectedPlace != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NeonMagenta.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Selected: ${selectedPlace.name}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onSelectLocation(null)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("location_clear_selected_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove location", tint = NeonMagenta, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Text(
                            text = statusMessage.orEmpty(),
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (isSearching) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonCyan)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            if (displayedPlaces.isEmpty() && !isLoadingGps) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Tap \"Use Live GPS Location\" or search any place above.",
                                            color = TextSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            } else {
                                items(displayedPlaces, key = { "${it.name}|${it.lat}|${it.lng}" }) { place ->
                                    val isSelected = selectedPlace?.name == place.name &&
                                        selectedPlace.lat == place.lat &&
                                        selectedPlace.lng == place.lng
                                    Surface(
                                        onClick = {
                                            onSelectLocation(place)
                                            onDismiss()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) NeonCyan.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) NeonCyan else Color.White.copy(alpha = 0.1f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .testTag("location_place_item")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (place.isCurrentGps) Icons.Rounded.GpsFixed else Icons.Rounded.LocationOn,
                                                contentDescription = null,
                                                tint = if (place.isCurrentGps) NeonCyan else NeonMagenta,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = place.name,
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = place.cityArea.ifBlank { place.displayName },
                                                    color = TextSecondary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = NeonCyan)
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
}

@Composable
fun TagPeopleDialog(
    users: List<UserProfile>,
    currentUserUid: String,
    initiallyTagged: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedUids by remember(initiallyTagged) { mutableStateOf(initiallyTagged) }

    val filteredUsers = remember(users, currentUserUid, searchQuery, selectedUids) {
        users
            .filter { it.uid.isNotBlank() && it.uid != currentUserUid && !it.isSuspended }
            .filter { UserIdentityPolicy.matchesUserSearch(it, searchQuery) }
            .sortedByDescending { it.uid in selectedUids }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color(0xFA0B1020),
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(NeonCyan, NeonViolet, NeonMagenta))),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .navigationBarsPadding()
                    .testTag("tag_people_sheet")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonViolet, NeonCyan))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Color.White)
                            }
                            Column {
                                Text(
                                    text = "Tag People",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${selectedUids.size} tagged",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close tag people", tint = TextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search followers or @username...", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonCyan) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tag_people_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 330.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (filteredUsers.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No matching users found.", color = TextSecondary)
                                }
                            }
                        } else {
                            items(filteredUsers, key = { it.uid }) { user ->
                                val isChecked = user.uid in selectedUids
                                Surface(
                                    onClick = {
                                        selectedUids = if (isChecked) selectedUids - user.uid else selectedUids + user.uid
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isChecked) NeonCyan.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isChecked) NeonCyan else Color.White.copy(alpha = 0.08f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("tag_user_row_${user.uid}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UserAvatar(
                                            photoUrl = user.photoUrl,
                                            displayName = user.displayName,
                                            size = 40.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.displayName.ifBlank { "X Flox User" },
                                                color = TextPrimary,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val handle = user.handle.formatAtUsername()
                                            if (handle.isNotBlank()) {
                                                Text(
                                                    text = handle,
                                                    color = TextSecondary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = {
                                                selectedUids = if (it) selectedUids + user.uid else selectedUids - user.uid
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = NeonCyan,
                                                checkmarkColor = Color(0xFF040914)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onConfirm(selectedUids)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color(0xFF040914)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("tag_people_done_button")
                    ) {
                        Text("Done (${selectedUids.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HideFromDialog(
    users: List<UserProfile>,
    currentUserUid: String,
    initiallyHidden: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var hiddenUids by remember(initiallyHidden) { mutableStateOf(initiallyHidden) }

    val filteredUsers = remember(users, currentUserUid, searchQuery, hiddenUids) {
        users
            .filter { it.uid.isNotBlank() && it.uid != currentUserUid && !it.isSuspended }
            .filter { UserIdentityPolicy.matchesUserSearch(it, searchQuery) }
            .sortedByDescending { it.uid in hiddenUids }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Color(0xFA0B1020),
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(NeonMagenta, NeonViolet, NeonCyan))),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
                    .navigationBarsPadding()
                    .testTag("hide_from_sheet")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonMagenta, NeonViolet))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = Color.White)
                            }
                            Column {
                                Text(
                                    text = "Hide From",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${hiddenUids.size} selected followers won't see this",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonMagenta
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close hide from", tint = TextSecondary)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search name or @username...", color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonMagenta) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hide_from_search_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonMagenta,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp, max = 330.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (filteredUsers.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No matching followers found.", color = TextSecondary)
                                }
                            }
                        } else {
                            items(filteredUsers, key = { it.uid }) { user ->
                                val isHidden = user.uid in hiddenUids
                                Surface(
                                    onClick = {
                                        hiddenUids = if (isHidden) hiddenUids - user.uid else hiddenUids + user.uid
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isHidden) NeonMagenta.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isHidden) NeonMagenta else Color.White.copy(alpha = 0.08f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("hide_user_row_${user.uid}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UserAvatar(
                                            photoUrl = user.photoUrl,
                                            displayName = user.displayName,
                                            size = 40.dp
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = user.displayName.ifBlank { "X Flox User" },
                                                color = TextPrimary,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val handle = user.handle.formatAtUsername()
                                            if (handle.isNotBlank()) {
                                                Text(
                                                    text = handle,
                                                    color = TextSecondary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Checkbox(
                                            checked = isHidden,
                                            onCheckedChange = {
                                                hiddenUids = if (it) hiddenUids + user.uid else hiddenUids - user.uid
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = NeonMagenta,
                                                checkmarkColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onConfirm(hiddenUids)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonMagenta,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("hide_from_done_button")
                    ) {
                        Text("Apply Stealth (${hiddenUids.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TextOverlayEditorDialog(
    initialText: String = "",
    initialColor: Color = Color.White,
    initialFontIndex: Int = 0,
    onAddOverlay: (ComposerTextOverlay) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initialText) }
    var selectedColor by remember { mutableStateOf(initialColor) }
    var fontIndex by remember { mutableIntStateOf(initialFontIndex) }
    val fontLabels = listOf("Cyber", "Serif", "Mono", "Italic")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFA0B1020),
                border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(NeonCyan, NeonMagenta))),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable(enabled = false) {}
                    .testTag("text_overlay_editor_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, tint = NeonCyan)
                            Text(
                                text = "Add Text Overlay",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close text editor", tint = TextSecondary)
                        }
                    }

                    // Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF10182B))
                            .border(1.dp, selectedColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = text.ifBlank { "Neon preview text" },
                            color = selectedColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = overlayFontFamily(fontIndex),
                            fontStyle = overlayFontStyle(fontIndex),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= 80) text = it },
                        placeholder = { Text("Type your text...", color = TextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("text_overlay_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(fontLabels.indices.toList()) { idx ->
                            val active = fontIndex == idx
                            Surface(
                                onClick = { fontIndex = idx },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) NeonCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, if (active) NeonCyan else Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = fontLabels[idx],
                                        color = if (active) NeonCyan else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = overlayFontFamily(idx),
                                        fontStyle = overlayFontStyle(idx)
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(OverlayNeonColors) { color ->
                            val isSelected = selectedColor == color
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedColor = color },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val trimmed = text.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddOverlay(
                                    ComposerTextOverlay(
                                        text = trimmed,
                                        colorArgb = selectedColor.toArgb().toLong(),
                                        fontStyleIndex = fontIndex
                                    )
                                )
                            }
                            onDismiss()
                        },
                        enabled = text.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonMint,
                            contentColor = Color(0xFF040914)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("text_overlay_apply_button")
                    ) {
                        Text("Place on Media", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
