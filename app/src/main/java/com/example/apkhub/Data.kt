package com.example.apkhub

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "apps")
data class AppEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val filePath: String,
    val sourceUrl: String? = null
)

@Dao
interface AppDao {
    @Query("SELECT * FROM apps ORDER BY id DESC")
    fun observeAll(): Flow<List<AppEntry>>

    @Insert
    suspend fun insert(entry: AppEntry): Long

    @Delete
    suspend fun delete(entry: AppEntry)
}

@Database(entities = [AppEntry::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "apkhub.db"
                ).build().also { instance = it }
            }
    }
}
