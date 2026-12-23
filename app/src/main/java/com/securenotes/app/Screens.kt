package com.securenotes.app

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.automirrored.outlined.FormatAlignLeft
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// Shared dark vault colors (Lock & Setup stay dark regardless of light/dark theme)
private val VaultText = Color(0xFFF4F7F7)
private val VaultMuted = Color(0xFFB7C4C7)
private val VaultSubtle = Color(0xFF8B9BA0)
private val VaultAmber = Color(0xFFE5B254)
private val VaultEmerald = Color(0xFF34D399)
private val VaultError = Color(0xFFF87171)
private val VaultKeyBg = Color(0x13FFFFFF)
private val VaultKeyBorder = Color(0x18FFFFFF)

@Composable
private fun VaultBackdrop(content: @Composable () -> Unit) {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E1C21), Color(0xFF091317), Color(0xFF071014))
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x24D9AD4E), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = size.maxDimension * 0.46f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.18f),
                radius = size.maxDimension * 0.46f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.accentGlow, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.96f),
                    radius = size.maxDimension * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.96f),
                radius = size.maxDimension * 0.55f
            )
        }
        content()
    }
}

@Composable
private fun VaultLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    unlocked: Boolean = false,
    scanning: Boolean = false
) {
    val p = LocalAppPalette.current
    val shape = RoundedCornerShape(size * p.logoRadiusFraction)
    val filter = remember(p.accent, p.isDark) {
        ColorFilter.colorMatrix(accentHueShiftMatrix(p.accent, p.isDark))
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        if (scanning) {
            PulseRing(size = size * 1.4f, color = p.accent, isCircle = false, cornerRadius = size * p.logoRadiusFraction)
        }
        Box(
            Modifier
                .size(size)
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    ambientColor = p.accentGlow,
                    spotColor = p.accentGlow
                )
                .clip(shape)
                .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_secure_notes_full),
                contentDescription = "Secure Notes logo",
                contentScale = ContentScale.Crop,
                colorFilter = filter,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (unlocked) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 4.dp, y = 4.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(VaultEmerald)
                    .border(2.dp, Color(0xFF091317), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
private fun PulseRing(
    size: Dp,
    color: Color,
    isCircle: Boolean = true,
    cornerRadius: Dp = 20.dp
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )
    val shape = if (isCircle) CircleShape else RoundedCornerShape(cornerRadius)
    Box(
        Modifier
            .size(size)
            .scale(scale)
            .alpha(alpha)
            .border(1.8.dp, color, shape)
    )
}

@Composable
private fun DynCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalAppPalette.current
    val shape = p.cardShape
    val bg = backgroundColor ?: p.surface
    val brd = borderColor ?: p.border
    val elevation = if (p.isDark) 4.dp else 2.dp
    Column(
        modifier
            .shadow(elevation = elevation, shape = shape, ambientColor = p.shadowColor, spotColor = p.shadowColor)
            .clip(shape)
            .background(bg)
            .drawWithContent {
                drawContent()
                if (p.isDark && p.topHairline.alpha > 0f) {
                    drawLine(
                        color = p.topHairline,
                        start = Offset(0f, 0.5.dp.toPx()),
                        end = Offset(size.width, 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .border(1.dp, brd, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content
    )
}

@Composable
private fun TrustBadge(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Shield, null, tint = VaultEmerald, modifier = Modifier.size(12.dp))
        Text(
            text,
            color = VaultMuted.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 5.dp)
        )
    }
}

@Composable
private fun PinDots(pin: String, error: Boolean, success: Boolean) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (error) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 340
                    (-14f) at 55
                    14f at 120
                    (-10f) at 185
                    10f at 250
                    0f at 340
                }
            )
        }
    }
    Row(
        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        repeat(4) { index ->
            val filled = index < pin.length
            val bg = when {
                success -> VaultEmerald
                error -> VaultError
                filled -> VaultAmber
                else -> Color.Transparent
            }
            val border = when {
                success -> VaultEmerald
                error -> VaultError
                filled -> VaultAmber
                else -> VaultAmber.copy(alpha = 0.52f)
            }
            val scale = if (filled && !error) 1.12f else 1f
            Box(
                Modifier
                    .size(13.dp)
                    .scale(scale)
                    .then(
                        if (filled || success) Modifier.shadow(
                            10.dp,
                            CircleShape,
                            spotColor = if (success) VaultEmerald else VaultAmber,
                            ambientColor = if (success) VaultEmerald else VaultAmber
                        ) else Modifier
                    )
                    .clip(CircleShape)
                    .background(bg)
                    .border(1.8.dp, border, CircleShape)
            )
        }
    }
}

