# Penyempurnaan Papan dan Kontrol

## Fitur

- **Sorotan langkah terakhir:** petak asal dan tujuan langkah terakhir diberi warna berbeda.
- **Penanda skak:** raja pihak yang sedang mendapat skak diberi latar merah.
- **Animasi:** warna sorotan berubah dengan transisi singkat dan bidak yang muncul menggunakan transisi fade/scale.
- **Suara:** langkah manusia dan komputer menghasilkan bunyi singkat. Pengguna dapat mematikan atau menyalakannya dari Pengaturan.
- **Undo/redo:** undo mengembalikan satu giliran lengkap (langkah pemain dan balasan komputer) bila keduanya tersedia. Redo memutar kembali langkah yang dibatalkan dan memvalidasi tiap langkah terhadap mesin aturan.

## Penyimpanan

Preferensi suara disimpan pada SharedPreferences `chessmaster_settings`. Riwayat posisi dan langkah tetap menggunakan penyimpanan sesi yang sudah ada. Tumpukan redo berlaku selama sesi layar permainan aktif dan tidak dipulihkan setelah proses aplikasi dimatikan.

## Batasan dan QA

- Animasi awal berupa transisi visual pada kotak/bidak tujuan, belum animasi lintasan bidak dari kotak asal ke tujuan.
- Undo/redo belum mendukung pemulihan jam catur yang persis ke waktu sebelum langkah.
- Perlu uji manual untuk promosi, rokade, en passant, undo/redo, suara, dan skak.
- Build Gradle dan uji perangkat belum dijalankan.
