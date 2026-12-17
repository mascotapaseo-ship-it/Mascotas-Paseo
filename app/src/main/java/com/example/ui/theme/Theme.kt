package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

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
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,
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
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark,
    outline = Line2Dark,
    outlineVariant = LineDark,
    error = DangerRedDark,
    onError = Color(0xFF3E0808),
    errorContainer = DangerBgDark,
    onErrorContainer = DangerRedDark
)

val PaseaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PaseaCostaTheme(
    themeMode: String = "light",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PaseaShapes
    ) {
        CompositionLocalProvider(
            LocalPaseaColors provides semanticColors,
            LocalContentColor provides colorScheme.onBackground,
            content = content
        )
    }
}
