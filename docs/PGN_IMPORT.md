# Impor PGN Offline — Tahap 14

Importer PGN lokal membaca tag standar (termasuk FEN), memproses notasi SAN, dan memvalidasi setiap setengah-langkah terhadap daftar langkah legal ChessEngine sebelum menghasilkan urutan UCI serta posisi akhir.

Didukung: permainan standar, FEN awal khusus, rokade, promosi, capture, skak/skakmat, komentar kurung kurawal, komentar baris titik koma, NAG, dan variasi dalam tanda kurung (variasi dilewati; jalur utama dipakai).

Importer menolak langkah ilegal atau ambigu. Hasil parsing menyediakan metadata, posisi awal, urutan UCI, posisi akhir, dan hasil pertandingan.

Integrasi Android (Tahap 15): menu Riwayat menyediakan tombol Impor PGN melalui pemilih dokumen sistem. File dibaca secara lokal dengan batas ukuran 5 MB, divalidasi di mesin catur, lalu disimpan ke arsip lokal (maksimal 100 pertandingan). Pertandingan impor dapat dibuka melalui Replay dan Analisis seperti arsip biasa. Kesalahan format ditampilkan kepada pengguna tanpa menyimpan arsip yang gagal.

Batasan: variasi tidak dimasukkan ke replay (hanya jalur utama), PGN terkompresi dan anotasi kaya tidak didukung. Unit test dan build Android tetap harus dijalankan secara lokal di Android Studio/Gradle.
