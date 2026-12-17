# ChessMaster

**ChessMaster** adalah game catur Android modern, ringan, dan sepenuhnya offline. Pemain dapat berlatih atau bermain melawan komputer tanpa akun, server, maupun koneksi internet.

> Status proyek: **Implementasi fitur hingga Tahap 19 tersedia.** Gradle configuration, 23 unit test, dan debug APK berhasil diverifikasi melalui GitHub Actions; QA emulator/perangkat dan persiapan rilis masih tertunda. Lihat [panduan build](docs/ANDROID_SETUP.md) dan [serah-terima compile](docs/COPILOT_HANDOFF.md).

## Visi

Menghadirkan pengalaman bermain catur yang nyaman di ponsel Android: papan yang jelas, kontrol sentuh yang intuitif, aturan catur yang benar, lawan komputer dengan beberapa tingkat kesulitan, pencarian AI dengan Transposition Table, Quiescence Search, batas waktu berpikir, Killer Moves, dan History Heuristic, serta penyimpanan lokal.

## Prinsip utama

- **Offline-first:** permainan inti, AI, pengaturan, dan riwayat tersimpan di perangkat.
- **Android-native:** Kotlin, Jetpack Compose, dan Material 3.
- **Aturan akurat:** langkah legal, rokade, en passant, promosi, skak, skakmat, dan hasil remis.
- **Bertahap:** setiap tahap mempunyai keluaran dan kriteria selesai.
- **Privasi:** tidak perlu akun dan tidak mengirim data permainan ke server.

## Fitur yang tersedia dalam implementasi awal

- Mode latihan offline dengan tiga puzzle skakmat satu langkah, petunjuk, pemeriksaan jawaban, dan penjelasan.
- Bermain melawan komputer, jam catur, arsip lokal, replay, analisis, ekspor PGN, serta pengaturan tema, warna papan, orientasi, level AI, sorotan langkah terakhir/skak, animasi bidak, suara langkah, undo/redo, dan fondasi parsing impor PGN offline (implementasi awal; verifikasi build masih diperlukan).

## Fitur yang direncanakan

- Bermain melawan komputer dengan tingkat kesulitan bertahap.
- Pilihan palet warna papan dan orientasi papan (implementasi awal tersedia).
- Pilihan promosi pion.
- Jam catur opsional.
- Undo dan redo permainan, animasi bidak, sorotan langkah terakhir, dan suara langkah (implementasi awal tersedia).
- Petunjuk langkah dan sorotan langkah legal.
- Arsip hingga 5.000 pertandingan lokal, replay langkah demi langkah, analisis kualitas langkah, dan ekspor dan berbagi notasi PGN, pencarian/filter, serta penghapusan arsip.
- Tema terang/gelap (implementasi awal tersedia) dan ukuran papan yang nyaman.
- Bahasa Indonesia sebagai bahasa awal; struktur siap untuk bahasa lain.

## Teknologi yang digunakan

| Area | Pilihan |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arsitektur | MVVM / state-driven UI |
| AI | Minimax, alpha-beta pruning, iterative deepening |
| Penyimpanan | SharedPreferences untuk sesi/pengaturan; Room untuk arsip pertandingan |
| Pengujian | JUnit, instrumented tests, Compose UI tests |
| Jaringan | Tidak diperlukan untuk permainan inti |

## Roadmap

1. **Tahap 1 — Konsep dan spesifikasi:** visi, fitur, aturan, arsitektur, dan kriteria penerimaan.
2. **Tahap 2 — Fondasi aplikasi:** proyek Android, navigasi, tema, dan layar utama.
3. **Tahap 3 — Mesin aturan catur:** posisi, langkah legal, status permainan, dan pengujian.
4. **Tahap 4 — Papan dan interaksi:** sentuh, pemilihan bidak, langkah legal, promosi, dan undo.
5. **Tahap 5 — AI komputer:** pencarian langkah dan tingkat kesulitan.
6. **Tahap 6 — Fitur pendukung:** jam, riwayat, PGN, pengaturan, dan aksesibilitas.
7. **Tahap 7 — QA dan rilis:** pengujian perangkat, optimasi, ikon, signing, dan APK/AAB.

## Dokumen

- [Konsep dan desain game](docs/GAME_DESIGN.md)
- [Arsitektur teknis](docs/TECHNICAL_ARCHITECTURE.md)
- [Roadmap bertahap](docs/ROADMAP.md)
- [Aturan dan kriteria penerimaan](docs/ACCEPTANCE_CRITERIA.md)
- [Panduan membuka proyek Android](docs/ANDROID_SETUP.md)
- [Arsip pertandingan lokal](docs/LOCAL_GAME_ARCHIVES.md)
- [Ekspor PGN](docs/PGN_EXPORT.md)
- [Replay pertandingan](docs/GAME_REPLAY.md)
- [Analisis pertandingan](docs/GAME_ANALYSIS.md)
- [Mode latihan offline](docs/TRAINING_MODE.md)
- [Pengaturan permainan](docs/SETTINGS.md)
- [Penyempurnaan papan dan kontrol](docs/BOARD_POLISH.md)
- [Impor PGN offline](docs/PGN_IMPORT.md)
- [Peningkatan pencarian AI](docs/AI_SEARCH_IMPROVEMENTS.md)
- [Serah-terima compile ke GitHub Copilot](docs/COPILOT_HANDOFF.md)

## Batasan versi awal

Versi pertama berfokus pada permainan **pemain vs komputer secara offline**. Multiplayer online, akun, chat, turnamen daring, iklan, dan backend tidak termasuk ruang lingkup awal.

## Cara berkontribusi

Perubahan implementasi harus mengikuti dokumen desain. Setiap tahap sebaiknya selesai dan diuji sebelum masuk ke tahap berikutnya. Perubahan spesifikasi dicatat di dokumen terkait.

---
Dibuat sebagai fondasi pengembangan ChessMaster.

## Penyimpanan arsip (Room)

Arsip pertandingan kini menggunakan database Room lokal dengan kapasitas hingga 5.000 pertandingan terbaru. Saat aplikasi pertama kali membuka atau menyimpan arsip setelah pembaruan, data JSON lama di SharedPreferences diimpor satu kali ke Room. Salinan JSON lama dipertahankan sebagai cadangan. Sesi aktif dan preferensi tetap tersimpan di SharedPreferences. Lihat [panduan database Room](docs/ROOM_ARCHIVE.md).


## Pengelolaan arsip

Riwayat pertandingan disimpan menggunakan Room hingga 5.000 pertandingan terbaru. Pengguna dapat mencari dan memfilter arsip, menghapus satu atau semua pertandingan, serta mengekspor atau membagikan PGN. Lihat [panduan pengelolaan arsip](docs/ARCHIVE_MANAGEMENT.md).
