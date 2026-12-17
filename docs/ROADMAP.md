# ChessMaster — Development Roadmap

Roadmap ini membagi pekerjaan menjadi tahap kecil. Satu tahap dinyatakan selesai setelah keluaran dan kriteria penerimaannya terpenuhi. Urutan dapat disesuaikan bila hasil pengujian menunjukkan kebutuhan.

## Tahap 1 — Konsep dan spesifikasi
**Status: Selesai (dokumen awal)**

Keluaran:
- README dan visi produk.
- Game Design Document.
- Rancangan arsitektur.
- Aturan inti dan kriteria penerimaan.
- Roadmap.

Syarat selesai:
- Tujuan, ruang lingkup, dan prinsip offline jelas.
- Fitur rilis awal dibedakan dari fitur lanjutan.
- Struktur teknis dan strategi pengujian terdokumentasi.

## Tahap 2 — Fondasi proyek Android
**Status: Fondasi kode tersedia; build dan verifikasi perangkat masih tertunda**

Pekerjaan:
- Buat proyek Kotlin Android dengan Jetpack Compose.
- Tentukan package name, min SDK, compile/target SDK, dan dependency stabil.
- Atur Material 3, tema terang/gelap, dan navigasi.
- Buat layar beranda, persiapan permainan, pengaturan, dan placeholder papan.
- Siapkan unit test dan UI test.
- Pastikan build debug berhasil.

Keluaran:
- Proyek Android yang dapat dibuka di Android Studio.
- APK debug dasar.
- Struktur package yang disepakati.

Kriteria selesai:
- Build berhasil dari Gradle.
- Aplikasi dapat dipasang dan dibuka.
- Navigasi dasar berfungsi.
- Mode pesawat tidak menghambat aplikasi.

## Tahap 3 — Mesin aturan catur
**Status: Implementasi awal tersedia; pengujian lokal dan penyempurnaan masih berjalan**

Pekerjaan:
- Model bidak, kotak, langkah, dan posisi.
- Gerak pseudo-legal dan langkah legal.
- Serangan terhadap raja dan validasi skak.
- Rokade, en passant, dan promosi.
- Skakmat, pat, dan kondisi remis.
- FEN dasar dan notasi langkah bila dibutuhkan.
- Unit test dan perft.

Kriteria selesai:
- Tidak ada langkah ilegal yang diterima pada test suite.
- Semua aturan khusus memiliki test.
- Hasil perft sesuai referensi tervalidasi untuk posisi pengujian.
- Make/unmake menghasilkan posisi yang konsisten.

## Tahap 4 — UI papan dan interaksi
**Status: Implementasi awal tersedia; build dan QA perangkat masih tertunda**

Pekerjaan:
- Render papan 8×8 dan bidak.
- Tap-to-select dan tap-to-move.
- Sorotan langkah legal dan langkah terakhir.
- Status giliran, skak, dan hasil.
- Dialog promosi.
- Undo/redo dan penyimpanan sesi dasar.
- Penyesuaian ukuran layar, TalkBack, dan kontras.

Kriteria selesai:
- Pengguna dapat memainkan satu permainan legal melawan lawan dummy.
- UI selalu sesuai dengan domain state.
- Interaksi tidak mengubah posisi saat langkah ilegal dipilih.
- Rotasi/rekreasi Activity tidak menghilangkan permainan yang sedang berlangsung.

## Tahap 5 — AI komputer offline
**Status: Implementasi awal tersedia; build, test, dan tuning perangkat masih tertunda**

Pekerjaan:
- Implementasi negamax/minimax dengan alpha-beta pruning.
- Iterative deepening berbasis kedalaman, move ordering, dan evaluasi material/posisi.
- Batas node pencarian sebagai pengaman awal; pengukuran batas waktu perangkat masih diperlukan.
- Lima tingkat kesulitan awal.
- Indikator komputer berpikir dan pemrosesan di dispatcher background.
- Pengujian legalitas, performa, dan kualitas relatif level.

