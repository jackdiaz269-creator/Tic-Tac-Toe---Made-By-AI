package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = LightPlayerX,
    onPrimary = LightTraySurface,
    primaryContainer = LightPlayerXContainer,
    onPrimaryContainer = LightPlayerX,
    secondary = LightPlayerO,
    onSecondary = LightTraySurface,
    secondaryContainer = LightPlayerOContainer,
    onSecondaryContainer = LightPlayerO,
    tertiary = LightWinGold,
    onTertiary = LightTraySurface,
    tertiaryContainer = LightWinContainer,
    onTertiaryContainer = LightInk,
    background = LightCanvasBottom,
    onBackground = LightInk,
    surface = LightTraySurface,
    onSurface = LightInk,
    surfaceVariant = LightTilePocket,
    onSurfaceVariant = LightInkMuted,
    outline = LightTrayBorder,
    outlineVariant = LightDivider,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPlayerX,
    onPrimary = DarkCanvasBottom,
    primaryContainer = DarkPlayerXContainer,
    onPrimaryContainer = DarkPlayerX,
    secondary = DarkPlayerO,
    onSecondary = DarkCanvasBottom,
    secondaryContainer = DarkPlayerOContainer,
    onSecondaryContainer = DarkPlayerO,
    tertiary = DarkWinGold,
    onTertiary = DarkCanvasBottom,
    tertiaryContainer = DarkWinContainer,
    onTertiaryContainer = DarkInk,
    background = DarkCanvasBottom,
    onBackground = DarkInk,
    surface = DarkTraySurface,
    onSurface = DarkInk,
    surfaceVariant = DarkTilePocket,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkTrayBorder,
    outlineVariant = DarkDivider,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

object TicTacToeThemeDefaults {
    val gameColors: GameColors
        @Composable
        @ReadOnlyComposable
        get() = LocalGameColors.current
}

@Composable
fun TicTacToeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val gameColors = if (darkTheme) DarkGameColors else LightGameColors

    CompositionLocalProvider(LocalGameColors provides gameColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
