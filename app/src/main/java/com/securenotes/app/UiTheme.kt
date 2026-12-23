package com.securenotes.app

import android.app.Activity
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class UiPreferences(
    val theme: String = "light",
    val accent: String = "teal",
    val customAccent: String = "#0F766E",
    val textSize: String = "medium",
    val layout: String = "list",
    val corners: String = "soft",
    val lockStyle: String = "pin"
)

data class AccentSpec(
    val id: String,
    val name: String,
    val hex: String,
    val softLight: Color,
    val darkTextHex: String,
    val glow: Color
)

data class AppPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surface2: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val subtle: Color,
    val accent: Color,
    val accentText: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val glass: Color,
    val shadowColor: Color,
    val topHairline: Color,
    val cardRadius: Dp = 18.dp,
    val controlRadius: Dp = 12.dp,
    val logoRadiusFraction: Float = 0.24f,
    val fontScale: Float = 1f,
    val success: Color = Color(0xFF10B981),
    val warning: Color = Color(0xFFF59E0B),
    val danger: Color = Color(0xFFEF4444)
) {
    val cardShape: RoundedCornerShape get() = RoundedCornerShape(cardRadius)
    val controlShape: RoundedCornerShape get() = RoundedCornerShape(controlRadius)
    val innerControlShape: RoundedCornerShape get() = RoundedCornerShape((controlRadius - 3.dp).coerceAtLeast(2.dp))
}

val LocalAppPalette = staticCompositionLocalOf {
    UiPreferences().palette(dark = false)
}

val AccentSpecs = listOf(
    AccentSpec("teal", "Teal", "#0F766E", Color(0x210F766E), "#2DD4BF", Color(0x4714B8A6)),
    AccentSpec("cobalt", "Cobalt", "#2563EB", Color(0x212563EB), "#60A5FA", Color(0x473B82F6)),
    AccentSpec("plum", "Plum", "#7E3B6E", Color(0x267E3B6E), "#D98BC5", Color(0x40A855F7)),
    AccentSpec("terracotta", "Terracotta", "#B4533C", Color(0x24B4533C), "#F08B72", Color(0x42D97757)),
    AccentSpec("graphite", "Graphite", "#475569", Color(0x26475569), "#94A3B8", Color(0x4264748B))
)

val AccentPresets = AccentSpecs.map { Triple(it.id, it.name, it.hex) }

val FolderColorPresets = listOf(
    "#0F766E", "#2563EB", "#9333EA", "#E11D48", "#D97706", "#059669", "#0891B2", "#475569"
)

fun parseHexColor(hex: String, fallback: String = "#0F766E"): Color {
    val cleaned = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
    val parsed = runCatching { AndroidColor.parseColor(cleaned) }
        .getOrElse { AndroidColor.parseColor(fallback) }
    return Color(parsed)
}

fun hexToHsl(hex: String): Triple<Float, Float, Float> {
    val c = parseHexColor(hex)
    val r = c.red
    val g = c.green
    val b = c.blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    var h = 0f
    var s = 0f
    val l = (maxC + minC) / 2f
    if (maxC != minC) {
        val d = maxC - minC
        s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        h = when (maxC) {
            r -> (g - b) / d + (if (g < b) 6f else 0f)
            g -> (b - r) / d + 2f
            else -> (r - g) / d + 4f
        }
        h *= 60f
    }
    return Triple(h, s * 100f, l * 100f)
}

fun hslToHex(hue: Float, saturation: Float, lightness: Float): String {
    val h = ((hue % 360f) + 360f) % 360f
    val s = (saturation / 100f).coerceIn(0f, 1f)
    val l = (lightness / 100f).coerceIn(0f, 1f)
    val a = s * min(l, 1f - l)
    fun channel(n: Float): Int {
        val k = (n + h / 30f) % 12f
        val color = l - a * max(min(min(k - 3f, 9f - k), 1f), -1f)
        return (color * 255f).toInt().coerceIn(0, 255)
    }
    return "#%02X%02X%02X".format(Locale.US, channel(0f), channel(8f), channel(4f))
}

