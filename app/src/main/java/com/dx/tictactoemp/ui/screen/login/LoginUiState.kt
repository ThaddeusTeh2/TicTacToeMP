package com.dx.tictactoemp.ui.screen.login

import com.dx.tictactoemp.data.model.User

data class LoginUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null
)
