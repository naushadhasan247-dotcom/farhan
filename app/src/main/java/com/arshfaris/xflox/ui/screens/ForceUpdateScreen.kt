package com.arshfaris.xflox.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arshfaris.xflox.R
import com.arshfaris.xflox.model.AppUpdateConfig
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import com.arshfaris.xflox.update.ApkDownloadState
import com.arshfaris.xflox.update.AutoUpdateManager
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private const val UPDATE_TAG = "XfloxForceUpdate"

object InAppUpdateManagerHelper {

    fun checkAndTriggerImmediatePlayUpdate(
        context: Context,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        onPlayUpdateStatus: (hasPlayUpdate: Boolean, info: AppUpdateInfo?) -> Unit = { _, _ -> }
    ) {
        try {
            val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)
            appUpdateManager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    val available = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                    val inProgress = appUpdateInfo.updateAvailability() ==
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

                    if (inProgress || available) {
                        onPlayUpdateStatus(true, appUpdateInfo)
                        try {
                            appUpdateManager.startUpdateFlowForResult(
                                appUpdateInfo,
                                launcher,
                                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                            )
                        } catch (e: Exception) {
                            Log.w(UPDATE_TAG, "Play immediate flow notice: ${e.message}")
                        }
                    } else {
                        onPlayUpdateStatus(false, appUpdateInfo)
                    }
                }
                .addOnFailureListener { err ->
                    Log.d(UPDATE_TAG, "Play update check skipped: ${err.message}")
                    onPlayUpdateStatus(false, null)
                }
        } catch (e: Throwable) {
            Log.d(UPDATE_TAG, "Play update manager unavailable: ${e.message}")
            onPlayUpdateStatus(false, null)
        }
    }

    fun openExternalOrPlayUpdate(context: Context, updateUrl: String) {
        val packageName = context.packageName
        val candidateUrls = buildList {
            val custom = updateUrl.trim()
            if (custom.startsWith("https://", ignoreCase = true) ||
                custom.startsWith("http://", ignoreCase = true) ||
                custom.startsWith("market://", ignoreCase = true)
            ) {
                add(custom)
            }
            add("market://details?id=$packageName")
            add("https://play.google.com/store/apps/details?id=$packageName")
        }
        for (url in candidateUrls) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    if (!url.startsWith("market://", ignoreCase = true)) {
                        addCategory(Intent.CATEGORY_BROWSABLE)
                    }
                    if (context !is Activity) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
            }
        }
    }
}

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

/**
 * Ultra-clean Force Update Screen:
 * Displays strictly the Xflox app icon, "New Update Available",
 * "New Version: v1.0.x", live download progress bar, and a single "Update Now" button.
 * Zero release notes boxes, zero repository names, and zero raw URLs.
 */
