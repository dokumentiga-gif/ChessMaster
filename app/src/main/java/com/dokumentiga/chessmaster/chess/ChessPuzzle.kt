package com.dokumentiga.chessmaster.chess

data class ChessPuzzle(
    val id: String,
    val title: String,
    val category: String,
    val instruction: String,
    val fen: String,
    val solutionUci: String,
    val hint: String,
    val explanation: String
)

object ChessPuzzleCatalog {
    val puzzles = listOf(
        ChessPuzzle(
            id = "mate-one-001",
            title = "Serangan diagonal",
            category = "Skakmat dalam satu langkah",
            instruction = "Putih melangkah. Temukan langkah yang langsung mengakhiri permainan.",
            fen = "7k/7p/5KQ1/8/8/8/8/8 w - - 0 1",
            solutionUci = "g6g7",
            hint = "Pindahkan ratu ke petak yang bersebelahan diagonal dengan raja hitam.",
            explanation = "Ratu di g7 memberi skak pada raja h8. Raja putih f6 melindungi ratu, sementara petak pelarian raja hitam tertutup."
        ),
        ChessPuzzle(
            id = "mate-one-002",
            title = "Ratu di sisi kiri",
            category = "Skakmat dalam satu langkah",
            instruction = "Putih melangkah. Gunakan kerja sama raja dan ratu untuk skakmat.",
            fen = "k7/p7/1QK5/8/8/8/8/8 w - - 0 1",
            solutionUci = "b6b7",
            hint = "Cari petak tepat di depan raja hitam yang dijaga raja putih.",
            explanation = "Ratu ke b7 memberi skakmat pada raja a8. Raja putih c6 melindungi ratu dan ratu menguasai petak pelarian."
        ),
        ChessPuzzle(
            id = "mate-one-003",
            title = "Serangan dari bawah",
            category = "Skakmat dalam satu langkah",
            instruction = "Putih melangkah. Temukan skakmat dengan satu gerakan ratu.",
            fen = "8/8/8/8/8/5KQ1/7p/7k w - - 0 1",
            solutionUci = "g3g2",
            hint = "Ratu dapat memberikan skak diagonal sambil dilindungi raja putih.",
            explanation = "Ratu ke g2 memberi skakmat pada raja h1. Raja putih f3 melindungi ratu dan menutup jalan keluar raja hitam."
        )
    )
}
