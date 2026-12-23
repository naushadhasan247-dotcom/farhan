package com.arshfaris.xflox.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arshfaris.xflox.R
import com.arshfaris.xflox.security.LocalSmartPowerSaveActive
import com.arshfaris.xflox.ui.components.TypingBubbleOverlayHost
import com.arshfaris.xflox.ui.components.drawSwimmingMiniFishSchool
import com.arshfaris.xflox.ui.components.typingLoveBubbleAnchor
import com.arshfaris.xflox.ui.theme.PlusJakartaSansFamily
import com.arshfaris.xflox.ui.theme.SpaceGroteskFamily
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val ObsidianVoid = Color(0xFF010205)
private val ObsidianDeep = Color(0xFF03050C)
private val SmokedWaterDeep = Color(0xFF060B18)
private val LiquidChrome = Color(0xFFD8E6F8)
private val LiquidSilver = Color(0xFF9EB4CE)
private val RoyalVioletEdge = Color(0xFF7B4BFF)
private val DeepAmethyst = Color(0xFF4A2898)
private val SapphireGlow = Color(0xFF6BA6FF)
private val IceDiamondWhite = Color(0xFFF6FAFF)
private val DiamondIceBlue = Color(0xFFC4DAFA)

// Exact native aspect ratio of res/drawable/xflox_sapphire_auth_plate_1797949098678.jpg (768 x 1376)
private const val PLATE_ASPECT = 768f / 1376f
private const val DECK_ANGLE_DEG = 10.4f

/**
 * Pixel-exact photorealistic obsidian, mirror-platinum, royal-sapphire, and
 * brilliant-cut diamond XFLOX Login Screen combining the ray-traced 3D crystal
 * plate, animated liquid crystal water waves & droplets, traveling perimeter
 * plasma rails, and real perspective-aligned native Compose controls.
 */
