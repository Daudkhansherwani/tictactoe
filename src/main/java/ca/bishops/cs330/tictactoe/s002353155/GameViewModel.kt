package ca.bishops.cs330.tictactoe.s002353155

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel

/**
 * ViewModel owns ALL game state.
 * - Survives rotation (Activity recreation) and keeps logic out of the UI layer.
 * - Every reactive piece is wrapped in mutableStateOf so Compose recomposes on change.
 *   (Matches assignment & lecture guidance.)  :contentReference[oaicite:6]{index=6} :contentReference[oaicite:7]{index=7}
 */
class GameViewModel : ViewModel() {

    // 3x3 board as 9 strings: "", "X", or "O"  (state must be mutableStateOf)  :contentReference[oaicite:8]{index=8}
    var board by mutableStateOf(List(9) { "" })
        private set

    // Current player — "X" starts
    var currentPlayer by mutableStateOf("X")
        private set

    // Winner is null while playing; becomes "X"/"O" or "Draw"
    var winner: String? by mutableStateOf(null)
        private set

    // Scoreboard across rounds
    var scoreX by mutableStateOf(0)
        private set
    var scoreO by mutableStateOf(0)
        private set

    // Theme toggle (Material 3). True = dark.
    var darkTheme by mutableStateOf(false)
        private set

    // For win highlight animation: indices of the 3 winning cells (or empty if none).
    var winningLine by mutableStateOf(listOf<Int>())
        private set

    /** Player tapped a cell. All validation and rule-handling live here (not in UI). */
    fun playAt(index: Int) {
        // Ignore taps if game over or cell not empty
        if (winner != null || board[index].isNotEmpty()) return

        // Place the mark and recompute game outcome
        board = board.toMutableList().also { it[index] = currentPlayer }

        // If someone won, set winner, line and bump score; else if draw; else swap turn
        val line = checkWinner()
        if (line != null) {
            winningLine = line
            winner = currentPlayer
            if (currentPlayer == "X") scoreX++ else scoreO++
        } else if (isDraw()) {
            winner = "Draw"
        } else {
            currentPlayer = if (currentPlayer == "X") "O" else "X"
        }
    }

    /** Reset only the board (keep scores). */
    fun resetRound() {
        board = List(9) { "" }
        winner = null
        winningLine = emptyList()
        currentPlayer = "X"
    }

    /** Reset everything, including scoreboard. */
    fun resetAll() {
        resetRound()
        scoreX = 0; scoreO = 0
    }

    /** Toggle Material theme (light/dark). */
    fun toggleTheme() { darkTheme = !darkTheme }

    /** Return the 3 winning indices if win is detected; else null. */
    private fun checkWinner(): List<Int>? {
        val winTriples = listOf(
            listOf(0,1,2), listOf(3,4,5), listOf(6,7,8), // rows
            listOf(0,3,6), listOf(1,4,7), listOf(2,5,8), // cols
            listOf(0,4,8), listOf(2,4,6)                 // diagonals
        )
        for (trip in winTriples) {
            val (a,b,c) = trip
            if (board[a].isNotEmpty() &&
                board[a] == board[b] && board[b] == board[c]) {
                return trip
            }
        }
        return null
    }

    /** Draw when all 9 cells filled and no winner. */
    private fun isDraw(): Boolean = board.all { it.isNotEmpty() }
}
