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
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "donors")
data class DonorEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val bloodGroup: String,
    val phone: String,
    val address: String,
)

@Entity(tableName = "notice")
data class NoticeEntity(
    @PrimaryKey val id: Int = 1,
    val active: Boolean,
    val title: String,
    val publishedAt: String,
    val message: String,
)

@Entity(tableName = "sync_meta")
data class SyncMetaEntity(
    @PrimaryKey val id: Int = 1,
    val lastSyncedAtMillis: Long,
    val hasSyncedOnce: Boolean,
)

@Dao
interface DonorDao {
    @Query("SELECT * FROM donors ORDER BY id ASC")
    fun observeAllDonors(): Flow<List<DonorEntity>>

    @Query("SELECT COUNT(*) FROM donors")
    suspend fun getDonorCount(): Int

    @Query("DELETE FROM donors")
    suspend fun clearDonors()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonors(donors: List<DonorEntity>)

    @Transaction
    suspend fun replaceAllDonors(donors: List<DonorEntity>) {
        clearDonors()
        if (donors.isNotEmpty()) {
            insertDonors(donors)
        }
    }

    @Query("SELECT * FROM notice WHERE id = 1")
    fun observeNotice(): Flow<NoticeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotice(notice: NoticeEntity)

    @Query("SELECT * FROM sync_meta WHERE id = 1")
    fun observeSyncMeta(): Flow<SyncMetaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncMeta(meta: SyncMetaEntity)
}

@Database(
    entities = [DonorEntity::class, NoticeEntity::class, SyncMetaEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun donorDao(): DonorDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pekua_blood_donor.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
