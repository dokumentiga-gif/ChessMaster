package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Test

class GameArchiveEntityTest {
    @Test
    fun archiveRoundTripPreservesPgnAndMoves() {
        val archive = GameArchive(
            id = "test-archive",
            playedAt = 1_765_000_000_000L,
            result = "1-0",
            termination = "checkmate",
            moveCount = 3,
            pgn = "[Result \"1-0\"]\n\n1. e4 e5 2. Qh5# 1-0",
            finalFen = "fen-final",
            difficulty = "EASY",
            initialFen = "fen-initial",
            movesUci = listOf("e2e4", "e7e5", "d1h5"),
            clockMinutes = 5
        )

        val restored = GameArchiveEntity.fromArchive(archive).toArchive()

        assertEquals(archive, restored)
    }

    @Test
    fun emptyMoveSequenceRoundTripsAsEmptyList() {
        val entity = GameArchiveEntity(
            id = "empty",
            playedAt = 0L,
            result = "*",
            termination = "imported",
            moveCount = 0,
            pgn = "",
            finalFen = "",
            difficulty = "PGN",
            initialFen = "",
            movesUci = "",
            clockMinutes = 0
        )

        assertEquals(emptyList<String>(), entity.toArchive().movesUci)
    }
}