@Composable
private fun Keypad(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    biometricAvailable: Boolean,
    preferFingerprint: Boolean,
    onBiometric: () -> Unit
) {
    val keys = listOf(
        "1" to "", "2" to "ABC", "3" to "DEF",
        "4" to "GHI", "5" to "JKL", "6" to "MNO",
        "7" to "PQRS", "8" to "TUV", "9" to "WXYZ"
    )
    Column(Modifier.widthIn(max = 264.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        keys.chunked(3).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                row.forEach { (number, label) ->
                    Box(
                        Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(VaultKeyBg)
                            .border(1.dp, VaultKeyBorder, CircleShape)
                            .clickable { onDigit(number) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(number, fontSize = 23.sp, fontWeight = FontWeight.Medium, color = VaultText)
                            if (label.isNotEmpty()) {
                                Text(
                                    label,
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.42f),
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(top = 6.dp)
        ) {
            if (biometricAvailable) {
                Box(
                    Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .clickable { onBiometric() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (preferFingerprint) Icons.Default.Fingerprint else Icons.Outlined.Face,
                            "Unlock with biometrics",
                            tint = VaultAmber.copy(alpha = 0.92f),
                            modifier = Modifier.size(23.dp)
                        )
                        Text(
                            if (preferFingerprint) "Print" else "Face",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = VaultAmber.copy(alpha = 0.88f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            } else {
                Spacer(Modifier.size(68.dp))
            }
            Box(
                Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(VaultKeyBg)
                    .border(1.dp, VaultKeyBorder, CircleShape)
                    .clickable { onDigit("0") },
                contentAlignment = Alignment.Center
            ) {
                Text("0", fontSize = 23.sp, fontWeight = FontWeight.Medium, color = VaultText)
            }
            Box(
                Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .clickable { onDelete() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Backspace,
                    "Delete digit",
                    tint = Color(0xFFCBD5E1).copy(alpha = 0.82f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

// ---------- Screen 1A: Setup ----------
@Composable
fun SetupScreen(
    pin: String,
    confirm: String,
    busy: Boolean,
    onPin: (String) -> Unit,
    onConfirm: (String) -> Unit,
    onCreate: () -> Unit,
    error: String
) {
    val p = LocalAppPalette.current
    VaultBackdrop {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))
            VaultLogoMark(size = 66.dp)
            Spacer(Modifier.height(18.dp))
            Text("Secure Notes", color = VaultText, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
            Text(
                "Create your private encrypted vault",
                color = VaultMuted.copy(alpha = 0.8f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            Spacer(Modifier.height(30.dp))
            VaultPinInputField("Choose a 4-digit PIN", pin, onPin)
            Spacer(Modifier.height(14.dp))
            VaultPinInputField("Confirm your PIN", confirm, onConfirm)
            if (error.isNotBlank()) {
                Text(error, color = VaultError, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onCreate,
                enabled = !busy,
                shape = p.controlShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(16.dp, p.controlShape, spotColor = p.accentGlow, ambientColor = p.accentGlow)
            ) {
                Text(
                    if (busy) "Preparing encrypted vault…" else "Create vault",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(16.dp))
            TrustBadge("AES-256-GCM · Local-only vault")
        }
    }
}

@Composable
private fun VaultPinInputField(label: String, value: String, onValue: (String) -> Unit) {
    val p = LocalAppPalette.current
    Column(Modifier.fillMaxWidth()) {
        Text(
            label,
            color = VaultMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
        )
        BasicTextField(
            value = value,
            onValueChange = onValue,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            cursorBrush = SolidColor(VaultAmber),
            textStyle = TextStyle(color = VaultText, fontSize = 19.sp, letterSpacing = 10.sp, fontWeight = FontWeight.SemiBold),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(p.controlShape)
                        .background(Color.White.copy(alpha = 0.065f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), p.controlShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (value.isEmpty()) Text("••••", color = VaultSubtle, letterSpacing = 10.sp, fontSize = 19.sp)
                    inner()
                }
            }
        )
    }
}

// ---------- Screen 1B: Lock / Unlock ----------
@Composable
fun LockScreen(
    pin: String,
    busy: Boolean,
    error: String,
    unlockSuccess: Boolean,
    biometricAvailable: Boolean,
    preferFingerprint: Boolean,
    lockStyle: String,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onBiometric: () -> Unit
) {
    val p = LocalAppPalette.current
    var forcePinPad by remember(lockStyle) { mutableStateOf(false) }
    val showBioFirst = !forcePinPad && (lockStyle == "face" || lockStyle == "fingerprint")

    VaultBackdrop {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top hero section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 42.dp)
            ) {
                VaultLogoMark(size = 64.dp, unlocked = unlockSuccess, scanning = busy && showBioFirst)
                Spacer(Modifier.height(18.dp))
                Text(
                    "Secure Notes",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = VaultText,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = when {
                        unlockSuccess -> "Vault unlocked!"
                        error.isNotBlank() -> error
                        busy -> "Unlocking your vault…"
                        showBioFirst && lockStyle == "fingerprint" -> "Touch the sensor to unlock"
                        showBioFirst && lockStyle == "face" -> "Tap below to unlock with Face ID"
                        else -> "Enter your PIN to open the vault"
                    },
                    fontSize = 12.5.sp,
                    color = if (error.isNotBlank()) VaultError else if (unlockSuccess) VaultEmerald else VaultMuted.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 5.dp)
                )

                if (!showBioFirst) {
                    Spacer(Modifier.height(24.dp))
                    PinDots(pin = pin, error = error.isNotBlank(), success = unlockSuccess)
                    Spacer(Modifier.height(14.dp))
                    TrustBadge("AES-256-GCM · Local-only vault")
                } else if (lockStyle == "fingerprint") {
                    Spacer(Modifier.height(44.dp))
                    Box(contentAlignment = Alignment.Center) {
                        if (busy) {
                            PulseRing(size = 110.dp, color = p.accent, isCircle = true)
                        } else {
                            PulseRing(size = 104.dp, color = p.accent.copy(alpha = 0.45f), isCircle = true)
                        }
                        Box(
                            Modifier
                                .size(106.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.07f))
                                .border(1.5.dp, p.accent, CircleShape)
                                .clickable(onClick = onBiometric),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Fingerprint,
                                    "Unlock with Fingerprint",
                                    tint = if (busy) VaultEmerald else VaultAmber,
                                    modifier = Modifier.size(42.dp)
                                )
                                Text(
                                    if (busy) "Scanning…" else "Fingerprint",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VaultText,
                                    modifier = Modifier.padding(top = 5.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Use 4-digit PIN instead",
                        color = VaultMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable { forcePinPad = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                } else {
                    Spacer(Modifier.height(44.dp))
                    Box(
                        Modifier
                            .size(106.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .border(1.2.dp, VaultAmber.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                            .clickable(onClick = onBiometric),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.Face,
                                "Unlock with Face ID",
                                tint = VaultAmber,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                if (busy) "Scanning…" else "Face ID",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VaultAmber.copy(alpha = 0.9f),
                                modifier = Modifier.padding(top = 5.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Use 4-digit PIN instead",
                        color = VaultMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clickable { forcePinPad = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom keypad or hardware keystore badge
            if (!showBioFirst) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Keypad(
                        onDigit = onDigit,
                        onDelete = onDelete,
                        biometricAvailable = biometricAvailable,
                        preferFingerprint = preferFingerprint,
                        onBiometric = onBiometric
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Your notes stay encrypted while locked",
                        color = VaultSubtle.copy(alpha = 0.72f),
                        fontSize = 10.5.sp
                    )
                }
            } else {
                Box(Modifier.padding(bottom = 26.dp)) {
                    TrustBadge("AES-256-GCM · Hardware keystore")
                }
            }
        }
    }
}

// ---------- Screen 2: Notes & Folders ----------
@Composable
fun NotesScreen(
    vault: VaultData,
    uiPrefs: UiPreferences,
    selectedFolder: String,
    query: String,
    searchOpen: Boolean,
    deepSearch: Boolean,
    revealed: Set<String>,
    isDecoy: Boolean,
    onFolder: (String) -> Unit,
    onToggleLayout: () -> Unit,
    onSearchOpen: () -> Unit,
    onSearchClose: () -> Unit,
    onQuery: (String) -> Unit,
    onDeepSearch: () -> Unit,
    onReveal: (String) -> Unit,
    onOpen: (VaultNote) -> Unit,
    onNew: (String) -> Unit,
    onCreateFolder: (String, String) -> Unit,
    onSettings: () -> Unit,
    onLock: () -> Unit
) {
    val p = LocalAppPalette.current
    var newMenu by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }

    val blurModifier = if (searchOpen && Build.VERSION.SDK_INT >= 31) Modifier.blur(14.dp) else Modifier

    Box(Modifier.fillMaxSize().background(p.background)) {
        // Underlying Notes screen
        Column(
            Modifier
                .fillMaxSize()
                .then(blurModifier)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Notes",
                        fontSize = 26.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.text,
                        letterSpacing = (-0.4).sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isDecoy) Color(0xFFFBBF24) else p.success)
                        )
                        Text(
                            if (isDecoy) "Decoy vault active · ${vault.notes.size} notes"
                            else "Vault encrypted · ${vault.notes.size} notes",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.subtle,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    HeaderCircleButton(Icons.Outlined.Search, "Search notes", p.muted, onSearchOpen)
                    HeaderCircleButton(Icons.Outlined.Settings, "Settings", p.muted, onSettings)
                    HeaderCircleButton(Icons.Outlined.Lock, "Lock now", p.accentText, onLock)
                }
            }

            // Scrollable Folder Pill Strip
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 15.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val folders = listOf("All") + vault.folders.map { it.name } +
                    if (vault.notes.any { it.folder == "Unfiled" }) listOf("Unfiled") else emptyList()
                folders.forEach { folder ->
                    val count = if (folder == "All") vault.notes.size else vault.notes.count { it.folder == folder }
                    FolderChip(
                        name = folder,
                        count = count,
                        selected = folder == selectedFolder,
                        onClick = { onFolder(folder) }
                    )
                }
                // Dashed "+ Folder" button matching HTML
                val dashColor = p.accent
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(p.accentSoft)
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(
                                color = dashColor,
                                style = Stroke(
                                    width = 1.2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                        .clickable { showFolderDialog = true }
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CreateNewFolder, "New folder", tint = p.accentText, modifier = Modifier.size(14.dp))
                }
            }

            val visible = vault.notes.filter { selectedFolder == "All" || it.folder == selectedFolder }
            val pinned = visible.filter { it.pinned }
            val other = visible.filterNot { it.pinned }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (visible.isEmpty()) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.FolderOpen, null, tint = p.subtle, modifier = Modifier.size(34.dp))
                        Text(
                            "No notes here yet",
                            color = p.muted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        if (selectedFolder != "All") {
                            Text(
                                "Show all notes",
                                color = p.accentText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { onFolder("All") }
                                    .padding(top = 8.dp, bottom = 8.dp, start = 12.dp, end = 12.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 94.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        if (pinned.isNotEmpty()) {
                            item { SectionLabel("Pinned", Modifier.padding(bottom = 1.dp)) }
                            if (uiPrefs.layout == "grid") {
                                val rows = pinned.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        rows[rowIdx].forEach { note ->
                                            Box(Modifier.weight(1f)) {
                                                NoteCard(
                                                    note = note,
                                                    folderColorHex = vault.folders.firstOrNull { it.name == note.folder }?.color,
                                                    grid = true,
                                                    revealed = note.id in revealed,
                                                    onReveal = { onReveal(note.id) },
                                                    onOpen = { onOpen(note) }
                                                )
                                            }
                                        }
                                        if (rows[rowIdx].size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                items(pinned.size) { index ->
                                    val note = pinned[index]
                                    NoteCard(
                                        note = note,
                                        folderColorHex = vault.folders.firstOrNull { it.name == note.folder }?.color,
                                        grid = false,
                                        revealed = note.id in revealed,
                                        onReveal = { onReveal(note.id) },
                                        onOpen = { onOpen(note) }
                                    )
                                }
                            }
                        }
                        if (other.isNotEmpty()) {
                            item {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = if (pinned.isEmpty()) 2.dp else 8.dp, bottom = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionLabel(if (pinned.isNotEmpty()) "All notes" else selectedFolder, Modifier.weight(1f))
                                    Row(
                                        Modifier
                                            .clip(CircleShape)
                                            .clickable(onClick = onToggleLayout)
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (uiPrefs.layout == "grid") Icons.AutoMirrored.Filled.ViewList else Icons.Outlined.GridView,
                                            null,
                                            tint = p.accentText,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            if (uiPrefs.layout == "grid") "List" else "Grid",
                                            color = p.accentText,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (uiPrefs.layout == "grid") {
                                val rows = other.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        rows[rowIdx].forEach { note ->
                                            Box(Modifier.weight(1f)) {
                                                NoteCard(
                                                    note = note,
                                                    folderColorHex = vault.folders.firstOrNull { it.name == note.folder }?.color,
                                                    grid = true,
                                                    revealed = note.id in revealed,
                                                    onReveal = { onReveal(note.id) },
                                                    onOpen = { onOpen(note) }
                                                )
                                            }
                                        }
                                        if (rows[rowIdx].size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                items(other.size) { index ->
                                    val note = other[index]
                                    NoteCard(
                                        note = note,
                                        folderColorHex = vault.folders.firstOrNull { it.name == note.folder }?.color,
                                        grid = false,
                                        revealed = note.id in revealed,
                                        onReveal = { onReveal(note.id) },
                                        onOpen = { onOpen(note) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating New Note CTA + Quick Type Chooser
                Column(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    AnimatedVisibility(
                        visible = newMenu,
                        enter = fadeIn() + scaleIn(initialScale = 0.88f),
                        exit = fadeOut() + scaleOut(targetScale = 0.88f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickActionPill("Checklist", Icons.Default.CheckBox) {
                                newMenu = false
                                onNew("checklist")
                            }
                            QuickActionPill("Blank note", Icons.Outlined.Description) {
                                newMenu = false
                                onNew("note")
                            }
                        }
                    }
                    Row(
                        Modifier
                            .shadow(
                                elevation = 14.dp,
                                shape = CircleShape,
                                ambientColor = p.accentGlow,
                                spotColor = p.accentGlow
                            )
                            .clip(CircleShape)
                            .background(p.accent)
                            .clickable { newMenu = !newMenu }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (newMenu) Icons.Default.Close else Icons.Default.Add,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            if (newMenu) "Close" else "New note",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }

        // Frosted-glass Search Overlay directly over Notes screen
        AnimatedVisibility(
            visible = searchOpen,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.98f, animationSpec = tween(200)),
            exit = fadeOut(tween(150))
        ) {
            SearchOverlay(
                notes = vault.notes,
                folders = vault.folders,
                query = query,
                deep = deepSearch,
                revealed = revealed,
                onQuery = onQuery,
                onDeep = onDeepSearch,
                onClose = onSearchClose,
                onOpen = { note ->
                    onSearchClose()
                    onOpen(note)
                }
            )
        }
    }

    if (showFolderDialog) {
        FolderCreateDialog(
            nextPresetIndex = vault.folders.size,
            onDismiss = { showFolderDialog = false },
            onCreate = { name, color ->
                showFolderDialog = false
                onCreateFolder(name, color)
            }
        )
    }
}

@Composable
private fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .size(36.dp)
            .shadow(if (p.isDark) 0.dp else 1.dp, CircleShape, ambientColor = p.shadowColor, spotColor = p.shadowColor)
            .clip(CircleShape)
            .background(p.surface)
            .border(1.dp, p.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun FolderChip(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        Modifier
            .then(
                if (selected) Modifier.shadow(8.dp, CircleShape, ambientColor = p.accentGlow, spotColor = p.accentGlow)
                else Modifier
            )
            .clip(CircleShape)
            .background(if (selected) p.accent else p.surface)
            .border(1.dp, if (selected) p.accent else p.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.5.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            name,
            color = if (selected) Color.White else p.muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            Modifier
                .padding(start = 4.5.dp)
                .clip(CircleShape)
                .background(if (selected) Color.White.copy(alpha = 0.22f) else p.surface2)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                count.toString(),
                color = if (selected) Color.White else p.muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    Text(
        text.uppercase(Locale.ROOT),
        modifier,
        color = p.subtle,
        fontSize = 10.sp,
        letterSpacing = 1.1.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun NoteCard(
    note: VaultNote,
    folderColorHex: String?,
    grid: Boolean,
    revealed: Boolean,
    onReveal: () -> Unit,
    onOpen: () -> Unit
) {
    val p = LocalAppPalette.current
    val baseFolderColor = parseHexColor(folderColorHex ?: "#64748B")
    val displayFolderColor = folderDisplayColor(folderColorHex ?: "#64748B", p.isDark)
    val titleSize = (13.5f * p.fontScale).sp
    val bodySize = (12f * p.fontScale).sp
    val hidden = note.sensitive && !revealed
    val tasksDone = note.tasks.count { it.done }
    val snippet = note.body.lineSequence().firstOrNull().orEmpty().ifBlank { "No text yet" }

    DynCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (grid) Modifier.heightIn(min = 128.dp) else Modifier),
        onClick = onOpen,
        borderColor = p.accent.copy(alpha = if (p.isDark) 0.78f else 0.5f)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = if (grid) Arrangement.SpaceBetween else Arrangement.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.pinned) {
                        Icon(
                            Icons.Default.PushPin,
                            null,
                            tint = p.accentText,
                            modifier = Modifier
                                .padding(end = 5.dp)
                                .size(13.dp)
                        )
                    }
                    Text(
                        note.title.ifBlank { "Untitled note" },
                        color = p.text,
                        fontSize = titleSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (note.sensitive) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onReveal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                if (hidden) "Peek sensitive note" else "Hide sensitive note",
                                tint = p.accentText,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(3.dp))
                    Icon(Icons.Outlined.Lock, null, tint = p.subtle, modifier = Modifier.size(11.dp))
                }

                if (hidden) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReveal)
                    ) {
                        Text(
                            snippet,
                            color = p.muted.copy(alpha = 0.55f),
                            fontSize = bodySize,
                            maxLines = if (grid) 3 else 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                .then(if (Build.VERSION.SDK_INT >= 31) Modifier.blur(6.dp) else Modifier.alpha(0.28f))
                        )
                        SpoilerShimmerVeil(Modifier.matchParentSize())
                    }
                } else {
                    Text(
                        snippet,
                        color = p.muted,
                        fontSize = bodySize,
                        lineHeight = (16.5f * p.fontScale).sp,
                        maxLines = if (grid) 3 else 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Folder color pill badge
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(baseFolderColor.copy(alpha = 0.13f))
                            .padding(horizontal = 7.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(5.5.dp)
                                .clip(CircleShape)
                                .background(displayFolderColor)
                        )
                        Text(
                            note.folder,
                            color = displayFolderColor,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp),
                            maxLines = 1
                        )
                    }
                    if (note.expiresAt != 0L) {
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(p.warning.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                null,
                                tint = p.warning,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                expiryLabel(note.expiresAt),
                                color = p.warning,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                        }
                    } else if (!grid) {
                        Text(
                            relativeDate(note.updatedAt),
                            color = p.subtle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (note.attachments.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AttachFile, null, tint = p.subtle, modifier = Modifier.size(11.dp))
                            Text(
                                note.attachments.size.toString(),
                                color = p.subtle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 1.5.dp)
                            )
                        }
                    }
                    if (note.tasks.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckBox, null, tint = p.subtle, modifier = Modifier.size(11.dp))
                            Text(
                                "$tasksDone/${note.tasks.size}",
                                color = p.subtle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 2.5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpoilerShimmerVeil(modifier: Modifier = Modifier) {
    val p = LocalAppPalette.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(4500), RepeatMode.Restart),
        label = "shimmerShift"
    )
    val baseFill = if (p.isDark) Color(0x6B0F172A) else Color(0x2894A3B8)
    val dotColor1 = if (p.isDark) Color(0x61E2E8F0) else Color(0x7A94A3B8)
    val dotColor2 = if (p.isDark) Color(0x4794A3B8) else Color(0x5764748B)
    Canvas(modifier.background(baseFill)) {
        val step = 9.dp.toPx()
        val offset = shift % step
        var y = -step + offset
        while (y < size.height + step) {
            var x = -step + offset
            while (x < size.width + step) {
                drawCircle(dotColor1, radius = 1.2.dp.toPx(), center = Offset(x, y))
                drawCircle(dotColor2, radius = 1.1.dp.toPx(), center = Offset(x + step * 0.45f, y + step * 0.45f))
                x += step
            }
            y += step
        }
    }
}

@Composable
private fun QuickActionPill(text: String, icon: ImageVector, onClick: () -> Unit) {
    val p = LocalAppPalette.current
    Row(
        Modifier
            .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.2f))
            .clip(CircleShape)
            .background(p.surface)
            .border(1.dp, p.border, CircleShape)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(9.dp))
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(p.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = p.accentText, modifier = Modifier.size(15.dp))
        }
    }
}

private data class SearchMatch(
    val note: VaultNote,
    val total: Int,
    val titleHits: Int,
    val bodyHits: Int,
    val todoHits: Int,
    val snippetSource: String
)

private fun countOccurrences(text: String, query: String): Int {
    if (text.isEmpty() || query.isEmpty()) return 0
    val lower = text.lowercase(Locale.getDefault())
    val needle = query.lowercase(Locale.getDefault())
    var count = 0
    var idx = 0
    while (true) {
        val found = lower.indexOf(needle, idx)
        if (found == -1) break
        count++
        idx = found + needle.length
    }
    return count
}

private fun snippetAround(text: String, query: String, radius: Int = 26): String {
    val idx = text.lowercase(Locale.getDefault()).indexOf(query.lowercase(Locale.getDefault()))
    if (idx == -1) return text.replace('\n', ' ').take(64)
    val start = (idx - radius).coerceAtLeast(0)
    val end = (idx + query.length + radius + 12).coerceAtMost(text.length)
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < text.length) "…" else ""
    return prefix + text.substring(start, end).replace('\n', ' ') + suffix
}

private fun highlightedAnnotatedString(
    text: String,
    query: String,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)
    val lower = text.lowercase(Locale.getDefault())
    val needle = query.lowercase(Locale.getDefault())
    return buildAnnotatedString {
        append(text)
        var start = 0
        while (true) {
            val found = lower.indexOf(needle, start)
            if (found == -1) break
            addStyle(
                SpanStyle(
                    background = highlightBg,
                    color = highlightFg,
                    fontWeight = FontWeight.Bold
                ),
                start = found,
                end = found + needle.length
            )
            start = found + needle.length
        }
    }
}

@Composable
private fun SearchOverlay(
    notes: List<VaultNote>,
    folders: List<VaultFolder>,
    query: String,
    deep: Boolean,
    revealed: Set<String>,
    onQuery: (String) -> Unit,
    onDeep: () -> Unit,
    onClose: () -> Unit,
    onOpen: (VaultNote) -> Unit
) {
    val p = LocalAppPalette.current
    val scrim = if (p.isDark) Color(0xC20F1315) else Color(0xBAF4F5F4)
    val results = remember(notes, query, deep) {
        val q = query.trim()
        if (q.isEmpty()) emptyList() else notes.mapNotNull { note ->
            val titleHits = countOccurrences(note.title, q)
            val todoText = note.tasks.joinToString(" · ") { it.text }
            val bodyHits = if (deep) countOccurrences(note.body, q) else 0
            val todoHits = if (deep) countOccurrences(todoText, q) else 0
            val total = titleHits + bodyHits + todoHits
            if (total == 0) null else {
                val snippet = when {
                    bodyHits > 0 -> snippetAround(note.body, q)
                    todoHits > 0 -> snippetAround(todoText, q)
                    else -> note.body.lineSequence().firstOrNull().orEmpty().ifBlank { note.folder }
                }
                SearchMatch(note, total, titleHits, bodyHits, todoHits, snippet)
            }
        }.sortedByDescending { it.total }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(scrim)
            .clickable(enabled = true, onClick = onClose)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Search input row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = p.shadowColor, spotColor = p.shadowColor)
                    .clip(RoundedCornerShape(16.dp))
                    .background(p.surface)
                    .border(1.2.dp, p.accent, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, null, tint = p.accentText, modifier = Modifier.size(16.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQuery,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    singleLine = true,
                    cursorBrush = SolidColor(p.accent),
                    textStyle = TextStyle(color = p.text, fontSize = 13.5.sp),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("Search titles or inside notes…", color = p.subtle, fontSize = 13.sp)
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Default.Close,
                        "Clear search",
                        tint = p.subtle,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onQuery("") }
                    )
                }
            }
            Text(
                "Close",
                color = p.accentText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onClose)
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            )
        }

        // Scope toggle row
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 12.dp, start = 2.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "SEARCH SCOPE",
                color = p.subtle,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Row(
                Modifier
                    .then(if (deep) Modifier.shadow(6.dp, CircleShape, spotColor = p.accentGlow) else Modifier)
                    .clip(CircleShape)
                    .background(if (deep) p.accent else p.surface)
                    .border(1.dp, if (deep) p.accent else p.border, CircleShape)
                    .clickable(onClick = onDeep)
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (deep) Icons.Outlined.FindInPage else Icons.Outlined.TextFields,
                    null,
                    tint = if (deep) Color.White else p.muted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    if (deep) "Inside notes: ON" else "Titles only",
                    color = if (deep) Color.White else p.muted,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }

        // Results
        when {
            query.isBlank() -> {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 42.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = p.accentText, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        "Search your vault",
                        color = p.text,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Row(
                        Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Try:", color = p.subtle, fontSize = 11.sp)
                        listOf("folder", "coffee", "router").forEach { suggestion ->
                            Text(
                                suggestion,
                                color = p.accentText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clickable { onQuery(suggestion) }
                                    .padding(horizontal = 3.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            results.isEmpty() -> {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.SearchOff, null, tint = p.subtle, modifier = Modifier.size(28.dp))
                    Text(
                        "No matches for \"${query.trim()}\"",
                        color = p.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    if (!deep) {
                        Text(
                            "Enable \"Inside notes\" search",
                            color = p.accentText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable(onClick = onDeep)
                                .padding(top = 8.dp)
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(results.size) { index ->
                        val match = results[index]
                        val note = match.note
                        val folderHex = folders.firstOrNull { it.name == note.folder }?.color ?: "#64748B"
                        val folderColor = folderDisplayColor(folderHex, p.isDark)
                        val isHidden = note.sensitive && note.id !in revealed
                        DynCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpen(note) }
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        if (note.sensitive) Icons.Default.VisibilityOff else Icons.Outlined.Description,
                                        null,
                                        tint = folderColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        highlightedAnnotatedString(
                                            note.title.ifBlank { "Untitled note" },
                                            query.trim(),
                                            p.accentSoft,
                                            p.accentText
                                        ),
                                        color = p.text,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        Modifier
                                            .clip(CircleShape)
                                            .background(p.accentSoft)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "${match.total} ${if (match.total == 1) "match" else "matches"}",
                                            color = p.accentText,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (isHidden && (match.bodyHits > 0 || match.todoHits > 0)) {
                                    Row(
                                        Modifier.padding(top = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.Lock, null, tint = p.subtle, modifier = Modifier.size(11.dp))
                                        Text(
                                            "Hidden content matched inside",
                                            color = p.subtle,
                                            fontSize = 11.sp,
                                            fontStyle = FontStyle.Italic,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        highlightedAnnotatedString(
                                            match.snippetSource,
                                            query.trim(),
                                            p.accentSoft,
                                            p.accentText
                                        ),
                                        color = p.muted,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 5.dp)
                                    )
                                }
                                Row(
                                    Modifier.padding(top = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(folderHex))
                                    )
                                    val parts = buildList {
                                        add(note.folder)
                                        if (match.bodyHits > 0) add("body")
                                        if (match.todoHits > 0) add("checklist")
                                    }
                                    Text(
                                        parts.joinToString(" · "),
                                        color = p.subtle,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(start = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Shared HSL Gradient Slider + Inline Color Picker ----------
@Composable
private fun GradientSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    brush: Brush,
    onValueChange: (Float) -> Unit
) {
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
    Box(
        Modifier
            .fillMaxWidth()
            .height(22.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * (valueRange.endInclusive - valueRange.start))
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * (valueRange.endInclusive - valueRange.start))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(brush)
        )
        Canvas(Modifier.fillMaxWidth().height(20.dp)) {
            val thumbX = (fraction * (size.width - 16.dp.toPx())) + 8.dp.toPx()
            val cy = size.height / 2f
            drawCircle(Color(0x44000000), radius = 9.dp.toPx(), center = Offset(thumbX, cy + 1.dp.toPx()))
            drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(thumbX, cy))
            drawCircle(Color(0x380F172A), radius = 8.dp.toPx(), center = Offset(thumbX, cy), style = Stroke(1.5.dp.toPx()))
        }
    }
}

@Composable
private fun InlineHslColorPicker(
    hex: String,
    onHexChange: (String) -> Unit,
    onDone: (() -> Unit)? = null
) {
    val p = LocalAppPalette.current
    val initialHsl = remember { hexToHsl(hex) }
    var hue by remember { mutableFloatStateOf(initialHsl.first) }
    var sat by remember { mutableFloatStateOf(initialHsl.second.coerceIn(0f, 100f)) }
    var light by remember { mutableFloatStateOf(initialHsl.third.coerceIn(18f, 82f)) }
    var hexDraft by remember(hex) { mutableStateOf(hex.uppercase(Locale.US)) }

    fun emit(h: Float = hue, s: Float = sat, l: Float = light) {
        hue = h
        sat = s
        light = l
        val nextHex = hslToHex(h, s, l)
        hexDraft = nextHex
        onHexChange(nextHex)
    }

    val hueBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFFEAB308), Color(0xFF22C55E),
                Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFEC4899),
                Color(0xFFEF4444)
            )
        )
    }
    val satBrush = remember(hue, light) {
        Brush.horizontalGradient(
            listOf(
                parseHexColor(hslToHex(hue, 0f, light)),
                parseHexColor(hslToHex(hue, 100f, light))
            )
        )
    }
    val lightBrush = remember(hue, sat) {
        Brush.horizontalGradient(
            listOf(
                parseHexColor(hslToHex(hue, sat, 18f)),
                parseHexColor(hslToHex(hue, sat, 50f)),
                parseHexColor(hslToHex(hue, sat, 82f))
            )
        )
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column {
            Text("Hue", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            GradientSlider(hue, 0f..360f, hueBrush) { emit(h = it) }
        }
        Column {
            Text("Saturation", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            GradientSlider(sat, 0f..100f, satBrush) { emit(s = it) }
        }
        Column {
            Text("Lightness", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            GradientSlider(light, 18f..82f, lightBrush) { emit(l = it) }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(parseHexColor(hex))
                    .border(1.dp, p.border, RoundedCornerShape(7.dp))
            )
            BasicTextField(
                value = hexDraft,
                onValueChange = { raw ->
                    val cleaned = raw.trim().take(7).uppercase(Locale.US)
                    hexDraft = cleaned
                    if (cleaned.matches(Regex("^#?[0-9A-F]{6}$"))) {
                        val normalized = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
                        val (h2, s2, l2) = hexToHsl(normalized)
                        hue = h2
                        sat = s2
                        light = l2.coerceIn(18f, 82f)
                        onHexChange(normalized)
                    }
                },
                singleLine = true,
                textStyle = TextStyle(color = p.text, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(p.accent),
                decorationBox = { inner ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(p.surface2)
                            .border(1.dp, p.border, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) { inner() }
                },
                modifier = Modifier.weight(1f)
            )
            if (onDone != null) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.accent)
                        .clickable(onClick = onDone)
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) {
                    Text("Done", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FolderCreateDialog(
    nextPresetIndex: Int,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    val p = LocalAppPalette.current
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(FolderColorPresets[nextPresetIndex % FolderColorPresets.size]) }
    var pickerOpen by remember { mutableStateOf(false) }
    val presets = FolderColorPresets.take(6)
    val isCustom = presets.none { it.equals(color, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = p.cardShape,
        containerColor = p.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("New folder", color = p.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Default.Close, "Close", tint = p.subtle, modifier = Modifier.size(18.dp).clickable(onClick = onDismiss))
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    placeholder = { Text("e.g. Travel, Finance, Health", fontSize = 13.sp) },
                    singleLine = true,
                    shape = p.controlShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.accent,
                        unfocusedBorderColor = p.border,
                        focusedTextColor = p.text,
                        unfocusedTextColor = p.text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Folder colour", color = p.muted, fontSize = 11.5.sp)
                    Text(
                        color.uppercase(Locale.US),
                        color = p.subtle,
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    presets.forEach { swatch ->
                        val active = color.equals(swatch, ignoreCase = true)
                        val swatchColor = parseHexColor(swatch)
                        Box(
                            Modifier
                                .size(28.dp)
                                .then(
                                    if (active) Modifier
                                        .border(2.dp, p.text, CircleShape)
                                        .padding(2.dp)
                                    else Modifier
                                )
                                .clip(CircleShape)
                                .background(swatchColor)
                                .clickable { color = swatch },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }
                    // Rainbow custom color toggle swatch
                    Box(
                        Modifier
                            .size(28.dp)
                            .then(
                                if (isCustom || pickerOpen) Modifier
                                    .border(2.dp, p.text, CircleShape)
                                    .padding(2.dp)
                                else Modifier
                            )
                            .clip(CircleShape)
                            .background(
                                if (isCustom || pickerOpen) SolidColor(parseHexColor(color))
                                else Brush.sweepGradient(
                                    listOf(
                                        Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
                                        Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF8B5CF6),
                                        Color(0xFFEC4899), Color(0xFFEF4444)
                                    )
                                )
                            )
                            .clickable { pickerOpen = !pickerOpen },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (pickerOpen) Icons.Default.KeyboardArrowUp else Icons.Default.Add,
                            "Custom folder colour",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                AnimatedVisibility(visible = pickerOpen) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(p.controlShape)
                            .background(p.surface2)
                            .border(1.dp, p.border, p.controlShape)
                            .padding(12.dp)
                    ) {
                        InlineHslColorPicker(hex = color, onHexChange = { color = it })
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = p.muted, fontWeight = FontWeight.Medium)
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, color) },
                shape = p.controlShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White)
            ) {
                Text("Create", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

// ---------- Screen 3: Editor ----------
@Composable
fun EditorScreen(
    note: VaultNote,
    folders: List<VaultFolder>,
    onUpdate: ((VaultNote) -> VaultNote) -> Unit,
    onBack: () -> Unit,
    onMove: (String) -> Unit,
    onCreateFolder: (String, String) -> Unit,
    onAttach: () -> Unit,
    onDelete: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = LocalAppPalette.current
    val context = LocalContext.current
    var folderMenu by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }
    var formatOpen by remember { mutableStateOf(false) }
    var newTask by remember { mutableStateOf("") }
    var revealContent by remember(note.id) { mutableStateOf(!note.sensitive) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }
    var recordingStarted by remember { mutableStateOf(0L) }
    var recording by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playingAttachmentId by remember { mutableStateOf<String?>(null) }

    val folderHex = folders.firstOrNull { it.name == note.folder }?.color ?: "#64748B"
    val folderBaseColor = parseHexColor(folderHex)
    val folderTextColor = folderDisplayColor(folderHex, p.isDark)
    val hasActiveFormat = note.bold || note.italic || note.underline || note.strike || note.textSize != "medium" || note.font != "sans"

    fun startRecording() {
        if (recording) return
        runCatching {
            val file = File(context.cacheDir, "memo-${System.currentTimeMillis()}.m4a")
            @Suppress("DEPRECATION")
            val media = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setOutputFile(file.absolutePath)
            media.prepare()
            media.start()
            recorder = media
            recordingFile = file
            recordingStarted = System.currentTimeMillis()
            recording = true
            onToast("Recording voice memo")
        }.onFailure { onToast("Microphone couldn't start") }
    }

    fun stopRecording() {
        val media = recorder ?: return
        val file = recordingFile
        val stopped = runCatching { media.stop() }
            .onFailure { onToast("Recording was too short") }
            .isSuccess
        runCatching { media.release() }
        recorder = null
        recording = false
        if (stopped && file != null && file.isFile && file.length() > 0) {
            val seconds = ((System.currentTimeMillis() - recordingStarted) / 1000).coerceAtLeast(1)
            val bytes = runCatching { file.readBytes() }.getOrNull()
            if (bytes != null) {
                val attachment = NoteAttachment(
                    name = "voice-memo.m4a",
                    mimeType = "audio/mp4",
                    bytesBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
                    duration = String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
                )
                onUpdate { it.copy(attachments = it.attachments + attachment) }
                onToast("Encrypted voice memo saved")
            }
        }
        file?.delete()
        recordingFile = null
    }

    fun togglePlayback(attachment: NoteAttachment) {
        if (playingAttachmentId == attachment.id) {
            runCatching { player?.stop() }
            runCatching { player?.release() }
            player = null
            playingAttachmentId = null
            return
        }
        runCatching { player?.stop() }
        runCatching { player?.release() }
        val file = File(context.cacheDir, "play-${attachment.id}.m4a")
        runCatching {
            file.writeBytes(Base64.decode(attachment.bytesBase64, Base64.DEFAULT))
            val next = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    runCatching { it.release() }
                    player = null
                    playingAttachmentId = null
                    file.delete()
                }
                prepare()
                start()
            }
            player = next
            playingAttachmentId = attachment.id
        }.onFailure {
            file.delete()
            onToast("This audio memo couldn't be played")
        }
    }

    DisposableEffect(note.id) {
        onDispose {
            runCatching { recorder?.stop() }
            runCatching { recorder?.release() }
            runCatching { player?.stop() }
            runCatching { player?.release() }
            recordingFile?.delete()
        }
    }

    val audioPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else onToast("Allow microphone access to record a memo")
    }

    fun addTaskNow() {
        val txt = newTask.trim()
        if (txt.isEmpty()) return
        onUpdate { it.copy(tasks = it.tasks + ChecklistItem(text = txt)) }
        newTask = ""
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(p.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(Modifier.fillMaxSize()) {
            // Top bar
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (p.isDark) p.background else p.surface)
                    .height(52.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = p.accentText, modifier = Modifier.size(18.dp))
                    Text("Notes", color = p.accentText, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 3.dp))
                }
                Spacer(Modifier.weight(1f))
                // Folder color-tinted interactive picker pill
                Box {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(folderBaseColor.copy(alpha = 0.13f))
                            .clickable { folderMenu = true }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Folder, null, tint = folderTextColor, modifier = Modifier.size(13.dp))
                        Text(
                            note.folder,
                            color = folderTextColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                        Icon(Icons.Default.ExpandMore, null, tint = folderTextColor, modifier = Modifier.size(14.dp))
                    }
                    DropdownMenu(
                        expanded = folderMenu,
                        onDismissRequest = { folderMenu = false },
                        modifier = Modifier.background(p.surface)
                    ) {
                        folders.forEach { folder ->
                            val fColor = parseHexColor(folder.color)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(Modifier.size(8.dp).clip(CircleShape).background(fColor))
                                        Text(
                                            folder.name,
                                            color = p.text,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(start = 8.dp).weight(1f)
                                        )
                                        if (note.folder == folder.name) {
                                            Icon(Icons.Default.Check, null, tint = p.accentText, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                },
                                onClick = {
                                    folderMenu = false
                                    onMove(folder.name)
                                }
                            )
                        }
                        HorizontalDivider(color = p.border, modifier = Modifier.padding(vertical = 2.dp))
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CreateNewFolder, null, tint = p.accentText, modifier = Modifier.size(15.dp))
                                    Text(
                                        "New folder",
                                        color = p.accentText,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            },
                            onClick = {
                                folderMenu = false
                                showFolderDialog = true
                            }
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { onUpdate { it.copy(pinned = !it.pinned) } },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Default.PushPin,
                        "Pin note",
                        tint = if (note.pinned) p.accentText else p.subtle,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    "Done",
                    color = p.accentText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBack)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                )
            }
            HorizontalDivider(color = p.border)

            // Editor scrollable content
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(p.surface)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .imePadding()
            ) {
                // Status strip
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(p.surface2)
                            .padding(horizontal = 9.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Shield, null, tint = p.success, modifier = Modifier.size(11.dp))
                        Text(
                            "Encrypted",
                            color = p.muted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    val hasTimer = note.expiresAt != 0L
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(if (hasTimer) p.warning.copy(alpha = 0.16f) else p.surface2)
                            .clickable {
                                val next = when {
                                    note.expiresAt == 0L -> System.currentTimeMillis() + 24 * 60 * 60 * 1000L
                                    note.expiresAt > 0 && note.expiresAt - System.currentTimeMillis() < 2 * 24 * 60 * 60 * 1000L -> System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L
                                    note.expiresAt > 0 -> -1L
                                    else -> 0L
                                }
                                onUpdate { it.copy(expiresAt = next) }
                                onToast(
                                    if (next == 0L) "Auto-delete timer off"
                                    else if (next == -1L) "Expires after 1 view"
                                    else "Expires after ${expiryLabel(next)}"
                                )
                            }
                            .padding(horizontal = 9.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            null,
                            tint = if (hasTimer) p.warning else p.subtle,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            if (hasTimer) expiryLabel(note.expiresAt) else "No timer",
                            color = if (hasTimer) p.warning else p.subtle,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 3.5.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (note.sensitive) {
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(p.accentSoft)
                                .clickable { revealContent = !revealContent }
                                .padding(horizontal = 9.dp, vertical = 4.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (revealContent) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                null,
                                tint = p.accentText,
                                modifier = Modifier.size(11.5.dp)
                            )
                            Text(
                                if (revealContent) "Hide" else "Hidden",
                                color = p.accentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }

                // Title
                BasicTextField(
                    value = note.title,
                    onValueChange = { onUpdate { old -> old.copy(title = it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 10.dp),
                    singleLine = true,
                    cursorBrush = SolidColor(p.accent),
                    textStyle = TextStyle(
                        color = p.text,
                        fontSize = (22f * p.fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = (28f * p.fontScale).sp,
                        letterSpacing = (-0.3).sp
                    ),
                    decorationBox = { inner ->
                        Box {
                            if (note.title.isEmpty()) {
                                Text(
                                    "Note title",
                                    color = p.subtle,
                                    fontSize = (22f * p.fontScale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            inner()
                        }
                    }
                )

                // Adaptive Note Mode Switcher with icons
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(p.surface2)
                        .border(1.dp, p.border, CircleShape)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf(
                        Triple("note", "Text", Icons.AutoMirrored.Outlined.FormatAlignLeft),
                        Triple("checklist", "Checklist", Icons.Default.CheckBox),
                        Triple("both", "Both", Icons.Outlined.ViewAgenda)
                    ).forEach { (mode, label, icon) ->
                        val selected = note.mode == mode
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(if (selected) p.accent else Color.Transparent)
                                .clickable { onUpdate { it.copy(mode = mode) } }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                icon,
                                null,
                                tint = if (selected) Color.White else p.muted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                label,
                                color = if (selected) Color.White else p.muted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }

                // Body section
                if (note.mode != "checklist") {
                    Text(
                        note.subtitle.ifBlank { "Details" },
                        color = p.accentText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 14.dp, bottom = 5.dp)
                    )
                    val editorBodyFontSize = when (note.textSize) {
                        "small", "s" -> 12.sp
                        "large", "l" -> 16.sp
                        "xl" -> 18.5.sp
                        else -> 14.sp
                    }
                    val decoration = when {
                        note.underline && note.strike -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                        note.underline -> TextDecoration.Underline
                        note.strike -> TextDecoration.LineThrough
                        else -> TextDecoration.None
                    }
                    Box(Modifier.fillMaxWidth()) {
                        BasicTextField(
                            value = note.body,
                            onValueChange = { onUpdate { old -> old.copy(body = it) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (note.mode == "note") 190.dp else 80.dp)
                                .then(
                                    if (note.sensitive && !revealContent) {
                                        if (Build.VERSION.SDK_INT >= 31) Modifier.blur(6.dp) else Modifier.alpha(0.32f)
                                    } else Modifier
                                ),
                            cursorBrush = SolidColor(p.accent),
                            textStyle = TextStyle(
                                color = p.muted,
                                fontSize = editorBodyFontSize,
                                fontWeight = if (note.bold) FontWeight.Bold else FontWeight.Normal,
                                fontStyle = if (note.italic) FontStyle.Italic else FontStyle.Normal,
                                textDecoration = decoration,
                                fontFamily = when (note.font) {
                                    "serif" -> FontFamily.Serif
                                    "mono" -> FontFamily.Monospace
                                    else -> FontFamily.SansSerif
                                },
                                lineHeight = editorBodyFontSize * 1.55f
                            ),
                            decorationBox = { inner ->
                                Box {
                                    if (note.body.isEmpty()) {
                                        Text(
                                            "Start writing securely…",
                                            color = p.subtle,
                                            fontSize = editorBodyFontSize
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        if (note.sensitive && !revealContent) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { revealContent = true },
                                contentAlignment = Alignment.Center
                            ) {
                                SpoilerShimmerVeil(Modifier.matchParentSize())
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        Modifier
                                            .size(34.dp)
                                            .shadow(6.dp, CircleShape, spotColor = p.accentGlow)
                                            .clip(CircleShape)
                                            .background(p.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Visibility, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    }
                                    Text(
                                        "Tap to reveal spoiler",
                                        color = p.text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Checklist section
                if (note.mode != "note") {
                    val isFullChecklist = note.mode == "checklist"
                    if (!isFullChecklist) {
                        HorizontalDivider(color = p.border, modifier = Modifier.padding(top = 16.dp, bottom = 12.dp))
                    } else {
                        Spacer(Modifier.height(14.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            if (isFullChecklist) "CHECKLIST · FULL VIEW" else "CHECKLIST",
                            color = p.subtle,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${note.tasks.count { it.done }}/${note.tasks.size} done",
                            color = p.accentText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (isFullChecklist && note.tasks.isNotEmpty()) {
                        val pct = note.tasks.count { it.done }.toFloat() / note.tasks.size
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(p.surface2)
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(p.accent)
                            )
                        }
                    }
                    if (note.tasks.isEmpty()) {
                        Text(
                            "Add your first task below.",
                            color = p.subtle,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(if (isFullChecklist) 9.dp else 7.dp)) {
                            note.tasks.forEach { task ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isFullChecklist) Modifier
                                                .clip(p.controlShape)
                                                .background(p.surface2)
                                                .border(1.dp, p.border, p.controlShape)
                                                .padding(horizontal = 11.dp, vertical = 10.dp)
                                            else Modifier.padding(vertical = 3.dp)
                                        )
                                        .clickable {
                                            onUpdate { old ->
                                                old.copy(tasks = old.tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it })
                                            }
                                        },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier
                                            .size(if (isFullChecklist) 19.dp else 17.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(if (task.done) p.accent else Color.Transparent)
                                            .border(1.5.dp, if (task.done) p.accent else p.subtle, RoundedCornerShape(5.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (task.done) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                    Text(
                                        task.text,
                                        color = if (task.done) p.text.copy(alpha = 0.55f) else p.text,
                                        fontSize = if (isFullChecklist) 13.sp else 12.sp,
                                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.weight(1f).padding(start = 10.dp)
                                    )
                                    Icon(
                                        Icons.Default.Close,
                                        "Remove task",
                                        tint = p.subtle,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                onUpdate { old -> old.copy(tasks = old.tasks.filterNot { it.id == task.id }) }
                                            }
                                    )
                                }
                            }
                        }
                    }

                    // Quick add task input
                    val dashColor = p.accent
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .then(
                                if (isFullChecklist) Modifier
                                    .clip(p.controlShape)
                                    .background(p.surface)
                                    .drawWithContent {
                                        drawContent()
                                        drawRoundRect(
                                            color = dashColor,
                                            style = Stroke(
                                                width = 1.2.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                            ),
                                            cornerRadius = CornerRadius(p.controlRadius.toPx(), p.controlRadius.toPx())
                                        )
                                    }
                                    .padding(horizontal = 11.dp, vertical = 10.dp)
                                else Modifier.padding(vertical = 4.dp)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, null, tint = p.accentText, modifier = Modifier.size(16.dp))
                        BasicTextField(
                            value = newTask,
                            onValueChange = { newTask = it },
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                            singleLine = true,
                            cursorBrush = SolidColor(p.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { addTaskNow() }),
                            textStyle = TextStyle(color = p.text, fontSize = 12.sp),
                            decorationBox = { inner ->
                                if (newTask.isEmpty()) Text("Add checklist item & press Enter…", color = p.subtle, fontSize = 12.sp)
                                inner()
                            }
                        )
                        if (newTask.isNotBlank()) {
                            Text(
                                "Add",
                                color = p.accentText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { addTaskNow() }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Attachments section
                HorizontalDivider(color = p.border, modifier = Modifier.padding(top = 18.dp, bottom = 10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(
                        "ATTACHMENTS",
                        color = p.subtle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (recording) stopRecording()
                                else audioPermission.launch(android.Manifest.permission.RECORD_AUDIO)
                            }
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (recording) Icons.Default.Stop else Icons.Default.Mic,
                            null,
                            tint = if (recording) p.danger else p.accentText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            if (recording) "Stop" else "Memo",
                            color = if (recording) p.danger else p.accentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onAttach)
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.AttachFile, null, tint = p.accentText, modifier = Modifier.size(14.dp))
                        Text(
                            "Add",
                            color = p.accentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 3.dp)
                        )
                    }
                }
                if (note.attachments.isEmpty()) {
                    Text("No files attached yet.", color = p.subtle, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        note.attachments.forEach { attachment ->
                            val removeThis = {
                                onUpdate { old -> old.copy(attachments = old.attachments.filterNot { it.id == attachment.id }) }
                            }
                            when {
                                attachment.mimeType.startsWith("audio") -> {
                                    VoiceMemoChip(
                                        attachment = attachment,
                                        isPlaying = playingAttachmentId == attachment.id,
                                        onTogglePlay = { togglePlayback(attachment) },
                                        onRemove = removeThis
                                    )
                                }
                                attachment.mimeType.startsWith("image") && attachment.bytesBase64.isNotBlank() -> {
                                    ImageAttachmentCard(
                                        attachment = attachment,
                                        onRemove = removeThis
                                    )
                                }
                                else -> {
                                    FileAttachmentChip(
                                        attachment = attachment,
                                        onRemove = removeThis
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(104.dp))
            }
        }

        // Multi-choice Typography Popover above Floating Glass Toolbar
        AnimatedVisibility(
            visible = formatOpen,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp)
        ) {
            Column(
                Modifier
                    .width(276.dp)
                    .shadow(18.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.25f), spotColor = Color.Black.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(18.dp))
                    .background(p.glass)
                    .border(1.dp, p.border, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "TEXT FORMAT",
                        color = p.subtle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                    Text(
                        "Reset",
                        color = p.accentText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            onUpdate {
                                it.copy(
                                    bold = false, italic = false, underline = false, strike = false,
                                    textSize = "medium", font = "sans"
                                )
                            }
                        }
                    )
                }

                // Type (multi-select)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Type", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FormatChipButton("B", note.bold, FontWeight.Bold, FontStyle.Normal, TextDecoration.None, Modifier.weight(1f)) {
                            onUpdate { it.copy(bold = !it.bold) }
                        }
                        FormatChipButton("I", note.italic, FontWeight.Normal, FontStyle.Italic, TextDecoration.None, Modifier.weight(1f), fontFamily = FontFamily.Serif) {
                            onUpdate { it.copy(italic = !it.italic) }
                        }
                        FormatChipButton("U", note.underline, FontWeight.Medium, FontStyle.Normal, TextDecoration.Underline, Modifier.weight(1f)) {
                            onUpdate { it.copy(underline = !it.underline) }
                        }
                        FormatChipButton("S", note.strike, FontWeight.Medium, FontStyle.Normal, TextDecoration.LineThrough, Modifier.weight(1f)) {
                            onUpdate { it.copy(strike = !it.strike) }
                        }
                    }
                }

                // Size
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Size", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("small" to "S", "medium" to "M", "large" to "L", "xl" to "XL").forEach { (id, lbl) ->
                            val active = note.textSize == id || (id == "small" && note.textSize == "s") || (id == "medium" && note.textSize == "m") || (id == "large" && note.textSize == "l")
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) p.accent else p.surface)
                                    .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(9.dp))
                                    .clickable { onUpdate { it.copy(textSize = id) } }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, color = if (active) Color.White else p.text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                // Font
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Font", color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("sans", "Sans", FontFamily.SansSerif),
                            Triple("serif", "Serif", FontFamily.Serif),
                            Triple("mono", "Mono", FontFamily.Monospace)
                        ).forEach { (id, lbl, fam) ->
                            val active = note.font == id
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (active) p.accent else p.surface)
                                    .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(9.dp))
                                    .clickable { onUpdate { it.copy(font = id) } }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    lbl,
                                    color = if (active) Color.White else p.text,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fam
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Glass Formatting Toolbar
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.22f), spotColor = Color.Black.copy(alpha = 0.22f))
                .clip(CircleShape)
                .background(p.glass)
                .border(1.dp, p.border, CircleShape)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val aaActive = formatOpen || hasActiveFormat
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (aaActive) p.accent else Color.Transparent)
                    .clickable { formatOpen = !formatOpen },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Aa",
                    color = if (aaActive) Color.White else p.muted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            ToolbarCircleBtn(Icons.AutoMirrored.Filled.FormatListBulleted, "Bullet list", false) {
                onUpdate { it.copy(body = if (it.body.isBlank()) "• New point" else it.body + "\n• New point") }
            }
            ToolbarCircleBtn(Icons.Default.CheckBox, "Add checkbox", false) {
                onUpdate {
                    it.copy(
                        mode = if (it.mode == "note") "both" else it.mode,
                        tasks = it.tasks + ChecklistItem(text = "New checklist item")
                    )
                }
            }
            ToolbarCircleBtn(Icons.Outlined.AttachFile, "Attach photo or file", false, onClick = onAttach)
            ToolbarCircleBtn(Icons.AutoMirrored.Outlined.DriveFileMove, "Move folder", false) {
                folderMenu = true
            }
            ToolbarCircleBtn(
                if (note.sensitive) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                "Toggle sensitive spoiler blur",
                active = note.sensitive
            ) {
                val turningOn = !note.sensitive
                onUpdate { it.copy(sensitive = turningOn) }
                revealContent = !turningOn
                onToast(if (turningOn) "Spoiler blur enabled" else "Spoiler blur removed")
            }
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .width(1.dp)
                    .height(18.dp)
                    .background(p.border)
            )
            ToolbarCircleBtn(
                Icons.Outlined.Delete,
                "Delete note",
                active = false,
                tintOverride = p.danger,
                onClick = onDelete
            )
        }
    }

    if (showFolderDialog) {
        FolderCreateDialog(
            nextPresetIndex = folders.size,
            onDismiss = { showFolderDialog = false },
            onCreate = { name, color ->
                showFolderDialog = false
                onCreateFolder(name, color)
                val safeName = name.trim().take(20)
                if (safeName.isNotEmpty()) onMove(safeName)
            }
        )
    }
}

@Composable
private fun FormatChipButton(
    label: String,
    active: Boolean,
    fontWeight: FontWeight,
    fontStyle: FontStyle,
    textDecoration: TextDecoration,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = FontFamily.SansSerif,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Box(
        modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) p.accent else p.surface)
            .border(1.dp, if (active) p.accent else p.border, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) Color.White else p.text,
            fontSize = 13.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textDecoration = textDecoration,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun ToolbarCircleBtn(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    tintOverride: Color? = null,
    onClick: () -> Unit
) {
    val p = LocalAppPalette.current
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (active) p.accent else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription,
            tint = tintOverride ?: if (active) Color.White else p.muted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun VoiceMemoChip(
    attachment: NoteAttachment,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onRemove: () -> Unit
) {
    val p = LocalAppPalette.current
    val baseHeights = remember { listOf(0.45f, 0.8f, 0.6f, 1.0f, 0.55f, 0.75f, 0.4f, 0.9f, 0.65f, 0.5f, 0.85f, 0.6f) }
    val transition = rememberInfiniteTransition(label = "wave")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wavePhase"
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(p.controlShape)
            .background(p.surface2)
            .border(1.dp, p.border, p.controlShape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(p.accent)
                .clickable(onClick = onTogglePlay),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                if (isPlaying) "Pause memo" else "Play memo",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Row(
            Modifier
                .weight(1f)
                .height(20.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            baseHeights.forEachIndexed { idx, base ->
                val animatedFactor = if (isPlaying) {
                    val shift = ((idx % 3) * 0.25f + animPhase) % 1f
                    0.42f + 0.58f * kotlin.math.abs(kotlin.math.sin(shift * Math.PI)).toFloat()
                } else base
                Box(
                    Modifier
                        .width(3.dp)
                        .fillMaxHeight(animatedFactor.coerceIn(0.28f, 1f))
                        .clip(CircleShape)
                        .background(p.accentText)
                )
            }
        }
        Text(
            attachment.duration.ifBlank { "0:12" },
            color = p.subtle,
            fontSize = 10.5.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(end = 6.dp)
        )
        Icon(
            Icons.Default.Close,
            "Remove memo",
            tint = p.subtle,
            modifier = Modifier
                .size(16.dp)
                .clickable(onClick = onRemove)
        )
    }
}

@Composable
private fun ImageAttachmentCard(
    attachment: NoteAttachment,
    onRemove: () -> Unit
) {
    val p = LocalAppPalette.current
    val bitmap = remember(attachment.id, attachment.bytesBase64) {
        runCatching {
            val bytes = Base64.decode(attachment.bytesBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (bitmap == null) {
        FileAttachmentChip(attachment, onRemove)
        return
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(p.controlShape)
            .border(1.dp, p.border, p.controlShape)
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = attachment.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.58f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${attachment.name} · ${formatAttachmentSize(attachment)}",
                color = Color.White,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Default.Close,
                "Remove image",
                tint = Color.White,
                modifier = Modifier
                    .size(15.dp)
                    .clickable(onClick = onRemove)
            )
        }
    }
}

@Composable
private fun FileAttachmentChip(
    attachment: NoteAttachment,
    onRemove: () -> Unit
) {
    val p = LocalAppPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(p.controlShape)
            .background(p.surface2)
            .border(1.dp, p.border, p.controlShape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(p.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Description, null, tint = p.accentText, modifier = Modifier.size(15.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(
                attachment.name,
                color = p.text,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${formatAttachmentSize(attachment)} · Encrypted",
                color = p.subtle,
                fontSize = 9.5.sp
            )
        }
        Icon(
            Icons.Default.Close,
            "Remove attachment",
            tint = p.subtle,
            modifier = Modifier
                .size(16.dp)
                .clickable(onClick = onRemove)
        )
    }
}

private fun formatAttachmentSize(attachment: NoteAttachment): String {
    if (attachment.duration.isNotBlank()) return attachment.duration
    val bytes = (attachment.bytesBase64.length * 3) / 4
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
    }
}

// ---------- Screen 4: Settings ----------
@Composable
fun SettingsScreen(
    vault: VaultData,
    uiPrefs: UiPreferences,
    isDecoy: Boolean,
    backupState: String = "idle",
    onBack: () -> Unit,
    onAppearance: () -> Unit,
    onAutoLock: (Int) -> Unit,
    onFaceUnlock: (Boolean) -> Unit,
    onFingerprintUnlock: (Boolean) -> Unit,
    onChangePin: () -> Unit,
    onDecoy: (Boolean) -> Unit,
    onBackupToggle: (Boolean) -> Unit,
    onBackupNow: () -> Unit,
    onRestore: () -> Unit,
    onTrash: () -> Unit
) {
    val p = LocalAppPalette.current
    val autoLocks = listOf(0 to "Immediately", 30 to "30 sec", 60 to "1 minute", 300 to "5 minutes")
    val selectedLock = autoLocks.firstOrNull { it.first == vault.autoLockSeconds } ?: autoLocks[2]
    val themeLabel = uiPrefs.theme.replaceFirstChar { it.uppercase(Locale.US) }
    val accentName = if (uiPrefs.accent == "custom") uiPrefs.customAccent.uppercase(Locale.US)
    else AccentPresets.firstOrNull { it.first == uiPrefs.accent }?.second ?: "Teal"
    val layoutLabel = if (uiPrefs.layout == "grid") "Grid" else "List"

    Column(
        Modifier
            .fillMaxSize()
            .background(p.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Settings",
                color = p.text,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Done",
                color = p.accentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Security & Lock
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SectionLabel("Security & lock", Modifier.padding(start = 4.dp))
                DynCard(Modifier.fillMaxWidth()) {
                    SettingsLine(
                        Icons.Outlined.Face,
                        "Face unlock",
                        "PIN still works as fallback",
                        p.accentText,
                        p.accentSoft
                    ) {
                        Switch(checked = vault.faceUnlock, onCheckedChange = onFaceUnlock, colors = secureSwitchColors(), modifier = Modifier.scale(0.84f))
                    }
                    SettingsDivider()
                    SettingsLine(
                        Icons.Default.Fingerprint,
                        "Fingerprint unlock",
                        "Use touch sensor to unlock",
                        p.accentText,
                        p.accentSoft
                    ) {
                        Switch(checked = vault.fingerprintUnlock, onCheckedChange = onFingerprintUnlock, colors = secureSwitchColors(), modifier = Modifier.scale(0.84f))
                    }
                    SettingsDivider()
                    SettingsLine(
                        Icons.Outlined.Timer,
                        "Auto-lock",
                        "Tap to change timeout",
                        p.accentText,
                        p.accentSoft,
                        trailing = selectedLock.second,
                        onClick = {
                            val idx = autoLocks.indexOf(selectedLock)
                            onAutoLock(autoLocks[(idx + 1) % autoLocks.size].first)
                        }
                    )
                    SettingsDivider()
                    SettingsLine(
                        Icons.Outlined.Key,
                        "Change PIN",
                        "Ask for current PIN first",
                        p.accentText,
                        p.accentSoft,
                        trailingIcon = Icons.Default.ChevronRight,
                        onClick = onChangePin
                    )
                    if (!isDecoy) {
                        SettingsDivider()
                        val amber = Color(0xFFF59E0B)
                        SettingsLine(
                            Icons.Outlined.Shield,
                            "Decoy vault",
                            if (vault.decoyEnabled) "Second PIN opens decoy notes" else "A second PIN opens fake notes",
                            amber,
                            amber.copy(alpha = 0.15f)
                        ) {
                            Switch(checked = vault.decoyEnabled, onCheckedChange = onDecoy, colors = secureSwitchColors(), modifier = Modifier.scale(0.84f))
                        }
                    }
                }
            }

            // Encrypted Backup
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SectionLabel("Encrypted backup", Modifier.padding(start = 4.dp))
                DynCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(p.success.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CloudUpload, null, tint = p.success, modifier = Modifier.size(16.dp))
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text("Encrypted backup", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Encrypted before leaving device", color = p.subtle, fontSize = 10.5.sp)
                            }
                            Switch(checked = vault.driveBackup, onCheckedChange = onBackupToggle, colors = secureSwitchColors(), modifier = Modifier.scale(0.84f))
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.surface2)
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = p.success, modifier = Modifier.size(13.dp))
                            Text(
                                "Last backup",
                                color = p.muted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 6.dp).weight(1f)
                            )
                            Text(
                                if (vault.lastBackup == 0L) "Not yet"
                                else DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(vault.lastBackup)),
                                color = p.text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onRestore,
                                shape = p.controlShape,
                                border = BorderStroke(1.dp, p.border),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Restore", color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            val btnColor = if (backupState == "success") p.success else p.accent
                            Button(
                                onClick = onBackupNow,
                                shape = p.controlShape,
                                colors = ButtonDefaults.buttonColors(containerColor = btnColor, contentColor = Color.White),
                                modifier = Modifier.weight(1.35f).height(42.dp)
                            ) {
                                when (backupState) {
                                    "loading" -> CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    "success" -> Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(15.dp))
                                    else -> Icon(Icons.Outlined.CloudUpload, null, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    when (backupState) {
                                        "loading" -> "Encrypting…"
                                        "success" -> "Backed up!"
                                        else -> "Back up now"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Personalize (no duplicate Dark Mode toggle)
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SectionLabel("Personalize", Modifier.padding(start = 4.dp))
                DynCard(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onAppearance)
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Palette, null, tint = p.accentText, modifier = Modifier.size(16.dp))
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text("Appearance", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("$themeLabel · $accentName · $layoutLabel", color = p.subtle, fontSize = 10.5.sp)
                        }
                        Box(
                            Modifier
                                .padding(end = 6.dp)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(p.accent)
                                .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                        )
                        Icon(Icons.Default.ChevronRight, null, tint = p.subtle, modifier = Modifier.size(18.dp))
                    }
                    SettingsDivider()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onTrash)
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(p.danger.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Delete, null, tint = p.danger, modifier = Modifier.size(16.dp))
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                            Text("Trash", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("30-day encrypted recovery", color = p.subtle, fontSize = 10.5.sp)
                        }
                        Box(
                            Modifier
                                .padding(end = 6.dp)
                                .clip(CircleShape)
                                .background(p.surface2)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                vault.trash.size.toString(),
                                color = p.muted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = p.subtle, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Bottom security status pill
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(p.controlShape)
                    .background(p.surface2)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Shield, null, tint = p.success, modifier = Modifier.size(15.dp))
                Text(
                    "AES-256-GCM active",
                    color = p.muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 6.dp).weight(1f)
                )
                Text(
                    "${vault.notes.size} notes encrypted",
                    color = p.text,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

// ---------- Screen 5: Appearance ----------
@Composable
fun AppearanceScreen(
    prefs: UiPreferences,
    onChange: (UiPreferences) -> Unit,
    onBack: () -> Unit
) {
    val p = LocalAppPalette.current
    var pickerOpen by remember { mutableStateOf(false) }
    val activeAccentName = if (prefs.accent == "custom") prefs.customAccent.uppercase(Locale.US)
    else AccentPresets.firstOrNull { it.first == prefs.accent }?.second ?: "Teal"

    Column(
        Modifier
            .fillMaxSize()
            .background(p.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Appearance",
                color = p.text,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Back",
                color = p.accentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Accent colour card with collapsible inline HSL picker
            DynCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Accent colour",
                            color = p.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            activeAccentName,
                            color = p.accentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AccentPresets.forEach { (id, _, hex) ->
                            val active = prefs.accent == id
                            val color = parseHexColor(hex)
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .then(
                                        if (active) Modifier
                                            .border(2.dp, color, CircleShape)
                                            .padding(3.dp)
                                        else Modifier
                                    )
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable {
                                        onChange(prefs.copy(accent = id, customAccent = hex))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        val isCustom = prefs.accent == "custom"
                        Box(
                            Modifier
                                .size(32.dp)
                                .then(
                                    if (isCustom || pickerOpen) Modifier
                                        .border(2.dp, parseHexColor(prefs.customAccent), CircleShape)
                                        .padding(3.dp)
                                    else Modifier
                                )
                                .clip(CircleShape)
                                .background(
                                    if (isCustom || pickerOpen) SolidColor(parseHexColor(prefs.customAccent))
                                    else Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981),
                                            Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF8B5CF6),
                                            Color(0xFFEC4899), Color(0xFFEF4444)
                                        )
                                    )
                                )
                                .clickable { pickerOpen = !pickerOpen },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (pickerOpen) Icons.Default.KeyboardArrowUp else Icons.Default.Add,
                                "Custom accent colour",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = pickerOpen) {
                        Column {
                            HorizontalDivider(color = p.border, modifier = Modifier.padding(vertical = 12.dp))
                            InlineHslColorPicker(
                                hex = prefs.customAccent,
                                onHexChange = { hex -> onChange(prefs.copy(accent = "custom", customAccent = hex)) },
                                onDone = { pickerOpen = false }
                            )
                        }
                    }
                }
            }

            SettingSegment(
                title = "Theme",
                options = listOf("light" to "Light", "dark" to "Dark", "system" to "System"),
                selected = prefs.theme
            ) { onChange(prefs.copy(theme = it)) }

            SettingSegment(
                title = "Text size",
                options = listOf("small" to "Small", "medium" to "Medium", "large" to "Large"),
                selected = prefs.textSize
            ) { onChange(prefs.copy(textSize = it)) }

            SettingSegment(
                title = "Note layout",
                options = listOf("list" to "List", "grid" to "Grid"),
                selected = prefs.layout
            ) { onChange(prefs.copy(layout = it)) }

            SettingSegment(
                title = "Corners",
                options = listOf("soft" to "Soft", "square" to "Square"),
                selected = prefs.corners
            ) { onChange(prefs.copy(corners = it)) }

            SettingSegment(
                title = "Lock screen",
                options = listOf("pin" to "PIN pad", "face" to "Face", "fingerprint" to "Fingerprint"),
                selected = prefs.lockStyle
            ) { onChange(prefs.copy(lockStyle = it)) }

            // Live Preview Card with flush-left accent bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 2.dp)) {
                SectionLabel("Live preview", Modifier.padding(start = 3.dp))
                DynCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().height(72.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .width(4.dp)
                                .fillMaxHeight()
                                .background(p.accent)
                        )
                        Column(Modifier.weight(1f).padding(horizontal = 13.dp, vertical = 10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Preview note",
                                    color = p.text,
                                    fontSize = (13.5f * p.fontScale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    Modifier
                                        .clip(CircleShape)
                                        .background(p.accentSoft)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "Personal",
                                        color = p.accentText,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                "All 5 screens update live as you tweak your vault.",
                                color = p.muted,
                                fontSize = (11.5f * p.fontScale).sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun SettingsDivider() {
    val p = LocalAppPalette.current
    HorizontalDivider(color = p.border, modifier = Modifier.padding(start = 52.dp))
}

@Composable
private fun SettingsLine(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconBg: Color,
    trailing: String? = null,
    trailingIcon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val p = LocalAppPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f).padding(start = 10.dp, end = 6.dp)) {
            Text(title, color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = p.subtle, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(
                trailing,
                color = p.accentText,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = if (trailingIcon != null) 4.dp else 0.dp)
            )
        }
        if (trailingIcon != null) {
            Icon(trailingIcon, null, tint = p.subtle, modifier = Modifier.size(18.dp))
        }
        trailingContent?.invoke()
    }
}

@Composable
private fun secureSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = LocalAppPalette.current.accent,
    checkedBorderColor = LocalAppPalette.current.accent,
    uncheckedThumbColor = Color.White,
    uncheckedTrackColor = LocalAppPalette.current.surface2,
    uncheckedBorderColor = LocalAppPalette.current.border
)

@Composable
private fun SettingSegment(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val p = LocalAppPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            title,
            color = p.muted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 2.dp)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .clip(p.controlShape)
                .background(p.surface2)
                .border(1.dp, p.border, p.controlShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEach { (value, label) ->
                val active = value == selected
                Box(
                    Modifier
                        .weight(1f)
                        .then(
                            if (active) Modifier.shadow(2.dp, p.innerControlShape, spotColor = p.shadowColor)
                            else Modifier
                        )
                        .clip(p.innerControlShape)
                        .background(if (active) p.accent else Color.Transparent)
                        .clickable { onSelect(value) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (active) Color.White else p.muted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ---------- Modals ----------
@Composable
fun PinChangeDialog(
    oldPin: String,
    newPin: String,
    confirm: String,
    onOldPin: (String) -> Unit,
    onNewPin: (String) -> Unit,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val p = LocalAppPalette.current
    AlertDialog(
        onDismissRequest = onCancel,
        shape = p.cardShape,
        containerColor = p.surface,
        title = { Text("Change vault PIN", color = p.text, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PinDialogField("Current PIN", oldPin, onOldPin)
                PinDialogField("New 4-digit PIN", newPin, onNewPin)
                PinDialogField("Confirm new PIN", confirm, onConfirm)
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                shape = p.controlShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White)
            ) { Text("Save PIN", fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel", color = p.muted) }
        }
    )
}

@Composable
fun PinEntryDialog(
    title: String,
    value: String,
    confirmLabel: String,
    onValue: (String) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val p = LocalAppPalette.current
    AlertDialog(
        onDismissRequest = onCancel,
        shape = p.cardShape,
        containerColor = p.surface,
        title = { Text(title, color = p.text, fontWeight = FontWeight.SemiBold) },
        text = { PinDialogField("Enter 4 digits", value, onValue) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = p.controlShape,
                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = Color.White)
            ) { Text(confirmLabel, fontWeight = FontWeight.SemiBold) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel", color = p.muted) }
        }
    )
}

@Composable
private fun PinDialogField(label: String, value: String, onValue: (String) -> Unit) {
    val p = LocalAppPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        shape = p.controlShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = p.accent,
            unfocusedBorderColor = p.border,
            focusedLabelColor = p.accentText,
            focusedTextColor = p.text,
            unfocusedTextColor = p.text
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun TrashDialog(
    trash: List<VaultNote>,
    onClose: () -> Unit,
    onRestore: (String) -> Unit,
    onEmpty: () -> Unit
) {
    val p = LocalAppPalette.current
    AlertDialog(
        onDismissRequest = onClose,
        shape = p.cardShape,
        containerColor = p.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Encrypted Trash (${trash.size})",
                    color = p.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.Close, "Close", tint = p.subtle, modifier = Modifier.size(18.dp).clickable(onClick = onClose))
            }
        },
        text = {
            if (trash.isEmpty()) {
                Text(
                    "Trash is empty. Deleted notes stay recoverable here for 30 days.",
                    color = p.muted,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
                )
            } else {
                LazyColumn(
                    Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(trash.size) { index ->
                        val note = trash[index]
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(p.controlShape)
                                .background(p.surface2)
                                .border(1.dp, p.border, p.controlShape)
                                .padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    note.title.ifBlank { "Untitled note" },
                                    color = p.text,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Deleted ${relativeDate(note.updatedAt).lowercase(Locale.getDefault())}",
                                    color = p.subtle,
                                    fontSize = 10.sp
                                )
                            }
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(p.accent)
                                    .clickable { onRestore(note.id) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("Restore", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (trash.isNotEmpty()) {
                Button(
                    onClick = onEmpty,
                    shape = p.controlShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.danger.copy(alpha = 0.15f),
                        contentColor = p.danger
                    )
                ) {
                    Text("Empty Trash permanently", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            if (trash.isEmpty()) {
                TextButton(onClick = onClose) { Text("Close", color = p.muted) }
            }
        }
    )
}

private fun expiryLabel(expiresAt: Long): String {
    if (expiresAt == -1L) return "1 view"
    if (expiresAt == 0L) return "off"
    val remaining = expiresAt - System.currentTimeMillis()
    return if (remaining <= 24 * 60 * 60 * 1000L) "24h" else "7d"
}

private fun relativeDate(epoch: Long): String {
    val diff = System.currentTimeMillis() - epoch
    return when {
        diff < 60 * 60 * 1000L -> "Just now"
        diff < 24 * 60 * 60 * 1000L -> "Today"
        diff < 2 * 24 * 60 * 60 * 1000L -> "Yesterday"
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epoch))
    }
}