@Composable
fun ForceUpdateGateScreen(
    config: AppUpdateConfig,
    isCheckingPlayUpdate: Boolean,
    isAdminUser: Boolean = false,
    onCheckPlayAndInstall: () -> Unit,
    onRecheckRemoteConfig: () -> Unit,
    onOpenAdminPanel: (() -> Unit)? = null,
    onDismissLater: (() -> Unit)? = null,
    renderBackdrop: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var pendingApkFile by remember { mutableStateOf<File?>(null) }
    var awaitingPermissionReturn by remember { mutableStateOf(false) }

    val resolvedUrl = config.resolvedDownloadUrl
    val isDirectApk = remember(resolvedUrl) { AutoUpdateManager.isDirectApkUrl(resolvedUrl) }
    val cleanVersion = remember(config.latestVersionName) {
        config.latestVersionName.trim().removePrefix("v").removePrefix("V")
    }

    // Block back navigation completely while an update is mandatory
    BackHandler(enabled = config.forceUpdate) { }

    // Resume straight into Package Installer once user grants "Install unknown apps"
    DisposableEffect(lifecycleOwner, pendingApkFile, awaitingPermissionReturn) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && awaitingPermissionReturn) {
                val apk = pendingApkFile
                if (apk != null && apk.exists() && AutoUpdateManager.canInstallPackages(context)) {
                    awaitingPermissionReturn = false
                    downloadState = ApkDownloadState.ReadyToInstall(apk)
                    AutoUpdateManager.launchApkInstaller(context, apk)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(Unit) {
        onDispose { downloadJob?.cancel() }
    }

    fun startUpdateNow() {
        val readyFile = when (val s = downloadState) {
            is ApkDownloadState.ReadyToInstall -> s.apkFile
            is ApkDownloadState.NeedsInstallPermission -> s.apkFile
            else -> pendingApkFile?.takeIf { it.exists() }
        }
        if (readyFile != null && readyFile.exists()) {
            if (!AutoUpdateManager.canInstallPackages(context)) {
                awaitingPermissionReturn = true
                downloadState = ApkDownloadState.NeedsInstallPermission(readyFile)
                AutoUpdateManager.openInstallUnknownAppsSettings(context)
            } else {
                AutoUpdateManager.launchApkInstaller(context, readyFile)
            }
            return
        }

        if (isDirectApk) {
            downloadJob?.cancel()
            downloadJob = scope.launch {
                AutoUpdateManager.downloadApkWithProgress(
                    context = context,
                    downloadUrl = resolvedUrl,
                    versionName = cleanVersion
                ).collect { state ->
                    downloadState = state
                    when (state) {
                        is ApkDownloadState.NeedsInstallPermission -> {
                            pendingApkFile = state.apkFile
                            awaitingPermissionReturn = true
                            AutoUpdateManager.openInstallUnknownAppsSettings(context)
                        }
                        is ApkDownloadState.ReadyToInstall -> {
                            pendingApkFile = state.apkFile
                            AutoUpdateManager.launchApkInstaller(context, state.apkFile)
                        }
                        else -> Unit
                    }
                }
            }
        } else if (resolvedUrl.isNotBlank()) {
            InAppUpdateManagerHelper.openExternalOrPlayUpdate(context, resolvedUrl)
        } else {
            onCheckPlayAndInstall()
        }
    }

    val dialogContent: @Composable () -> Unit = {
        Dialog(
            onDismissRequest = {
                if (!config.forceUpdate) {
                    onDismissLater?.invoke()
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !config.forceUpdate,
                dismissOnClickOutside = !config.forceUpdate,
                usePlatformDefaultWidth = false
            )
        ) {
            BackHandler(enabled = config.forceUpdate) { }

            val borderBrush = remember {
                Brush.linearGradient(
                    colors = listOf(NeonCyan, Color(0xFFA855F7), NeonMagenta, NeonCyan)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f))
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .testTag("force_update_gate_card"),
                    cornerRadius = 28.dp,
                    borderBrush = borderBrush
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF0A0F1F).copy(alpha = 0.96f),
                                        Color(0xFF070B14).copy(alpha = 0.98f)
                                    )
                                )
                            )
                            .padding(horizontal = 28.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Xflox app icon
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .shadow(
                                    elevation = 18.dp,
                                    shape = RoundedCornerShape(22.dp),
                                    ambientColor = NeonCyan,
                                    spotColor = NeonMagenta
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF0D1426)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.mipmap.ic_launcher),
                                contentDescription = "Xflox",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Exact minimal title & version label
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "New Update Available",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.2.sp
                                ),
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("force_update_title")
                            )
                            Text(
                                text = "New Version: v$cleanVersion",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = NeonCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("force_update_version")
                            )
                        }

                        // Download progress bar
                        val activeDownload = downloadState
                        AnimatedVisibility(visible = activeDownload is ApkDownloadState.Downloading) {
                            if (activeDownload is ApkDownloadState.Downloading) {
                                val pct = if (activeDownload.totalBytes > 0L) {
                                    (activeDownload.progress * 100f).toInt().coerceIn(0, 100)
                                } else {
                                    null
                                }
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (activeDownload.totalBytes > 0L) {
                                        LinearProgressIndicator(
                                            progress = { activeDownload.progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .testTag("force_update_progress_bar"),
                                            color = NeonCyan,
                                            trackColor = Color.White.copy(alpha = 0.14f)
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .testTag("force_update_progress_bar"),
                                            color = NeonCyan,
                                            trackColor = Color.White.copy(alpha = 0.14f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = pct?.let { "$it%" } ?: "",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = NeonCyan
                                        )
                                        Text(
                                            text = if (activeDownload.totalBytes > 0L) {
                                                "${formatMegabytes(activeDownload.downloadedBytes)} / ${formatMegabytes(activeDownload.totalBytes)}"
                                            } else {
                                                formatMegabytes(activeDownload.downloadedBytes)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        if (activeDownload is ApkDownloadState.Error) {
                            Text(
                                text = activeDownload.message,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonMagenta,
                                textAlign = TextAlign.Center
                            )
                        }

                        val isDownloading = downloadState is ApkDownloadState.Downloading

                        // Single primary CTA button
                        Button(
                            enabled = !isCheckingPlayUpdate && !isDownloading,
                            onClick = { startUpdateNow() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("force_update_now_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .background(XfloxPrimaryButtonGradient, RoundedCornerShape(16.dp)),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isCheckingPlayUpdate || isDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = when (downloadState) {
                                            is ApkDownloadState.ReadyToInstall,
                                            is ApkDownloadState.NeedsInstallPermission -> Icons.Rounded.InstallMobile
                                            else -> Icons.Rounded.Download
                                        },
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Update Now",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (renderBackdrop) {
        CosmicBackdrop {
            dialogContent()
        }
    } else {
        dialogContent()
    }
}
