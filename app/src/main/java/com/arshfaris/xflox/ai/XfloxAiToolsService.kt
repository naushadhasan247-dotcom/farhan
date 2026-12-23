package com.arshfaris.xflox.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "XfloxAiToolsService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_AUDIO_BYTES = 14 * 1024 * 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class XfloxAiToolsService {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createGeneralModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val smartRepliesSchema = Schema.obj(
        properties = mapOf(
            "replies" to Schema.array(
                items = Schema.string(description = "A concise natural chat reply under 8 words"),
                description = "Exactly 3 distinct natural reply options matching the conversation language and tone"
            )
        )
    )

    private fun smartRepliesConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = smartRepliesSchema
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryRepliesModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = smartRepliesConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val fallbackRepliesModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = smartRepliesConfig(ThinkingLevel.LOW)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI model hit transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateCaptionAndHashtags(
        context: Context,
        mediaUri: Uri,
        isVideo: Boolean,
        destinationLabel: String,
        filterName: String
    ): Result<String> = try {
        val bitmap = if (!isVideo) loadScaledBitmap(context, mediaUri, 960) else null
        val promptText = if (bitmap != null) {
            "Write a short, engaging social media caption (1-2 lines max, natural vibe) plus 4 to 5 trending hashtags for this photo being shared to $destinationLabel (filter: $filterName). Return ONLY the caption followed by hashtags, no quotes or extra labels."
        } else {
            "Write a short, catchy social media caption (1-2 lines max) plus 4 to 5 trending hashtags for a $destinationLabel video clip (visual filter style: $filterName). Return ONLY the caption and hashtags, no quotes or markdown."
        }

        val generated = runWithFallback { model ->
            val requestContent = content {
                if (bitmap != null) {
                    image(bitmap)
                }
                text(promptText)
            }
            val buffer = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
        bitmap?.recycle()

        if (generated.isBlank()) {
            Result.failure(IllegalStateException("Gemini returned an empty caption. Please try again."))
        } else {
            Result.success(generated.take(220))
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Caption generation timed out", e)
        Result.failure(IllegalStateException("Caption generation timed out. Check connection and try again."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Caption generation failed", e)
        Result.failure(e)
    }

    suspend fun translateChatMessage(
        text: String,
        preferredLanguageLabel: String = ""
    ): Result<String> {
        val clean = text.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Message is empty"))
        }
        return try {
            val targetHint = if (preferredLanguageLabel.contains("Hindi", ignoreCase = true)) {
                "If the message is in English, translate it into natural conversational Hindi (Devanagari). If it is already Hindi or Hinglish, translate it into clear natural English."
            } else {
                "Detect the language automatically: if the message is in Hindi/Hinglish/Urdu/other non-English language, translate into clear natural English; if it is in English, translate into natural Hindi (Devanagari)."
            }
            val prompt = "$targetHint Return ONLY the translated text without quotes or commentary.\n\nMessage:\n$clean"

            val translated = runWithFallback(primary = fallbackModel, fallback = primaryModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString().trim()
            }
            if (translated.isBlank()) {
                Result.failure(IllegalStateException("Translation returned empty output."))
            } else {
                Result.success(translated)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Translation timed out", e)
            Result.failure(IllegalStateException("Translation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed", e)
            Result.failure(e)
        }
    }

    suspend fun transcribeVoiceNote(audioUrl: String): Result<String> {
        if (audioUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("Voice note URL missing"))
        }
        return try {
            val (bytes, mimeType) = downloadAudioBytes(audioUrl)
            val promptContent = content {
                inlineData(bytes, mimeType)
                text("Transcribe the spoken audio accurately in its original language (Hindi, Hinglish, or English). Return ONLY the transcript text.")
            }
            val transcript = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString().trim()
            }
            if (transcript.isBlank()) {
                Result.failure(IllegalStateException("Could not detect clear speech in this voice note."))
            } else {
                Result.success(transcript)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Voice transcription timed out", e)
            Result.failure(IllegalStateException("Voice transcription timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Voice transcription failed", e)
            Result.failure(e)
        }
    }

    suspend fun suggestSmartReplies(
        recentMessages: List<Pair<Boolean, String>>,
        peerName: String
    ): Result<List<String>> {
        if (recentMessages.isEmpty()) {
            return Result.failure(IllegalArgumentException("Send or receive a message first to get smart replies"))
        }
        return try {
            val transcript = recentMessages.takeLast(6).joinToString("\n") { (isMine, msgText) ->
                val who = if (isMine) "Me" else peerName.ifBlank { "Friend" }
                "$who: ${msgText.take(140)}"
            }
            val prompt = "Based on this real chat conversation, generate 3 short, natural reply suggestions I can send next (match the user's language: Hindi, Hinglish, or English). Keep each reply under 7 words.\n\n$transcript"

            val jsonText = runWithFallback(
                primary = primaryRepliesModel,
                fallback = fallbackRepliesModel
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Smart reply model returned empty output."))
            }
            val arr = JSONObject(jsonText).optJSONArray("replies")
            val suggestions = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optString(i).trim()
                        if (item.isNotBlank()) add(item)
                    }
                }
            }.distinct().take(3)

            if (suggestions.isEmpty()) {
                Result.failure(IllegalStateException("No reply suggestions generated."))
            } else {
                Result.success(suggestions)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Smart replies timed out", e)
            Result.failure(IllegalStateException("Smart replies timed out. Try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart replies failed", e)
            Result.failure(e)
        }
    }

    private suspend fun downloadAudioBytes(url: String): Pair<ByteArray, String> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).get().build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Could not download voice note (HTTP ${response.code})")
                }
                val body = response.body
                    ?: throw IllegalStateException("Voice note audio was empty")
                val bytes = body.bytes()
                if (bytes.isEmpty()) {
                    throw IllegalStateException("Voice note audio was empty")
                }
                if (bytes.size > MAX_INLINE_AUDIO_BYTES) {
                    throw IllegalStateException("Voice note is too large for transcription (>14MB)")
                }
                val contentType = response.header("Content-Type")
                    ?.substringBefore(";")
                    ?.trim()
                    ?.takeIf { it.startsWith("audio/") }
                    ?: when {
                        url.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
                        url.endsWith(".ogg", ignoreCase = true) -> "audio/ogg"
                        url.endsWith(".wav", ignoreCase = true) -> "audio/wav"
                        else -> "audio/mp4"
                    }
                bytes to contentType
            }
        }

    private suspend fun loadScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        val w = info.size.width.coerceAtLeast(1)
                        val h = info.size.height.coerceAtLeast(1)
                        val scale = minOf(1f, maxDim.toFloat() / maxOf(w, h))
                        decoder.setTargetSize(
                            (w * scale).toInt().coerceAtLeast(1),
                            (h * scale).toInt().coerceAtLeast(1)
                        )
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                } else {
                    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, boundsOpts)
                    }
                    var sample = 1
                    val longest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                    while (longest / sample > maxDim) {
                        sample *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, decodeOpts)
                    }
                } ?: return@withContext null

                val w = decoded.width
                val h = decoded.height
                if (maxOf(w, h) <= maxDim) {
                    decoded
                } else {
                    val ratio = maxDim.toFloat() / maxOf(w, h)
                    Bitmap.createScaledBitmap(
                        decoded,
                        (w * ratio).toInt().coerceAtLeast(1),
                        (h * ratio).toInt().coerceAtLeast(1),
                        true
                    ).also {
                        if (it !== decoded) decoded.recycle()
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
}
