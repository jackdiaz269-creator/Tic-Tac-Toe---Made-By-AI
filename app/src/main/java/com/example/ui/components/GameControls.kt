package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.GameUiState
import com.example.game.Player
import com.example.game.RoundRecord
import com.example.game.ScoreboardState
import com.example.ui.theme.TicTacToeThemeDefaults
import java.text.DateFormat
import java.util.Date

@Composable
fun GameHeader(
    hapticsEnabled: Boolean,
    isDark: Boolean,
    onToggleHaptics: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = gameColors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.subtitle_tabletop),
                style = MaterialTheme.typography.labelMedium,
                color = gameColors.inkMuted,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier.testTag("history_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.cd_open_history),
                    tint = gameColors.ink,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier.testTag("haptics_toggle_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Vibration,
                    contentDescription = stringResource(R.string.cd_toggle_haptics),
                    tint = if (hapticsEnabled) gameColors.playerO else gameColors.inkMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("theme_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = gameColors.ink,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun ModeAndDifficultyBar(
    mode: GameMode,
    difficulty: Difficulty,
    humanSymbol: Player,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectHumanSymbol: (Player) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Segmented pill switcher: vs AI / 2 Player
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = gameColors.tilePocket,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, gameColors.tilePocketBorder, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ModePill(
                    selected = mode == GameMode.VS_AI,
                    label = stringResource(R.string.mode_vs_ai),
                    icon = Icons.Rounded.SmartToy,
                    onClick = { onSelectMode(GameMode.VS_AI) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_vs_ai_button"),
                )
                ModePill(
                    selected = mode == GameMode.TWO_PLAYER,
                    label = stringResource(R.string.mode_two_player),
                    icon = Icons.Rounded.People,
                    onClick = { onSelectMode(GameMode.TWO_PLAYER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_two_player_button"),
                )
            }
        }

        // Expandable AI settings row
        AnimatedVisibility(
            visible = mode == GameMode.VS_AI,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DifficultyChip(
                        label = stringResource(R.string.difficulty_easy),
                        selected = difficulty == Difficulty.EASY,
                        onClick = { onSelectDifficulty(Difficulty.EASY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("difficulty_easy_chip"),
                    )
                    DifficultyChip(
                        label = stringResource(R.string.difficulty_medium),
                        selected = difficulty == Difficulty.MEDIUM,
                        onClick = { onSelectDifficulty(Difficulty.MEDIUM) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("difficulty_medium_chip"),
                    )
                    DifficultyChip(
                        label = stringResource(R.string.difficulty_hard),
                        selected = difficulty == Difficulty.HARD,
                        onClick = { onSelectDifficulty(Difficulty.HARD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("difficulty_hard_chip"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.label_play_as),
                        style = MaterialTheme.typography.labelMedium,
                        color = gameColors.inkMuted,
                    )
                    Spacer(Modifier.width(10.dp))
                    SymbolChoiceChip(
                        symbol = Player.X,
                        selected = humanSymbol == Player.X,
                        accentColor = gameColors.playerX,
                        containerColor = gameColors.playerXContainer,
                        onClick = { onSelectHumanSymbol(Player.X) },
                        modifier = Modifier.testTag("pick_symbol_x"),
                    )
                    Spacer(Modifier.width(8.dp))
                    SymbolChoiceChip(
                        symbol = Player.O,
                        selected = humanSymbol == Player.O,
                        accentColor = gameColors.playerO,
                        containerColor = gameColors.playerOContainer,
                        onClick = { onSelectHumanSymbol(Player.O) },
                        modifier = Modifier.testTag("pick_symbol_o"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val bgColor by animateColorAsState(
        targetValue = if (selected) gameColors.chipSelected else Color.Transparent,
        animationSpec = tween(180),
        label = "mode_pill_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) gameColors.onChipSelected else gameColors.inkMuted,
        animationSpec = tween(180),
        label = "mode_pill_fg",
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DifficultyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val bgColor by animateColorAsState(
        targetValue = if (selected) gameColors.traySurface else gameColors.tilePocket.copy(alpha = 0.7f),
        animationSpec = tween(160),
        label = "diff_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) gameColors.ink else gameColors.tilePocketBorder,
        animationSpec = tween(160),
        label = "diff_border",
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) gameColors.ink else gameColors.inkMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SymbolChoiceChip(
    symbol: Player,
    selected: Boolean,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val bg by animateColorAsState(
        targetValue = if (selected) containerColor else gameColors.tilePocket,
        animationSpec = tween(160),
        label = "sym_bg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) accentColor else gameColors.tilePocketBorder,
        animationSpec = tween(160),
        label = "sym_border",
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(width = if (selected) 1.5.dp else 1.dp, color = border, shape = RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol.symbol,
            style = MaterialTheme.typography.titleLarge,
            color = if (selected) accentColor else gameColors.inkMuted,
        )
    }
}

@Composable
fun ScoreboardRow(
    state: GameUiState,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val xLabel = when {
        state.mode == GameMode.TWO_PLAYER -> stringResource(R.string.player_x_label)
        state.humanSymbol == Player.X -> stringResource(R.string.you_label, Player.X.symbol)
        else -> stringResource(R.string.ai_label, Player.X.symbol)
    }
    val oLabel = when {
        state.mode == GameMode.TWO_PLAYER -> stringResource(R.string.player_o_label)
        state.humanSymbol == Player.O -> stringResource(R.string.you_label, Player.O.symbol)
        else -> stringResource(R.string.ai_label, Player.O.symbol)
    }

    val outcome = state.outcome
    val isXActive = (outcome is GameOutcome.InProgress && state.currentTurn == Player.X) ||
        (outcome is GameOutcome.Win && outcome.winner == Player.X)
    val isOActive = (outcome is GameOutcome.InProgress && state.currentTurn == Player.O) ||
        (outcome is GameOutcome.Win && outcome.winner == Player.O)

    val score: ScoreboardState = state.scoreboard

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scoreboard_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ScoreCard(
            label = xLabel,
            score = score.xWins,
            accentColor = gameColors.playerX,
            activeContainer = gameColors.playerXContainer,
            isActive = isXActive,
            streakCount = if (score.streakHolder == Player.X && score.streakCount >= 2) score.streakCount else 0,
            modifier = Modifier.weight(1f),
        )
        ScoreCard(
            label = stringResource(R.string.draws_label),
            score = score.draws,
            accentColor = gameColors.inkMuted,
            activeContainer = gameColors.winContainer,
            isActive = outcome is GameOutcome.Draw,
            streakCount = 0,
            modifier = Modifier.weight(0.85f),
        )
        ScoreCard(
            label = oLabel,
            score = score.oWins,
            accentColor = gameColors.playerO,
            activeContainer = gameColors.playerOContainer,
            isActive = isOActive,
            streakCount = if (score.streakHolder == Player.O && score.streakCount >= 2) score.streakCount else 0,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ScoreCard(
    label: String,
    score: Int,
    accentColor: Color,
    activeContainer: Color,
    isActive: Boolean,
    streakCount: Int,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val bgColor by animateColorAsState(
        targetValue = if (isActive) activeContainer else gameColors.traySurface,
        animationSpec = tween(220),
        label = "score_card_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accentColor else gameColors.trayBorder,
        animationSpec = tween(220),
        label = "score_card_border",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        shadowElevation = if (isActive) 4.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isActive) 1.8.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) accentColor else gameColors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            AnimatedContent(
                targetState = score,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "score_value",
            ) { value ->
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = gameColors.ink,
                )
            }
            if (streakCount >= 2) {
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = stringResource(R.string.cd_streak_icon),
                        tint = gameColors.winGold,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = stringResource(R.string.streak_badge, streakCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = gameColors.winGold,
                        maxLines = 1,
                    )
                }
            } else {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun TurnStatusBanner(
    state: GameUiState,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse_alpha",
    )

    val (message, badgeColor, showTrophy, showHandshake) = when (val outcome = state.outcome) {
        is GameOutcome.Win -> {
            val winnerColor = if (outcome.winner == Player.X) gameColors.playerX else gameColors.playerO
            val text = when {
                state.mode == GameMode.TWO_PLAYER ->
                    stringResource(R.string.status_player_win, outcome.winner.symbol)
                outcome.winner == state.humanSymbol ->
                    stringResource(R.string.status_you_win)
                else ->
                    stringResource(R.string.status_ai_win)
            }
            StatusInfo(text, winnerColor, showTrophy = true, showHandshake = false)
        }
        GameOutcome.Draw -> {
            StatusInfo(
                stringResource(R.string.status_draw),
                gameColors.winGold,
                showTrophy = false,
                showHandshake = true,
            )
        }
        GameOutcome.InProgress -> {
            val turnColor = if (state.currentTurn == Player.X) gameColors.playerX else gameColors.playerO
            val text = when {
                state.isAiThinking -> stringResource(R.string.status_ai_thinking)
                state.mode == GameMode.TWO_PLAYER ->
                    stringResource(R.string.status_player_turn, state.currentTurn.symbol)
                else -> stringResource(R.string.status_your_turn, state.currentTurn.symbol)
            }
            StatusInfo(text, turnColor, showTrophy = false, showHandshake = false)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("turn_status_banner"),
        shape = RoundedCornerShape(18.dp),
        color = gameColors.traySurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, gameColors.trayBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                when {
                    showTrophy -> Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = gameColors.winGold,
                        modifier = Modifier.size(22.dp),
                    )
                    showHandshake -> Icon(
                        imageVector = Icons.Rounded.Handshake,
                        contentDescription = null,
                        tint = gameColors.winGold,
                        modifier = Modifier.size(22.dp),
                    )
                    else -> Box(
                        modifier = Modifier
                            .size(12.dp)
                            .alpha(if (state.isAiThinking) pulseAlpha else 1f)
                            .clip(CircleShape)
                            .background(badgeColor),
                    )
                }
                Spacer(Modifier.width(10.dp))
                AnimatedContent(
                    targetState = message,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "status_text",
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleLarge,
                        color = gameColors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = gameColors.tilePocket,
            ) {
                Text(
                    text = stringResource(R.string.status_round_number, state.roundNumber),
                    style = MaterialTheme.typography.labelSmall,
                    color = gameColors.inkMuted,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
        }
    }
}

private data class StatusInfo(
    val text: String,
    val accent: Color,
    val showTrophy: Boolean,
    val showHandshake: Boolean,
)

@Composable
fun GameActionBar(
    canUndo: Boolean,
    isRoundFinished: Boolean,
    onUndo: () -> Unit,
    onNewRound: () -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.testTag("undo_button"),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = gameColors.traySurface,
                contentColor = gameColors.ink,
                disabledContainerColor = gameColors.tilePocket,
                disabledContentColor = gameColors.inkMuted.copy(alpha = 0.4f),
            ),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = stringResource(R.string.cd_undo_move),
                modifier = Modifier.size(22.dp),
            )
        }

        Button(
            onClick = onNewRound,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
                .testTag("new_round_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRoundFinished) gameColors.playerX else gameColors.chipSelected,
                contentColor = if (isRoundFinished) Color.White else gameColors.onChipSelected,
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isRoundFinished) R.string.action_play_again else R.string.action_new_round,
                ),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        OutlinedButton(
            onClick = onRequestReset,
            modifier = Modifier
                .heightIn(min = 52.dp)
                .testTag("reset_scores_button"),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, gameColors.trayBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = gameColors.traySurface,
                contentColor = gameColors.inkMuted,
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = stringResource(R.string.cd_reset_scores),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun ResetScoresDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gameColors.traySurface,
        title = {
            Text(
                text = stringResource(R.string.dialog_reset_title),
                style = MaterialTheme.typography.headlineSmall,
                color = gameColors.ink,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.dialog_reset_message),
                style = MaterialTheme.typography.bodyLarge,
                color = gameColors.inkMuted,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = gameColors.playerX,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("confirm_reset_button"),
            ) {
                Text(stringResource(R.string.action_confirm_reset))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_reset_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = gameColors.inkMuted,
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoundHistorySheet(
    rounds: List<RoundRecord>,
    onDismiss: () -> Unit,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val timeFormatter = DateFormat.getTimeInstance(DateFormat.SHORT)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = gameColors.traySurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = gameColors.ink,
                )
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.action_close),
                        color = gameColors.playerO,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (rounds.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = gameColors.inkMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = gameColors.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.history_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = gameColors.inkMuted,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp),
                ) {
                    items(rounds, key = { it.id }) { round ->
                        val (resultText, chipColor, chipBg) = when (round.winner) {
                            Player.X -> Triple(
                                stringResource(R.string.history_result_win_x),
                                gameColors.playerX,
                                gameColors.playerXContainer,
                            )
                            Player.O -> Triple(
                                stringResource(R.string.history_result_win_o),
                                gameColors.playerO,
                                gameColors.playerOContainer,
                            )
                            null -> Triple(
                                stringResource(R.string.history_result_draw),
                                gameColors.winGold,
                                gameColors.winContainer,
                            )
                        }
                        val meta = when (round.mode) {
                            GameMode.TWO_PLAYER -> stringResource(R.string.history_meta_pvp)
                            GameMode.VS_AI -> {
                                val diffLabel = when (round.difficulty) {
                                    Difficulty.EASY -> stringResource(R.string.difficulty_easy)
                                    Difficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
                                    Difficulty.HARD, null -> stringResource(R.string.difficulty_hard)
                                }
                                stringResource(
                                    R.string.history_meta_ai,
                                    stringResource(R.string.mode_vs_ai),
                                    diffLabel,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = gameColors.tilePocket,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(chipBg)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = resultText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = chipColor,
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = gameColors.ink,
                                        )
                                        Text(
                                            text = stringResource(R.string.history_moves_count, round.moveCount),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = gameColors.inkMuted,
                                        )
                                    }
                                }
                                Text(
                                    text = timeFormatter.format(Date(round.timestampMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gameColors.inkMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