@Composable
internal fun SapphireCrystalAuthView(
    initialEmail: String = "",
    onGoogleSignIn: () -> Unit,
    onLoginClick: (email: String, password: String) -> Unit,
    onBiometricClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onLivePreviewClick: (() -> Unit)? = null,
    isLoading: Boolean = false,
    isBiometricScanning: Boolean = false,
    errorMessage: String? = null
) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }

    val isSmartPowerSave = LocalSmartPowerSaveActive.current
    val infiniteTransition = rememberInfiniteTransition(label = "sapphire_plate_sparkles")
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparklePulse"
    )
    val edgeTravelRaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "edgeTravel"
    )
    val rimBreathRaw by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rimBreath"
    )
    val waterPhaseRaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waterPhase"
    )
    val dropTravelRaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dropTravel"
    )
    val dripClockRaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dripClock"
    )
    val fishSwimClockRaw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fishSwimClock"
    )
    val glowPulse = if (isSmartPowerSave) 0.85f else sparklePulse
    val edgeTravel = if (isSmartPowerSave) 0.35f else edgeTravelRaw
    val rimBreath = if (isSmartPowerSave) 0.88f else rimBreathRaw
    val waterPhase = if (isSmartPowerSave) 0.8f else waterPhaseRaw
    val dropTravel = if (isSmartPowerSave) 0.4f else dropTravelRaw
    val dripClock = if (isSmartPowerSave) 0.55f else dripClockRaw
    val fishSwimClock = if (isSmartPowerSave) 0.38f else fishSwimClockRaw

    val signInInteraction = remember { MutableInteractionSource() }
    val signInPressed by signInInteraction.collectIsPressedAsState()
    val signInScale by animateFloatAsState(
        targetValue = if (signInPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "signInScale"
    )

    TypingBubbleOverlayHost {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to ObsidianVoid,
                        0.45f to ObsidianDeep,
                        0.82f to SmokedWaterDeep,
                        1.0f to ObsidianVoid
                    )
                )
        ) {
            // 0. Subtle dark-obsidian edge depth (zero ugly flat blue haze!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Whisper-thin amethyst shadow glow deep under the water horizon
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            RoyalVioletEdge.copy(alpha = 0.16f * rimBreath),
                            DeepAmethyst.copy(alpha = 0.08f * rimBreath),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, h * 0.92f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.50f, h * 0.92f),
                    radius = w * 0.72f
                )
                // Faint platinum ambient reflection along outer side edges matching moving rails
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            RoyalVioletEdge.copy(alpha = 0.11f * rimBreath),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = 36.dp.toPx()
                    ),
                    topLeft = Offset.Zero,
                    size = Size(36.dp.toPx(), h)
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            LiquidSilver.copy(alpha = 0.10f * rimBreath)
                        ),
                        startX = w - 36.dp.toPx(),
                        endX = w
                    ),
                    topLeft = Offset(w - 36.dp.toPx(), 0f),
                    size = Size(36.dp.toPx(), h)
                )
            }

            // FULL-WIDTH ANIMATED LIQUID OBSIDIAN & CRYSTAL WATER OCEAN (flows edge-to-edge behind footer links)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLiquidCrystalWaterOcean(
                    waterPhase = waterPhase,
                    dropTravel = dropTravel,
                    fishSwimClock = fishSwimClock,
                    rimBreath = rimBreath
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewportHeight = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = viewportHeight)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // 3D Photorealistic Crystal & Brilliant-Cut Diamond Canvas Container
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .aspectRatio(PLATE_ASPECT)
                    ) {
                        val pw = constraints.maxWidth.toFloat()
                        val ph = constraints.maxHeight.toFloat()
                        val pwDp = maxWidth
                        val phDp = maxHeight

                        // 1. Exact ray-traced 3D obsidian / platinum / sapphire / diamond background plate
                        Image(
                            painter = painterResource(id = R.drawable.xflox_sapphire_auth_plate_1797949098678),
                            contentDescription = "Xflox 3D sapphire crystal login terminal",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Seamless pitch-obsidian top & bottom melts so plate integrates invisibly
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(phDp * 0.06f)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(listOf(ObsidianVoid, Color.Transparent))
                                )
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(phDp * 0.12f)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid))
                                )
                        )

                        // Liquid water ripples & emerging crystal mist directly inside the lower XFLOX plate
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawXfloxInternalWaterRipples(
                                waterPhase = waterPhase,
                                dropTravel = dropTravel,
                                rimBreath = rimBreath
                            )
                            drawCrystalDripsAndGlassSheen(
                                dripClock = dripClock,
                                rimBreath = rimBreath
                            )
                        }

                        // Sharp diamond star glints on key ray-traced crystal vertices
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawStarSparkle(
                                center = Offset(size.width * 0.68f, size.height * 0.14f),
                                radius = 7.5.dp.toPx() * glowPulse,
                                color = IceDiamondWhite.copy(alpha = 0.92f)
                            )
                            drawStarSparkle(
                                center = Offset(size.width * 0.835f, size.height * 0.785f),
                                radius = 8.5.dp.toPx() * glowPulse,
                                color = IceDiamondWhite.copy(alpha = 0.95f)
                            )
                            drawStarSparkle(
                                center = Offset(size.width * 0.665f, size.height * 0.855f),
                                radius = 6.5.dp.toPx() * glowPulse,
                                color = LiquidChrome.copy(alpha = 0.85f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    listOf(
                                        IceDiamondWhite.copy(alpha = 0.72f * glowPulse),
                                        SapphireGlow.copy(alpha = 0.30f * glowPulse),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.295f, size.height * 0.562f),
                                    radius = 14.dp.toPx()
                                ),
                                center = Offset(size.width * 0.295f, size.height * 0.562f),
                                radius = 14.dp.toPx()
                            )
                        }

                        // 2. Rotated Header Protocol Label aligned inside top crystal channel
                        val headerW = pwDp * 0.53f
                        val headerH = phDp * 0.028f
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .size(width = headerW, height = headerH)
                                .offset {
                                    IntOffset(
                                        x = (pw * 0.580f - pw * 0.53f / 2f).roundToInt(),
                                        y = (ph * 0.591f - ph * 0.028f / 2f).roundToInt()
                                    )
                                }
                                .graphicsLayer { rotationZ = DECK_ANGLE_DEG }
                        ) {
                            Text(
                                text = "AUTHENTICATION PROTOCOL // SECURE ACCESS",
                                fontFamily = SpaceGroteskFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Light,
                                color = Color(0xFFD5E4F7),
                                letterSpacing = 1.0.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 3. Real Interactive Email Input aligned cleanly inside upper diamond-beveled glass slot
                        val emailW = pwDp * 0.62f
                        val emailH = maxOf(48.dp, phDp * 0.046f)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .size(width = emailW, height = emailH)
                                .offset {
                                    val wPx = emailW.toPx()
                                    val hPx = emailH.toPx()
                                    IntOffset(
                                        x = (pw * 0.534f - wPx / 2f).roundToInt(),
                                        y = (ph * 0.659f - hPx / 2f).roundToInt()
                                    )
                                }
                                .graphicsLayer { rotationZ = DECK_ANGLE_DEG }
                                .padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = "Email",
                                tint = if (emailFocused) Color.White else Color(0xFFD8E6F7),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (email.isEmpty()) {
                                    Text(
                                        text = "Enter your email address",
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Light,
                                        color = Color(0xFFC2D4EA),
                                        fontSize = 12.5.sp,
                                        letterSpacing = 0.2.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Light,
                                        color = IceDiamondWhite,
                                        fontSize = 13.sp
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    cursorBrush = SolidColor(SapphireGlow),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { emailFocused = it.isFocused }
                                        .typingLoveBubbleAnchor(email)
                                        .testTag("email_input")
                                )
                            }
                        }

                        // 4. Real Interactive Password Input + Visibility Toggle + Biometric Scanner aligned in lower slot
                        val passW = pwDp * 0.635f
                        val passH = maxOf(48.dp, phDp * 0.046f)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .size(width = passW, height = passH)
                                .offset {
                                    val wPx = passW.toPx()
                                    val hPx = passH.toPx()
                                    IntOffset(
                                        x = (pw * 0.489f - wPx / 2f).roundToInt(),
                                        y = (ph * 0.711f - hPx / 2f).roundToInt()
                                    )
                                }
                                .graphicsLayer { rotationZ = DECK_ANGLE_DEG }
                                .padding(start = 8.dp, end = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Password",
                                tint = if (passwordFocused) Color.White else Color(0xFFD8E6F7),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (password.isEmpty()) {
                                    Text(
                                        text = "••••••••••••••",
                                        color = Color(0xFFC2D4EA),
                                        fontSize = 13.5.sp,
                                        letterSpacing = 1.6.sp,
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = PlusJakartaSansFamily,
                                        fontWeight = FontWeight.Light,
                                        color = IceDiamondWhite,
                                        fontSize = 13.sp
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    visualTransformation = if (passwordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    cursorBrush = SolidColor(SapphireGlow),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { passwordFocused = it.isFocused }
                                        .testTag("password_input")
                                )
                            }

                            if (password.isNotEmpty()) {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = "Toggle password visibility",
                                        tint = Color(0xFFD6E6FA),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            // Biometric Fingerprint Scanner button inside crisp corner brackets
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isLoading && !isBiometricScanning) {
                                        onBiometricClick()
                                    }
                                    .testTag("biometric_sign_in_button")
                            ) {
                                Canvas(modifier = Modifier.size(22.dp)) {
                                    val c = if (isBiometricScanning) SapphireGlow else IceDiamondWhite
                                    val sw = 1.25.dp.toPx()
                                    val len = 5.dp.toPx()
                                    drawLine(c, Offset(0f, len), Offset(0f, 0f), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(0f, 0f), Offset(len, 0f), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(size.width - len, 0f), Offset(size.width, 0f), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(size.width, 0f), Offset(size.width, len), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(0f, size.height - len), Offset(0f, size.height), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(0f, size.height), Offset(len, size.height), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(size.width - len, size.height), Offset(size.width, size.height), sw, cap = StrokeCap.Round)
                                    drawLine(c, Offset(size.width, size.height - len), Offset(size.width, size.height), sw, cap = StrokeCap.Round)
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Fingerprint,
                                    contentDescription = "Scan fingerprint or face",
                                    tint = if (isBiometricScanning) SapphireGlow else Color(0xFFEAF3FF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 5. Real Interactive "SIGN IN ->" aligned cleanly on the ray-traced 3D platinum bar
                        val signW = pwDp * 0.53f
                        val signH = maxOf(48.dp, phDp * 0.052f)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = signW, height = signH)
                                .offset {
                                    val wPx = signW.toPx()
                                    val hPx = signH.toPx()
                                    IntOffset(
                                        x = (pw * 0.369f - wPx / 2f).roundToInt(),
                                        y = (ph * 0.761f - hPx / 2f).roundToInt()
                                    )
                                }
                                .graphicsLayer {
                                    rotationZ = DECK_ANGLE_DEG
                                    scaleX = signInScale
                                    scaleY = signInScale
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    enabled = !isLoading,
                                    interactionSource = signInInteraction,
                                    indication = null
                                ) {
                                    onLoginClick(email.trim(), password)
                                }
                                .testTag("email_auth_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF0A0E16),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "SIGN IN",
                                        fontFamily = SpaceGroteskFamily,
                                        color = Color(0xFF0A0F18),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        letterSpacing = 1.8.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "SIGN IN",
                                        tint = Color(0xFF0A0F18),
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        // 6. Real Multicolor Google "G" sitting directly inside the ray-traced 3D brilliant-cut diamond jewel
                        val jewelSize = maxOf(64.dp, pwDp * 0.21f)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(jewelSize)
                                .offset {
                                    val sPx = jewelSize.toPx()
                                    IntOffset(
                                        x = (pw * 0.749f - sPx / 2f).roundToInt(),
                                        y = (ph * 0.818f - sPx / 2f).roundToInt()
                                    )
                                }
                                .clip(CircleShape)
                                .clickable(enabled = !isLoading) { onGoogleSignIn() }
                                .testTag("google_sign_in_button")
                        ) {
                            // Subtle dark contrast backing inside the diamond table makes the Google G pop sharply
                            Box(
                                modifier = Modifier
                                    .size(jewelSize * 0.56f)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xBB070B14), Color(0x66070B14), Color.Transparent)
                                        ),
                                        shape = CircleShape
                                    )
                            )
                            GoogleMulticolorGMark(
                                modifier = Modifier.size(jewelSize * 0.42f)
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage,
                            color = Color(0xFFFF7A96),
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 2.dp)
                        )
                    }

                    // 7. Minimal Ultra-Thin Diamond Footer Links (no bulky boxes — exact match to reference!)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .drawBehind {
                                        drawStarSparkle(
                                            center = Offset(size.width - 4.dp.toPx(), size.height * 0.30f),
                                            radius = 4.5.dp.toPx() * glowPulse,
                                            color = DiamondIceBlue.copy(alpha = 0.80f)
                                        )
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isLoading) { onCreateAccountClick() }
                                    .testTag("tab_create_account")
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                color = Color(0xFFB8C7DC),
                                                fontWeight = FontWeight.ExtraLight
                                            )
                                        ) {
                                            append("New to Xflox? ")
                                        }
                                        withStyle(
                                            SpanStyle(
                                                brush = Brush.horizontalGradient(
                                                    listOf(Color(0xFFFFFFFF), Color(0xFF8FD0FF))
                                                ),
                                                fontWeight = FontWeight.Light
                                            )
                                        ) {
                                            append("Create Account")
                                        }
                                    },
                                    style = TextStyle(
                                        fontFamily = SpaceGroteskFamily,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.4.sp,
                                        shadow = Shadow(
                                            color = Color(0x7590C8FF),
                                            offset = Offset.Zero,
                                            blurRadius = 8f
                                        )
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                contentAlignment = Alignment.CenterEnd,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .drawBehind {
                                        drawStarSparkle(
                                            center = Offset(4.dp.toPx(), size.height * 0.30f),
                                            radius = 4.5.dp.toPx() * glowPulse,
                                            color = IceDiamondWhite.copy(alpha = 0.80f)
                                        )
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isLoading) { onForgotPasswordClick() }
                                    .testTag("forgot_password_button")
                                    .padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "Forgot Password?",
                                    style = TextStyle(
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.ExtraLight,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.45.sp,
                                        brush = Brush.horizontalGradient(
                                            listOf(Color(0xFFE6F2FF), Color(0xFFFFFFFF), Color(0xFFA0CEFA))
                                        ),
                                        shadow = Shadow(
                                            color = Color(0x7590C8FF),
                                            offset = Offset.Zero,
                                            blurRadius = 8f
                                        )
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onLivePreviewClick != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(enabled = !isLoading) { onLivePreviewClick() }
                                    .testTag("live_preview_button")
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(SapphireGlow.copy(alpha = 0.92f))
                                    )
                                    Text(
                                        text = "Live Preview Mode",
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Light,
                                        fontSize = 11.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = LiquidChrome.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // FOREGROUND FULL-PERIMETER PLATINUM, VIOLET & DIAMOND TRAVELING EDGE RAILS
            // Keeps the loved moving side lights while eliminating the muddy sky-blue color.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val railX = 1.8.dp.toPx()
                val railTop = 1.8.dp.toPx()
                val railBot = h - 1.8.dp.toPx()

                val leftRailBrush = Brush.verticalGradient(
                    0.0f to LiquidChrome.copy(alpha = 0.68f),
                    0.28f to RoyalVioletEdge.copy(alpha = 0.78f),
                    0.56f to IceDiamondWhite.copy(alpha = 0.52f),
                    0.82f to RoyalVioletEdge.copy(alpha = 0.80f),
                    1.0f to LiquidChrome.copy(alpha = 0.72f)
                )
                val rightRailBrush = Brush.verticalGradient(
                    0.0f to RoyalVioletEdge.copy(alpha = 0.72f),
                    0.28f to LiquidChrome.copy(alpha = 0.68f),
                    0.56f to DeepAmethyst.copy(alpha = 0.78f),
                    0.82f to IceDiamondWhite.copy(alpha = 0.58f),
                    1.0f to RoyalVioletEdge.copy(alpha = 0.78f)
                )
                val topEdgeBrush = Brush.horizontalGradient(
                    listOf(
                        LiquidChrome.copy(alpha = 0.65f),
                        DeepAmethyst.copy(alpha = 0.55f),
                        IceDiamondWhite.copy(alpha = 0.70f),
                        RoyalVioletEdge.copy(alpha = 0.70f)
                    )
                )
                val bottomEdgeBrush = Brush.horizontalGradient(
                    listOf(
                        RoyalVioletEdge.copy(alpha = 0.72f),
                        LiquidChrome.copy(alpha = 0.75f),
                        IceDiamondWhite.copy(alpha = 0.78f),
                        DeepAmethyst.copy(alpha = 0.72f)
                    )
                )

                // Soft smoked-platinum & violet aura hugging side edges
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(RoyalVioletEdge.copy(alpha = 0.18f * rimBreath), Color.Transparent),
                        startX = 0f,
                        endX = 14.dp.toPx()
                    ),
                    topLeft = Offset.Zero,
                    size = Size(14.dp.toPx(), h)
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, LiquidChrome.copy(alpha = 0.16f * rimBreath)),
                        startX = w - 14.dp.toPx(),
                        endX = w
                    ),
                    topLeft = Offset(w - 14.dp.toPx(), 0f),
                    size = Size(14.dp.toPx(), h)
                )

                // Mid glowing rails
                drawLine(leftRailBrush, Offset(railX, 0f), Offset(railX, h), strokeWidth = 4.5.dp.toPx(), alpha = 0.34f * rimBreath)
                drawLine(rightRailBrush, Offset(w - railX, 0f), Offset(w - railX, h), strokeWidth = 4.5.dp.toPx(), alpha = 0.34f * rimBreath)
                drawLine(topEdgeBrush, Offset(0f, railTop), Offset(w, railTop), strokeWidth = 3.8.dp.toPx(), alpha = 0.30f * rimBreath)
                drawLine(bottomEdgeBrush, Offset(0f, railBot), Offset(w, railBot), strokeWidth = 4.2.dp.toPx(), alpha = 0.36f * rimBreath)

                // Razor-sharp inner diamond-platinum filaments
                drawLine(leftRailBrush, Offset(railX, 0f), Offset(railX, h), strokeWidth = 1.25.dp.toPx())
                drawLine(rightRailBrush, Offset(w - railX, 0f), Offset(w - railX, h), strokeWidth = 1.25.dp.toPx())
                drawLine(topEdgeBrush, Offset(0f, railTop), Offset(w, railTop), strokeWidth = 1.15.dp.toPx())
                drawLine(bottomEdgeBrush, Offset(0f, railBot), Offset(w, railBot), strokeWidth = 1.25.dp.toPx())

                // Animated traveling liquid-diamond & violet comets along both side edges
                val leftPulseY = h * edgeTravel
                val rightPulseY = h * (1f - edgeTravel)
                val pulseLen = h * 0.25f
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, RoyalVioletEdge, IceDiamondWhite, LiquidChrome, Color.Transparent),
                        startY = leftPulseY - pulseLen / 2f,
                        endY = leftPulseY + pulseLen / 2f
                    ),
                    start = Offset(railX, (leftPulseY - pulseLen / 2f).coerceAtLeast(0f)),
                    end = Offset(railX, (leftPulseY + pulseLen / 2f).coerceAtMost(h)),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, LiquidChrome, IceDiamondWhite, RoyalVioletEdge, Color.Transparent),
                        startY = rightPulseY - pulseLen / 2f,
                        endY = rightPulseY + pulseLen / 2f
                    ),
                    start = Offset(w - railX, (rightPulseY - pulseLen / 2f).coerceAtLeast(0f)),
                    end = Offset(w - railX, (rightPulseY + pulseLen / 2f).coerceAtMost(h)),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Crisp diamond comet flare orbs on both edges + 4 corner optical specular flares
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(IceDiamondWhite.copy(alpha = 0.94f), RoyalVioletEdge.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(railX, leftPulseY),
                        radius = 26.dp.toPx()
                    ),
                    center = Offset(railX, leftPulseY),
                    radius = 26.dp.toPx()
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(IceDiamondWhite.copy(alpha = 0.94f), LiquidChrome.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w - railX, rightPulseY),
                        radius = 26.dp.toPx()
                    ),
                    center = Offset(w - railX, rightPulseY),
                    radius = 26.dp.toPx()
                )
                drawStarSparkle(Offset(railX + 1.dp.toPx(), railTop + 1.dp.toPx()), 8.dp.toPx() * glowPulse, IceDiamondWhite.copy(alpha = 0.85f))
                drawStarSparkle(Offset(w - railX - 1.dp.toPx(), railTop + 1.dp.toPx()), 8.dp.toPx() * glowPulse, LiquidChrome.copy(alpha = 0.85f))
                drawStarSparkle(Offset(railX + 1.dp.toPx(), railBot - 1.dp.toPx()), 8.dp.toPx() * glowPulse, RoyalVioletEdge.copy(alpha = 0.85f))
                drawStarSparkle(Offset(w - railX - 1.dp.toPx(), railBot - 1.dp.toPx()), 8.dp.toPx() * glowPulse, IceDiamondWhite.copy(alpha = 0.88f))
            }
        }
    }
}

