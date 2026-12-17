package com.dokumentiga.chessmaster.chess

data class AnalyzedGameMove(
    val plyIndex: Int,
    val moveNumber: Int,
    val side: Side,
    val playedUci: String,
    val bestUci: String,
    val centipawnLoss: Int,
    val quality: MoveQuality
)

data class GameAnalysisReport(
    val moves: List<AnalyzedGameMove>,
    val analyzedPlies: Int,
    val totalPlies: Int
) {
    val bestMoves: Int get() = moves.count { it.quality == MoveQuality.BEST || it.quality == MoveQuality.EXCELLENT }
    val inaccuracies: Int get() = moves.count { it.quality == MoveQuality.INACCURACY }
    val mistakes: Int get() = moves.count { it.quality == MoveQuality.MISTAKE }
    val blunders: Int get() = moves.count { it.quality == MoveQuality.BLUNDER }
}

/**
 * Analyzes an archived game locally. A lightweight search level is used so
 * reviewing a full match remains practical on an Android device.
 */
object GameAnalyzer {
    fun analyze(initialFen: String, movesUci: List<String>): GameAnalysisReport {
        var position = Fen.parse(initialFen)
        val analyzed = ArrayList<AnalyzedGameMove>(movesUci.size)

        movesUci.forEachIndexed { index, uci ->
            val move = ChessEngine.legalMoves(position).firstOrNull { it.toString() == uci }
                ?: throw IllegalArgumentException("Langkah arsip tidak legal pada urutan ${index + 1}: $uci")
            val side = position.sideToMove
            val moveNumber = position.fullmoveNumber
            val analysis = ChessAi.analyzeMove(position, move, AiDifficulty.EASY)
            analyzed += AnalyzedGameMove(
                plyIndex = index,
                moveNumber = moveNumber,
                side = side,
                playedUci = move.toString(),
                bestUci = analysis.bestMove.toString(),
                centipawnLoss = analysis.centipawnLoss,
                quality = analysis.quality
            )
            position = ChessEngine.play(position, move)
        }

        return GameAnalysisReport(analyzed, analyzed.size, movesUci.size)
    }
}
