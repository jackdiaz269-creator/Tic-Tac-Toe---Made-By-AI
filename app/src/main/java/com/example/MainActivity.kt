package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameViewModel
import com.example.ui.GameScreen
import com.example.ui.theme.TicTacToeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = state.darkModeOverride ?: systemDark

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                )
            }

            TicTacToeTheme(darkTheme = isDark) {
                GameScreen(
                    state = state,
                    isDark = isDark,
                    onCellClick = viewModel::onCellTapped,
                    onSelectMode = viewModel::selectMode,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onSelectHumanSymbol = viewModel::selectHumanSymbol,
                    onNewRound = viewModel::startNewRound,
                    onUndo = viewModel::undoLastMove,
                    onResetConfirmed = viewModel::resetScoresAndHistory,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onToggleTheme = { viewModel.toggleTheme(currentlyDark = isDark) },
                )
            }
        }
    }
}
