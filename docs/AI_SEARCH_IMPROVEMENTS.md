# Peningkatan pencarian AI ChessMaster

## Tujuan

Meningkatkan kualitas keputusan komputer tanpa layanan eksternal. Seluruh pencarian tetap berjalan lokal di perangkat Android dan tidak membutuhkan izin internet.

## Perubahan pencarian

### 1. Transposition Table

- Menyimpan hasil posisi yang sudah dicari agar posisi transposisi tidak dihitung ulang.
- Kunci posisi memakai FEN, sehingga giliran, hak rokade, en passant, dan penghitung setengah-langkah ikut dibedakan.
- Setiap entri menyimpan kedalaman, skor, jenis batas (exact/lower/upper), dan langkah terbaik.
- Entri yang lebih dalam diprioritaskan; tabel dibatasi hingga 100.000 entri dan dibersihkan saat kapasitas tercapai.
- Langkah terbaik dari tabel diprioritaskan dalam move ordering.

### 2. Quiescence Search

- Pencarian tidak langsung berhenti pada posisi yang masih memiliki rangkaian pertukaran bidak.
- Saat tidak skak, pencarian memperluas capture, en passant, dan promosi.
- Saat raja sedang skak, seluruh langkah legal dipertimbangkan sebagai langkah evasi; stand-pat tidak digunakan.
- Kedalaman tambahan dibatasi delapan ply untuk mencegah pencarian tak terkendali.
- Semua node tambahan tetap dihitung dalam batas node dan waktu pencarian.

### 3. Move Ordering

Urutan prioritas pencarian:
1. Langkah terbaik dari Transposition Table.
2. Capture dengan perkiraan nilai korban dan penyerang (MVV-LVA sederhana).
3. Promosi pion.\n4. Killer Moves untuk langkah tenang yang sebelumnya menyebabkan cutoff.\n5. History Heuristic untuk memberi skor pada langkah tenang yang sering efektif.

Urutan yang lebih baik membantu alpha-beta pruning menemukan cutoff lebih cepat.

## Telemetri hasil pencarian

AiResult sekarang menyediakan:
- nodes: jumlah node yang dikunjungi, termasuk quiescence.
- completedDepth: iterasi kedalaman terakhir yang selesai sepenuhnya.
- transpositionHits: jumlah pemakaian entri tabel.
- quiescenceNodes: jumlah node pencarian taktis tambahan.\n- elapsedMillis: durasi pencarian dalam milidetik.\n- timedOut: menandakan iterasi dihentikan oleh batas waktu.

Jika batas node tercapai, iterasi yang belum selesai dibatalkan dan langkah dari iterasi lengkap sebelumnya tetap dipakai.

## Batasan yang diketahui

- Kunci memakai string FEN, bukan Zobrist hashing; implementasinya lebih sederhana tetapi menghasilkan alokasi dan biaya hashing lebih besar.
- Tabel transposisi hidup selama satu sesi pencarian dan tidak disimpan lintas permainan.
- Quiescence belum memakai delta pruning atau SEE.
- Evaluasi posisi masih material dan heuristik pusat/pawn sederhana.
- Batas waktu saat ini berupa anggaran tetap per level (250 ms hingga 2.500 ms), diperiksa setiap 128 node; perangkat berbeda dapat memerlukan kalibrasi.\n- Killer Moves dan History Heuristic masih heuristik sederhana dan belum dituning dengan benchmark.\n- Belum ada opening book atau tablebase.
- Kualitas dan waktu pencarian belum diukur pada perangkat Android nyata.

## Pengujian

Unit test memeriksa legalitas langkah, kondisi skakmat, aktivitas quiescence, kedalaman iterasi, dan batas node. Tetap diperlukan Gradle Sync, eksekusi JUnit, profiling, dan uji perangkat sebelum perubahan dianggap tervalidasi.


## Peningkatan waktu dan heuristik langkah (Tahap 19)

- Setiap tingkat kesulitan memiliki anggaran waktu berpikir: Pemula 250 ms, Mudah 500 ms, Menengah 900 ms, Sulit 1.500 ms, Ahli 2.500 ms.
- Deadline diperiksa berkala setiap 128 node untuk mengurangi overhead pemeriksaan jam.
- Iterative deepening hanya mengadopsi hasil iterasi yang selesai; bila batas waktu tercapai, langkah legal dari iterasi lengkap sebelumnya tetap digunakan.
- Hasil pencarian melaporkan durasi dan apakah pencarian berhenti karena waktu.
- Killer Moves menyimpan hingga dua langkah tenang yang memicu alpha-beta cutoff per ply.
- History Heuristic memberi bonus pada langkah tenang yang berulang kali menghasilkan cutoff.
- Batas node tetap aktif sebagai pengaman tambahan.
