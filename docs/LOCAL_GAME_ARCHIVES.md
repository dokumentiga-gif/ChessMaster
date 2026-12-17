# Arsip Pertandingan Lokal

ChessMaster menyimpan maksimal 100 pertandingan yang telah selesai pada SharedPreferences perangkat.

## Data yang disimpan

- ID sesi dan waktu pertandingan.
- Hasil (1-0, 0-1, atau 1/2-1/2) dan alasan berakhir.
- Jumlah langkah bidak, level AI, serta preset jam.
- FEN posisi akhir dan seluruh notasi PGN.

## Kapan arsip dibuat

Arsip dibuat otomatis ketika permainan mencapai skakmat, pat, remis aturan 50 langkah, remis materi tidak cukup, atau salah satu jam habis. Permainan yang sengaja di-reset sebelum selesai tidak dimasukkan ke arsip. Sesi aktif tetap disimpan terpisah agar dapat dilanjutkan.

Daftar Riwayat menampilkan arsip terbaru terlebih dahulu. Pengguna dapat membuka detail, melihat FEN/PGN, dan mengekspor PGN. Arsip lama dibatasi hingga 100 entri; entri terlama akan terbuang saat batas terlampaui.

Semua data lokal di perangkat. Menghapus data aplikasi akan menghapus arsip.

## Batasan

Belum tersedia pemutaran ulang langkah di papan, sinkronisasi antarperangkat, atau penghapusan arsip per pertandingan. Arsip tidak dikirim ke server.
