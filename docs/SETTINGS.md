# Pengaturan Permainan

Preferensi disimpan lokal menggunakan SharedPreferences dengan nama `chessmaster_settings`. Tidak ada sinkronisasi jaringan.

## Pilihan yang tersedia

- **Tema:** terang atau gelap.
- **Warna papan:** biru klasik, hijau, atau kayu.
- **Orientasi:** putih di bawah atau hitam di bawah.
- **Level komputer:** Pemula, Mudah, Menengah, Sulit, atau Ahli.

## Penerapan

Tema diterapkan pada antarmuka melalui `ChessMasterTheme`. Palet dan orientasi digunakan pada papan permainan dan papan latihan. Tingkat kesulitan menjadi preferensi awal pada layar permainan; sesi yang dipulihkan tetap dapat mempertahankan tingkat yang tersimpan bersama sesi tersebut.

## Batasan

- Tidak ada pilihan suara atau bahasa pada tahap ini.
- Preferensi level AI untuk permainan baru dan level yang disimpan pada sesi aktif memiliki tujuan berbeda.
- Perlu verifikasi build dan pengujian UI di perangkat Android sebelum rilis.