Kriteria selesai:
- AI selalu mengembalikan langkah legal atau status tidak ada langkah.
- AI tidak membekukan UI.
- Level rendah berjalan di perangkat kelas bawah.
- Batas waktu dihormati secara konsisten.

## Tahap 6 — Fitur pendukung
**Status: Implementasi awal sesi lokal, jam catur, arsip pertandingan, dan ekspor PGN tersedia; verifikasi build dan QA masih tertunda**

Pekerjaan:
- Jam catur offline dengan preset 3, 5, 10, dan 15 menit; sisa waktu disimpan dan jam dijeda saat layar ditinggalkan atau aplikasi masuk background.
- Arsip lokal hingga 5.000 pertandingan selesai, termasuk hasil, FEN akhir, level AI, dan PGN.
- Simpan/lanjutkan permainan (satu sesi aktif terakhir, FEN + riwayat undo + level AI).
- Ekspor file PGN melalui pemilih dokumen Android dengan notasi SAN.
- Petunjuk langkah.
- Tema, suara, set bidak, orientasi, dan bahasa.
- Penghapusan riwayat.

Kriteria selesai:
- Data tetap ada setelah aplikasi ditutup dan dibuka kembali.
- Jam tidak salah menghitung ketika aplikasi masuk background.
- Pengaturan diterapkan dan tersimpan.
- Ekspor PGN dapat dibuka oleh pembaca PGN yang kompatibel.

## Tahap 6B — Replay pertandingan
**Status: Implementasi awal tersedia; build dan QA masih tertunda**

Pekerjaan:
- Simpan FEN awal dan urutan langkah UCI pada arsip baru.
- Bangun ulang posisi replay dengan validasi langkah legal.
- Tampilkan papan replay hanya-baca dengan kontrol awal, sebelumnya, berikutnya, dan akhir.
- Pertahankan kompatibilitas arsip lama yang hanya memiliki PGN dan FEN akhir.

Kriteria selesai:
- Setiap posisi replay sama dengan posisi saat pertandingan dimainkan.
- Langkah ilegal atau arsip rusak ditangani tanpa membuat aplikasi crash.
- Replay dapat digunakan tanpa internet.

## Tahap 6C — Analisis pertandingan
**Status: Implementasi awal tersedia; build, test, dan tuning perangkat masih tertunda**

Pekerjaan:
- Evaluasi langkah yang dimainkan dibanding pilihan terbaik pencarian AI.
- Klasifikasi langkah: terbaik, sangat bagus, bagus, kurang tepat, kesalahan, dan blunder.
- Analisis seluruh setengah-langkah dari arsip pertandingan baru.
- Tampilkan saran langkah dan kehilangan evaluasi dalam centipawn.
- Jalankan pencarian di background thread dan tetap offline.

Kriteria selesai:
- Urutan langkah arsip divalidasi sebelum analisis.
- Setiap langkah mendapat hasil atau analisis gagal ditangani dengan aman.
- UI tetap responsif saat analisis berjalan.
- Hasil dijelaskan sebagai estimasi dari pencarian ringan, bukan penilaian engine turnamen.

Dokumentasi: [GAME_ANALYSIS.md](GAME_ANALYSIS.md).

## Tahap 6D — Mode latihan puzzle offline
**Status: Implementasi awal tersedia; build dan pengujian masih tertunda**

Pekerjaan:
- Katalog puzzle lokal berbasis FEN dan solusi UCI.
- Papan interaktif dengan sorotan langkah legal.
- Validasi jawaban, umpan balik, petunjuk, dan penjelasan.
- Unit test untuk memastikan posisi dapat dimuat dan solusi menghasilkan skakmat.

Kriteria selesai:
- Semua puzzle dapat dimuat dari penyimpanan lokal aplikasi.
- Solusi harus merupakan langkah legal dan menghasilkan kondisi target.
- Jawaban salah tidak mengubah posisi.
- Fitur tetap berjalan tanpa izin atau koneksi internet.

