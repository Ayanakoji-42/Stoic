package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val StoicLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmParchment,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = EarthyBronze,
    onSecondary = WarmParchment,
    secondaryContainer = EarthyBronzeContainer,
    onSecondaryContainer = OnEarthyBronzeContainer,
    tertiary = StoneGrey,
    onTertiary = WarmParchment,
    tertiaryContainer = StoneGreyContainer,
    onTertiaryContainer = DeepCharcoalInk,
    background = WarmCream,
    onBackground = DeepCharcoalInk,
    surface = WarmParchment,
    onSurface = DeepCharcoalInk,
    surfaceVariant = SoftLinen,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = WarmParchment,
    surfaceContainerLow = ColorTokens.LightLow,
    surfaceContainer = SoftLinen,
    surfaceContainerHigh = DeepLinen,
    surfaceContainerHighest = ColorTokens.LightHighest,
    outline = LightOutline,
    outlineVariant = LightHairline,
    error = MutedCrimson,
    onError = WarmParchment
)

private val StoicDarkColorScheme = darkColorScheme(
    primary = SageForest,
    onPrimary = OnSageForest,
    primaryContainer = SageForestContainer,
    onPrimaryContainer = OnSageForestContainer,
    secondary = WarmSand,
    onSecondary = OnWarmSand,
    secondaryContainer = WarmSandContainer,
    onSecondaryContainer = OnWarmSandContainer,
    tertiary = DarkStone,
    onTertiary = DeepCharcoal,
    tertiaryContainer = CharcoalVariant,
    onTertiaryContainer = CreamInk,
    background = DeepCharcoal,
    onBackground = CreamInk,
    surface = CharcoalSurface,
    onSurface = CreamInk,
    surfaceVariant = CharcoalVariant,
    onSurfaceVariant = SoftGreyInk,
    surfaceContainerLowest = ColorTokens.DarkLowest,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = CharcoalVariant,
    surfaceContainerHighest = ColorTokens.DarkHighest,
    outline = DarkOutline,
    outlineVariant = DarkHairline,
    error = SoftTerracotta,
    onError = DeepCharcoal
)

private object ColorTokens {
    val LightLow = androidx.compose.ui.graphics.Color(0xFFF3EEE4)
    val LightHighest = androidx.compose.ui.graphics.Color(0xFFDDD5C5)
    val DarkLowest = androidx.compose.ui.graphics.Color(0xFF111412)
    val DarkHighest = androidx.compose.ui.graphics.Color(0xFF343C36)
}

@Composable
fun StoicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Deliberately use our curated journal palette rather than dynamic wallpaper colors
    // so the calm charcoal / warm cream / forest green identity stays consistent.
    val colorScheme = if (darkTheme) StoicDarkColorScheme else StoicLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = StoicTypography,
        shapes = StoicShapes,
        content = content
    )
}
