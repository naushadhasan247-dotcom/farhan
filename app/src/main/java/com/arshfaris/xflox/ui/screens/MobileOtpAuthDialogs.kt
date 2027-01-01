package com.arshfaris.xflox.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.data.CountryDialOption
import com.arshfaris.xflox.data.CustomMobileAuthUser
import com.arshfaris.xflox.data.CustomServerAuthClient
import com.arshfaris.xflox.data.OtpLockedException
import com.arshfaris.xflox.ui.theme.GlassBorderLight
import com.arshfaris.xflox.ui.theme.GlassSurface
import com.arshfaris.xflox.ui.theme.GlassSurfaceElevated
import com.arshfaris.xflox.ui.theme.NeonCyan
import com.arshfaris.xflox.ui.theme.NeonDanger
import com.arshfaris.xflox.ui.theme.NeonMagenta
import com.arshfaris.xflox.ui.theme.NeonMint
import com.arshfaris.xflox.ui.theme.TextPrimary
import com.arshfaris.xflox.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Global Mobile Number Login, Instant In-App OTP Verification, and
 * Mobile Number Forgot Password / Reset Password flow backed by BuildConfig.CUSTOM_SERVER_URL
 * with the OTP read from the send response, a top notification banner and one-tap Auto-Fill.
 */
