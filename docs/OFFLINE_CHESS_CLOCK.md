# Jam Catur Offline

ChessMaster menyediakan empat preset jam: 3, 5, 10, dan 15 menit per pemain.

## Perilaku

- Kedua jam dimulai saat langkah pertama Putih dimainkan.
- Jam pemain yang sedang mendapat giliran berjalan; jam lawan berhenti.
- Jam komputer berjalan selama komputer menghitung langkah.
- Jika waktu salah satu pihak habis, permainan dihentikan dan pihak lawan dinyatakan menang berdasarkan waktu.
- Memilih preset baru hanya tersedia sebelum jam dimulai.
- Tombol Permainan baru mengatur ulang kedua jam sesuai preset yang dipilih.

## Penyimpanan dan batasan

Preset, sisa waktu kedua pihak, status mulai, dan status waktu habis disimpan pada SharedPreferences bersama sesi aktif. Jam berjalan hanya saat layar permainan aktif dan aplikasi berada di foreground. Ketika pengguna berpindah layar atau aplikasi masuk background, penghitung berhenti; sisa waktu terakhir tetap tersimpan dan dilanjutkan saat kembali. Ini merupakan perilaku jeda praktis, bukan jam turnamen yang terus berjalan di latar belakang.

Seluruh perhitungan dilakukan lokal menggunakan waktu monotonic Android (elapsedRealtime). Tidak ada koneksi jaringan atau layanan server.

## Verifikasi

Implementasi sudah ditambahkan ke UI, tetapi belum diverifikasi melalui Gradle Sync, build Android, atau uji perangkat. Pengujian manual perlu mencakup pergantian giliran, waktu habis saat AI berpikir, navigasi keluar-masuk layar, pemilihan preset, dan mulai ulang permainan.
