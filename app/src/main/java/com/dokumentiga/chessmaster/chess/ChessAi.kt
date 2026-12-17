package com.dokumentiga.chessmaster.chess

import kotlin.math.abs

enum class AiDifficulty(val label: String, val depth: Int, val nodeLimit: Int) {
    BEGINNER("Pemula", 1, 2_000),
    EASY("Mudah", 2, 8_000),
    MEDIUM("Menengah", 3, 30_000),
    HARD("Sulit", 3, 90_000),
    EXPERT("Ahli", 4, 180_000)
}

data class AiResult(
    val move: Move?,
    val nodes: Int,
    val completedDepth: Int,
    val transpositionHits: Int = 0,
    val quiescenceNodes: Int = 0
)

enum class MoveQuality(val label: String) {
    BEST("Terbaik"),
    EXCELLENT("Sangat bagus"),
    GOOD("Bagus"),
    INACCURACY("Kurang tepat"),
    MISTAKE("Kesalahan"),
    BLUNDER("Blunder")
}

data class MoveAnalysis(
    val playedMove: Move,
    val bestMove: Move,
    val bestScore: Int,
    val playedScore: Int,
    val centipawnLoss: Int,
    val quality: MoveQuality
)

object ChessAi {
    private const val MATE_SCORE = 100_000
    private const val MAX_QUIESCENCE_PLY = 8
    private const val MAX_TT_ENTRIES = 100_000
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
        return AiResult(best, search.nodes, completed, search.transpositionHits, search.quiescenceNodes)
    }

    fun analyzeMove(
        position: Position,
        playedMove: Move,
        difficulty: AiDifficulty = AiDifficulty.EASY
    ): MoveAnalysis {
        val accepted = ChessEngine.legalMoves(position).firstOrNull {
            it.from == playedMove.from && it.to == playedMove.to && it.promotion == playedMove.promotion
        } ?: throw IllegalArgumentException("Langkah analisis tidak legal: $playedMove")
        val best = chooseMove(position, difficulty).move
            ?: throw IllegalArgumentException("Tidak ada langkah legal untuk dianalisis")
        val depth = difficulty.depth.coerceAtLeast(1)
        val bestScore = Search(difficulty.nodeLimit).scoreMove(position, best, depth)
        val playedScore = Search(difficulty.nodeLimit).scoreMove(position, accepted, depth)
        val loss = (bestScore - playedScore).coerceAtLeast(0)
        val quality = when {
            accepted == best && loss <= 10 -> MoveQuality.BEST
            loss <= 20 -> MoveQuality.EXCELLENT
            loss <= 50 -> MoveQuality.GOOD
            loss <= 100 -> MoveQuality.INACCURACY
            loss <= 200 -> MoveQuality.MISTAKE
            else -> MoveQuality.BLUNDER
        }
        return MoveAnalysis(accepted, best, bestScore, playedScore, loss, quality)
    }

    private class Search(private val nodeLimit: Int) {
        var nodes = 0
            private set
        var transpositionHits = 0
            private set
        var quiescenceNodes = 0
            private set

        private enum class Bound { EXACT, LOWER, UPPER }
        private data class Entry(val depth: Int, val score: Int, val bound: Bound, val bestMove: Move?)
        private val table = HashMap<String, Entry>()

        fun scoreMove(position: Position, move: Move, depth: Int): Int {
            val next = ChessEngine.applyGeneratedMove(position, move)
            return try {
                -negamax(next, depth - 1, -MATE_SCORE, MATE_SCORE, 1)
            } catch (_: SearchLimitReached) {
                -evaluate(next)
            }
        }

        fun root(position: Position, depth: Int): Pair<Move, Int> {
            var alpha = -MATE_SCORE
            val beta = MATE_SCORE
            var bestMove: Move? = null
            var bestScore = -MATE_SCORE
            val key = positionKey(position)
            val ttMove = table[key]?.bestMove
            val moves = ordered(position, ChessEngine.legalMoves(position), ttMove)
            for (move in moves) {
                tick()
                val next = ChessEngine.applyGeneratedMove(position, move)
                val score = -negamax(next, depth - 1, -beta, -alpha, 1)
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
                if (score > alpha) alpha = score
            }
            val chosen = bestMove ?: moves.first()
            store(key, Entry(depth, bestScore, Bound.EXACT, chosen))
            return chosen to bestScore
        }

        private fun negamax(position: Position, depth: Int, alphaStart: Int, beta: Int, ply: Int): Int {
            tick()
            val inCheck = ChessEngine.isInCheck(position)
            val moves = ChessEngine.legalMoves(position)
            if (moves.isEmpty()) return if (inCheck) -MATE_SCORE + ply else 0
            if (position.halfmoveClock >= 100 || ChessEngine.isInsufficientMaterial(position)) return 0
            if (depth <= 0) return quiescence(position, alphaStart, beta, ply, 0)

            val key = positionKey(position)
            val originalAlpha = alphaStart
            val cached = table[key]
            if (cached != null && cached.depth >= depth) {
                transpositionHits++
                when (cached.bound) {
                    Bound.EXACT -> return cached.score
                    Bound.LOWER -> if (cached.score >= beta) return cached.score
                    Bound.UPPER -> if (cached.score <= alphaStart) return cached.score
                }
            }

            var alpha = alphaStart
            var bestMove: Move? = null
            var bestScore = -MATE_SCORE
            for (move in ordered(position, moves, cached?.bestMove)) {
                val next = ChessEngine.applyGeneratedMove(position, move)
                val score = -negamax(next, depth - 1, -beta, -alpha, ply + 1)
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
                if (score > alpha) alpha = score
                if (alpha >= beta) break
            }

            val bound = when {
                bestScore <= originalAlpha -> Bound.UPPER
                bestScore >= beta -> Bound.LOWER
                else -> Bound.EXACT
            }
            store(key, Entry(depth, bestScore, bound, bestMove))
            return bestScore
        }

        private fun quiescence(
            position: Position,
            alphaStart: Int,
            beta: Int,
            ply: Int,
            qPly: Int
        ): Int {
            tick()
            quiescenceNodes++
            val inCheck = ChessEngine.isInCheck(position)
            val legal = ChessEngine.legalMoves(position)
            if (legal.isEmpty()) return if (inCheck) -MATE_SCORE + ply else 0
            if (position.halfmoveClock >= 100 || ChessEngine.isInsufficientMaterial(position)) return 0
            if (qPly >= MAX_QUIESCENCE_PLY) return evaluate(position)

            var alpha = alphaStart
            if (!inCheck) {
                val standPat = evaluate(position)
                if (standPat >= beta) return standPat
                if (standPat > alpha) alpha = standPat
            }

            val tacticalMoves = if (inCheck) legal else legal.filter { move ->
                move.isEnPassant || position[move.to] != null || move.promotion != null
            }
            if (tacticalMoves.isEmpty()) return alpha

            for (move in ordered(position, tacticalMoves)) {
                val next = ChessEngine.applyGeneratedMove(position, move)
                val score = -quiescence(next, -beta, -alpha, ply + 1, qPly + 1)
                if (score >= beta) return score
                if (score > alpha) alpha = score
            }
            return alpha
        }

        private fun tick() {
            nodes++
            if (nodes > nodeLimit) throw SearchLimitReached
        }

        private fun store(key: String, entry: Entry) {
            val previous = table[key]
            if (previous == null || entry.depth >= previous.depth || entry.bound == Bound.EXACT) {
                if (table.size >= MAX_TT_ENTRIES && previous == null) table.clear()
                table[key] = entry
            }
        }

        private fun positionKey(position: Position): String {
            // FEN includes side-to-move, castling, en-passant and draw clock state.
            return Fen.write(position)
        }

        private fun ordered(position: Position, moves: List<Move>, ttMove: Move? = null): List<Move> =
            moves.sortedByDescending { move ->
                val attacker = position[move.from]?.type
                val victim = if (move.isEnPassant) PieceType.PAWN else position[move.to]?.type
                val captureScore = if (victim != null)
                    10_000 + (values[victim] ?: 0) - (values[attacker] ?: 0) / 10 else 0
                val promotionScore = move.promotion?.let { 8_000 + (values[it] ?: 0) } ?: 0
                val transpositionScore = if (move == ttMove) 1_000_000 else 0
                transpositionScore + captureScore + promotionScore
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
