package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightNutriColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = MintOnSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = MintOnSecondaryContainer,
    tertiary = SaffronTertiary,
    onTertiary = SaffronOnTertiary,
    tertiaryContainer = SaffronTertiaryContainer,
    onTertiaryContainer = SaffronOnTertiaryContainer,
    background = BotanicalBackground,
    onBackground = BotanicalOnBackground,
    surface = BotanicalSurface,
    onSurface = BotanicalOnSurface,
    surfaceVariant = BotanicalSurfaceVariant,
    onSurfaceVariant = BotanicalOnSurfaceVariant,
    outline = BotanicalOutline,
    outlineVariant = BotanicalOutlineVariant,
    error = AlertRed,
    onError = AlertOnRed,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertOnRedContainer
)

private val DarkNutriColors = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldPrimaryContainer,
    onPrimaryContainer = DarkEmeraldOnPrimaryContainer,
    secondary = DarkMintSecondary,
    onSecondary = DarkMintOnSecondary,
    secondaryContainer = DarkMintSecondaryContainer,
    onSecondaryContainer = DarkMintOnSecondaryContainer,
    tertiary = DarkSaffronTertiary,
    onTertiary = DarkSaffronOnTertiary,
    tertiaryContainer = DarkSaffronTertiaryContainer,
    onTertiaryContainer = DarkSaffronOnTertiaryContainer,
    background = DarkBotanicalBackground,
    onBackground = DarkBotanicalOnBackground,
    surface = DarkBotanicalSurface,
    onSurface = DarkBotanicalOnSurface,
    surfaceVariant = DarkBotanicalSurfaceVariant,
    onSurfaceVariant = DarkBotanicalOnSurfaceVariant,
    outline = DarkBotanicalOutline,
    outlineVariant = DarkBotanicalOutlineVariant,
    error = AlertRedContainer,
    onError = AlertOnRedContainer,
    errorContainer = AlertRed,
    onErrorContainer = AlertOnRed
)

val NutriShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NutriAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isHindi: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkNutriColors else LightNutriColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = nutriTypography(isHindi = isHindi),
        shapes = NutriShapes,
        content = content
    )
}
