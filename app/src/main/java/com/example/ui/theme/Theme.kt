package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PaseaSemanticColors(
    val ok: Color,
    val okBg: Color,
    val warn: Color,
    val warnBg: Color,
    val danger: Color,
    val dangerBg: Color,
    val sun: Color,
    val sunBg: Color,
    val sunInk: Color,
    val seaGradientEnd: Color,
    val inkMuted: Color,
    val line: Color,
    val lineStrong: Color,
    val surfaceElevated: Color
)

private val LightSemanticColors = PaseaSemanticColors(
    ok = OkEmerald,
    okBg = OkBgLight,
    warn = WarnAmber,
    warnBg = WarnBgLight,
    danger = DangerRed,
    dangerBg = DangerBgLight,
    sun = SunAmber,
    sunBg = SunContainerLight,
    sunInk = SunInkLight,
    seaGradientEnd = SeaSecondary,
    inkMuted = MutedLight,
    line = LineLight,
    lineStrong = Line2Light,
    surfaceElevated = Surface2Light
)

private val DarkSemanticColors = PaseaSemanticColors(
    ok = OkEmeraldDark,
    okBg = OkBgDark,
    warn = WarnAmberDark,
    warnBg = WarnBgDark,
    danger = DangerRedDark,
    dangerBg = DangerBgDark,
    sun = SunAmber,
    sunBg = SunContainerDark,
    sunInk = SunInkDark,
    seaGradientEnd = SeaDark2,
    inkMuted = MutedDark,
    line = LineDark,
    lineStrong = Line2Dark,
    surfaceElevated = Surface2Dark
)

val LocalPaseaColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = SeaPrimary,
    onPrimary = Color.White,
    primaryContainer = SeaContainerLight,
    onPrimaryContainer = OnSeaContainerLight,
    secondary = SunAmber,
    onSecondary = SunInkLight,
    secondaryContainer = SunContainerLight,
    onSecondaryContainer = SunInkLight,
    tertiary = OkEmerald,
    onTertiary = Color.White,
    tertiaryContainer = OkBgLight,
    onTertiaryContainer = OkEmerald,
    background = BgLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = Surface2Light,
    onSurfaceVariant = Ink2Light,
    outline = Line2Light,
    outlineVariant = LineLight,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerBgLight,
    onErrorContainer = DangerRed
)

private val DarkColorScheme = darkColorScheme(
    primary = SeaDark,
    onPrimary = OnSeaDark,
    primaryContainer = SeaContainerDark,
    onPrimaryContainer = OnSeaContainerDark,
    secondary = SunAmber,
    onSecondary = Color(0xFF1A1200),
    secondaryContainer = SunContainerDark,
    onSecondaryContainer = SunInkDark,
    tertiary = OkEmeraldDark,
    onTertiary = Color(0xFF04261B),
    tertiaryContainer = OkBgDark,
    onTertiaryContainer = OkEmeraldDark,
    background = BgDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = Surface2Dark,
    onSurfaceVariant = Ink2Dark,
    outline = Line2Dark,
    outlineVariant = LineDark,
    error = DangerRedDark,
    onError = Color(0xFF3E0808),
    errorContainer = DangerBgDark,
    onErrorContainer = DangerRedDark
)

val PaseaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun PaseaCostaTheme(
    themeMode: String = "auto",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalPaseaColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PaseaShapes,
            content = content
        )
    }
}