/**
 * Draws shimmering live water ripples, caustic glints & rising droplets directly
 * around the lower body of the 3D XFLOX crystal plate so the crystal looks submerged
 * in moving liquid obsidian-mercury water.
 */
private fun DrawScope.drawXfloxInternalWaterRipples(
    waterPhase: Float,
    dropTravel: Float,
    rimBreath: Float
) {
    val w = size.width
    val h = size.height

    // Subtle animated elliptical liquid ripple rings beneath the crystal deck & X base
    val rippleCx = w * 0.50f
    val rippleCy = h * 0.90f
    for (i in 0..3) {
        val t = (dropTravel + i * 0.25f) % 1f
        val rx = w * (0.14f + t * 0.44f)
        val ry = rx * 0.16f
        val alpha = (1f - t) * 0.28f * rimBreath
        drawOval(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    LiquidChrome.copy(alpha = alpha),
                    RoyalVioletEdge.copy(alpha = alpha * 0.85f),
                    Color.Transparent
                )
            ),
            topLeft = Offset(rippleCx - rx, rippleCy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = (1.8f - t * 0.9f).dp.toPx())
        )
    }

    // Translucent liquid crest ribbon lapping smoothly across the lower rim inside the XFLOX plate
    val baseY = h * 0.915f
    val wavePath = Path().apply {
        moveTo(0f, h)
        val steps = 40
        for (i in 0..steps) {
            val frac = i / steps.toFloat()
            val x = frac * w
            val y = baseY +
                sin(frac * 2f * PI.toFloat() * 2.2f + waterPhase) * 6.dp.toPx() +
                cos(frac * 2f * PI.toFloat() * 4.0f - waterPhase * 1.4f) * 2.8.dp.toPx()
            lineTo(x, y)
        }
        lineTo(w, h)
        close()
    }
    drawPath(
        path = wavePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                LiquidChrome.copy(alpha = 0.24f * rimBreath),
                RoyalVioletEdge.copy(alpha = 0.14f),
                Color.Transparent
            ),
            startY = baseY - 8.dp.toPx(),
            endY = h
        ),
        blendMode = BlendMode.Screen
    )
}

