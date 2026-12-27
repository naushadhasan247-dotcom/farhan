package com.arshfaris.xflox.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.media.ImageCompressionUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

class SupabaseStorageService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun uploadMedia(
        uri: Uri,
        folder: String,
        fallbackMimeType: String = "image/jpeg",
        extension: String = "jpg"
    ): Result<String> = withContext(Dispatchers.IO) {
        var tempCompressedFile: File? = null
        try {
            val detectedMime = context.contentResolver.getType(uri) ?: fallbackMimeType
            val extLower = extension.trim().lowercase()
            val isVideoOrAudio = detectedMime.startsWith("video/") ||
                detectedMime.startsWith("audio/") ||
                extLower in setOf("mp4", "m4a", "aac", "mp3", "mov", "webm")
            val isAnimatedOrAlreadyWebp = extLower == "gif" ||
                extLower == "webp" ||
                detectedMime.equals("image/gif", ignoreCase = true) ||
                detectedMime.equals("image/webp", ignoreCase = true)

            var effectiveUri = uri
            var effectiveMime = fallbackMimeType
            var effectiveExt = extension

            if (!isVideoOrAudio && !isAnimatedOrAlreadyWebp) {
                val webpUri = ImageCompressionUtils.compressImageToTempWebpFile(
                    context = context,
                    uri = uri,
                    maxDimPx = 1080,
                    quality = 78
                ).getOrNull()
                if (webpUri != null) {
                    effectiveUri = webpUri
                    effectiveMime = "image/webp"
                    effectiveExt = "webp"
                    tempCompressedFile = webpUri.path?.let { File(it) }
                }
            }

            var lastError: Throwable? = null

            // 1. Primary: Cloudinary for all user reels, vlogs, feed posts, stories & profile photos
            if (AppConfig.isCloudinaryConfigured()) {
                val cloudinaryResult = uploadToCloudinary(
                    uri = effectiveUri,
                    folder = folder,
                    fallbackMimeType = effectiveMime,
                    extension = effectiveExt
                )
                if (cloudinaryResult.isSuccess) {
                    return@withContext cloudinaryResult
                }
                lastError = cloudinaryResult.exceptionOrNull()
                Log.w(
                    "MediaStorage",
                    "Cloudinary upload fallback triggered: ${lastError?.message}"
                )
            }

            // 2. Secondary fallback: Supabase Storage bucket
            if (AppConfig.isSupabaseConfigured()) {
                val supabaseResult = uploadToSupabase(
                    uri = effectiveUri,
                    folder = folder,
                    fallbackMimeType = effectiveMime,
                    extension = effectiveExt
                )
                if (supabaseResult.isSuccess) {
                    return@withContext supabaseResult
                }
                lastError = supabaseResult.exceptionOrNull() ?: lastError
                Log.w(
                    "MediaStorage",
                    "Supabase Storage upload fallback triggered: ${supabaseResult.exceptionOrNull()?.message}"
                )
            }

            // 3. Last-resort fallback: Firebase Storage (attempted without requiring Google Sign-In)
            val fbResult = runCatching {
                uploadToFirebaseStorage(
                    uri = effectiveUri,
                    folder = folder,
                    fallbackMimeType = effectiveMime,
                    extension = effectiveExt
                )
            }.getOrNull()
            if (fbResult != null && fbResult.isSuccess) {
                return@withContext fbResult
            }
            lastError = fbResult?.exceptionOrNull() ?: lastError

            Result.failure(
                lastError ?: IllegalStateException(
                    "Media upload failed. Check your internet connection and storage configuration."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { tempCompressedFile?.delete() }
        }
    }

    suspend fun uploadVoiceNote(
        uri: Uri,
        chatId: String,
        fallbackMimeType: String = "audio/mp4",
        extension: String = "m4a"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            var lastError: Throwable? = null
            if (AppConfig.isSupabaseConfigured()) {
                val sbVoiceResult = SupabaseClient.uploadVoiceNote(
                    context = context,
                    uri = uri,
                    chatId = chatId,
                    fallbackMimeType = fallbackMimeType,
                    extension = extension
                )
                if (sbVoiceResult.isSuccess) {
                    return@withContext sbVoiceResult
                }
                lastError = sbVoiceResult.exceptionOrNull()
                Log.w("MediaStorage", "voice_notes bucket fallback triggered: ${lastError?.message}")
            }
            val fallback = uploadMedia(
                uri = uri,
                folder = "chat_voice/$chatId",
                fallbackMimeType = fallbackMimeType,
                extension = extension
            )
            if (fallback.isSuccess) return@withContext fallback
            Result.failure(fallback.exceptionOrNull() ?: lastError ?: IllegalStateException("Voice upload failed"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Uploads Reel videos directly to Firebase Storage (`reels/<uid>/<uuid>.mp4`)
     * so Supabase storage capacity is preserved exclusively for chat/profile data.
     */
    suspend fun uploadReelToFirebaseStorage(
        uri: Uri,
        userId: String,
        extension: String = "mp4"
    ): Result<String> = withContext(Dispatchers.IO) {
        val safeUid = userId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "guest" }
        val ext = extension.trim().lowercase().ifBlank { "mp4" }
        try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)?.takeIf { it.startsWith("video/") } ?: "video/mp4"
            val fileName = "${UUID.randomUUID()}.$ext"
            val objectPath = "reels/$safeUid/$fileName"
            val metadata = StorageMetadata.Builder()
                .setContentType(mimeType)
                .build()

            val ref = Firebase.storage.reference.child(objectPath)
            ref.putFile(uri, metadata).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    e.localizedMessage ?: "Firebase Storage reel upload failed. Check Storage rules in Firebase Console."
                )
            )
        }
    }

    private suspend fun uploadToFirebaseStorage(
        uri: Uri,
        folder: String,
        fallbackMimeType: String,
        extension: String
    ): Result<String> = try {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: fallbackMimeType
        val safeFolder = folder.trim('/').replace(Regex("[^a-zA-Z0-9/_-]"), "_")
        val fileName = "${UUID.randomUUID()}.$extension"
        val objectPath = "xflox/$safeFolder/$fileName"
        val metadata = StorageMetadata.Builder()
            .setContentType(mimeType)
            .build()

        val ref = Firebase.storage.reference.child(objectPath)
        ref.putFile(uri, metadata).await()
        val downloadUrl = ref.downloadUrl.await().toString()
        Result.success(downloadUrl)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun uploadToCloudinary(
        uri: Uri,
        folder: String,
        fallbackMimeType: String,
        extension: String
    ): Result<String> {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: fallbackMimeType
        val isVideoOrAudio = mimeType.startsWith("video/") ||
            mimeType.startsWith("audio/") ||
            extension.equals("mp4", ignoreCase = true) ||
            extension.equals("m4a", ignoreCase = true) ||
            extension.equals("aac", ignoreCase = true) ||
            extension.equals("mp3", ignoreCase = true)
        val resourceType = if (isVideoOrAudio) "video" else "image"

        val cloudName = AppConfig.CLOUDINARY_CLOUD_NAME
        val uploadPreset = AppConfig.CLOUDINARY_UPLOAD_PRESET
        val fileName = "${UUID.randomUUID()}.$extension"
        val safeFolder = "xflox/${folder.trim('/')}"
        val uploadUrl = "https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload"

        val tempFile = File.createTempFile("xflox_cld_", ".$extension", context.cacheDir)
        return try {
            val copied = resolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return Result.failure(IllegalStateException("Unable to read selected file"))

            if (copied <= 0L || tempFile.length() <= 0L) {
                return Result.failure(IllegalStateException("Selected media file is empty"))
            }

            val mediaBody = tempFile.asRequestBody(mimeType.toMediaType())

            // Unsigned upload_preset requests MUST NOT include api_key without signature & timestamp,
            // otherwise Cloudinary rejects the upload with 400/401 signature error.
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", fileName, mediaBody)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart("folder", safeFolder)

            val request = Request.Builder()
                .url(uploadUrl)
                .post(multipart.build())
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errorMessage = runCatching {
                        JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
                    }.getOrNull().orEmpty().ifBlank { "Cloudinary upload failed (${response.code})" }
                    return Result.failure(IllegalStateException(errorMessage))
                }

                val json = JSONObject(rawBody)
                val secureUrl = json.optString("secure_url")
                    .ifBlank { json.optString("url").replaceFirst("http://", "https://") }
                if (secureUrl.isBlank()) {
                    return Result.failure(IllegalStateException("Upload completed without a media link"))
                }
                Result.success(secureUrl)
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private suspend fun uploadToSupabase(
        uri: Uri,
        folder: String,
        fallbackMimeType: String,
        extension: String
    ): Result<String> = SupabaseClient.uploadMedia(
        context = context,
        uri = uri,
        folder = folder,
        fallbackMimeType = fallbackMimeType,
        extension = extension
    )

    companion object {
        suspend fun uploadStoreAsset(
            context: Context,
            uri: Uri,
            folder: String,
            mimeType: String,
            extension: String
        ): Result<String> = SupabaseClient.uploadStoreAsset(
            context = context,
            uri = uri,
            folder = folder,
            fallbackMimeType = mimeType,
            extension = extension
        )
    }
}
