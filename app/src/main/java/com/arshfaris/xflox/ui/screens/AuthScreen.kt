package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arshfaris.xflox.R
import com.arshfaris.xflox.data.AuthHelper
import com.arshfaris.xflox.data.AuthLoginOutcome
import com.arshfaris.xflox.data.EmailVerificationPendingException
import com.arshfaris.xflox.data.PasswordResetChallenge
import com.arshfaris.xflox.data.SignUpChallenge
import com.arshfaris.xflox.data.SupabaseAuthService
import com.arshfaris.xflox.data.SupabaseAuthStateEvent
import com.arshfaris.xflox.data.SupabaseSession
import com.arshfaris.xflox.data.SupabaseSessionStore
import com.arshfaris.xflox.security.VaultBiometricHelper
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onGoogleAuthSuccess: () -> Unit,
    onSupabaseAuthSuccess: (SupabaseSession) -> Unit,
    externalRecoverySession: SupabaseSession? = null,
    onRecoveryCompleted: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val supabaseAuth = remember { SupabaseAuthService() }
    val sessionStore = remember(context) { SupabaseSessionStore(context.applicationContext) }

    var isLoading by remember { mutableStateOf(false) }
    var isBiometricScanning by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    // Create Account dialog state (Direct Email Verification Link — NO OTP)
    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var fullNameInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var signUpEmailInput by remember { mutableStateOf("") }
    var signUpPasswordInput by remember { mutableStateOf("") }
    var signUpConfirmPasswordInput by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }
    var isSignUpSubmitting by remember { mutableStateOf(false) }
    var signUpError by remember { mutableStateOf<String?>(null) }

    // Email Verification Link Gate dialog state
    var pendingVerifyEmail by remember { mutableStateOf<String?>(null) }
    var verifyLinkMessage by remember { mutableStateOf<String?>(null) }
    var verifyLinkError by remember { mutableStateOf<String?>(null) }
    var isResendingLink by remember { mutableStateOf(false) }

    // Forgot Password dialog state (Direct Password Reset Link — NO OTP)
    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetLinkSent by remember { mutableStateOf(false) }
    var resetStatus by remember { mutableStateOf<String?>(null) }
    var resetError by remember { mutableStateOf<String?>(null) }
    var isSendingReset by remember { mutableStateOf(false) }

    // Set New Password modal (triggered automatically by PASSWORD_RECOVERY auth state event)
    var recoverySession by remember { mutableStateOf<SupabaseSession?>(externalRecoverySession) }
    var recoveryNewPassword by remember { mutableStateOf("") }
    var recoveryConfirmPassword by remember { mutableStateOf("") }
    var recoveryPasswordVisible by remember { mutableStateOf(false) }
    var recoveryError by remember { mutableStateOf<String?>(null) }
    var isUpdatingPassword by remember { mutableStateOf(false) }

    LaunchedEffect(externalRecoverySession) {
        if (externalRecoverySession != null) {
            recoverySession = externalRecoverySession
            recoveryError = null
        }
    }

    // Listen for Supabase `onAuthStateChange` events (OAuth callback, email verified, PASSWORD_RECOVERY)
    val authStateEvent by SupabaseAuthService.authStateEvents.collectAsStateWithLifecycle()
    LaunchedEffect(authStateEvent) {
        when (val event = authStateEvent) {
            is SupabaseAuthStateEvent.None -> Unit
            is SupabaseAuthStateEvent.PasswordRecovery -> {
                isLoading = false
                showForgotDialog = false
                showCreateAccountDialog = false
                pendingVerifyEmail = null
                recoverySession = event.recoverySession
                recoveryNewPassword = ""
                recoveryConfirmPassword = ""
                recoveryError = null
                errorMessage = null
                SupabaseAuthService.consumeAuthStateEvent()
            }
            is SupabaseAuthStateEvent.EmailVerified -> {
                isLoading = false
                pendingVerifyEmail = null
                showCreateAccountDialog = false
                infoMessage = event.message
                errorMessage = null
                runCatching { sessionStore.saveSession(event.session) }
                runCatching { supabaseAuth.syncUserProfileToSupabase(event.session) }
                SupabaseAuthService.consumeAuthStateEvent()
                onSupabaseAuthSuccess(event.session)
            }
            is SupabaseAuthStateEvent.SignedIn -> {
                isLoading = false
                infoMessage = event.message
                errorMessage = null
                runCatching { sessionStore.saveSession(event.session) }
                runCatching { supabaseAuth.syncUserProfileToSupabase(event.session) }
                SupabaseAuthService.consumeAuthStateEvent()
                onSupabaseAuthSuccess(event.session)
            }
            is SupabaseAuthStateEvent.SignedOut -> {
                isLoading = false
                SupabaseAuthService.consumeAuthStateEvent()
            }
            is SupabaseAuthStateEvent.Error -> {
                isLoading = false
                infoMessage = null
                errorMessage = event.message
                SupabaseAuthService.consumeAuthStateEvent()
            }
        }
    }

    XfloxAuthScreen(
        initialEmail = "",
        logoResId = R.drawable.ic_xflox_crystal_emblem,
        onGoogleSignIn = {
            errorMessage = null
            infoMessage = "Opening Google Sign-In..."
            AuthHelper.launchSupabaseGoogleOAuth(
                context = context,
                onError = { msg ->
                    infoMessage = null
                    errorMessage = msg
                }
            )
        },
        onLoginClick = { emailInput, passwordInput ->
            isLoading = true
            errorMessage = null
            infoMessage = null
            scope.launch {
                supabaseAuth.signInWithPassword(emailInput, passwordInput).fold(
                    onSuccess = { outcome ->
                        isLoading = false
                        when (outcome) {
                            is AuthLoginOutcome.Supabase -> {
                                scope.launch {
                                    runCatching { sessionStore.saveSession(outcome.session) }
                                    runCatching { supabaseAuth.syncUserProfileToSupabase(outcome.session) }
                                }
                                onSupabaseAuthSuccess(outcome.session)
                            }
                            is AuthLoginOutcome.FirebaseVerified -> onGoogleAuthSuccess()
                        }
                    },
                    onFailure = { err ->
                        isLoading = false
                        if (err is EmailVerificationPendingException) {
                            pendingVerifyEmail = err.email
                            verifyLinkMessage = err.message
                            verifyLinkError = null
                        } else {
                            errorMessage = err.localizedMessage ?: "Login failed. Please try again."
                        }
                    }
                )
            }
        },
        onCreateAccountClick = {
            errorMessage = null
            infoMessage = null
            signUpError = null
            signUpConfirmPasswordInput = ""
            showCreateAccountDialog = true
        },
        onForgotPasswordClick = {
            errorMessage = null
            infoMessage = null
            resetLinkSent = false
            resetStatus = null
            resetError = null
            showForgotDialog = true
        },
        onBiometricClick = {
            val activity = context as? FragmentActivity
            if (activity == null) {
                errorMessage = "Biometric prompt requires a supported Android screen."
            } else if (!VaultBiometricHelper.canAuthenticateOwner(context)) {
                errorMessage = "No Face, Fingerprint, or Screen Lock enrolled on this device."
            } else {
                isBiometricScanning = true
                errorMessage = null
                infoMessage = null
                VaultBiometricHelper.authenticateOwner(
                    activity = activity,
                    title = "X Flox Biometric Sign-In",
                    subtitle = "Verify your identity to access your account",
                    onAuthenticated = {
                        isBiometricScanning = false
                        scope.launch {
                            val savedSession = sessionStore.loadSession()
                            if (savedSession != null) {
                                onSupabaseAuthSuccess(savedSession)
                            } else {
                                errorMessage = "Biometric verified. Sign in once with Google or Email first to link your account."
                            }
                        }
                    },
                    onFailureOrError = { msg ->
                        isBiometricScanning = false
                        errorMessage = msg
                    }
                )
            }
        },
        isLoading = isLoading,
        isBiometricScanning = isBiometricScanning,
        errorMessage = errorMessage,
        infoMessage = infoMessage
    )

    // Create Account Modal Dialog (Direct Email Verification Link — NO OTP)
    if (showCreateAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSignUpSubmitting) showCreateAccountDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Create X Flox Account", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Use a real email (@gmail.com, @yahoo.com, @outlook.com, @hotmail.com, @icloud.com). We'll send a direct activation link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = fullNameInput,
                        onValueChange = { fullNameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("full_name_input")
                    )
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it.replace(" ", "").lowercase() },
                        label = { Text("@username") },
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )
                    OutlinedTextField(
                        value = signUpEmailInput,
                        onValueChange = { signUpEmailInput = it },
                        label = { Text("Email Address") },
                        placeholder = {
                            Text("name@gmail.com", color = TextSecondary.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_email_input")
                    )
                    OutlinedTextField(
                        value = signUpPasswordInput,
                        onValueChange = { signUpPasswordInput = it },
                        label = { Text("Password (min 6 chars)") },
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        visualTransformation = if (signUpPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { signUpPasswordVisible = !signUpPasswordVisible },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (signUpPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = TextSecondary
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_password_input")
                    )
                    OutlinedTextField(
                        value = signUpConfirmPasswordInput,
                        onValueChange = { signUpConfirmPasswordInput = it },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        visualTransformation = if (signUpPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("signup_confirm_password_input")
                    )
                    if (!signUpError.isNullOrBlank()) {
                        Text(
                            text = signUpError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSignUpSubmitting,
                    modifier = Modifier.testTag("signup_submit_button"),
                    onClick = {
                        if (signUpPasswordInput != signUpConfirmPasswordInput) {
                            signUpError = "Passwords do not match. Please re-enter carefully."
                            return@TextButton
                        }
                        isSignUpSubmitting = true
                        signUpError = null
                        scope.launch {
                            supabaseAuth.signUpWithEmail(
                                fullName = fullNameInput,
                                username = usernameInput,
                                email = signUpEmailInput,
                                password = signUpPasswordInput
                            ).fold(
                                onSuccess = { challenge ->
                                    isSignUpSubmitting = false
                                    showCreateAccountDialog = false
                                    when (challenge) {
                                        is SignUpChallenge.EmailVerificationLinkSent -> {
                                            pendingVerifyEmail = challenge.email
                                            verifyLinkMessage = challenge.message
                                            verifyLinkError = null
                                        }
                                        is SignUpChallenge.SupabaseSignedIn -> {
                                            // Enforce link verification gate before allowing login
                                            pendingVerifyEmail = challenge.email
                                            verifyLinkMessage = SupabaseAuthService.SIGN_UP_LINK_SENT_MESSAGE
                                            verifyLinkError = null
                                        }
                                        is SignUpChallenge.SupabaseOtp,
                                        is SignUpChallenge.FirebaseEmailLink -> {
                                            pendingVerifyEmail = challenge.email
                                            verifyLinkMessage = SupabaseAuthService.SIGN_UP_LINK_SENT_MESSAGE
                                            verifyLinkError = null
                                        }
                                    }
                                },
                                onFailure = { err ->
                                    isSignUpSubmitting = false
                                    signUpError = err.localizedMessage ?: "Sign up failed. Please try again."
                                }
                            )
                        }
                    }
                ) {
                    if (isSignUpSubmitting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sending...", color = NeonMint)
                        }
                    } else {
                        Text("Create Account", color = NeonMint)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSignUpSubmitting,
                    onClick = { showCreateAccountDialog = false },
                    modifier = Modifier.testTag("tab_login")
                ) {
                    Text("Back to Login", color = TextSecondary)
                }
            }
        )
    }

    // Direct Email Verification Link Gate Dialog (NO OTP)
    val verifyEmailTarget = pendingVerifyEmail
    if (verifyEmailTarget != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isResendingLink) {
                    pendingVerifyEmail = null
                    verifyLinkError = null
                }
            },
            containerColor = GlassSurfaceElevated,
            title = { Text("Verify Your Email", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = verifyLinkMessage ?: SupabaseAuthService.SIGN_UP_LINK_SENT_MESSAGE,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan
                    )
                    Text(
                        text = "Sent to: $verifyEmailTarget",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (!verifyLinkError.isNullOrBlank()) {
                        Text(
                            text = verifyLinkError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isResendingLink,
                    modifier = Modifier.testTag("resend_verification_link_button"),
                    onClick = {
                        isResendingLink = true
                        verifyLinkError = null
                        scope.launch {
                            supabaseAuth.resendSupabaseVerificationEmail(verifyEmailTarget).fold(
                                onSuccess = { msg ->
                                    isResendingLink = false
                                    verifyLinkMessage = msg
                                },
                                onFailure = { err ->
                                    isResendingLink = false
                                    verifyLinkError = err.localizedMessage ?: "Failed to resend verification link."
                                }
                            )
                        }
                    }
                ) {
                    if (isResendingLink) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonCyan
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sending...", color = NeonCyan)
                        }
                    } else {
                        Text("Resend Link", color = NeonCyan)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isResendingLink,
                    onClick = {
                        pendingVerifyEmail = null
                        verifyLinkError = null
                    }
                ) {
                    Text("Back to Login", color = NeonMint)
                }
            }
        )
    }

    // Forgot Password Dialog (Direct Password Reset Link — NO OTP)
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSendingReset) showForgotDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Reset Password", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your registered email address. We'll send a direct link to set a new password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text("Registered Email") },
                        placeholder = {
                            Text("name@gmail.com", color = TextSecondary.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        enabled = !isSendingReset && !resetLinkSent,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_email_input")
                    )

                    if (!resetStatus.isNullOrBlank()) {
                        Text(
                            text = resetStatus.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan
                        )
                    }
                    if (!resetError.isNullOrBlank()) {
                        Text(
                            text = resetError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSendingReset,
                    modifier = Modifier.testTag("send_reset_link_button"),
                    onClick = {
                        if (resetLinkSent) {
                            showForgotDialog = false
                            return@TextButton
                        }
                        isSendingReset = true
                        resetError = null
                        resetStatus = null
                        scope.launch {
                            supabaseAuth.sendPasswordReset(resetEmail).fold(
                                onSuccess = { challenge ->
                                    isSendingReset = false
                                    resetLinkSent = true
                                    resetStatus = when (challenge) {
                                        is PasswordResetChallenge.ResetLinkSent -> challenge.message
                                        else -> SupabaseAuthService.PASSWORD_RESET_LINK_SENT_MESSAGE
                                    }
                                },
                                onFailure = { err ->
                                    isSendingReset = false
                                    resetError = err.localizedMessage ?: "Enter a valid registered email."
                                }
                            )
                        }
                    }
                ) {
                    if (isSendingReset) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sending...", color = NeonMint)
                        }
                    } else {
                        Text(if (resetLinkSent) "Done" else "Send Reset Link", color = NeonMint)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSendingReset,
                    onClick = { showForgotDialog = false }
                ) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    // Set New Password Screen (Auto-opened on Supabase PASSWORD_RECOVERY event)
    val activeRecovery = recoverySession
    if (activeRecovery != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isUpdatingPassword) {
                    recoverySession = null
                    onRecoveryCompleted()
                }
            },
            containerColor = GlassSurfaceElevated,
            title = { Text("Set New Password", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (activeRecovery.email.isNotBlank()) {
                            "Choose a new password for ${activeRecovery.email}."
                        } else {
                            "Enter and confirm your new password below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = recoveryNewPassword,
                        onValueChange = { recoveryNewPassword = it },
                        label = { Text("New Password") },
                        singleLine = true,
                        enabled = !isUpdatingPassword,
                        visualTransformation = if (recoveryPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { recoveryPasswordVisible = !recoveryPasswordVisible },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (recoveryPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password visibility",
                                    tint = TextSecondary
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recovery_new_password_input")
                    )
                    OutlinedTextField(
                        value = recoveryConfirmPassword,
                        onValueChange = { recoveryConfirmPassword = it },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        enabled = !isUpdatingPassword,
                        visualTransformation = if (recoveryPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recovery_confirm_password_input")
                    )
                    if (!recoveryError.isNullOrBlank()) {
                        Text(
                            text = recoveryError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isUpdatingPassword,
                    modifier = Modifier.testTag("recovery_update_password_button"),
                    onClick = {
                        when {
                            recoveryNewPassword.length < 6 -> {
                                recoveryError = "New password must be at least 6 characters."
                                return@TextButton
                            }
                            recoveryNewPassword != recoveryConfirmPassword -> {
                                recoveryError = "Passwords do not match."
                                return@TextButton
                            }
                        }
                        isUpdatingPassword = true
                        recoveryError = null
                        scope.launch {
                            supabaseAuth.updatePassword(activeRecovery, recoveryNewPassword).fold(
                                onSuccess = { updatedSession ->
                                    isUpdatingPassword = false
                                    recoverySession = null
                                    infoMessage = "Password updated successfully!"
                                    runCatching { sessionStore.saveSession(updatedSession) }
                                    runCatching { supabaseAuth.syncUserProfileToSupabase(updatedSession) }
                                    onRecoveryCompleted()
                                    onSupabaseAuthSuccess(updatedSession)
                                },
                                onFailure = { err ->
                                    isUpdatingPassword = false
                                    recoveryError = err.localizedMessage ?: "Failed to update password."
                                }
                            )
                        }
                    }
                ) {
                    if (isUpdatingPassword) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Updating...", color = NeonMint)
                        }
                    } else {
                        Text("Update Password", color = NeonMint)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isUpdatingPassword,
                    onClick = {
                        recoverySession = null
                        onRecoveryCompleted()
                    }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun XfloxAuthScreen(
    initialEmail: String = "",
    logoResId: Int? = R.drawable.ic_xflox_crystal_emblem,
    onGoogleSignIn: () -> Unit,
    onLoginClick: (email: String, password: String) -> Unit,
    onCreateAccountClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onBiometricClick: () -> Unit = {},
    isLoading: Boolean = false,
    isBiometricScanning: Boolean = false,
    errorMessage: String? = null,
    infoMessage: String? = null
) {
    SapphireCrystalAuthView(
        initialEmail = initialEmail,
        onGoogleSignIn = onGoogleSignIn,
        onLoginClick = onLoginClick,
        onBiometricClick = onBiometricClick,
        onCreateAccountClick = onCreateAccountClick,
        onForgotPasswordClick = onForgotPasswordClick,
        isLoading = isLoading,
        isBiometricScanning = isBiometricScanning,
        errorMessage = errorMessage,
        infoMessage = infoMessage
    )
}

@Composable
internal fun GoogleMulticolorGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.21f
        val inset = strokeW / 2f
        val arcSize = Size(size.width - strokeW, size.height - strokeW)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -140f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.4f, size.height * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun authDialogFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = GlassBorderLight,
    focusedContainerColor = GlassSurface.copy(alpha = 0.72f),
    unfocusedContainerColor = GlassSurface.copy(alpha = 0.52f),
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
