package com.arshfaris.xflox.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class MusicAttachment(
    val title: String,
    val artist: String,
    val audioUrlOrUri: String,
    val isLocalFile: Boolean,
    val artworkUrl: String = "",
    val durationLabel: String = ""
)

data class OnlineMusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String,
    val previewUrl: String,
    val durationLabel: String
) {
    fun toAttachment(): MusicAttachment = MusicAttachment(
        title = title,
        artist = artist,
        audioUrlOrUri = previewUrl,
        isLocalFile = false,
        artworkUrl = artworkUrl,
        durationLabel = durationLabel
    )
}

object OnlineMusicService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun searchTracks(query: String): Result<List<OnlineMusicTrack>> =
        withContext(Dispatchers.IO) {
            try {
                val term = query.trim().ifBlank { "Bollywood trending hits" }
                val encoded = URLEncoder.encode(term, "UTF-8")
                val url = "https://itunes.apple.com/search?media=music&entity=song&limit=18&term=$encoded"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IllegalStateException("Music search failed (${response.code})")
                        )
                    }
                    val body = response.body?.string().orEmpty()
                    val root = JSONObject(body)
                    val results = root.optJSONArray("results") ?: return@withContext Result.success(emptyList())
                    val tracks = buildList {
                        for (i in 0 until results.length()) {
                            val obj = results.optJSONObject(i) ?: continue
                            val previewUrl = obj.optString("previewUrl").trim()
                            val title = obj.optString("trackName").trim()
                            if (previewUrl.isBlank() || title.isBlank()) continue
                            val artist = obj.optString("artistName").trim().ifBlank { "Unknown Artist" }
                            val trackId = obj.optLong("trackId", i.toLong()).toString()
                            val artwork = obj.optString("artworkUrl100").trim()
                            val millis = obj.optLong("trackTimeMillis", 30_000L).coerceAtLeast(1000L)
                            add(
                                OnlineMusicTrack(
                                    id = trackId,
                                    title = title,
                                    artist = artist,
                                    artworkUrl = artwork,
                                    previewUrl = previewUrl,
                                    durationLabel = formatPreviewDuration(millis)
                                )
                            )
                        }
                    }
                    Result.success(tracks)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun resolveLocalAudioInfo(context: Context, uri: Uri): MusicAttachment {
        var displayName = ""
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            displayName = cursor.getString(idx).orEmpty()
                        }
                    }
                }
        }

        var metaTitle = ""
        var metaArtist = ""
        var durationStr = ""
        val retriever = MediaMetadataRetriever()
        runCatching {
            retriever.setDataSource(context, uri)
            metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE).orEmpty().trim()
            metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty().trim()
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            if (durMs > 0L) {
                durationStr = formatPreviewDuration(durMs)
            }
        }
        runCatching { retriever.release() }

        val fallbackTitle = displayName.substringBeforeLast('.').ifBlank { "Device Audio" }
        return MusicAttachment(
            title = metaTitle.ifBlank { fallbackTitle }.take(70),
            artist = metaArtist.ifBlank { "My Audio Library" }.take(50),
            audioUrlOrUri = uri.toString(),
            isLocalFile = true,
            artworkUrl = "",
            durationLabel = durationStr
        )
    }

    private fun formatPreviewDuration(millis: Long): String {
        val totalSec = (millis / 1000L).toInt().coerceAtLeast(1)
        val mins = totalSec / 60
        val secs = totalSec % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }
}
