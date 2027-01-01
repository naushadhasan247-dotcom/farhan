package com.arshfaris.xflox.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.CloudMediaStorageService
import com.arshfaris.xflox.data.CustomServerAuthClient
import com.arshfaris.xflox.security.OwnerMlKitFaceDetector
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.sqrt

private enum class FaceScanStage {
    CENTER_FACE,
    HOLD_STEADY,
    CAPTURING,
    VALIDATING_PHOTO,
    UPLOADING,
    UPLOAD_FAILED,
    VERIFIED
}

private data class LiveFaceStatus(
    val faceCount: Int = 0,
    val qualityOk: Boolean = false,
    val averageLuma: Float = 0f
)

private val ScannerDeepBg = Color(0xFF030712)
private val ScannerMidBg = Color(0xFF071326)
private val NeonBluePrimary = Color(0xFF00D4FF)
private val NeonBlueAccent = Color(0xFF0077FF)
private val NeonBlueGlow = Color(0xFF38F2FF)
private val AlertRose = Color(0xFFFF6B8A)

/**
 * Mandatory front-camera live face verification screen for new account creation.
 * - Strictly front camera (no gallery picker, no back camera fallback).
 * - Uses on-device ML Kit Face Detection on BOTH live preview frames and captured selfie JPEG.
 * - Rejects blank, dark, washed-out, 0-face, and 2+ face captures.
 * - Uploads verified selfie to Cloudinary and saves face_verification_url on the custom server.
 * - Blocks account completion until upload and server save both succeed.
 */
