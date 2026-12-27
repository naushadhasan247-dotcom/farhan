package com.arshfaris.xflox.media

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.arshfaris.xflox.MainActivity
import com.arshfaris.xflox.R
import com.arshfaris.xflox.data.OnlineMusicTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicPlaybackUiState(
    val queue: List<OnlineMusicTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val categoryLabel: String = "Trending",
    val isServiceActive: Boolean = false
) {
    val currentTrack: OnlineMusicTrack?
        get() = queue.getOrNull(currentIndex)
}

/**
 * Singleton playback controller synced between [MusicPlaybackService] (background / lock screen)
 * and the JioSaavn-style Compose Music Player UI.
 */
object MusicPlayerController {
    const val CHANNEL_ID = "xflox_music_playback"
    const val NOTIFICATION_ID = 7704

    const val ACTION_PLAY_PAUSE = "com.arshfaris.xflox.music.ACTION_PLAY_PAUSE"
    const val ACTION_NEXT = "com.arshfaris.xflox.music.ACTION_NEXT"
    const val ACTION_PREV = "com.arshfaris.xflox.music.ACTION_PREV"
    const val ACTION_CLOSE = "com.arshfaris.xflox.music.ACTION_CLOSE"
    const val ACTION_START_QUEUE = "com.arshfaris.xflox.music.ACTION_START_QUEUE"

    private val _state = MutableStateFlow(MusicPlaybackUiState())
    val state: StateFlow<MusicPlaybackUiState> = _state.asStateFlow()

    internal var activeService: MusicPlaybackService? = null

    internal fun updateState(transform: (MusicPlaybackUiState) -> MusicPlaybackUiState) {
        _state.update(transform)
    }

    fun playQueue(
        context: Context,
        tracks: List<OnlineMusicTrack>,
        startIndex: Int,
        categoryLabel: String
    ) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        _state.value = MusicPlaybackUiState(
            queue = tracks,
            currentIndex = safeIdx,
            isPlaying = true,
            isBuffering = true,
            positionMs = 0L,
            durationMs = tracks[safeIdx].rawDurationMs,
            categoryLabel = categoryLabel,
            isServiceActive = true
        )
        val service = activeService
        if (service != null) {
            service.playCurrentIndex()
        } else {
            val intent = Intent(context.applicationContext, MusicPlaybackService::class.java).apply {
                action = ACTION_START_QUEUE
            }
            ContextCompat.startForegroundService(context.applicationContext, intent)
        }
    }

    fun togglePlayPause() {
        activeService?.togglePlayPause()
    }

    fun skipNext() {
        activeService?.skipNext()
    }

    fun skipPrevious() {
        activeService?.skipPrevious()
    }

    fun seekTo(positionMs: Long) {
        activeService?.seekTo(positionMs)
    }

    fun stopAndDismiss(context: Context) {
        val service = activeService
        if (service != null) {
            service.stopPlaybackAndSelf()
        } else {
            _state.value = MusicPlaybackUiState()
            context.stopService(Intent(context.applicationContext, MusicPlaybackService::class.java))
        }
    }
}

class MusicActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            MusicPlayerController.ACTION_PLAY_PAUSE -> MusicPlayerController.togglePlayPause()
            MusicPlayerController.ACTION_NEXT -> MusicPlayerController.skipNext()
            MusicPlayerController.ACTION_PREV -> MusicPlayerController.skipPrevious()
            MusicPlayerController.ACTION_CLOSE -> MusicPlayerController.stopAndDismiss(context)
        }
    }
}

/**
 * Foreground MediaPlayback Service keeping songs & Naat Sharif playing smoothly
 * in the background and on the lock screen with MediaStyle notification controls.
 */