@Composable
fun MobileOtpAuthDialog(
    initialResetMode: Boolean = false,
    initialCountry: CountryDialOption = CustomServerAuthClient.DEFAULT_COUNTRY,
    initialPhoneDigits: String = "",
    autoSendOnOpen: Boolean = false,
    onAuthenticated: (CustomMobileAuthUser) -> Unit,
    onPasswordResetSuccess: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val client = remember { CustomServerAuthClient() }

    var isResetMode by remember { mutableStateOf(initialResetMode) }
    var countries by remember { mutableStateOf(CustomServerAuthClient.GLOBAL_COUNTRIES) }
    var selectedCountry by remember { mutableStateOf(initialCountry) }
    var showCountryPicker by remember { mutableStateOf(false) }

    var phoneInput by remember { mutableStateOf(initialPhoneDigits.filter { it.isDigit() }.take(15)) }
    var otpInput by remember { mutableStateOf("") }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }

    var otpSentForPhone by remember { mutableStateOf<String?>(null) }
    var deliveredOtpCode by remember { mutableStateOf<String?>(null) }
    var resendCooldownSec by remember { mutableIntStateOf(0) }
    var isWorking by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var bannerOtp by remember { mutableStateOf<String?>(null) }
    var bannerId by remember { mutableIntStateOf(0) }

    // Auto-dismiss the notification banner after 15 seconds
    LaunchedEffect(bannerId) {
        if (bannerOtp != null) {
            delay(15_000L)
            bannerOtp = null
        }
    }

    LaunchedEffect(Unit) {
        val remote = client.fetchCountries()
        if (remote.isNotEmpty()) {
            countries = remote
        }
    }

    LaunchedEffect(resendCooldownSec) {
        if (resendCooldownSec > 0) {
            delay(1000L)
            resendCooldownSec -= 1
        }
    }

    fun sendOtp() {
        val digits = phoneInput.filter { it.isDigit() }
        if (digits.length < 4) {
            errorText = "Enter a valid mobile number."
            return
        }
        isWorking = true
        errorText = null
        statusText = null
        bannerOtp = null
        scope.launch {
            client.sendMobileOtp(selectedCountry.dialCode, digits).fold(
                onSuccess = { dispatched ->
                    isWorking = false
                    otpSentForPhone = dispatched.fullPhone
                    resendCooldownSec = CustomServerAuthClient.RESEND_COOLDOWN_SECONDS
                    otpInput = ""
                    deliveredOtpCode = dispatched.otp
                    bannerOtp = dispatched.otp
                    bannerId += 1
                    statusText = "6-digit OTP ready for ${dispatched.fullPhone}"
                },
                onFailure = { err ->
                    isWorking = false
                    errorText = err.localizedMessage ?: "Unable to send OTP right now."
                }
            )
        }
    }

    LaunchedEffect(autoSendOnOpen) {
        if (autoSendOnOpen && phoneInput.length >= 4 && otpSentForPhone == null) {
            sendOtp()
        }
    }

    fun clearLockedOtp(err: Throwable) {
        if (err is OtpLockedException) {
            otpInput = ""
            deliveredOtpCode = null
            bannerOtp = null
            statusText = null
        }
    }

    fun submitVerification() {
        val digits = phoneInput.filter { it.isDigit() }
        val cleanOtp = otpInput.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            errorText = "Enter the 6-digit OTP code."
            return
        }
        bannerOtp = null
        if (isResetMode) {
            if (newPasswordInput.length < 6) {
                errorText = "New password must be at least 6 characters."
                return
            }
            if (newPasswordInput != confirmPasswordInput) {
                errorText = "Passwords do not match."
                return
            }
            isWorking = true
            errorText = null
            scope.launch {
                client.resetPasswordWithMobileOtp(
                    countryCode = selectedCountry.dialCode,
                    phone = digits,
                    otp = cleanOtp,
                    newPassword = newPasswordInput
                ).fold(
                    onSuccess = { msg ->
                        isWorking = false
                        onPasswordResetSuccess(msg)
                    },
                    onFailure = { err ->
                        isWorking = false
                        errorText = err.localizedMessage ?: "Password reset failed."
                        clearLockedOtp(err)
                    }
                )
            }
        } else {
            isWorking = true
            errorText = null
            scope.launch {
                client.verifyMobileOtp(
                    countryCode = selectedCountry.dialCode,
                    phone = digits,
                    otp = cleanOtp
                ).fold(
                    onSuccess = { user ->
                        isWorking = false
                        onAuthenticated(user)
                    },
                    onFailure = { err ->
                        isWorking = false
                        errorText = err.localizedMessage ?: "Verification failed."
                        clearLockedOtp(err)
                    }
                )
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonCyan,
        unfocusedBorderColor = GlassBorderLight,
        focusedContainerColor = GlassSurface.copy(alpha = 0.72f),
        unfocusedContainerColor = GlassSurface.copy(alpha = 0.52f),
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        containerColor = GlassSurfaceElevated,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isResetMode) "Reset by Mobile" else "Mobile Sign-In",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    enabled = !isWorking,
                    onClick = {
                        isResetMode = !isResetMode
                        errorText = null
                        statusText = null
                    },
                    modifier = Modifier.testTag("mobile_otp_mode_toggle")
                ) {
                    Text(
                        text = if (isResetMode) "Sign In" else "Reset Password",
                        color = NeonCyan,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isResetMode) {
                        "Select your country code, verify with OTP, and set a new password."
                    } else {
                        "Enter your mobile number with country code to receive an instant OTP."
                    },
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
                            .heightIn(min = 52.dp)
                            .clickable(enabled = !isWorking) { showCountryPicker = true }
                            .testTag("country_code_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedCountry.flag} ${selectedCountry.dialCode}",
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
                        value = phoneInput,
                        onValueChange = { next ->
                            phoneInput = next.filter { it.isDigit() }.take(15)
                            errorText = null
                        },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        enabled = !isWorking,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mobile_phone_input")
                    )
                }

                if (otpSentForPhone != null) {
                    if (!deliveredOtpCode.isNullOrBlank()) {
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
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = deliveredOtpCode.orEmpty(),
                                    color = NeonCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    letterSpacing = 2.5.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonMint.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clickable(enabled = !isWorking) {
                                        val code = deliveredOtpCode.orEmpty()
                                        if (code.length == 6) {
                                            otpInput = code
                                            if (!isResetMode) {
                                                submitVerification()
                                            }
                                        }
                                    }
                                    .testTag("mobile_otp_autofill_verify_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (isResetMode) "Auto-Fill" else "Auto-Fill & Verify",
                                        color = NeonMint,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { next ->
                            otpInput = next.filter { it.isDigit() }.take(6)
                            errorText = null
                        },
                        label = { Text("6-Digit OTP") },
                        singleLine = true,
                        enabled = !isWorking,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mobile_otp_code_input")
                    )

                    if (isResetMode) {
                        OutlinedTextField(
                            value = newPasswordInput,
                            onValueChange = {
                                newPasswordInput = it
                                errorText = null
                            },
                            label = { Text("New Password") },
                            singleLine = true,
                            enabled = !isWorking,
                            visualTransformation = if (newPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                    Icon(
                                        imageVector = if (newPasswordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = "Toggle password visibility",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mobile_reset_new_password_input")
                        )

                        OutlinedTextField(
                            value = confirmPasswordInput,
                            onValueChange = {
                                confirmPasswordInput = it
                                errorText = null
                            },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            enabled = !isWorking,
                            visualTransformation = if (newPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mobile_reset_confirm_password_input")
                        )
                    }

                    TextButton(
                        enabled = resendCooldownSec == 0 && !isWorking,
                        onClick = { sendOtp() },
                        modifier = Modifier.testTag("mobile_otp_resend_button")
                    ) {
                        Text(
                            text = if (resendCooldownSec > 0) "Resend OTP in ${resendCooldownSec}s" else "Resend OTP",
                            color = if (resendCooldownSec == 0) NeonCyan else TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                if (!statusText.isNullOrBlank()) {
                    Text(
                        text = statusText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonMint
                    )
                }
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonDanger
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isWorking,
                onClick = {
                    if (otpSentForPhone == null) sendOtp() else submitVerification()
                },
                modifier = Modifier.testTag("mobile_otp_submit_button")
            ) {
                if (isWorking) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Please wait…", color = NeonCyan)
                    }
                } else {
                    Text(
                        text = when {
                            otpSentForPhone == null -> "Send OTP"
                            isResetMode -> "Reset Password"
                            else -> "Verify & Sign In"
                        },
                        color = NeonMint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isWorking,
                onClick = onDismiss
            ) {
                Text("Close", color = TextSecondary)
            }
        }
    )

    bannerOtp?.let { code ->
        key(bannerId) {
            OtpNotificationBanner(
                otp = code,
                onAutoFill = {
                    otpInput = code
                    errorText = null
                    bannerOtp = null
                    if (!isResetMode && !isWorking) submitVerification()
                },
                onCopied = { statusText = "OTP copied to clipboard" }
            )
        }
    }

    if (showCountryPicker) {
        GlobalCountryPickerDialog(
            countries = countries,
            selected = selectedCountry,
            onSelect = { chosen ->
                selectedCountry = chosen
                showCountryPicker = false
            },
            onDismiss = { showCountryPicker = false }
        )
    }
}

/** Android-style heads-up notification, shown in its own window above the sign-in dialog. */
@Composable
private fun OtpNotificationBanner(
    otp: String,
    onAutoFill: () -> Unit,
    onCopied: () -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.apply {
                setGravity(Gravity.TOP)
                clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                // Not focusable: touches and the keyboard stay with the dialog underneath
                addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
                setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
                setWindowAnimations(0)
            }
        }

        val visibility = remember { MutableTransitionState(false).apply { targetState = true } }
        AnimatedVisibility(
            visibleState = visibility,
            enter = slideInVertically { -it } + fadeIn()
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = GlassSurfaceElevated.copy(alpha = 0.98f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("otp_notification_banner")
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "X Flox Security • Now",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Your verification code is $otp",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onAutoFill,
                            modifier = Modifier.testTag("otp_banner_autofill")
                        ) {
                            Text("Auto-Fill", color = NeonMint, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(otp))
                                onCopied()
                            },
                            modifier = Modifier.testTag("otp_banner_copy")
                        ) {
                            Text("Copy", color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GlobalCountryPickerDialog(
    countries: List<CountryDialOption>,
    selected: CountryDialOption,
    onSelect: (CountryDialOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(countries, query) {
        val clean = query.trim()
        if (clean.isBlank()) countries
        else countries.filter {
            it.name.contains(clean, ignoreCase = true) ||
                it.dialCode.contains(clean, ignoreCase = true) ||
                it.iso.contains(clean, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurfaceElevated,
        title = { Text("Select Country", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search country or code", color = TextSecondary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = NeonCyan
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_picker_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    items(filtered, key = { "${it.iso}_${it.dialCode}" }) { country ->
                        val isCurrent = country.iso == selected.iso && country.dialCode == selected.dialCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isCurrent) NeonCyan.copy(alpha = 0.14f) else Color.Transparent
                                )
                                .border(
                                    width = if (isCurrent) 1.dp else 0.dp,
                                    color = if (isCurrent) NeonMagenta.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelect(country) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${country.flag}  ${country.name}",
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = country.dialCode,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = GlassBorderLight.copy(alpha = 0.25f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}