/**
 * Full-width realistic dark obsidian-chrome & diamond liquid water waves rolling
 * violently along the bottom edge with specular foam crests & rising splash droplets.
 */
private fun DrawScope.drawLiquidCrystalWaterOcean(
    waterPhase: Float,
    dropTravel: Float,
    fishSwimClock: Float,
    rimBreath: Float
) {
    val w = size.width
    val h = size.height
    val oceanTop = h * 0.845f
    val oceanDepth = h - oceanTop
    if (oceanDepth <= 0f) return

    // Helper to build smooth harmonic wave paths + specular crest line
    fun buildWave(
        levelFrac: Float,
        amp1Px: Float,
        amp2Px: Float,
        freq1: Float,
        freq2: Float,
        phase: Float
    ): Pair<Path, Path> {
        val fill = Path()
        val crest = Path()
        val y0 = oceanTop + oceanDepth * levelFrac
        fill.moveTo(0f, h)
        val steps = 48
        for (i in 0..steps) {
            val f = i / steps.toFloat()
            val x = f * w
            val y = y0 +
                sin(f * 2f * PI.toFloat() * freq1 + phase) * amp1Px +
                cos(f * 2f * PI.toFloat() * freq2 - phase * 1.35f) * amp2Px
            fill.lineTo(x, y)
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
        }
        fill.lineTo(w, h)
        fill.close()
        return fill to crest
    }

    // Back wave — deep smoked amethyst-obsidian swell
    val (backFill, backCrest) = buildWave(
        levelFrac = 0.24f,
        amp1Px = 8.dp.toPx(),
        amp2Px = 4.dp.toPx(),
        freq1 = 1.6f,
        freq2 = 3.2f,
        phase = waterPhase * 0.85f
    )
    drawPath(
        path = backFill,
        brush = Brush.verticalGradient(
            colors = listOf(
                DeepAmethyst.copy(alpha = 0.28f * rimBreath),
                SmokedWaterDeep.copy(alpha = 0.44f),
                ObsidianVoid.copy(alpha = 0.72f)
            ),
            startY = oceanTop,
            endY = h
        )
    )
    drawPath(
        path = backCrest,
        brush = Brush.horizontalGradient(
            listOf(
                RoyalVioletEdge.copy(alpha = 0.16f),
                LiquidSilver.copy(alpha = 0.42f * rimBreath),
                RoyalVioletEdge.copy(alpha = 0.22f)
            )
        ),
        style = Stroke(width = 1.4.dp.toPx())
    )

    // Mid wave — liquid dark-mercury & chrome shimmer
    val (midFill, midCrest) = buildWave(
        levelFrac = 0.42f,
        amp1Px = 10.dp.toPx(),
        amp2Px = 4.5.dp.toPx(),
        freq1 = 2.1f,
        freq2 = 4.0f,
        phase = -waterPhase * 1.15f + 1.2f
    )
    drawPath(
        path = midFill,
        brush = Brush.verticalGradient(
            colors = listOf(
                LiquidSilver.copy(alpha = 0.22f * rimBreath),
                RoyalVioletEdge.copy(alpha = 0.20f * rimBreath),
                ObsidianVoid.copy(alpha = 0.62f)
            ),
            startY = oceanTop + oceanDepth * 0.30f,
            endY = h
        )
    )
    drawPath(
        path = midCrest,
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                IceDiamondWhite.copy(alpha = 0.62f * rimBreath),
                RoyalVioletEdge.copy(alpha = 0.45f * rimBreath),
                LiquidChrome.copy(alpha = 0.58f * rimBreath),
                Color.Transparent
            )
        ),
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Front wave — fierce razor-lit liquid diamond-platinum surge
    val (frontFill, frontCrest) = buildWave(
        levelFrac = 0.62f,
        amp1Px = 9.dp.toPx(),
        amp2Px = 5.dp.toPx(),
        freq1 = 2.6f,
        freq2 = 5.1f,
        phase = waterPhase * 1.55f + 2.4f
    )
    drawPath(
        path = frontFill,
        brush = Brush.verticalGradient(
            colors = listOf(
                LiquidChrome.copy(alpha = 0.24f * rimBreath),
                SmokedWaterDeep.copy(alpha = 0.40f),
                ObsidianVoid.copy(alpha = 0.55f)
            ),
            startY = oceanTop + oceanDepth * 0.52f,
            endY = h
        )
    )
    drawPath(
        path = frontCrest,
        brush = Brush.horizontalGradient(
            listOf(
                RoyalVioletEdge.copy(alpha = 0.32f),
                IceDiamondWhite.copy(alpha = 0.85f * rimBreath),
                LiquidChrome.copy(alpha = 0.72f * rimBreath),
                IceDiamondWhite.copy(alpha = 0.82f * rimBreath),
                RoyalVioletEdge.copy(alpha = 0.32f)
            )
        ),
        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
    )

    // Shimmering rising liquid water spray droplets bursting upward from the crests
    val dropletSeeds = floatArrayOf(0.08f, 0.17f, 0.26f, 0.38f, 0.49f, 0.58f, 0.67f, 0.76f, 0.85f, 0.93f)
    dropletSeeds.forEachIndexed { idx, xFrac ->
        val localT = (dropTravel + idx * 0.13f) % 1f
        val x = w * xFrac + sin(waterPhase + idx * 1.7f) * 8.dp.toPx()
        val y = (oceanTop + oceanDepth * 0.58f) - localT * (oceanDepth * 0.72f)
        val radius = (1.6f + (1f - localT) * (if (idx % 3 == 0) 3.4f else 2.2f)).dp.toPx()
        val alpha = sin(localT * PI.toFloat()).coerceIn(0f, 1f) * 0.82f
        val coreColor = if (idx % 3 == 0) IceDiamondWhite else if (idx % 2 == 0) LiquidChrome else RoyalVioletEdge
        drawCircle(
            brush = Brush.radialGradient(
                listOf(coreColor.copy(alpha = alpha), Color.Transparent),
                center = Offset(x, y),
                radius = radius * 2.2f
            ),
            center = Offset(x, y),
            radius = radius * 2.2f
        )
        drawCircle(
            color = IceDiamondWhite.copy(alpha = alpha * 0.9f),
            center = Offset(x, y),
            radius = radius * 0.55f
        )
    }

    // Small vibrant colorful fish swimming gracefully inside the bottom liquid ocean
    drawSwimmingMiniFishSchool(
        oceanTop = oceanTop + oceanDepth * 0.14f,
        oceanDepth = (oceanDepth * 0.82f).coerceAtLeast(1f),
        swimClock = fishSwimClock,
        waterPhase = waterPhase,
        breath = rimBreath,
        fishCount = 6,
        sizeScale = 0.72f,
        intensity = 1.0f
    )
}

