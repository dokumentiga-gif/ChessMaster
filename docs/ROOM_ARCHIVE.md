# Room database for game archives

ChessMaster stores completed games in the local Room database `chessmaster_archives.db`.

## Data model

The `game_archives` table stores the archive ID, timestamp, result, termination, move count, PGN, initial and final FEN, difficulty, UCI move sequence, and clock preset. The UCI sequence is stored as a comma-separated string; UCI moves do not contain commas.

## One-time legacy migration

On the first archive read or write, `GameArchiveRepository` checks the migration flag in `chessmaster_session`. If migration has not run, it reads the existing JSON archive list through the legacy `GameArchiveStore`, inserts those records into Room in a database transaction, and commits the migration flag only after the import. The original JSON value is deliberately retained as a recovery copy.

## Capacity

Room keeps the newest 5,000 records. The database is local and works offline. Session state and small user preferences remain in SharedPreferences.

## Validation

The source includes Room DAO/database implementation and a transactional legacy import path. Android Gradle sync, KSP code generation, instrumentation tests, and device migration tests still need to be run in Android Studio.


## Operasi arsip

Repository menyediakan penghapusan berdasarkan ID dan penghapusan seluruh baris arsip. Penghapusan seluruh arsip tidak menghapus pengaturan atau sesi aktif dan tidak mengulang migrasi JSON lama. Lihat [panduan pengelolaan arsip](ARCHIVE_MANAGEMENT.md).
