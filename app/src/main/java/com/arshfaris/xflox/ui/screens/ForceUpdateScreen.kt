package com.arshfaris.xflox.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.arshfaris.xflox.model.AppUpdateConfig
import com.arshfaris.xflox.ui.components.CosmicBackdrop
import com.arshfaris.xflox.ui.components.GlassCard
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.TextPrimary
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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.78f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 340.dp)
                        .testTag("force_update_gate_card"),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0D1220))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "New Version Available",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("force_update_title")
                        )

                        when (val s = downloadState) {
                            is ApkDownloadState.Downloading -> {
                                val pct = (s.progress * 100f).toInt().coerceIn(0, 100)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LinearProgressIndicator(
                                        progress = { s.progress.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = NeonCyan,
                                        trackColor = Color.White.copy(alpha = 0.14f)
                                    )
                                    Text(
                                        text = if (s.totalBytes > 0L) {
                                            "Downloading $pct% (${formatMegabytes(s.downloadedBytes)} / ${formatMegabytes(s.totalBytes)})"
                                        } else {
                                            "Downloading $pct%"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                            }
                            is ApkDownloadState.ReadyToInstall -> {
                                Text(
                                    text = "Ready to install",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                            is ApkDownloadState.NeedsInstallPermission -> {
                                Text(
                                    text = "Allow install permission to finish",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonMagenta,
                                    textAlign = TextAlign.Center
                                )
                            }
                            is ApkDownloadState.Error -> {
                                Text(
                                    text = "Update download failed. Tap Update to retry.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonMagenta,
                                    textAlign = TextAlign.Center
                                )
                            }
                            ApkDownloadState.Idle -> Unit
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { startUpdateNow() },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("update_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                            ) {
                                Text("Update", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val readyFile = pendingApkFile?.takeIf { it.exists() }
                                    if (readyFile != null) {
                                        AutoUpdateManager.launchApkInstaller(context, readyFile)
                                    } else {
                                        startUpdateNow()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("install_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta)
                            ) {
                                Text("Install", color = Color.White, fontWeight = FontWeight.Bold)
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
