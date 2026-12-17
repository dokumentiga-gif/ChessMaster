package com.dokumentiga.chessmaster.chess

import kotlin.math.abs

enum class AiDifficulty(val label: String, val depth: Int, val nodeLimit: Int) {
    BEGINNER("Pemula", 1, 2_000),
    EASY("Mudah", 2, 8_000),
    MEDIUM("Menengah", 3, 30_000),
    HARD("Sulit", 3, 90_000),
    EXPERT("Ahli", 4, 180_000)
}

data class AiResult(val move: Move?, val nodes: Int, val completedDepth: Int)

object ChessAi {
    private const val MATE_SCORE = 100_000
    private val values = mapOf(
        PieceType.PAWN to 100, PieceType.KNIGHT to 320, PieceType.BISHOP to 330,
        PieceType.ROOK to 500, PieceType.QUEEN to 900, PieceType.KING to 20_000
    )

    fun chooseMove(position: Position, difficulty: AiDifficulty = AiDifficulty.MEDIUM): AiResult {
        val legal = ChessEngine.legalMoves(position)
        if (legal.isEmpty()) return AiResult(null, 0, 0)
        val search = Search(difficulty.nodeLimit)
        var best = legal.first()
        var completed = 0
        for (depth in 1..difficulty.depth) {
            try {
                val result = search.root(position, depth)
                best = result.first
                completed = depth
            } catch (_: SearchLimitReached) {
                break
            }
        }
        return AiResult(best, search.nodes, completed)
    }

    private class Search(private val nodeLimit: Int) {
        var nodes = 0
            private set

        fun root(position: Position, depth: Int): Pair<Move, Int> {
            var alpha = -MATE_SCORE
            var bestMove: Move? = null
            var bestScore = -MATE_SCORE
            val moves = ordered(position, ChessEngine.legalMoves(position))
            for (move in moves) {
                tick()
                val next = ChessEngine.applyGeneratedMove(position, move)
                val score = -negamax(next, depth - 1, -MATE_SCORE, -alpha, 1)
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
                if (score > alpha) alpha = score
            }
            return (bestMove ?: moves.first()) to bestScore
        }

        private fun negamax(position: Position, depth: Int, alphaStart: Int, beta: Int, ply: Int): Int {
            tick()
            val moves = ChessEngine.legalMoves(position)
            if (moves.isEmpty()) {
                return if (ChessEngine.isInCheck(position)) -MATE_SCORE + ply else 0
            }
            if (position.halfmoveClock >= 100 || ChessEngine.isInsufficientMaterial(position)) return 0
            if (depth <= 0) return evaluate(position)

            var alpha = alphaStart
            for (move in ordered(position, moves)) {
                val next = ChessEngine.applyGeneratedMove(position, move)
                val score = -negamax(next, depth - 1, -beta, -alpha, ply + 1)
                if (score >= beta) return score
                if (score > alpha) alpha = score
            }
            return alpha
        }

        private fun tick() {
            nodes++
            if (nodes > nodeLimit) throw SearchLimitReached
        }

        private fun ordered(position: Position, moves: List<Move>): List<Move> =
            moves.sortedByDescending { move ->
                val attacker = position[move.from]?.type
                val victim = if (move.isEnPassant) PieceType.PAWN else position[move.to]?.type
                (if (victim != null) 10_000 + (values[victim] ?: 0) - (values[attacker] ?: 0) / 10 else 0) +
                    (move.promotion?.let { values[it] } ?: 0)
            }
    }

    private fun evaluate(position: Position): Int {
        var score = 0
        for (index in 0..63) {
            val piece = position.board[index] ?: continue
            val sign = if (piece.side == position.sideToMove) 1 else -1
            val advancement = if (piece.side == Side.WHITE) index / 8 else 7 - index / 8
            val center = 7 - (abs(3 - index % 8) + abs(3 - index / 8))
            val positional = when (piece.type) {
                PieceType.PAWN -> advancement * 7 + center
                PieceType.KNIGHT, PieceType.BISHOP -> center * 4
                PieceType.QUEEN -> center
                else -> 0
            }
            score += sign * ((values[piece.type] ?: 0) + positional)
        }
        return score
    }

    private object SearchLimitReached : RuntimeException()
}
