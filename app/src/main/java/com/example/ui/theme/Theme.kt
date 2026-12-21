package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AstroDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = ObsidianNight,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanPrimary,
    secondary = AmberSecondary,
    onSecondary = ObsidianNight,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberSecondary,
    tertiary = EmeraldVisible,
    onTertiary = ObsidianNight,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldVisible,
    error = CoralWarning,
    onError = ObsidianNight,
    errorContainer = CoralContainer,
    onErrorContainer = CoralWarning,
    background = ObsidianNight,
    onBackground = TextPrimary,
    surface = SurfaceNavy,
    onSurface = TextPrimary,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = SurfaceNavy,
    surfaceContainer = CardSlate,
    surfaceContainerHigh = CardElevated,
    surfaceContainerHighest = BorderSubtle,
    outline = BorderSubtle,
    outlineVariant = CardElevated,
)

private val AstroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AstroPlanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AstroDarkColorScheme,
        typography = AstroTypography,
        shapes = AstroShapes,
        content = content,
    )
}
