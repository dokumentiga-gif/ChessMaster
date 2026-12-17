package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessPuzzleTest {
    @Test
    fun everyCatalogSolutionIsLegalAndCheckmate() {
        assertTrue(ChessPuzzleCatalog.puzzles.isNotEmpty())

        ChessPuzzleCatalog.puzzles.forEach { puzzle ->
            val position = Fen.parse(puzzle.fen)
            val move = ChessEngine.legalMoves(position).firstOrNull {
                it.toString() == puzzle.solutionUci
            }

            assertTrue("Solution ${puzzle.solutionUci} for ${puzzle.id} must be legal", move != null)
            val result = ChessEngine.play(position, move!!)
            assertEquals("Puzzle ${puzzle.id} must end in checkmate", GameStatus.CHECKMATE, ChessEngine.status(result))
        }
    }
}