fun folderDisplayColor(hex: String, dark: Boolean): Color {
    val base = parseHexColor(hex)
    if (!dark) return base
    val presetMatch = when (hex.uppercase(Locale.US)) {
        "#0F766E" -> "#2DD4BF"
        "#2563EB" -> "#60A5FA"
        "#9333EA" -> "#C084FC"
        else -> null
    }
    if (presetMatch != null) return parseHexColor(presetMatch)
    val (h, s, l) = hexToHsl(hex)
    return parseHexColor(hslToHex(h, s.coerceIn(45f, 90f), max(l, 68f)))
}

fun accentHueShiftMatrix(accentColor: Color, dark: Boolean): ColorMatrix {
    val hex = "#%02X%02X%02X".format(
        Locale.US,
        (accentColor.red * 255).toInt().coerceIn(0, 255),
        (accentColor.green * 255).toInt().coerceIn(0, 255),
        (accentColor.blue * 255).toInt().coerceIn(0, 255)
    )
    val (h, s, _) = hexToHsl(hex)
    val hueDelta = ((h - 178f) + 540f) % 360f - 180f
    val rad = hueDelta * (PI / 180.0).toFloat()
    val cosV = cos(rad)
    val sinV = sin(rad)
    val lumR = 0.213f
    val lumG = 0.715f
    val lumB = 0.072f
    val hueMat = floatArrayOf(
        lumR + cosV * (1 - lumR) + sinV * (-lumR), lumG + cosV * (-lumG) + sinV * (-lumG), lumB + cosV * (-lumB) + sinV * (1 - lumB), 0f, 0f,
        lumR + cosV * (-lumR) + sinV * 0.143f, lumG + cosV * (1 - lumG) + sinV * 0.140f, lumB + cosV * (-lumB) + sinV * (-0.283f), 0f, 0f,
        lumR + cosV * (-lumR) + sinV * (-(1 - lumR)), lumG + cosV * (-lumG) + sinV * lumG, lumB + cosV * (1 - lumB) + sinV * lumB, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
    val satRatio = (s / 72f).coerceIn(0.42f, 1.55f)
    val brightRatio = if (dark) 1.02f else 1.09f
    val satMatrix = ColorMatrix().apply { setToSaturation(satRatio) }
    val brightMatrix = ColorMatrix().apply { setToScale(brightRatio, brightRatio, brightRatio, 1f) }
    val result = ColorMatrix(hueMat)
    result.timesAssign(satMatrix)
    result.timesAssign(brightMatrix)
    return result
}

fun UiPreferences.palette(dark: Boolean = theme != "light"): AppPalette {
    val spec = AccentSpecs.firstOrNull { it.id == accent }
    val accentHex = if (accent == "custom" || spec == null) customAccent else spec.hex
    val accentColor = parseHexColor(accentHex)
    val (h, s, l) = hexToHsl(accentHex)
    val darkText = if (spec != null && accent != "custom") {
        parseHexColor(spec.darkTextHex)
    } else {
        parseHexColor(hslToHex(h, s.coerceIn(45f, 90f), max(l, 68f)))
    }
    val softLight = spec?.softLight?.takeIf { accent != "custom" } ?: accentColor.copy(alpha = 0.14f)
    val glow = spec?.glow?.takeIf { accent != "custom" } ?: accentColor.copy(alpha = 0.30f)

    val fontScale = when (textSize) {
        "small" -> 0.92f
        "large" -> 1.1f
        else -> 1f
    }
    val isSquare = corners == "square"
    val cardR = if (isSquare) 7.dp else 18.dp
    val ctrlR = if (isSquare) 5.dp else 12.dp
    val logoFrac = if (isSquare) 0.14f else 0.24f

    return if (dark) AppPalette(
        isDark = true,
        background = Color(0xFF0F1315),
        surface = Color(0xFF171D20),
        surface2 = Color(0xFF21292D),
        border = Color(0x14FFFFFF),
        text = Color(0xFFF0F4F4),
        muted = Color(0xFF98A6AA),
        subtle = Color(0xFF667579),
        accent = accentColor,
        accentText = darkText,
        accentSoft = Color(0x17FFFFFF),
        accentGlow = glow,
        glass = Color(0xE0171D20),
        shadowColor = Color(0x59000000),
        topHairline = Color(0x14FFFFFF),
        cardRadius = cardR,
        controlRadius = ctrlR,
        logoRadiusFraction = logoFrac,
        fontScale = fontScale,
        success = Color(0xFF34D399),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171)
    ) else AppPalette(
        isDark = false,
        background = Color(0xFFF4F5F4),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFECEEED),
        border = Color(0x140F172A),
        text = Color(0xFF111618),
        muted = Color(0xFF5D686C),
        subtle = Color(0xFF8B9598),
        accent = accentColor,
        accentText = accentColor,
        accentSoft = softLight,
        accentGlow = glow,
        glass = Color(0xE0FFFFFF),
        shadowColor = Color(0x140F172A),
        topHairline = Color.Transparent,
        cardRadius = cardR,
        controlRadius = ctrlR,
        logoRadiusFraction = logoFrac,
        fontScale = fontScale,
        success = Color(0xFF10B981),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFEF4444)
    )
}

