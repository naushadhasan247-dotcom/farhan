package com.arshfaris.xflox.media

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.arshfaris.xflox.data.CloudMediaStorageService
import com.arshfaris.xflox.data.XfloxRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume

private const val TAG = "XfloxVideoUpload"
private const val COMPRESS_THRESHOLD_BYTES = 8L * 1024L * 1024L

/**
 * Compresses large videos using hardware MediaCodec via Media3 [Transformer] (capped at 720p H.264)
 * and uploads them cleanly in the background so the chat UI stays completely responsive.
 */
object ChatVideoCompressor {

    fun copyUriToTempFile(context: Context, uri: Uri, prefix: String = "xflox_vid"): File? = runCatching {
        val dir = File(context.cacheDir, "chat_video_uploads").apply { mkdirs() }
        val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.mp4")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
        } ?: return null
        outFile.takeIf { it.exists() && it.length() > 0L }
    }.getOrNull()

    @OptIn(UnstableApi::class)
    suspend fun compressIfLarge(context: Context, inputFile: File): File {
        if (!inputFile.exists() || inputFile.length() <= COMPRESS_THRESHOLD_BYTES) {
            return inputFile
        }
        val outputFile = File(
            inputFile.parentFile ?: context.cacheDir,
            "cmp_${System.currentTimeMillis()}.mp4"
        )
        return withContext(Dispatchers.Main.immediate) {
            val succeeded = suspendCancellableCoroutine<Boolean> { cont ->
                try {
                    val transformer = Transformer.Builder(context.applicationContext)
                        .setVideoMimeType(MimeTypes.VIDEO_H264)
                        .setAudioMimeType(MimeTypes.AUDIO_AAC)
                        .addListener(object : Transformer.Listener {
                            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                                if (cont.isActive) cont.resume(true)
                            }

                            override fun onError(
                                composition: Composition,
                                exportResult: ExportResult,
                                exportException: ExportException
                            ) {
                                Log.w(TAG, "Hardware compression skipped: ${exportException.message}")
                                if (cont.isActive) cont.resume(false)
                            }
                        })
                        .build()

                    val mediaItem = MediaItem.fromUri(Uri.fromFile(inputFile))
                    val effects = Effects(
                        emptyList(),
                        listOf(Presentation.createForHeight(720))
                    )
                    val editedItem = EditedMediaItem.Builder(mediaItem)
                        .setEffects(effects)
                        .build()

                    cont.invokeOnCancellation {
                        runCatching { transformer.cancel() }
                    }
                    transformer.start(editedItem, outputFile.absolutePath)
                } catch (t: Throwable) {
                    Log.w(TAG, "Transformer unavailable, uploading original: ${t.message}")
                    if (cont.isActive) cont.resume(false)
                }
            }
            if (succeeded && outputFile.exists() && outputFile.length() in 1L until inputFile.length()) {
                outputFile
            } else {
                runCatching { outputFile.delete() }
                inputFile
            }
        }
    }
}

class ChatVideoUploadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val localPath = inputData.getString(KEY_LOCAL_PATH).orEmpty()
        val chatId = inputData.getString(KEY_CHAT_ID).orEmpty()
        val senderUid = inputData.getString(KEY_SENDER_UID).orEmpty()
        val peerUid = inputData.getString(KEY_PEER_UID).orEmpty()
        val msgId = inputData.getString(KEY_MSG_ID).orEmpty()
        val selfDestructSeconds = inputData.getLong(KEY_SELF_DESTRUCT, 0L)
        val isVanish = inputData.getBoolean(KEY_IS_VANISH, false)
        val createdAt = inputData.getLong(KEY_CREATED_AT, System.currentTimeMillis())

        val sourceFile = File(localPath)
        if (!sourceFile.exists() || chatId.isBlank() || peerUid.isBlank() || msgId.isBlank()) {
            return@withContext Result.failure()
        }

        val fileToUpload = ChatVideoCompressor.compressIfLarge(applicationContext, sourceFile)
        val uploadUri = Uri.fromFile(fileToUpload)

        val storageService = CloudMediaStorageService(applicationContext)
        val resolved = storageService.uploadVideoFile(
            file = fileToUpload,
            folder = "xflox/chat_videos/$chatId",
            mimeType = "video/mp4"
        )

        val remoteUrl = resolved.getOrNull()
        if (remoteUrl.isNullOrBlank()) {
            if (fileToUpload != sourceFile) runCatching { fileToUpload.delete() }
            return@withContext if (runAttemptCount < 2) Result.retry() else Result.failure()
        }

        val repo = XfloxRepository(applicationContext)
        val sendRes = repo.sendMessageWithId(
            chatId = chatId,
            messageId = msgId,
            receiverUid = peerUid,
            text = "",
            videoUrl = remoteUrl,
            selfDestructSeconds = selfDestructSeconds,
            isVanish = isVanish
        )

        if (fileToUpload != sourceFile) runCatching { fileToUpload.delete() }
        runCatching { sourceFile.delete() }

        if (sendRes.isSuccess) {
            Result.success()
        } else {
            if (runAttemptCount < 2) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_LOCAL_PATH = "local_path"
        const val KEY_CHAT_ID = "chat_id"
        const val KEY_SENDER_UID = "sender_uid"
        const val KEY_PEER_UID = "peer_uid"
        const val KEY_MSG_ID = "msg_id"
        const val KEY_SELF_DESTRUCT = "self_destruct"
        const val KEY_IS_VANISH = "is_vanish"
        const val KEY_CREATED_AT = "created_at"

        fun enqueue(
            context: Context,
            localPath: String,
            chatId: String,
            senderUid: String,
            peerUid: String,
            msgId: String,
            selfDestructSeconds: Long,
            isVanish: Boolean,
            createdAt: Long
        ) {
            val req = OneTimeWorkRequestBuilder<ChatVideoUploadWorker>()
                .setInputData(
                    Data.Builder()
                        .putString(KEY_LOCAL_PATH, localPath)
                        .putString(KEY_CHAT_ID, chatId)
                        .putString(KEY_SENDER_UID, senderUid)
                        .putString(KEY_PEER_UID, peerUid)
                        .putString(KEY_MSG_ID, msgId)
                        .putLong(KEY_SELF_DESTRUCT, selfDestructSeconds)
                        .putBoolean(KEY_IS_VANISH, isVanish)
                        .putLong(KEY_CREATED_AT, createdAt)
                        .build()
                )
                .build()
            runCatching {
                WorkManager.getInstance(context.applicationContext).enqueue(req)
            }
        }
    }
}
