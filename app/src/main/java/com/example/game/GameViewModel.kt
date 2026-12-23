package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GamePreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GamePreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = repository.data.first()
            _uiState.update { current ->
                // Preserve any move already made if user tapped before DataStore emitted
                if (current.moveHistory.isNotEmpty()) {
                    current.copy(
                        scoreboard = saved.scoreboard,
                        recentRounds = saved.recentRounds,
                        hapticsEnabled = saved.hapticsEnabled,
                        darkModeOverride = saved.darkModeOverride,
                    )
                } else {
                    current.copy(
                        mode = saved.mode,
                        difficulty = saved.difficulty,
                        humanSymbol = saved.humanSymbol,
                        hapticsEnabled = saved.hapticsEnabled,
                        darkModeOverride = saved.darkModeOverride,
                        scoreboard = saved.scoreboard,
                        recentRounds = saved.recentRounds,
                    )
                }
            }
            maybeScheduleAiMove()
        }
    }

    fun onCellTapped(index: Int) {
        val state = _uiState.value
        if (index !in 0..8) return
        if (state.outcome !is GameOutcome.InProgress) return
        if (state.isAiThinking) return
        if (state.board[index] != null) return
        if (state.mode == GameMode.VS_AI && state.currentTurn != state.humanSymbol) return

        applyMove(index)
        maybeScheduleAiMove()
    }

    fun selectMode(mode: GameMode) {
        val state = _uiState.value
        if (state.mode == mode) return
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                mode = mode,
                board = List(9) { null },
                currentTurn = Player.X,
                startingPlayer = Player.X,
                moveHistory = emptyList(),
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
                roundNumber = 1,
            )
        }
        persistSettings()
        maybeScheduleAiMove()
    }

    fun selectDifficulty(difficulty: Difficulty) {
        val state = _uiState.value
        if (state.difficulty == difficulty) return
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                difficulty = difficulty,
                board = List(9) { null },
                currentTurn = Player.X,
                startingPlayer = Player.X,
                moveHistory = emptyList(),
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
            )
        }
        persistSettings()
        maybeScheduleAiMove()
    }

    fun selectHumanSymbol(symbol: Player) {
        val state = _uiState.value
        if (state.humanSymbol == symbol) return
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                humanSymbol = symbol,
                board = List(9) { null },
                currentTurn = Player.X,
                startingPlayer = Player.X,
                moveHistory = emptyList(),
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
            )
        }
        persistSettings()
        maybeScheduleAiMove()
    }

    fun startNewRound() {
        aiJob?.cancel()
        val prev = _uiState.value
        val nextStarter = if (prev.outcome is GameOutcome.InProgress && prev.moveHistory.isEmpty()) {
            prev.startingPlayer
        } else {
            prev.startingPlayer.opponent()
        }
        val nextRoundNum = if (prev.outcome is GameOutcome.InProgress && prev.moveHistory.isEmpty()) {
            prev.roundNumber
        } else {
            prev.roundNumber + 1
        }
        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = nextStarter,
                startingPlayer = nextStarter,
                moveHistory = emptyList(),
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
                roundNumber = nextRoundNum,
            )
        }
        maybeScheduleAiMove()
    }

    fun undoLastMove() {
        val state = _uiState.value
        if (!state.canUndo) return

        aiJob?.cancel()
        val mutableBoard = state.board.toMutableList()
        val mutableHistory = state.moveHistory.toMutableList()

        if (state.mode == GameMode.VS_AI) {
            // Remove opponent's reply + player's move so it stays player's turn
            if (mutableHistory.isNotEmpty()) {
                val last = mutableHistory.removeAt(mutableHistory.lastIndex)
                mutableBoard[last] = null
            }
            if (mutableHistory.isNotEmpty() && state.board[mutableHistory.last()] != state.humanSymbol) {
                val prev = mutableHistory.removeAt(mutableHistory.lastIndex)
                mutableBoard[prev] = null
            }
        } else {
            val last = mutableHistory.removeAt(mutableHistory.lastIndex)
            mutableBoard[last] = null
        }

        val nextTurn = if (mutableHistory.size % 2 == 0) {
            state.startingPlayer
        } else {
            state.startingPlayer.opponent()
        }

        _uiState.update {
            it.copy(
                board = mutableBoard,
                moveHistory = mutableHistory,
                currentTurn = nextTurn,
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
            )
        }
    }

    fun resetScoresAndHistory() {
        aiJob?.cancel()
        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = Player.X,
                startingPlayer = Player.X,
                moveHistory = emptyList(),
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
                roundNumber = 1,
                scoreboard = ScoreboardState(),
                recentRounds = emptyList(),
            )
        }
        viewModelScope.launch {
            repository.clearScoresAndHistory()
        }
        maybeScheduleAiMove()
    }

    fun toggleHaptics() {
        val updated = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = updated) }
        viewModelScope.launch { repository.saveHaptics(updated) }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val nextOverride = !currentlyDark
        _uiState.update { it.copy(darkModeOverride = nextOverride) }
        viewModelScope.launch { repository.saveDarkModeOverride(nextOverride) }
    }

    private fun applyMove(index: Int) {
        var finishedScores: Pair<ScoreboardState, List<RoundRecord>>? = null

        _uiState.update { state ->
            val updatedBoard = state.board.toMutableList().also { it[index] = state.currentTurn }
            val updatedHistory = state.moveHistory + index
            val outcome = TicTacToeEngine.evaluateOutcome(updatedBoard)

            when (outcome) {
                GameOutcome.InProgress -> state.copy(
                    board = updatedBoard,
                    moveHistory = updatedHistory,
                    currentTurn = state.currentTurn.opponent(),
                    outcome = outcome,
                    isAiThinking = false,
                )

                is GameOutcome.Win -> {
                    val prevScore = state.scoreboard
                    val newStreakCount = if (prevScore.streakHolder == outcome.winner) {
                        prevScore.streakCount + 1
                    } else {
                        1
                    }
                    val updatedScore = prevScore.copy(
                        xWins = prevScore.xWins + if (outcome.winner == Player.X) 1 else 0,
                        oWins = prevScore.oWins + if (outcome.winner == Player.O) 1 else 0,
                        streakCount = newStreakCount,
                        streakHolder = outcome.winner,
                    )
                    val record = RoundRecord(
                        id = System.nanoTime(),
                        winner = outcome.winner,
                        mode = state.mode,
                        difficulty = if (state.mode == GameMode.VS_AI) state.difficulty else null,
                        moveCount = updatedHistory.size,
                        timestampMillis = System.currentTimeMillis(),
                    )
                    val updatedHistoryList = (listOf(record) + state.recentRounds)
                        .take(GamePreferencesRepository.MAX_HISTORY_ITEMS)
                    finishedScores = updatedScore to updatedHistoryList

                    state.copy(
                        board = updatedBoard,
                        moveHistory = updatedHistory,
                        outcome = outcome,
                        isAiThinking = false,
                        scoreboard = updatedScore,
                        recentRounds = updatedHistoryList,
                        confettiTrigger = state.confettiTrigger + 1,
                    )
                }

                GameOutcome.Draw -> {
                    val updatedScore = state.scoreboard.copy(
                        draws = state.scoreboard.draws + 1,
                        streakCount = 0,
                        streakHolder = null,
                    )
                    val record = RoundRecord(
                        id = System.nanoTime(),
                        winner = null,
                        mode = state.mode,
                        difficulty = if (state.mode == GameMode.VS_AI) state.difficulty else null,
                        moveCount = updatedHistory.size,
                        timestampMillis = System.currentTimeMillis(),
                    )
                    val updatedHistoryList = (listOf(record) + state.recentRounds)
                        .take(GamePreferencesRepository.MAX_HISTORY_ITEMS)
                    finishedScores = updatedScore to updatedHistoryList

                    state.copy(
                        board = updatedBoard,
                        moveHistory = updatedHistory,
                        outcome = outcome,
                        isAiThinking = false,
                        scoreboard = updatedScore,
                        recentRounds = updatedHistoryList,
                    )
                }
            }
        }

        finishedScores?.let { (scores, history) ->
            viewModelScope.launch {
                repository.saveScoresAndHistory(scores, history)
            }
        }
    }

    private fun maybeScheduleAiMove() {
        val state = _uiState.value
        if (state.mode != GameMode.VS_AI) return
        if (state.outcome !is GameOutcome.InProgress) return
        if (state.currentTurn == state.humanSymbol) return

        aiJob?.cancel()
        _uiState.update { it.copy(isAiThinking = true) }

        val snapshotBoard = state.board
        val aiPlayer = state.humanSymbol.opponent()
        val difficulty = state.difficulty

        aiJob = viewModelScope.launch {
            val thinkingMs = when {
                snapshotBoard.all { it == null } -> 420L
                difficulty == Difficulty.HARD -> 440L
                else -> 360L
            }
            delay(thinkingMs)
            val chosen = TicTacToeEngine.chooseAiMove(snapshotBoard, aiPlayer, difficulty)
            if (chosen != null) {
                applyMove(chosen)
            } else {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }

    private fun persistSettings() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.saveSettings(
                mode = state.mode,
                difficulty = state.difficulty,
                humanSymbol = state.humanSymbol,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        aiJob?.cancel()
    }
}
