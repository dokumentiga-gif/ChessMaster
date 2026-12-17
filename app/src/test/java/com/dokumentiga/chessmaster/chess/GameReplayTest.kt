package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GameReplayTest {
    @Test
    fun replaysMovesFromInitialPosition() {
        val positions = GameReplay.positions(
            Fen.write(Position.initial()),
            listOf("e2e4", "e7e5", "g1f3", "b8c6")
        )

        assertEquals(5, positions.size)
        assertEquals(Piece(Side.WHITE, PieceType.PAWN), positions[1][Square.parse("e4")])
        assertEquals(Piece(Side.BLACK, PieceType.PAWN), positions[2][Square.parse("e5")])
        assertEquals(Piece(Side.WHITE, PieceType.KNIGHT), positions[3][Square.parse("f3")])
    }

    @Test
    fun rejectsIllegalOrCorruptMoveSequence() {
        assertThrows(IllegalArgumentException::class.java) {
            GameReplay.positions(Fen.write(Position.initial()), listOf("e2e5"))
        }
    }
}
