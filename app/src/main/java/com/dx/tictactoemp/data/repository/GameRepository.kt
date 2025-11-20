package com.dx.tictactoemp.data.repository

import android.util.Log
import com.dx.tictactoemp.data.model.GameRoom
import com.dx.tictactoemp.data.model.GameStatus
import com.dx.tictactoemp.data.model.Players
import com.dx.tictactoemp.domain.GameEngine
import com.dx.tictactoemp.domain.RoomCodeGenerator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val database: DatabaseReference
) {
    private val roomsRef = database.child("rooms")

    suspend fun createRoom(creatorUserId: String): Result<String> {
        return try {
            val code = generateUniqueCode()
            val roomId = roomsRef.push().key ?: return Result.failure(Exception("Failed to generate room ID"))

            val room = GameRoom(
                roomId = roomId,
                code = code,
                board = "",
                players = Players(xUserId = creatorUserId, oUserId = ""),
                turn = creatorUserId,
                status = GameStatus.ACTIVE,
                winner = null
            )

            roomsRef.child(roomId).setValue(room).await()
            Result.success(roomId)
        } catch (e: Exception) {
            Log.e("GameRepository", "Error creating room: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun joinRoom(code: String, joinerUserId: String): Result<String> {
        return try {
            // Find room by code
            val snapshot = roomsRef.orderByChild("code").equalTo(code).get().await()
            
            if (!snapshot.exists()) {
                return Result.failure(Exception("Room not found"))
            }

            val roomId = snapshot.children.first().key ?: return Result.failure(Exception("Invalid room"))
            val room = snapshot.children.first().getValue(GameRoom::class.java)
                ?: return Result.failure(Exception("Invalid room data"))

            if (room.players.oUserId.isNotEmpty()) {
                return Result.failure(Exception("Room is full"))
            }

            // Update room with second player
            roomsRef.child(roomId).child("players").child("oUserId").setValue(joinerUserId).await()
            
            Result.success(roomId)
        } catch (e: Exception) {
            Log.e("GameRepository", "Error joining room: ${e.message}")
            Result.failure(e)
        }
    }

    fun observeRoom(roomId: String): Flow<GameRoom?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val room = snapshot.getValue(GameRoom::class.java)
                trySend(room)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("GameRepository", "Room observation cancelled: ${error.message}")
                trySend(null)
            }
        }

        roomsRef.child(roomId).addValueEventListener(listener)

        awaitClose {
            roomsRef.child(roomId).removeEventListener(listener)
        }
    }

    suspend fun submitMove(roomId: String, cellIndex: Int, userId: String): Result<Unit> {
        return try {
            roomsRef.child(roomId).runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val room = currentData.getValue(GameRoom::class.java)
                        ?: return Transaction.abort()

                    // Verify it's player's turn
                    if (room.turn != userId) {
                        Log.d("GameRepository", "Not player's turn")
                        return Transaction.abort()
                    }

                    // Verify game is active
                    if (room.status != GameStatus.ACTIVE) {
                        Log.d("GameRepository", "Game not active")
                        return Transaction.abort()
                    }

                    // Parse board and check move legality
                    val board = GameEngine.parseBoard(room.board)
                    if (!GameEngine.isLegalMove(board, cellIndex, userId)) {
                        Log.d("GameRepository", "Illegal move")
                        return Transaction.abort()
                    }

                    // Apply move
                    val newBoard = GameEngine.applyMove(board, cellIndex, userId)
                    val updatedBoard = GameEngine.parseBoard(newBoard)

                    // Check for winner or draw
                    val winner = GameEngine.computeWinner(updatedBoard, room.players.xUserId, room.players.oUserId)
                    val isDraw = winner == null && GameEngine.isDraw(updatedBoard)

                    currentData.child("board").value = newBoard

                    if (winner != null) {
                        currentData.child("status").value = GameStatus.FINISHED.name
                        currentData.child("winner").value = winner
                    } else if (isDraw) {
                        currentData.child("status").value = GameStatus.FINISHED.name
                        currentData.child("winner").value = null
                    } else {
                        // Switch turn
                        val nextTurn = GameEngine.nextTurn(userId, room.players.xUserId, room.players.oUserId)
                        currentData.child("turn").value = nextTurn
                    }

                    return Transaction.success(currentData)
                }

                override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
                    if (error != null) {
                        Log.e("GameRepository", "Transaction error: ${error.message}")
                    }
                }
            }).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("GameRepository", "Error submitting move: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun forfeit(roomId: String, userId: String): Result<Unit> {
        return try {
            val snapshot = roomsRef.child(roomId).get().await()
            val room = snapshot.getValue(GameRoom::class.java)
                ?: return Result.failure(Exception("Room not found"))

            val opponent = GameEngine.getOpponent(userId, room.players.xUserId, room.players.oUserId)

            roomsRef.child(roomId).updateChildren(
                mapOf(
                    "status" to GameStatus.FORFEITED.name,
                    "winner" to opponent
                )
            ).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("GameRepository", "Error forfeiting: ${e.message}")
            Result.failure(e)
        }
    }

    private suspend fun generateUniqueCode(): String {
        var code: String
        var exists: Boolean

        do {
            code = RoomCodeGenerator.generate()
            val snapshot = roomsRef.orderByChild("code").equalTo(code).get().await()
            exists = snapshot.exists()
        } while (exists)

        return code
    }
}
