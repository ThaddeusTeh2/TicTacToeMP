package com.dx.tictactoemp.domain

import kotlin.random.Random

object RoomCodeGenerator {
    // Exclude ambiguous characters: 0, O, I, 1
    private const val CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 6

    fun generate(): String {
        return (1..CODE_LENGTH)
            .map { CHARS[Random.nextInt(CHARS.length)] }
            .joinToString("")
    }
}
