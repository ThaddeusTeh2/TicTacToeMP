package com.dx.tictactoemp.ui.screen.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dx.tictactoemp.data.model.GameStatus
import com.dx.tictactoemp.data.repository.AuthRepository
import com.dx.tictactoemp.data.repository.GameRepository
import com.dx.tictactoemp.domain.GameEngine
import com.dx.tictactoemp.ui.common.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private var roomId: String = ""
    private var myUserId: String = ""

    fun initialize(newRoomId: String) {
        if (roomId == newRoomId) return // Already initialized

        roomId = newRoomId
        myUserId = authRepository.currentUser()?.id ?: ""

        observeRoom()
    }

    private fun observeRoom() {
        viewModelScope.launch {
            gameRepository.observeRoom(roomId).collect { room ->
                if (room == null) {
                    _uiState.update { it.copy(connectionLost = true, isLoading = false) }
                    _uiEvents.send(UiEvent.ConnectionLost)
                    return@collect
                }

                val board = GameEngine.parseBoard(room.board)
                val mySymbol = GameEngine.getSymbol(myUserId, room.players.xUserId, room.players.oUserId)
                val opponentId = GameEngine.getOpponent(myUserId, room.players.xUserId, room.players.oUserId)
                val opponentSymbol = GameEngine.getSymbol(opponentId, room.players.xUserId, room.players.oUserId)

                // Map cells to symbols for display
                val displayCells = board.map { userId ->
                    when (userId) {
                        room.players.xUserId -> "X"
                        room.players.oUserId -> "O"
                        else -> null
                    }
                }.toTypedArray()

                val isMyTurn = room.turn == myUserId
                val isGameActive = room.status == GameStatus.ACTIVE

                _uiState.update {
                    it.copy(
                        roomCode = room.code,
                        boardCells = displayCells,
                        currentTurn = room.turn,
                        mySymbol = mySymbol,
                        opponentSymbol = opponentSymbol,
                        opponentName = if (opponentId.isEmpty()) "Waiting for opponent..." else "Opponent",
                        isMyTurn = isMyTurn,
                        isGameActive = isGameActive,
                        isLoading = false,
                        connectionLost = false
                    )
                }

                // Check for game end
                if (room.status == GameStatus.FINISHED) {
                    handleGameEnd(room.winner)
                } else if (room.status == GameStatus.FORFEITED) {
                    handleForfeit(room.winner)
                }
            }
        }
    }

    fun onCellClick(index: Int) {
        val state = _uiState.value

        if (!state.isGameActive) {
            Log.d("GameViewModel", "Game not active")
            return
        }

        if (!state.isMyTurn) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.IllegalMove)
            }
            return
        }

        if (state.boardCells[index] != null) {
            viewModelScope.launch {
                _uiEvents.send(UiEvent.IllegalMove)
            }
            return
        }

        viewModelScope.launch {
            gameRepository.submitMove(roomId, index, myUserId)
                .onSuccess {
                    Log.d("GameViewModel", "Move submitted successfully")
                }
                .onFailure { exception ->
                    Log.e("GameViewModel", "Move failed: ${exception.message}")
                    _uiEvents.send(UiEvent.IllegalMove)
                }
        }
    }

    fun showForfeitDialog() {
        _uiState.update { it.copy(showForfeitDialog = true) }
    }

    fun hideForfeitDialog() {
        _uiState.update { it.copy(showForfeitDialog = false) }
    }

    fun confirmForfeit() {
        viewModelScope.launch {
            gameRepository.forfeit(roomId, myUserId)
                .onSuccess {
                    Log.d("GameViewModel", "Forfeited successfully")
                    _uiState.update { it.copy(showForfeitDialog = false) }
                }
                .onFailure { exception ->
                    Log.e("GameViewModel", "Forfeit failed: ${exception.message}")
                }
        }
    }

    private fun handleGameEnd(winnerUserId: String?) {
        viewModelScope.launch {
            val (title, message, event) = when {
                winnerUserId == null -> {
                    Triple("Draw!", "The game ended in a draw.", UiEvent.GameDraw)
                }
                winnerUserId == myUserId -> {
                    Triple("You Win!", "Congratulations!", UiEvent.GameWon)
                }
                else -> {
                    Triple("You Lose", "Better luck next time!", UiEvent.GameLost)
                }
            }

            _uiState.update {
                it.copy(
                    showEndDialog = true,
                    endDialogTitle = title,
                    endDialogMessage = message
                )
            }
            _uiEvents.send(event)
        }
    }

    private fun handleForfeit(winnerUserId: String?) {
        viewModelScope.launch {
            val (title, message) = if (winnerUserId == myUserId) {
                Pair("Opponent Forfeited", "You win by forfeit!")
            } else {
                Pair("Forfeited", "You forfeited the game.")
            }

            _uiState.update {
                it.copy(
                    showEndDialog = true,
                    endDialogTitle = title,
                    endDialogMessage = message
                )
            }
            _uiEvents.send(UiEvent.OpponentForfeited)
        }
    }

    fun dismissEndDialog() {
        _uiState.update { it.copy(showEndDialog = false) }
    }
}
