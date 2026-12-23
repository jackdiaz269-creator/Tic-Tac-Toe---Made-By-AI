package com.example.game

import kotlin.random.Random

object TicTacToeEngine {

    val winLines: List<WinLine> = listOf(
        // Rows
        WinLine(listOf(0, 1, 2), 0, 2),
        WinLine(listOf(3, 4, 5), 3, 5),
        WinLine(listOf(6, 7, 8), 6, 8),
        // Columns
        WinLine(listOf(0, 3, 6), 0, 6),
        WinLine(listOf(1, 4, 7), 1, 7),
        WinLine(listOf(2, 5, 8), 2, 8),
        // Diagonals
        WinLine(listOf(0, 4, 8), 0, 8),
        WinLine(listOf(2, 4, 6), 2, 6),
    )

    private val corners = listOf(0, 2, 6, 8)
    private const val CENTER = 4

    fun evaluateOutcome(board: List<Player?>): GameOutcome {
        for (line in winLines) {
            val first = board[line.cells[0]] ?: continue
            if (board[line.cells[1]] == first && board[line.cells[2]] == first) {
                return GameOutcome.Win(winner = first, line = line)
            }
        }
        return if (board.none { it == null }) {
            GameOutcome.Draw
        } else {
            GameOutcome.InProgress
        }
    }

    fun availableMoves(board: List<Player?>): List<Int> =
        board.indices.filter { board[it] == null }

    fun chooseAiMove(
        board: List<Player?>,
        aiPlayer: Player,
        difficulty: Difficulty,
        random: Random = Random.Default,
    ): Int? {
        val available = availableMoves(board)
        if (available.isEmpty()) return null
        if (available.size == 1) return available.first()

        return when (difficulty) {
            Difficulty.EASY -> {
                if (random.nextFloat() < 0.2f) {
                    findImmediateWin(board, aiPlayer) ?: available.random(random)
                } else {
                    available.random(random)
                }
            }

            Difficulty.MEDIUM -> {
                val winNow = findImmediateWin(board, aiPlayer)
                if (winNow != null) return winNow
                val blockNow = findImmediateWin(board, aiPlayer.opponent())
                if (blockNow != null) return blockNow

                if (random.nextFloat() < 0.65f) {
                    if (board[CENTER] == null) return CENTER
                    val openCorners = corners.filter { board[it] == null }
                    if (openCorners.isNotEmpty()) return openCorners.random(random)
                }
                available.random(random)
            }

            Difficulty.HARD -> chooseOptimalMove(board, aiPlayer, random)
        }
    }

    private fun findImmediateWin(board: List<Player?>, player: Player): Int? {
        val mutable = board.toMutableList()
        for (index in availableMoves(board)) {
            mutable[index] = player
            val outcome = evaluateOutcome(mutable)
            mutable[index] = null
            if (outcome is GameOutcome.Win && outcome.winner == player) {
                return index
            }
        }
        return null
    }

    private fun chooseOptimalMove(
        board: List<Player?>,
        aiPlayer: Player,
        random: Random,
    ): Int {
        val available = availableMoves(board)
        // Fast opening variety on an empty board: prefer corners or center
        if (available.size == 9) {
            val openings = listOf(0, 2, 4, 6, 8)
            return openings.random(random)
        }

        val mutable = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (index in available) {
            mutable[index] = aiPlayer
            val score = minimax(
                board = mutable,
                depth = 1,
                isMaximizing = false,
                aiPlayer = aiPlayer,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE,
            )
            mutable[index] = null

            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(index)
            } else if (score == bestScore) {
                bestMoves.add(index)
            }
        }

        return bestMoves.random(random)
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        aiPlayer: Player,
        alpha: Int,
        beta: Int,
    ): Int {
        when (val outcome = evaluateOutcome(board)) {
            is GameOutcome.Win -> {
                return if (outcome.winner == aiPlayer) 10 - depth else depth - 10
            }
            GameOutcome.Draw -> return 0
            GameOutcome.InProgress -> Unit
        }

        var localAlpha = alpha
        var localBeta = beta
        val activePlayer = if (isMaximizing) aiPlayer else aiPlayer.opponent()

        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in 0..8) {
                if (board[i] != null) continue
                board[i] = activePlayer
                val score = minimax(board, depth + 1, false, aiPlayer, localAlpha, localBeta)
                board[i] = null
                if (score > best) best = score
                if (best > localAlpha) localAlpha = best
                if (localBeta <= localAlpha) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in 0..8) {
                if (board[i] != null) continue
                board[i] = activePlayer
                val score = minimax(board, depth + 1, true, aiPlayer, localAlpha, localBeta)
                board[i] = null
                if (score < best) best = score
                if (best < localBeta) localBeta = best
                if (localBeta <= localAlpha) break
            }
            return best
        }
    }
}
