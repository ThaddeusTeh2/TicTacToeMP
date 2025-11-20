package com.dx.tictactoemp.ui.screen.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dx.tictactoemp.ui.common.UiEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    roomId: String,
    onNavigateBack: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(roomId) {
        viewModel.initialize(roomId)
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is UiEvent.IllegalMove -> {
                    snackbarHostState.showSnackbar("Illegal move!")
                }
                is UiEvent.ConnectionLost -> {
                    snackbarHostState.showSnackbar("Connection lost")
                }
                is UiEvent.GameWon -> {
                    // Handled by dialog
                }
                is UiEvent.GameLost -> {
                    // Handled by dialog
                }
                is UiEvent.GameDraw -> {
                    // Handled by dialog
                }
                is UiEvent.OpponentForfeited -> {
                    // Handled by dialog
                }
                else -> {}
            }
        }
    }

    if (uiState.showForfeitDialog) {
        ForfeitConfirmDialog(
            onConfirm = { viewModel.confirmForfeit() },
            onDismiss = { viewModel.hideForfeitDialog() }
        )
    }

    if (uiState.showEndDialog) {
        GameEndDialog(
            title = uiState.endDialogTitle,
            message = uiState.endDialogMessage,
            onPlayAgain = {
                viewModel.dismissEndDialog()
                // TODO: Implement play again logic
                onNavigateBack()
            },
            onExit = {
                viewModel.dismissEndDialog()
                onNavigateBack()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Room: ${uiState.roomCode}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.isGameActive) {
                        IconButton(onClick = { viewModel.showForfeitDialog() }) {
                            Icon(Icons.Default.Close, contentDescription = "Forfeit")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Game Info
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.opponentName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Playing as: ${uiState.mySymbol}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (uiState.isMyTurn) "Your Turn" else "Opponent's Turn",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.isMyTurn) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    // Board
                    TicTacToeBoard(
                        cells = uiState.boardCells,
                        onCellClick = { index -> viewModel.onCellClick(index) },
                        enabled = uiState.isMyTurn && uiState.isGameActive
                    )

                    // Status
                    if (uiState.connectionLost) {
                        Text(
                            text = "Connection lost. Trying to reconnect...",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TicTacToeBoard(
    cells: Array<String?>,
    onCellClick: (Int) -> Unit,
    enabled: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        for (row in 0..2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0..2) {
                    val index = row * 3 + col
                    BoardCell(
                        symbol = cells[index],
                        onClick = { onCellClick(index) },
                        enabled = enabled && cells[index] == null
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    symbol: String?,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .aspectRatio(1f)
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        symbol?.let {
            Text(
                text = it,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = if (it == "X") Color(0xFF2196F3) else Color(0xFFFF5722)
            )
        }
    }
}

@Composable
private fun ForfeitConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Forfeit Game?") },
        text = { Text("Are you sure you want to forfeit? Your opponent will win.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Forfeit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun GameEndDialog(
    title: String,
    message: String,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onExit,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onPlayAgain) {
                Text("Play Again")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onExit) {
                Text("Exit to Home")
            }
        }
    )
}
