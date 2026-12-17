package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PgnImporterTest {
    @Test fun importsMainLineAndSkipsCommentsAndVariations() {
        val game = PgnImporter.import(
            """[Event "Friendly"]
[Result "1-0"]

1. e4 {center} e5 (1... c5) 2. Nf3 Nc6 1-0"""
        )
        assertEquals(listOf("e2e4", "e7e5", "g1f3", "b8c6"), game.movesUci)
        assertEquals("Friendly", game.tags["Event"])
        assertEquals("1-0", game.result)
        assertEquals("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3", Fen.write(game.finalPosition))
    }

    @Test fun importsFenAndPromotion() {
        val pgn = """[FEN "7k/P7/8/8/8/8/8/7K w - - 0 1"]
[Result "*"]

1. a8=Q *"""
        val game = try {
            PgnImporter.import(pgn)
        } catch (error: IllegalArgumentException) {
            throw AssertionError("Promotion PGN import failed: ${error.message}", error)
        }
        assertEquals(listOf("a7a8q"), game.movesUci)
        assertEquals(PieceType.QUEEN, game.finalPosition[Square.parse("a8")]?.type)
    }

    @Test fun rejectsIllegalMove() {
        assertTrue(runCatching { PgnImporter.import("1. e5 *") }.exceptionOrNull() is IllegalArgumentException)
    }
}