fun loadUiPreferences(activity: Activity): UiPreferences {
    val prefs = activity.getSharedPreferences("secure-notes-ui", Activity.MODE_PRIVATE)
    return UiPreferences(
        theme = prefs.getString("theme", "light") ?: "light",
        accent = prefs.getString("accent", "teal") ?: "teal",
        customAccent = prefs.getString("customAccent", "#0F766E") ?: "#0F766E",
        textSize = prefs.getString("textSize", "medium") ?: "medium",
        layout = prefs.getString("layout", "list") ?: "list",
        corners = prefs.getString("corners", "soft") ?: "soft",
        lockStyle = prefs.getString("lockStyle", "pin") ?: "pin"
    )
}

fun saveUiPreferences(activity: Activity, prefs: UiPreferences) {
    activity.getSharedPreferences("secure-notes-ui", Activity.MODE_PRIVATE).edit()
        .putString("theme", prefs.theme)
        .putString("accent", prefs.accent)
        .putString("customAccent", prefs.customAccent)
        .putString("textSize", prefs.textSize)
        .putString("layout", prefs.layout)
        .putString("corners", prefs.corners)
        .putString("lockStyle", prefs.lockStyle)
        .apply()
}

@Composable
fun SecureNotesTheme(
    prefs: UiPreferences,
    forceDarkSystemBars: Boolean = false,
    content: @Composable () -> Unit
) {
    val dark = when (prefs.theme) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val palette = prefs.palette(dark)
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val useDarkBars = dark || forceDarkSystemBars
        @Suppress("DEPRECATION")
        window.statusBarColor = AndroidColor.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = AndroidColor.TRANSPARENT
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !useDarkBars
            isAppearanceLightNavigationBars = !useDarkBars
        }
    }
    val scheme = if (dark) darkColorScheme(
        primary = palette.accentText,
        onPrimary = Color.White,
        background = palette.background,
        surface = palette.surface,
        surfaceVariant = palette.surface2,
        onBackground = palette.text,
        onSurface = palette.text,
        onSurfaceVariant = palette.muted,
        outline = palette.border,
        error = palette.danger
    ) else lightColorScheme(
        primary = palette.accent,
        onPrimary = Color.White,
        background = palette.background,
        surface = palette.surface,
        surfaceVariant = palette.surface2,
        onBackground = palette.text,
        onSurface = palette.text,
        onSurfaceVariant = palette.muted,
        outline = palette.border,
        error = palette.danger
    )
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
