package com.dokumentiga.chessmaster.chess

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Entity(tableName = "game_archives")
data class GameArchiveEntity(
    @PrimaryKey val id: String,
    val playedAt: Long,
    val result: String,
    val termination: String,
    val moveCount: Int,
    val pgn: String,
    val finalFen: String,
    val difficulty: String,
    val initialFen: String,
    val movesUci: String,
    val clockMinutes: Int
) {
    fun toArchive() = GameArchive(
        id = id,
        playedAt = playedAt,
        result = result,
        termination = termination,
        moveCount = moveCount,
        pgn = pgn,
        finalFen = finalFen,
        difficulty = difficulty,
        initialFen = initialFen,
        movesUci = movesUci.split(',').filter(String::isNotBlank),
        clockMinutes = clockMinutes
    )

    companion object {
        fun fromArchive(archive: GameArchive) = GameArchiveEntity(
            id = archive.id,
            playedAt = archive.playedAt,
            result = archive.result,
            termination = archive.termination,
            moveCount = archive.moveCount,
            pgn = archive.pgn,
            finalFen = archive.finalFen,
            difficulty = archive.difficulty,
            initialFen = archive.initialFen,
            movesUci = archive.movesUci.joinToString(","),
            clockMinutes = archive.clockMinutes
        )
    }
}

@Dao
interface GameArchiveDao {
    @Query("SELECT * FROM game_archives ORDER BY playedAt DESC")
    suspend fun getAll(): List<GameArchiveEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(archives: List<GameArchiveEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(archive: GameArchiveEntity)

    @Query("DELETE FROM game_archives WHERE id IN (SELECT id FROM game_archives ORDER BY playedAt DESC LIMIT -1 OFFSET :keepCount)")
    suspend fun keepNewest(keepCount: Int)

    @Query("DELETE FROM game_archives WHERE id = :archiveId")
    suspend fun deleteById(archiveId: String)

    @Query("DELETE FROM game_archives")
    suspend fun deleteAll()
}

@Database(entities = [GameArchiveEntity::class], version = 1, exportSchema = false)
abstract class GameArchiveDatabase : RoomDatabase() {
    abstract fun gameArchiveDao(): GameArchiveDao

    companion object {
        @Volatile private var INSTANCE: GameArchiveDatabase? = null

        fun get(context: Context): GameArchiveDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameArchiveDatabase::class.java,
                    "chessmaster_archives.db"
                ).build().also { INSTANCE = it }
            }
    }
}

object GameArchiveRepository {
    private const val MIGRATED_KEY = "game_archives_migrated_to_room"
    private const val MAX_ARCHIVES = 5000

    suspend fun ensureLegacyImported(context: Context) {
        val preferences = context.getSharedPreferences("chessmaster_session", Context.MODE_PRIVATE)
        if (preferences.getBoolean(MIGRATED_KEY, false)) return
        val database = GameArchiveDatabase.get(context)
        database.withTransaction {
            val oldArchives = GameArchiveStore.load(preferences)
            if (oldArchives.isNotEmpty()) {
                database.gameArchiveDao().insertAll(oldArchives.map(GameArchiveEntity::fromArchive))
            }
        }
        check(preferences.edit().putBoolean(MIGRATED_KEY, true).commit()) {
            "Status migrasi arsip tidak dapat disimpan."
        }
    }

    suspend fun load(context: Context): List<GameArchive> {
        ensureLegacyImported(context)
        return GameArchiveDatabase.get(context).gameArchiveDao().getAll().map(GameArchiveEntity::toArchive)
    }

    suspend fun add(context: Context, archive: GameArchive) {
        ensureLegacyImported(context)
        val database = GameArchiveDatabase.get(context)
        database.withTransaction {
            database.gameArchiveDao().insert(GameArchiveEntity.fromArchive(archive))
            database.gameArchiveDao().keepNewest(MAX_ARCHIVES)
        }
    }

    suspend fun delete(context: Context, archiveId: String) {
        ensureLegacyImported(context)
        GameArchiveDatabase.get(context).gameArchiveDao().deleteById(archiveId)
    }

    suspend fun deleteAll(context: Context) {
        ensureLegacyImported(context)
        GameArchiveDatabase.get(context).gameArchiveDao().deleteAll()
    }
}
