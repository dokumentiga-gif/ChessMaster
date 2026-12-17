# ChessMaster — Technical Architecture

- Status: rancangan untuk tahap implementasi
- Platform: Android native
- Mode operasi: offline-first

## 1. Stack teknologi

| Komponen | Pilihan rancangan | Catatan |
|---|---|---|
| Bahasa | Kotlin | Bahasa utama |
| UI | Jetpack Compose | UI deklaratif |
| Design system | Material 3 | Tema dan komponen |
| Arsitektur | MVVM + layer domain | Memisahkan UI dari aturan |
| Preferensi | DataStore | Tema, suara, pengaturan |
| Riwayat | Room | Database lokal bila riwayat terstruktur diaktifkan |
| Asynchronous | Kotlin Coroutines / Flow | Pekerjaan latar dan state |
| Unit test | JUnit | Domain, aturan, AI |
| UI test | Compose UI Test | Alur utama |
| Build | Gradle Kotlin DSL | Build Android |

Versi dependency dan Android Gradle Plugin akan dipilih dan dikunci saat membuat proyek, berdasarkan versi stabil yang kompatibel pada saat implementasi.

## 2. Prinsip arsitektur

1. Domain catur tidak bergantung pada Android UI.
2. Mesin aturan adalah otoritas untuk validitas langkah.
3. AI hanya mengusulkan langkah; setiap langkah AI tetap divalidasi mesin aturan.
4. UI menerima state immutable dan mengirim intent/aksi pengguna.
5. Pencarian AI berjalan di dispatcher latar dan dapat dibatalkan.
6. Penyimpanan lokal tidak menjadi ketergantungan bagi perhitungan langkah.
7. Tidak ada backend atau layanan jaringan untuk fitur inti.

## 3. Pembagian modul (rencana)

Untuk awal, satu modul aplikasi dengan package terpisah cukup. Pemisahan menjadi Gradle modules dapat dilakukan jika kompleksitas meningkat.

```
app/
  src/main/
    java/.../chessmaster/
      app/                 # Application, navigation, app setup
      ui/
        home/
        setup/
        game/
        history/
        settings/
        components/
        theme/
      domain/
        model/             # Piece, Square, Move, GameState
        rules/             # Legal move generation and validation
        game/              # Game controller and result detection
        ai/                # Search, evaluation, difficulty
      data/
        local/
          database/        # Room entities and DAO
          preferences/     # DataStore
        repository/
      platform/            # Android-specific adapters
    res/
      drawable/
      mipmap/
      values/
  src/test/
  src/androidTest/
docs/
```

## 4. Domain model

Model konseptual minimum:

- `Color`: WHITE atau BLACK.
- `PieceType`: KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN.
- `Piece`: warna dan jenis bidak.
- `Square`: koordinat file/rank yang tervalidasi.
- `Move`: asal, tujuan, jenis langkah, dan data promosi bila ada.
- `Board`: representasi 64 kotak.
- `CastlingRights`: hak rokade untuk kedua sisi.
- `PositionState`: papan, giliran, hak rokade, target en passant, penghitung setengah langkah, dan nomor langkah penuh.
- `GameStatus`: ACTIVE, CHECK, CHECKMATE, STALEMATE, DRAW, atau FLAG_FALL.
- `GameRecord`: metadata permainan dan daftar langkah.

Gunakan model yang eksplisit untuk langkah khusus. Jangan menyimpulkan rokade atau en passant hanya dari perpindahan koordinat.

## 5. Mesin aturan catur

Tanggung jawab:
- Menghasilkan pseudo-legal moves per bidak.
- Memfilter langkah yang membuat raja sendiri terserang.
- Menguji apakah sebuah kotak diserang lawan.
- Menerapkan dan membatalkan langkah dengan benar.
- Mengelola promosi, rokade, dan en passant.
- Menghitung status skak, skakmat, pat, dan kondisi remis.
- Menyediakan serialisasi posisi (FEN) dan notasi langkah (SAN/PGN) pada tahap yang sesuai.

Urutan validasi yang disarankan:
1. Pastikan asal memiliki bidak milik pihak yang sedang jalan.
2. Pastikan tujuan dan pola gerak sesuai jenis bidak.
3. Pastikan tidak ada aturan khusus yang dilanggar.
4. Terapkan langkah pada posisi sementara.
5. Pastikan raja sendiri tidak dalam keadaan diserang.
6. Perbarui giliran, hak rokade, en passant, dan penghitung.
7. Hitung status permainan.