private data class CrystalDripSpec(
    val xFrac: Float,
    val startYFrac: Float,
    val targetYFrac: Float,
    val phaseOffset: Float,
    val speedMul: Float,
    val sizeDp: Float,
    val accentColor: Color
)

/**
 * Renders hyper-realistic falling water drops ("tip... tapak... tapak...") hanging,
 * stretching, detaching under gravity, and splashing into mini ripples directly off
 * the 3D crystal X, login glass slots, SIGN IN bar, and Google diamond jewel.
 */
private fun DrawScope.drawCrystalDripsAndGlassSheen(
    dripClock: Float,
    rimBreath: Float
) {
    val w = size.width
    val h = size.height

    // 1. Subtle moving specular glass sheen passing diagonally over the dark crystal login console
    val sweepX = w * (-0.15f + dripClock * 1.4f)
    val sheenPath = Path().apply {
        moveTo(sweepX - w * 0.08f, h * 0.56f)
        lineTo(sweepX + w * 0.03f, h * 0.56f)
        lineTo(sweepX - w * 0.09f, h * 0.86f)
        lineTo(sweepX - w * 0.20f, h * 0.86f)
        close()
    }
    drawPath(
        path = sheenPath,
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                IceDiamondWhite.copy(alpha = 0.06f * rimBreath),
                DiamondIceBlue.copy(alpha = 0.09f * rimBreath),
                Color.Transparent
            ),
            startX = sweepX - w * 0.20f,
            endX = sweepX + w * 0.04f
        ),
        blendMode = BlendMode.Screen
    )

    // 2. Staggered hanging & falling liquid water drops anchored to exact crystal bevel edges
    val drips = listOf(
        // Floating 3D crystal 'X' bottom tips dripping down onto the login deck
        CrystalDripSpec(0.525f, 0.445f, 0.585f, 0.05f, 1.0f, 3.0f, IceDiamondWhite),
        CrystalDripSpec(0.678f, 0.372f, 0.555f, 0.42f, 1.0f, 2.5f, DiamondIceBlue),
        CrystalDripSpec(0.840f, 0.478f, 0.635f, 0.72f, 1.0f, 3.2f, LiquidChrome),
        // Inside the beveled Email / Password glass channels
        CrystalDripSpec(0.245f, 0.692f, 0.755f, 0.20f, 1.0f, 2.3f, LiquidChrome),
        CrystalDripSpec(0.635f, 0.728f, 0.795f, 0.58f, 1.0f, 2.4f, DiamondIceBlue),
        // Underneath the beveled SIGN IN platinum bar & octagonal Google diamond jewel
        CrystalDripSpec(0.160f, 0.785f, 0.945f, 0.32f, 1.0f, 3.1f, IceDiamondWhite),
        CrystalDripSpec(0.305f, 0.812f, 0.958f, 0.66f, 1.0f, 3.5f, LiquidChrome),
        CrystalDripSpec(0.455f, 0.835f, 0.968f, 0.12f, 1.0f, 3.3f, RoyalVioletEdge),
        CrystalDripSpec(0.585f, 0.858f, 0.972f, 0.81f, 1.0f, 2.9f, DiamondIceBlue),
        CrystalDripSpec(0.745f, 0.892f, 0.985f, 0.48f, 1.0f, 3.8f, IceDiamondWhite),
        CrystalDripSpec(0.870f, 0.822f, 0.962f, 0.91f, 1.0f, 2.8f, LiquidChrome)
    )

    for (d in drips) {
        val x = w * d.xFrac
        val yStart = h * d.startYFrac
        val yEnd = h * d.targetYFrac
        val rBase = d.sizeDp.dp.toPx()
        val t = (dripClock * d.speedMul + d.phaseOffset) % 1f

        when {
            // Phase A: Glossy meniscus bead slowly swelling beneath the glass edge
            t < 0.32f -> {
                val g = t / 0.32f
                val rx = rBase * (0.35f + g * 0.65f)
                val ry = rBase * (0.30f + g * 0.95f)
                drawTeardropBead(
                    centerX = x,
                    topY = yStart - ry * 0.15f,
                    width = rx * 2f,
                    height = ry * 2.1f,
                    alpha = (0.45f + g * 0.50f) * rimBreath,
                    tint = d.accentColor
                )
            }
            // Phase B: Heavy droplet stretches & pinches off
            t < 0.40f -> {
                val s = (t - 0.32f) / 0.08f
                val stretch = 1f + s * 0.75f
                val width = rBase * 2f * (1f - s * 0.18f)
                val height = rBase * 2.2f * stretch
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(IceDiamondWhite.copy(alpha = 0.50f * (1f - s * 0.5f)), d.accentColor.copy(alpha = 0.75f))
                    ),
                    start = Offset(x, yStart),
                    end = Offset(x, yStart + s * 6.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawTeardropBead(
                    centerX = x,
                    topY = yStart + s * 3.dp.toPx(),
                    width = width,
                    height = height,
                    alpha = 0.95f * rimBreath,
                    tint = d.accentColor
                )
            }
            // Phase C: Free-fall accelerating smoothly under gravity with wet specular streak
            t < 0.84f -> {
                val f = (t - 0.40f) / 0.44f
                val grav = f * f
                val curY = yStart + 3.dp.toPx() + grav * (yEnd - yStart)
                val dropH = rBase * (2.3f + f * 1.1f)
                val dropW = rBase * (1.75f - f * 0.25f)
                val streakLen = (6f + f * 18f).dp.toPx()
                val alpha = (0.95f - f * 0.12f) * rimBreath

                // Delicate wet falling streak behind the teardrop
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, d.accentColor.copy(alpha = alpha * 0.48f)),
                        startY = (curY - streakLen).coerceAtLeast(yStart),
                        endY = curY
                    ),
                    start = Offset(x, (curY - streakLen).coerceAtLeast(yStart)),
                    end = Offset(x, curY),
                    strokeWidth = (1.1f - f * 0.25f).dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawTeardropBead(
                    centerX = x,
                    topY = curY - dropH * 0.35f,
                    width = dropW,
                    height = dropH,
                    alpha = alpha,
                    tint = d.accentColor
                )
                // Tiny residual bead reforming quietly on the edge
                if (f > 0.55f) {
                    val reg = (f - 0.55f) / 0.45f
                    drawCircle(
                        color = IceDiamondWhite.copy(alpha = reg * 0.45f),
                        center = Offset(x, yStart + 1.dp.toPx()),
                        radius = rBase * reg * 0.45f
                    )
                }
            }
            // Phase D: Impact splash ripple ring + 2 micro droplets jumping sideways
            else -> {
                val sp = (t - 0.84f) / 0.16f
                val fade = (1f - sp).coerceIn(0f, 1f)
                val rx = rBase * (1.0f + sp * 4.2f)
                val ry = rx * 0.28f
                drawOval(
                    color = d.accentColor.copy(alpha = fade * 0.72f),
                    topLeft = Offset(x - rx, yEnd - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = (1.5f - sp * 0.8f).dp.toPx())
                )
                val sprayDx = (4f + sp * 11f).dp.toPx()
                val sprayDy = (sin(sp * PI.toFloat()) * 7f).dp.toPx()
                val microR = (1.5f * fade).dp.toPx().coerceAtLeast(0.5f)
                drawCircle(IceDiamondWhite.copy(alpha = fade * 0.85f), microR, Offset(x - sprayDx, yEnd - sprayDy))
                drawCircle(IceDiamondWhite.copy(alpha = fade * 0.85f), microR, Offset(x + sprayDx, yEnd - sprayDy * 0.8f))
            }
        }
    }
}

