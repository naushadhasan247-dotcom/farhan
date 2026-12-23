package com.arshfaris.xflox.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Manages looping incoming call ringtone + haptic vibration and crisp dual-tone
 * message alert chime ("ton-ton"). Thread-safe and safely guarded for devices
 * without vibration/audio hardware or Robolectric tests.
 */
object CallRingtoneManager {

    private var mediaPlayer: MediaPlayer? = null
    private var fallbackRingtone: Ringtone? = null
    private var activeCallId: String? = null
    private var chimeJob: Job? = null
    private val soundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Synchronized
    fun startRinging(context: Context, callId: String) {
        if (activeCallId == callId && (mediaPlayer?.isPlaying == true || fallbackRingtone?.isPlaying == true)) {
            return
        }
        stopRinging(context)
        activeCallId = callId

        val appCtx = context.applicationContext
        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        var started = false
        if (ringtoneUri != null) {
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(appCtx, ringtoneUri)
                    isLooping = true
                    prepare()
                    start()
                }
                mediaPlayer = player
                started = true
            } catch (_: Throwable) {
                try {
                    mediaPlayer?.release()
                } catch (_: Throwable) {
                }
                mediaPlayer = null
            }

            if (!started) {
                try {
                    val ringtone = RingtoneManager.getRingtone(appCtx, ringtoneUri)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        ringtone?.isLooping = true
                    }
                    ringtone?.play()
                    fallbackRingtone = ringtone
                } catch (_: Throwable) {
                    fallbackRingtone = null
                }
            }
        }

        startVibration(appCtx)
    }

    @Synchronized
    fun stopRinging(context: Context? = null) {
        activeCallId = null
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Throwable) {
        } finally {
            mediaPlayer = null
        }

        try {
            fallbackRingtone?.stop()
        } catch (_: Throwable) {
        } finally {
            fallbackRingtone = null
        }

        if (context != null) {
            stopVibration(context.applicationContext)
        }
    }

    /**
     * Plays a crisp dual-pulse "ton-ton" message arrival chime.
     */
    fun playMessageChime(context: Context) {
        val appCtx = context.applicationContext
        chimeJob?.cancel()
        chimeJob = soundScope.launch {
            var playedTone = false
            try {
                val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 78)
                try {
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
                    delay(210L)
                    tg.startTone(ToneGenerator.TONE_PROP_ACK, 160)
                    delay(180L)
                    playedTone = true
                } finally {
                    tg.release()
                }
            } catch (_: Throwable) {
            }

            if (!playedTone) {
                try {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    if (uri != null) {
                        val rt = RingtoneManager.getRingtone(appCtx, uri)
                        rt?.play()
                    }
                } catch (_: Throwable) {
                }
            }
            pulseShortVibration(appCtx)
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Throwable) {
        null
    }

    private fun startVibration(context: Context) {
        try {
            val vibrator = resolveVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val pattern = longArrayOf(0L, 650L, 450L, 650L, 900L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, 0)
            }
        } catch (_: Throwable) {
        }
    }

    private fun stopVibration(context: Context) {
        try {
            resolveVibrator(context)?.cancel()
        } catch (_: Throwable) {
        }
    }

    private fun pulseShortVibration(context: Context) {
        try {
            val vibrator = resolveVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return
            val pattern = longArrayOf(0L, 70L, 90L, 70L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (_: Throwable) {
        }
    }
}
