package com.example

import com.example.game.Difficulty
import com.example.game.GameOutcome
import com.example.game.Player
import com.example.game.TicTacToeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacToeEngineTest {

    @Test
    fun detectsRowColumnAndDiagonalWins() {
        val rowWin = listOf(
            Player.X, Player.X, Player.X,
            Player.O, Player.O, null,
            null, null, null,
        )
        val rowOutcome = TicTacToeEngine.evaluateOutcome(rowWin)
        assertTrue(rowOutcome is GameOutcome.Win && rowOutcome.winner == Player.X)

        val diagWin = listOf(
            Player.O, Player.X, Player.X,
            null, Player.O, Player.X,
            null, null, Player.O,
        )
        val diagOutcome = TicTacToeEngine.evaluateOutcome(diagWin)
        assertTrue(diagOutcome is GameOutcome.Win && diagOutcome.winner == Player.O)
    }

    @Test
    fun detectsDraw() {
        val drawBoard = listOf(
            Player.X, Player.O, Player.X,
            Player.X, Player.O, Player.O,
            Player.O, Player.X, Player.X,
        )
        assertEquals(GameOutcome.Draw, TicTacToeEngine.evaluateOutcome(drawBoard))
    }

    @Test
    fun hardAiTakesWinningMoveAndBlocksThreat() {
        val winBoard = listOf(
            Player.O, Player.O, null,
            Player.X, Player.X, null,
            null, null, null,
        )
        assertEquals(2, TicTacToeEngine.chooseAiMove(winBoard, Player.O, Difficulty.HARD))

        val blockBoard = listOf(
            Player.X, Player.X, null,
            null, Player.O, null,
            null, null, null,
        )
        assertEquals(2, TicTacToeEngine.chooseAiMove(blockBoard, Player.O, Difficulty.HARD))
    }

    @Test
    fun hardAiNeverLosesAgainstAnyOpeningResponse() {
        fun verifyNeverLoses(board: MutableList<Player?>, turn: Player, aiPlayer: Player) {
            when (val outcome = TicTacToeEngine.evaluateOutcome(board)) {
                is GameOutcome.Win -> assertTrue(outcome.winner == aiPlayer)
                GameOutcome.Draw -> return
                GameOutcome.InProgress -> {
                    if (turn == aiPlayer) {
                        val move = TicTacToeEngine.chooseAiMove(board, aiPlayer, Difficulty.HARD)!!
                        board[move] = aiPlayer
                        verifyNeverLoses(board, turn.opponent(), aiPlayer)
                        board[move] = null
                    } else {
                        for (i in 0..8) {
                            if (board[i] != null) continue
                            board[i] = turn
                            verifyNeverLoses(board, turn.opponent(), aiPlayer)
                            board[i] = null
                        }
                    }
                }
            }
        }

        // Test human opening on corner (0), edge (1), and center (4) while AI plays O
        for (opening in listOf(0, 1, 4)) {
            val board = MutableList<Player?>(9) { null }
            board[opening] = Player.X
            verifyNeverLoses(board, Player.O, Player.O)
        }
    }
}
