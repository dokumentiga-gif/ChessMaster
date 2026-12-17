package com.dokumentiga.chessmaster.chess

enum class Side { WHITE, BLACK;
    fun opposite(): Side = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fen: Char) {
    KING('k'), QUEEN('q'), ROOK('r'), BISHOP('b'), KNIGHT('n'), PAWN('p')
}

data class Piece(val side: Side, val type: PieceType)

@JvmInline
value class Square(val index: Int) {
    init { require(index in 0..63) }
    val file: Int get() = index % 8
    val rank: Int get() = index / 8
    override fun toString(): String = "${('a'.code + file).toChar()}${rank + 1}"

    companion object {
        fun of(file: Int, rank: Int): Square? =
            if (file in 0..7 && rank in 0..7) Square(rank * 8 + file) else null

        fun parse(text: String): Square {
            require(text.length == 2 && text[0] in 'a'..'h' && text[1] in '1'..'8') {
                "Kotak tidak valid: $text"
            }
            return Square((text[1] - '1') * 8 + (text[0] - 'a'))
        }
    }
}

data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isEnPassant: Boolean = false,
    val isCastle: Boolean = false
) {
    override fun toString(): String = from.toString() + to.toString() +
        (promotion?.fen?.toString() ?: "")
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun fen(): String = buildString {
        if (whiteKingSide) append('K')
        if (whiteQueenSide) append('Q')
        if (blackKingSide) append('k')
        if (blackQueenSide) append('q')
        if (isEmpty()) append('-')
    }
}

data class Position(
    val board: List<Piece?>,
    val sideToMove: Side = Side.WHITE,
    val castling: CastlingRights = CastlingRights(),
    val enPassant: Square? = null,
    val halfmoveClock: Int = 0,
    val fullmoveNumber: Int = 1
) {
    init {
        require(board.size == 64) { "Papan harus memiliki 64 kotak" }
        require(halfmoveClock >= 0 && fullmoveNumber >= 1)
    }

    operator fun get(square: Square): Piece? = board[square.index]

    companion object {
        fun initial(): Position {
            val board = MutableList<Piece?>(64) { null }
            val back = listOf(
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
            )
            for (file in 0..7) {
                board[file] = Piece(Side.WHITE, back[file])
                board[8 + file] = Piece(Side.WHITE, PieceType.PAWN)
                board[48 + file] = Piece(Side.BLACK, PieceType.PAWN)
                board[56 + file] = Piece(Side.BLACK, back[file])
            }
            return Position(board)
        }
    }
}

enum class GameStatus { PLAYING, CHECK, CHECKMATE, STALEMATE, DRAW_FIFTY_MOVE, DRAW_INSUFFICIENT_MATERIAL }

object ChessEngine {
    private val promotionTypes = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
    private val knightSteps = listOf(
        1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1, -1 to 2
    )
    private val kingSteps = listOf(
        1 to 0, -1 to 0, 0 to 1, 0 to -1, 1 to 1, 1 to -1, -1 to 1, -1 to -1
    )

    fun legalMoves(position: Position): List<Move> {
        val movingSide = position.sideToMove
        return pseudoLegalMoves(position).filter { move ->
            val next = applyGeneratedMove(position, move)
            !isInCheck(next, movingSide)
        }
    }

    fun legalMovesFrom(position: Position, from: Square): List<Move> =
        legalMoves(position).filter { it.from == from }

    fun play(position: Position, move: Move): Position {
        val legal = legalMoves(position)
        val accepted = legal.firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: throw IllegalArgumentException("Langkah tidak legal: $move")
        return applyGeneratedMove(position, accepted)
    }

    fun isInCheck(position: Position, side: Side = position.sideToMove): Boolean {
        val king = position.board.indexOfFirst { it == Piece(side, PieceType.KING) }
        if (king < 0) return true
        return isSquareAttacked(position, Square(king), side.opposite())
    }

