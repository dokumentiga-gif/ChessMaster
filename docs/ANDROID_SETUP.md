# ChessMaster — Android Studio Setup

## Status Tahap 2

Fondasi proyek Android telah ditambahkan ke repository. Tahap ini menyediakan konfigurasi Gradle, modul aplikasi, launcher Activity, tema Material 3, navigasi awal, dan placeholder layar.

**Penting:** mesin aturan catur dan AI belum dibuat. Papan pada layar Main adalah pratinjau visual, bukan permainan yang sudah dapat menerima langkah.

## Persyaratan pengembangan

- Android Studio versi stabil yang mendukung Android Gradle Plugin 9.6.
- JDK 17.
- Android SDK Platform 37 dan Android SDK Build Tools yang sesuai.
- Koneksi internet hanya diperlukan saat Gradle pertama kali mengunduh plugin/dependency. Setelah dependency tersedia lokal, aplikasi ChessMaster sendiri tidak memerlukan koneksi untuk bermain.

Konfigurasi versi:
- Android Gradle Plugin: 9.6.0
- Gradle distribution: 9.9.3
- Kotlin Compose compiler plugin: 2.5.0
- Compose BOM: 2026.12.00
- compileSdk / targetSdk: 37
- minSdk: 24 (Android 7.0)

## Membuka proyek

1. Clone atau unduh repository ChessMaster.
2. Buka folder repository melalui Android Studio (Open).
3. Pastikan Gradle JDK menggunakan JDK 17.
4. Pastikan Android SDK Platform 37 terpasang melalui SDK Manager.
5. Lakukan Gradle Sync.
6. Pilih konfigurasi app dan jalankan pada emulator atau perangkat Android.

File `gradle-wrapper.properties` mengunci versi distribusi Gradle. Jika checkout belum memiliki skrip/berkas wrapper yang dihasilkan Android Studio, jalankan tugas Gradle **wrapper** dari instalasi Gradle lokal atau buat wrapper melalui Android Studio sebelum memakai `./gradlew`.

## Package

`com.dokumentiga.chessmaster`

## Build dan test

Dari terminal setelah wrapper tersedia:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Di Windows:

```bat
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
```

## Batasan tahap ini

- Tombol navigasi dan layar awal tersedia.
- Layar Main hanya menampilkan susunan awal bidak.
- Latihan, riwayat, dan pengaturan masih berupa placeholder.
- Tidak ada INTERNET permission pada manifest.
- Belum ada mesin aturan, penyimpanan pertandingan, maupun AI.

## Kriteria selesai tahap 2

- Gradle Sync sukses pada Android Studio yang kompatibel.
- Debug APK dapat dibangun dan dipasang.
- Aplikasi dapat dibuka dan navigasi utama dapat digunakan.
- Aplikasi tidak meminta akses jaringan.
- Tema mengikuti pengaturan sistem.
