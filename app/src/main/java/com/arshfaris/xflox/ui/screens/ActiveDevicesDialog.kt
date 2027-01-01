package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arshfaris.xflox.data.ActiveDeviceSession
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.viewmodel.XfloxViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Settings -> Security -> Active Devices dialog.
 * Shows all devices currently signed into the user's account via the X Flox server, highlights
 * the current device with an "Active Now" pill, and supports remote single/bulk logout.
 */
@Composable
fun ActiveDevicesDialog(
    viewModel: XfloxViewModel,
    onDismiss: () -> Unit
) {
    val activeDevices by viewModel.activeDevices.collectAsStateWithLifecycle()
    val currentDeviceId = viewModel.currentDeviceId
    val currentInfo = viewModel.currentDeviceInfo

    LaunchedEffect(Unit) {
        viewModel.refreshActiveDevices()
    }

    val displayDevices = remember(activeDevices, currentDeviceId, currentInfo) {
        val currentSession = activeDevices.firstOrNull { it.id == currentDeviceId || it.isCurrent }
            ?: ActiveDeviceSession(
                id = currentDeviceId,
                deviceName = currentInfo?.deviceName?.takeIf { it.isNotBlank() }
                    ?: "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}".trim().ifBlank { "Android Device" },
                deviceModel = android.os.Build.MODEL.orEmpty(),
                lastActiveAt = System.currentTimeMillis(),
                isCurrent = true
            )
        val others = activeDevices.filter { it.id != currentDeviceId && !it.isCurrent }
            .sortedByDescending { it.lastActiveAt }
        listOf(currentSession) + others
    }
    val hasOtherDevices = displayDevices.any { it.id != currentDeviceId && !it.isCurrent }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF5080D1B),
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.8f), NeonMagenta.copy(alpha = 0.7f)))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Devices",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Manage phones signed into your Xflox account",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.refreshActiveDevices() },
                            modifier = Modifier.testTag("active_devices_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh active devices",
                                tint = NeonCyan
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("active_devices_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close active devices",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayDevices, key = { it.id }) { device ->
                        val isCurrent = device.id == currentDeviceId || device.isCurrent
                        val formattedDate = remember(device.lastActiveAt) {
                            if (device.lastActiveAt <= 0L) "Just now"
                            else SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
                                .format(Date(device.lastActiveAt))
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isCurrent) Color(0xFF0E1D2A) else Color(0xFF101524),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isCurrent) NeonMint.copy(alpha = 0.65f) else GlassBorderLight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(if (isCurrent) "current_device_row" else "other_device_row_${device.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) NeonMint.copy(alpha = 0.16f)
                                            else NeonCyan.copy(alpha = 0.12f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isCurrent) NeonMint.copy(alpha = 0.6f) else NeonCyan.copy(alpha = 0.4f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhoneAndroid,
                                        contentDescription = "Device",
                                        tint = if (isCurrent) NeonMint else NeonCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = device.deviceName.ifBlank { device.deviceModel }.ifBlank { "Android Device" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formattedDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isCurrent) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFF16A34A).copy(alpha = 0.22f),
                                            border = BorderStroke(0.9.dp, Color(0xFF22C55E)),
                                            modifier = Modifier.testTag("active_now_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF22C55E))
                                                )
                                                Text(
                                                    text = "Active Now",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color(0xFF4ADE80)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (!isCurrent) {
                                    OutlinedButton(
                                        onClick = { viewModel.logoutRemoteDevice(device.id) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, NeonDanger.copy(alpha = 0.65f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("logout_device_${device.id}")
                                    ) {
                                        Text(
                                            text = "Log Out",
                                            color = NeonDanger,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (hasOtherDevices) {
                    Button(
                        onClick = { viewModel.logoutAllOtherDevices() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonDanger.copy(alpha = 0.18f),
                            contentColor = NeonDanger
                        ),
                        border = BorderStroke(1.dp, NeonDanger.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("logout_all_other_devices_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = NeonDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log Out From All Other Devices",
                            color = NeonDanger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