    fun isSquareAttacked(position: Position, target: Square, by: Side): Boolean {
        for (index in 0..63) {
            val piece = position.board[index] ?: continue
            if (piece.side != by) continue
            val from = Square(index)
            val df = target.file - from.file
            val dr = target.rank - from.rank
            when (piece.type) {
                PieceType.PAWN -> {
                    val direction = if (by == Side.WHITE) 1 else -1
                    if (dr == direction && kotlin.math.abs(df) == 1) return true
                }
                PieceType.KNIGHT -> if ((kotlin.math.abs(df) == 1 && kotlin.math.abs(dr) == 2) ||
                    (kotlin.math.abs(df) == 2 && kotlin.math.abs(dr) == 1)) return true
                PieceType.KING -> if (kotlin.math.max(kotlin.math.abs(df), kotlin.math.abs(dr)) == 1) return true
                PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN -> {
                    val diagonal = kotlin.math.abs(df) == kotlin.math.abs(dr) && df != 0
                    val straight = (df == 0) xor (dr == 0)
                    val allowed = when (piece.type) {
                        PieceType.BISHOP -> diagonal
                        PieceType.ROOK -> straight
                        else -> diagonal || straight
                    }
                    if (allowed) {
                        val stepFile = df.compareTo(0)
                        val stepRank = dr.compareTo(0)
                        var file = from.file + stepFile
                        var rank = from.rank + stepRank
                        var blocked = false
                        while (file != target.file || rank != target.rank) {
                            val sq = Square.of(file, rank) ?: break
                            if (position[sq] != null) { blocked = true; break }
                            file += stepFile
                            rank += stepRank
                        }
                        if (!blocked) return true
                    }
                }
            }
        }
        return false
    }

    fun status(position: Position): GameStatus {
        val moves = legalMoves(position)
        if (moves.isEmpty()) {
            return if (isInCheck(position)) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (position.halfmoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        if (isInsufficientMaterial(position)) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        return if (isInCheck(position)) GameStatus.CHECK else GameStatus.PLAYING
    }

    fun isInsufficientMaterial(position: Position): Boolean {
        val pieces = position.board.filterNotNull()
        if (pieces.any { it.type == PieceType.PAWN || it.type == PieceType.ROOK || it.type == PieceType.QUEEN }) return false
        val minors = pieces.filter { it.type == PieceType.BISHOP || it.type == PieceType.KNIGHT }
        if (minors.isEmpty()) return true
        if (minors.size == 1) return true
        if (minors.all { it.type == PieceType.BISHOP }) {
            val bishopSquares = position.board.mapIndexedNotNull { index, piece ->
                if (piece?.type == PieceType.BISHOP) Square(index) else null
            }
            return bishopSquares.map { (it.file + it.rank) % 2 }.distinct().size == 1
        }
        return false
    }

    fun perft(position: Position, depth: Int): Long {
        require(depth >= 0)
        if (depth == 0) return 1L
        return legalMoves(position).sumOf { perft(applyGeneratedMove(position, it), depth - 1) }
    }

    private fun pseudoLegalMoves(position: Position): List<Move> {
        val result = mutableListOf<Move>()
        for (index in 0..63) {
            val piece = position.board[index] ?: continue
            if (piece.side != position.sideToMove) continue
            val from = Square(index)
            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(position, from, piece.side, result)
                PieceType.KNIGHT -> knightSteps.forEach { (df, dr) ->
                    addStepMove(position, from, df, dr, piece.side, result)
                }
                PieceType.KING -> {
                    kingSteps.forEach { (df, dr) -> addStepMove(position, from, df, dr, piece.side, result) }
                    addCastleMoves(position, from, piece.side, result)
                }
                PieceType.BISHOP -> addSlidingMoves(position, from, piece.side, listOf(1 to 1, 1 to -1, -1 to 1, -1 to -1), result)
                PieceType.ROOK -> addSlidingMoves(position, from, piece.side, listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1), result)
                PieceType.QUEEN -> addSlidingMoves(position, from, piece.side, kingSteps, result)
            }
        }
        return result
    }