Dokumentasi: [TRAINING_MODE.md](TRAINING_MODE.md).

## Tahap 6E — Pengaturan permainan
**Status: Implementasi awal tersedia; build dan QA masih tertunda**

Pekerjaan:
- Tema terang dan gelap yang dapat dipilih pengguna.
- Tiga palet warna papan: biru klasik, hijau, dan kayu.
- Orientasi papan putih di bawah atau hitam di bawah.
- Preferensi tingkat kesulitan komputer untuk permainan.
- Penyimpanan preferensi lokal menggunakan SharedPreferences.

Kriteria selesai:
- Pilihan pengaturan tersimpan setelah aplikasi ditutup.
- Tema langsung diterapkan ke seluruh layar.
- Palet dan orientasi diterapkan pada papan permainan dan latihan.
- Preferensi tidak membutuhkan jaringan.

Dokumentasi: [SETTINGS.md](SETTINGS.md).

## Tahap 6F — Penyempurnaan papan dan kontrol
**Status: Implementasi awal tersedia; build dan QA perangkat masih tertunda**

Pekerjaan:
- Sorotan kotak asal/tujuan langkah terakhir.
- Penanda merah pada raja yang sedang skak.
- Transisi warna kotak dan animasi masuk bidak saat posisi berubah.
- Efek suara langkah yang dapat diaktifkan/nonaktifkan.
- Kontrol redo yang bekerja berpasangan dengan undo giliran pemain/komputer.

Kriteria selesai:
- Sorotan selalu mengikuti langkah terakhir dari riwayat sesi.
- Raja yang sedang skak terlihat jelas.
- Suara dapat dimatikan dan preferensinya tersimpan lokal.
- Undo/redo mengembalikan posisi dan daftar langkah secara konsisten.
- Semua fitur bekerja offline.

Dokumentasi: [BOARD_POLISH.md](BOARD_POLISH.md).

## Tahap 14 — Fondasi impor PGN offline
**Status: Parser dan integrasi pemilih dokumen/arsip lokal tersedia; build dan QA masih tertunda**

Pekerjaan:
- Membaca tag PGN dan posisi awal FEN khusus.
- Mengurai SAN menjadi UCI dengan validasi terhadap langkah legal mesin catur.
- Mengabaikan komentar, NAG, dan variasi; mempertahankan jalur utama.
- Menolak langkah ilegal atau ambigu.
- Menyediakan metadata, posisi awal/akhir, hasil, dan urutan langkah untuk replay.

Kriteria selesai:
- PGN standar dan PGN dengan FEN dapat diproses.
- Rokade, promosi, capture, skak, dan skakmat tervalidasi.
- PGN rusak tidak menghasilkan posisi permainan yang tidak konsisten.
- Pemilih dokumen Android membuka file PGN secara lokal.
- File maksimal 5 MB diparse di background, divalidasi, dan disimpan ke arsip lokal.
- Arsip impor dapat dibuka melalui Replay dan Analisis.

Dokumentasi: [PGN_IMPORT.md](PGN_IMPORT.md).

## Tahap 15 — Integrasi impor PGN di Android
**Status: Implementasi tersedia; build dan QA perangkat masih tertunda**

Pekerjaan:
- Tombol Impor PGN pada layar Riwayat.
- Pemilih dokumen Android menggunakan Storage Access Framework.
- Pembacaan file lokal maksimal 5 MB dan parsing pada background dispatcher.
- Validasi seluruh langkah sebelum arsip disimpan.
- Simpan metadata, FEN awal/akhir, PGN asli, dan UCI moves ke arsip lokal.
- Pesan sukses/gagal serta akses Replay dan Analisis dari arsip impor.

Kriteria selesai:
- File PGN valid muncul di daftar riwayat dan dapat direplay.
- File rusak atau langkah ilegal tidak disimpan.
- Tidak memerlukan izin penyimpanan luas maupun koneksi internet.
- Arsip impor mengikuti batas penyimpanan maksimal 5.000 pertandingan.

