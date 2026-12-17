# ChessMaster — Mesin Aturan Catur

Tahap 3 menyediakan mesin aturan catur murni Kotlin pada package
`com.dokumentiga.chessmaster.chess`. Kode ini tidak menggunakan jaringan atau layanan server.

## API utama

- `Position.initial()`: posisi awal standar.
- `ChessEngine.legalMoves(position)`: semua langkah legal untuk giliran aktif.
- `ChessEngine.legalMovesFrom(position, square)`: langkah legal dari satu kotak.
- `ChessEngine.play(position, move)`: validasi dan terapkan satu langkah; melempar
  `IllegalArgumentException` jika langkah tidak legal.
- `ChessEngine.status(position)`: status berjalan, skak, skakmat, pat, remis 50 langkah,
  atau remis materi tidak cukup.
- `ChessEngine.perft(position, depth)`: penghitung node untuk pengujian generator langkah.
- `Fen.parse(fen)` dan `Fen.write(position)`: impor/ekspor posisi FEN.

## Aturan yang dicakup

Gerak semua bidak, langkah yang membuat raja sendiri terserang, rokade kedua sisi,
en passant, promosi ke ratu/benteng/gajah/kuda, skak, skakmat, pat, aturan 50 langkah,
dan materi tidak cukup (raja saja, satu bidak minor, atau semua gajah pada warna petak sama).

## Batasan tahap ini

- Belum ada pencatatan riwayat posisi untuk klaim remis tiga kali pengulangan.
- Belum ada aturan remis berdasarkan kesepakatan atau aturan 75 langkah otomatis.
- Belum ada notasi SAN/PGN dan belum terhubung ke UI.
- `perft` disediakan untuk pengujian; jalankan unit test di Android Studio sebelum
  menganggap implementasi terverifikasi. Belum ada hasil build lokal yang diklaim.

## Verifikasi

Unit test mencakup posisi awal (perft depth 1–3), langkah ilegal saat raja terancam,
en passant, promosi, rokade, skakmat, pat, dan round-trip FEN.
