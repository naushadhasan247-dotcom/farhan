package com.arshfaris.xflox.rtc

import android.content.Context
import android.view.SurfaceView
import com.arshfaris.xflox.config.AppConfig
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas
import io.agora.rtc2.video.VideoEncoderConfiguration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AgoraVoiceChangerPreset(val displayName: String) {
    NORMAL("Normal"),
    DEEP_BASS("Deep Bass"),
    CYBER_ROBOT("Cyber Robot"),
    CHIPMUNK("Chipmunk")
}

data class AgoraCallUiState(
    val isEngineReady: Boolean = false,
    val isJoined: Boolean = false,
    val remoteUid: Int? = null,
    val remoteUids: Set<Int> = emptySet(),
    val isMuted: Boolean = false,
    val isCameraOff: Boolean = true,
    val isSpeakerOn: Boolean = true,
    val isFrontCamera: Boolean = true,
    val isDualCameraEnabled: Boolean = false,
    val isScreenSharing: Boolean = false,
    val isLowBitrateMode: Boolean = false,
    val voiceChangerPreset: AgoraVoiceChangerPreset = AgoraVoiceChangerPreset.NORMAL,
    val statusNote: String = "Connecting..."
)

class AgoraCallManager(private val context: Context) {

    companion object {
        fun warmUpSafely(context: Context) {
            try {
                if (AppConfig.isAgoraConfigured()) {
                    Class.forName("io.agora.rtc2.RtcEngine")
                }
            } catch (_: Throwable) {
            }
        }
    }

    private var rtcEngine: RtcEngine? = null

    private val _state = MutableStateFlow(AgoraCallUiState())
    val state: StateFlow<AgoraCallUiState> = _state.asStateFlow()

