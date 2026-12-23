package com.example.game

import androidx.compose.runtime.Immutable

enum class Player(val symbol: String) {
    X("X"),
    O("O");

    fun opponent(): Player = if (this == X) O else X
}

enum class GameMode {
    VS_AI,
    TWO_PLAYER,
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD,
}

@Immutable
data class WinLine(
    val cells: List<Int>,
    val startIndex: Int,
    val endIndex: Int,
)

sealed interface GameOutcome {
    data object InProgress : GameOutcome
    data class Win(val winner: Player, val line: WinLine) : GameOutcome
    data object Draw : GameOutcome
}

@Immutable
data class RoundRecord(
    val id: Long,
    val winner: Player?, // null = draw
    val mode: GameMode,
    val difficulty: Difficulty?,
    val moveCount: Int,
    val timestampMillis: Long,
)

@Immutable
data class ScoreboardState(
    val xWins: Int = 0,
    val oWins: Int = 0,
    val draws: Int = 0,
    val streakCount: Int = 0,
    val streakHolder: Player? = null,
)

@Immutable
data class GameUiState(
    val board: List<Player?> = List(9) { null },
    val currentTurn: Player = Player.X,
    val startingPlayer: Player = Player.X,
    val moveHistory: List<Int> = emptyList(),
    val outcome: GameOutcome = GameOutcome.InProgress,
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: Difficulty = Difficulty.HARD,
    val humanSymbol: Player = Player.X,
    val isAiThinking: Boolean = false,
    val roundNumber: Int = 1,
    val scoreboard: ScoreboardState = ScoreboardState(),
    val recentRounds: List<RoundRecord> = emptyList(),
    val hapticsEnabled: Boolean = true,
    val darkModeOverride: Boolean? = null,
    val confettiTrigger: Int = 0,
) {
    val canUndo: Boolean
        get() = outcome is GameOutcome.InProgress &&
            !isAiThinking &&
            moveHistory.isNotEmpty() &&
            !(mode == GameMode.VS_AI && moveHistory.size == 1 && board[moveHistory.first()] != humanSymbol)

    val lastMoveIndex: Int?
        get() = moveHistory.lastOrNull()
}
