package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light — Warm Cream Ceramic Tabletop
val LightCanvasTop = Color(0xFFFFFCF6)
val LightCanvasBottom = Color(0xFFEEE7DA)
val LightTraySurface = Color(0xFFFFFFFF)
val LightTrayBorder = Color(0xFFE2D9C9)
val LightTilePocket = Color(0xFFF5F0E6)
val LightTilePocketBorder = Color(0xFFE7DFD0)
val LightPlayerX = Color(0xFFD94E34)
val LightPlayerXContainer = Color(0xFFFCE8E3)
val LightPlayerO = Color(0xFF136F75)
val LightPlayerOContainer = Color(0xFFDEF0F1)
val LightWinGold = Color(0xFFD98E04)
val LightWinContainer = Color(0xFFFCF1D6)
val LightInk = Color(0xFF1F1C19)
val LightInkMuted = Color(0xFF6E675D)
val LightDivider = Color(0xFFDED5C6)
val LightChipSelected = Color(0xFF1F1C19)
val LightOnChipSelected = Color(0xFFFFFCF6)

// Dark — Midnight Slate Parlor
val DarkCanvasTop = Color(0xFF1A1F26)
val DarkCanvasBottom = Color(0xFF101318)
val DarkTraySurface = Color(0xFF1E232B)
val DarkTrayBorder = Color(0xFF2D3440)
val DarkTilePocket = Color(0xFF262C36)
val DarkTilePocketBorder = Color(0xFF333B48)
val DarkPlayerX = Color(0xFFFF7256)
val DarkPlayerXContainer = Color(0xFF3D211D)
val DarkPlayerO = Color(0xFF3DC7CE)
val DarkPlayerOContainer = Color(0xFF173438)
val DarkWinGold = Color(0xFFF5B83D)
val DarkWinContainer = Color(0xFF382C13)
val DarkInk = Color(0xFFF3EFE6)
val DarkInkMuted = Color(0xFF9EA5B1)
val DarkDivider = Color(0xFF353D4A)
val DarkChipSelected = Color(0xFFF3EFE6)
val DarkOnChipSelected = Color(0xFF14181E)

@Immutable
data class GameColors(
    val canvasTop: Color,
    val canvasBottom: Color,
    val traySurface: Color,
    val trayBorder: Color,
    val tilePocket: Color,
    val tilePocketBorder: Color,
    val playerX: Color,
    val playerXContainer: Color,
    val playerO: Color,
    val playerOContainer: Color,
    val winGold: Color,
    val winContainer: Color,
    val ink: Color,
    val inkMuted: Color,
    val divider: Color,
    val chipSelected: Color,
    val onChipSelected: Color,
    val isDark: Boolean,
)

val LightGameColors = GameColors(
    canvasTop = LightCanvasTop,
    canvasBottom = LightCanvasBottom,
    traySurface = LightTraySurface,
    trayBorder = LightTrayBorder,
    tilePocket = LightTilePocket,
    tilePocketBorder = LightTilePocketBorder,
    playerX = LightPlayerX,
    playerXContainer = LightPlayerXContainer,
    playerO = LightPlayerO,
    playerOContainer = LightPlayerOContainer,
    winGold = LightWinGold,
    winContainer = LightWinContainer,
    ink = LightInk,
    inkMuted = LightInkMuted,
    divider = LightDivider,
    chipSelected = LightChipSelected,
    onChipSelected = LightOnChipSelected,
    isDark = false,
)

val DarkGameColors = GameColors(
    canvasTop = DarkCanvasTop,
    canvasBottom = DarkCanvasBottom,
    traySurface = DarkTraySurface,
    trayBorder = DarkTrayBorder,
    tilePocket = DarkTilePocket,
    tilePocketBorder = DarkTilePocketBorder,
    playerX = DarkPlayerX,
    playerXContainer = DarkPlayerXContainer,
    playerO = DarkPlayerO,
    playerOContainer = DarkPlayerOContainer,
    winGold = DarkWinGold,
    winContainer = DarkWinContainer,
    ink = DarkInk,
    inkMuted = DarkInkMuted,
    divider = DarkDivider,
    chipSelected = DarkChipSelected,
    onChipSelected = DarkOnChipSelected,
    isDark = true,
)

val LocalGameColors = staticCompositionLocalOf { LightGameColors }
