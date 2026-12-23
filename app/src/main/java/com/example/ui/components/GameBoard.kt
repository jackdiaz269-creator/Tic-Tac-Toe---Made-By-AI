package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameOutcome
import com.example.game.Player
import com.example.ui.theme.TicTacToeThemeDefaults

@Composable
fun GameBoard(
    board: List<Player?>,
    outcome: GameOutcome,
    lastMoveIndex: Int?,
    isInteractionEnabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val winningCells = (outcome as? GameOutcome.Win)?.line?.cells?.toSet().orEmpty()
    val winningLine = (outcome as? GameOutcome.Win)?.line

    val strikeProgress = remember { Animatable(0f) }
    LaunchedEffect(winningLine) {
        if (winningLine != null) {
            strikeProgress.snapTo(0f)
            strikeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        } else {
            strikeProgress.snapTo(0f)
        }
    }

    val trayShape = RoundedCornerShape(30.dp)

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("game_board"),
        shape = trayShape,
        color = gameColors.traySurface,
        tonalElevation = if (gameColors.isDark) 4.dp else 2.dp,
        shadowElevation = if (gameColors.isDark) 8.dp else 10.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(width = 1.5.dp, color = gameColors.trayBorder, shape = trayShape)
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (row in 0..2) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (col in 0..2) {
                            val index = row * 3 + col
                            val occupant = board[index]
                            val isWinning = index in winningCells
                            val isLastMove = index == lastMoveIndex && winningCells.isEmpty()
                            val dimmed = outcome is GameOutcome.Win && !isWinning

                            BoardCell(
                                index = index,
                                row = row,
                                col = col,
                                occupant = occupant,
                                isWinning = isWinning,
                                isLastMove = isLastMove,
                                isDimmed = dimmed,
                                enabled = isInteractionEnabled && occupant == null && outcome is GameOutcome.InProgress,
                                onClick = { onCellClick(index) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Winning strike-through line overlay drawn directly in cell-center coordinates
            if (winningLine != null && strikeProgress.value > 0f) {
                val winnerColor = when ((outcome as? GameOutcome.Win)?.winner) {
                    Player.X -> gameColors.playerX
                    Player.O -> gameColors.playerO
                    null -> gameColors.winGold
                }
                val goldColor = gameColors.winGold

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gapPx = 10.dp.toPx()
                    val cellW = (size.width - gapPx * 2f) / 3f
                    val cellH = (size.height - gapPx * 2f) / 3f

                    fun centerOf(cellIndex: Int): Offset {
                        val r = cellIndex / 3
                        val c = cellIndex % 3
                        return Offset(
                            x = c * (cellW + gapPx) + cellW / 2f,
                            y = r * (cellH + gapPx) + cellH / 2f,
                        )
                    }

                    val start = centerOf(winningLine.startIndex)
                    val end = centerOf(winningLine.endIndex)
                    val direction = end - start
                    val length = kotlin.math.hypot(direction.x, direction.y)
                    val unit = if (length > 0f) Offset(direction.x / length, direction.y / length) else Offset.Zero
                    val overshoot = minOf(cellW, cellH) * 0.28f

                    val lineStart = start - unit * overshoot
                    val lineEnd = end + unit * overshoot
                    val currentEnd = Offset(
                        x = lineStart.x + (lineEnd.x - lineStart.x) * strikeProgress.value,
                        y = lineStart.y + (lineEnd.y - lineStart.y) * strikeProgress.value,
                    )

                    // Soft outer glow
                    drawLine(
                        color = goldColor.copy(alpha = 0.35f),
                        start = lineStart,
                        end = currentEnd,
                        strokeWidth = 18.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    // Crisp inner winning stroke
                    drawLine(
                        color = winnerColor,
                        start = lineStart,
                        end = currentEnd,
                        strokeWidth = 7.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    // Specular white center highlight
                    drawLine(
                        color = Color.White.copy(alpha = 0.65f),
                        start = lineStart,
                        end = currentEnd,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    row: Int,
    col: Int,
    occupant: Player?,
    isWinning: Boolean,
    isLastMove: Boolean,
    isDimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "cell_press_scale",
    )

    val drawProgress = remember { Animatable(0f) }
    LaunchedEffect(occupant) {
        if (occupant != null) {
            drawProgress.snapTo(0f)
            drawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
            )
        } else {
            drawProgress.snapTo(0f)
        }
    }

    val winPulseScale by animateFloatAsState(
        targetValue = if (isWinning) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "win_pulse_scale",
    )

    val cellBackground by animateColorAsState(
        targetValue = when {
            isWinning && occupant == Player.X -> gameColors.playerXContainer
            isWinning && occupant == Player.O -> gameColors.playerOContainer
            else -> gameColors.tilePocket
        },
        animationSpec = tween(durationMillis = 220),
        label = "cell_bg",
    )

    val cellBorder by animateColorAsState(
        targetValue = when {
            isWinning -> gameColors.winGold
            isLastMove && occupant == Player.X -> gameColors.playerX.copy(alpha = 0.45f)
            isLastMove && occupant == Player.O -> gameColors.playerO.copy(alpha = 0.45f)
            else -> gameColors.tilePocketBorder
        },
        animationSpec = tween(durationMillis = 220),
        label = "cell_border",
    )

    val cdText = when {
        occupant == null -> stringResource(R.string.cd_cell_empty, row + 1, col + 1)
        isWinning -> stringResource(R.string.cd_cell_winning, row + 1, col + 1, occupant.symbol)
        else -> stringResource(R.string.cd_cell_occupied, row + 1, col + 1, occupant.symbol)
    }

    val shape = RoundedCornerShape(20.dp)
    val markAlpha = if (isDimmed) 0.4f else 1f

    Box(
        modifier = modifier
            .scale(pressScale * winPulseScale)
            .clip(shape)
            .background(cellBackground)
            .border(
                width = if (isWinning || isLastMove) 2.dp else 1.dp,
                color = cellBorder,
                shape = shape,
            )
            .semantics { contentDescription = cdText }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = gameColors.ink.copy(alpha = 0.12f),
                ),
                onClick = onClick,
            )
            .testTag("board_cell_$index"),
        contentAlignment = Alignment.Center,
    ) {
        if (occupant != null) {
            val markColor = when (occupant) {
                Player.X -> gameColors.playerX
                Player.O -> gameColors.playerO
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
            ) {
                val progress = drawProgress.value
                val strokeWidth = (size.minDimension * 0.21f).coerceIn(10.dp.toPx(), 20.dp.toPx())

                if (occupant == Player.X) {
                    val p1 = (progress * 2f).coerceIn(0f, 1f)
                    val p2 = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)

                    if (p1 > 0f) {
                        val end1 = Offset(size.width * p1, size.height * p1)
                        drawLine(
                            color = markColor.copy(alpha = markAlpha),
                            start = Offset(0f, 0f),
                            end = end1,
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                    if (p2 > 0f) {
                        val end2 = Offset(size.width * (1f - p2), size.height * p2)
                        drawLine(
                            color = markColor.copy(alpha = markAlpha),
                            start = Offset(size.width, 0f),
                            end = end2,
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                } else {
                    drawArc(
                        color = markColor.copy(alpha = markAlpha),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }
        }

        // Subtle last-move dot tucked in the top-right corner
        if (isLastMove && occupant != null) {
            val dotColor = if (occupant == Player.X) gameColors.playerX else gameColors.playerO
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(9.dp),
            ) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(
                        color = dotColor,
                        radius = size.minDimension / 2f,
                    )
                }
            }
        }
    }
}