Perhatian:
- Rokade tidak boleh dilakukan saat raja sedang skak, melewati kotak yang diserang, atau mendarat di kotak yang diserang.
- En passant dapat mengubah dua kotak bidak selain kotak tujuan; validasi skak harus memperhitungkan posisi sesudah penangkapan.
- Pengulangan posisi harus membandingkan komponen posisi yang relevan, termasuk giliran, hak rokade, dan hak en passant.
- Aturan 50 langkah dan 75 langkah perlu dibedakan jika keduanya diterapkan; klaim remis otomatis harus mengikuti aturan FIDE yang dipilih.

## 6. Mesin AI

### 6.1 Pencarian
Rencana algoritma:
- Minimax dengan alpha-beta pruning.
- Iterative deepening agar selalu tersedia hasil dari kedalaman sebelumnya.
- Move ordering (transposition-table move, menangkap bidak, promosi, killer/history heuristics).
- Quiescence search untuk mengurangi horizon effect pada posisi taktis.
- Transposition table dengan hashing posisi (misalnya Zobrist).
- Batas waktu dan/atau batas node per level.

### 6.2 Evaluasi posisi
Komponen evaluasi awal:
- Nilai material.
- Mobilitas.
- Keamanan raja.
- Struktur pion.
- Kontrol pusat.
- Aktivitas dan perkembangan bidak.
- Ancaman taktis sederhana.

Bobot evaluasi perlu diuji dan disesuaikan, bukan dianggap sebagai nilai final.

### 6.3 Kesulitan dan respons
Kesulitan mengatur kedalaman, batas waktu/node, dan variasi pemilihan langkah. Level mudah boleh memilih di antara beberapa langkah legal dengan probabilitas yang terkontrol. Variasi tidak boleh membuat AI memainkan langkah ilegal.

AI berjalan di background dispatcher. ViewModel membatalkan pencarian jika permainan berubah atau layar ditinggalkan. UI tetap responsif dan dapat menampilkan indikator berpikir.

## 7. State dan aliran data

Contoh alur:
1. UI mengirim `SelectSquare` atau `PlayMove`.
2. ViewModel memanggil use case/domain controller.
3. Rules engine memvalidasi dan menghasilkan state baru.
4. State baru dipublikasikan sebagai StateFlow.
5. UI merender papan dari state tersebut.
6. Jika giliran komputer, ViewModel meminta AI mencari langkah.
7. Hasil AI diperiksa ulang oleh rules engine sebelum diterapkan.
8. Repository menyimpan snapshot/rekaman sesuai kebijakan autosave.

State permainan aktif sebaiknya mempunyai satu sumber kebenaran. Hindari menyimpan salinan papan yang dapat tidak sinkron antara UI, AI, dan database.

## 8. Penyimpanan lokal

- DataStore: preferensi pengguna.
- Room: riwayat permainan, metadata, dan langkah bila diperlukan.
- Autosave: simpan permainan aktif pada titik aman setelah langkah berhasil.
- Tidak menyimpan data sensitif.
- Sediakan mekanisme penghapusan riwayat.
- Format ekspor PGN dapat dibuat dari urutan langkah yang tersimpan.

## 9. Kinerja dan keandalan

- Tidak ada kalkulasi AI di main thread.
- Gunakan batas waktu pencarian dan pembatalan kooperatif.
- Hindari alokasi objek berlebihan di inner loop AI.
- Optimasi hanya setelah profil menunjukkan bottleneck.
- Uji level AI pada beberapa kelas perangkat.
- Pastikan permainan tetap dapat digunakan ketika aplikasi berpindah ke background.
- Tangani rotasi layar dan rekreasi Activity tanpa kehilangan state permainan.

## 10. Keamanan dan privasi

- Tidak meminta INTERNET permission untuk rilis inti jika tidak ada fitur online.
- Tidak memakai login, analytics, atau tracking pada rancangan awal.
- Data permainan disimpan lokal.
- Ekspor file menggunakan Android Storage Access Framework bila fitur ekspor dibuat.

## 11. Strategi pengujian

- Unit test untuk semua aturan gerak.
- Posisi uji khusus untuk rokade, en passant, promosi, skak, pat, dan remis.
- Uji konsistensi make/unmake move.
- Perft test untuk menghitung jumlah posisi legal pada kedalaman tertentu dan dibandingkan dengan referensi yang tervalidasi.
- Uji AI: hanya menghasilkan langkah legal dan selesai dalam batas waktu.
- UI test untuk alur mulai, memilih bidak, memindah, promosi, dan hasil.
- Uji manual mode pesawat.

## 12. Keputusan arsitektur yang belum final

- Apakah mesin catur ditulis sendiri atau memakai library open-source yang lisensinya sesuai.
- Representasi papan (array 64 kotak atau bitboard).
- Min SDK final.
- Kebijakan penyimpanan permainan aktif dan retensi riwayat.

Keputusan library harus mempertimbangkan lisensi, ukuran aplikasi, kemudahan integrasi Kotlin, dukungan aturan, dan kemampuan pengujian.