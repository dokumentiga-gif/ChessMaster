# AI Komputer Offline

ChessMaster menggunakan mesin pencarian Kotlin lokal; tidak ada API, server, akun, atau koneksi internet untuk memilih langkah.

## Cara kerja

- Negamax (bentuk minimax untuk permainan zero-sum) dengan alpha-beta pruning.
- Iterative deepening berdasarkan kedalaman maksimum tiap level.
- Urutan langkah mengutamakan tangkapan dan promosi.
- Evaluasi awal menggabungkan nilai material dan bonus posisi sederhana.
- Pencarian berjalan di dispatcher background agar interaksi UI tidak dikerjakan di thread utama.
- AI hanya memilih dari daftar langkah legal yang disediakan ChessEngine.

## Tingkat kesulitan

| Level | Kedalaman maksimum | Batas node |
|---|---:|---:|
| Pemula | 1 | 2.000 |
| Mudah | 2 | 8.000 |
| Menengah | 3 | 30.000 |
| Sulit | 3 | 90.000 |
| Ahli | 4 | 180.000 |

Batas node merupakan pengaman deterministik awal, bukan jaminan durasi yang sama pada semua perangkat. Kedalaman dan batas perlu dituning melalui profiling di perangkat Android nyata.

## Batasan saat ini

- Evaluasi posisi masih sederhana; belum memakai opening book, transposition table, quiescence search, atau tablebase.
- Batas pencarian berbasis node, belum deadline waktu keras.
- Kekuatan relatif level belum divalidasi melalui rangkaian pertandingan.
- Build Android dan unit test belum dijalankan dalam lingkungan lokal pada saat dokumentasi ini dibuat.
