# ChessMaster

**ChessMaster** adalah game catur Android modern, ringan, dan sepenuhnya offline. Pemain dapat berlatih atau bermain melawan komputer tanpa akun, server, maupun koneksi internet.

> Status proyek: **Tahap 1 — Perencanaan dan desain**. Dokumen fondasi sudah disusun; implementasi aplikasi belum dimulai.

## Visi

Menghadirkan pengalaman bermain catur yang nyaman di ponsel Android: papan yang jelas, kontrol sentuh yang intuitif, aturan catur yang benar, lawan komputer dengan beberapa tingkat kesulitan, dan penyimpanan lokal.

## Prinsip utama

- **Offline-first:** permainan inti, AI, pengaturan, dan riwayat tersimpan di perangkat.
- **Android-native:** Kotlin, Jetpack Compose, dan Material 3.
- **Aturan akurat:** langkah legal, rokade, en passant, promosi, skak, skakmat, dan hasil remis.
- **Bertahap:** setiap tahap mempunyai keluaran dan kriteria selesai.
- **Privasi:** tidak perlu akun dan tidak mengirim data permainan ke server.

## Fitur yang direncanakan

- Bermain melawan komputer dengan tingkat kesulitan bertahap.
- Pilihan warna bidak dan orientasi papan.
- Pilihan promosi pion.
- Jam catur opsional.
- Undo dan redo untuk mode latihan.
- Petunjuk langkah dan sorotan langkah legal.
- Riwayat permainan lokal dan notasi PGN.
- Tema terang/gelap dan ukuran papan yang nyaman.
- Bahasa Indonesia sebagai bahasa awal; struktur siap untuk bahasa lain.

## Teknologi rencana

| Area | Pilihan |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arsitektur | MVVM / state-driven UI |
| AI | Minimax, alpha-beta pruning, iterative deepening |
| Penyimpanan | DataStore untuk preferensi; Room untuk riwayat bila diperlukan |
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

## Batasan versi awal

Versi pertama berfokus pada permainan **pemain vs komputer secara offline**. Multiplayer online, akun, chat, turnamen daring, iklan, dan backend tidak termasuk ruang lingkup awal.

## Cara berkontribusi

Perubahan implementasi harus mengikuti dokumen desain. Setiap tahap sebaiknya selesai dan diuji sebelum masuk ke tahap berikutnya. Perubahan spesifikasi dicatat di dokumen terkait.

---
Dibuat sebagai fondasi pengembangan ChessMaster.