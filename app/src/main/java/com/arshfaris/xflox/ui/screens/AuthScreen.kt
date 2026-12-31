package com.arshfaris.xflox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.arshfaris.xflox.data.SupabaseRealtimeService
import com.arshfaris.xflox.data.SupabaseSession
import com.arshfaris.xflox.data.SupabaseSessionStore
import com.arshfaris.xflox.data.UserPreferencesStore
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.suggestUsernameVariants
import com.arshfaris.xflox.security.VaultBiometricHelper
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.clip
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.CountryDialOption
import com.arshfaris.xflox.data.CustomMobileAuthUser
import com.arshfaris.xflox.data.CustomServerAuthClient
import com.arshfaris.xflox.data.CustomSocketIoClient
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onGoogleAuthSuccess: () -> Unit,
    onSupabaseAuthSuccess: (SupabaseSession) -> Unit,
    onRequireFaceVerification: ((SupabaseSession) -> Unit)? = null,
    externalRecoverySession: SupabaseSession? = null,
    onRecoveryCompleted: () -> Unit = {},
    externalErrorMessage: String? = null,
    onConsumeExternalError: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val supabaseAuth = remember { SupabaseAuthService() }
    val supabaseRealtime = remember(context) { SupabaseRealtimeService(context.applicationContext) }
    val sessionStore = remember(context) { SupabaseSessionStore(context.applicationContext) }
    val prefsStore = remember(context) { UserPreferencesStore(context.applicationContext) }
    val securityManager = remember(context) { com.arshfaris.xflox.security.AntiHackSecurityManager(context.applicationContext) }

    // Anti-Spyware Screen Protection: block screenshots & screen recording on Login, OTP & Reset screens
    com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = true)

    var isLoading by remember { mutableStateOf(false) }
    var isBiometricScanning by remember { mutableStateOf(false) }
    var errorMessage by remember(externalErrorMessage) { mutableStateOf(externalErrorMessage) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(externalErrorMessage) {
        if (!externalErrorMessage.isNullOrBlank()) {
            errorMessage = externalErrorMessage
            infoMessage = null
            onConsumeExternalError()
        }
    }

    val customAuthClient = remember { CustomServerAuthClient() }
    val otpSocket = remember { CustomSocketIoClient() }
    var globalCountries by remember { mutableStateOf(CustomServerAuthClient.GLOBAL_COUNTRIES) }

    DisposableEffect(otpSocket) {
        onDispose { otpSocket.stop() }
    }

    LaunchedEffect(Unit) {
        val fetched = customAuthClient.fetchCountries()
        if (fetched.isNotEmpty()) {
            globalCountries = fetched
        }
    }

    fun customUserToSession(user: CustomMobileAuthUser, provider: String): SupabaseSession {
        return SupabaseSession(
            userId = user.userId,
            email = user.email,
            fullName = user.fullName.ifBlank { user.username },
            username = user.username,
            accessToken = user.token,
            avatarUrl = user.avatarUrl,
            emailConfirmed = true,
            provider = provider,
            faceVerified = true,
            hasExplicitUsername = user.username.isNotBlank()
        )
    }

    // Create Account dialog state (Mobile Number default + Email option)
    var showCreateAccountDialog by remember { mutableStateOf(false) }
    var showMobileOtpDialog by remember { mutableStateOf(false) }
    var mobileOtpResetMode by remember { mutableStateOf(false) }
    var prefillMobileCountry by remember { mutableStateOf(CustomServerAuthClient.DEFAULT_COUNTRY) }
    var prefillMobileDigits by remember { mutableStateOf("") }
    var prefillMobileAutoSend by remember { mutableStateOf(false) }

    var signUpIsMobileMode by remember { mutableStateOf(true) }
    var signUpCountry by remember { mutableStateOf(CustomServerAuthClient.DEFAULT_COUNTRY) }
    var showSignUpCountryPicker by remember { mutableStateOf(false) }
    var signUpPhoneInput by remember { mutableStateOf("") }
    var signUpOtpInput by remember { mutableStateOf("") }
    var signUpOtpSentPhone by remember { mutableStateOf<String?>(null) }
    var signUpDeliveredOtp by remember { mutableStateOf<String?>(null) }
    var signUpIsSendingOtp by remember { mutableStateOf(false) }
    var signUpOtpStatus by remember { mutableStateOf<String?>(null) }

    var fullNameInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var signUpEmailInput by remember { mutableStateOf("") }
    var signUpPasswordInput by remember { mutableStateOf("") }
    var signUpConfirmPasswordInput by remember { mutableStateOf("") }
    var signUpPasswordVisible by remember { mutableStateOf(false) }
    var isSignUpSubmitting by remember { mutableStateOf(false) }
    var signUpError by remember { mutableStateOf<String?>(null) }
    var usernameCheckState by remember { mutableStateOf<String>("idle") } // idle, checking, available, taken, invalid
    var usernameSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(showCreateAccountDialog, signUpOtpSentPhone) {
        if (!showCreateAccountDialog) return@LaunchedEffect
        val target = signUpOtpSentPhone ?: return@LaunchedEffect
        signUpDeliveredOtp = null
        otpSocket.subscribeOtp(target)
        val socketJob = launch {
            otpSocket.otpEvents.collect { evt ->
                val matchesTarget = evt.fullPhone.isBlank() ||
                    evt.fullPhone.equals(target, ignoreCase = true) ||
                    (!target.contains("@") && target.endsWith(evt.fullPhone.filter { it.isDigit() }.takeLast(10)))
                if (evt.otpCode.length == 6 && matchesTarget) {
                    signUpDeliveredOtp = evt.otpCode
                    if (signUpOtpInput.isBlank()) {
                        signUpOtpInput = evt.otpCode
                    }
                }
            }
        }
        try {
            repeat(24) {
                val polled = customAuthClient.checkOtp(target)
                if (polled != null) {
                    signUpDeliveredOtp = polled.otpCode
                    if (signUpOtpInput.isBlank()) {
                        signUpOtpInput = polled.otpCode
                    }
                    return@LaunchedEffect
                }
                delay(1500L)
            }
        } finally {
            socketJob.cancel()
        }
    }

    LaunchedEffect(showCreateAccountDialog, usernameInput) {
        if (!showCreateAccountDialog) return@LaunchedEffect
        val cleaned = usernameInput.trim().removePrefix("@").lowercase()
        if (cleaned.isEmpty()) {
            usernameCheckState = "idle"
            usernameSuggestions = emptyList()
            return@LaunchedEffect
        }
        val validRegex = Regex("^[a-z0-9_]{3,24}$")
        if (!validRegex.matches(cleaned)) {
            usernameCheckState = "invalid"
            usernameSuggestions = suggestUsernameVariants(cleaned)
            return@LaunchedEffect
        }
        if (UserIdentityPolicy.isReservedImpersonationName(cleaned, signUpEmailInput)) {
            usernameCheckState = "invalid"
            usernameSuggestions = emptyList()
            return@LaunchedEffect
        }
        usernameCheckState = "checking"
        delay(350L)
        val res = supabaseRealtime.checkUsernameAvailable(cleaned, "")
        res.fold(
            onSuccess = { available ->
                if (available) {
                    usernameCheckState = "available"
                    usernameSuggestions = emptyList()
                } else {
                    usernameCheckState = "taken"
                    usernameSuggestions = suggestUsernameVariants(cleaned)
                }
            },
            onFailure = {
                // Keep sign-up smooth even if offline before submit
                usernameCheckState = "available"
                usernameSuggestions = emptyList()
            }
        )
    }

    // 6-Digit Email OTP Verification dialog state
    var pendingVerifyEmail by remember { mutableStateOf<String?>(null) }
    var otpVerificationType by remember { mutableStateOf("signup") } // "signup" or "email"
    var otpCodeInput by remember { mutableStateOf("") }
    var deliveredEmailOtp by remember { mutableStateOf<String?>(null) }
    var verifyOtpMessage by remember { mutableStateOf<String?>(null) }
    var verifyOtpError by remember { mutableStateOf<String?>(null) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var isResendingOtp by remember { mutableStateOf(false) }
    var resendCooldownSec by remember { mutableIntStateOf(0) }

    // Passwordless Email Code Dialog ("Continue with Email Code (No Password)")
    var showPasswordlessEmailDialog by remember { mutableStateOf(false) }
    var passwordlessEmailInput by remember { mutableStateOf("") }
    var passwordlessEmailError by remember { mutableStateOf<String?>(null) }
    var isSendingPasswordlessCode by remember { mutableStateOf(false) }

    // Smart Profile Setup onboarding dialog (when Google / Email OTP user has no username yet)
    var pendingOnboardingSession by remember { mutableStateOf<SupabaseSession?>(null) }

    // Inline Face Verification fallback (when host does not pass onRequireFaceVerification)
    var inlineFaceVerifySession by remember { mutableStateOf<SupabaseSession?>(null) }
    var isSavingFaceStatus by remember { mutableStateOf(false) }

    LaunchedEffect(pendingVerifyEmail, resendCooldownSec) {
        if (pendingVerifyEmail != null && resendCooldownSec > 0) {
            delay(1_000L)
            resendCooldownSec -= 1
        }
    }

    LaunchedEffect(pendingVerifyEmail) {
        val targetEmail = pendingVerifyEmail?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        if (!AppConfig.isCustomServerConfigured()) return@LaunchedEffect
        deliveredEmailOtp = null
        otpSocket.subscribeOtp(targetEmail)
        val socketJob = launch {
            otpSocket.otpEvents.collect { evt ->
                if (evt.otpCode.length == 6 &&
                    (evt.fullPhone.isBlank() || evt.fullPhone.equals(targetEmail, ignoreCase = true))
                ) {
                    deliveredEmailOtp = evt.otpCode
                    if (otpCodeInput.isBlank()) {
                        otpCodeInput = evt.otpCode
                    }
                }
            }
        }
        try {
            repeat(24) {
                val polled = customAuthClient.checkOtp(targetEmail)
                if (polled != null) {
                    deliveredEmailOtp = polled.otpCode
                    if (otpCodeInput.isBlank()) {
                        otpCodeInput = polled.otpCode
                    }
                    return@LaunchedEffect
                }
                delay(1500L)
            }
        } finally {
            socketJob.cancel()
        }
    }

    // Forgot Password dialog state (Mobile Number default + Email option)
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotIsMobileMode by remember { mutableStateOf(true) }
    var forgotCountry by remember { mutableStateOf(CustomServerAuthClient.DEFAULT_COUNTRY) }
    var showForgotCountryPicker by remember { mutableStateOf(false) }
    var forgotPhoneInput by remember { mutableStateOf("") }
    var forgotOtpInput by remember { mutableStateOf("") }
    var forgotOtpSentPhone by remember { mutableStateOf<String?>(null) }
    var forgotDeliveredOtp by remember { mutableStateOf<String?>(null) }
    var forgotNewPassword by remember { mutableStateOf("") }
    var forgotConfirmPassword by remember { mutableStateOf("") }
    var forgotPasswordVisible by remember { mutableStateOf(false) }
    var forgotIsSendingOtp by remember { mutableStateOf(false) }

    var resetEmail by remember { mutableStateOf("") }
    var resetLinkSent by remember { mutableStateOf(false) }
    var resetStatus by remember { mutableStateOf<String?>(null) }
    var resetError by remember { mutableStateOf<String?>(null) }
    var isSendingReset by remember { mutableStateOf(false) }

    LaunchedEffect(showForgotDialog, forgotOtpSentPhone) {
        if (!showForgotDialog) return@LaunchedEffect
        val target = forgotOtpSentPhone ?: return@LaunchedEffect
        forgotDeliveredOtp = null
        otpSocket.subscribeOtp(target)
        val socketJob = launch {
            otpSocket.otpEvents.collect { evt ->
                val matchesTarget = evt.fullPhone.isBlank() ||
                    evt.fullPhone.equals(target, ignoreCase = true) ||
                    (!target.contains("@") && target.endsWith(evt.fullPhone.filter { it.isDigit() }.takeLast(10)))
                if (evt.otpCode.length == 6 && matchesTarget) {
                    forgotDeliveredOtp = evt.otpCode
                    if (forgotOtpInput.isBlank()) {
                        forgotOtpInput = evt.otpCode
                    }
                }
            }
        }
        try {
            repeat(24) {
                val polled = customAuthClient.checkOtp(target)
                if (polled != null) {
                    forgotDeliveredOtp = polled.otpCode
                    if (forgotOtpInput.isBlank()) {
                        forgotOtpInput = polled.otpCode
                    }
                    return@LaunchedEffect
                }
                delay(1500L)
            }
        } finally {
            socketJob.cancel()
        }
    }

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
                SupabaseAuthService.consumeAuthStateEvent()
                scope.launch {
                    when (val check = securityManager.evaluateDeviceLogin(event.session)) {
                        is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                            runCatching { supabaseAuth.signOut(event.session.accessToken) }
                            infoMessage = null
                            errorMessage = check.message
                        }
                        else -> {
                            runCatching { sessionStore.saveSession(event.session) }
                            runCatching { supabaseAuth.syncUserProfileToSupabase(event.session) }
                            onSupabaseAuthSuccess(event.session)
                        }
                    }
                }
            }
            is SupabaseAuthStateEvent.SignedIn -> {
                isLoading = false
                infoMessage = event.message
                errorMessage = null
                SupabaseAuthService.consumeAuthStateEvent()
                scope.launch {
                    when (val check = securityManager.evaluateDeviceLogin(event.session)) {
                        is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                            runCatching { supabaseAuth.signOut(event.session.accessToken) }
                            infoMessage = null
                            errorMessage = check.message
                        }
                        else -> {
                            val onboarding = supabaseAuth.fetchProfileOnboardingStatus(event.session)
                            if (onboarding.needsUsernameSetup) {
                                pendingOnboardingSession = event.session.copy(
                                    fullName = onboarding.existingDisplayName.ifBlank { event.session.fullName },
                                    avatarUrl = onboarding.existingPhotoUrl.ifBlank { event.session.avatarUrl }
                                )
                            } else {
                                val resolved = event.session.copy(
                                    fullName = onboarding.existingDisplayName.ifBlank { event.session.fullName },
                                    username = onboarding.existingUsername.ifBlank { event.session.username },
                                    avatarUrl = onboarding.existingPhotoUrl.ifBlank { event.session.avatarUrl },
                                    hasExplicitUsername = true
                                )
                                runCatching { sessionStore.saveSession(resolved) }
                                runCatching { supabaseAuth.syncUserProfileToSupabase(resolved) }
                                onSupabaseAuthSuccess(resolved)
                            }
                        }
                    }
                }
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

    val authCredentialManager = remember(context) {
        runCatching { androidx.credentials.CredentialManager.create(context) }.getOrNull()
    }

    XfloxAuthScreen(
        initialEmail = "",
        logoResId = R.drawable.ic_xflox_crystal_emblem,
        onGoogleSignIn = {
            errorMessage = null
            val cm = authCredentialManager
            if (cm == null) {
                errorMessage = "Google Sign-In service unavailable on this device."
                return@XfloxAuthScreen
            }
            isLoading = true
            infoMessage = "Opening Google Sign-In..."
            AuthHelper.onGoogleSignInClicked(
                context = context,
                credentialManager = cm,
                scope = scope,
                onAuthSuccess = {
                    isLoading = false
                    infoMessage = null
                    onGoogleAuthSuccess()
                },
                onSupabaseAuthSuccess = { session ->
                    scope.launch {
                        when (val check = securityManager.evaluateDeviceLogin(session)) {
                            is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                isLoading = false
                                infoMessage = null
                                errorMessage = check.message
                            }
                            else -> {
                                isLoading = false
                                infoMessage = null
                                runCatching { sessionStore.saveSession(session) }
                                onSupabaseAuthSuccess(session)
                            }
                        }
                    }
                },
                onAuthError = { msg ->
                    isLoading = false
                    infoMessage = null
                    errorMessage = msg
                },
                onAuthCancelled = {
                    isLoading = false
                    infoMessage = null
                }
            )
        },
        onLoginClick = { emailInput, passwordInput ->
            isLoading = true
            errorMessage = null
            infoMessage = null
            scope.launch {
                val lockKey = emailInput.trim().lowercase()
                if (lockKey.isNotBlank()) {
                    val lockState = securityManager.getLockState(lockKey)
                    val now = System.currentTimeMillis()
                    if (com.arshfaris.xflox.security.BruteForceEvaluator.isLocked(lockState, now)) {
                        isLoading = false
                        val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                            com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(lockState, now)
                        )
                        errorMessage = "Too many failed attempts. Login locked for $rem."
                        return@launch
                    }
                }
                if (AppConfig.isCustomServerConfigured()) {
                    val customResult = customAuthClient.loginWithPassword(
                        identifier = emailInput,
                        password = passwordInput
                    )
                    val customSuccess = customResult.getOrNull()
                    if (customSuccess != null) {
                        if (lockKey.isNotBlank()) {
                            runCatching { securityManager.clearFailedAttempts(lockKey) }
                        }
                        val session = customUserToSession(customSuccess, provider = "custom_password")
                        when (val check = securityManager.evaluateDeviceLogin(session)) {
                            is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                isLoading = false
                                errorMessage = check.message
                            }
                            else -> {
                                isLoading = false
                                runCatching { sessionStore.saveSession(session) }
                                onSupabaseAuthSuccess(session)
                            }
                        }
                        return@launch
                    }
                    val customErr = customResult.exceptionOrNull()
                    if (!AppConfig.isSupabaseConfigured()) {
                        isLoading = false
                        if (lockKey.isNotBlank()) {
                            val (nextLock, justLocked) = securityManager.recordFailedAttempt(lockKey, "Password")
                            if (justLocked) {
                                val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                                    com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(
                                        nextLock,
                                        System.currentTimeMillis()
                                    )
                                )
                                errorMessage = "Account temporarily locked for $rem after 5 failed attempts."
                            } else {
                                val left = (com.arshfaris.xflox.security.BruteForceEvaluator.MAX_FAILED_ATTEMPTS - nextLock.failedAttempts).coerceAtLeast(0)
                                val base = customErr?.localizedMessage ?: "Login failed. Please try again."
                                errorMessage = "$base ($left attempt${if (left == 1) "" else "s"} left)"
                            }
                        } else {
                            errorMessage = customErr?.localizedMessage ?: "Login failed. Please try again."
                        }
                        return@launch
                    }
                }
                supabaseAuth.signInWithPassword(emailInput, passwordInput).fold(
                    onSuccess = { outcome ->
                        if (lockKey.isNotBlank()) {
                            runCatching { securityManager.clearFailedAttempts(lockKey) }
                        }
                        when (outcome) {
                            is AuthLoginOutcome.Supabase -> {
                                when (val check = securityManager.evaluateDeviceLogin(outcome.session)) {
                                    is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                        isLoading = false
                                        runCatching { supabaseAuth.signOut(outcome.session.accessToken) }
                                        errorMessage = check.message
                                    }
                                    else -> {
                                        isLoading = false
                                        runCatching { sessionStore.saveSession(outcome.session) }
                                        runCatching { supabaseAuth.syncUserProfileToSupabase(outcome.session) }
                                        onSupabaseAuthSuccess(outcome.session)
                                    }
                                }
                            }
                            is AuthLoginOutcome.FirebaseVerified -> {
                                isLoading = false
                                onGoogleAuthSuccess()
                            }
                        }
                    },
                    onFailure = { err ->
                        if (err is EmailVerificationPendingException) {
                            isLoading = false
                            otpVerificationType = "signup"
                            pendingVerifyEmail = err.email
                            otpCodeInput = ""
                            verifyOtpMessage = err.message
                            verifyOtpError = null
                            resendCooldownSec = 0
                        } else {
                            isLoading = false
                            if (lockKey.isNotBlank()) {
                                val (nextLock, justLocked) = securityManager.recordFailedAttempt(lockKey, "Password")
                                if (justLocked) {
                                    val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                                        com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(
                                            nextLock,
                                            System.currentTimeMillis()
                                        )
                                    )
                                    errorMessage = "Account temporarily locked for $rem after 5 failed attempts."
                                } else {
                                    val left = (com.arshfaris.xflox.security.BruteForceEvaluator.MAX_FAILED_ATTEMPTS - nextLock.failedAttempts).coerceAtLeast(0)
                                    val base = err.localizedMessage ?: "Login failed. Please try again."
                                    errorMessage = "$base ($left attempt${if (left == 1) "" else "s"} left before 30m lock)"
                                }
                            } else {
                                errorMessage = err.localizedMessage ?: "Login failed. Please try again."
                            }
                        }
                    }
                )
            }
        },
        onMobilePasswordLogin = { countryCode, phoneDigits, passwordInput ->
            isLoading = true
            errorMessage = null
            infoMessage = null
            scope.launch {
                val digits = phoneDigits.filter { it.isDigit() }
                val lockKey = "mobile:${countryCode.filter { it.isDigit() }}_$digits"
                if (digits.isNotBlank()) {
                    val lockState = securityManager.getLockState(lockKey)
                    val now = System.currentTimeMillis()
                    if (com.arshfaris.xflox.security.BruteForceEvaluator.isLocked(lockState, now)) {
                        isLoading = false
                        val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                            com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(lockState, now)
                        )
                        errorMessage = "Too many failed attempts. Login locked for $rem."
                        return@launch
                    }
                }
                customAuthClient.loginWithPassword(
                    identifier = "",
                    password = passwordInput,
                    countryCode = countryCode,
                    phoneDigits = digits
                ).fold(
                    onSuccess = { user ->
                        if (digits.isNotBlank()) {
                            runCatching { securityManager.clearFailedAttempts(lockKey) }
                        }
                        val session = customUserToSession(user, provider = "mobile_password")
                        when (val check = securityManager.evaluateDeviceLogin(session)) {
                            is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                isLoading = false
                                errorMessage = check.message
                            }
                            else -> {
                                isLoading = false
                                runCatching { sessionStore.saveSession(session) }
                                onSupabaseAuthSuccess(session)
                            }
                        }
                    },
                    onFailure = { err ->
                        isLoading = false
                        if (digits.isNotBlank()) {
                            val (nextLock, justLocked) = securityManager.recordFailedAttempt(lockKey, "Mobile Password")
                            if (justLocked) {
                                val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                                    com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(
                                        nextLock,
                                        System.currentTimeMillis()
                                    )
                                )
                                errorMessage = "Account temporarily locked for $rem after 5 failed attempts."
                            } else {
                                val left = (com.arshfaris.xflox.security.BruteForceEvaluator.MAX_FAILED_ATTEMPTS - nextLock.failedAttempts).coerceAtLeast(0)
                                val base = err.localizedMessage ?: "Invalid mobile number or password."
                                errorMessage = "$base ($left attempt${if (left == 1) "" else "s"} left)"
                            }
                        } else {
                            errorMessage = err.localizedMessage ?: "Enter a valid mobile number and password."
                        }
                    }
                )
            }
        },
        onSendFreeMobileOtp = { country, digits ->
            errorMessage = null
            infoMessage = null
            prefillMobileCountry = country
            prefillMobileDigits = digits.filter { it.isDigit() }
            prefillMobileAutoSend = prefillMobileDigits.length >= 4
            mobileOtpResetMode = false
            showMobileOtpDialog = true
        },
        onCreateAccountClick = {
            errorMessage = null
            infoMessage = null
            signUpError = null
            signUpOtpStatus = null
            signUpOtpSentPhone = null
            signUpDeliveredOtp = null
            signUpOtpInput = ""
            signUpIsMobileMode = true
            signUpConfirmPasswordInput = ""
            showCreateAccountDialog = true
        },
        onForgotPasswordClick = {
            errorMessage = null
            infoMessage = null
            resetLinkSent = false
            resetStatus = null
            resetError = null
            forgotIsMobileMode = true
            forgotOtpSentPhone = null
            forgotDeliveredOtp = null
            forgotOtpInput = ""
            forgotNewPassword = ""
            forgotConfirmPassword = ""
            showForgotDialog = true
        },
        onPasswordlessOtpClick = {
            errorMessage = null
            infoMessage = null
            passwordlessEmailError = null
            showPasswordlessEmailDialog = true
        },
        onMobileOtpClick = {
            errorMessage = null
            infoMessage = null
            prefillMobileCountry = CustomServerAuthClient.DEFAULT_COUNTRY
            prefillMobileDigits = ""
            prefillMobileAutoSend = false
            mobileOtpResetMode = false
            showMobileOtpDialog = true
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
                        scope.launch {
                            val savedSession = sessionStore.loadSession()
                            if (savedSession != null) {
                                val banned = supabaseAuth.isUserBanned(
                                    userId = savedSession.userId,
                                    accessToken = savedSession.accessToken,
                                    email = savedSession.email
                                )
                                isBiometricScanning = false
                                if (banned) {
                                    runCatching { sessionStore.clearSession() }
                                    runCatching { supabaseAuth.signOut(savedSession.accessToken) }
                                    errorMessage = SupabaseAuthService.ACCOUNT_SUSPENDED_MESSAGE
                                } else {
                                    onSupabaseAuthSuccess(savedSession)
                                }
                            } else {
                                isBiometricScanning = false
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

    // Create Account Modal Dialog (Mobile Number +91 default with Instant OTP or Email)
    if (showCreateAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSignUpSubmitting && !signUpIsSendingOtp) showCreateAccountDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Create X Flox Account", color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AuthModeSelectorRow(
                        isMobileMode = signUpIsMobileMode,
                        onSelectMobile = { mobileSelected ->
                            signUpIsMobileMode = mobileSelected
                            signUpError = null
                        },
                        mobileTestTag = "signup_mode_mobile_tab",
                        emailTestTag = "signup_mode_email_tab",
                        enabled = !isSignUpSubmitting && !signUpIsSendingOtp
                    )
                    Text(
                        text = if (signUpIsMobileMode) {
                            "Register with your mobile number (${signUpCountry.dialCode} default) or verify instantly via Free In-App OTP."
                        } else {
                            "Use a real email (@gmail.com, @yahoo.com, @outlook.com, @hotmail.com, @icloud.com). We'll send a 6-digit verification code right here in X Flox."
                        },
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
                        onValueChange = { raw ->
                            usernameInput = raw
                                .removePrefix("@")
                                .replace(" ", "")
                                .lowercase()
                                .filter { it.isLetterOrDigit() || it == '_' }
                                .take(24)
                        },
                        label = { Text("Username") },
                        prefix = {
                            Text(
                                text = "@",
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        supportingText = {
                            when (usernameCheckState) {
                                "checking" -> Text(
                                    text = "Checking @$usernameInput...",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                "available" -> Text(
                                    text = "Available — @$usernameInput is yours!",
                                    color = NeonMint,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                "taken" -> Text(
                                    text = "Already taken — pick a suggestion below",
                                    color = Color(0xFFFF6B6B),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                "invalid" -> Text(
                                    text = if (UserIdentityPolicy.isReservedImpersonationName(usernameInput, signUpEmailInput)) {
                                        UserIdentityPolicy.reservedNameErrorMessage()
                                    } else {
                                        "Use 3–24 letters, numbers, or underscores only."
                                    },
                                    color = Color(0xFFFFB74D),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                else -> Text(
                                    text = "Letters, numbers, underscores only (3-24 chars)",
                                    color = TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        },
                        trailingIcon = {
                            when (usernameCheckState) {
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
                                    contentDescription = "Username already taken",
                                    tint = Color(0xFFFF6B6B),
                                    modifier = Modifier.size(18.dp)
                                )
                                else -> Unit
                            }
                        },
                        isError = usernameCheckState == "taken",
                        singleLine = true,
                        enabled = !isSignUpSubmitting,
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )
                    if (usernameSuggestions.isNotEmpty() && (usernameCheckState == "taken" || usernameCheckState == "invalid")) {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            usernameSuggestions.take(4).forEach { suggestion ->
                                AssistChip(
                                    onClick = {
                                        usernameInput = suggestion.removePrefix("@")
                                    },
                                    label = {
                                        Text(
                                            text = "@${suggestion.removePrefix("@")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = GlassSurface
                                    ),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                                )
                            }
                        }
                    }

                    if (signUpIsMobileMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassSurface.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 52.dp)
                                    .clickable(enabled = !isSignUpSubmitting && !signUpIsSendingOtp) {
                                        showSignUpCountryPicker = true
                                    }
                                    .testTag("signup_country_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${signUpCountry.flag} ${signUpCountry.dialCode}",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = "Select country code",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = signUpPhoneInput,
                                onValueChange = { raw ->
                                    signUpPhoneInput = raw.filter { it.isDigit() }.take(15)
                                    signUpError = null
                                },
                                label = { Text("Mobile Number") },
                                placeholder = { Text("9876543210", color = TextSecondary.copy(alpha = 0.55f)) },
                                singleLine = true,
                                enabled = !isSignUpSubmitting && !signUpIsSendingOtp,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("signup_mobile_input")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NeonCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(enabled = !isSignUpSubmitting && !signUpIsSendingOtp) {
                                    val digits = signUpPhoneInput.filter { it.isDigit() }
                                    if (digits.length < 4) {
                                        signUpError = "Enter a valid mobile number first."
                                        return@clickable
                                    }
                                    customAuthClient.normalizePhone(signUpCountry.dialCode, digits)?.let { (_, full) ->
                                        otpSocket.subscribeOtp(full)
                                    }
                                    signUpIsSendingOtp = true
                                    signUpError = null
                                    signUpOtpStatus = null
                                    scope.launch {
                                        customAuthClient.sendMobileOtp(signUpCountry.dialCode, digits).fold(
                                            onSuccess = { dispatched ->
                                                signUpIsSendingOtp = false
                                                signUpOtpSentPhone = dispatched.fullPhone
                                                signUpOtpStatus = "OTP ready for ${dispatched.fullPhone}"
                                            },
                                            onFailure = { err ->
                                                signUpIsSendingOtp = false
                                                signUpError = err.localizedMessage ?: "Failed to send OTP."
                                            }
                                        )
                                    }
                                }
                                .testTag("signup_send_otp_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (signUpIsSendingOtp) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sending Free OTP...", color = NeonCyan, fontSize = 12.5.sp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sms,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (signUpOtpSentPhone == null) "Send Free In-App OTP" else "Resend Free In-App OTP",
                                        color = NeonCyan,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }

                        if (!signUpDeliveredOtp.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonCyan.copy(alpha = 0.14f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Instant In-App OTP",
                                        color = TextSecondary,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = signUpDeliveredOtp.orEmpty(),
                                        color = NeonCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        letterSpacing = 2.sp
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonMint.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable(enabled = !isSignUpSubmitting) {
                                            val code = signUpDeliveredOtp.orEmpty()
                                            if (code.length == 6) {
                                                signUpOtpInput = code
                                                isSignUpSubmitting = true
                                                signUpError = null
                                                scope.launch {
                                                    val digits = signUpPhoneInput.filter { it.isDigit() }
                                                    if (fullNameInput.isNotBlank() &&
                                                        usernameInput.length >= 3 &&
                                                        signUpPasswordInput.length >= 6 &&
                                                        signUpPasswordInput == signUpConfirmPasswordInput
                                                    ) {
                                                        customAuthClient.registerAccount(
                                                            fullName = fullNameInput,
                                                            username = usernameInput,
                                                            password = signUpPasswordInput,
                                                            countryCode = signUpCountry.dialCode,
                                                            phoneDigits = digits
                                                        ).fold(
                                                            onSuccess = { user ->
                                                                isSignUpSubmitting = false
                                                                showCreateAccountDialog = false
                                                                val session = customUserToSession(user, provider = "mobile_otp")
                                                                runCatching { sessionStore.saveSession(session) }
                                                                onSupabaseAuthSuccess(session)
                                                            },
                                                            onFailure = {
                                                                customAuthClient.verifyMobileOtp(
                                                                    countryCode = signUpCountry.dialCode,
                                                                    phone = digits,
                                                                    otp = code
                                                                ).fold(
                                                                    onSuccess = { otpUser ->
                                                                        isSignUpSubmitting = false
                                                                        showCreateAccountDialog = false
                                                                        val session = customUserToSession(otpUser, provider = "mobile_otp")
                                                                        runCatching { sessionStore.saveSession(session) }
                                                                        onSupabaseAuthSuccess(session)
                                                                    },
                                                                    onFailure = { err ->
                                                                        isSignUpSubmitting = false
                                                                        signUpError = err.localizedMessage ?: "OTP verification failed."
                                                                    }
                                                                )
                                                            }
                                                        )
                                                    } else {
                                                        customAuthClient.verifyMobileOtp(
                                                            countryCode = signUpCountry.dialCode,
                                                            phone = digits,
                                                            otp = code
                                                        ).fold(
                                                            onSuccess = { otpUser ->
                                                                isSignUpSubmitting = false
                                                                showCreateAccountDialog = false
                                                                val session = customUserToSession(otpUser, provider = "mobile_otp")
                                                                runCatching { sessionStore.saveSession(session) }
                                                                onSupabaseAuthSuccess(session)
                                                            },
                                                            onFailure = { err ->
                                                                isSignUpSubmitting = false
                                                                signUpError = err.localizedMessage ?: "OTP verification failed."
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        .testTag("signup_autofill_verify_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "Auto-Fill & Verify",
                                            color = NeonMint,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (signUpOtpSentPhone != null) {
                            OutlinedTextField(
                                value = signUpOtpInput,
                                onValueChange = { next ->
                                    signUpOtpInput = next.filter { it.isDigit() }.take(6)
                                },
                                label = { Text("6-Digit OTP (Optional if setting password)") },
                                singleLine = true,
                                enabled = !isSignUpSubmitting,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_otp_input")
                            )
                        }

                        if (!signUpOtpStatus.isNullOrBlank()) {
                            Text(
                                text = signUpOtpStatus.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonMint
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = signUpEmailInput,
                            onValueChange = {
                                signUpEmailInput = it
                                signUpError = null
                            },
                            label = { Text("Email Address") },
                            placeholder = {
                                Text("name@gmail.com", color = TextSecondary.copy(alpha = 0.6f))
                            },
                            singleLine = true,
                            enabled = !isSignUpSubmitting && !signUpIsSendingOtp,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = authDialogFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_email_input")
                        )

                        if (AppConfig.isCustomServerConfigured()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !isSignUpSubmitting && !signUpIsSendingOtp) {
                                        val cleanEmail = signUpEmailInput.trim().lowercase()
                                        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                            signUpError = "Enter a valid email address first."
                                            return@clickable
                                        }
                                        otpSocket.subscribeOtp(cleanEmail)
                                        signUpIsSendingOtp = true
                                        signUpError = null
                                        signUpOtpStatus = null
                                        scope.launch {
                                            customAuthClient.sendEmailOtp(cleanEmail).fold(
                                                onSuccess = { dispatched ->
                                                    signUpIsSendingOtp = false
                                                    signUpOtpSentPhone = dispatched.email
                                                    signUpOtpStatus = "OTP ready for ${dispatched.email}"
                                                },
                                                onFailure = { err ->
                                                    signUpIsSendingOtp = false
                                                    signUpError = err.localizedMessage ?: "Failed to send email OTP."
                                                }
                                            )
                                        }
                                    }
                                    .testTag("signup_email_send_otp_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (signUpIsSendingOtp) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = NeonCyan
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sending Free OTP...", color = NeonCyan, fontSize = 12.5.sp)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (signUpOtpSentPhone == null) "Send Free In-App OTP" else "Resend Free In-App OTP",
                                            color = NeonCyan,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }

                            if (!signUpDeliveredOtp.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonCyan.copy(alpha = 0.14f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Instant In-App OTP",
                                            color = TextSecondary,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            text = signUpDeliveredOtp.orEmpty(),
                                            color = NeonCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = NeonMint.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable(enabled = !isSignUpSubmitting) {
                                                val code = signUpDeliveredOtp.orEmpty()
                                                if (code.length == 6) {
                                                    signUpOtpInput = code
                                                    isSignUpSubmitting = true
                                                    signUpError = null
                                                    scope.launch {
                                                        val cleanEmail = signUpEmailInput.trim().lowercase()
                                                        if (fullNameInput.isNotBlank() &&
                                                            usernameInput.length >= 3 &&
                                                            signUpPasswordInput.length >= 6 &&
                                                            signUpPasswordInput == signUpConfirmPasswordInput
                                                        ) {
                                                            customAuthClient.registerAccount(
                                                                fullName = fullNameInput,
                                                                username = usernameInput,
                                                                password = signUpPasswordInput,
                                                                email = cleanEmail
                                                            ).fold(
                                                                onSuccess = { user ->
                                                                    isSignUpSubmitting = false
                                                                    showCreateAccountDialog = false
                                                                    val session = customUserToSession(user, provider = "custom_email_otp")
                                                                    runCatching { sessionStore.saveSession(session) }
                                                                    onSupabaseAuthSuccess(session)
                                                                },
                                                                onFailure = {
                                                                    customAuthClient.verifyEmailOtp(cleanEmail, code).fold(
                                                                        onSuccess = { otpUser ->
                                                                            isSignUpSubmitting = false
                                                                            showCreateAccountDialog = false
                                                                            val session = customUserToSession(otpUser, provider = "custom_email_otp")
                                                                            runCatching { sessionStore.saveSession(session) }
                                                                            onSupabaseAuthSuccess(session)
                                                                        },
                                                                        onFailure = { err ->
                                                                            isSignUpSubmitting = false
                                                                            signUpError = err.localizedMessage ?: "OTP verification failed."
                                                                        }
                                                                    )
                                                                }
                                                            )
                                                        } else {
                                                            customAuthClient.verifyEmailOtp(cleanEmail, code).fold(
                                                                onSuccess = { otpUser ->
                                                                    isSignUpSubmitting = false
                                                                    showCreateAccountDialog = false
                                                                    val session = customUserToSession(otpUser, provider = "custom_email_otp")
                                                                    runCatching { sessionStore.saveSession(session) }
                                                                    onSupabaseAuthSuccess(session)
                                                                },
                                                                onFailure = { err ->
                                                                    isSignUpSubmitting = false
                                                                    signUpError = err.localizedMessage ?: "OTP verification failed."
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            .testTag("signup_email_autofill_verify_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "Auto-Fill & Verify",
                                                color = NeonMint,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                            if (signUpOtpSentPhone != null) {
                                OutlinedTextField(
                                    value = signUpOtpInput,
                                    onValueChange = { next ->
                                        signUpOtpInput = next.filter { it.isDigit() }.take(6)
                                    },
                                    label = { Text("6-Digit OTP (Optional if setting password)") },
                                    singleLine = true,
                                    enabled = !isSignUpSubmitting,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    colors = authDialogFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_email_otp_input")
                                )
                            }
                            if (!signUpOtpStatus.isNullOrBlank()) {
                                Text(
                                    text = signUpOtpStatus.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonMint
                                )
                            }
                        }
                    }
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
                    enabled = !isSignUpSubmitting && !signUpIsSendingOtp,
                    modifier = Modifier.testTag("signup_submit_button"),
                    onClick = {
                        if (signUpPasswordInput != signUpConfirmPasswordInput) {
                            signUpError = "Passwords do not match. Please re-enter carefully."
                            return@TextButton
                        }
                        isSignUpSubmitting = true
                        signUpError = null
                        scope.launch {
                            if (signUpIsMobileMode) {
                                customAuthClient.registerAccount(
                                    fullName = fullNameInput,
                                    username = usernameInput,
                                    password = signUpPasswordInput,
                                    countryCode = signUpCountry.dialCode,
                                    phoneDigits = signUpPhoneInput
                                ).fold(
                                    onSuccess = { user ->
                                        isSignUpSubmitting = false
                                        showCreateAccountDialog = false
                                        val session = customUserToSession(user, provider = "mobile_password")
                                        runCatching { sessionStore.saveSession(session) }
                                        onSupabaseAuthSuccess(session)
                                    },
                                    onFailure = { err ->
                                        isSignUpSubmitting = false
                                        signUpError = err.localizedMessage ?: "Mobile sign up failed."
                                    }
                                )
                            } else if (AppConfig.isCustomServerConfigured()) {
                                customAuthClient.registerAccount(
                                    fullName = fullNameInput,
                                    username = usernameInput,
                                    password = signUpPasswordInput,
                                    email = signUpEmailInput
                                ).fold(
                                    onSuccess = { user ->
                                        isSignUpSubmitting = false
                                        showCreateAccountDialog = false
                                        val session = customUserToSession(user, provider = "custom_password")
                                        runCatching { sessionStore.saveSession(session) }
                                        onSupabaseAuthSuccess(session)
                                    },
                                    onFailure = { customErr ->
                                        isSignUpSubmitting = false
                                        signUpError = customErr.localizedMessage ?: "Sign up failed. Please try again."
                                    }
                                )
                            } else {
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
                                            is SignUpChallenge.SupabaseOtp -> {
                                                otpVerificationType = "signup"
                                                pendingVerifyEmail = challenge.email
                                                otpCodeInput = ""
                                                verifyOtpMessage = challenge.message
                                                verifyOtpError = null
                                                resendCooldownSec = 60
                                            }
                                            is SignUpChallenge.EmailVerificationLinkSent,
                                            is SignUpChallenge.FirebaseEmailLink -> {
                                                otpVerificationType = "signup"
                                                pendingVerifyEmail = challenge.email
                                                otpCodeInput = ""
                                                verifyOtpMessage = SupabaseAuthService.SIGN_UP_OTP_SENT_MESSAGE
                                                verifyOtpError = null
                                                resendCooldownSec = 60
                                            }
                                            is SignUpChallenge.SupabaseSignedIn -> {
                                                if (onRequireFaceVerification != null) {
                                                    onRequireFaceVerification(challenge.session)
                                                } else {
                                                    inlineFaceVerifySession = challenge.session
                                                }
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
                            Text("Creating...", color = NeonMint)
                        }
                    } else {
                        Text("Create Account", color = NeonMint)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSignUpSubmitting && !signUpIsSendingOtp,
                    onClick = { showCreateAccountDialog = false },
                    modifier = Modifier.testTag("tab_login")
                ) {
                    Text("Back to Login", color = TextSecondary)
                }
            }
        )
    }

    if (showSignUpCountryPicker) {
        GlobalCountryPickerDialog(
            countries = globalCountries,
            selected = signUpCountry,
            onSelect = { chosen ->
                signUpCountry = chosen
                showSignUpCountryPicker = false
            },
            onDismiss = { showSignUpCountryPicker = false }
        )
    }

    // In-App 6-Digit Email OTP Verification Dialog with Resend Cooldown
    val verifyEmailTarget = pendingVerifyEmail
    if (verifyEmailTarget != null) {
        fun submitOtp() {
            val clean = otpCodeInput.filter { it.isDigit() }
            if (clean.length != 6) {
                verifyOtpError = "Enter all 6 digits from your email."
                return
            }
            isVerifyingOtp = true
            verifyOtpError = null
            scope.launch {
                val otpLockKey = "otp:${verifyEmailTarget.trim().lowercase()}"
                val lockState = securityManager.getLockState(otpLockKey)
                val now = System.currentTimeMillis()
                if (com.arshfaris.xflox.security.BruteForceEvaluator.isLocked(lockState, now)) {
                    isVerifyingOtp = false
                    val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                        com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(lockState, now)
                    )
                    verifyOtpError = "Too many failed OTP attempts. Locked for $rem."
                    return@launch
                }
                if (AppConfig.isCustomServerConfigured()) {
                    customAuthClient.verifyEmailOtp(verifyEmailTarget, clean).fold(
                        onSuccess = { customUser ->
                            isVerifyingOtp = false
                            pendingVerifyEmail = null
                            otpCodeInput = ""
                            deliveredEmailOtp = null
                            runCatching { securityManager.clearFailedAttempts(otpLockKey) }
                            val session = customUserToSession(customUser, provider = "custom_email_otp")
                            when (val check = securityManager.evaluateDeviceLogin(session)) {
                                is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                    errorMessage = check.message
                                }
                                else -> {
                                    runCatching { sessionStore.saveSession(session) }
                                    onSupabaseAuthSuccess(session)
                                }
                            }
                        },
                        onFailure = { err ->
                            isVerifyingOtp = false
                            val (nextLock, justLocked) = securityManager.recordFailedAttempt(otpLockKey, "OTP")
                            verifyOtpError = if (justLocked) {
                                val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                                    com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(nextLock, System.currentTimeMillis())
                                )
                                "Too many wrong codes. OTP verification locked for $rem."
                            } else {
                                val left = (com.arshfaris.xflox.security.BruteForceEvaluator.MAX_FAILED_ATTEMPTS - nextLock.failedAttempts).coerceAtLeast(0)
                                val base = err.localizedMessage ?: "Invalid or expired 6-digit code."
                                "$base ($left attempt${if (left == 1) "" else "s"} left)"
                            }
                        }
                    )
                } else {
                    supabaseAuth.verifyEmailOtp(
                        email = verifyEmailTarget,
                        token = clean,
                        type = otpVerificationType
                    ).fold(
                        onSuccess = { verifiedSession ->
                            isVerifyingOtp = false
                            pendingVerifyEmail = null
                            otpCodeInput = ""
                            runCatching { securityManager.clearFailedAttempts(otpLockKey) }
                            if (otpVerificationType == "email") {
                                when (val check = securityManager.evaluateDeviceLogin(verifiedSession)) {
                                    is com.arshfaris.xflox.security.DeviceLoginCheckResult.Frozen -> {
                                        runCatching { supabaseAuth.signOut(verifiedSession.accessToken) }
                                        errorMessage = check.message
                                    }
                                    else -> {
                                        val onboarding = supabaseAuth.fetchProfileOnboardingStatus(verifiedSession)
                                        if (onboarding.needsUsernameSetup) {
                                            pendingOnboardingSession = verifiedSession.copy(
                                                fullName = onboarding.existingDisplayName.ifBlank { verifiedSession.fullName },
                                                avatarUrl = onboarding.existingPhotoUrl.ifBlank { verifiedSession.avatarUrl }
                                            )
                                        } else {
                                            val resolved = verifiedSession.copy(
                                                fullName = onboarding.existingDisplayName.ifBlank { verifiedSession.fullName },
                                                username = onboarding.existingUsername.ifBlank { verifiedSession.username },
                                                avatarUrl = onboarding.existingPhotoUrl.ifBlank { verifiedSession.avatarUrl },
                                                hasExplicitUsername = true
                                            )
                                            runCatching { sessionStore.saveSession(resolved) }
                                            runCatching { supabaseAuth.syncUserProfileToSupabase(resolved) }
                                            onSupabaseAuthSuccess(resolved)
                                        }
                                    }
                                }
                            } else if (onRequireFaceVerification != null) {
                                onRequireFaceVerification(verifiedSession)
                            } else {
                                inlineFaceVerifySession = verifiedSession
                            }
                        },
                        onFailure = { err ->
                            isVerifyingOtp = false
                            val (nextLock, justLocked) = securityManager.recordFailedAttempt(otpLockKey, "OTP")
                            verifyOtpError = if (justLocked) {
                                val rem = com.arshfaris.xflox.security.BruteForceEvaluator.formatRemainingTime(
                                    com.arshfaris.xflox.security.BruteForceEvaluator.remainingLockMs(nextLock, System.currentTimeMillis())
                                )
                                "Too many wrong codes. OTP verification locked for $rem."
                            } else {
                                val left = (com.arshfaris.xflox.security.BruteForceEvaluator.MAX_FAILED_ATTEMPTS - nextLock.failedAttempts).coerceAtLeast(0)
                                val base = err.localizedMessage ?: "Invalid or expired 6-digit code."
                                "$base ($left attempt${if (left == 1) "" else "s"} left)"
                            }
                        }
                    )
                }
            }
        }

        AlertDialog(
            onDismissRequest = {
                if (!isVerifyingOtp && !isResendingOtp) {
                    pendingVerifyEmail = null
                    verifyOtpError = null
                }
            },
            containerColor = GlassSurfaceElevated,
            title = {
                Text(
                    text = "Enter 6-Digit Code",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = true)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = verifyOtpMessage ?: SupabaseAuthService.SIGN_UP_OTP_SENT_MESSAGE,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sent to: $verifyEmailTarget",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (!deliveredEmailOtp.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Instant In-App OTP",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = deliveredEmailOtp.orEmpty(),
                                    color = NeonCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    letterSpacing = 2.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonMint.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !isVerifyingOtp) {
                                        val code = deliveredEmailOtp.orEmpty()
                                        if (code.length == 6) {
                                            otpCodeInput = code
                                            submitOtp()
                                        }
                                    }
                                    .testTag("email_otp_autofill_verify_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Auto-Fill & Verify",
                                        color = NeonMint,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Sleek 6-digit glass OTP input boxes
                    BasicTextField(
                        value = otpCodeInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(6)
                            otpCodeInput = digits
                            verifyOtpError = null
                        },
                        enabled = !isVerifyingOtp,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        cursorBrush = SolidColor(NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input"),
                        decorationBox = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(6) { index ->
                                    val ch = otpCodeInput.getOrNull(index)?.toString().orEmpty()
                                    val isFocusedSlot = index == otpCodeInput.length.coerceAtMost(5)
                                    val borderColor = when {
                                        !verifyOtpError.isNullOrBlank() -> Color(0xFFFF6B8A)
                                        ch.isNotEmpty() -> NeonCyan
                                        isFocusedSlot -> NeonMint
                                        else -> GlassBorderLight
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp)
                                            .background(
                                                color = if (ch.isNotEmpty()) {
                                                    NeonCyan.copy(alpha = 0.14f)
                                                } else {
                                                    GlassSurface.copy(alpha = 0.65f)
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                width = if (isFocusedSlot || ch.isNotEmpty()) 1.5.dp else 1.dp,
                                                color = borderColor,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ch,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp
                                            ),
                                            color = TextPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    )

                    if (!verifyOtpError.isNullOrBlank()) {
                        Text(
                            text = verifyOtpError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Working Resend OTP row with live cooldown timer
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(
                            1.dp,
                            if (resendCooldownSec == 0) NeonCyan.copy(alpha = 0.45f) else GlassBorderLight
                        )
                    ) {
                        TextButton(
                            enabled = resendCooldownSec == 0 && !isResendingOtp && !isVerifyingOtp,
                            modifier = Modifier.testTag("resend_otp_button"),
                            onClick = {
                                isResendingOtp = true
                                verifyOtpError = null
                                scope.launch {
                                    if (AppConfig.isCustomServerConfigured()) {
                                        otpSocket.subscribeOtp(verifyEmailTarget)
                                        customAuthClient.sendEmailOtp(verifyEmailTarget).fold(
                                            onSuccess = { dispatched ->
                                                isResendingOtp = false
                                                verifyOtpMessage = dispatched.message
                                                resendCooldownSec = 30
                                            },
                                            onFailure = { err ->
                                                isResendingOtp = false
                                                verifyOtpError = err.localizedMessage ?: "Failed to resend OTP."
                                            }
                                        )
                                    } else {
                                        val resendResult = if (otpVerificationType == "email") {
                                            supabaseAuth.sendPasswordlessOtp(verifyEmailTarget)
                                        } else {
                                            supabaseAuth.resendEmailOtp(verifyEmailTarget)
                                        }
                                        resendResult.fold(
                                            onSuccess = { msg ->
                                                isResendingOtp = false
                                                verifyOtpMessage = msg
                                                resendCooldownSec = 60
                                            },
                                            onFailure = { err ->
                                                isResendingOtp = false
                                                verifyOtpError = err.localizedMessage ?: "Failed to resend OTP."
                                            }
                                        )
                                    }
                                }
                            }
                        ) {
                            if (isResendingOtp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sending OTP...", color = NeonCyan, fontSize = 12.sp)
                                }
                            } else if (resendCooldownSec > 0) {
                                Text(
                                    text = "Resend OTP in ${resendCooldownSec}s",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            } else {
                                Text(
                                    text = "Resend OTP",
                                    color = NeonCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isVerifyingOtp && !isResendingOtp && otpCodeInput.length == 6,
                    modifier = Modifier.testTag("verify_otp_submit_button"),
                    onClick = { submitOtp() }
                ) {
                    if (isVerifyingOtp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = NeonMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying...", color = NeonMint)
                        }
                    } else {
                        Text("Verify & Continue", color = NeonMint, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isVerifyingOtp && !isResendingOtp,
                    onClick = {
                        pendingVerifyEmail = null
                        verifyOtpError = null
                    }
                ) {
                    Text("Back", color = TextSecondary)
                }
            }
        )
    }

    // Fallback inline Face Verification when AuthScreen is rendered standalone
    val activeInlineFaceSession = inlineFaceVerifySession
    if (activeInlineFaceSession != null && onRequireFaceVerification == null) {
        FaceVerificationScreen(
            userEmail = activeInlineFaceSession.email,
            isSavingStatus = isSavingFaceStatus,
            onVerified = { snapshotPath ->
                isSavingFaceStatus = true
                scope.launch {
                    runCatching {
                        prefsStore.setFaceVerified(
                            verified = true,
                            snapshotPath = snapshotPath
                        )
                    }
                    val marked = supabaseAuth.markFaceVerified(activeInlineFaceSession)
                        .getOrElse { activeInlineFaceSession.copy(faceVerified = true) }
                    runCatching { sessionStore.saveSession(marked) }
                    runCatching { supabaseAuth.syncUserProfileToSupabase(marked, faceVerified = true) }
                    isSavingFaceStatus = false
                    inlineFaceVerifySession = null
                    onSupabaseAuthSuccess(marked)
                }
            },
            onCancel = {
                inlineFaceVerifySession = null
                infoMessage = "Complete face verification to finish activating your account."
            }
        )
    }

    // Forgot Password Dialog (Mobile Number +91 default with Instant OTP or Email)
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSendingReset && !forgotIsSendingOtp) showForgotDialog = false },
            containerColor = GlassSurfaceElevated,
            title = { Text("Reset Password", color = TextPrimary) },
            text = {
                com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = true)
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AuthModeSelectorRow(
                        isMobileMode = forgotIsMobileMode,
                        onSelectMobile = { mobileSelected ->
                            forgotIsMobileMode = mobileSelected
                            resetError = null
                            resetStatus = null
                        },
                        mobileTestTag = "forgot_mode_mobile_tab",
                        emailTestTag = "forgot_mode_email_tab",
                        enabled = !isSendingReset && !forgotIsSendingOtp
                    )
                    if (forgotIsMobileMode) {
                        Text(
                            text = "Select your country code (${forgotCountry.dialCode} default), receive a free in-app OTP, and set a new password.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassSurface.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 52.dp)
                                    .clickable(enabled = !isSendingReset && !forgotIsSendingOtp) {
                                        showForgotCountryPicker = true
                                    }
                                    .testTag("forgot_country_picker")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${forgotCountry.flag} ${forgotCountry.dialCode}",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = "Select country code",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = forgotPhoneInput,
                                onValueChange = { next ->
                                    forgotPhoneInput = next.filter { it.isDigit() }.take(15)
                                    resetError = null
                                },
                                label = { Text("Mobile Number") },
                                singleLine = true,
                                enabled = !isSendingReset && !forgotIsSendingOtp,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("forgot_mobile_input")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NeonCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(enabled = !isSendingReset && !forgotIsSendingOtp) {
                                    val digits = forgotPhoneInput.filter { it.isDigit() }
                                    if (digits.length < 4) {
                                        resetError = "Enter a valid mobile number first."
                                        return@clickable
                                    }
                                    customAuthClient.normalizePhone(forgotCountry.dialCode, digits)?.let { (_, full) ->
                                        otpSocket.subscribeOtp(full)
                                    }
                                    forgotIsSendingOtp = true
                                    resetError = null
                                    resetStatus = null
                                    scope.launch {
                                        customAuthClient.sendMobileOtp(forgotCountry.dialCode, digits).fold(
                                            onSuccess = { dispatched ->
                                                forgotIsSendingOtp = false
                                                forgotOtpSentPhone = dispatched.fullPhone
                                                resetStatus = "OTP ready for ${dispatched.fullPhone}"
                                            },
                                            onFailure = { err ->
                                                forgotIsSendingOtp = false
                                                resetError = err.localizedMessage ?: "Failed to send OTP."
                                            }
                                        )
                                    }
                                }
                                .testTag("forgot_send_otp_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (forgotIsSendingOtp) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sending Free OTP...", color = NeonCyan, fontSize = 12.5.sp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sms,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (forgotOtpSentPhone == null) "Send Free In-App OTP" else "Resend Free In-App OTP",
                                        color = NeonCyan,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }

                        if (!forgotDeliveredOtp.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonCyan.copy(alpha = 0.14f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Instant In-App OTP",
                                        color = TextSecondary,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = forgotDeliveredOtp.orEmpty(),
                                        color = NeonCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        letterSpacing = 2.sp
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonMint.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable(enabled = !isSendingReset) {
                                            val code = forgotDeliveredOtp.orEmpty()
                                            if (code.length == 6) {
                                                forgotOtpInput = code
                                            }
                                        }
                                        .testTag("forgot_autofill_otp_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = "Auto-Fill",
                                            color = NeonMint,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (forgotOtpSentPhone != null) {
                            OutlinedTextField(
                                value = forgotOtpInput,
                                onValueChange = { next ->
                                    forgotOtpInput = next.filter { it.isDigit() }.take(6)
                                    resetError = null
                                },
                                label = { Text("6-Digit OTP") },
                                singleLine = true,
                                enabled = !isSendingReset,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_otp_input")
                            )
                            OutlinedTextField(
                                value = forgotNewPassword,
                                onValueChange = {
                                    forgotNewPassword = it
                                    resetError = null
                                },
                                label = { Text("New Password") },
                                singleLine = true,
                                enabled = !isSendingReset,
                                visualTransformation = if (forgotPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { forgotPasswordVisible = !forgotPasswordVisible },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (forgotPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = "Toggle password visibility",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_new_password_input")
                            )
                            OutlinedTextField(
                                value = forgotConfirmPassword,
                                onValueChange = {
                                    forgotConfirmPassword = it
                                    resetError = null
                                },
                                label = { Text("Confirm Password") },
                                singleLine = true,
                                enabled = !isSendingReset,
                                visualTransformation = if (forgotPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = authDialogFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("forgot_confirm_password_input")
                            )
                        }
                    } else {
                        Text(
                            text = if (AppConfig.isCustomServerConfigured()) {
                                "Enter your registered email address, receive a free in-app 6-digit OTP, and set a new password."
                            } else {
                                "Enter your registered email address. We'll send a direct link to set a new password."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = {
                                resetEmail = it
                                resetError = null
                            },
                            label = { Text("Registered Email") },
                            placeholder = {
                                Text("name@gmail.com", color = TextSecondary.copy(alpha = 0.6f))
                            },
                            singleLine = true,
                            enabled = !isSendingReset && !forgotIsSendingOtp && !resetLinkSent,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = authDialogFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_email_input")
                        )
                        if (AppConfig.isCustomServerConfigured()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !isSendingReset && !forgotIsSendingOtp) {
                                        val cleanEmail = resetEmail.trim().lowercase()
                                        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                            resetError = "Enter a valid registered email address first."
                                            return@clickable
                                        }
                                        otpSocket.subscribeOtp(cleanEmail)
                                        forgotIsSendingOtp = true
                                        resetError = null
                                        resetStatus = null
                                        scope.launch {
                                            customAuthClient.sendEmailOtp(cleanEmail).fold(
                                                onSuccess = { dispatched ->
                                                    forgotIsSendingOtp = false
                                                    forgotOtpSentPhone = dispatched.email
                                                    resetStatus = "OTP ready for ${dispatched.email}"
                                                },
                                                onFailure = { err ->
                                                    forgotIsSendingOtp = false
                                                    resetError = err.localizedMessage ?: "Failed to send OTP."
                                                }
                                            )
                                        }
                                    }
                                    .testTag("forgot_email_send_otp_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (forgotIsSendingOtp) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = NeonCyan
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sending Free OTP...", color = NeonCyan, fontSize = 12.5.sp)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Sms,
                                            contentDescription = null,
                                            tint = NeonCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (forgotOtpSentPhone == null) "Send Free In-App OTP" else "Resend Free In-App OTP",
                                            color = NeonCyan,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }

                            if (!forgotDeliveredOtp.isNullOrBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonCyan.copy(alpha = 0.14f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Instant In-App OTP",
                                            color = TextSecondary,
                                            fontSize = 10.sp
                                        )
                                        Text(
                                            text = forgotDeliveredOtp.orEmpty(),
                                            color = NeonCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = NeonMint.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable(enabled = !isSendingReset) {
                                                val code = forgotDeliveredOtp.orEmpty()
                                                if (code.length == 6) {
                                                    forgotOtpInput = code
                                                }
                                            }
                                            .testTag("forgot_email_autofill_otp_button")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "Auto-Fill",
                                                color = NeonMint,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (forgotOtpSentPhone != null) {
                                OutlinedTextField(
                                    value = forgotOtpInput,
                                    onValueChange = { next ->
                                        forgotOtpInput = next.filter { it.isDigit() }.take(6)
                                        resetError = null
                                    },
                                    label = { Text("6-Digit OTP") },
                                    singleLine = true,
                                    enabled = !isSendingReset,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    colors = authDialogFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("forgot_email_otp_input")
                                )
                                OutlinedTextField(
                                    value = forgotNewPassword,
                                    onValueChange = {
                                        forgotNewPassword = it
                                        resetError = null
                                    },
                                    label = { Text("New Password") },
                                    singleLine = true,
                                    enabled = !isSendingReset,
                                    visualTransformation = if (forgotPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { forgotPasswordVisible = !forgotPasswordVisible },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (forgotPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = "Toggle password visibility",
                                                tint = TextSecondary
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    colors = authDialogFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("forgot_email_new_password_input")
                                )
                                OutlinedTextField(
                                    value = forgotConfirmPassword,
                                    onValueChange = {
                                        forgotConfirmPassword = it
                                        resetError = null
                                    },
                                    label = { Text("Confirm Password") },
                                    singleLine = true,
                                    enabled = !isSendingReset,
                                    visualTransformation = if (forgotPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    colors = authDialogFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("forgot_email_confirm_password_input")
                                )
                            }
                        }
                    }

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
                    enabled = !isSendingReset && !forgotIsSendingOtp,
                    modifier = Modifier.testTag(
                        if (forgotIsMobileMode) "forgot_reset_submit_button" else "send_reset_link_button"
                    ),
                    onClick = {
                        if (forgotIsMobileMode) {
                            val digits = forgotPhoneInput.filter { it.isDigit() }
                            if (forgotOtpSentPhone == null) {
                                if (digits.length < 4) {
                                    resetError = "Enter a valid mobile number first."
                                    return@TextButton
                                }
                                customAuthClient.normalizePhone(forgotCountry.dialCode, digits)?.let { (_, full) ->
                                    otpSocket.subscribeOtp(full)
                                }
                                forgotIsSendingOtp = true
                                resetError = null
                                resetStatus = null
                                scope.launch {
                                    customAuthClient.sendMobileOtp(forgotCountry.dialCode, digits).fold(
                                        onSuccess = { dispatched ->
                                            forgotIsSendingOtp = false
                                            forgotOtpSentPhone = dispatched.fullPhone
                                            resetStatus = "OTP ready for ${dispatched.fullPhone}"
                                        },
                                        onFailure = { err ->
                                            forgotIsSendingOtp = false
                                            resetError = err.localizedMessage ?: "Failed to send OTP."
                                        }
                                    )
                                }
                                return@TextButton
                            }
                            if (forgotNewPassword.length < 6) {
                                resetError = "New password must be at least 6 characters."
                                return@TextButton
                            }
                            if (forgotNewPassword != forgotConfirmPassword) {
                                resetError = "Passwords do not match."
                                return@TextButton
                            }
                            isSendingReset = true
                            resetError = null
                            scope.launch {
                                customAuthClient.resetPasswordUnified(
                                    countryCode = forgotCountry.dialCode,
                                    phoneDigits = digits,
                                    otp = forgotOtpInput,
                                    newPassword = forgotNewPassword
                                ).fold(
                                    onSuccess = { msg ->
                                        isSendingReset = false
                                        showForgotDialog = false
                                        errorMessage = null
                                        infoMessage = msg
                                    },
                                    onFailure = { err ->
                                        isSendingReset = false
                                        resetError = err.localizedMessage ?: "Password reset failed."
                                    }
                                )
                            }
                        } else if (AppConfig.isCustomServerConfigured()) {
                            val cleanEmail = resetEmail.trim().lowercase()
                            if (forgotOtpSentPhone == null) {
                                if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
                                    resetError = "Enter a valid registered email address."
                                    return@TextButton
                                }
                                otpSocket.subscribeOtp(cleanEmail)
                                forgotIsSendingOtp = true
                                resetError = null
                                resetStatus = null
                                scope.launch {
                                    customAuthClient.sendEmailOtp(cleanEmail).fold(
                                        onSuccess = { dispatched ->
                                            forgotIsSendingOtp = false
                                            forgotOtpSentPhone = dispatched.email
                                            resetStatus = "OTP ready for ${dispatched.email}"
                                        },
                                        onFailure = { err ->
                                            forgotIsSendingOtp = false
                                            resetError = err.localizedMessage ?: "Failed to send OTP."
                                        }
                                    )
                                }
                                return@TextButton
                            }
                            if (forgotNewPassword.length < 6) {
                                resetError = "New password must be at least 6 characters."
                                return@TextButton
                            }
                            if (forgotNewPassword != forgotConfirmPassword) {
                                resetError = "Passwords do not match."
                                return@TextButton
                            }
                            isSendingReset = true
                            resetError = null
                            scope.launch {
                                customAuthClient.resetPasswordUnified(
                                    email = cleanEmail,
                                    otp = forgotOtpInput,
                                    newPassword = forgotNewPassword
                                ).fold(
                                    onSuccess = { msg ->
                                        isSendingReset = false
                                        showForgotDialog = false
                                        errorMessage = null
                                        infoMessage = msg
                                    },
                                    onFailure = { err ->
                                        isSendingReset = false
                                        resetError = err.localizedMessage ?: "Password reset failed."
                                    }
                                )
                            }
                        } else {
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
                            Text("Updating...", color = NeonMint)
                        }
                    } else {
                        Text(
                            text = when {
                                forgotIsMobileMode && forgotOtpSentPhone == null -> "Send OTP"
                                forgotIsMobileMode -> "Reset Password"
                                AppConfig.isCustomServerConfigured() && forgotOtpSentPhone == null -> "Send OTP"
                                AppConfig.isCustomServerConfigured() -> "Reset Password"
                                resetLinkSent -> "Done"
                                else -> "Send Reset Link"
                            },
                            color = NeonMint
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSendingReset && !forgotIsSendingOtp,
                    onClick = { showForgotDialog = false }
                ) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showForgotCountryPicker) {
        GlobalCountryPickerDialog(
            countries = globalCountries,
            selected = forgotCountry,
            onSelect = { chosen ->
                forgotCountry = chosen
                showForgotCountryPicker = false
            },
            onDismiss = { showForgotCountryPicker = false }
        )
    }

    if (showMobileOtpDialog) {
        MobileOtpAuthDialog(
            initialResetMode = mobileOtpResetMode,
            initialCountry = prefillMobileCountry,
            initialPhoneDigits = prefillMobileDigits,
            autoSendOnOpen = prefillMobileAutoSend,
            onAuthenticated = { user ->
                showMobileOtpDialog = false
                val session = customUserToSession(user, provider = "mobile_otp")
                scope.launch {
                    runCatching { sessionStore.saveSession(session) }
                }
                onSupabaseAuthSuccess(session)
            },
            onPasswordResetSuccess = { msg ->
                showMobileOtpDialog = false
                errorMessage = null
                infoMessage = msg
            },
            onDismiss = { showMobileOtpDialog = false }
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
                com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = true)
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

    // Passwordless Email OTP Input Dialog ("Continue with Email Code (No Password)")
    if (showPasswordlessEmailDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSendingPasswordlessCode) showPasswordlessEmailDialog = false
            },
            containerColor = GlassSurfaceElevated,
            title = {
                Text("Continue with Email Code", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                com.arshfaris.xflox.security.ProtectScreenFromCapture(enabled = true)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your email to receive a 6-digit login code. No password needed — new users are automatically created.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = passwordlessEmailInput,
                        onValueChange = {
                            passwordlessEmailInput = it
                            passwordlessEmailError = null
                        },
                        label = { Text("Email Address") },
                        placeholder = {
                            Text("name@gmail.com", color = TextSecondary.copy(alpha = 0.6f))
                        },
                        singleLine = true,
                        enabled = !isSendingPasswordlessCode,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authDialogFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("passwordless_email_input")
                    )
                    if (!passwordlessEmailError.isNullOrBlank()) {
                        Text(
                            text = passwordlessEmailError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFF6B8A)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSendingPasswordlessCode,
                    modifier = Modifier.testTag("send_passwordless_code_button"),
                    onClick = {
                        isSendingPasswordlessCode = true
                        passwordlessEmailError = null
                        val cleanTarget = passwordlessEmailInput.trim().lowercase()
                        scope.launch {
                            if (AppConfig.isCustomServerConfigured()) {
                                otpSocket.subscribeOtp(cleanTarget)
                                customAuthClient.sendEmailOtp(cleanTarget).fold(
                                    onSuccess = { dispatched ->
                                        isSendingPasswordlessCode = false
                                        showPasswordlessEmailDialog = false
                                        otpVerificationType = "email"
                                        pendingVerifyEmail = dispatched.email
                                        otpCodeInput = ""
                                        verifyOtpMessage = dispatched.message
                                        verifyOtpError = null
                                        resendCooldownSec = 30
                                    },
                                    onFailure = { err ->
                                        isSendingPasswordlessCode = false
                                        passwordlessEmailError = err.localizedMessage ?: "Enter a valid email address."
                                    }
                                )
                            } else {
                                supabaseAuth.sendPasswordlessOtp(passwordlessEmailInput).fold(
                                    onSuccess = { msg ->
                                        isSendingPasswordlessCode = false
                                        showPasswordlessEmailDialog = false
                                        otpVerificationType = "email"
                                        pendingVerifyEmail = cleanTarget
                                        otpCodeInput = ""
                                        verifyOtpMessage = msg
                                        verifyOtpError = null
                                        resendCooldownSec = 60
                                    },
                                    onFailure = { err ->
                                        isSendingPasswordlessCode = false
                                        passwordlessEmailError = err.localizedMessage ?: "Enter a valid email address."
                                    }
                                )
                            }
                        }
                    }
                ) {
                    if (isSendingPasswordlessCode) {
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
                        Text("Send 6-Digit Code", color = NeonMint, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSendingPasswordlessCode,
                    onClick = { showPasswordlessEmailDialog = false }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Smart Profile Setup onboarding dialog for passwordless Email OTP / Google users without username
    val onboardingTarget = pendingOnboardingSession
    if (onboardingTarget != null) {
        CompleteProfileOnboardingDialog(
            session = onboardingTarget,
            onCompleted = { updatedSession ->
                pendingOnboardingSession = null
                scope.launch {
                    runCatching { sessionStore.saveSession(updatedSession) }
                    onSupabaseAuthSuccess(updatedSession)
                }
            },
            onCancel = {
                pendingOnboardingSession = null
                scope.launch {
                    runCatching { supabaseAuth.signOut(onboardingTarget.accessToken) }
                    runCatching { sessionStore.clearSession() }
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
    onMobilePasswordLogin: ((countryCode: String, phoneDigits: String, password: String) -> Unit)? = null,
    onSendFreeMobileOtp: ((country: CountryDialOption, phoneDigits: String) -> Unit)? = null,
    onCreateAccountClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onPasswordlessOtpClick: () -> Unit = {},
    onMobileOtpClick: () -> Unit = {},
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
        onMobilePasswordLogin = onMobilePasswordLogin,
        onSendFreeMobileOtp = onSendFreeMobileOtp,
        onBiometricClick = onBiometricClick,
        onCreateAccountClick = onCreateAccountClick,
        onForgotPasswordClick = onForgotPasswordClick,
        onPasswordlessOtpClick = onPasswordlessOtpClick,
        onMobileOtpClick = onMobileOtpClick,
        isLoading = isLoading,
        isBiometricScanning = isBiometricScanning,
        errorMessage = errorMessage,
        infoMessage = infoMessage
    )
}

@Composable
private fun AuthModeSelectorRow(
    isMobileMode: Boolean,
    onSelectMobile: (Boolean) -> Unit,
    mobileTestTag: String,
    emailTestTag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlassSurface.copy(alpha = 0.72f))
            .border(1.dp, GlassBorderLight, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isMobileMode) NeonCyan.copy(alpha = 0.22f) else Color.Transparent,
            border = if (isMobileMode) BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)) else null,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(enabled = enabled) { onSelectMobile(true) }
                .testTag(mobileTestTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = "Mobile Number mode",
                    tint = if (isMobileMode) NeonCyan else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mobile Number",
                    color = if (isMobileMode) TextPrimary else TextSecondary,
                    fontWeight = if (isMobileMode) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (!isMobileMode) NeonCyan.copy(alpha = 0.22f) else Color.Transparent,
            border = if (!isMobileMode) BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)) else null,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(enabled = enabled) { onSelectMobile(false) }
                .testTag(emailTestTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = "Email mode",
                    tint = if (!isMobileMode) NeonCyan else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Email",
                    color = if (!isMobileMode) TextPrimary else TextSecondary,
                    fontWeight = if (!isMobileMode) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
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
