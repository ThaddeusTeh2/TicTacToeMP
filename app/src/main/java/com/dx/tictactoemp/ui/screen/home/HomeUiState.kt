package com.dx.tictactoemp.ui.screen.home

import com.dx.tictactoemp.data.model.User

data class HomeUiState(
    val user: User? = null,
    val isCreatingRoom: Boolean = false,
    val isJoiningRoom: Boolean = false,
    val showJoinDialog: Boolean = false,
    val error: String? = null
)
