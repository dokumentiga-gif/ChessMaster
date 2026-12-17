# Penyimpanan Sesi Lokal

ChessMaster menyimpan sesi pertandingan aktif menggunakan Android SharedPreferences pada perangkat.

## Data yang disimpan

- Posisi papan saat ini dalam format FEN.
- Riwayat posisi sebelumnya dalam format FEN, sehingga tombol urungkan tetap dapat digunakan setelah aplikasi dibuka kembali.
- Tingkat kesulitan AI yang dipilih.

## Perilaku

- Pemulihan dilakukan saat layar permainan dibuka.
- Setelah pemulihan, jika giliran Hitam, komputer akan melanjutkan langkahnya secara otomatis.
- Perubahan posisi, riwayat undo, dan tingkat kesulitan disimpan otomatis.
- Tombol Permainan baru mengosongkan riwayat undo dan mengganti sesi aktif dengan posisi awal.
- Data berada di penyimpanan privat aplikasi dan tidak membutuhkan izin internet.

## Batasan

Implementasi ini menyimpan satu sesi aktif terakhir, bukan arsip banyak pertandingan. Penghapusan data aplikasi akan menghapus sesi. Penyimpanan ini belum menyediakan daftar pertandingan, ekspor PGN, atau sinkronisasi antarperangkat.
