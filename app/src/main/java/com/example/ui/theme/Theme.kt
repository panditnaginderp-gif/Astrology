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
data class JyotishSemanticColors(
    val shubhAccent: Color,
    val shubhContainer: Color,
    val ashubhAccent: Color,
    val ashubhContainer: Color,
    val mishritAccent: Color,
    val mishritContainer: Color,
    val goldAccent: Color,
    val isDark: Boolean,
)

val LocalJyotishColors = staticCompositionLocalOf {
    JyotishSemanticColors(
        shubhAccent = ShubhEmeraldLight,
        shubhContainer = ShubhEmeraldContainerLight,
        ashubhAccent = AshubhCrimsonLight,
        ashubhContainer = AshubhCrimsonContainerLight,
        mishritAccent = MishritAmberLight,
        mishritContainer = MishritAmberContainerLight,
        goldAccent = AntiqueGoldSecondary,
        isDark = false,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = KumkumPrimary,
    onPrimary = KumkumOnPrimary,
    primaryContainer = KumkumContainer,
    onPrimaryContainer = KumkumOnContainer,
    secondary = AntiqueGoldSecondary,
    onSecondary = AntiqueGoldOnSecondary,
    secondaryContainer = AntiqueGoldContainer,
    onSecondaryContainer = AntiqueGoldOnContainer,
    tertiary = CelestialIndigoTertiary,
    onTertiary = CelestialIndigoOnTertiary,
    tertiaryContainer = CelestialIndigoContainer,
    onTertiaryContainer = CelestialIndigoOnContainer,
    background = ParchmentBackground,
    onBackground = RichInk,
    surface = ParchmentSurface,
    onSurface = RichInk,
    surfaceVariant = ParchmentSurfaceContainer,
    onSurfaceVariant = WarmSepiaInk,
    surfaceContainerLowest = ParchmentSurfaceContainerLowest,
    surfaceContainerLow = ParchmentSurfaceContainerLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceContainerHigh,
    surfaceContainerHighest = ParchmentSurfaceContainerHighest,
    outline = ManuscriptOutline,
    outlineVariant = ManuscriptOutlineVariant,
    error = AshubhCrimsonLight,
    onError = Color.White,
    errorContainer = AshubhCrimsonContainerLight,
    onErrorContainer = AshubhCrimsonLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = RadiantGoldDark,
    onPrimary = RadiantGoldOnDark,
    primaryContainer = RadiantGoldContainerDark,
    onPrimaryContainer = RadiantGoldOnContainerDark,
    secondary = SoftSaffronDark,
    onSecondary = SoftSaffronOnDark,
    secondaryContainer = SoftSaffronContainerDark,
    onSecondaryContainer = SoftSaffronOnContainerDark,
    tertiary = StarlightMistDark,
    onTertiary = StarlightMistOnDark,
    tertiaryContainer = StarlightMistContainerDark,
    onTertiaryContainer = StarlightMistOnContainerDark,
    background = MidnightBackground,
    onBackground = MoonstoneInk,
    surface = MidnightSurface,
    onSurface = MoonstoneInk,
    surfaceVariant = MidnightSurfaceContainer,
    onSurfaceVariant = SoftStarInk,
    surfaceContainerLowest = MidnightSurfaceContainerLowest,
    surfaceContainerLow = MidnightSurfaceContainerLow,
    surfaceContainer = MidnightSurfaceContainer,
    surfaceContainerHigh = MidnightSurfaceContainerHigh,
    surfaceContainerHighest = MidnightSurfaceContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = AshubhCrimsonDark,
    onError = Color(0xFF450B0A),
    errorContainer = AshubhCrimsonContainerDark,
    onErrorContainer = AshubhCrimsonDark,
)

val JyotishShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        JyotishSemanticColors(
            shubhAccent = ShubhEmeraldDark,
            shubhContainer = ShubhEmeraldContainerDark,
            ashubhAccent = AshubhCrimsonDark,
            ashubhContainer = AshubhCrimsonContainerDark,
            mishritAccent = MishritAmberDark,
            mishritContainer = MishritAmberContainerDark,
            goldAccent = RadiantGoldDark,
            isDark = true,
        )
    } else {
        JyotishSemanticColors(
            shubhAccent = ShubhEmeraldLight,
            shubhContainer = ShubhEmeraldContainerLight,
            ashubhAccent = AshubhCrimsonLight,
            ashubhContainer = AshubhCrimsonContainerLight,
            mishritAccent = MishritAmberLight,
            mishritContainer = MishritAmberContainerLight,
            goldAccent = AntiqueGoldSecondary,
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalJyotishColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JyotishTypography,
            shapes = JyotishShapes,
            content = content,
        )
    }
}