    private val eventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            _state.update {
                it.copy(
                    isJoined = true,
                    statusNote = "Connected • Waiting for peer"
                )
            }
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            _state.update {
                val updated = it.remoteUids + uid
                it.copy(
                    remoteUid = uid,
                    remoteUids = updated,
                    statusNote = "Live"
                )
            }
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            _state.update {
                val remaining = it.remoteUids - uid
                it.copy(
                    remoteUid = remaining.firstOrNull(),
                    remoteUids = remaining,
                    statusNote = if (remaining.isEmpty()) "Peer left" else "Live"
                )
            }
        }

        override fun onError(err: Int) {
            _state.update {
                it.copy(statusNote = "Connection issue ($err)")
            }
        }
    }

    fun joinCall(channelName: String, isVideo: Boolean, localUidSeed: String) {
        if (!AppConfig.isAgoraConfigured()) {
            _state.update {
                it.copy(
                    isEngineReady = false,
                    isJoined = true,
                    isCameraOff = !isVideo,
                    isSpeakerOn = isVideo,
                    isScreenSharing = false,
                    statusNote = "Connecting..."
                )
            }
            return
        }
        try {
            if (rtcEngine == null) {
                val config = RtcEngineConfig().apply {
                    mContext = context.applicationContext
                    mAppId = AppConfig.AGORA_APP_ID
                    mEventHandler = eventHandler
                }
                rtcEngine = RtcEngine.create(config)
            }

            val engine = rtcEngine ?: return
            engine.setChannelProfile(Constants.CHANNEL_PROFILE_COMMUNICATION)
            engine.enableAudio()
            if (isVideo) {
                engine.enableVideo()
                engine.setVideoEncoderConfiguration(
                    VideoEncoderConfiguration(
                        VideoEncoderConfiguration.VideoDimensions(1920, 1080),
                        VideoEncoderConfiguration.FRAME_RATE.FRAME_RATE_FPS_30,
                        VideoEncoderConfiguration.STANDARD_BITRATE,
                        VideoEncoderConfiguration.ORIENTATION_MODE.ORIENTATION_MODE_ADAPTIVE
                    )
                )
                engine.startPreview()
            } else {
                engine.disableVideo()
            }
            engine.setEnableSpeakerphone(isVideo)

            val options = ChannelMediaOptions().apply {
                autoSubscribeAudio = true
                autoSubscribeVideo = isVideo
                publishMicrophoneTrack = true
                publishCameraTrack = isVideo
                clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            }
            val uidInt = (kotlin.math.abs(localUidSeed.hashCode()) % 900_000) + 100_000
            engine.joinChannel(null, channelName, uidInt, options)

            _state.update {
                it.copy(
                    isEngineReady = true,
                    isCameraOff = !isVideo,
                    isSpeakerOn = isVideo,
                    isScreenSharing = false,
                    statusNote = "Joining channel..."
                )
            }
        } catch (e: Throwable) {
            _state.update {
                it.copy(statusNote = e.localizedMessage ?: "Unable to start call")
            }
        }
    }

    fun attachLocalView(
        surfaceView: SurfaceView,
        isFrontCamera: Boolean = _state.value.isFrontCamera,
        isOverlay: Boolean = true
    ) {
        val engine = rtcEngine ?: return
        surfaceView.setZOrderMediaOverlay(isOverlay)
        val mirrorMode = if (isFrontCamera) {
            Constants.VIDEO_MIRROR_MODE_ENABLED
        } else {
            Constants.VIDEO_MIRROR_MODE_DISABLED
        }
        engine.setupLocalVideo(
            VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, 0).apply {
                this.mirrorMode = mirrorMode
            }
        )
    }

    fun attachRemoteView(surfaceView: SurfaceView, remoteUid: Int) {
        val engine = rtcEngine ?: return
        surfaceView.setZOrderMediaOverlay(false)
        engine.setupRemoteVideo(
            VideoCanvas(surfaceView, VideoCanvas.RENDER_MODE_HIDDEN, remoteUid).apply {
                this.mirrorMode = Constants.VIDEO_MIRROR_MODE_DISABLED
            }
        )
    }

    fun toggleMute() {
        val next = !_state.value.isMuted
        rtcEngine?.muteLocalAudioStream(next)
        _state.update { it.copy(isMuted = next) }
    }

    fun toggleCamera() {
        val nextCameraOff = !_state.value.isCameraOff
        if (!nextCameraOff) {
            runCatching {
                rtcEngine?.enableVideo()
                rtcEngine?.startPreview()
            }
        }
        rtcEngine?.muteLocalVideoStream(nextCameraOff)
        runCatching {
            rtcEngine?.updateChannelMediaOptions(
                ChannelMediaOptions().apply {
                    publishCameraTrack = !nextCameraOff
                }
            )
        }
        _state.update { it.copy(isCameraOff = nextCameraOff) }
    }

    fun joinRoomChannel(channelName: String, isVideo: Boolean, localUidSeed: String) {
        joinCall(channelName = channelName, isVideo = isVideo, localUidSeed = localUidSeed)
        _state.update {
            it.copy(
                isSpeakerOn = true,
                statusNote = if (isVideo) "Live Video Room" else "Live Audio Room"
            )
        }
    }

    fun switchCamera() {
        rtcEngine?.switchCamera()
        _state.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun toggleDualCamera() {
        _state.update { it.copy(isDualCameraEnabled = !it.isDualCameraEnabled) }
    }

    fun toggleSpeaker() {
        val next = !_state.value.isSpeakerOn
        rtcEngine?.setEnableSpeakerphone(next)
        _state.update { it.copy(isSpeakerOn = next) }
    }

    fun setScreenSharing(enabled: Boolean) {
        _state.update { it.copy(isScreenSharing = enabled) }
    }

    fun setCameraPausedForVirtualBg(paused: Boolean) {
        val engine = rtcEngine ?: return
        runCatching {
            if (paused) {
                engine.stopPreview()
                engine.enableLocalVideo(false)
            } else if (!_state.value.isCameraOff) {
                engine.enableLocalVideo(true)
                engine.startPreview()
            }
        }
    }

    fun setLowBitrateMode(enabled: Boolean) {
        runCatching {
            val engine = rtcEngine
            if (engine != null) {
                val cfg = if (enabled) {
                    VideoEncoderConfiguration(
                        VideoEncoderConfiguration.VideoDimensions(640, 480),
                        VideoEncoderConfiguration.FRAME_RATE.FRAME_RATE_FPS_15,
                        420,
                        VideoEncoderConfiguration.ORIENTATION_MODE.ORIENTATION_MODE_ADAPTIVE
                    )
                } else {
                    VideoEncoderConfiguration(
                        VideoEncoderConfiguration.VideoDimensions(1920, 1080),
                        VideoEncoderConfiguration.FRAME_RATE.FRAME_RATE_FPS_30,
                        VideoEncoderConfiguration.STANDARD_BITRATE,
                        VideoEncoderConfiguration.ORIENTATION_MODE.ORIENTATION_MODE_ADAPTIVE
                    )
                }
                engine.setVideoEncoderConfiguration(cfg)
            }
        }
        _state.update { it.copy(isLowBitrateMode = enabled) }
    }

    fun setVoiceChanger(preset: AgoraVoiceChangerPreset) {
        runCatching {
            val engine = rtcEngine
            if (engine != null) {
                when (preset) {
                    AgoraVoiceChangerPreset.NORMAL -> {
                        engine.setAudioEffectPreset(Constants.AUDIO_EFFECT_OFF)
                        engine.setLocalVoicePitch(1.0)
                    }
                    AgoraVoiceChangerPreset.DEEP_BASS -> {
                        engine.setAudioEffectPreset(Constants.VOICE_CHANGER_EFFECT_UNCLE)
                        engine.setLocalVoicePitch(0.78)
                    }
                    AgoraVoiceChangerPreset.CYBER_ROBOT -> {
                        engine.setAudioEffectPreset(Constants.VOICE_CHANGER_EFFECT_BOY)
                        engine.setLocalVoicePitch(0.92)
                        engine.setAudioEffectPreset(Constants.ROOM_ACOUSTICS_SPACIAL)
                    }
                    AgoraVoiceChangerPreset.CHIPMUNK -> {
                        engine.setAudioEffectPreset(Constants.VOICE_CHANGER_EFFECT_GIRL)
                        engine.setLocalVoicePitch(1.48)
                    }
                }
            }
        }
        _state.update { it.copy(voiceChangerPreset = preset) }
    }

    fun leaveAndDestroy() {
        try {
            rtcEngine?.stopPreview()
            rtcEngine?.leaveChannel()
            RtcEngine.destroy()
        } catch (_: Throwable) {
        } finally {
            rtcEngine = null
            _state.value = AgoraCallUiState()
        }
    }
}
