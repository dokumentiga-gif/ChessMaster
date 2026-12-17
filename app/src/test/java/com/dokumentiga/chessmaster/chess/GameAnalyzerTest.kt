package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameAnalyzerTest {
    @Test
    fun analyzesEveryMoveInArchivedSequence() {
        val report = GameAnalyzer.analyze(
            Fen.write(Position.initial()),
            listOf("e2e4", "e7e5", "g1f3", "b8c6")
        )

        assertEquals(4, report.totalPlies)
        assertEquals(4, report.analyzedPlies)
        assertEquals("e2e4", report.moves.first().playedUci)
        assertEquals(Side.WHITE, report.moves.first().side)
        assertTrue(report.moves.all { it.centipawnLoss >= 0 })
    }

    @Test
    fun rejectsInvalidArchivedMove() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            GameAnalyzer.analyze(Fen.write(Position.initial()), listOf("e2e5"))
        }
    }
}
