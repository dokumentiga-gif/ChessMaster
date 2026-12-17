# Mode Latihan Offline

Mode latihan menyediakan puzzle taktik yang disimpan langsung di aplikasi. Fitur ini tidak membutuhkan akun, server, atau koneksi internet.

## Fitur awal

- Katalog puzzle lokal dengan posisi FEN.
- Papan interaktif dengan sorotan langkah legal.
- Pemeriksaan langkah terhadap solusi puzzle.
- Umpan balik untuk langkah yang belum tepat.
- Tombol petunjuk dan penjelasan setelah solusi ditemukan.
- Navigasi ke puzzle berikutnya atau melewati puzzle.

## Katalog saat ini

Versi awal berisi tiga puzzle skakmat satu langkah. Setiap solusi ditulis dalam format UCI dan divalidasi oleh unit test: langkah harus legal dan menghasilkan status skakmat.

## Batasan

- Puzzle awal berfokus pada skakmat satu langkah; fork, pin, dan kombinasi beberapa langkah belum termasuk.
- Petunjuk dan penjelasan bersifat statis.
- Kemajuan puzzle belum disimpan lintas sesi.
- Belum ada editor atau pengunduh puzzle.
- Pengujian unit telah disiapkan, tetapi perlu dijalankan melalui Gradle/Android Studio sebelum rilis.
