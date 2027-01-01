package com.arshfaris.xflox.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.arshfaris.xflox.config.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Sole media upload service for X Flox — uploads exclusively to **Cloudinary**.
 * Supports avatars, mandatory face verification selfies, feed photos, reels/videos,
 * stories, voice notes, chat media, and store app assets.
 */
class CloudMediaStorageService(
    private val context: Context? = null
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    fun isConfigured(): Boolean = AppConfig.isCloudinaryConfigured()

    private fun ensureConfigured(): Result<Pair<String, String>> {
        if (!AppConfig.isCloudinaryConfigured()) {
            return Result.failure(
                IllegalStateException(
                    "Cloudinary is not configured. Add CLOUDINARY_CLOUD_NAME and CLOUDINARY_UPLOAD_PRESET in Secrets."
                )
            )
        }
        return Result.success(AppConfig.CLOUDINARY_CLOUD_NAME to AppConfig.CLOUDINARY_UPLOAD_PRESET)
    }

    suspend fun uploadImageBytes(
        bytes: ByteArray,
        folder: String = "xflox/images",
        fileName: String = "img_${UUID.randomUUID()}.jpg",
        mimeType: String = "image/jpeg"
    ): Result<String> = uploadBytes(
        bytes = bytes,
        resourceType = "image",
        folder = folder,
        fileName = fileName,
        mimeType = mimeType
    )

    suspend fun uploadFaceVerificationSelfie(
        bytes: ByteArray,
        userId: String
    ): Result<String> = uploadBytes(
        bytes = bytes,
        resourceType = "image",
        folder = "xflox/face_verification",
        fileName = "face_${userId.ifBlank { UUID.randomUUID().toString() }}_${System.currentTimeMillis()}.jpg",
        mimeType = "image/jpeg"
    )

    suspend fun uploadVideoFile(
        file: File,
        folder: String = "xflox/reels",
        mimeType: String = "video/mp4"
    ): Result<String> = uploadFile(
        file = file,
        resourceType = "video",
        folder = folder,
        mimeType = mimeType
    )

    suspend fun uploadAudioFile(
        file: File,
        folder: String = "xflox/voice",
        mimeType: String = "audio/mp4"
    ): Result<String> = uploadFile(
        file = file,
        resourceType = "video", // Cloudinary serves audio under the video resource_type
        folder = folder,
        mimeType = mimeType
    )

    suspend fun uploadRawFile(
        file: File,
        folder: String = "xflox/files",
        mimeType: String = "application/octet-stream"
    ): Result<String> = uploadFile(
        file = file,
        resourceType = "raw",
        folder = folder,
        mimeType = mimeType
    )

    suspend fun uploadUri(
        uri: Uri,
        folder: String = "xflox/media",
        isVideo: Boolean = false,
        isAudio: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        val ctx = context ?: return@withContext Result.failure(
            IllegalStateException("Application context required to upload URI.")
        )
        runCatching {
            val resolver = ctx.contentResolver
            val resolvedMime = resolver.getType(uri)
                ?: when {
                    isVideo -> "video/mp4"
                    isAudio -> "audio/mp4"
                    else -> "image/jpeg"
                }
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime)
                ?: when {
                    isVideo -> "mp4"
                    isAudio -> "m4a"
                    else -> "jpg"
                }
            val tempFile = File.createTempFile("xflox_upload_", ".$ext", ctx.cacheDir)
            try {
                resolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("Could not read selected file.")
                val resType = when {
                    isVideo || isAudio || resolvedMime.startsWith("video/") || resolvedMime.startsWith("audio/") -> "video"
                    resolvedMime.startsWith("image/") -> "image"
                    else -> "raw"
                }
                uploadFile(
                    file = tempFile,
                    resourceType = resType,
                    folder = folder,
                    mimeType = resolvedMime
                ).getOrThrow()
            } finally {
                tempFile.delete()
            }
        }
    }

    suspend fun uploadBytes(
        bytes: ByteArray,
        resourceType: String = "image",
        folder: String = "xflox/media",
        fileName: String = "upload_${UUID.randomUUID()}.jpg",
        mimeType: String = "image/jpeg"
    ): Result<String> = withContext(Dispatchers.IO) {
        val (cloudName, uploadPreset) = ensureConfigured().getOrElse {
            return@withContext Result.failure(it)
        }
        if (bytes.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Cannot upload empty file."))
        }
        runCatching {
            val url = "https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload"
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart("folder", folder)
                .addFormDataPart(
                    "file",
                    fileName,
                    bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                )
                .build()
            executeCloudinaryUpload(url, body)
        }
    }

    suspend fun uploadFile(
        file: File,
        resourceType: String = "auto",
        folder: String = "xflox/media",
        mimeType: String = "application/octet-stream"
    ): Result<String> = withContext(Dispatchers.IO) {
        val (cloudName, uploadPreset) = ensureConfigured().getOrElse {
            return@withContext Result.failure(it)
        }
        if (!file.exists() || file.length() <= 0L) {
            return@withContext Result.failure(IllegalArgumentException("File does not exist or is empty."))
        }
        runCatching {
            val url = "https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload"
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart("folder", folder)
                .addFormDataPart(
                    "file",
                    file.name,
                    file.asRequestBody(mimeType.toMediaTypeOrNull())
                )
                .build()
            executeCloudinaryUpload(url, body)
        }
    }

    private fun executeCloudinaryUpload(url: String, body: MultipartBody): String {
        val request = Request.Builder()
            .url(url)
            .post(body)
            .build()
        httpClient.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = runCatching { JSONObject(raw) }.getOrNull()
            if (!response.isSuccessful) {
                val err = json?.optJSONObject("error")?.optString("message")
                    ?.takeIf { it.isNotBlank() }
                    ?: "Cloudinary upload failed (${response.code})."
                throw IllegalStateException(err)
            }
            val secureUrl = json?.optString("secure_url")
                ?.ifBlank { json.optString("url") }
                .orEmpty()
                .trim()
            if (secureUrl.isBlank()) {
                throw IllegalStateException("Cloudinary response missing secure_url.")
            }
            return secureUrl
        }
    }

    suspend fun uploadMedia(
        uri: Uri,
        folder: String,
        fallbackMimeType: String = "image/jpeg",
        extension: String = "jpg"
    ): Result<String> {
        val lowerMime = fallbackMimeType.lowercase()
        val lowerExt = extension.lowercase()
        val isVideo = lowerMime.startsWith("video/") || lowerExt in setOf("mp4", "mov", "webm", "mkv")
        val isAudio = lowerMime.startsWith("audio/") || lowerExt in setOf("m4a", "mp3", "wav", "ogg", "aac")
        return uploadUri(
            uri = uri,
            folder = folder,
            isVideo = isVideo,
            isAudio = isAudio
        )
    }

    suspend fun uploadVoiceNote(
        uri: Uri,
        chatId: String,
        fallbackMimeType: String = "audio/mp4",
        extension: String = "m4a"
    ): Result<String> = uploadMedia(
        uri = uri,
        folder = "voice_notes/$chatId",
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
        ): Result<String> = CloudMediaStorageService(context).uploadMedia(
            uri = uri,
            folder = folder,
            fallbackMimeType = mimeType,
            extension = extension
        )
    }
}
