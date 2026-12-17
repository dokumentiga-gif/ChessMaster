# Impor PGN Offline — Tahap 14

Importer PGN lokal membaca tag standar (termasuk FEN), memproses notasi SAN, dan memvalidasi setiap setengah-langkah terhadap daftar langkah legal ChessEngine sebelum menghasilkan urutan UCI serta posisi akhir.

Didukung: permainan standar, FEN awal khusus, rokade, promosi, capture, skak/skakmat, komentar kurung kurawal, komentar baris titik koma, NAG, dan variasi dalam tanda kurung (variasi dilewati; jalur utama dipakai).

Importer menolak langkah ilegal atau ambigu. Hasil parsing menyediakan metadata, posisi awal, urutan UCI, posisi akhir, dan hasil pertandingan.

Batasan: belum ada pemilih dokumen Android atau penyimpanan langsung ke arsip; fitur ini adalah fondasi parsing dan validasi. PGN terkompresi dan anotasi kaya tidak didukung. Unit test tersedia tetapi harus dijalankan secara lokal di Android Studio/Gradle.
