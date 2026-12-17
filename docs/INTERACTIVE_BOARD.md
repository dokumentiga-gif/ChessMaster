# ChessMaster — Papan Catur Interaktif

Layar permainan Jetpack Compose kini menggunakan `ChessEngine` sebagai sumber aturan.

## Interaksi
- Ketuk bidak pada giliran aktif untuk memilihnya.
- Kotak tujuan legal ditandai pada papan.
- Ketuk kotak tujuan untuk menjalankan langkah melalui `ChessEngine.play`.
- Jika pion mencapai baris terakhir, dialog pilihan promosi muncul.
- Label giliran dan status menampilkan giliran aktif, skak, skakmat, atau pat.
- Tombol Urungkan mengembalikan posisi sebelum langkah terakhir.
- Tombol Permainan baru mengatur ulang posisi awal.

## Batasan yang masih tersisa
- Belum ada lawan komputer; kedua sisi saat ini dimainkan secara lokal pada perangkat.
- Riwayat undo hanya disimpan selama layar permainan masih hidup.
- Belum ada penyimpanan sesi setelah aplikasi ditutup atau rotasi perangkat.
- Belum ada animasi perpindahan bidak atau indikator langkah terakhir.
- Belum dilakukan build Gradle atau pengujian pada perangkat fisik/emulator.

Seluruh aturan langkah tetap divalidasi oleh mesin catur Kotlin dan bekerja offline.
