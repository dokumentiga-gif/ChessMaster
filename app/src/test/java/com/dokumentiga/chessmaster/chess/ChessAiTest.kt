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
    }

    @Test fun returnsNoMoveWhenTheSideIsCheckmated() {
        val mate = Fen.parse("7k/6Q1/6K1/8/8/8/8/8 b - - 0 1")
        val result = ChessAi.chooseMove(mate, AiDifficulty.BEGINNER)
        assertTrue(result.move == null)
    }
}
