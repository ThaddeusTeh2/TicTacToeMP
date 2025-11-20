package com.dx.tictactoemp.ui.screen.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dx.tictactoemp.data.repository.AuthRepository
import com.dx.tictactoemp.data.repository.GameRepository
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
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _navigationEvents = Channel<String>()
    val navigationEvents = _navigationEvents.receiveAsFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        val user = authRepository.currentUser()
        _uiState.update { it.copy(user = user) }
    }

    fun createRoom() {
        viewModelScope.launch {
            val user = _uiState.value.user ?: return@launch

            _uiState.update { it.copy(isCreatingRoom = true, error = null) }

            gameRepository.createRoom(user.id)
                .onSuccess { roomId ->
                    Log.d("HomeViewModel", "Room created: $roomId")
                    _uiState.update { it.copy(isCreatingRoom = false) }
                    _navigationEvents.send(roomId)
                }
                .onFailure { exception ->
                    Log.e("HomeViewModel", "Failed to create room: ${exception.message}")
                    _uiState.update {
                        it.copy(
                            isCreatingRoom = false,
                            error = "Failed to create room: ${exception.message}"
                        )
                    }
                }
        }
    }

    fun joinRoom(code: String) {
        viewModelScope.launch {
            val user = _uiState.value.user ?: return@launch

            _uiState.update { it.copy(isJoiningRoom = true, error = null) }

            gameRepository.joinRoom(code.uppercase(), user.id)
                .onSuccess { roomId ->
                    Log.d("HomeViewModel", "Joined room: $roomId")
                    _uiState.update { it.copy(isJoiningRoom = false, showJoinDialog = false) }
                    _navigationEvents.send(roomId)
                }
                .onFailure { exception ->
                    Log.e("HomeViewModel", "Failed to join room: ${exception.message}")
                    _uiState.update {
                        it.copy(
                            isJoiningRoom = false,
                            error = exception.message ?: "Failed to join room"
                        )
                    }
                }
        }
    }

    fun showJoinDialog() {
        _uiState.update { it.copy(showJoinDialog = true) }
    }

    fun hideJoinDialog() {
        _uiState.update { it.copy(showJoinDialog = false, error = null) }
    }

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
                .onSuccess {
                    Log.d("HomeViewModel", "Signed out successfully")
                    onComplete()
                }
                .onFailure { exception ->
                    Log.e("HomeViewModel", "Sign out failed: ${exception.message}")
                    _uiState.update { it.copy(error = "Sign out failed") }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