private fun DrawScope.drawTeardropBead(
    centerX: Float,
    topY: Float,
    width: Float,
    height: Float,
    alpha: Float,
    tint: Color
) {
    val halfW = width * 0.5f
    val bottomY = topY + height
    val bulbY = bottomY - halfW
    val path = Path().apply {
        moveTo(centerX, topY)
        cubicTo(
            centerX + halfW * 0.25f, topY + height * 0.32f,
            centerX + halfW, bulbY - halfW * 0.65f,
            centerX + halfW, bulbY
        )
        cubicTo(
            centerX + halfW, bottomY,
            centerX - halfW, bottomY,
            centerX - halfW, bulbY
        )
        cubicTo(
            centerX - halfW, bulbY - halfW * 0.65f,
            centerX - halfW * 0.25f, topY + height * 0.32f,
            centerX, topY
        )
        close()
    }
    // Outer soft glossy water halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(tint.copy(alpha = alpha * 0.38f), Color.Transparent),
            center = Offset(centerX, bulbY),
            radius = width * 1.4f
        ),
        center = Offset(centerX, bulbY),
        radius = width * 1.4f
    )
    // Translucent liquid glass body
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = alpha * 0.55f),
                SapphireGlow.copy(alpha = alpha * 0.65f),
                IceDiamondWhite.copy(alpha = alpha * 0.92f)
            ),
            startY = topY,
            endY = bottomY
        )
    )
    // Tiny crisp white specular reflection dot on the bulbous lower-left face
    drawCircle(
        color = Color.White.copy(alpha = alpha * 0.98f),
        center = Offset(centerX - halfW * 0.28f, bulbY - halfW * 0.10f),
        radius = (width * 0.18f).coerceAtLeast(1f)
    )
}

private fun DrawScope.drawStarSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    if (radius <= 0f) return
    val inner = radius * 0.16f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawCircle(
        brush = Brush.radialGradient(
            listOf(color.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = radius * 0.9f
        ),
        center = center,
        radius = radius * 0.9f
    )
    drawPath(path = path, color = color)
}
