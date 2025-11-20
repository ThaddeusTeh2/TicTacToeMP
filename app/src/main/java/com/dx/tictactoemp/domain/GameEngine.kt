package com.dx.tictactoemp.domain

import android.util.Log

/**
 * Stateless game engine for Tic Tac Toe logic.
 * Board encoding format: "index:userId;" pairs for occupied cells.
 * Example: "0:uidA;4:uidB;8:uidA;"
 */
object GameEngine {

    /**
     * Parse encoded board string into array of 9 cells.
     * @return Array where each index contains userId or null if empty
     */
    fun parseBoard(encoded: String): Array<String?> {
        val board = arrayOfNulls<String>(9)
        if (encoded.isEmpty()) return board

        try {
            encoded.split(";")
                .filter { it.isNotEmpty() }
                .forEach { pair ->
                    val parts = pair.split(":")
                    if (parts.size == 2) {
                        val index = parts[0].toIntOrNull()
                        val userId = parts[1]
                        if (index in 0..8) {
                            board[index] = userId
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e("GameEngine", "Error parsing board: ${e.message}")
        }

        return board
    }

    /**
     * Encode board array back to string format.
     */
    fun encodeBoard(board: Array<String?>): String {
        return board.indices
            .filter { board[it] != null }
            .joinToString(";") { "$it:${board[it]}" }
            .let { if (it.isNotEmpty()) "$it;" else "" }
    }

    /**
     * Check if a move is legal.
     */
    fun isLegalMove(board: Array<String?>, index: Int, turnUserId: String): Boolean {
        return index in 0..8 && board[index] == null
    }

    /**
     * Apply a move to the board.
     * @return New encoded board string
     */
    fun applyMove(board: Array<String?>, index: Int, userId: String): String {
        val newBoard = board.copyOf()
        newBoard[index] = userId
        return encodeBoard(newBoard)
    }

    /**
     * Compute winner if exists.
     * @return Winner userId or null
     */
    fun computeWinner(board: Array<String?>, xUserId: String, oUserId: String): String? {
        val winPatterns = listOf(
            listOf(0, 1, 2), // Top row
            listOf(3, 4, 5), // Middle row
            listOf(6, 7, 8), // Bottom row
            listOf(0, 3, 6), // Left column
            listOf(1, 4, 7), // Middle column
            listOf(2, 5, 8), // Right column
            listOf(0, 4, 8), // Diagonal \
            listOf(2, 4, 6)  // Diagonal /
        )

        for (pattern in winPatterns) {
            val cells = pattern.map { board[it] }
            if (cells.all { it == xUserId }) return xUserId
            if (cells.all { it == oUserId }) return oUserId
        }

        return null
    }

    /**
     * Check if game is a draw (board full, no winner).
     */
    fun isDraw(board: Array<String?>): Boolean {
        return board.all { it != null }
    }

    /**
     * Determine next turn.
     */
    fun nextTurn(currentTurnUserId: String, xUserId: String, oUserId: String): String {
        return if (currentTurnUserId == xUserId) oUserId else xUserId
    }

    /**
     * Map userId to symbol for display.
     */
    fun getSymbol(userId: String, xUserId: String, oUserId: String): String {
        return when (userId) {
            xUserId -> "X"
            oUserId -> "O"
            else -> ""
        }
    }

    /**
     * Get opponent userId.
     */
    fun getOpponent(userId: String, xUserId: String, oUserId: String): String {
        return if (userId == xUserId) oUserId else xUserId
    }
}
