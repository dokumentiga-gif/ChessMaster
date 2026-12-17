# ChessMaster — Rules & Acceptance Criteria

Dokumen ini menjadi daftar pemeriksaan untuk memastikan fitur berjalan benar, bukan sekadar terlihat benar.

## 1. Aturan gerak bidak

- **Raja:** satu kotak ke segala arah; tidak boleh berpindah ke kotak yang diserang.
- **Menteri:** garis lurus atau diagonal sejauh jalur kosong.
- **Benteng:** horizontal atau vertikal sejauh jalur kosong.
- **Gajah:** diagonal sejauh jalur kosong.
- **Kuda:** pola L dan dapat melompati bidak.
- **Pion:** maju satu kotak; dari posisi awal boleh maju dua kotak jika kedua kotak kosong; menangkap satu kotak diagonal ke depan.
- Pion tidak boleh bergerak mundur.
- Bidak tidak boleh menangkap bidak dengan warna sama.
- Tidak ada langkah yang boleh membuat raja sendiri tetap atau menjadi skak.

## 2. Aturan khusus

### Rokade
- Raja dan benteng terkait belum pernah bergerak.
- Tidak ada bidak di antara raja dan benteng.
- Raja tidak sedang skak.
- Kotak yang dilalui raja dan kotak tujuan tidak diserang.
- Hak rokade hilang sesuai aturan ketika raja/benteng bergerak atau benteng terkait tertangkap.

### En passant
- Hanya tersedia tepat setelah pion lawan maju dua kotak dari posisi awal.
- Hanya dapat dilakukan oleh pion yang berhak pada langkah berikutnya.
- Pion lawan yang dilewati dihapus dari papan.
- Langkah tetap ilegal jika membuka serangan ke raja sendiri.

### Promosi
- Pion yang mencapai rank terakhir harus dipromosikan.
- Pilihan: menteri, benteng, gajah, atau kuda.
- Promosi dapat menghasilkan skak atau skakmat.
- UI tidak boleh menganggap promosi selalu menjadi menteri tanpa memberi pilihan.

## 3. Kondisi akhir permainan

- **Skak:** raja sedang diserang; pemain harus merespons.
- **Skakmat:** raja skak dan tidak ada langkah legal; pemain tersebut kalah.
- **Pat:** tidak skak tetapi tidak ada langkah legal; hasil remis.
- **Remis:** deteksi kondisi material tidak cukup dan pengulangan posisi sesuai aturan.
- Klaim remis 50 langkah dan remis otomatis 75 langkah harus mengikuti aturan catur standar yang dipilih. Pengulangan tiga kali dapat memerlukan klaim pemain; lima kali adalah kondisi otomatis menurut aturan FIDE. Kebijakan implementasi harus konsisten dan dijelaskan pada UI.
- Kesepakatan remis dapat ditambahkan sebagai fitur setelah alur dasar stabil.

## 4. Acceptance test alur permainan

### Mulai permainan
- Aplikasi dapat dibuka tanpa koneksi internet.
- Permainan baru dimulai dengan posisi awal standar.
- Putih mendapat giliran pertama.
- Jika pengguna memilih hitam, komputer memulai.
- Warna bidak dan level AI yang dipilih sesuai pengaturan.

### Memilih dan memindah bidak
- Tap bidak milik pemain menyorot seleksi.
- Kotak tujuan yang legal dapat dikenali.
- Tap tujuan legal mengubah posisi dan giliran.
- Tap tujuan ilegal tidak mengubah posisi atau giliran.
- Tap bidak sendiri lain mengganti seleksi.
- Bidak lawan hanya dapat ditangkap sesuai aturan.

### Giliran komputer
- Komputer hanya memainkan langkah legal.
- UI tetap responsif selama komputer berpikir.
- Pengguna tidak dapat melakukan langkah saat giliran komputer.
- Pencarian dapat dibatalkan ketika permainan direset atau ditinggalkan.
- Jika batas waktu tercapai, AI memakai langkah terbaik yang sudah ditemukan.

### Akhir permainan
- Skak dan skakmat ditampilkan dengan benar.
- Pat tidak dinyatakan sebagai skakmat.
- Hasil dan alasan hasil ditampilkan.
- Setelah permainan selesai, langkah baru tidak diterima.
- Pengguna dapat memulai permainan baru.

### Simpan dan pulihkan
- Permainan aktif dapat dipulihkan setelah aplikasi ditutup paksa atau proses dihentikan, sejauh snapshot terakhir telah tersimpan.
- Preferensi tetap tersimpan.
- Riwayat tidak berubah menjadi posisi yang tidak valid.
- Pengguna dapat menghapus riwayat dengan konfirmasi.

## 5. Acceptance test offline dan privasi

- Mode pesawat tidak menghalangi permainan baru.
- AI berjalan sepenuhnya di perangkat.
- Aturan dan aset papan tidak diunduh dari server.
- Tidak ada login.
- Riwayat tidak dikirim ke layanan eksternal.
- Aplikasi tidak meminta izin jaringan jika tidak ada fitur online.

## 6. Acceptance test performa

Target awal yang perlu diverifikasi melalui pengukuran, bukan klaim:
- UI tidak melakukan pencarian AI pada main thread.
- Animasi dan sentuhan papan tetap lancar saat AI berpikir.
- Level mudah memiliki waktu respons singkat pada perangkat target.
- Pencarian memiliki batas waktu dan pembatalan.
- Konsumsi memori dan baterai dipantau saat sesi panjang.

## 7. Test posisi khusus yang wajib disiapkan

- Raja dalam skak dengan beberapa kemungkinan respons.
- Skakmat satu langkah dan posisi tanpa skakmat.
- Pat.
- Rokade legal sisi raja dan sisi menteri.
- Rokade ilegal karena raja sudah bergerak, benteng sudah bergerak, jalur terhalang, atau kotak dilalui diserang.
- En passant legal dan en passant yang membuka skak ke raja sendiri.
- Promosi menjadi keempat jenis bidak.
- Pengulangan posisi dengan hak rokade atau en passant yang berbeda.
- Material tidak cukup.
- Batas 50/75 langkah dan kondisi pengulangan.

## 8. Definisi selesai umum

Sebuah fitur dianggap selesai bila:
1. Perilaku sesuai spesifikasi.
2. Jalur normal dan kasus tepi diuji.
3. Tidak ada regresi pada fitur yang sudah selesai.
4. UI menampilkan status dan kesalahan secara jelas.
5. Dokumentasi diperbarui bila ada perubahan perilaku.
6. Kode dapat dibangun dan diuji pada lingkungan proyek.
