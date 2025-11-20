package com.dx.tictactoemp.ui.screen.game

data class GameUiState(
    val roomCode: String = "",
    val boardCells: Array<String?> = arrayOfNulls(9),
    val currentTurn: String = "",
    val mySymbol: String = "",
    val opponentSymbol: String = "",
    val opponentName: String = "Waiting...",
    val isMyTurn: Boolean = false,
    val isGameActive: Boolean = true,
    val showEndDialog: Boolean = false,
    val endDialogTitle: String = "",
    val endDialogMessage: String = "",
    val showForfeitDialog: Boolean = false,
    val isLoading: Boolean = true,
    val connectionLost: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as GameUiState

        if (roomCode != other.roomCode) return false
        if (!boardCells.contentEquals(other.boardCells)) return false
        if (currentTurn != other.currentTurn) return false
        if (mySymbol != other.mySymbol) return false
        if (opponentSymbol != other.opponentSymbol) return false
        if (opponentName != other.opponentName) return false
        if (isMyTurn != other.isMyTurn) return false
        if (isGameActive != other.isGameActive) return false
        if (showEndDialog != other.showEndDialog) return false
        if (endDialogTitle != other.endDialogTitle) return false
        if (endDialogMessage != other.endDialogMessage) return false
        if (showForfeitDialog != other.showForfeitDialog) return false
        if (isLoading != other.isLoading) return false
        if (connectionLost != other.connectionLost) return false

        return true
    }

    override fun hashCode(): Int {
        var result = roomCode.hashCode()
        result = 31 * result + boardCells.contentHashCode()
        result = 31 * result + currentTurn.hashCode()
        result = 31 * result + mySymbol.hashCode()
        result = 31 * result + opponentSymbol.hashCode()
        result = 31 * result + opponentName.hashCode()
        result = 31 * result + isMyTurn.hashCode()
        result = 31 * result + isGameActive.hashCode()
        result = 31 * result + showEndDialog.hashCode()
        result = 31 * result + endDialogTitle.hashCode()
        result = 31 * result + endDialogMessage.hashCode()
        result = 31 * result + showForfeitDialog.hashCode()
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + connectionLost.hashCode()
        return result
    }
}