Dokumentasi: [PGN_IMPORT.md](PGN_IMPORT.md).

## Tahap 7 — QA, optimasi, dan rilis
**Status: Belum dimulai**

Pekerjaan:
- Regression test penuh.
- Uji pada beberapa resolusi dan versi Android.
- Profil CPU, memori, baterai, dan waktu AI.
- Perbaikan aksesibilitas.
- Ikon, splash screen, deskripsi aplikasi, dan kebijakan privasi bila diperlukan.
- Build release, signing, dan AAB.
- Dokumentasi instalasi.

Kriteria selesai:
- Tidak ada bug blocker atau data permainan hilang pada skenario uji.
- Build release berhasil.
- Aplikasi berfungsi tanpa internet untuk seluruh fitur inti.
- Catatan rilis dan batasan diketahui.

## Cara kerja setiap tahap

1. Sepakati lingkup tahap yang sedang dikerjakan.
2. Periksa struktur dan perubahan yang sudah ada di repository.
3. Implementasikan hanya lingkup yang disepakati.
4. Jalankan atau siapkan pengujian yang relevan.
5. Tinjau hasil dan dokumentasikan keputusan.
6. Commit perubahan dengan pesan yang jelas.
7. Minta persetujuan sebelum melanjutkan tahap berikutnya bila ada keputusan produk yang berdampak.

## Prioritas rilis pertama

**Wajib:** beranda, permainan standar melawan komputer, aturan lengkap, beberapa level AI, penyimpanan sesi lokal, dan fungsi offline.

**Bisa menyusul:** jam catur, ekspor PGN, tema bidak tambahan, petunjuk lanjutan, impor PGN, dan analisis pascapermainan.

Dokumentasi implementasi mesin aturan: [CHESS_ENGINE.md](CHESS_ENGINE.md).


Dokumentasi papan interaktif: [INTERACTIVE_BOARD.md](INTERACTIVE_BOARD.md).
Dokumentasi AI offline: [OFFLINE_AI.md](OFFLINE_AI.md).
Dokumentasi penyimpanan sesi: [LOCAL_SESSION_STORAGE.md](LOCAL_SESSION_STORAGE.md).
Dokumentasi jam catur: [OFFLINE_CHESS_CLOCK.md](OFFLINE_CHESS_CLOCK.md).
Dokumentasi arsip lokal: [LOCAL_GAME_ARCHIVES.md](LOCAL_GAME_ARCHIVES.md).
Dokumentasi ekspor PGN: [PGN_EXPORT.md](PGN_EXPORT.md).
Dokumentasi replay pertandingan: [GAME_REPLAY.md](GAME_REPLAY.md).
Dokumentasi analisis pertandingan: [GAME_ANALYSIS.md](GAME_ANALYSIS.md).

Dokumentasi mode latihan offline: [TRAINING_MODE.md](TRAINING_MODE.md).

Dokumentasi pengaturan permainan: [SETTINGS.md](SETTINGS.md).

Dokumentasi penyempurnaan papan: [BOARD_POLISH.md](BOARD_POLISH.md).
Dokumentasi impor PGN: [PGN_IMPORT.md](PGN_IMPORT.md).


## Tahap 16 — Database arsip Room

- [x] Tambahkan Room database dan DAO untuk arsip pertandingan.
- [x] Simpan PGN, FEN awal/akhir, hasil, metadata, dan urutan langkah UCI secara terstruktur.
- [x] Migrasikan arsip JSON lama satu kali dalam transaksi Room; pertahankan JSON lama sebagai cadangan.
- [x] Pindahkan operasi baca/tulis arsip pertandingan dan impor PGN ke repository Room.
- [x] Tingkatkan kapasitas arsip menjadi 5.000 pertandingan terbaru.
- [ ] Jalankan Gradle Sync, KSP code generation, unit/instrumentation tests, dan uji migrasi pada perangkat Android.

