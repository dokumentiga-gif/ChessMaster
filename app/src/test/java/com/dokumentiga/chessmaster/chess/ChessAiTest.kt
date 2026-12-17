package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessAiTest {
    @Test fun alwaysReturnsALegalMoveFromTheInitialPosition() {
        val position = Position.initial()
        val result = ChessAi.chooseMove(position, AiDifficulty.BEGINNER)
        assertNotNull(result.move)
        assertTrue(ChessEngine.legalMoves(position).contains(result.move))
        assertTrue(result.nodes > 0)
        assertTrue("Quiescence search should run at the leaf nodes", result.quiescenceNodes > 0)
    }

    @Test fun returnsNoMoveWhenTheSideIsCheckmated() {
        val mate = Fen.parse("7k/6Q1/6K1/8/8/8/8/8 b - - 0 1")
        val result = ChessAi.chooseMove(mate, AiDifficulty.BEGINNER)
        assertTrue(result.move == null)
    }

    @Test fun searchReportsCompletedDepthAndKeepsTheMoveLegal() {
        val position = Fen.parse("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3")
        val result = ChessAi.chooseMove(position, AiDifficulty.EASY)
        assertNotNull(result.move)
        assertTrue(ChessEngine.legalMoves(position).contains(result.move))
        assertTrue(result.completedDepth in 1..AiDifficulty.EASY.depth)
        assertTrue(result.nodes <= AiDifficulty.EASY.nodeLimit + 1)
        assertTrue(result.elapsedMillis >= 0)
        assertTrue(AiDifficulty.values().all { it.thinkTimeMillis > 0 })
        assertTrue(AiDifficulty.values().toList().zipWithNext().all { (a, b) -> a.thinkTimeMillis < b.thinkTimeMillis })
    }
}