    private fun addPawnMoves(position: Position, from: Square, side: Side, out: MutableList<Move>) {
        val direction = if (side == Side.WHITE) 1 else -1
        val startRank = if (side == Side.WHITE) 1 else 6
        val promotionRank = if (side == Side.WHITE) 7 else 0
        val one = Square.of(from.file, from.rank + direction)
        if (one != null && position[one] == null) {
            addPawnDestination(from, one, promotionRank, out)
            val two = Square.of(from.file, from.rank + 2 * direction)
            if (from.rank == startRank && two != null && position[two] == null) out += Move(from, two)
        }
        for (df in listOf(-1, 1)) {
            val target = Square.of(from.file + df, from.rank + direction) ?: continue
            val occupant = position[target]
            if (occupant != null && occupant.side != side) {
                addPawnDestination(from, target, promotionRank, out)
            } else if (target == position.enPassant) {
                val capturedRank = target.rank - direction
                val capturedPawn = Square.of(target.file, capturedRank)?.let { position[it] }
                if (capturedPawn == Piece(side.opposite(), PieceType.PAWN)) {
                    out += Move(from, target, isEnPassant = true)
                }
            }
        }
    }

    private fun addPawnDestination(from: Square, to: Square, promotionRank: Int, out: MutableList<Move>) {
        if (to.rank == promotionRank) promotionTypes.forEach { out += Move(from, to, promotion = it) }
        else out += Move(from, to)
    }

    private fun addStepMove(position: Position, from: Square, df: Int, dr: Int, side: Side, out: MutableList<Move>) {
        val to = Square.of(from.file + df, from.rank + dr) ?: return
        if (position[to]?.side != side) out += Move(from, to)
    }

    private fun addSlidingMoves(
        position: Position, from: Square, side: Side, directions: List<Pair<Int, Int>>, out: MutableList<Move>
    ) {
        for ((df, dr) in directions) {
            var file = from.file + df
            var rank = from.rank + dr
            while (true) {
                val to = Square.of(file, rank) ?: break
                val occupant = position[to]
                if (occupant == null) out += Move(from, to)
                else {
                    if (occupant.side != side) out += Move(from, to)
                    break
                }
                file += df
                rank += dr
            }
        }
    }

    private fun addCastleMoves(position: Position, king: Square, side: Side, out: MutableList<Move>) {
        val homeRank = if (side == Side.WHITE) 0 else 7
        if (king != Square(homeRank * 8 + 4) || isInCheck(position, side)) return
        val enemy = side.opposite()
        val rights = position.castling
        val kingSide = if (side == Side.WHITE) rights.whiteKingSide else rights.blackKingSide
        val queenSide = if (side == Side.WHITE) rights.whiteQueenSide else rights.blackQueenSide
        val rookType = Piece(side, PieceType.ROOK)
        if (kingSide && position[Square(homeRank * 8 + 7)] == rookType &&
            position[Square(homeRank * 8 + 5)] == null && position[Square(homeRank * 8 + 6)] == null &&
            !isSquareAttacked(position, Square(homeRank * 8 + 5), enemy) &&
            !isSquareAttacked(position, Square(homeRank * 8 + 6), enemy)) {
            out += Move(king, Square(homeRank * 8 + 6), isCastle = true)
        }
        if (queenSide && position[Square(homeRank * 8)] == rookType &&
            position[Square(homeRank * 8 + 1)] == null && position[Square(homeRank * 8 + 2)] == null &&
            position[Square(homeRank * 8 + 3)] == null &&
            !isSquareAttacked(position, Square(homeRank * 8 + 3), enemy) &&
            !isSquareAttacked(position, Square(homeRank * 8 + 2), enemy)) {
            out += Move(king, Square(homeRank * 8 + 2), isCastle = true)
        }
    }

