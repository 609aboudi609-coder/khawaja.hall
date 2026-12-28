package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val KhawajaDarkColorScheme = darkColorScheme(
    primary = SteelBlue,
    onPrimary = Color(0xFF04131E),
    primaryContainer = SteelContainer,
    onPrimaryContainer = SteelBlue,
    secondary = EmeraldReady,
    onSecondary = Color(0xFF041F17),
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldReadyBright,
    tertiary = AmberWarn,
    onTertiary = Color(0xFF1F1502),
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberWarnBright,
    error = CrimsonBusy,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonBusyBright,
    background = BgObsidian,
    onBackground = TextPrimary,
    surface = SurfaceSlate,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BgObsidian,
    surfaceContainerLow = BgRail,
    surfaceContainer = SurfaceSlate,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = SurfacePressed,
    outline = BorderStrong,
    outlineVariant = BorderSubtle,
)

private val KhawajaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun AlKhawajaTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = KhawajaDarkColorScheme,
            typography = AppTypography,
            shapes = KhawajaShapes,
            content = content,
        )
    }
}