@Composable
fun FaceVerificationScreen(
    userEmail: String,
    accessToken: String = "",
    userId: String = "",
    isSavingStatus: Boolean = false,
    onVerified: (snapshotPath: String) -> Unit,
    onVerifiedWithUrl: ((facePhotoUrl: String, localPath: String) -> Unit)? = null,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val cloudStorage = remember(context) { CloudMediaStorageService(context.applicationContext) }
    val serverAuthClient = remember { CustomServerAuthClient() }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequested = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionRequested = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val isBusy = isSavingStatus ||
        false

    var scanStage by remember { mutableStateOf(FaceScanStage.CENTER_FACE) }
    var statusMessage by remember { mutableStateOf("Position your face inside the circle") }
    var statusError by remember { mutableStateOf<String?>(null) }
    var livenessProgress by remember { mutableFloatStateOf(0.06f) }
    var validFaceFramesCount by remember { mutableIntStateOf(0) }
    var liveFaceCount by remember { mutableIntStateOf(0) }
    var liveQualityOk by remember { mutableStateOf(false) }
    var lastFrameAnalyzeMs by remember { mutableLongStateOf(0L) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var verifiedSnapshotPath by remember { mutableStateOf("") }
    var verifiedCloudUrl by remember { mutableStateOf("") }
    var pendingUploadBytes by remember { mutableStateOf<ByteArray?>(null) }
    var cameraRetryKey by remember { mutableIntStateOf(0) }

    BackHandler(enabled = !isSavingStatus && scanStage != FaceScanStage.UPLOADING && scanStage != FaceScanStage.CAPTURING && scanStage != FaceScanStage.VALIDATING_PHOTO) {
        onCancel()
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    fun performUploadAndSave(bytes: ByteArray, localPath: String) {
        scanStage = FaceScanStage.UPLOADING
        statusError = null
        statusMessage = "Uploading verified selfie securely..."
        livenessProgress = 0.92f

        scope.launch {
            val uploadResult = cloudStorage.uploadFaceVerificationSelfie(
                bytes = bytes,
                userId = userId.ifBlank { userEmail.substringBefore("@").ifBlank { "user" } }
            )
            val uploadedUrl = uploadResult.getOrElse { err ->
                pendingUploadBytes = bytes
                verifiedSnapshotPath = localPath
                scanStage = FaceScanStage.UPLOAD_FAILED
                statusError = err.localizedMessage
                    ?: "Failed to upload selfie to cloud storage. Check your internet and retry."
                statusMessage = "Upload required before completing account"
                return@launch
            }

            if (AppConfig.isCustomServerConfigured() && accessToken.isNotBlank()) {
                statusMessage = "Saving verification to your account..."
                val saveRes = serverAuthClient.saveFaceVerificationPhoto(
                    token = accessToken,
                    facePhotoUrl = uploadedUrl,
                    userId = userId
                )
                saveRes.onFailure { err ->
                    pendingUploadBytes = bytes
                    verifiedSnapshotPath = localPath
                    scanStage = FaceScanStage.UPLOAD_FAILED
                    statusError = err.localizedMessage
                        ?: "Could not save face verification to your profile. Please retry."
                    statusMessage = "Server verification save required"
                    return@launch
                }
            }

            verifiedCloudUrl = uploadedUrl
            verifiedSnapshotPath = localPath
            pendingUploadBytes = null
            livenessProgress = 1f
            statusError = null
            statusMessage = "Identity verified!"
            scanStage = FaceScanStage.VERIFIED
        }
    }

    fun resetToScan(errorMsg: String? = null) {
        validFaceFramesCount = 0
        livenessProgress = 0.08f
        statusError = errorMsg
        statusMessage = "Position your face inside the circle"
        pendingUploadBytes = null
        scanStage = FaceScanStage.CENTER_FACE
    }

    fun triggerCapture() {
        if (
            scanStage == FaceScanStage.CAPTURING ||
            scanStage == FaceScanStage.VALIDATING_PHOTO ||
            scanStage == FaceScanStage.UPLOADING ||
            scanStage == FaceScanStage.VERIFIED
        ) return

        scanStage = FaceScanStage.CAPTURING
        statusError = null
        statusMessage = "Capturing live selfie..."
        livenessProgress = 0.80f

        val dir = File(context.filesDir, "face_verification").apply {
            if (!exists()) mkdirs()
        }
        val outputFile = File(dir, "face_verified_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    scanStage = FaceScanStage.VALIDATING_PHOTO
                    statusMessage = "Checking captured face clearly..."
                    scope.launch {
                        val validation = withContext(Dispatchers.Default) {
                            validateAndCompressCapturedSelfie(outputFile)
                        }
                        validation.fold(
                            onSuccess = { jpegBytes ->
                                performUploadAndSave(jpegBytes, outputFile.absolutePath)
                            },
                            onFailure = { err ->
                                runCatching { outputFile.delete() }
                                resetToScan(err.localizedMessage ?: "No clear human face detected. Try again.")
                            }
                        )
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    resetToScan("Could not capture selfie snapshot. Hold steady and try again.")
                }
            }
        )
    }

    LaunchedEffect(scanStage) {
        if (scanStage == FaceScanStage.VERIFIED && verifiedSnapshotPath.isNotBlank()) {
            delay(900L)
            if (onVerifiedWithUrl != null) {
                onVerifiedWithUrl(verifiedCloudUrl, verifiedSnapshotPath)
            } else {
                onVerified(verifiedSnapshotPath)
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = livenessProgress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
        label = "face_scan_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "face_scanner_anim")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    val singleFaceReady = liveFaceCount == 1 && liveQualityOk

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ScannerDeepBg, ScannerMidBg, ScannerDeepBg)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("face_verification_screen")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonBluePrimary.copy(alpha = 0.16f * pulseGlow),
                        NeonBlueAccent.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.42f),
                    radius = size.minDimension * 0.72f
                ),
                center = Offset(size.width / 2f, size.height * 0.42f),
                radius = size.minDimension * 0.72f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onCancel,
                    enabled = !isBusy &&
                        scanStage != FaceScanStage.CAPTURING &&
                        scanStage != FaceScanStage.VALIDATING_PHOTO &&
                        scanStage != FaceScanStage.UPLOADING,
                    modifier = Modifier.testTag("face_verify_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = NeonBluePrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NeonBluePrimary.copy(alpha = 0.42f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = NeonBlueGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "REQUIRED SELFIE CHECK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = NeonBlueGlow
                        )
                    }
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = when (scanStage) {
                    FaceScanStage.VERIFIED -> "Face Verified!"
                    FaceScanStage.UPLOADING -> "Securing Your Selfie..."
                    FaceScanStage.UPLOAD_FAILED -> "Upload Needed"
                    FaceScanStage.VALIDATING_PHOTO -> "Checking Face..."
                    FaceScanStage.CAPTURING -> "Capturing Selfie..."
                    else -> "Live Face Verification"
                },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                ),
                color = when (scanStage) {
                    FaceScanStage.VERIFIED -> NeonMint
                    FaceScanStage.UPLOAD_FAILED -> AlertRose
                    else -> TextPrimary
                },
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    !hasCameraPermission -> "Front camera permission is required to verify your account."
                    else -> statusMessage
                },
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    scanStage == FaceScanStage.VERIFIED -> NeonMint
                    liveFaceCount > 1 || scanStage == FaceScanStage.UPLOAD_FAILED -> AlertRose
                    singleFaceReady -> NeonBlueGlow
                    else -> TextSecondary
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("face_verify_prompt_text")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(296.dp)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission && cameraError == null) {
                    CameraFrontScannerPreview(
                        lifecycleOwner = lifecycleOwner,
                        cameraRetryKey = cameraRetryKey,
                        imageCapture = imageCapture,
                        onFaceAnalysis = { result ->
                            val now = System.currentTimeMillis()
                            if (now - lastFrameAnalyzeMs < 240L) return@CameraFrontScannerPreview
                            lastFrameAnalyzeMs = now
                            if (
                                scanStage == FaceScanStage.CAPTURING ||
                                scanStage == FaceScanStage.VALIDATING_PHOTO ||
                                scanStage == FaceScanStage.UPLOADING ||
                                scanStage == FaceScanStage.UPLOAD_FAILED ||
                                scanStage == FaceScanStage.VERIFIED
                            ) {
                                return@CameraFrontScannerPreview
                            }

                            liveFaceCount = result.faceCount
                            liveQualityOk = result.qualityOk

                            when {
                                result.averageLuma < 20f -> {
                                    validFaceFramesCount = (validFaceFramesCount - 1).coerceAtLeast(0)
                                    livenessProgress = (0.08f + validFaceFramesCount * 0.14f).coerceAtMost(0.75f)
                                    statusMessage = "Too dark — move into better lighting"
                                    scanStage = FaceScanStage.CENTER_FACE
                                }
                                result.averageLuma > 248f -> {
                                    validFaceFramesCount = (validFaceFramesCount - 1).coerceAtLeast(0)
                                    livenessProgress = (0.08f + validFaceFramesCount * 0.14f).coerceAtMost(0.75f)
                                    statusMessage = "Too bright — avoid direct glare"
                                    scanStage = FaceScanStage.CENTER_FACE
                                }
                                result.faceCount == 0 -> {
                                    validFaceFramesCount = (validFaceFramesCount - 1).coerceAtLeast(0)
                                    livenessProgress = (0.08f + validFaceFramesCount * 0.14f).coerceAtMost(0.75f)
                                    statusMessage = "No face detected — look into the circle"
                                    scanStage = FaceScanStage.CENTER_FACE
                                }
                                result.faceCount > 1 -> {
                                    validFaceFramesCount = 0
                                    livenessProgress = 0.08f
                                    statusMessage = "Multiple faces detected — only 1 person allowed"
                                    scanStage = FaceScanStage.CENTER_FACE
                                }
                                !result.qualityOk -> {
                                    validFaceFramesCount = (validFaceFramesCount - 1).coerceAtLeast(0)
                                    livenessProgress = (0.14f + validFaceFramesCount * 0.14f).coerceAtMost(0.75f)
                                    statusMessage = "Look straight at the front camera"
                                    scanStage = FaceScanStage.CENTER_FACE
                                }
                                else -> {
                                    validFaceFramesCount++
                                    statusError = null
                                    livenessProgress = (0.22f + validFaceFramesCount * 0.14f).coerceAtMost(0.78f)
                                    scanStage = FaceScanStage.HOLD_STEADY
                                    statusMessage = "Face detected — hold steady..."
                                    if (validFaceFramesCount >= 5) {
                                        triggerCapture()
                                    }
                                }
                            }
                        },
                        onCameraError = { err -> cameraError = err },
                        modifier = Modifier
                            .size(242.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(242.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A1628))
                            .border(1.dp, NeonBluePrimary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraFront,
                                contentDescription = "Front camera required",
                                tint = NeonBluePrimary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = cameraError ?: if (permissionRequested) {
                                    "Allow front camera access to capture your live selfie."
                                } else {
                                    "Starting front camera..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Neon-blue scanner ring & laser sweep overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeOuter = 4.dp.toPx()
                    val strokeProgress = 5.5.dp.toPx()
                    val radius = size.minDimension / 2f - 4.dp.toPx()
                    val innerRadius = radius - 14.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)

                    val activeColor = when {
                        scanStage == FaceScanStage.VERIFIED -> NeonMint
                        liveFaceCount > 1 || scanStage == FaceScanStage.UPLOAD_FAILED -> AlertRose
                        else -> NeonBluePrimary
                    }

                    drawCircle(
                        color = activeColor.copy(alpha = 0.22f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )

                    val arcRect = androidx.compose.ui.geometry.Rect(
                        left = center.x - radius,
                        top = center.y - radius,
                        right = center.x + radius,
                        bottom = center.y + radius
                    )
                    val path = Path()
                    val segments = listOf(0f to 68f, 120f to 52f, 210f to 76f, 315f to 30f)
                    segments.forEach { (start, sweep) ->
                        path.reset()
                        path.arcTo(
                            rect = arcRect,
                            startAngleDegrees = start + ringRotation,
                            sweepAngleDegrees = sweep,
                            forceMoveTo = true
                        )
                        drawPath(
                            path = path,
                            color = activeColor.copy(alpha = 0.85f * pulseGlow),
                            style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                        )
                    }

                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = innerRadius,
                        center = center,
                        style = Stroke(width = strokeProgress)
                    )

                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = when (scanStage) {
                                FaceScanStage.VERIFIED -> listOf(NeonMint, NeonCyan, NeonMint)
                                FaceScanStage.UPLOAD_FAILED -> listOf(AlertRose, Color(0xFFFF9FB3), AlertRose)
                                else -> listOf(NeonBlueAccent, NeonBluePrimary, NeonBlueGlow, NeonBlueAccent)
                            }
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                        size = androidx.compose.ui.geometry.Size(innerRadius * 2f, innerRadius * 2f),
                        style = Stroke(width = strokeProgress, cap = StrokeCap.Round)
                    )

                    if (
                        hasCameraPermission &&
                        scanStage != FaceScanStage.VERIFIED &&
                        scanStage != FaceScanStage.UPLOADING &&
                        scanStage != FaceScanStage.UPLOAD_FAILED
                    ) {
                        val previewRadius = innerRadius - 8.dp.toPx()
                        val y = (center.y - previewRadius) + (previewRadius * 2f * scanLineProgress)
                        val dy = abs(y - center.y)
                        if (dy < previewRadius) {
                            val halfWidth = sqrt((previewRadius * previewRadius - dy * dy).coerceAtLeast(0f))
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        NeonBlueGlow.copy(alpha = 0.9f),
                                        NeonBluePrimary,
                                        NeonBlueGlow.copy(alpha = 0.9f),
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(center.x - halfWidth, y),
                                end = Offset(center.x + halfWidth, y),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = scanStage == FaceScanStage.VERIFIED,
                    enter = fadeIn(tween(260)) + scaleIn(spring(dampingRatio = 0.65f)),
                    exit = fadeOut(tween(180))
                ) {
                    Box(
                        modifier = Modifier
                            .size(242.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC031A14)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Face Verified",
                                tint = NeonMint,
                                modifier = Modifier.size(84.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "VERIFIED",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp
                                ),
                                color = NeonMint
                            )
                        }
                    }
                }

                if (
                    scanStage == FaceScanStage.CAPTURING ||
                    scanStage == FaceScanStage.VALIDATING_PHOTO ||
                    scanStage == FaceScanStage.UPLOADING ||
                    isSavingStatus
                ) {
                    Box(
                        modifier = Modifier
                            .size(242.dp)
                            .clip(CircleShape)
                            .background(Color(0x77030712)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = NeonBlueGlow,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LivenessStepPill(
                    label = "1. Live Face",
                    active = scanStage == FaceScanStage.CENTER_FACE || scanStage == FaceScanStage.HOLD_STEADY,
                    done = scanStage == FaceScanStage.CAPTURING ||
                        scanStage == FaceScanStage.VALIDATING_PHOTO ||
                        scanStage == FaceScanStage.UPLOADING ||
                        scanStage == FaceScanStage.UPLOAD_FAILED ||
                        scanStage == FaceScanStage.VERIFIED
                )
                LivenessStepPill(
                    label = "2. Secure Upload",
                    active = scanStage == FaceScanStage.UPLOADING,
                    done = scanStage == FaceScanStage.VERIFIED
                )
            }

            if (!statusError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = AlertRose,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("face_verify_error_text")
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!hasCameraPermission) {
                Button(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("face_verify_grant_permission_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonBluePrimary,
                        contentColor = ScannerDeepBg
                    )
                ) {
                    Icon(Icons.Default.CameraFront, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Allow Front Camera", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("face_verify_open_settings_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassBorderLight)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open App Settings", color = TextPrimary)
                }
            } else if (cameraError != null) {
                Button(
                    onClick = {
                        cameraError = null
                        cameraRetryKey++
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("face_verify_retry_camera_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonBluePrimary,
                        contentColor = ScannerDeepBg
                    )
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retry Front Camera", fontWeight = FontWeight.Bold)
                }
            } else if (scanStage == FaceScanStage.UPLOAD_FAILED && pendingUploadBytes != null) {
                Button(
                    onClick = {
                        val bytes = pendingUploadBytes ?: return@Button
                        performUploadAndSave(bytes, verifiedSnapshotPath)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("face_verify_retry_upload_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonBluePrimary,
                        contentColor = ScannerDeepBg
                    )
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Retry Upload", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { resetToScan(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("face_verify_retake_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassBorderLight)
                ) {
                    Text("Retake Selfie", color = TextPrimary)
                }
            } else {
                Button(
                    onClick = { triggerCapture() },
                    enabled = singleFaceReady &&
                        scanStage != FaceScanStage.CAPTURING &&
                        scanStage != FaceScanStage.VALIDATING_PHOTO &&
                        scanStage != FaceScanStage.UPLOADING &&
                        scanStage != FaceScanStage.VERIFIED &&
                        !isSavingStatus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("face_verify_capture_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (singleFaceReady) NeonBluePrimary else GlassSurfaceElevated,
                        contentColor = if (singleFaceReady) ScannerDeepBg else NeonBlueGlow,
                        disabledContainerColor = if (scanStage == FaceScanStage.VERIFIED) NeonMint.copy(alpha = 0.25f) else GlassSurfaceElevated.copy(alpha = 0.65f),
                        disabledContentColor = if (scanStage == FaceScanStage.VERIFIED) NeonMint else TextSecondary
                    )
                ) {
                    when {
                        scanStage == FaceScanStage.CAPTURING ||
                            scanStage == FaceScanStage.VALIDATING_PHOTO ||
                            scanStage == FaceScanStage.UPLOADING ||
                            isSavingStatus -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = NeonBlueGlow
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (scanStage == FaceScanStage.UPLOADING) "Uploading..." else "Checking Face...",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        scanStage == FaceScanStage.VERIFIED -> {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verified — Entering X Flox", fontWeight = FontWeight.Bold)
                        }
                        !singleFaceReady -> {
                            Icon(Icons.Default.CameraFront, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Align 1 Face to Capture", fontWeight = FontWeight.Bold)
                        }
                        else -> {
                            Icon(Icons.Default.CameraFront, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Capture & Verify Now", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Your live selfie is securely uploaded for identity verification.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun LivenessStepPill(
    label: String,
    active: Boolean,
    done: Boolean
) {
    val bgColor = when {
        done -> NeonMint.copy(alpha = 0.18f)
        active -> NeonBluePrimary.copy(alpha = 0.20f)
        else -> Color.White.copy(alpha = 0.06f)
    }
    val borderColor = when {
        done -> NeonMint.copy(alpha = 0.65f)
        active -> NeonBluePrimary.copy(alpha = 0.72f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    val textColor = when {
        done -> NeonMint
        active -> NeonBlueGlow
        else -> TextSecondary
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = if (done) "✓ $label" else label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun CameraFrontScannerPreview(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    cameraRetryKey: Int,
    imageCapture: ImageCapture,
    onFaceAnalysis: (LiveFaceStatus) -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewView = remember(cameraRetryKey) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val analysisExecutor = remember(cameraRetryKey) { Executors.newSingleThreadExecutor() }

    DisposableEffect(lifecycleOwner, cameraRetryKey) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        providerFuture.addListener({
            try {
                val cameraProvider = providerFuture.get()
                if (!cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    onCameraError("A front camera is required for live face verification.")
                    return@addListener
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(320, 240),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { useCase ->
                        useCase.setAnalyzer(analysisExecutor) { imageProxy ->
                            try {
                                val bmp = imageProxyToUprightMirroredBitmap(imageProxy)
                                if (bmp != null) {
                                    val analysisRes = try {
                                        OwnerMlKitFaceDetector.analyzeFrameBlocking(bmp)
                                    } finally {
                                        bmp.recycle()
                                    }
                                    val status = LiveFaceStatus(
                                        faceCount = analysisRes.faceCount,
                                        qualityOk = analysisRes.qualityOk,
                                        averageLuma = analysisRes.averageLuma
                                    )
                                    mainExecutor.execute { onFaceAnalysis(status) }
                                }
                            } finally {
                                imageProxy.close()
                            }
                        }
                    }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    imageCapture,
                    analysis
                )
            } catch (t: Throwable) {
                onCameraError(t.localizedMessage ?: "Unable to start front camera.")
            }
        }, mainExecutor)

        onDispose {
            runCatching {
                if (providerFuture.isDone) {
                    providerFuture.get().unbindAll()
                }
            }
            runCatching { analysisExecutor.shutdown() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

private fun imageProxyToUprightMirroredBitmap(imageProxy: ImageProxy): Bitmap? {
    return runCatching {
        val nv21 = yuv420888ToNv21(imageProxy) ?: return null
        val yuvImage = YuvImage(nv21, ImageFormat.NV21, imageProxy.width, imageProxy.height, null)
        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, imageProxy.width, imageProxy.height), 75, out)
        val bytes = out.toByteArray()
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val matrix = Matrix().apply {
            postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
            postScale(-1f, 1f) // Front camera mirror
        }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (rotated !== raw) raw.recycle()
        rotated
    }.getOrNull()
}

private fun yuv420888ToNv21(image: ImageProxy): ByteArray? {
    val planes = image.planes
    if (planes.size < 3) return null
    val yBuffer = planes[0].buffer
    val uBuffer = planes[1].buffer
    val vBuffer = planes[2].buffer

    val ySize = yBuffer.remaining()
    val width = image.width
    val height = image.height
    val nv21 = ByteArray(width * height + (width * height) / 2)

    val yRowStride = planes[0].rowStride
    val yPixelStride = planes[0].pixelStride
    var pos = 0
    if (yPixelStride == 1 && yRowStride == width && ySize >= width * height) {
        yBuffer.get(nv21, 0, width * height)
        pos = width * height
    } else {
        for (row in 0 until height) {
            val rowStart = row * yRowStride
            for (col in 0 until width) {
                val idx = rowStart + col * yPixelStride
                nv21[pos++] = if (idx in 0 until yBuffer.limit()) yBuffer.get(idx) else 0
            }
        }
    }

    val uvHeight = height / 2
    val uvWidth = width / 2
    val uRowStride = planes[1].rowStride
    val uPixelStride = planes[1].pixelStride
    val vRowStride = planes[2].rowStride
    val vPixelStride = planes[2].pixelStride
    for (row in 0 until uvHeight) {
        val uRowStart = row * uRowStride
        val vRowStart = row * vRowStride
        for (col in 0 until uvWidth) {
            val vIdx = vRowStart + col * vPixelStride
            val uIdx = uRowStart + col * uPixelStride
            if (pos + 1 < nv21.size) {
                nv21[pos++] = if (vIdx in 0 until vBuffer.limit()) vBuffer.get(vIdx) else 128.toByte()
                nv21[pos++] = if (uIdx in 0 until uBuffer.limit()) uBuffer.get(uIdx) else 128.toByte()
            }
        }
    }
    return nv21
}

private fun validateAndCompressCapturedSelfie(file: File): Result<ByteArray> = runCatching {
    if (!file.exists() || file.length() < 4_096L) {
        throw IllegalStateException("Captured selfie was blank. Please retake in good light.")
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        throw IllegalStateException("Could not read captured photo. Please try again.")
    }

    val maxDim = 720
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxDim * 2) {
        sample *= 2
    }
    val decoded = BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample }
    ) ?: throw IllegalStateException("Could not decode selfie photo. Please retry.")

    val rotation = runCatching {
        val exif = ExifInterface(file.absolutePath)
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)

    val scale = minOf(1f, maxDim.toFloat() / maxOf(decoded.width, decoded.height).toFloat())
    val matrix = Matrix().apply {
        postScale(scale, scale)
        if (rotation != 0f) postRotate(rotation)
        postScale(-1f, 1f)
    }
    val upright = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    if (upright !== decoded) decoded.recycle()

    try {
        val faceCheck = OwnerMlKitFaceDetector.analyzeFrameBlocking(upright)
        if (faceCheck.averageLuma < 20f) {
            throw IllegalStateException("Selfie is too dark. Move to better lighting and retake.")
        }
        if (faceCheck.averageLuma > 248f) {
            throw IllegalStateException("Selfie is overexposed or blank. Please retake.")
        }
        if (faceCheck.faceCount == 0) {
            throw IllegalStateException("No human face detected in the selfie. Center your face and retake.")
        }
        if (faceCheck.faceCount > 1) {
            throw IllegalStateException("Multiple faces detected. Only your face should be in the frame.")
        }
        val out = ByteArrayOutputStream()
        upright.compress(Bitmap.CompressFormat.JPEG, 85, out)
        val compressed = out.toByteArray()
        if (compressed.size < 3_000) {
            throw IllegalStateException("Selfie image is too small or blank. Please retake.")
        }
        compressed
    } finally {
        upright.recycle()
    }
}
