package com.dokumentiga.chessmaster.chess

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {
    @Test fun initialPositionHasTwentyLegalMoves() {
        val position = Position.initial()
        assertEquals(20, ChessEngine.legalMoves(position).size)
        assertEquals(20L, ChessEngine.perft(position, 1))
        assertEquals(400L, ChessEngine.perft(position, 2))
        assertEquals(8902L, ChessEngine.perft(position, 3))
    }

    @Test fun rejectsMoveThatLeavesOwnKingInCheck() {
        val position = Fen.parse("4r1k1/8/8/8/8/8/4R3/4K3 w - - 0 1")
        assertFalse(ChessEngine.legalMovesFrom(position, Square.parse("e2"))
            .any { it.to == Square.parse("f2") })
    }

    @Test fun supportsEnPassant() {
        val position = Fen.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val move = ChessEngine.legalMovesFrom(position, Square.parse("e5"))
            .first { it.to == Square.parse("d6") }
        assertTrue(move.isEnPassant)
        val next = ChessEngine.play(position, move)
        assertEquals(null, next[Square.parse("d5")])
        assertEquals(Piece(Side.WHITE, PieceType.PAWN), next[Square.parse("d6")])
    }

    @Test fun supportsPromotionToAllFourPieces() {
        val position = Fen.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val moves = ChessEngine.legalMovesFrom(position, Square.parse("a7"))
            .filter { it.to == Square.parse("a8") }
        assertEquals(setOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT),
            moves.mapNotNull { it.promotion }.toSet())
    }

    @Test fun supportsBothCastlingSides() {
        val position = Fen.parse("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val castles = ChessEngine.legalMovesFrom(position, Square.parse("e1")).filter { it.isCastle }
        assertEquals(setOf("g1", "c1"), castles.map { it.to.toString() }.toSet())
    }

    @Test fun detectsCheckmateAndStalemate() {
        val mate = Fen.parse("7k/6Q1/6K1/8/8/8/8/8 b - - 0 1")
        val stale = Fen.parse("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertEquals(GameStatus.CHECKMATE, ChessEngine.status(mate))
        assertEquals(GameStatus.STALEMATE, ChessEngine.status(stale))
    }

    @Test fun fenRoundTripPreservesInitialPosition() {
        val initial = Position.initial()
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", Fen.write(initial))
        assertEquals(initial, Fen.parse(Fen.write(initial)))
    }
}
