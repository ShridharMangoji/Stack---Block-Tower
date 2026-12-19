package com.example.data.local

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val score: Int,
    val blocksStacked: Int,
    val maxCombo: Int,
    val coinsEarned: Int,
    val levelNumber: Int = 0,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val completed: Boolean = false,
)

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_records ORDER BY score DESC, timestampMs DESC LIMIT 30")
    fun getTopRecords(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records WHERE mode = :mode ORDER BY score DESC, timestampMs DESC LIMIT 20")
    fun getTopRecordsByMode(mode: String): Flow<List<GameRecordEntity>>

    @Query("SELECT MAX(score) FROM game_records WHERE mode = :mode")
    fun getBestScoreForMode(mode: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: GameRecordEntity)

    @Query("DELETE FROM game_records")
    suspend fun clearAll()
}

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun getAllProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevel(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAll()
}

@Database(
    entities = [GameRecordEntity::class, LevelProgressEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameRecordDao(): GameRecordDao
    abstract fun levelProgressDao(): LevelProgressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stack_block_tower.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(
    private val recordDao: GameRecordDao,
    private val levelDao: LevelProgressDao,
) {
    val topRecords: Flow<List<GameRecordEntity>> = recordDao.getTopRecords()
    val allLevelProgress: Flow<List<LevelProgressEntity>> = levelDao.getAllProgress()
    val bestClassic: Flow<Int?> = recordDao.getBestScoreForMode("CLASSIC")
    val bestEndless: Flow<Int?> = recordDao.getBestScoreForMode("ENDLESS")

    suspend fun saveGameRecord(record: GameRecordEntity) {
        recordDao.insertRecord(record)
    }

    suspend fun saveLevelResult(levelNumber: Int, score: Int, stars: Int, completed: Boolean) {
        val existing = levelDao.getLevel(levelNumber)
        val merged = LevelProgressEntity(
            levelNumber = levelNumber,
            stars = maxOf(existing?.stars ?: 0, stars),
            bestScore = maxOf(existing?.bestScore ?: 0, score),
            completed = (existing?.completed == true) || completed,
        )
        levelDao.upsertLevel(merged)
    }

    suspend fun resetAll() {
        recordDao.clearAll()
        levelDao.clearAll()
    }
}
