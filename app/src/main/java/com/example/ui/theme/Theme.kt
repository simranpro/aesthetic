package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AestheticLightColorScheme = lightColorScheme(
    primary = OrchidPrimary,
    onPrimary = Color.White,
    primaryContainer = OrchidPrimaryContainer,
    onPrimaryContainer = DeepPlumInk,
    secondary = RoseBlushSecondary,
    onSecondary = Color.White,
    secondaryContainer = RoseBlushContainer,
    onSecondaryContainer = Color(0xFF47162A),
    tertiary = ChampagneTertiary,
    onTertiary = Color.White,
    tertiaryContainer = ChampagneContainer,
    onTertiaryContainer = Color(0xFF3E2613),
    background = CreamCanvas,
    onBackground = DeepPlumInk,
    surface = PorcelainSurface,
    onSurface = DeepPlumInk,
    surfaceVariant = SoftLavenderTint,
    onSurfaceVariant = MutedPlumSecondary,
    surfaceContainerLowest = PorcelainSurface,
    surfaceContainerLow = WarmPearlContainer,
    surfaceContainer = SoftLavenderTint,
    surfaceContainerHigh = BlushMistTint,
    outline = DelicateBorderLight,
    outlineVariant = Color(0xFFF0E7F2),
)

private val AestheticDarkColorScheme = darkColorScheme(
    primary = LuminousLavenderDark,
    onPrimary = Color(0xFF28123F),
    primaryContainer = LuminousLavenderContainerDark,
    onPrimaryContainer = PearlInkDark,
    secondary = SoftBlushDark,
    onSecondary = Color(0xFF421428),
    secondaryContainer = SoftBlushContainerDark,
    onSecondaryContainer = Color(0xFFFFD9E7),
    tertiary = WarmChampagneDark,
    onTertiary = Color(0xFF382210),
    tertiaryContainer = WarmChampagneContainerDark,
    onTertiaryContainer = Color(0xFFFFE4CA),
    background = ObsidianPlumCanvas,
    onBackground = PearlInkDark,
    surface = VelvetSurfaceDark,
    onSurface = PearlInkDark,
    surfaceVariant = VelvetElevatedDark,
    onSurfaceVariant = MutedLavenderDark,
    surfaceContainerLowest = ObsidianPlumCanvas,
    surfaceContainerLow = VelvetSurfaceDark,
    surfaceContainer = VelvetElevatedDark,
    surfaceContainerHigh = Color(0xFF302642),
    outline = DelicateBorderDark,
    outlineVariant = Color(0xFF2A2138),
)

val AestheticShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AestheticKeysTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AestheticDarkColorScheme else AestheticLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AestheticTypography,
        shapes = AestheticShapes,
        content = content,
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    AestheticKeysTheme(darkTheme = darkTheme, content = content)
}
