package com.arshfaris.xflox.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.arshfaris.xflox.R
import com.arshfaris.xflox.camera.AiGreenScreenEngine
import com.arshfaris.xflox.camera.ArFaceCanvasRenderer
import com.arshfaris.xflox.camera.FaceArEngine
import com.arshfaris.xflox.camera.GreenScreenMode
import com.arshfaris.xflox.camera.MediaVideoFilterBaker
import com.arshfaris.xflox.camera.TrackedFaceState
import com.arshfaris.xflox.camera.TwinCloneCompositor
import com.arshfaris.xflox.camera.TwinCloneStage
import com.arshfaris.xflox.camera.TwinSplitLayout
import com.arshfaris.xflox.data.LocationPlace
import com.arshfaris.xflox.data.MusicAttachment
import com.arshfaris.xflox.data.OnlineMusicService
import com.arshfaris.xflox.media.DevicePerformanceOptimizer
import com.arshfaris.xflox.model.ArFaceFilter
import com.arshfaris.xflox.model.CameraFilterPreset
import com.arshfaris.xflox.model.CaptureDestination
import com.arshfaris.xflox.model.FilterCategory
import com.arshfaris.xflox.model.loadOrientedBitmap
import com.arshfaris.xflox.notifications.BeatAudioReactiveEngine
import com.arshfaris.xflox.camera.DiamondFilterShader
import com.arshfaris.xflox.ui.components.ArLensCarouselRow
import com.arshfaris.xflox.ui.components.BeatSyncDialog
import com.arshfaris.xflox.ui.components.BeautyLaserGestureTrack
import com.arshfaris.xflox.ui.components.CameraProFxRail
import com.arshfaris.xflox.ui.components.ComposerTextOverlay
import com.arshfaris.xflox.ui.components.CyberGlassPostComposer
import com.arshfaris.xflox.ui.components.DiamondCameraBottomDock
import com.arshfaris.xflox.ui.components.DiamondCrystalFxRail
import com.arshfaris.xflox.ui.components.DiamondFiltersGridSheet
import com.arshfaris.xflox.ui.components.DiamondVWingFilterCarousel
import com.arshfaris.xflox.ui.components.DynamicIslandCameraTopBar
import com.arshfaris.xflox.ui.components.FilterCategoryTabsRow
import com.arshfaris.xflox.ui.components.FilterCarouselRow
import com.arshfaris.xflox.ui.components.FilteredVideoPlayerView
import com.arshfaris.xflox.ui.components.FrontScreenRingLightOverlay
import com.arshfaris.xflox.ui.components.GreenScreenPickerRow
import com.arshfaris.xflox.ui.components.HideFromDialog
import com.arshfaris.xflox.ui.components.InstagramFilterAtmosphereOverlay
import com.arshfaris.xflox.ui.components.LiveArFaceOverlayCanvas
import com.arshfaris.xflox.ui.components.LocationPickerDialog
import com.arshfaris.xflox.ui.components.MusicPickerDialog
import com.arshfaris.xflox.ui.components.StudioEffectDeckMode
import com.arshfaris.xflox.ui.components.StudioEffectModeSwitcher
import com.arshfaris.xflox.ui.components.TagPeopleDialog
import com.arshfaris.xflox.ui.components.TextOverlayEditorDialog
import com.arshfaris.xflox.ui.components.TopProfileCrownButton
import com.arshfaris.xflox.ui.components.TwinCloneControlsBar
import com.arshfaris.xflox.ui.components.TwinCloneViewfinderOverlay
import com.arshfaris.xflox.ui.theme.CosmicBgTop
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.math.abs

private const val CREATE_TAG = "XfloxCreateStudio"

