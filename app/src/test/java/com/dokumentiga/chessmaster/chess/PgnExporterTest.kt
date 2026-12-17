package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertTrue
import org.junit.Test

class PgnExporterTest {
    @Test
    fun exportsStandardSanMoveText() {
        val moves = listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6")
        val pgn = PgnExporter.export(
            Position.initial(),
            moves,
            PgnMetadata(
                date = "2026.12.17",
                result = "1-0",
                termination = "test"
            )
        )

        assertTrue(pgn.contains("[Result \"1-0\"]"))
        assertTrue(pgn.endsWith("1. e4 e5 2. Nf3 Nc6 3. Bb5 a6 1-0\n"))
    }

    @Test
    fun exportsPromotionNotation() {
        val position = Fen.parse("8/P6k/8/8/8/8/8/4K3 w - - 0 1")
        val pgn = PgnExporter.export(
            position,
            listOf("a7a8q"),
            PgnMetadata(
                date = "2026.12.17",
                result = "1-0",
                termination = "test"
            )
        )

        assertTrue("Unexpected promotion PGN: $pgn", pgn.endsWith("1. a8=Q 1-0\n"))
    }
}
