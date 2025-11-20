package com.dx.tictactoemp.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Login : Route

    @Serializable
    data object Home : Route

    @Serializable
    data class Game(val roomId: String) : Route
}
