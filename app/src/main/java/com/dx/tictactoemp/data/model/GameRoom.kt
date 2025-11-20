package com.dx.tictactoemp.data.model

data class GameRoom(
    val roomId: String = "",
    val code: String = "",
    val board: String = "", // Format: "index:userId;" pairs
    val players: Players = Players(),
    val turn: String = "", // userId whose turn it is
    val status: GameStatus = GameStatus.ACTIVE,
    val winner: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class Players(
    val xUserId: String = "",
    val oUserId: String = ""
)

enum class GameStatus {
    ACTIVE,
    FINISHED,
    FORFEITED
}