@Composable
fun CreateScreen(
    viewModel: XfloxViewModel,
    onPublished: (CaptureDestination) -> Unit,
    onOpenProfile: () -> Unit,
    isCameraActive: Boolean = true,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isGeneratingCaption by viewModel.isGeneratingCaption.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var destination by remember { mutableStateOf(CaptureDestination.FEED) }
    var storyAudience by remember { mutableStateOf("PUBLIC") }
    var isVideoMode by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var ringLightEnabled by remember { mutableStateOf(false) }
    var selectedDiamondFilter by remember { mutableStateOf(DiamondFilterShader.NORMAL) }
    var fairGlowPercent by remember { mutableFloatStateOf(0.85f) }
    var isAdjustingGlow by remember { mutableStateOf(false) }
    var showFiltersGridSheet by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(CameraFilterPreset.ORIGINAL) }
    var selectedCategory by remember { mutableStateOf(FilterCategory.ALL) }
    var filterIntensity by remember { mutableFloatStateOf(0.85f) }
    var snapseedAdjustments by remember { mutableStateOf(com.arshfaris.xflox.model.SnapseedAdjustments()) }
    var showSnapseedSliders by remember { mutableStateOf(false) }
    var selectedArFilter by remember { mutableStateOf(ArFaceFilter.NONE) }
    var effectDeckMode by remember { mutableStateOf(StudioEffectDeckMode.COLOR_LUTS) }
    var liveFilterThumbnail by remember { mutableStateOf<ImageBitmap?>(null) }
    val liveBeatEnergy by BeatAudioReactiveEngine.beatEnergy.collectAsStateWithLifecycle()

    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var capturedIsVideo by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var isBakingFilter by remember { mutableStateOf(false) }
    var selectedMusic by remember { mutableStateOf<MusicAttachment?>(null) }
    var showMusicPicker by remember { mutableStateOf(false) }
    var musicPickerInitialTab by remember { mutableIntStateOf(0) }
    var showProEditor by remember { mutableStateOf(false) }
    var editorBakedPhoto by remember { mutableStateOf(false) }
    var showBeatSyncDialog by remember { mutableStateOf(false) }
    var selectedLocation by remember { mutableStateOf<LocationPlace?>(null) }
    var taggedUserUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var hiddenUserUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var textOverlays by remember { mutableStateOf<List<ComposerTextOverlay>>(emptyList()) }
    val allUsers by viewModel.users.collectAsStateWithLifecycle()
    val currentUserProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    LaunchedEffect(currentUserProfile.hiddenStoryUsers) {
        if (hiddenUserUids.isEmpty() && currentUserProfile.hiddenStoryUsers.isNotEmpty()) {
            hiddenUserUids = currentUserProfile.hiddenStoryUsers.toSet()
        }
    }

    var isRecording by remember { mutableStateOf(false) }
    var isFinalizingVideo by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var timerJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var captureSpeed by remember { mutableFloatStateOf(1f) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var pendingSystemPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingSystemVideoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraRetryNonce by remember { mutableIntStateOf(0) }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }

    val isEmulatorEnv = remember { isRunningOnEmulator() }
    var cameraBound by remember { mutableStateOf(false) }
    var cameraBindFailed by remember { mutableStateOf(false) }
    var syntheticColorBarsDetected by remember { mutableStateOf(false) }
    var frameVerifiedReal by remember { mutableStateOf(!isEmulatorEnv) }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val isLowRamDevice = remember(context) { DevicePerformanceOptimizer.isLowRamOrBudget(context) }

    // Feature 1: Twin / Clone double-role split recording state
    var twinStage by remember { mutableStateOf(TwinCloneStage.OFF) }
    var twinLayout by remember { mutableStateOf(TwinSplitLayout.SIDE_BY_SIDE) }
    var twinPart1File by remember { mutableStateOf<File?>(null) }
    var twinPart1FreezeBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Feature 2: AI Magic Green Screen (Google ML Kit Selfie Segmentation)
    var greenScreenMode by remember { mutableStateOf(GreenScreenMode.OFF) }
    var showGreenScreenPicker by remember { mutableStateOf(false) }
    var greenScreenFrame by remember { mutableStateOf<Bitmap?>(null) }

    // Feature 3: Snapchat-style Live AR Face Tracking Lenses (ML Kit Face Detection)
    var trackedFaces by remember { mutableStateOf<List<TrackedFaceState>>(emptyList()) }
    var warpedPreviewFrame by remember { mutableStateOf<Bitmap?>(null) }
    val faceArEngine = remember(isLowRamDevice) {
        FaceArEngine(
            isLowRamDevice = isLowRamDevice,
            onFacesUpdated = { faces ->
                mainExecutor.execute { trackedFaces = faces }
            },
            onWarpedPreviewFrame = { bmp ->
                mainExecutor.execute { warpedPreviewFrame = bmp }
            }
        )
    }

    LaunchedEffect(selectedArFilter) {
        faceArEngine.setActiveFilter(selectedArFilter)
        if (selectedArFilter == ArFaceFilter.NONE) {
            trackedFaces = emptyList()
            warpedPreviewFrame = null
        } else if (!selectedArFilter.requiresBitmapWarp) {
            warpedPreviewFrame = null
        }
    }

    val aiGreenScreenEngine = remember(isLowRamDevice) {
        AiGreenScreenEngine(isLowRamDevice = isLowRamDevice) { composited ->
            mainExecutor.execute {
                greenScreenFrame = composited
            }
        }.apply {
            attachContext(context)
        }
    }

    LaunchedEffect(greenScreenMode) {
        aiGreenScreenEngine.setMode(greenScreenMode)
        if (greenScreenMode == GreenScreenMode.OFF) {
            greenScreenFrame = null
        }
    }

    LaunchedEffect(selectedDiamondFilter, fairGlowPercent) {
        aiGreenScreenEngine.setFairGlowStrength(selectedDiamondFilter.effectiveFairGlow(fairGlowPercent))
    }

    DisposableEffect(aiGreenScreenEngine, faceArEngine) {
        onDispose {
            timerJob?.cancel()
            aiGreenScreenEngine.close()
            faceArEngine.close()
            twinPart1FreezeBitmap?.let { if (!it.isRecycled) runCatching { it.recycle() } }
            twinPart1FreezeBitmap = null
        }
    }

    val greenScreenBgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val ok = aiGreenScreenEngine.loadCustomBackgroundFromUri(context, uri)
                withContext(Dispatchers.Main) {
                    if (ok) {
                        greenScreenMode = GreenScreenMode.CUSTOM_PHOTO
                    } else {
                        viewModel.postStatusMessage("Could not load selected background photo")
                    }
                }
            }
        }
    }

    fun resetTwinClonePart1() {
        twinPart1File?.let { runCatching { it.delete() } }
        twinPart1File = null
        twinPart1FreezeBitmap?.let { if (!it.isRecycled) runCatching { it.recycle() } }
        twinPart1FreezeBitmap = null
        twinStage = if (twinStage != TwinCloneStage.OFF) TwinCloneStage.READY_PART_1 else TwinCloneStage.OFF
    }

    val showLiveCameraFeed =
        hasCameraPermission && !cameraBindFailed && !syntheticColorBarsDetected
    val useStudioFallback = !showLiveCameraFeed
    val previewAlpha by animateFloatAsState(
        targetValue = if (showLiveCameraFeed && frameVerifiedReal) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "cameraPreviewAlpha"
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasCameraPermission = grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        hasMicPermission = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val videoSelected = mime.startsWith("video/")
            capturedIsVideo = videoSelected
            capturedUri = uri
            if (videoSelected && destination == CaptureDestination.FEED) {
                isVideoMode = true
            } else if (!videoSelected && destination == CaptureDestination.REELS) {
                destination = CaptureDestination.FEED
            }
        }
    }

    val deviceAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedMusic = OnlineMusicService.resolveLocalAudioInfo(context, uri)
        }
    }

    fun retryInAppCamera() {
        syntheticColorBarsDetected = false
        cameraBindFailed = false
        frameVerifiedReal = !isEmulatorEnv
        cameraRetryNonce += 1
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        } else {
            viewModel.postStatusMessage("Reconnecting In-App AR Camera Studio...")
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    // Re-check camera & mic permissions whenever returning from Android system Settings.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val camGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                val micGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (camGranted != hasCameraPermission) {
                    hasCameraPermission = camGranted
                    if (camGranted) {
                        cameraRetryNonce += 1
                    }
                }
                hasMicPermission = micGranted
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Recording duration ticker
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0L
            while (isActive && isRecording) {
                delay(1000L)
                recordingSeconds += 1L
            }
        } else {
            recordingSeconds = 0L
        }
    }

    // Always bind real CameraX Preview + Photo/Video capture when screen is active and permission is granted
    val needsGreenScreenAnalyzer = greenScreenMode != GreenScreenMode.OFF
    val needsFaceArAnalyzer = selectedArFilter != ArFaceFilter.NONE
    val needsAnyAnalyzer = needsGreenScreenAnalyzer || needsFaceArAnalyzer
    DisposableEffect(
        hasCameraPermission,
        isCameraActive,
        useFrontCamera,
        isVideoMode,
        capturedUri,
        cameraRetryNonce,
        needsGreenScreenAnalyzer,
        needsFaceArAnalyzer
    ) {
        if (!hasCameraPermission || !isCameraActive || capturedUri != null) {
            boundCamera = null
            imageCapture = null
            videoCapture = null
            cameraBound = false
            cameraBindFailed = false
            syntheticColorBarsDetected = false
            frameVerifiedReal = !isEmulatorEnv
            onDispose { }
        } else if (isEmulatorEnv && cameraRetryNonce == 0) {
            // Avoid stalling the emulator virtual camera HAL (Camera2CameraImpl 5000ms configure timeout).
            boundCamera = null
            imageCapture = null
            videoCapture = null
            cameraBound = false
            cameraBindFailed = false
            syntheticColorBarsDetected = true
            frameVerifiedReal = false
            onDispose { }
        } else {
            val providerFuture = ProcessCameraProvider.getInstance(context)
            var providerRef: ProcessCameraProvider? = null
            var activePreviewUseCase: Preview? = null
            var activeCameraRef: Camera? = null
            var stateObserver: Observer<CameraState>? = null
            var pendingBindRunnable: Runnable? = null
            var isDisposed = false
            boundCamera = null
            imageCapture = null
            videoCapture = null
            cameraBound = false
            cameraBindFailed = false
            syntheticColorBarsDetected = false
            frameVerifiedReal = !isEmulatorEnv

            providerFuture.addListener({
                if (isDisposed) return@addListener
                val bindRunnable = Runnable {
                    if (isDisposed) return@Runnable
                    try {
                        val provider = providerFuture.get()
                        providerRef = provider

                        val preferredSelector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        } else {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        }
                        val alternateSelector = if (useFrontCamera) {
                            CameraSelector.DEFAULT_BACK_CAMERA
                        } else {
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        }
                        val selector = when {
                            runCatching { provider.hasCamera(preferredSelector) }.getOrDefault(false) -> preferredSelector
                            runCatching { provider.hasCamera(alternateSelector) }.getOrDefault(false) -> alternateSelector
                            provider.availableCameraInfos.isNotEmpty() -> provider.availableCameraInfos.first().cameraSelector
                            else -> {
                                Log.w(CREATE_TAG, "No camera hardware available on device")
                                cameraBindFailed = true
                                cameraBound = false
                                return@Runnable
                            }
                        }

                        val previewUseCase = Preview.Builder().build().apply {
                            surfaceProvider = previewView.surfaceProvider
                        }
                        activePreviewUseCase = previewUseCase

                        provider.unbindAll()
                        val analysisUseCase = if (needsAnyAnalyzer) {
                            ImageAnalysis.Builder()
                                .setTargetResolution(
                                    if (needsGreenScreenAnalyzer) aiGreenScreenEngine.analysisTargetSize()
                                    else faceArEngine.analysisTargetSize()
                                )
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setOutputImageFormat(
                                    if (needsGreenScreenAnalyzer) {
                                        ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888
                                    } else {
                                        ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888
                                    }
                                )
                                .build()
                                .apply {
                                    when {
                                        needsGreenScreenAnalyzer && !needsFaceArAnalyzer -> {
                                            setAnalyzer(
                                                aiGreenScreenEngine.getExecutor(),
                                                aiGreenScreenEngine.createAnalyzer { useFrontCamera }
                                            )
                                        }
                                        needsFaceArAnalyzer && !needsGreenScreenAnalyzer -> {
                                            setAnalyzer(
                                                faceArEngine.getExecutor()
                                            ) { proxy ->
                                                faceArEngine.analyzeImageProxy(proxy, useFrontCamera)
                                            }
                                        }
                                        else -> {
                                            setAnalyzer(
                                                faceArEngine.getExecutor()
                                            ) { proxy ->
                                                val rotation = proxy.imageInfo.rotationDegrees
                                                val bmp = runCatching {
                                                    val raw = proxy.toBitmap()
                                                    FaceArEngine.rotateAndMirror(raw, rotation, useFrontCamera)
                                                }.getOrNull()
                                                if (bmp != null) {
                                                    val copyForAr = bmp.copy(Bitmap.Config.ARGB_8888, false)
                                                    bmp.recycle()
                                                    faceArEngine.analyzeUprightBitmap(copyForAr, releaseBitmapWhenDone = true)
                                                }
                                                aiGreenScreenEngine.createAnalyzer { useFrontCamera }.analyze(proxy)
                                            }
                                        }
                                    }
                                }
                        } else null

                        val camera = if (isVideoMode) {
                            val recorder = Recorder.Builder()
                                .setQualitySelector(
                                    QualitySelector.fromOrderedList(
                                        listOf(Quality.HD, Quality.SD),
                                        FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
                                    )
                                )
                                .build()
                            val vidUseCase = VideoCapture.withOutput(recorder)
                            imageCapture = null
                            videoCapture = vidUseCase
                            val withAnalysis = if (analysisUseCase != null) {
                                runCatching {
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        selector,
                                        previewUseCase,
                                        vidUseCase,
                                        analysisUseCase
                                    )
                                }.getOrNull()
                            } else null
                            withAnalysis ?: runCatching {
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, previewUseCase, vidUseCase)
                            }.getOrElse {
                                videoCapture = null
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, previewUseCase)
                            }
                        } else {
                            val imgUseCase = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .setFlashMode(flashMode)
                                .build()
                            videoCapture = null
                            imageCapture = imgUseCase
                            val withAnalysis = if (analysisUseCase != null) {
                                runCatching {
                                    provider.bindToLifecycle(
                                        lifecycleOwner,
                                        selector,
                                        previewUseCase,
                                        imgUseCase,
                                        analysisUseCase
                                    )
                                }.getOrNull()
                            } else null
                            withAnalysis ?: runCatching {
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, previewUseCase, imgUseCase)
                            }.getOrElse {
                                imageCapture = null
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, selector, previewUseCase)
                            }
                        }

                        var didRetryRecoverableError = false
                        activeCameraRef = camera
                        val observer = Observer<CameraState> { state ->
                            val err = state.error ?: return@Observer
                            if (isDisposed) return@Observer
                            if (err.type == CameraState.ErrorType.RECOVERABLE && !didRetryRecoverableError) {
                                didRetryRecoverableError = true
                                Log.w(CREATE_TAG, "Recoverable camera error (${err.code}); retrying bind once", err.cause)
                                previewView.postDelayed({
                                    if (!isDisposed) {
                                        cameraRetryNonce += 1
                                    }
                                }, 350L)
                                return@Observer
                            }
                            Log.w(CREATE_TAG, "Camera state error (${err.code}); switching to fallback", err.cause)
                            runCatching {
                                activePreviewUseCase?.surfaceProvider = null
                                providerRef?.unbindAll()
                            }
                            boundCamera = null
                            imageCapture = null
                            videoCapture = null
                            cameraBound = false
                            cameraBindFailed = true
                        }
                        stateObserver = observer
                        camera.cameraInfo.cameraState.observe(lifecycleOwner, observer)

                        boundCamera = camera
                        cameraBound = true
                        cameraBindFailed = false
                    } catch (e: Exception) {
                        Log.w(CREATE_TAG, "CameraX bind failed, falling back to Studio Preview", e)
                        boundCamera = null
                        imageCapture = null
                        videoCapture = null
                        cameraBindFailed = true
                        cameraBound = false
                    }
                }
                pendingBindRunnable = bindRunnable
                // Wait until PreviewView is attached so SurfaceProvider is ready before Camera2 configures.
                if (previewView.isAttachedToWindow) {
                    bindRunnable.run()
                } else {
                    previewView.post(bindRunnable)
                }
            }, mainExecutor)

            onDispose {
                isDisposed = true
                pendingBindRunnable?.let { previewView.removeCallbacks(it) }
                pendingBindRunnable = null
                stateObserver?.let { obs ->
                    runCatching { activeCameraRef?.cameraInfo?.cameraState?.removeObserver(obs) }
                }
                stateObserver = null
                activeCameraRef = null
                boundCamera = null
                imageCapture = null
                videoCapture = null
                cameraBound = false
                try {
                    activeRecording?.stop()
                    activeRecording = null
                    isRecording = false
                    activePreviewUseCase?.surfaceProvider = null
                    activePreviewUseCase = null
                    providerRef?.unbindAll()
                } catch (_: Exception) {
                }
            }
        }
    }

    // Apply GPU hardware ColorMatrixColorFilter directly onto PreviewView's TextureView
    LaunchedEffect(
        cameraBound,
        selectedDiamondFilter,
        fairGlowPercent,
        selectedFilter,
        filterIntensity,
        snapseedAdjustments,
        showLiveCameraFeed,
        capturedUri
    ) {
        if (showLiveCameraFeed && capturedUri == null) {
            applyFilterToPreviewView(
                previewView = previewView,
                filter = selectedFilter,
                intensity = filterIntensity,
                snapseedAdjustments = snapseedAdjustments,
                diamondShader = selectedDiamondFilter,
                fairGlowPercent = fairGlowPercent
            )
            if (findTextureView(previewView) == null) {
                delay(90L)
                applyFilterToPreviewView(
                    previewView = previewView,
                    filter = selectedFilter,
                    intensity = filterIntensity,
                    snapseedAdjustments = snapseedAdjustments,
                    diamondShader = selectedDiamondFilter,
                    fairGlowPercent = fairGlowPercent
                )
            }
        } else {
            applyFilterToPreviewView(previewView, CameraFilterPreset.ORIGINAL, 1f)
        }
    }

    // Periodically capture a lightweight 128x128 live thumbnail so EVERY V-Wing diamond shows the real live face
    LaunchedEffect(cameraBound, showLiveCameraFeed, capturedUri, frameVerifiedReal) {
        if (!cameraBound || !showLiveCameraFeed || !frameVerifiedReal || capturedUri != null) {
            return@LaunchedEffect
        }
        while (true) {
            val raw = runCatching { previewView.bitmap }.getOrNull()
            if (raw != null && !raw.isRecycled && raw.width > 16 && raw.height > 16) {
                val thumb = withContext(Dispatchers.Default) {
                    runCatching {
                        val size = 128
                        val scaled = Bitmap.createScaledBitmap(raw, size, size, true)
                        if (scaled !== raw) raw.recycle()
                        scaled.asImageBitmap()
                    }.getOrNull()
                }
                if (thumb != null) {
                    liveFilterThumbnail = thumb
                }
            }
            delay(360L)
        }
    }

    // Detect SMPTE color bars and flat yellow/green emulator VirtualScene test blocks (emulator only)
    LaunchedEffect(cameraBound, useFrontCamera, isVideoMode, capturedUri, cameraRetryNonce) {
        if (!cameraBound || cameraBindFailed || !hasCameraPermission || capturedUri != null) {
            return@LaunchedEffect
        }
        if (!isEmulatorEnv) {
            syntheticColorBarsDetected = false
            frameVerifiedReal = true
            return@LaunchedEffect
        }
        var confirmedRealCount = 0
        val maxAttempts = if (isEmulatorEnv) 8 else 5
        repeat(maxAttempts) { attempt ->
            delay(if (attempt == 0) 220L else 260L)
            val snap = previewView.bitmap
            if (snap != null) {
                val quality = withContext(Dispatchers.Default) {
                    try {
                        analyzeCameraBitmap(snap, isEmulatorEnv)
                    } finally {
                        snap.recycle()
                    }
                }
                when (quality) {
                    CameraFrameQuality.SYNTHETIC_PATTERN -> {
                        syntheticColorBarsDetected = true
                        frameVerifiedReal = false
                        return@LaunchedEffect
                    }
                    CameraFrameQuality.REAL_SCENE -> {
                        confirmedRealCount += 1
                        val needed = if (isEmulatorEnv) 2 else 1
                        if (confirmedRealCount >= needed) {
                            frameVerifiedReal = true
                            return@LaunchedEffect
                        }
                    }
                    CameraFrameQuality.BLANK_OR_PENDING -> Unit
                }
            }
        }
        if (isEmulatorEnv && !frameVerifiedReal) {
            syntheticColorBarsDetected = true
        }
    }

    LaunchedEffect(flashMode, ringLightEnabled, useFrontCamera, isVideoMode, isRecording, boundCamera) {
        imageCapture?.flashMode = flashMode
        val torchOn = !useFrontCamera && (ringLightEnabled || ((isVideoMode || isRecording) && flashMode == ImageCapture.FLASH_MODE_ON))
        boundCamera?.cameraControl?.enableTorch(torchOn)
    }

    fun takePhoto() {
        if (useStudioFallback) {
            if (isEmulatorEnv) {
                viewModel.postStatusMessage("Emulator virtual camera shows test blocks — pick a photo from Gallery or run on a real phone.")
            } else {
                retryInAppCamera()
            }
            return
        }
        val capture = imageCapture ?: run {
            viewModel.postStatusMessage("Camera is initializing...")
            return
        }
        val outFile = File(context.cacheDir, "xflox_photo_${System.currentTimeMillis()}.jpg")

        // If AI Magic Green Screen is live, save the real-time segmented frame directly!
        if (greenScreenMode != GreenScreenMode.OFF && greenScreenFrame != null) {
            val saved = aiGreenScreenEngine.saveLatestFrameToJpeg(context, outFile)
            if (saved) {
                if (twinStage == TwinCloneStage.READY_PART_1) {
                    twinPart1File = outFile
                    twinPart1FreezeBitmap = aiGreenScreenEngine.latestFrameSnapshot()
                    twinStage = TwinCloneStage.READY_PART_2
                    viewModel.postStatusMessage("First twin captured! Move to the other side and tap shutter.")
                } else if (twinStage == TwinCloneStage.READY_PART_2 && twinPart1File != null) {
                    val p1 = twinPart1File!!
                    val stitched = File(context.cacheDir, "xflox_twin_photo_${System.currentTimeMillis()}.jpg")
                    twinStage = TwinCloneStage.COMPOSITING
                    scope.launch {
                        val ok = TwinCloneCompositor.compositeTwinPhotos(p1, outFile, stitched, twinLayout)
                        twinStage = TwinCloneStage.OFF
                        resetTwinClonePart1()
                        runCatching { outFile.delete() }
                        if (ok) {
                            capturedIsVideo = false
                            capturedUri = Uri.fromFile(stitched)
                        } else {
                            viewModel.postStatusMessage("Twin Clone photo merge failed")
                        }
                    }
                } else {
                    capturedIsVideo = false
                    capturedUri = Uri.fromFile(outFile)
                }
                return
            }
        }

        val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
        capture.takePicture(
            outputOptions,
            mainExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    if (twinStage == TwinCloneStage.READY_PART_1) {
                        twinPart1File = outFile
                        twinPart1FreezeBitmap = runCatching { BitmapFactory.decodeFile(outFile.absolutePath) }.getOrNull()
                        twinStage = TwinCloneStage.READY_PART_2
                        viewModel.postStatusMessage("First twin captured! Move to the other side and tap shutter.")
                    } else if (twinStage == TwinCloneStage.READY_PART_2 && twinPart1File != null) {
                        val p1 = twinPart1File!!
                        val stitched = File(context.cacheDir, "xflox_twin_photo_${System.currentTimeMillis()}.jpg")
                        twinStage = TwinCloneStage.COMPOSITING
                        scope.launch {
                            val ok = TwinCloneCompositor.compositeTwinPhotos(p1, outFile, stitched, twinLayout)
                            twinStage = TwinCloneStage.OFF
                            resetTwinClonePart1()
                            runCatching { outFile.delete() }
                            if (ok) {
                                capturedIsVideo = false
                                capturedUri = Uri.fromFile(stitched)
                            } else {
                                viewModel.postStatusMessage("Twin Clone photo merge failed")
                            }
                        }
                    } else {
                        capturedIsVideo = false
                        capturedUri = outputFileResults.savedUri ?: Uri.fromFile(outFile)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    viewModel.postStatusMessage(
                        exception.localizedMessage ?: "Photo capture failed"
                    )
                }
            }
        )
    }

    @SuppressLint("MissingPermission")
    fun toggleVideoRecording() {
        if (isFinalizingVideo) return

        if (isRecording) {
            activeRecording?.stop()
            activeRecording = null
            return
        }

        // Real hardware CameraX video recording whenever camera is bound
        val canUseCameraXVideo = hasCameraPermission && !cameraBindFailed && videoCapture != null && !syntheticColorBarsDetected
        if (!canUseCameraXVideo) {
            if (isEmulatorEnv) {
                viewModel.postStatusMessage("Emulator virtual camera shows test blocks — pick a video from Gallery or run on a real phone.")
            } else {
                retryInAppCamera()
            }
            return
        }

        val vc = videoCapture ?: run {
            if (isEmulatorEnv) {
                viewModel.postStatusMessage("Emulator virtual camera shows test blocks — pick a video from Gallery or run on a real phone.")
            } else {
                retryInAppCamera()
            }
            return
        }
        val isTwinPart1 = twinStage == TwinCloneStage.READY_PART_1
        val isTwinPart2 = twinStage == TwinCloneStage.READY_PART_2
        val outFile = File(
            context.cacheDir,
            when {
                isTwinPart1 -> "xflox_twin_p1_${System.currentTimeMillis()}.mp4"
                isTwinPart2 -> "xflox_twin_p2_${System.currentTimeMillis()}.mp4"
                else -> "xflox_video_${System.currentTimeMillis()}.mp4"
            }
        )
        val outputOptions = FileOutputOptions.Builder(outFile).build()
        var pending = vc.output.prepareRecording(context, outputOptions)
        if (hasMicPermission) {
            pending = pending.withAudioEnabled()
        }
        isRecording = true
        if (isTwinPart1) twinStage = TwinCloneStage.RECORDING_PART_1
        if (isTwinPart2) twinStage = TwinCloneStage.RECORDING_PART_2

        activeRecording = pending.start(mainExecutor) { event ->
            when (event) {
                is VideoRecordEvent.Finalize -> {
                    isRecording = false
                    activeRecording = null
                    if (!event.hasError()) {
                        when {
                            isTwinPart1 -> {
                                twinPart1File = outFile
                                scope.launch(Dispatchers.IO) {
                                    val freeze = TwinCloneCompositor.extractFreezePreviewFrame(outFile)
                                    withContext(Dispatchers.Main) {
                                        twinPart1FreezeBitmap?.let { if (!it.isRecycled) runCatching { it.recycle() } }
                                        twinPart1FreezeBitmap = freeze
                                        twinStage = TwinCloneStage.READY_PART_2
                                        viewModel.postStatusMessage("Part 1 saved! Move to the other half & record Part 2.")
                                    }
                                }
                            }
                            isTwinPart2 && twinPart1File != null -> {
                                val p1 = twinPart1File!!
                                val stitched = File(context.cacheDir, "xflox_twin_final_${System.currentTimeMillis()}.mp4")
                                twinStage = TwinCloneStage.COMPOSITING
                                scope.launch {
                                    val ok = TwinCloneCompositor.compositeTwinVideos(
                                        part1File = p1,
                                        part2File = outFile,
                                        outputFile = stitched,
                                        layout = twinLayout,
                                        isLowRamDevice = isLowRamDevice
                                    )
                                    runCatching { p1.delete() }
                                    runCatching { outFile.delete() }
                                    twinPart1File = null
                                    twinPart1FreezeBitmap?.let { if (!it.isRecycled) runCatching { it.recycle() } }
                                    twinPart1FreezeBitmap = null
                                    twinStage = TwinCloneStage.OFF
                                    if (ok) {
                                        capturedIsVideo = true
                                        capturedUri = Uri.fromFile(stitched)
                                    } else {
                                        viewModel.postStatusMessage("Twin Clone merge failed — try shorter clips.")
                                    }
                                }
                            }
                            else -> {
                                capturedIsVideo = true
                                capturedUri = event.outputResults.outputUri
                            }
                        }
                    } else {
                        if (isTwinPart1) twinStage = TwinCloneStage.READY_PART_1
                        if (isTwinPart2) twinStage = TwinCloneStage.READY_PART_2
                        viewModel.postStatusMessage("Recording stopped (${event.error})")
                    }
                }
            }
        }
    }

    val currentPreviewUri = capturedUri
    if (currentPreviewUri != null) {
        CaptureReviewComposer(
            mediaUri = currentPreviewUri,
            isVideo = capturedIsVideo,
            selectedFilter = selectedFilter,
            filterIntensity = filterIntensity,
            snapseedAdjustments = snapseedAdjustments,
            showSnapseedSliders = showSnapseedSliders,
            selectedCategory = selectedCategory,
            selectedArFilter = selectedArFilter,
            captureSpeed = captureSpeed,
            liveFacesFallback = trackedFaces,
            faceArEngine = faceArEngine,
            onSelectCategory = { selectedCategory = it },
            onSelectFilter = { selectedFilter = it },
            onIntensityChange = { filterIntensity = it },
            onSnapseedChange = { snapseedAdjustments = it },
            onToggleSnapseed = { showSnapseedSliders = !showSnapseedSliders },
            onSelectArFilter = { selectedArFilter = it },
            destination = destination,
            onSelectDestination = { dest ->
                destination = dest
            },
            storyAudience = storyAudience,
            onSelectStoryAudience = { storyAudience = it },
            caption = caption,
            onCaptionChange = { caption = it.take(220) },
            selectedMusic = selectedMusic,
            onOpenMusicPicker = {
                musicPickerInitialTab = 0
                showMusicPicker = true
            },
            onOpenDeviceAudio = { deviceAudioPicker.launch(arrayOf("audio/*")) },
            onOpenProEditor = { showProEditor = true },
            onClearMusic = { selectedMusic = null },
            users = allUsers,
            currentUserUid = currentUserProfile.uid,
            selectedLocation = selectedLocation,
            onSelectLocation = { selectedLocation = it },
            taggedUserUids = taggedUserUids,
            onTaggedUsersChange = { taggedUserUids = it },
            hiddenUserUids = hiddenUserUids,
            onHiddenUsersChange = {
                hiddenUserUids = it
                viewModel.setHiddenStoryUsers(it.toList())
            },
            textOverlays = textOverlays,
            onTextOverlaysChange = { textOverlays = it },
            isGeneratingCaption = isGeneratingCaption,
            onGenerateAiCaption = {
                val combinedEffectName = listOfNotNull(
                    selectedFilter.displayName.takeIf { selectedFilter != CameraFilterPreset.ORIGINAL },
                    selectedArFilter.displayName.takeIf { selectedArFilter != ArFaceFilter.NONE }
                ).joinToString(" + ").ifBlank { "Original" }
                viewModel.generateAiCaption(
                    mediaUri = currentPreviewUri,
                    isVideo = capturedIsVideo,
                    destinationLabel = destination.label,
                    filterName = combinedEffectName
                ) { generated ->
                    caption = generated.take(220)
                }
            },
            isBusy = isBusy || isBakingFilter,
            onDiscard = {
                capturedUri = null
                caption = ""
                selectedMusic = null
                selectedLocation = null
                taggedUserUids = emptySet()
                textOverlays = emptyList()
                editorBakedPhoto = false
                snapseedAdjustments = com.arshfaris.xflox.model.SnapseedAdjustments()
                showSnapseedSliders = false
            },
            onPublish = {
                scope.launch {
                    val hasDiamondEffect = selectedDiamondFilter != DiamondFilterShader.NORMAL || fairGlowPercent > 0.02f
                    val hasColorEffect = !editorBakedPhoto && (
                        hasDiamondEffect ||
                            (selectedFilter != CameraFilterPreset.ORIGINAL && filterIntensity > 0.01f) ||
                            !snapseedAdjustments.isDefault
                        )
                    val hasArEffect = selectedArFilter != ArFaceFilter.NONE
                    val cleanEffectLabel = listOfNotNull(
                        selectedDiamondFilter.displayName.takeIf { selectedDiamondFilter != DiamondFilterShader.NORMAL },
                        selectedFilter.displayName.takeIf {
                            selectedDiamondFilter == DiamondFilterShader.NORMAL &&
                                selectedFilter != CameraFilterPreset.ORIGINAL && filterIntensity > 0.01f
                        },
                        "Fair ${(fairGlowPercent * 100).toInt()}%".takeIf { fairGlowPercent > 0.05f },
                        selectedArFilter.displayName.takeIf { hasArEffect },
                        "Pro Tune".takeIf { !snapseedAdjustments.isDefault }
                    ).joinToString(" • ").ifBlank { DiamondFilterShader.NORMAL.displayName }

                    var uploadUri = currentPreviewUri
                    var publishFilterName = if (editorBakedPhoto) "${CameraFilterPreset.BAKED_PREFIX}$cleanEffectLabel" else cleanEffectLabel

                    if (hasColorEffect || hasArEffect) {
                        isBakingFilter = true
                        try {
                            if (!capturedIsVideo) {
                                uploadUri = MediaVideoFilterBaker.bakePhotoWithFilterAndAr(
                                    context = context,
                                    sourceUri = currentPreviewUri,
                                    preset = selectedFilter,
                                    intensity = filterIntensity,
                                    arFilter = selectedArFilter,
                                    faceArEngine = faceArEngine,
                                    fallbackFaces = trackedFaces,
                                    snapseedAdjustments = snapseedAdjustments,
                                    diamondShader = selectedDiamondFilter,
                                    fairGlowAmount = fairGlowPercent
                                )
                                publishFilterName = "${CameraFilterPreset.BAKED_PREFIX}$cleanEffectLabel"
                            } else {
                                val (bakedVidUri, wasBaked) = MediaVideoFilterBaker.bakeVideoWithFilterAndAr(
                                    context = context,
                                    sourceUri = currentPreviewUri,
                                    preset = selectedFilter,
                                    intensity = filterIntensity,
                                    arFilter = selectedArFilter,
                                    faceArEngine = faceArEngine,
                                    fallbackFaces = trackedFaces,
                                    snapseedAdjustments = snapseedAdjustments,
                                    diamondShader = selectedDiamondFilter,
                                    fairGlowAmount = fairGlowPercent
                                )
                                uploadUri = bakedVidUri
                                if (wasBaked) {
                                    publishFilterName = "${CameraFilterPreset.BAKED_PREFIX}$cleanEffectLabel"
                                }
                            }
                        } catch (t: Throwable) {
                            Log.w(CREATE_TAG, "Media filter bake failed, continuing with original URI", t)
                        } finally {
                            isBakingFilter = false
                        }
                    }

                    val targetDest = if (destination == CaptureDestination.REELS && !capturedIsVideo) {
                        CaptureDestination.FEED
                    } else {
                        destination
                    }
                    val locName = selectedLocation?.name.orEmpty()
                    val locLat = selectedLocation?.lat ?: 0.0
                    val locLng = selectedLocation?.lng ?: 0.0
                    val taggedList = taggedUserUids.toList()
                    val hiddenList = hiddenUserUids.toList()
                    val resetDraft: () -> Unit = {
                        capturedUri = null
                        caption = ""
                        selectedMusic = null
                        selectedLocation = null
                        taggedUserUids = emptySet()
                        textOverlays = emptyList()
                        snapseedAdjustments = com.arshfaris.xflox.model.SnapseedAdjustments()
                        showSnapseedSliders = false
                    }
                    when (targetDest) {
                        CaptureDestination.FEED -> {
                            viewModel.publishFeedPost(
                                mediaUri = uploadUri,
                                isVideo = capturedIsVideo,
                                caption = caption,
                                filterName = publishFilterName,
                                music = selectedMusic,
                                audience = storyAudience,
                                locationName = locName,
                                locationLat = locLat,
                                locationLng = locLng,
                                taggedUsers = taggedList,
                                hiddenUserUids = hiddenList
                            ) {
                                resetDraft()
                                onPublished(CaptureDestination.FEED)
                            }
                        }
                        CaptureDestination.REELS -> {
                            viewModel.uploadAndPublishReel(
                                videoUri = uploadUri,
                                caption = caption,
                                filterName = publishFilterName,
                                music = selectedMusic,
                                audience = storyAudience,
                                locationName = locName,
                                locationLat = locLat,
                                locationLng = locLng,
                                taggedUsers = taggedList,
                                hiddenUserUids = hiddenList
                            ) {
                                resetDraft()
                                onPublished(CaptureDestination.REELS)
                            }
                        }
                        CaptureDestination.STORY -> {
                            viewModel.publishStory(
                                mediaUri = uploadUri,
                                isVideo = capturedIsVideo,
                                caption = caption,
                                filterName = publishFilterName,
                                audience = storyAudience,
                                music = selectedMusic,
                                locationName = locName,
                                locationLat = locLat,
                                locationLng = locLng,
                                taggedUsers = taggedList,
                                hiddenUserUids = hiddenList
                            ) {
                                resetDraft()
                                onPublished(CaptureDestination.STORY)
                            }
                        }
                    }
                }
            }
        )
        if (showMusicPicker) {
            MusicPickerDialog(
                currentMusic = selectedMusic,
                initialTab = musicPickerInitialTab,
                onSelectMusic = { selectedMusic = it },
                onDismiss = { showMusicPicker = false }
            )
        }
        if (showProEditor) {
            ProMediaEditorDialog(
                mediaUri = currentPreviewUri,
                isVideo = capturedIsVideo,
                initialFilter = selectedFilter,
                initialFilterIntensity = filterIntensity,
                initialMusic = selectedMusic,
                destinationLabel = destination.label,
                onApplyAndClose = { result ->
                    capturedUri = result.mediaUri
                    selectedFilter = result.filter
                    filterIntensity = result.filterIntensity
                    selectedMusic = result.music
                    if (result.bakedPhotoApplied) editorBakedPhoto = true
                    if (result.overlayText.isNotBlank() && caption.isBlank()) {
                        caption = result.overlayText.take(220)
                    }
                    showProEditor = false
                },
                onDismiss = { showProEditor = false }
            )
        }
        return
    }

    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // True Edge-to-Edge Full-Screen Diamond-Prism Camera Viewfinder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF040710), Color(0xFF090F20), Color(0xFF03050B))
                    )
                )
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (!isRecording) {
                                useFrontCamera = !useFrontCamera
                            }
                        }
                    )
                }
                .pointerInput(selectedDiamondFilter) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumulator = 0f
                            isAdjustingGlow = false
                        },
                        onDragEnd = { isAdjustingGlow = false },
                        onDragCancel = { isAdjustingGlow = false },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (abs(dragAmount.y) > abs(dragAmount.x) * 1.15f) {
                                // Smooth vertical swipe anywhere on screen adjusts Fair Glow & Skin Smoothing (0%..100%)
                                isAdjustingGlow = true
                                fairGlowPercent = (fairGlowPercent - dragAmount.y / 680f).coerceIn(0f, 1f)
                            } else {
                                // Horizontal drag cycles cleanly through the 20 Diamond-Prism shaders
                                dragAccumulator += dragAmount.x
                                val threshold = 110f
                                val entries = DiamondFilterShader.entries
                                if (dragAccumulator <= -threshold) {
                                    val next = entries[(entries.indexOf(selectedDiamondFilter) + 1) % entries.size]
                                    selectedDiamondFilter = next
                                    selectedFilter = next.legacyPreset
                                    dragAccumulator = 0f
                                } else if (dragAccumulator >= threshold) {
                                    val prev = entries[(entries.indexOf(selectedDiamondFilter) - 1 + entries.size) % entries.size]
                                    selectedDiamondFilter = prev
                                    selectedFilter = prev.legacyPreset
                                    dragAccumulator = 0f
                                }
                            }
                        }
                    )
                }
        ) {
            if (showLiveCameraFeed) {
                AndroidView(
                    factory = { previewView },
                    update = { pv ->
                        applyFilterToPreviewView(
                            previewView = pv,
                            filter = selectedFilter,
                            intensity = filterIntensity,
                            snapseedAdjustments = snapseedAdjustments,
                            diamondShader = selectedDiamondFilter,
                            fairGlowPercent = fairGlowPercent
                        )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer { alpha = previewAlpha }
                )
            } else {
                // Clean Dark Original Camera Viewfinder when permission pending or synthetic emulator feed detected
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 360.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassSurface.copy(alpha = 0.78f))
                            .border(1.dp, GlassBorderLight, RoundedCornerShape(24.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isVideoMode) Icons.Rounded.Videocam else Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = if (!hasCameraPermission) "Allow Camera Access" else "Original Camera Viewfinder",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (!hasCameraPermission) {
                                "Enable Camera & Microphone permission to open live full-screen camera preview."
                            } else if (isEmulatorEnv) {
                                "Emulator virtual camera pattern hidden — pick a photo/video from Gallery to apply filters, or open on a real phone."
                            } else {
                                "Live camera sensor unavailable here — retry in-app camera or pick from Gallery."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!hasCameraPermission) {
                                Button(
                                    onClick = {
                                        cameraPermissionLauncher.launch(
                                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("grant_camera_permission_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta)
                                ) {
                                    Text("Open Camera", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (isEmulatorEnv) {
                                            val visualType = if (destination == CaptureDestination.REELS) {
                                                ActivityResultContracts.PickVisualMedia.VideoOnly
                                            } else {
                                                ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                            }
                                            galleryPicker.launch(PickVisualMediaRequest(visualType))
                                        } else {
                                            retryInAppCamera()
                                        }
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                ) {
                                    Text(
                                        text = if (isEmulatorEnv) "Open Gallery" else "Retry AR Camera",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        syntheticColorBarsDetected = false
                                        cameraBindFailed = false
                                        frameVerifiedReal = !isEmulatorEnv
                                        cameraRetryNonce += 1
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    border = BorderStroke(1.dp, GlassBorderLight)
                                ) {
                                    Text("Retry", color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // Real-time DSLR Background Bokeh / Selfie Segmentation live output
            val liveGreenFrame = greenScreenFrame
            if (showLiveCameraFeed && greenScreenMode != GreenScreenMode.OFF && liveGreenFrame != null && !liveGreenFrame.isRecycled) {
                Image(
                    bitmap = liveGreenFrame.asImageBitmap(),
                    contentDescription = "Real-time DSLR Bokeh preview",
                    contentScale = ContentScale.Crop,
                    colorFilter = selectedDiamondFilter.toComposeColorFilter(fairGlow = fairGlowPercent * 0.4f, intensity = 1f),
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Subtle vignette / soft atmospheric shader pass (zero crude 2D cartoonish face drawings)
            if (showLiveCameraFeed && frameVerifiedReal && selectedDiamondFilter != DiamondFilterShader.NORMAL) {
                InstagramFilterAtmosphereOverlay(
                    filter = selectedDiamondFilter.legacyPreset,
                    intensity = filterIntensity * 0.55f,
                    applyFallbackTint = false,
                    beatEnergy = liveBeatEnergy
                )
            }

            // Front-screen studio Ring-Light glow border (low-light illumination)
            FrontScreenRingLightOverlay(enabled = ringLightEnabled && useFrontCamera)

            if (isFinalizingVideo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = NeonCyan,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Preparing video for filters...",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            } else if (hasCameraPermission && !cameraBindFailed && !syntheticColorBarsDetected && (!cameraBound || !frameVerifiedReal)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .border(1.dp, GlassBorderLight.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = NeonCyan,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Opening camera...",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Futuristic Diamond-Prism Live-Preview Camera HUD (Zero Bulky Slider Boxes)
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Center Dynamic Island + Left ✕ Orb + Right Ring ⚡ Flip Dual Orb
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.52f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DynamicIslandCameraTopBar(
                    selectedMusic = selectedMusic,
                    ringLightEnabled = ringLightEnabled,
                    onCloseClick = {
                        if (isRecording) {
                            toggleVideoRecording()
                        } else if (countdownRemaining > 0) {
                            timerJob?.cancel()
                            countdownRemaining = 0
                        } else {
                            onClose()
                        }
                    },
                    onAudioClick = {
                        musicPickerInitialTab = 0
                        showMusicPicker = true
                    },
                    onToggleRingLight = { ringLightEnabled = !ringLightEnabled },
                    onFlipCamera = {
                        if (!isRecording) {
                            useFrontCamera = !useFrontCamera
                        }
                    }
                )

                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(1.dp, NeonDanger, RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        val mins = recordingSeconds / 60
                        val secs = recordingSeconds % 60
                        Text(
                            text = String.format(Locale.US, "REC • %02d:%02d", mins, secs),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NeonDanger
                        )
                    }
                }
            }

            // Middle Layer: Left-Edge Ultra-Thin Neon Laser Track | Countdown | Right-Edge Diamond Crystal FX Rail
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (countdownRemaining > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(2.5.dp, NeonCyan, CircleShape)
                            .clickable {
                                timerJob?.cancel()
                                countdownRemaining = 0
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$countdownRemaining",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                }

                // Left Edge Ultra-Thin Neon Laser Track (+85% GLOW)
                BeautyLaserGestureTrack(
                    fairGlowPercent = fairGlowPercent,
                    isAdjusting = isAdjustingGlow,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 10.dp)
                )

                // Right Edge Diamond-Cut Dark Crystal Nodes (Fair, Bokeh, Timer, Speed)
                DiamondCrystalFxRail(
                    fairActive = fairGlowPercent > 0.10f,
                    bokehActive = greenScreenMode == GreenScreenMode.DSLR_BOKEH,
                    timerSeconds = timerSeconds,
                    captureSpeed = captureSpeed,
                    onToggleFair = {
                        isAdjustingGlow = true
                        fairGlowPercent = if (fairGlowPercent > 0.15f) 0f else 0.85f
                    },
                    onToggleBokeh = {
                        greenScreenMode = if (greenScreenMode == GreenScreenMode.DSLR_BOKEH) {
                            GreenScreenMode.OFF
                        } else {
                            GreenScreenMode.DSLR_BOKEH
                        }
                    },
                    onCycleTimer = {
                        if (!isRecording) {
                            timerJob?.cancel()
                            countdownRemaining = 0
                            timerSeconds = when (timerSeconds) {
                                0 -> 3
                                3 -> 10
                                else -> 0
                            }
                        }
                    },
                    onCycleSpeed = {
                        if (!isRecording) {
                            captureSpeed = when {
                                captureSpeed < 0.75f -> 1f
                                captureSpeed > 1.5f -> 0.5f
                                else -> 2f
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                )
            }

            // Bottom Sweeping V-Wing Diamond Filter Prisms + Glass Turbine Shutter Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
                    .padding(top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiamondVWingFilterCarousel(
                    selectedShader = selectedDiamondFilter,
                    fairGlowPercent = fairGlowPercent,
                    livePreviewBitmap = liveFilterThumbnail,
                    onSelectShader = { shader ->
                        selectedDiamondFilter = shader
                        selectedFilter = shader.legacyPreset
                    }
                )

                DiamondCameraBottomDock(
                    destination = destination,
                    isVideoMode = isVideoMode,
                    isRecording = isRecording,
                    galleryThumb = liveFilterThumbnail,
                    onOpenGallery = {
                        val visualType = if (destination == CaptureDestination.REELS) {
                            ActivityResultContracts.PickVisualMedia.VideoOnly
                        } else {
                            ActivityResultContracts.PickVisualMedia.ImageAndVideo
                        }
                        galleryPicker.launch(PickVisualMediaRequest(visualType))
                    },
                    onShutterClick = {
                        if (countdownRemaining > 0) {
                            timerJob?.cancel()
                            countdownRemaining = 0
                        } else if (isRecording) {
                            toggleVideoRecording()
                        } else if (timerSeconds > 0) {
                            timerJob?.cancel()
                            timerJob = scope.launch {
                                for (sec in timerSeconds downTo 1) {
                                    countdownRemaining = sec
                                    delay(1000L)
                                }
                                countdownRemaining = 0
                                if (isVideoMode) toggleVideoRecording() else takePhoto()
                            }
                        } else {
                            if (isVideoMode) toggleVideoRecording() else takePhoto()
                        }
                    },
                    onOpenFiltersGrid = { showFiltersGridSheet = true },
                    onToggleVideoMode = {
                        if (!isRecording) {
                            isVideoMode = !isVideoMode
                        }
                    },
                    onSelectDestination = { dest ->
                        destination = dest
                        if (dest == CaptureDestination.REELS) {
                            isVideoMode = true
                        }
                    }
                )
            }
        }
    }

    if (showFiltersGridSheet) {
        DiamondFiltersGridSheet(
            selectedShader = selectedDiamondFilter,
            fairGlowPercent = fairGlowPercent,
            livePreviewBitmap = liveFilterThumbnail,
            onSelectShader = { shader ->
                selectedDiamondFilter = shader
                selectedFilter = shader.legacyPreset
            },
            onDismiss = { showFiltersGridSheet = false }
        )
    }

    if (showBeatSyncDialog) {
        BeatSyncDialog(
            selectedMusic = selectedMusic,
            isLowRamDevice = isLowRamDevice,
            onOpenMusicPicker = { showMusicPicker = true },
            onClearMusic = { selectedMusic = null },
            onVideoReady = { outFile ->
                showBeatSyncDialog = false
                capturedIsVideo = true
                capturedUri = Uri.fromFile(outFile)
                viewModel.postStatusMessage("Beat-Sync video ready! Add caption & post.")
            },
            onError = { msg -> viewModel.postStatusMessage(msg) },
            onDismiss = { showBeatSyncDialog = false }
        )
    }

    if (showMusicPicker) {
        MusicPickerDialog(
            currentMusic = selectedMusic,
            onSelectMusic = { selectedMusic = it },
            onDismiss = { showMusicPicker = false }
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun CaptureReviewComposer(
    mediaUri: Uri,
    isVideo: Boolean,
    selectedFilter: CameraFilterPreset,
    filterIntensity: Float,
    snapseedAdjustments: com.arshfaris.xflox.model.SnapseedAdjustments,
    showSnapseedSliders: Boolean,
    selectedCategory: FilterCategory,
    selectedArFilter: ArFaceFilter,
    captureSpeed: Float = 1f,
    liveFacesFallback: List<TrackedFaceState>,
    faceArEngine: FaceArEngine,
    onSelectCategory: (FilterCategory) -> Unit,
    onSelectFilter: (CameraFilterPreset) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onSnapseedChange: (com.arshfaris.xflox.model.SnapseedAdjustments) -> Unit,
    onToggleSnapseed: () -> Unit,
    onSelectArFilter: (ArFaceFilter) -> Unit,
    destination: CaptureDestination,
    onSelectDestination: (CaptureDestination) -> Unit,
    storyAudience: String,
    onSelectStoryAudience: (String) -> Unit,
    caption: String,
    onCaptionChange: (String) -> Unit,
    selectedMusic: MusicAttachment?,
    onOpenMusicPicker: () -> Unit,
    onOpenDeviceAudio: () -> Unit,
    onOpenProEditor: () -> Unit,
    onClearMusic: () -> Unit,
    users: List<com.arshfaris.xflox.model.UserProfile>,
    currentUserUid: String,
    selectedLocation: LocationPlace?,
    onSelectLocation: (LocationPlace?) -> Unit,
    taggedUserUids: Set<String>,
    onTaggedUsersChange: (Set<String>) -> Unit,
    hiddenUserUids: Set<String>,
    onHiddenUsersChange: (Set<String>) -> Unit,
    textOverlays: List<ComposerTextOverlay>,
    onTextOverlaysChange: (List<ComposerTextOverlay>) -> Unit,
    isGeneratingCaption: Boolean,
    onGenerateAiCaption: () -> Unit,
    isBusy: Boolean,
    onDiscard: () -> Unit,
    onPublish: () -> Unit
) {
    val context = LocalContext.current
    var reviewThumbnail by remember(mediaUri) { mutableStateOf<ImageBitmap?>(null) }
    var reviewFaces by remember(mediaUri) { mutableStateOf(liveFacesFallback) }
    var reviewWarpedBitmap by remember(mediaUri) { mutableStateOf<Bitmap?>(null) }
    var reviewDeckMode by remember {
        mutableStateOf(
            if (selectedArFilter != ArFaceFilter.NONE && selectedFilter == CameraFilterPreset.ORIGINAL) {
                StudioEffectDeckMode.AR_LENSES
            } else {
                StudioEffectDeckMode.COLOR_LUTS
            }
        )
    }

    var showTextEditor by remember { mutableStateOf(false) }
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showTagPeopleSheet by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showHideFromSheet by remember { mutableStateOf(false) }

    val musicAudioUrl = selectedMusic?.audioUrlOrUri.orEmpty()
    if (musicAudioUrl.isNotBlank()) {
        val musicPlayer = remember(musicAudioUrl, selectedMusic?.startMs, selectedMusic?.clipDurationMs) {
            com.arshfaris.xflox.media.DevicePerformanceOptimizer.buildExoPlayer(context).apply {
                repeatMode = Player.REPEAT_MODE_ONE
                setMediaItem(
                    OnlineMusicService.buildClippedMediaItem(
                        url = musicAudioUrl,
                        startMs = selectedMusic?.startMs ?: 0L,
                        clipDurationMs = selectedMusic?.clipDurationMs ?: 0L
                    )
                )
                prepare()
                playWhenReady = true
            }
        }
        DisposableEffect(musicPlayer) {
            onDispose {
                runCatching { musicPlayer.stop() }
                runCatching { musicPlayer.release() }
            }
        }
    }

    LaunchedEffect(mediaUri, isVideo) {
        reviewThumbnail = loadReviewThumbnail(context, mediaUri, isVideo)
        if (!isVideo) {
            val detected = withContext(Dispatchers.Default) {
                val bmp = loadOrientedBitmap(context, mediaUri) ?: return@withContext emptyList()
                try {
                    faceArEngine.detectFacesBlocking(bmp, useAccurate = true)
                } finally {
                    bmp.recycle()
                }
            }
            if (detected.isNotEmpty()) {
                reviewFaces = detected
            }
        } else if (reviewFaces.isEmpty()) {
            val probed = withContext(Dispatchers.Default) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, mediaUri)
                    val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (frame != null) {
                        val faces = faceArEngine.detectFacesBlocking(frame, useAccurate = false)
                        frame.recycle()
                        faces
                    } else emptyList()
                } catch (_: Throwable) {
                    emptyList()
                } finally {
                    runCatching { retriever.release() }
                }
            }
            if (probed.isNotEmpty()) {
                reviewFaces = probed
            }
        }
    }

    LaunchedEffect(mediaUri, isVideo, selectedArFilter, reviewFaces) {
        if (!isVideo && selectedArFilter.requiresBitmapWarp && reviewFaces.isNotEmpty()) {
            reviewWarpedBitmap = withContext(Dispatchers.Default) {
                val bmp = loadOrientedBitmap(context, mediaUri) ?: return@withContext null
                try {
                    val maxDim = 960
                    val scale = minOf(1f, maxDim.toFloat() / maxOf(bmp.width, bmp.height).coerceAtLeast(1))
                    val scaled = if (scale < 0.99f) {
                        Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true).also {
                            if (it !== bmp) bmp.recycle()
                        }
                    } else {
                        bmp
                    }
                    ArFaceCanvasRenderer.applyBigEyesWarpToBitmap(scaled, reviewFaces).also {
                        scaled.recycle()
                    }
                } catch (_: Throwable) {
                    null
                }
            }
        } else {
            reviewWarpedBitmap = null
        }
    }

    val effectiveDest = if (destination == CaptureDestination.REELS && !isVideo) {
        CaptureDestination.FEED
    } else {
        destination
    }
    val modeTitle = when (effectiveDest) {
        CaptureDestination.FEED -> "New Post"
        CaptureDestination.STORY -> "New Story"
        CaptureDestination.REELS -> "New Reel"
    }
    val audienceKey = if (storyAudience.equals("CLOSE_FRIENDS", ignoreCase = true) ||
        storyAudience.equals("inner_circle", ignoreCase = true)
    ) "inner_circle" else "public"

    CyberGlassPostComposer(
        modeTitle = modeTitle,
        primaryActionLabel = "Post",
        caption = caption,
        onCaptionChange = onCaptionChange,
        captionPlaceholder = "Write a caption or #hashtags...",
        selectedMusic = selectedMusic,
        audience = audienceKey,
        onAudienceChange = { key ->
            onSelectStoryAudience(if (key == "inner_circle") "CLOSE_FRIENDS" else "PUBLIC")
        },
        hiddenCount = hiddenUserUids.size,
        onOpenHideFrom = { showHideFromSheet = true },
        selectedLocation = selectedLocation,
        taggedCount = taggedUserUids.size,
        textOverlays = textOverlays,
        onUpdateOverlayOffset = { id, xFrac, yFrac ->
            onTextOverlaysChange(
                textOverlays.map {
                    if (it.id == id) it.copy(offsetXFraction = xFrac, offsetYFraction = yFrac) else it
                }
            )
        },
        onRemoveOverlay = { id ->
            onTextOverlaysChange(textOverlays.filterNot { it.id == id })
        },
        onOpenTextEditor = { showTextEditor = true },
        onOpenFilters = { showFiltersSheet = !showFiltersSheet },
        onOpenTagPeople = { showTagPeopleSheet = true },
        onOpenLocationPicker = { showLocationSheet = true },
        onClearLocation = { onSelectLocation(null) },
        onOpenOnlineMusic = onOpenMusicPicker,
        onOpenDeviceAudio = onOpenDeviceAudio,
        onDiscard = onDiscard,
        onSubmit = onPublish,
        isPublishing = isBusy,
        headerExtraSlot = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CaptureDestination.entries.forEach { dest ->
                    val enabledForMedia = dest != CaptureDestination.REELS || isVideo
                    val selected = effectiveDest == dest
                    Surface(
                        onClick = { if (enabledForMedia) onSelectDestination(dest) },
                        enabled = enabledForMedia,
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) NeonCyan.copy(alpha = 0.2f) else Color(0xCC0D1326),
                        border = BorderStroke(
                            1.dp,
                            if (selected) NeonCyan else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("review_dest_${dest.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when (dest) {
                                    CaptureDestination.FEED -> "Post"
                                    CaptureDestination.STORY -> "Story"
                                    CaptureDestination.REELS -> "Reel"
                                },
                                color = when {
                                    !enabledForMedia -> TextSecondary.copy(alpha = 0.45f)
                                    selected -> NeonCyan
                                    else -> Color.White.copy(alpha = 0.85f)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        },
        previewBottomRightBadge = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = { if (!isGeneratingCaption) onGenerateAiCaption() },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xCC0D1326),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ai_generate_caption_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isGeneratingCaption) {
                            CircularProgressIndicator(
                                color = NeonCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI Caption", tint = NeonCyan, modifier = Modifier.size(14.dp))
                        }
                        Text("AI", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Surface(
                    onClick = onOpenProEditor,
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xCC0D1326),
                    border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("open_pro_editor_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Pro Edit", tint = NeonMagenta, modifier = Modifier.size(14.dp))
                        Text("Edit", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    ) {
        if (isVideo) {
            val player = remember(mediaUri) {
                com.arshfaris.xflox.media.DevicePerformanceOptimizer.buildExoPlayer(context).apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    setMediaItem(MediaItem.fromUri(mediaUri))
                    prepare()
                    playWhenReady = true
                }
            }
            LaunchedEffect(player, musicAudioUrl, captureSpeed) {
                player.volume = if (musicAudioUrl.isNotBlank()) 0.2f else 1f
                player.setPlaybackSpeed(captureSpeed.coerceIn(0.5f, 2f))
            }
            DisposableEffect(player) {
                onDispose { player.release() }
            }
            FilteredVideoPlayerView(
                exoPlayer = player,
                filter = selectedFilter,
                intensity = filterIntensity,
                snapseedAdjustments = snapseedAdjustments,
                modifier = Modifier.fillMaxSize()
            )
            LiveArFaceOverlayCanvas(
                faces = reviewFaces,
                arFilter = selectedArFilter,
                centerCropMatch = true
            )
            InstagramFilterAtmosphereOverlay(filter = selectedFilter, intensity = filterIntensity)
        } else {
            val warpBmp = reviewWarpedBitmap
            if (warpBmp != null && !warpBmp.isRecycled) {
                Image(
                    bitmap = warpBmp.asImageBitmap(),
                    contentDescription = "Captured preview",
                    contentScale = ContentScale.Crop,
                    colorFilter = snapseedAdjustments.toComposeColorFilter(selectedFilter, filterIntensity),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = mediaUri,
                    contentDescription = "Captured preview",
                    contentScale = ContentScale.Crop,
                    colorFilter = snapseedAdjustments.toComposeColorFilter(selectedFilter, filterIntensity),
                    modifier = Modifier.fillMaxSize()
                )
            }
            LiveArFaceOverlayCanvas(
                faces = reviewFaces,
                arFilter = selectedArFilter,
                centerCropMatch = true
            )
            InstagramFilterAtmosphereOverlay(filter = selectedFilter, intensity = filterIntensity)
            com.arshfaris.xflox.ui.components.SnapseedVignetteOverlay(
                vignette = snapseedAdjustments.vignette
            )
        }
    }

    if (showFiltersSheet) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showFiltersSheet = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showFiltersSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = Color(0xFA0B1020),
                    border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(NeonCyan, NeonMagenta))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AI Filters & AR Lenses",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            IconButton(onClick = { showFiltersSheet = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close filters", tint = TextSecondary)
                            }
                        }

                        if (showSnapseedSliders) {
                            com.arshfaris.xflox.ui.components.SnapseedTuneSlidersPanel(
                                adjustments = snapseedAdjustments,
                                onAdjustmentsChange = onSnapseedChange,
                                onClose = onToggleSnapseed
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudioEffectModeSwitcher(
                                deckMode = reviewDeckMode,
                                activeFilter = selectedFilter,
                                activeArFilter = selectedArFilter,
                                onSelectDeckMode = { reviewDeckMode = it }
                            )
                            Surface(
                                onClick = onToggleSnapseed,
                                shape = RoundedCornerShape(999.dp),
                                color = if (showSnapseedSliders) Color(0xFFF5D06F).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(1.dp, if (showSnapseedSliders) Color(0xFFF5D06F) else GlassBorderLight),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Tune", tint = Color(0xFFF5D06F), modifier = Modifier.size(16.dp))
                                    Text("Tune", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }

                        if (reviewDeckMode == StudioEffectDeckMode.COLOR_LUTS) {
                            FilterCategoryTabsRow(
                                selectedCategory = selectedCategory,
                                onSelectCategory = onSelectCategory
                            )
                            FilterCarouselRow(
                                selectedFilter = selectedFilter,
                                selectedCategory = selectedCategory,
                                previewBitmap = reviewThumbnail,
                                onSelectFilter = onSelectFilter
                            )
                        } else {
                            ArLensCarouselRow(
                                selectedArFilter = selectedArFilter,
                                onSelectArFilter = onSelectArFilter
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTextEditor) {
        TextOverlayEditorDialog(
            onAddOverlay = { overlay ->
                onTextOverlaysChange(textOverlays + overlay)
            },
            onDismiss = { showTextEditor = false }
        )
    }

    if (showTagPeopleSheet) {
        TagPeopleDialog(
            users = users,
            currentUserUid = currentUserUid,
            initiallyTagged = taggedUserUids,
            onConfirm = onTaggedUsersChange,
            onDismiss = { showTagPeopleSheet = false }
        )
    }

    if (showLocationSheet) {
        LocationPickerDialog(
            selectedPlace = selectedLocation,
            onSelectLocation = onSelectLocation,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showHideFromSheet) {
        HideFromDialog(
            users = users,
            currentUserUid = currentUserUid,
            initiallyHidden = hiddenUserUids,
            onConfirm = onHiddenUsersChange,
            onDismiss = { showHideFromSheet = false }
        )
    }
}


private fun findTextureView(view: View): TextureView? {
    if (view is TextureView) return view
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            findTextureView(view.getChildAt(i))?.let { return it }
        }
    }
    return null
}

private fun applyFilterToPreviewView(
    previewView: PreviewView,
    filter: CameraFilterPreset,
    intensity: Float,
    snapseedAdjustments: com.arshfaris.xflox.model.SnapseedAdjustments = com.arshfaris.xflox.model.SnapseedAdjustments(),
    diamondShader: DiamondFilterShader? = null,
    fairGlowPercent: Float = 0f
) {
    val textureView = findTextureView(previewView) ?: return
    if (diamondShader != null) {
        val activeDiamond = diamondShader != DiamondFilterShader.NORMAL || fairGlowPercent > 0.02f
        if (!activeDiamond && !snapseedAdjustments.hasColorMatrixAdjustments) {
            textureView.setLayerType(View.LAYER_TYPE_NONE, null)
        } else {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(
                    diamondShader.toBlendedMatrixValues(fairGlow = fairGlowPercent, intensity = 1f)
                )
            }
            textureView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
        }
        return
    }
    val hasPreset = filter != CameraFilterPreset.ORIGINAL && intensity > 0.01f
    if (!hasPreset && !snapseedAdjustments.hasColorMatrixAdjustments) {
        textureView.setLayerType(View.LAYER_TYPE_NONE, null)
    } else {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(
                snapseedAdjustments.combineWithPreset(filter, intensity)
            )
        }
        textureView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
    }
}

internal enum class CameraFrameQuality {
    REAL_SCENE,
    BLANK_OR_PENDING,
    SYNTHETIC_PATTERN
}

internal fun isRunningOnEmulator(): Boolean {
    val fingerprint = Build.FINGERPRINT.orEmpty().lowercase(Locale.US)
    val model = Build.MODEL.orEmpty().lowercase(Locale.US)
    val manufacturer = Build.MANUFACTURER.orEmpty().lowercase(Locale.US)
    val hardware = Build.HARDWARE.orEmpty().lowercase(Locale.US)
    val product = Build.PRODUCT.orEmpty().lowercase(Locale.US)
    return fingerprint.startsWith("generic") ||
        fingerprint.startsWith("unknown") ||
        model.contains("emulator") ||
        model.contains("android sdk") ||
        model.contains("sdk_gphone") ||
        manufacturer.contains("genymotion") ||
        hardware.contains("goldfish") ||
        hardware.contains("ranchu") ||
        product.contains("sdk_gphone") ||
        product.contains("emulator")
}

internal fun analyzeCameraPixels(
    width: Int,
    height: Int,
    strictEmulatorChecks: Boolean,
    pixelAt: (x: Int, y: Int) -> Int
): CameraFrameQuality {
    if (width < 32 || height < 32) return CameraFrameQuality.BLANK_OR_PENDING

    // 1. Sample dense grid for global contrast, pixel flatness (no sensor grain), and yellow/green test blocks
    val gridCols = 20
    val gridRows = 26
    val step = 2
    var minGlobalR = 255
    var maxGlobalR = 0
    var minGlobalG = 255
    var maxGlobalG = 0
    var minGlobalB = 255
    var maxGlobalB = 0

    var totalLocalPairs = 0
    var flatLocalPairs = 0
    var sharpGridEdges = 0
    var yellowGreenBlockSamples = 0
    var totalSamples = 0
    val rowAvg = IntArray(gridCols * 3)

    for (ry in 0 until gridRows) {
        val y = ((0.06f + 0.88f * ry / gridRows) * height).toInt().coerceIn(0, height - step - 1)
        var prevR = -1
        var prevG = -1
        var prevB = -1
        for (cx in 0 until gridCols) {
            val x = ((0.06f + 0.88f * cx / gridCols) * width).toInt().coerceIn(0, width - step - 1)
            val p1 = pixelAt(x, y)
            val r1 = (p1 ushr 16) and 0xFF
            val g1 = (p1 ushr 8) and 0xFF
            val b1 = p1 and 0xFF

            val pRight = pixelAt(x + step, y)
            val rR = (pRight ushr 16) and 0xFF
            val gR = (pRight ushr 8) and 0xFF
            val bR = pRight and 0xFF

            val pDown = pixelAt(x, y + step)
            val rD = (pDown ushr 16) and 0xFF
            val gD = (pDown ushr 8) and 0xFF
            val bD = pDown and 0xFF

            if (abs(r1 - rR) + abs(g1 - gR) + abs(b1 - bR) <= 4) flatLocalPairs++
            if (abs(r1 - rD) + abs(g1 - gD) + abs(b1 - bD) <= 4) flatLocalPairs++
            totalLocalPairs += 2

            if (r1 < minGlobalR) minGlobalR = r1
            if (r1 > maxGlobalR) maxGlobalR = r1
            if (g1 < minGlobalG) minGlobalG = g1
            if (g1 > maxGlobalG) maxGlobalG = g1
            if (b1 < minGlobalB) minGlobalB = b1
            if (b1 > maxGlobalB) maxGlobalB = b1

            if (prevR >= 0 && (abs(r1 - prevR) + abs(g1 - prevG) + abs(b1 - prevB)) >= 60) {
                sharpGridEdges++
            }
            if (ry > 0) {
                val base = cx * 3
                val upDiff = abs(r1 - rowAvg[base]) + abs(g1 - rowAvg[base + 1]) + abs(b1 - rowAvg[base + 2])
                if (upDiff >= 60) sharpGridEdges++
            }
            rowAvg[cx * 3] = r1
            rowAvg[cx * 3 + 1] = g1
            rowAvg[cx * 3 + 2] = b1
            prevR = r1
            prevG = g1
            prevB = b1

            // Detect saturated yellow, green, cyan, or magenta emulator test-block patches
            val isSyntheticYellow = r1 >= 185 && g1 >= 185 && b1 <= 95
            val isSyntheticGreen = g1 >= 145 && r1 <= 120 && b1 <= 120 && (g1 - maxOf(r1, b1)) >= 45
            val isSyntheticYellowGreen = g1 >= 150 && r1 >= 115 && b1 <= 90 && (g1 - b1) >= 85
            if (isSyntheticYellow || isSyntheticGreen || isSyntheticYellowGreen) {
                yellowGreenBlockSamples++
            }
            totalSamples++
        }
    }

    val maxGlobalDiff = maxOf(
        maxGlobalR - minGlobalR,
        maxGlobalG - minGlobalG,
        maxGlobalB - minGlobalB
    )
    if (maxGlobalDiff <= 8) {
        return CameraFrameQuality.BLANK_OR_PENDING
    }

    val flatRatio = flatLocalPairs.toFloat() / totalLocalPairs.coerceAtLeast(1)
    val yellowGreenRatio = yellowGreenBlockSamples.toFloat() / totalSamples.coerceAtLeast(1)

    // 2. Classic vertical SMPTE color bars
    val colCount = 14
    val ySamples = floatArrayOf(0.20f, 0.38f, 0.55f, 0.72f)
    var uniformColumns = 0
    var sharpHorizontalSteps = 0
    var prevColR = -1
    var prevColG = -1
    var prevColB = -1

    for (i in 0 until colCount) {
        val x = ((i + 0.5f) / colCount * width).toInt().coerceIn(0, width - 1)
        var minR = 255; var maxR = 0
        var minG = 255; var maxG = 0
        var minB = 255; var maxB = 0
        var sumR = 0; var sumG = 0; var sumB = 0

        for (yf in ySamples) {
            val y = (yf * height).toInt().coerceIn(0, height - 1)
            val px = pixelAt(x, y)
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            if (r < minR) minR = r; if (r > maxR) maxR = r
            if (g < minG) minG = g; if (g > maxG) maxG = g
            if (b < minB) minB = b; if (b > maxB) maxB = b
            sumR += r; sumG += g; sumB += b
        }

        if (maxOf(maxR - minR, maxG - minG, maxB - minB) <= 12) {
            uniformColumns++
        }

        val avgR = sumR / ySamples.size
        val avgG = sumG / ySamples.size
        val avgB = sumB / ySamples.size
        if (prevColR >= 0 && (abs(avgR - prevColR) + abs(avgG - prevColG) + abs(avgB - prevColB)) >= 60) {
            sharpHorizontalSteps++
        }
        prevColR = avgR; prevColG = avgG; prevColB = avgB
    }
    if (uniformColumns >= 10 && sharpHorizontalSteps >= 4) {
        return CameraFrameQuality.SYNTHETIC_PATTERN
    }

    // 3. Horizontal color bars
    val rowCount = 14
    val xSamples = floatArrayOf(0.20f, 0.38f, 0.55f, 0.72f)
    var uniformRows = 0
    var sharpVerticalSteps = 0
    var prevRowR = -1
    var prevRowG = -1
    var prevRowB = -1

    for (i in 0 until rowCount) {
        val y = ((i + 0.5f) / rowCount * height).toInt().coerceIn(0, height - 1)
        var minR = 255; var maxR = 0
        var minG = 255; var maxG = 0
        var minB = 255; var maxB = 0
        var sumR = 0; var sumG = 0; var sumB = 0

        for (xf in xSamples) {
            val x = (xf * width).toInt().coerceIn(0, width - 1)
            val px = pixelAt(x, y)
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            if (r < minR) minR = r; if (r > maxR) maxR = r
            if (g < minG) minG = g; if (g > maxG) maxG = g
            if (b < minB) minB = b; if (b > maxB) maxB = b
            sumR += r; sumG += g; sumB += b
        }

        if (maxOf(maxR - minR, maxG - minG, maxB - minB) <= 12) {
            uniformRows++
        }

        val avgR = sumR / xSamples.size
        val avgG = sumG / xSamples.size
        val avgB = sumB / xSamples.size
        if (prevRowR >= 0 && (abs(avgR - prevRowR) + abs(avgG - prevRowG) + abs(avgB - prevRowB)) >= 60) {
            sharpVerticalSteps++
        }
        prevRowR = avgR; prevRowG = avgG; prevRowB = avgB
    }
    if (uniformRows >= 10 && sharpVerticalSteps >= 3) {
        return CameraFrameQuality.SYNTHETIC_PATTERN
    }

    // 4. Flat synthetic block / VirtualScene yellow-green test pattern detection
    if (flatRatio >= 0.78f && maxGlobalDiff >= 95 && sharpGridEdges >= 4) {
        return CameraFrameQuality.SYNTHETIC_PATTERN
    }
    if (strictEmulatorChecks) {
        val flatBlocks = flatRatio >= 0.48f && maxGlobalDiff >= 65 && sharpGridEdges >= 2
        val yellowGreenGrid = yellowGreenRatio >= 0.14f && flatRatio >= 0.35f
        val checkerBlocks = sharpGridEdges >= 6 && flatRatio >= 0.30f && maxGlobalDiff >= 90
        if (flatBlocks || yellowGreenGrid || checkerBlocks) {
            return CameraFrameQuality.SYNTHETIC_PATTERN
        }
    }

    return CameraFrameQuality.REAL_SCENE
}

private fun analyzeCameraBitmap(bitmap: Bitmap, strictEmulatorChecks: Boolean): CameraFrameQuality {
    return analyzeCameraPixels(
        width = bitmap.width,
        height = bitmap.height,
        strictEmulatorChecks = strictEmulatorChecks,
        pixelAt = { x, y -> bitmap.getPixel(x, y) }
    )
}


private suspend fun loadReviewThumbnail(context: Context, uri: Uri, isVideo: Boolean): ImageBitmap? =
    withContext(Dispatchers.IO) {
        if (isVideo) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?.let { frame ->
                        val scaled = Bitmap.createScaledBitmap(frame, 180, 180, true)
                        if (scaled !== frame) frame.recycle()
                        scaled.asImageBitmap()
                    }
            } catch (_: Exception) {
                null
            } finally {
                runCatching { retriever.release() }
            }
        } else {
            try {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                }
            } catch (_: Exception) {
                null
            }
        }
    }
