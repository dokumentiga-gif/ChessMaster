# ChessMaster — Game Design Document

- Versi dokumen: 1.0
- Status: Disetujui sebagai rancangan awal untuk dibahas dan diimplementasikan bertahap
- Platform: Android
- Mode inti: pemain melawan komputer
- Konektivitas: offline

## 1. Ringkasan produk

ChessMaster adalah aplikasi catur Android yang mengutamakan pengalaman bermain lokal, antarmuka modern, dan lawan komputer yang dapat disesuaikan. Aplikasi harus tetap berfungsi saat perangkat berada dalam mode pesawat.

### Tujuan produk

1. Memungkinkan pengguna memulai permainan dengan cepat.
2. Menyediakan aturan catur standar yang konsisten.
3. Memberikan lawan komputer untuk pemula hingga pemain berpengalaman.
4. Membantu belajar melalui petunjuk, sorotan langkah, dan undo pada mode latihan.
5. Menyimpan preferensi dan riwayat secara lokal.

### Bukan tujuan versi awal

- Multiplayer online atau matchmaking.
- Akun pengguna, sinkronisasi cloud, dan backend.
- Chat, turnamen online, atau leaderboard global.
- Analisis engine kelas kompetisi yang membutuhkan perangkat keras besar.

## 2. Target pengguna

- Pemula yang sedang belajar aturan dan pola langkah.
- Pemain kasual yang ingin bermain kapan saja tanpa internet.
- Pemain berpengalaman yang ingin latihan singkat melawan AI.
- Pengguna Android yang menginginkan aplikasi sederhana dan tidak bergantung pada server.

## 3. Pilar pengalaman

### 3.1 Cepat dimulai
Dari layar utama, pengguna dapat memulai permainan baru dengan sesedikit mungkin langkah.

### 3.2 Papan mudah dibaca
Bidak harus memiliki kontras tinggi, ukuran sentuh memadai, dan koordinat opsional. Papan menyesuaikan ukuran layar dan orientasi.

### 3.3 Permainan dapat dipercaya
Mesin aturan menjadi sumber kebenaran tunggal. UI dan AI tidak boleh menghasilkan langkah ilegal.

### 3.4 Offline secara nyata
Semua fungsi inti dan aset penting tersedia di aplikasi. Tidak ada permintaan jaringan yang diperlukan untuk memulai, menjalankan, atau menyelesaikan permainan.

## 4. Alur pengguna

1. Pengguna membuka aplikasi.
2. Layar utama menampilkan tombol **Main**, **Lanjutkan** bila ada permainan tersimpan, **Latihan**, dan **Pengaturan**.
3. Pengguna memilih warna bidak, tingkat AI, dan pengaturan waktu (opsional).
4. Papan ditampilkan dengan giliran putih sebagai langkah pertama.
5. Pengguna memilih bidak sendiri; kotak tujuan legal disorot.
6. Pengguna memilih tujuan. Mesin aturan memvalidasi langkah.
7. Komputer berpikir dan memainkan langkah legal.
8. Status seperti skak, skakmat, remis, atau promosi ditampilkan dengan jelas.
9. Setelah permainan selesai, pengguna dapat melihat hasil, mengulang, atau kembali ke menu.

## 5. Fitur dan perilaku

### 5.1 Permainan inti

- Pemain dapat memilih bermain sebagai putih atau hitam.
- Jika pemain memilih hitam, komputer memulai.
- Tap bidak lalu tap kotak tujuan; drag-and-drop dapat dipertimbangkan setelah interaksi tap stabil.
- Tap bidak lain mengganti seleksi.
- Tap kotak kosong atau tujuan ilegal tidak boleh mengubah posisi.
- Langkah terakhir ditandai pada papan.
- Giliran, status, dan hasil permainan selalu terlihat.
- Tombol kembali tidak boleh tanpa sengaja menghapus permainan aktif.

### 5.2 Aturan catur

Implementasi wajib mendukung:
- Gerak dan penangkapan semua jenis bidak.
- Validasi agar raja sendiri tidak dibiarkan dalam keadaan skak.
- Skak, skakmat, dan pat.
- Rokade sisi raja dan sisi menteri dengan seluruh syaratnya.
- En passant dengan masa berlaku yang tepat.
- Promosi pion ke menteri, benteng, gajah, atau kuda.
- Remis karena kesepakatan (opsional untuk versi awal), stalemate, pengulangan posisi tiga kali, aturan 50 langkah, dan material tidak cukup.
- Pencatatan posisi awal, giliran, hak rokade, target en passant, dan penghitung langkah untuk identitas posisi yang benar.

### 5.3 Tingkat komputer

Nama dan perilaku awal yang disarankan:

| Level | Sasaran | Perilaku |
|---|---|---|
| Pemula | Belajar santai | Kedalaman rendah, sesekali memilih langkah non-optimal yang tetap legal |
| Mudah | Pemain baru | Pencarian terbatas dan evaluasi sederhana |
| Sedang | Pemain kasual | Pencarian lebih dalam, taktik dasar |
| Sulit | Pemain rutin | Iterative deepening, alpha-beta, move ordering |
| Ahli | Tantangan | Anggaran pencarian lebih besar sesuai kemampuan perangkat |