Detail implementasi: [ROOM_ARCHIVE.md](ROOM_ARCHIVE.md).


## Tahap 17 — Pengelolaan arsip pertandingan

- [x] Pencarian arsip berdasarkan hasil, level, alasan akhir, dan notasi PGN.
- [x] Filter Semua, Komputer, dan Impor PGN.
- [x] Hapus satu pertandingan dengan dialog konfirmasi.
- [x] Hapus seluruh arsip dengan dialog konfirmasi.
- [x] Bagikan PGN melalui Android Sharesheet.
- [x] Pertahankan ekspor PGN melalui pemilih dokumen.
- [ ] Jalankan Gradle Sync, tes, dan QA pada perangkat; verifikasi pencarian, filter, berbagi, dan penghapusan.

Dokumentasi: [ARCHIVE_MANAGEMENT.md](ARCHIVE_MANAGEMENT.md).


## Tahap 18 — Peningkatan pencarian AI offline

**Status: Implementasi awal tersedia; pengujian, profiling, dan tuning perangkat masih tertunda**

Pekerjaan:
- [x] Tambahkan Transposition Table dengan batas kapasitas dan penyimpanan bound pencarian.
- [x] Prioritaskan langkah terbaik dari tabel transposisi.
- [x] Tambahkan Quiescence Search untuk capture, en passant, promosi, dan seluruh evasi saat skak.
- [x] Tingkatkan move ordering menggunakan prioritas TT, MVV-LVA sederhana, dan promosi.
- [x] Tambahkan telemetri node, kedalaman selesai, hit transposisi, dan node quiescence.
- [x] Tambahkan unit test untuk legalitas langkah dan jalur quiescence.
- [ ] Jalankan seluruh unit test, Gradle Sync, dan build debug.
- [ ] Profilkan waktu berpikir, node, CPU, dan memori pada beberapa kelas perangkat Android.
- [ ] Kalibrasi node limit dan kedalaman untuk tiap level berdasarkan hasil pengukuran.
- [ ] Tambahkan batas waktu pencarian yang aman untuk perangkat lambat.

Batasan Tahap 18: tabel menggunakan kunci FEN (belum Zobrist), evaluasi masih sederhana, dan belum ada opening book atau tablebase.

Dokumentasi: [AI_SEARCH_IMPROVEMENTS.md](AI_SEARCH_IMPROVEMENTS.md).


## Tahap 19 — Kontrol waktu dan heuristik AI

**Status: Implementasi awal tersedia; benchmark dan QA perangkat masih tertunda**

Pekerjaan:
- [x] Tambahkan anggaran waktu berpikir per level: 250, 500, 900, 1.500, dan 2.500 ms.
- [x] Periksa deadline secara berkala dan tetap pertahankan hasil iterasi terakhir yang selesai.
- [x] Laporkan durasi pencarian dan status timeout melalui AiResult.
- [x] Tambahkan Killer Moves untuk langkah tenang yang memicu cutoff.
- [x] Tambahkan History Heuristic untuk meningkatkan urutan langkah tenang.
- [x] Pertahankan batas node sebagai pengaman tambahan.
- [x] Tambahkan unit test untuk konfigurasi anggaran waktu dan telemetri.
- [ ] Jalankan JUnit, Gradle Sync, dan build debug.
- [ ] Benchmark tiap level pada perangkat Android kelas bawah, menengah, dan atas.
- [ ] Kalibrasi anggaran waktu berdasarkan hasil benchmark dan pastikan UI tetap responsif.

Batasan: pemeriksaan waktu dilakukan setiap 128 node sehingga durasi nyata dapat sedikit melewati anggaran; hasil bergantung pada performa perangkat.

Dokumentasi: [AI_SEARCH_IMPROVEMENTS.md](AI_SEARCH_IMPROVEMENTS.md).
