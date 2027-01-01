package com.arshfaris.xflox.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class LocationPlace(
    val name: String,
    val displayName: String,
    val cityArea: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val isCurrentGps: Boolean = false
)

object LocationPlacesService {

    private const val NOMINATIM_USER_AGENT = "XFlox-Android/1.0 (https://xflox.app)"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentGpsLocation(context: Context): Result<List<LocationPlace>> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission not granted"))
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val location: Location? = runCatching {
            val cts = CancellationTokenSource()
            suspendCancellableCoroutine<Location?> { cont ->
                cont.invokeOnCancellation { cts.cancel() }
                fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }.getOrNull() ?: runCatching {
            suspendCancellableCoroutine<Location?> { cont ->
                fusedClient.lastLocation
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }
        }.getOrNull()

        if (location == null) {
            return Result.failure(IllegalStateException("Unable to detect current GPS location. Please enable Location/GPS and try again."))
        }

        val addresses = reverseGeocode(context, location.latitude, location.longitude)
        val places = buildPlacesFromAddresses(
            addresses = addresses,
            lat = location.latitude,
            lng = location.longitude
        )

        if (places.isNotEmpty()) {
            return Result.success(places)
        }

        val nominatimFallback = reverseGeocodeNominatim(location.latitude, location.longitude)
        if (nominatimFallback.isNotEmpty()) {
            return Result.success(nominatimFallback)
        }

        val coordLabel = String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
        return Result.success(
            listOf(
                LocationPlace(
                    name = "Current Location",
                    displayName = "GPS • $coordLabel",
                    cityArea = coordLabel,
                    lat = location.latitude,
                    lng = location.longitude,
                    isCurrentGps = true
                )
            )
        )
    }

    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lng: Double
    ): List<Address> = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext emptyList()
        val geocoder = Geocoder(context, Locale.getDefault())
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<List<Address>> { cont ->
                    geocoder.getFromLocation(lat, lng, 5) { list ->
                        if (cont.isActive) cont.resume(list)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 5).orEmpty()
            }
        }.getOrDefault(emptyList())
    }

    private fun buildPlacesFromAddresses(
        addresses: List<Address>,
        lat: Double,
        lng: Double
    ): List<LocationPlace> {
        val seen = LinkedHashSet<String>()
        val results = mutableListOf<LocationPlace>()

        for (address in addresses) {
            val city = address.locality ?: address.subAdminArea.orEmpty()
            val area = address.subLocality ?: address.thoroughfare.orEmpty()
            val landmark = address.featureName?.takeIf {
                it.isNotBlank() && it != address.subThoroughfare && it != address.postalCode
            }.orEmpty()
            val state = address.adminArea.orEmpty()
            val country = address.countryName.orEmpty()

            val cityAreaParts = listOf(area, city, state, country)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
            val cityArea = cityAreaParts.joinToString(", ")

            val candidates = listOfNotNull(
                if (landmark.isNotBlank() && city.isNotBlank() && !landmark.equals(city, ignoreCase = true)) {
                    LocationPlace(
                        name = landmark,
                        displayName = listOf(landmark, cityArea).filter { it.isNotBlank() }.distinct().joinToString(", "),
                        cityArea = cityArea,
                        lat = lat,
                        lng = lng,
                        isCurrentGps = true
                    )
                } else null,
                if (area.isNotBlank() && city.isNotBlank()) {
                    LocationPlace(
                        name = "$area, $city",
                        displayName = cityArea,
                        cityArea = listOf(state, country).filter { it.isNotBlank() }.joinToString(", "),
                        lat = lat,
                        lng = lng,
                        isCurrentGps = true
                    )
                } else null,
                if (city.isNotBlank()) {
                    LocationPlace(
                        name = city,
                        displayName = listOf(city, state, country).filter { it.isNotBlank() }.distinct().joinToString(", "),
                        cityArea = listOf(state, country).filter { it.isNotBlank() }.joinToString(", "),
                        lat = lat,
                        lng = lng,
                        isCurrentGps = true
                    )
                } else null
            )

            for (candidate in candidates) {
                val key = candidate.name.lowercase(Locale.ROOT)
                if (seen.add(key)) {
                    results.add(candidate)
                }
            }
        }
        return results
    }

    private suspend fun reverseGeocodeNominatim(lat: Double, lng: Double): List<LocationPlace> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://nominatim.openstreetmap.org/reverse?format=json&addressdetails=1&lat=$lat&lon=$lng"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", NOMINATIM_USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext emptyList()
                    val body = response.body?.string().orEmpty()
                    parseNominatimReverseJson(body, lat, lng)
                }
            }.getOrDefault(emptyList())
        }

    suspend fun searchPlacesNominatim(query: String): Result<List<LocationPlace>> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.length < 2) {
                return@withContext Result.success(emptyList())
            }
            runCatching {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val url = "https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&limit=15&q=$encoded"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", NOMINATIM_USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Location search failed (${response.code})")
                    }
                    val body = response.body?.string().orEmpty()
                    parseNominatimSearchJson(body)
                }
            }
        }

    fun parseNominatimSearchJson(rawJson: String): List<LocationPlace> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(rawJson)
            val results = mutableListOf<LocationPlace>()
            val seen = HashSet<String>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val displayName = obj.optString("display_name").trim()
                val lat = obj.optString("lat").toDoubleOrNull() ?: obj.optDouble("lat", 0.0)
                val lng = obj.optString("lon").toDoubleOrNull() ?: obj.optDouble("lon", 0.0)
                if (displayName.isBlank()) continue

                val address = obj.optJSONObject("address")
                val shortName = obj.optString("name").trim().ifBlank {
                    address?.optString("attraction")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("amenity")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("neighbourhood")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("suburb")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("city")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                        ?: address?.optString("village")?.takeIf { it.isNotBlank() }
                        ?: displayName.substringBefore(",").trim()
                }
                val city = address?.optString("city")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("county")?.takeIf { it.isNotBlank() }
                    .orEmpty()
                val state = address?.optString("state").orEmpty()
                val country = address?.optString("country").orEmpty()
                val cityArea = listOf(city, state, country)
                    .map { it.trim() }
                    .filter { it.isNotBlank() && !it.equals(shortName, ignoreCase = true) }
                    .distinct()
                    .joinToString(", ")

                val key = "${shortName.lowercase(Locale.ROOT)}|${cityArea.lowercase(Locale.ROOT)}"
                if (seen.add(key)) {
                    results.add(
                        LocationPlace(
                            name = shortName,
                            displayName = displayName,
                            cityArea = cityArea.ifBlank { displayName },
                            lat = lat,
                            lng = lng,
                            isCurrentGps = false
                        )
                    )
                }
            }
            results
        }.getOrDefault(emptyList())
    }

    fun parseNominatimReverseJson(rawJson: String, lat: Double, lng: Double): List<LocationPlace> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val obj = JSONObject(rawJson)
            val displayName = obj.optString("display_name").trim()
            if (displayName.isBlank()) return emptyList()
            val address = obj.optJSONObject("address")
            val name = obj.optString("name").trim().ifBlank {
                address?.optString("suburb")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("neighbourhood")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("city")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("village")?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBefore(",").trim()
            }
            val city = address?.optString("city")?.takeIf { it.isNotBlank() }
                ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                .orEmpty()
            val state = address?.optString("state").orEmpty()
            val country = address?.optString("country").orEmpty()
            val cityArea = listOf(city, state, country)
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals(name, ignoreCase = true) }
                .distinct()
                .joinToString(", ")
            listOf(
                LocationPlace(
                    name = name,
                    displayName = displayName,
                    cityArea = cityArea,
                    lat = lat,
                    lng = lng,
                    isCurrentGps = true
                )
            )
        }.getOrDefault(emptyList())
    }

    fun openLocationInMaps(
        context: Context,
        locationName: String,
        lat: Double = 0.0,
        lng: Double = 0.0
    ) {
        val cleanName = locationName.trim()
        if (cleanName.isBlank() && lat == 0.0 && lng == 0.0) return

        val encodedQuery = Uri.encode(cleanName.ifBlank { "$lat,$lng" })
        val geoUri = if (lat != 0.0 || lng != 0.0) {
            Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedQuery)")
        } else {
            Uri.parse("geo:0,0?q=$encodedQuery")
        }

        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(mapIntent)
            true
        }.getOrDefault(false)

        if (!launched) {
            val webUrl = if (lat != 0.0 || lng != 0.0) {
                "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
            } else {
                "https://www.google.com/maps/search/?api=1&query=$encodedQuery"
            }
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }
}