Level tidak boleh dipasarkan dengan rating Elo tertentu sebelum diukur secara konsisten melalui pengujian pertandingan. Waktu berpikir harus dibatasi agar UI tetap responsif. Jika pencarian dihentikan karena batas waktu, AI memakai langkah legal terbaik yang telah ditemukan.

### 5.4 Bantuan belajar

- Sorot langkah legal setelah bidak dipilih.
- Tampilkan penanda skak pada raja.
- Undo/redo tersedia di mode latihan.
- Petunjuk langkah dapat meminta AI memilih satu langkah yang direkomendasikan.
- Bantuan dapat dimatikan di pengaturan.
- Pada mode kompetitif lokal, undo dapat dinonaktifkan sebagai preferensi.

### 5.5 Jam catur

Jam bersifat opsional. Preset awal dapat mencakup tanpa batas waktu, 3+2, 5+0, 10+0, dan 15+10. Format berarti menit awal + tambahan detik per langkah. Jam harus memakai waktu monotonic lokal, berhenti ketika permainan selesai, dan menangani jeda aplikasi dengan benar. Jam tidak boleh menjadi prasyarat permainan.

### 5.6 Riwayat dan ekspor

- Simpan hasil, waktu mulai/selesai, warna pemain, tingkat AI, dan daftar langkah.
- Simpan data secara lokal.
- Tampilkan daftar permainan terakhir.
- Ekspor PGN sebagai fitur lanjutan; impor PGN dapat ditambahkan setelah ekspor stabil.
- Pengguna dapat menghapus riwayat melalui konfirmasi.

### 5.7 Pengaturan

- Tema sistem/terang/gelap.
- Pilihan set bidak dan warna papan.
- Orientasi papan.
- Suara langkah dan getaran (opsional).
- Sorotan langkah legal, langkah terakhir, dan koordinat.
- Bahasa Indonesia pada rilis awal.
- Preferensi disimpan lokal dan tetap ada setelah aplikasi ditutup.

## 6. Rancangan layar

### 6.1 Beranda
- Logo dan nama ChessMaster.
- Tombol Main.
- Lanjutkan jika ada sesi yang dapat dilanjutkan.
- Latihan.
- Riwayat.
- Pengaturan.

### 6.2 Persiapan permainan
- Warna pemain: putih/hitam/acak.
- Tingkat komputer.
- Kontrol waktu: tanpa jam atau preset.
- Bantuan langkah: aktif/nonaktif.
- Tombol mulai.

### 6.3 Papan permainan
- Papan 8×8 sebagai elemen utama.
- Status giliran dan tingkat komputer.
- Jam jika diaktifkan.
- Tombol undo, petunjuk, jeda/keluar, dan menu.
- Dialog promosi yang mudah disentuh.
- Panel hasil ketika permainan selesai.

### 6.4 Hasil permainan
- Menang, kalah, atau remis.
- Alasan hasil (misalnya skakmat atau pat).
- Main lagi.
- Tinjau permainan / riwayat.
- Kembali ke beranda.

### 6.5 Pengaturan dan riwayat
Halaman terpisah, ringkas, dapat diakses dari beranda.

## 7. Arah visual dan interaksi

- Gaya: modern, bersih, tenang, fokus pada papan.
- Gunakan Material 3 untuk komponen aplikasi.
- Papan memakai palet dua warna dengan kontras yang dapat diakses.
- Hindari animasi berlebihan; animasi langkah singkat dan dapat dimatikan bila mengganggu.
- Area sentuh tombol dan kotak harus nyaman pada layar ponsel.
- Jangan mengandalkan warna saja untuk menyampaikan status; gunakan ikon/teks/semantik.
- Mendukung ukuran font sistem dan TalkBack sejauh memungkinkan.

## 8. Privasi dan monetisasi

- Tidak meminta izin internet untuk mode inti.
- Tidak meminta login atau data pribadi.
- Riwayat permainan hanya berada di perangkat.
- Tidak ada iklan atau pelacakan dalam rancangan awal.
- Jika kelak ada fitur jaringan, harus menjadi fitur terpisah, opsional, dan dijelaskan secara transparan.

## 9. Kualitas dan batasan teknis

- UI tidak boleh menjalankan pencarian AI berat di main thread.
- Langkah legal dihitung oleh domain/game engine, bukan oleh UI.
- Permainan harus dapat dipulihkan setelah proses aplikasi dihentikan secara wajar.
- Semua aturan khusus memiliki unit test.
- Perangkat dengan memori/CPU terbatas tetap dapat memainkan level rendah.
- Performa dan konsumsi baterai diuji pada perangkat nyata.

## 10. Keputusan desain yang perlu dikonfirmasi

Rancangan awal menetapkan Kotlin + Jetpack Compose dan mode pemain-vs-komputer offline. Sebelum tahap UI final, keputusan berikut dapat disepakati:
- Nama dan identitas visual final.
- Apakah jam catur masuk rilis pertama atau menyusul.
- Apakah drag-and-drop diperlukan selain tap-to-move.
- Apakah undo tersedia pada semua level atau hanya mode latihan.
- Rentang perangkat Android minimum yang akan didukung.

Perubahan keputusan dicatat di dokumen ini dan roadmap agar seluruh tahap tetap konsisten.