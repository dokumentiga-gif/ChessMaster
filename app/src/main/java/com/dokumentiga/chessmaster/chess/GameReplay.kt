package com.dokumentiga.chessmaster.chess

/**
 * Builds each position in an archived game from its starting FEN and UCI moves.
 * The returned list includes the initial position at index 0.
 */
object GameReplay {
    fun positions(initialFen: String, movesUci: List<String>): List<Position> {
        var current = Fen.parse(initialFen)
        val result = ArrayList<Position>(movesUci.size + 1)
        result += current
        movesUci.forEach { uci ->
            val move = ChessEngine.legalMoves(current).firstOrNull { it.toString() == uci }
                ?: throw IllegalArgumentException("Langkah arsip tidak legal: $uci")
            current = ChessEngine.play(current, move)
            result += current
        }
        return result
    }
}
