/*
Author: Daud Khan Sherwani
Date: 18/09/2025
Summary: Activity hosts Compose content only. Gets GameViewModel and renders UI.
         No game logic here—UI delegates events to ViewModel.
*/

package ca.bishops.cs330.tictactoe.s002353155

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Activity: only responsible for obtaining ViewModel and setting Compose content
class MainActivity : ComponentActivity() {

    // Lifecycle-aware ViewModel instance; survives rotation
    private val viewModel: GameViewModel by viewModels()

    // onCreate: set Compose content and wire ViewModel to UI
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Material 3 theme controlled by VM (dark/light)
            MaterialTheme(
                colorScheme = if (viewModel.darkTheme) darkColorScheme() else lightColorScheme()
            ) {
                // Top-level container with background color from theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Root composable: pass only the VM (no sounds)
                    TicTacToeApp(vm = viewModel)
                }
            }
        }
    }
}

// Root composable: read state from VM and delegate all events back to VM
@Composable
fun TicTacToeApp(vm: GameViewModel) {

    // Snapshot state from VM (Compose will recompose on change)
    val board = vm.board
    val current = vm.currentPlayer
    val winner = vm.winner
    val dark = vm.darkTheme
    val winLine = vm.winningLine

    // Layout pick: side-by-side in landscape, stacked in portrait
    val isLandscape = LocalConfiguration.current.orientation ==
            android.content.res.Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Board(
                board = board,
                winning = winLine,
                enabled = (winner == null),
                onTap = { index -> vm.playAt(index) } // delegate event to VM
            )
            Controls(vm = vm, current = current, winner = winner, dark = dark)
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Board(
                board = board,
                winning = winLine,
                enabled = (winner == null),
                onTap = { index -> vm.playAt(index) } // delegate event to VM
            )
            Controls(vm = vm, current = current, winner = winner, dark = dark)
        }
    }
}

// 3×3 board; highlights winning cells with a flashing alpha animation
@Composable
fun Board(
    board: List<String>,
    winning: List<Int>,
    enabled: Boolean,
    onTap: (Int) -> Unit
) {
    // One place to adjust cell size if needed
    val cellSize = 92.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (r in 0..2) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 0..2) {
                    val i = r * 3 + c

                    // Alpha animation for winning cells (flash effect)
                    val flashAlpha by rememberInfiniteTransition(label = "win")
                        .animateFloat(
                            initialValue = 1f,
                            targetValue = 0.4f,
                            animationSpec = infiniteRepeatable(
                                tween(400),
                                RepeatMode.Reverse
                            ),
                            label = "alpha"
                        )
                    val isWinnerCell = winning.contains(i)

                    // Pick a background color based on mark
                    val bg = when (board[i]) {
                        "X" -> MaterialTheme.colorScheme.errorContainer
                        "O" -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    // Clickable cell surface; only clickable when enabled and empty
                    Surface(
                        modifier = Modifier.size(cellSize)
                            .alpha(if (isWinnerCell) flashAlpha else 1f),
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        onClick = {
                            if (enabled && board[i].isEmpty()) onTap(i)
                        }
                    ) {
                        // Centered mark text
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = board[i],
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Scoreboard + actions + theme toggle (pure UI; delegates to VM)
@Composable
fun Controls(vm: GameViewModel, current: String, winner: String?, dark: Boolean) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Status text (whose turn or result)
        Text(
            text = when (winner) {
                "X" -> "X wins!"
                "O" -> "O wins!"
                "Draw" -> "It's a draw."
                else -> "Turn: $current"
            },
            style = MaterialTheme.typography.titleMedium
        )

        // Simple scoreboard card
        ElevatedCard {
            Row(
                Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("X: ${vm.scoreX}", fontWeight = FontWeight.SemiBold)
                Text("O: ${vm.scoreO}", fontWeight = FontWeight.SemiBold)
            }
        }

        // Actions (new round / reset all) — delegate to VM
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { vm.resetRound() }) { Text("New Round") }
            OutlinedButton(onClick = { vm.resetAll() }) { Text("Reset All") }
        }

        // Theme toggle — uses VM boolean
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Dark theme")
            Switch(checked = dark, onCheckedChange = { vm.toggleTheme() })
        }
    }
}
