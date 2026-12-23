package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.game.Difficulty
import com.example.game.GameMode
import com.example.game.GameOutcome
import com.example.game.GameUiState
import com.example.game.Player
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GameActionBar
import com.example.ui.components.GameBoard
import com.example.ui.components.GameHeader
import com.example.ui.components.ModeAndDifficultyBar
import com.example.ui.components.ResetScoresDialog
import com.example.ui.components.RoundHistorySheet
import com.example.ui.components.ScoreboardRow
import com.example.ui.components.TurnStatusBanner
import com.example.ui.theme.TicTacToeThemeDefaults

@Composable
fun GameScreen(
    state: GameUiState,
    isDark: Boolean,
    onCellClick: (Int) -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectHumanSymbol: (Player) -> Unit,
    onNewRound: () -> Unit,
    onUndo: () -> Unit,
    onResetConfirmed: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val gameColors = TicTacToeThemeDefaults.gameColors
    val haptics = LocalHapticFeedback.current

    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }

    // Crisp tactile feedback on victory
    LaunchedEffect(state.confettiTrigger) {
        if (state.confettiTrigger > 0 && state.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val handleCellClick: (Int) -> Unit = { index ->
        if (state.hapticsEnabled && state.outcome is GameOutcome.InProgress && !state.isAiThinking && state.board[index] == null) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onCellClick(index)
    }

    val isRoundFinished = state.outcome !is GameOutcome.InProgress
    val canHumanInteract = state.outcome is GameOutcome.InProgress &&
        !state.isAiThinking &&
        (state.mode == GameMode.TWO_PLAYER || state.currentTurn == state.humanSymbol)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(gameColors.canvasTop, gameColors.canvasBottom),
                ),
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            val isWideLayout = maxWidth >= 680.dp && maxWidth > maxHeight

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        GameHeader(
                            hapticsEnabled = state.hapticsEnabled,
                            isDark = isDark,
                            onToggleHaptics = onToggleHaptics,
                            onToggleTheme = onToggleTheme,
                            onOpenHistory = { showHistorySheet = true },
                        )
                        ScoreboardRow(state = state)
                        TurnStatusBanner(state = state)
                        ModeAndDifficultyBar(
                            mode = state.mode,
                            difficulty = state.difficulty,
                            humanSymbol = state.humanSymbol,
                            onSelectMode = onSelectMode,
                            onSelectDifficulty = onSelectDifficulty,
                            onSelectHumanSymbol = onSelectHumanSymbol,
                        )
                        GameActionBar(
                            canUndo = state.canUndo,
                            isRoundFinished = isRoundFinished,
                            onUndo = onUndo,
                            onNewRound = onNewRound,
                            onRequestReset = { showResetDialog = true },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        GameBoard(
                            board = state.board,
                            outcome = state.outcome,
                            lastMoveIndex = state.lastMoveIndex,
                            isInteractionEnabled = canHumanInteract,
                            onCellClick = handleCellClick,
                            modifier = Modifier.widthIn(max = 460.dp),
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 480.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    GameHeader(
                        hapticsEnabled = state.hapticsEnabled,
                        isDark = isDark,
                        onToggleHaptics = onToggleHaptics,
                        onToggleTheme = onToggleTheme,
                        onOpenHistory = { showHistorySheet = true },
                    )

                    ModeAndDifficultyBar(
                        mode = state.mode,
                        difficulty = state.difficulty,
                        humanSymbol = state.humanSymbol,
                        onSelectMode = onSelectMode,
                        onSelectDifficulty = onSelectDifficulty,
                        onSelectHumanSymbol = onSelectHumanSymbol,
                    )

                    ScoreboardRow(state = state)

                    TurnStatusBanner(state = state)

                    GameBoard(
                        board = state.board,
                        outcome = state.outcome,
                        lastMoveIndex = state.lastMoveIndex,
                        isInteractionEnabled = canHumanInteract,
                        onCellClick = handleCellClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp),
                    )

                    GameActionBar(
                        canUndo = state.canUndo,
                        isRoundFinished = isRoundFinished,
                        onUndo = onUndo,
                        onNewRound = onNewRound,
                        onRequestReset = { showResetDialog = true },
                    )

                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        ConfettiOverlay(trigger = state.confettiTrigger)
    }

    if (showResetDialog) {
        ResetScoresDialog(
            onConfirm = {
                showResetDialog = false
                onResetConfirmed()
            },
            onDismiss = { showResetDialog = false },
        )
    }

    if (showHistorySheet) {
        RoundHistorySheet(
            rounds = state.recentRounds,
            onDismiss = { showHistorySheet = false },
        )
    }
}
