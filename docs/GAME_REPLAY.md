# Replay Pertandingan

Fitur replay memungkinkan pemain meninjau pertandingan yang telah selesai, satu setengah-langkah pada satu waktu.

## Cara kerja
- Setiap arsip baru menyimpan FEN awal dan daftar langkah UCI selain PGN dan FEN akhir.
- `GameReplay` membangun ulang posisi dari FEN awal dengan memvalidasi setiap langkah melalui mesin aturan.
- Layar replay menampilkan papan hanya-baca dan kontrol Awal, Sebelumnya, Berikutnya, dan Akhir.
- Replay tidak menjalankan AI, jam, atau koneksi jaringan.

## Kompatibilitas arsip lama
Arsip yang dibuat sebelum fitur replay tidak memiliki FEN awal dan daftar UCI. Arsip tersebut tetap dapat dibuka untuk melihat detail dan mengekspor PGN, tetapi tombol Replay dinonaktifkan.

## Pengujian
Unit test memeriksa urutan posisi hasil replay dan penolakan langkah yang tidak legal. Build Android dan test suite tetap perlu dijalankan di Android Studio.