class MusicPlaybackService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null
    private var artworkJob: Job? = null
    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    @Volatile
    private var cachedArtworkUrl: String = ""
    @Volatile
    private var cachedArtworkBitmap: Bitmap? = null

    override fun onCreate() {
        super.onCreate()
        MusicPlayerController.activeService = this
        ensureChannel()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                MusicPlayerController.updateState {
                    it.copy(
                        isPlaying = isPlaying,
                        isBuffering = player.playbackState == Player.STATE_BUFFERING
                    )
                }
                syncMediaSessionAndNotification()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        MusicPlayerController.updateState { it.copy(isBuffering = true) }
                    }
                    Player.STATE_READY -> {
                        val dur = player.duration.takeIf { it > 0L }
                            ?: MusicPlayerController.state.value.currentTrack?.rawDurationMs
                            ?: 30_000L
                        MusicPlayerController.updateState {
                            it.copy(isBuffering = false, durationMs = dur)
                        }
                        syncMediaSessionAndNotification()
                    }
                    Player.STATE_ENDED -> {
                        skipNext()
                    }
                    else -> Unit
                }
            }
        })
        exoPlayer = player

        mediaSession = MediaSession(this, "XfloxMusicSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    player.playWhenReady = true
                }

                override fun onPause() {
                    player.playWhenReady = false
                }

                override fun onSkipToNext() {
                    skipNext()
                }

                override fun onSkipToPrevious() {
                    skipPrevious()
                }

                override fun onSeekTo(pos: Long) {
                    seekTo(pos)
                }

                override fun onStop() {
                    stopPlaybackAndSelf()
                }
            })
            isActive = true
        }

        progressJob = scope.launch {
            while (true) {
                val p = exoPlayer
                if (p != null && p.isPlaying) {
                    val dur = p.duration.takeIf { it > 0L } ?: MusicPlayerController.state.value.durationMs
                    MusicPlayerController.updateState {
                        it.copy(positionMs = p.currentPosition.coerceAtLeast(0L), durationMs = dur)
                    }
                }
                delay(400L)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            MusicPlayerController.ACTION_PLAY_PAUSE -> togglePlayPause()
            MusicPlayerController.ACTION_NEXT -> skipNext()
            MusicPlayerController.ACTION_PREV -> skipPrevious()
            MusicPlayerController.ACTION_CLOSE -> stopPlaybackAndSelf()
            else -> {
                promoteForeground(buildNotification())
                playCurrentIndex()
            }
        }
        return START_NOT_STICKY
    }

    fun playCurrentIndex() {
        val current = MusicPlayerController.state.value.currentTrack ?: return
        val player = exoPlayer ?: return
        promoteForeground(buildNotification())
        player.setMediaItem(MediaItem.fromUri(Uri.parse(current.previewUrl)))
        player.prepare()
        player.playWhenReady = true
        MusicPlayerController.updateState {
            it.copy(isPlaying = true, isBuffering = true, positionMs = 0L, durationMs = current.rawDurationMs)
        }
        loadArtworkAsync(current.artworkUrl)
        syncMediaSessionAndNotification()
    }

    private fun loadArtworkAsync(url: String) {
        val clean = url.trim()
        if (clean.isBlank() || !clean.startsWith("http")) {
            cachedArtworkUrl = ""
            cachedArtworkBitmap = null
            return
        }
        if (clean == cachedArtworkUrl && cachedArtworkBitmap != null) return
        artworkJob?.cancel()
        artworkJob = scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL(clean).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 6_000
                        readTimeout = 8_000
                        instanceFollowRedirects = true
                    }
                    conn.inputStream.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
            if (bitmap != null && MusicPlayerController.state.value.currentTrack?.artworkUrl?.trim() == clean) {
                cachedArtworkUrl = clean
                cachedArtworkBitmap = bitmap
                syncMediaSessionAndNotification()
            }
        }
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying || player.playWhenReady) {
            player.playWhenReady = false
            player.pause()
        } else {
            player.playWhenReady = true
            player.play()
        }
        syncMediaSessionAndNotification()
    }

    fun skipNext() {
        val s = MusicPlayerController.state.value
        if (s.queue.isEmpty()) return
        val nextIdx = (s.currentIndex + 1) % s.queue.size
        MusicPlayerController.updateState {
            it.copy(currentIndex = nextIdx, positionMs = 0L, durationMs = s.queue[nextIdx].rawDurationMs)
        }
        playCurrentIndex()
    }

    fun skipPrevious() {
        val s = MusicPlayerController.state.value
        if (s.queue.isEmpty()) return
        val player = exoPlayer
        if (player != null && player.currentPosition > 3_500L) {
            player.seekTo(0L)
            MusicPlayerController.updateState { it.copy(positionMs = 0L) }
            return
        }
        val prevIdx = if (s.currentIndex <= 0) s.queue.lastIndex else s.currentIndex - 1
        MusicPlayerController.updateState {
            it.copy(currentIndex = prevIdx, positionMs = 0L, durationMs = s.queue[prevIdx].rawDurationMs)
        }
        playCurrentIndex()
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val target = positionMs.coerceAtLeast(0L)
        player.seekTo(target)
        MusicPlayerController.updateState { it.copy(positionMs = target) }
        syncMediaSessionAndNotification()
    }

    fun stopPlaybackAndSelf() {
        runCatching {
            exoPlayer?.playWhenReady = false
            exoPlayer?.stop()
        }
        MusicPlayerController.updateState {
            it.copy(isPlaying = false, isBuffering = false, isServiceActive = false, positionMs = 0L)
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun promoteForeground(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    MusicPlayerController.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(MusicPlayerController.NOTIFICATION_ID, notification)
            }
        }
    }

    private fun syncMediaSessionAndNotification() {
        val state = MusicPlayerController.state.value
        val track = state.currentTrack
        val session = mediaSession
        if (session != null && track != null) {
            val metaBuilder = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, state.categoryLabel)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, state.durationMs.coerceAtLeast(0L))
            val art = if (track.artworkUrl.trim() == cachedArtworkUrl) cachedArtworkBitmap else null
            if (art != null) {
                metaBuilder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
            }
            session.setMetadata(metaBuilder.build())
            val pbState = when {
                state.isBuffering -> PlaybackState.STATE_BUFFERING
                state.isPlaying -> PlaybackState.STATE_PLAYING
                else -> PlaybackState.STATE_PAUSED
            }
            session.setPlaybackState(
                PlaybackState.Builder()
                    .setActions(
                        PlaybackState.ACTION_PLAY or
                            PlaybackState.ACTION_PAUSE or
                            PlaybackState.ACTION_PLAY_PAUSE or
                            PlaybackState.ACTION_SKIP_TO_NEXT or
                            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                            PlaybackState.ACTION_SEEK_TO or
                            PlaybackState.ACTION_STOP
                    )
                    .setState(pbState, state.positionMs.coerceAtLeast(0L), if (state.isPlaying) 1f else 0f)
                    .build()
            )
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(MusicPlayerController.NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val state = MusicPlayerController.state.value
        val track = state.currentTrack
        val title = track?.title ?: "X Flox Music"
        val subtitle = if (track != null) "${track.artist} • ${state.categoryLabel}" else "Playing audio"

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = actionPendingIntent(MusicPlayerController.ACTION_PREV, 1)
        val playPausePending = actionPendingIntent(MusicPlayerController.ACTION_PLAY_PAUSE, 2)
        val nextPending = actionPendingIntent(MusicPlayerController.ACTION_NEXT, 3)
        val closePending = actionPendingIntent(MusicPlayerController.ACTION_CLOSE, 4)

        val playPauseIcon = if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseLabel = if (state.isPlaying) "Pause" else "Play"

        val mediaStyle = Notification.MediaStyle()
            .setMediaSession(mediaSession?.sessionToken)
            .setShowActionsInCompactView(0, 1, 2)

        val art = if (track?.artworkUrl?.trim() == cachedArtworkUrl) cachedArtworkBitmap else null
        return Notification.Builder(this, MusicPlayerController.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .apply { if (art != null) setLargeIcon(art) }
            .setContentTitle(title)
            .setContentText(subtitle)
            .setContentIntent(openAppIntent)
            .setOngoing(state.isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setStyle(mediaStyle)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_previous, "Previous", prevPending).build())
            .addAction(Notification.Action.Builder(playPauseIcon, playPauseLabel, playPausePending).build())
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_next, "Next", nextPending).build())
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Close", closePending).build())
            .build()
    }

    private fun actionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, MusicActionReceiver::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (nm.getNotificationChannel(MusicPlayerController.CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    MusicPlayerController.CHANNEL_ID,
                    "X Flox Music & Naat Player",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Background playback controls for music and Naat Sharif"
                    setShowBadge(false)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    override fun onDestroy() {
        artworkJob?.cancel()
        progressJob?.cancel()
        scope.cancel()
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
        runCatching { exoPlayer?.release() }
        exoPlayer = null
        if (MusicPlayerController.activeService === this) {
            MusicPlayerController.activeService = null
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
