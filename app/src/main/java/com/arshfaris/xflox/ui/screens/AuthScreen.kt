package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import com.arshfaris.xflox.R
import com.arshfaris.xflox.data.AuthHelper
import com.arshfaris.xflox.data.AuthLoginOutcome
import com.arshfaris.xflox.data.EmailVerificationPendingException
import com.arshfaris.xflox.data.PasswordResetChallenge
import com.arshfaris.xflox.data.SignUpChallenge
import com.arshfaris.xflox.data.SupabaseAuthService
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
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onGoogleAuthSuccess: () -> Unit,
    onSupabaseAuthSuccess: (SupabaseSession) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Throwable) {
            null
        }
    }
    val supabaseAuth = remember { SupabaseAuthService() }
    val sessionStore = remember(context) { SupabaseSessionStore(context.applicationContext) }

    var isLoading by remember { mutableStateOf(false) }
    var isBiometricScanning by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var fullNameInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var signUpEmailInput by remember { mutableStateOf("") }
    var signUpPasswordInput by remember { mutableStateOf("") }
    var signUpError by remember { mutableStateOf<String?>(null) }

    var pendingOtpEmail by remember { mutableStateOf<String?>(null) }
    var otpCode by remember { mutableStateOf("") }

    var pendingEmailLinkEmail by remember { mutableStateOf<String?>(null) }
    var emailLinkStatus by remember { mutableStateOf<String?>(null) }

    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmail by remember { mutableStateOf("") }
    var resetOtpSent by remember { mutableStateOf(false) }
    var resetOtpCode by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var resetStatus by remember { mutableStateOf<String?>(null) }
    var resetLinkOnlySent by remember { mutableStateOf(false) }

    XfloxAuthScreen(
        initialEmail = "",
        logoResId = R.drawable.ic_xflox_crystal_emblem,
        onGoogleSignIn = {
            val cm = credentialManager
            if (cm == null) {
                errorMessage = "Google Sign-In is unavailable on this device. Please sign in with Email."
            } else {
                isLoading = true
                errorMessage = null
                AuthHelper.onGoogleSignInClicked(
                    context = context,
                    credentialManager = cm,
                    scope = scope,
                    onAuthSuccess = {
                        isLoading = false
                        onGoogleAuthSuccess()
                    },
                    onSupabaseAuthSuccess = { session ->
                        isLoading = false
                        onSupabaseAuthSuccess(session)
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        errorMessage = msg
                    },
                    onAuthCancelled = {
                        isLoading = false
                    }
                )
            }
        },
        onLoginClick = { emailInput, passwordInput ->
            isLoading = true
            errorMessage = null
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
                            pendingEmailLinkEmail = err.email
                            emailLinkStatus = err.message
                        } else {
                            errorMessage = err.localizedMessage ?: "Login failed"
                        }
                    }
                )
            }
        },
        onCreateAccountClick = {
            errorMessage = null
            signUpError = null
            showCreateAccountDialog = true
        },
        onForgotPasswordClick = {
            resetOtpSent = false
            resetLinkOnlySent = false
            resetOtpCode = ""
            newPasswordInput = ""
            resetStatus = null
            showForgotDialog = true
        },
        onBiometricClick = {
            val activity = context as? FragmentActivity
            if (activity == null) {
                errorMessage = "Biometric prompt requires a supported Android screen"
            } else if (!VaultBiometricHelper.canAuthenticateOwner(context)) {
                errorMessage = "No Face, Fingerprint, or Screen Lock enrolled on this device"
            } else {
                isBiometricScanning = true
                errorMessage = null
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
                                errorMessage = "Biometric verified. Sign in once with Google or Email via Supabase to link your account."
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
        errorMessage = errorMessage
    )

    // Create Account Modal Dialog (wired to existing Firebase / Supabase signUpWithEmail)
    if (showCreateAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isLoading) showCreateAccountDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Create X Flox Account", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = fullNameInput,
                        onValueChange = { fullNameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true,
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
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )
                    OutlinedTextField(
                        value = signUpEmailInput,
                        onValueChange = { signUpEmailInput = it },
                        label = { Text("Real Gmail / Email") },
                        placeholder = {
                            Text("Enter your Gmail address", color = TextSecondary.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authDialogFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = signUpPasswordInput,
                        onValueChange = { signUpPasswordInput = it },
                        label = { Text("Create Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authDialogFieldColors(),
                        modifier = Modifier.fillMaxWidth()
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
                    enabled = !isLoading,
                    onClick = {
                        isLoading = true
                        signUpError = null
                        scope.launch {
                            supabaseAuth.signUpWithEmail(
                                fullName = fullNameInput,
                                username = usernameInput,
                                email = signUpEmailInput,
                                password = signUpPasswordInput
                            ).fold(
                                onSuccess = { challenge ->
                                    isLoading = false
                                    showCreateAccountDialog = false
                                    when (challenge) {
                                        is SignUpChallenge.SupabaseSignedIn -> {
                                            runCatching { sessionStore.saveSession(challenge.session) }
                                            runCatching { supabaseAuth.syncUserProfileToSupabase(challenge.session) }
                                            onSupabaseAuthSuccess(challenge.session)
                                        }
                                        is SignUpChallenge.SupabaseOtp -> {
                                            pendingOtpEmail = challenge.email
                                            otpCode = ""
                                        }
                                        is SignUpChallenge.FirebaseEmailLink -> {
                                            pendingEmailLinkEmail = challenge.email
                                            emailLinkStatus = challenge.message
                                        }
                                    }
                                },
                                onFailure = { err ->
                                    isLoading = false
                                    signUpError = err.localizedMessage ?: "Sign up failed"
                                }
                            )
                        }
                    }
                ) {
                    Text("Create Account", color = NeonMint)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isLoading,
                    onClick = { showCreateAccountDialog = false },
                    modifier = Modifier.testTag("tab_login")
                ) {
                    Text("Back to Login", color = TextSecondary)
                }
            }
        )
    }

    // Firebase Gmail Link Verification Gate Dialog
    val verifyEmailTarget = pendingEmailLinkEmail
    if (verifyEmailTarget != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = GlassSurfaceElevated,
            title = { Text("Verify Your Gmail", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = emailLinkStatus
                            ?: "We sent a verification link to $verifyEmailTarget. Open Gmail, tap the verification link, then tap 'I Verified My Email' below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    TextButton(
                        onClick = {
                            scope.launch {
                                supabaseAuth.resendFirebaseVerificationEmail().fold(
                                    onSuccess = { msg -> emailLinkStatus = msg },
                                    onFailure = { err -> emailLinkStatus = err.localizedMessage ?: "Failed to resend" }
                                )
                            }
                        }
                    ) {
                        Text("Resend Verification Link", color = NeonCyan)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            supabaseAuth.checkFirebaseEmailVerified().fold(
                                onSuccess = {
                                    isLoading = false
                                    pendingEmailLinkEmail = null
                                    onGoogleAuthSuccess()
                                },
                                onFailure = { err ->
                                    isLoading = false
                                    emailLinkStatus = err.localizedMessage
                                        ?: "Email is not verified yet. Please click the link in Gmail first."
                                }
                            )
                        }
                    }
                ) {
                    Text("I Verified My Email", color = NeonMint)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        runCatching { Firebase.auth.signOut() }
                        pendingEmailLinkEmail = null
                        emailLinkStatus = null
                    }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Signup Email OTP Verification Dialog (when Supabase Auth is configured)
    val otpEmailTarget = pendingOtpEmail
    if (otpEmailTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingOtpEmail = null },
            containerColor = GlassSurfaceElevated,
            title = { Text("Verify Email OTP", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter the 6-digit OTP code sent to $otpEmailTarget (or tap the verification link in Gmail).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { otpCode = it },
                        label = { Text("Email OTP Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = authDialogFieldColors()
                    )
                    TextButton(
                        onClick = {
                            scope.launch {
                                supabaseAuth.resendSupabaseVerificationEmail(otpEmailTarget).fold(
                                    onSuccess = { msg -> errorMessage = msg },
                                    onFailure = { err -> errorMessage = err.localizedMessage ?: "Failed to resend" }
                                )
                            }
                        }
                    ) {
                        Text("Resend OTP / Verification Link", color = NeonCyan)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            supabaseAuth.verifyEmailOtp(otpEmailTarget, otpCode, type = "signup").fold(
                                onSuccess = { session ->
                                    isLoading = false
                                    pendingOtpEmail = null
                                    runCatching { sessionStore.saveSession(session) }
                                    runCatching { supabaseAuth.syncUserProfileToSupabase(session) }
                                    onSupabaseAuthSuccess(session)
                                },
                                onFailure = { err ->
                                    isLoading = false
                                    errorMessage = err.localizedMessage ?: "Invalid OTP"
                                    pendingOtpEmail = null
                                }
                            )
                        }
                    }
                ) {
                    Text("Verify & Activate", color = NeonMint)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingOtpEmail = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Forgot Password Email Link / OTP Dialog
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Reset Password", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text("Registered Gmail / Email") },
                        placeholder = {
                            Text("Enter your Gmail address", color = TextSecondary.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authDialogFieldColors()
                    )

                    if (resetOtpSent) {
                        OutlinedTextField(
                            value = resetOtpCode,
                            onValueChange = { resetOtpCode = it },
                            label = { Text("Recovery OTP Code") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = authDialogFieldColors()
                        )
                        OutlinedTextField(
                            value = newPasswordInput,
                            onValueChange = { newPasswordInput = it },
                            label = { Text("New Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            colors = authDialogFieldColors()
                        )
                    }

                    if (!resetStatus.isNullOrBlank()) {
                        Text(
                            text = resetStatus.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (resetLinkOnlySent) {
                            showForgotDialog = false
                            return@TextButton
                        }
                        scope.launch {
                            if (!resetOtpSent) {
                                supabaseAuth.sendPasswordReset(resetEmail).fold(
                                    onSuccess = { challenge ->
                                        when (challenge) {
                                            is PasswordResetChallenge.SupabaseOtp -> {
                                                resetOtpSent = true
                                                resetStatus = challenge.message
                                            }
                                            is PasswordResetChallenge.FirebaseLinkSent -> {
                                                resetLinkOnlySent = true
                                                resetStatus = challenge.message
                                            }
                                        }
                                    },
                                    onFailure = { err ->
                                        resetStatus = err.localizedMessage ?: "Enter a valid registered email."
                                    }
                                )
                            } else {
                                supabaseAuth.resetPasswordWithOtp(
                                    email = resetEmail,
                                    otpToken = resetOtpCode,
                                    newPassword = newPasswordInput
                                ).fold(
                                    onSuccess = { session ->
                                        showForgotDialog = false
                                        runCatching { sessionStore.saveSession(session) }
                                        runCatching { supabaseAuth.syncUserProfileToSupabase(session) }
                                        onSupabaseAuthSuccess(session)
                                    },
                                    onFailure = { err ->
                                        resetStatus = err.localizedMessage ?: "Reset failed"
                                    }
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = when {
                            resetLinkOnlySent -> "Done"
                            resetOtpSent -> "Update Password"
                            else -> "Send Reset Link"
                        },
                        color = NeonMint
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Close", color = TextSecondary)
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
    errorMessage: String? = null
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
        errorMessage = errorMessage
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