    internal fun applyGeneratedMove(position: Position, move: Move): Position {
        val board = position.board.toMutableList()
        val moving = board[move.from.index] ?: error("Tidak ada bidak pada ${move.from}")
        val captured = board[move.to.index]
        board[move.from.index] = null
        if (move.isEnPassant) {
            val capturedRank = move.to.rank + if (moving.side == Side.WHITE) -1 else 1
            board[capturedRank * 8 + move.to.file] = null
        }
        board[move.to.index] = if (move.promotion != null) Piece(moving.side, move.promotion) else moving
        if (move.isCastle) {
            val rank = move.from.rank
            if (move.to.file == 6) {
                board[rank * 8 + 5] = board[rank * 8 + 7]
                board[rank * 8 + 7] = null
            } else {
                board[rank * 8 + 3] = board[rank * 8]
                board[rank * 8] = null
            }
        }

        var rights = position.castling
        if (moving.type == PieceType.KING) {
            rights = if (moving.side == Side.WHITE)
                rights.copy(whiteKingSide = false, whiteQueenSide = false)
            else rights.copy(blackKingSide = false, blackQueenSide = false)
        }
        fun removeRookRight(square: Square) {
            rights = when (square.index) {
                0 -> rights.copy(whiteQueenSide = false)
                7 -> rights.copy(whiteKingSide = false)
                56 -> rights.copy(blackQueenSide = false)
                63 -> rights.copy(blackKingSide = false)
                else -> rights
            }
        }
        if (moving.type == PieceType.ROOK) removeRookRight(move.from)
        if (captured?.type == PieceType.ROOK) removeRookRight(move.to)

        val ep = if (moving.type == PieceType.PAWN && kotlin.math.abs(move.to.rank - move.from.rank) == 2)
            Square((move.from.rank + move.to.rank) / 2 * 8 + move.from.file) else null
        val halfmove = if (moving.type == PieceType.PAWN || captured != null || move.isEnPassant) 0 else position.halfmoveClock + 1
        val fullmove = position.fullmoveNumber + if (moving.side == Side.BLACK) 1 else 0
        return Position(board, moving.side.opposite(), rights, ep, halfmove, fullmove)
    }
}

object Fen {
    fun parse(fen: String): Position {
        val fields = fen.trim().split(Regex("\\s+"))
        require(fields.size == 6) { "FEN harus memiliki enam bagian" }
        val rows = fields[0].split('/')
        require(rows.size == 8) { "FEN harus memiliki delapan baris" }
        val board = MutableList<Piece?>(64) { null }
        rows.forEachIndexed { rowIndex, row ->
            var file = 0
            val rank = 7 - rowIndex
            row.forEach { symbol ->
                if (symbol.isDigit()) {
                    val count = symbol.digitToInt()
                    require(count in 1..8)
                    file += count
                } else {
                    val type = PieceType.values().firstOrNull { it.fen == symbol.lowercaseChar() }
                        ?: throw IllegalArgumentException("Bidak FEN tidak dikenal: $symbol")
                    require(file < 8)
                    board[rank * 8 + file] = Piece(if (symbol.isUpperCase()) Side.WHITE else Side.BLACK, type)
                    file++
                }
            }
            require(file == 8) { "Baris FEN harus berisi delapan kotak" }
        }
        val side = when (fields[1]) {
            "w" -> Side.WHITE
            "b" -> Side.BLACK
            else -> throw IllegalArgumentException("Giliran FEN tidak valid")
        }
        val castling = if (fields[2] == "-") CastlingRights(false, false, false, false) else {
            require(fields[2].all { it in "KQkq" } && fields[2].toSet().size == fields[2].length)
            CastlingRights('K' in fields[2], 'Q' in fields[2], 'k' in fields[2], 'q' in fields[2])
        }
        val ep = if (fields[3] == "-") null else Square.parse(fields[3])
        return Position(board, side, castling, ep, fields[4].toInt(), fields[5].toInt())
    }

    fun write(position: Position): String {
        val placement = (7 downTo 0).joinToString("/") { rank ->
            buildString {
                var empty = 0
                for (file in 0..7) {
                    val piece = position.board[rank * 8 + file]
                    if (piece == null) empty++ else {
                        if (empty > 0) { append(empty); empty = 0 }
                        val symbol = piece.type.fen
                        append(if (piece.side == Side.WHITE) symbol.uppercaseChar() else symbol)
                    }
                }
                if (empty > 0) append(empty)
            }
        }
        return listOf(
            placement,
            if (position.sideToMove == Side.WHITE) "w" else "b",
            position.castling.fen(),
            position.enPassant?.toString() ?: "-",
            position.halfmoveClock.toString(),
            position.fullmoveNumber.toString()
        ).joinToString(" ")
    }
}
