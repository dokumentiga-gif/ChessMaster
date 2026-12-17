# Analisis Pertandingan Offline

ChessMaster dapat mengevaluasi setiap setengah-langkah dari arsip pertandingan menggunakan mesin AI lokal.

## Penilaian
- **Terbaik:** langkah sama dengan pilihan terbaik pencarian.
- **Sangat bagus / Bagus:** kehilangan evaluasi sangat kecil.
- **Kurang tepat / Kesalahan / Blunder:** kehilangan evaluasi meningkat dibanding langkah terbaik yang ditemukan.

Nilai kehilangan evaluasi dihitung dalam centipawn (100 centipawn kira-kira setara satu pion). Label merupakan estimasi mesin, bukan penilaian mutlak kualitas manusia.

## Cara kerja
- Memuat FEN awal dan urutan UCI dari arsip.
- Memvalidasi setiap langkah menggunakan mesin aturan catur.
- Membandingkan langkah yang dimainkan dengan pilihan AI pada kedalaman ringan.
- Menampilkan langkah, rekomendasi AI, dan label kualitas pada layar analisis.
- Semua proses dilakukan di perangkat. Tidak ada unggahan posisi atau data pertandingan.

## Batasan
Analisis memakai pencarian ringan untuk menjaga waktu dan baterai Android. Hasil dapat berbeda dari mesin catur khusus yang menggunakan pencarian lebih dalam, quiescence, transposition table, dan opening book. Skor evaluasi saat pencarian mencapai batas node menggunakan evaluasi posisi statis sebagai fallback.

Arsip lama tanpa FEN awal dan daftar UCI tidak dapat dianalisis; arsip tersebut tetap dapat dilihat dan PGN-nya diekspor.
