package com.dokumentiga.chessmaster.chess

data class PgnMetadata(
    val date: String,
    val white: String = "Pemain",
    val black: String = "ChessMaster",
    val result: String,
    val termination: String,
    val event: String = "ChessMaster Offline"
)

object PgnExporter {
    fun export(initial: Position, movesUci: List<String>, metadata: PgnMetadata): String {
        val tags = listOf(
            "Event" to metadata.event,
            "Site" to "Local",
            "Date" to metadata.date,
            "White" to metadata.white,
            "Black" to metadata.black,
            "Result" to metadata.result,
            "Termination" to metadata.termination
        )
        var current = initial
        val sanMoves = mutableListOf<String>()
        movesUci.forEach { uci ->
            val move = ChessEngine.legalMoves(current).firstOrNull { it.toString() == uci }
                ?: throw IllegalArgumentException("PGN berisi langkah tidak legal: $uci")
            val san = san(current, move)
            current = ChessEngine.play(current, move)
            val after = ChessEngine.status(current)
            sanMoves += san + when (after) {
                GameStatus.CHECKMATE -> "#"
                GameStatus.CHECK -> "+"
                else -> ""
            }
        }

        val numbered = buildString {
            var moveNumber = initial.fullmoveNumber
            var index = 0
            if (initial.sideToMove == Side.BLACK && sanMoves.isNotEmpty()) {
                append(moveNumber).append("... ").append(sanMoves[index++]).append(' ')
                moveNumber++
            }
            while (index < sanMoves.size) {
                append(moveNumber).append(". ").append(sanMoves[index++])
                if (index < sanMoves.size) append(' ').append(sanMoves[index++])
                append(' ')
                moveNumber++
            }
            append(metadata.result)
        }
        return tags.joinToString("\n") { (key, value) -> "[$key \"$value\"]" } +
            "\n\n" + numbered.trim() + "\n"
    }

    private fun san(position: Position, move: Move): String {
        if (move.isCastle) return if (move.to.file == 6) "O-O" else "O-O-O"
        val moving = position[move.from] ?: error("Bidak asal tidak ditemukan")
        val capture = position[move.to] != null || move.isEnPassant
        val alternatives = ChessEngine.legalMoves(position).filter {
            it.from != move.from && it.to == move.to && position[it.from]?.type == moving.type
        }
        val disambiguation = if (alternatives.isEmpty()) "" else {
            val sameFile = alternatives.any { it.from.file == move.from.file }
            val sameRank = alternatives.any { it.from.rank == move.from.rank }
            when {
                !sameFile -> ('a'.code + move.from.file).toChar().toString()
                !sameRank -> (move.from.rank + 1).toString()
                else -> move.from.toString()
            }
        }
        val prefix = when (moving.type) {
            PieceType.KING -> "K"
            PieceType.QUEEN -> "Q"
            PieceType.ROOK -> "R"
            PieceType.BISHOP -> "B"
            PieceType.KNIGHT -> "N"
            PieceType.PAWN -> if (capture) ('a'.code + move.from.file).toChar().toString() else ""
        }
        val promotion = move.promotion?.let { "=${when (it) {
            PieceType.QUEEN -> "Q"
            PieceType.ROOK -> "R"
            PieceType.BISHOP -> "B"
            PieceType.KNIGHT -> "N"
            PieceType.KING -> "K"
            PieceType.PAWN -> "P"
        }}" } ?: ""
        return prefix + disambiguation + (if (capture) "x" else "") + move.to + promotion
    }
}
