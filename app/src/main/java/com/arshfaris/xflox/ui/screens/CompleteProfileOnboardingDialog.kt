package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arshfaris.xflox.data.AuthSession
import com.arshfaris.xflox.data.CustomBackendApiClient
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.suggestUsernameVariants
import com.arshfaris.xflox.ui.components.UserAvatar
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.NeonOrange
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import com.arshfaris.xflox.ui.theme.XfloxPrimaryButtonGradient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Profile Setup onboarding dialog shown after Google Sign-In or Email OTP
 * when a user does not yet have a chosen `@username` on the custom server.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompleteProfileOnboardingDialog(
    session: AuthSession,
    onCompleted: (AuthSession) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val apiClient = remember(session.accessToken) {
        CustomBackendApiClient { session.accessToken }
    }

    var displayName by remember(session.userId) {
        mutableStateOf(
            session.displayName.trim().takeUnless { it.contains("@") && it.contains(".") }.orEmpty()
                .ifBlank { "X Flox User" }
        )
    }
    var username by remember(session.userId) {
        val existing = session.username.trim().removePrefix("@")
        val seed = session.displayName.ifBlank { "user_${session.userId.take(4)}" }
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(16)
            .ifBlank { "xflox_user" }
        mutableStateOf(
            existing.ifBlank {
                "${seed}_${session.userId.takeLast(3).lowercase().filter { it.isLetterOrDigit() }.ifBlank { "01" }}"
            }
        )
    }
    var checkState by remember { mutableStateOf("idle") }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    val impersonationError = remember(displayName, username, session.email) {
        UserIdentityPolicy.validatePublicNameOrUsername(
            displayName = displayName,
            rawUsername = username,
            email = session.email
        )
    }

    LaunchedEffect(username) {
        val cleaned = username.trim().removePrefix("@").lowercase()
        if (cleaned.isEmpty()) {
            checkState = "idle"
            suggestions = emptyList()
            return@LaunchedEffect
        }
        if (!Regex("^[a-z0-9_]{3,24}$").matches(cleaned)) {
            checkState = "invalid"
            suggestions = suggestUsernameVariants(cleaned)
            return@LaunchedEffect
        }
        if (UserIdentityPolicy.isReservedImpersonationName(cleaned, session.email)) {
            checkState = "invalid"
            suggestions = emptyList()
            return@LaunchedEffect
        }
        checkState = "checking"
        delay(320L)
        apiClient.fetchUser(cleaned).fold(
            onSuccess = { existing ->
                if (existing.uid.isBlank() || existing.uid == session.userId) {
                    checkState = "available"
                    suggestions = emptyList()
                } else {
                    checkState = "taken"
                    suggestions = suggestUsernameVariants(cleaned)
                }
            },
            onFailure = {
                checkState = "available"
                suggestions = emptyList()
            }
        )
    }

    val cleanHandle = username.trim().removePrefix("@").lowercase()
    val canContinue = !isSaving &&
        displayName.trim().isNotBlank() &&
        cleanHandle.length >= 3 &&
        impersonationError == null &&
        checkState != "taken" &&
        checkState != "invalid" &&
        checkState != "checking"

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF5080D1B),
            border = BorderStroke(
                width = 1.3.dp,
                brush = Brush.linearGradient(listOf(NeonCyan, NeonMagenta))
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatar(
                        photoUrl = session.avatarUrl,
                        displayName = displayName.ifBlank { "X Flox User" },
                        size = 58.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Complete Your Profile",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Pick your unique @username before entering X Flox",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = displayName,
                    onValueChange = {
                        displayName = it
                        saveError = null
                    },
                    label = { Text("Display Name") },
                    singleLine = true,
                    enabled = !isSaving,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedContainerColor = GlassSurface.copy(alpha = 0.72f),
                        unfocusedContainerColor = GlassSurface.copy(alpha = 0.52f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_display_name_input")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { raw ->
                        username = raw
                            .removePrefix("@")
                            .replace(" ", "")
                            .lowercase()
                            .filter { it.isLetterOrDigit() || it == '_' }
                            .take(24)
                        saveError = null
                    },
                    label = { Text("Choose @username") },
                    prefix = {
                        Text(
                            text = "@",
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    supportingText = {
                        when {
                            impersonationError != null -> Text(
                                text = impersonationError,
                                color = NeonDanger,
                                style = MaterialTheme.typography.labelSmall
                            )
                            checkState == "checking" -> Text(
                                text = "Checking @$username...",
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelSmall
                            )
                            checkState == "available" -> Text(
                                text = "Available — @$username is yours!",
                                color = NeonMint,
                                style = MaterialTheme.typography.labelSmall
                            )
                            checkState == "taken" -> Text(
                                text = "Already taken — pick another or try a suggestion below",
                                color = NeonDanger,
                                style = MaterialTheme.typography.labelSmall
                            )
                            checkState == "invalid" -> Text(
                                text = "Use 3–24 letters, numbers, or underscores only.",
                                color = NeonOrange,
                                style = MaterialTheme.typography.labelSmall
                            )
                            else -> Text(
                                text = "Letters, numbers, and underscores only",
                                color = TextSecondary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    trailingIcon = {
                        when (checkState) {
                            "checking" -> CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonCyan
                            )
                            "available" -> Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Username available",
                                tint = NeonMint,
                                modifier = Modifier.size(18.dp)
                            )
                            "taken" -> Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Username taken",
                                tint = NeonDanger,
                                modifier = Modifier.size(18.dp)
                            )
                            else -> Unit
                        }
                    },
                    isError = checkState == "taken" || impersonationError != null,
                    singleLine = true,
                    enabled = !isSaving,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedContainerColor = GlassSurface.copy(alpha = 0.72f),
                        unfocusedContainerColor = GlassSurface.copy(alpha = 0.52f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_username_input")
                )

                if (suggestions.isNotEmpty() && (checkState == "taken" || checkState == "invalid")) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        suggestions.take(4).forEach { suggestion ->
                            AssistChip(
                                onClick = { username = suggestion.removePrefix("@") },
                                label = {
                                    Text(
                                        text = "@${suggestion.removePrefix("@")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(containerColor = GlassSurface),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                if (!saveError.isNullOrBlank()) {
                    Text(
                        text = saveError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonDanger
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onCancel != null) {
                        TextButton(
                            enabled = !isSaving,
                            onClick = onCancel,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Sign Out", color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Button(
                        enabled = canContinue,
                        onClick = {
                            isSaving = true
                            saveError = null
                            scope.launch {
                                apiClient.updateMyProfile(
                                    fullName = displayName.trim(),
                                    username = cleanHandle,
                                    bio = "",
                                    avatarUrl = session.avatarUrl.takeIf { it.isNotBlank() }
                                ).fold(
                                    onSuccess = { updated ->
                                        isSaving = false
                                        onCompleted(
                                            session.copy(
                                                displayName = updated.displayName.ifBlank { displayName.trim() },
                                                username = updated.handle.removePrefix("@").ifBlank { cleanHandle },
                                                avatarUrl = updated.photoUrl.ifBlank { session.avatarUrl }
                                            )
                                        )
                                    },
                                    onFailure = { err ->
                                        isSaving = false
                                        saveError = err.localizedMessage ?: "Could not save profile."
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_complete_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    brush = XfloxPrimaryButtonGradient,
                                    shape = RoundedCornerShape(14.dp),
                                    alpha = if (canContinue) 1f else 0.4f
                                )
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Text("Saving...", color = Color.White, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Continue to X Flox", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
