package com.dokumentiga.chessmaster.chess

data class ImportedPgn(
    val tags: Map<String, String>,
    val initialPosition: Position,
    val movesUci: List<String>,
    val finalPosition: Position,
    val result: String
)

object PgnImporter {
    private val tagPattern = Regex("""^\s*\[([A-Za-z0-9_]+)\s+"((?:\\.|[^"])*)"\]\s*$""")
    private val results = setOf("1-0", "0-1", "1/2-1/2", "*")

    fun import(text: String): ImportedPgn {
        require(text.isNotBlank()) { "File PGN kosong." }
        val tags = linkedMapOf<String, String>()
        val body = StringBuilder()
        text.lineSequence().forEach { line ->
            val match = tagPattern.matchEntire(line)
            if (match != null) tags[match.groupValues[1]] = match.groupValues[2]
            else if (!line.trim().startsWith("%")) body.append(line).append(' ')
        }
        val initial = tags["FEN"]?.let { Fen.parse(it) } ?: Position.initial()
        val tokens = tokenize(body.toString())
        var current = initial
        val moves = mutableListOf<String>()
        var result = tags["Result"] ?: "*"
        for (token in tokens) {
            if (token in results) { result = token; break }
            val san = token.replace(Regex("""^\d+\.(?:\.\.)?"""), "")
            if (san.isBlank() || san.matches(Regex("""\d+\.{1,3}"""))) continue
            val normalized = normalize(san)
            val candidates = ChessEngine.legalMoves(current).filter { normalize(toSan(current, it)) == normalized }
            require(candidates.size == 1) {
                "Langkah PGN tidak valid atau ambigu: " + token + " pada langkah " + (moves.size + 1) + "."
            }
            val move = candidates.single()
            moves += move.toString()
            current = ChessEngine.play(current, move)
        }
        return ImportedPgn(tags, initial, moves, current, result)
    }

    private fun tokenize(source: String): List<String> {
        val cleaned = source.replace(Regex("""\{[^}]*}"""), " ")
            .replace(Regex(""";[^\r\n]*"""), " ")
        val main = buildString {
            var depth = 0
            cleaned.forEach { ch ->
                when (ch) {
                    '(' -> depth++
                    ')' -> if (depth > 0) depth--
                    else -> if (depth == 0) append(ch)
                }
            }
        }
        return main.split(Regex("""\s+""")).filter { it.isNotBlank() }
            .filterNot { it.matches(Regex("""\$\d+""")) }
    }

    private fun normalize(san: String): String = san.replace('0', 'O')
        .replace(Regex("""[+#?!]+$"""), "")
        .replace(Regex("""e\.p\.$""", RegexOption.IGNORE_CASE), "").trim()

    private fun toSan(position: Position, move: Move): String {
        if (move.isCastle) return if (move.to.file == 6) "O-O" else "O-O-O"
        val piece = position[move.from] ?: error("Bidak asal tidak ditemukan")
        val capture = position[move.to] != null || move.isEnPassant
        val alternatives = ChessEngine.legalMoves(position).filter {
            it.from != move.from && it.to == move.to && position[it.from]?.type == piece.type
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
        val prefix = when (piece.type) {
            PieceType.KING -> "K"
            PieceType.QUEEN -> "Q"
            PieceType.ROOK -> "R"
            PieceType.BISHOP -> "B"
            PieceType.KNIGHT -> "N"
            PieceType.PAWN -> if (capture) ('a'.code + move.from.file).toChar().toString() else ""
        }
        val promotion = move.promotion?.let { "=" + it.fen.uppercaseChar() } ?: ""
        val base = prefix + disambiguation + (if (capture) "x" else "") + move.to + promotion
        val next = ChessEngine.play(position, move)
        return base + when (ChessEngine.status(next)) {
            GameStatus.CHECKMATE -> "#"
            GameStatus.CHECK -> "+"
            else -> ""
        }
    }
}
