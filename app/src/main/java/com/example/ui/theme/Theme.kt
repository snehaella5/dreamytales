package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DreamtaleDarkColorScheme = darkColorScheme(
    primary = IrisViolet,
    onPrimary = ObsidianNight,
    primaryContainer = ElectricViolet.copy(alpha = 0.28f),
    onPrimaryContainer = PearlWhite,
    secondary = MoonlightCyan,
    onSecondary = ObsidianNight,
    secondaryContainer = MoonlightCyan.copy(alpha = 0.18f),
    onSecondaryContainer = MoonlightCyan,
    tertiary = LanternGold,
    onTertiary = ObsidianNight,
    tertiaryContainer = LanternGold.copy(alpha = 0.2f),
    onTertiaryContainer = LanternGold,
    background = ObsidianNight,
    onBackground = PearlWhite,
    surface = MidnightNavy,
    onSurface = PearlWhite,
    surfaceVariant = IndigoSurface,
    onSurfaceVariant = MistLavender,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = IndigoSurface,
    surfaceContainerHigh = SlateViolet,
    surfaceContainerHighest = DeepOutline,
    outline = DeepOutline,
    outlineVariant = SlateViolet,
    error = StarlightError,
    onError = ObsidianNight
)

val DreamtaleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DreamtaleDarkColorScheme,
        typography = DreamtaleTypography,
        shapes = DreamtaleShapes,
        content = content
    )
}
