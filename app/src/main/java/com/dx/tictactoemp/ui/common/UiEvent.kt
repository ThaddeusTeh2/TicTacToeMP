package com.dx.tictactoemp.ui.common

sealed interface UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent
    data object IllegalMove : UiEvent
    data object ConnectionLost : UiEvent
    data object ForfeitConfirmed : UiEvent
    data object OpponentForfeited : UiEvent
    data object GameWon : UiEvent
    data object GameLost : UiEvent
    data object GameDraw : UiEvent
    data class AuthError(val message: String) : UiEvent
    data object RoomNotFound : UiEvent
    data class JoinFailed(val message: String) : UiEvent
}
