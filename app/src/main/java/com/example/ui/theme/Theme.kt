package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightLegalColorScheme = lightColorScheme(
    primary = NavyPrimaryLight,
    onPrimary = OnNavyPrimaryLight,
    primaryContainer = NavyContainerLight,
    onPrimaryContainer = OnNavyContainerLight,
    secondary = BronzeSecondaryLight,
    onSecondary = OnBronzeSecondaryLight,
    secondaryContainer = BronzeContainerLight,
    onSecondaryContainer = OnBronzeContainerLight,
    tertiary = SlateTealTertiaryLight,
    onTertiary = OnSlateTealLight,
    tertiaryContainer = SlateTealContainerLight,
    onTertiaryContainer = OnSlateTealContainerLight,
    background = IvoryBackgroundLight,
    onBackground = InkOnSurfaceLight,
    surface = PaperSurfaceLight,
    onSurface = InkOnSurfaceLight,
    surfaceVariant = ParchmentVariantLight,
    onSurfaceVariant = MutedInkLight,
    outline = OutlineParchmentLight,
    outlineVariant = OutlineParchmentLight,
    error = ErrorCrimsonLight
)

private val DarkLegalColorScheme = darkColorScheme(
    primary = SteelPrimaryDark,
    onPrimary = OnSteelPrimaryDark,
    primaryContainer = NavyContainerDark,
    onPrimaryContainer = OnNavyContainerDark,
    secondary = AntiqueBronzeDark,
    onSecondary = OnAntiqueBronzeDark,
    secondaryContainer = BronzeContainerDark,
    onSecondaryContainer = OnBronzeContainerDark,
    tertiary = MistTealTertiaryDark,
    onTertiary = OnMistTealDark,
    tertiaryContainer = SlateTealContainerDark,
    onTertiaryContainer = OnSlateTealContainerDark,
    background = MidnightBackgroundDark,
    onBackground = IvoryInkDark,
    surface = ElevatedNavySurfaceDark,
    onSurface = IvoryInkDark,
    surfaceVariant = DeepSlateVariantDark,
    onSurfaceVariant = MutedSteelInkDark,
    outline = OutlineNavyDark,
    outlineVariant = OutlineNavyDark,
    error = ErrorCoralDark
)

val LexiaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LexiaPyTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkLegalColorScheme else LightLegalColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LexiaTypography,
        shapes = LexiaShapes,
        content = content
    )
}
