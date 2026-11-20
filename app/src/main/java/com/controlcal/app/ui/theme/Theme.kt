package com.controlcal.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object CaloShapes {
    val Card = RoundedCornerShape(26.dp)
    val Block = RoundedCornerShape(16.dp)
    val Bar = RoundedCornerShape(10.dp)
    val Pill = CircleShape
}

object CaloSpacing {
    val Space1 = 4.dp
    val Space2 = 8.dp
    val Space3 = 12.dp
    val Space4 = 16.dp
    val Space5 = 20.dp
    val Space6 = 24.dp
    val Space8 = 32.dp
    val Space12 = 48.dp
}

private val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

val LocalCaloColors = staticCompositionLocalOf { CaloColors.Light }

object CaloTheme {
    val colors: CaloPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalCaloColors.current
}

private fun CaloPalette.toMaterialLightColorScheme(): ColorScheme = lightColorScheme(
    primary = brandStrong,
    onPrimary = onBrand,
    primaryContainer = brandSoft,
    onPrimaryContainer = brandInk,
    secondary = ink,
    onSecondary = surface,
    secondaryContainer = surface2,
    onSecondaryContainer = ink,
    tertiary = weight,
    onTertiary = onBrand,
    tertiaryContainer = surface2,
    onTertiaryContainer = ink,
    error = statusAlert,
    onError = onBrand,
    errorContainer = brandSoft,
    onErrorContainer = statusAlert,
    background = bg,
    onBackground = ink,
    surface = surface,
    onSurface = ink,
    surfaceVariant = surface2,
    onSurfaceVariant = inkMuted,
    surfaceContainerLowest = bg,
    surfaceContainerLow = bg,
    surfaceContainer = surface,
    surfaceContainerHigh = surface,
    surfaceContainerHighest = surface2,
    outline = outline,
    outlineVariant = outline,
    scrim = scrim,
)

private fun CaloPalette.toMaterialDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = brandStrong,
    onPrimary = onBrand,
    primaryContainer = brandSoft,
    onPrimaryContainer = brandInk,
    secondary = ink,
    onSecondary = surface,
    secondaryContainer = surface2,
    onSecondaryContainer = ink,
    tertiary = weight,
    onTertiary = onBrand,
    tertiaryContainer = surface2,
    onTertiaryContainer = ink,
    error = statusAlert,
    onError = onBrand,
    errorContainer = brandSoft,
    onErrorContainer = statusAlert,
    background = bg,
    onBackground = ink,
    surface = surface,
    onSurface = ink,
    surfaceVariant = surface2,
    onSurfaceVariant = inkMuted,
    surfaceContainerLowest = bg,
    surfaceContainerLow = bg,
    surfaceContainer = surface,
    surfaceContainerHigh = surface,
    surfaceContainerHighest = surface2,
    outline = outline,
    outlineVariant = outline,
    scrim = scrim,
)

private val LightColorScheme = CaloColors.Light.toMaterialLightColorScheme()
private val DarkColorScheme = CaloColors.Dark.toMaterialDarkColorScheme()

@Composable
fun ControlCalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is intentionally disabled per CaloApp Design System so brand colors never shift.
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val caloPalette = if (darkTheme) CaloColors.Dark else CaloColors.Light
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalCaloColors provides caloPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MaterialShapes,
            content = content,
        )
    }
}
