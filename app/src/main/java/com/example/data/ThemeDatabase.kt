package com.example.data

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

@Entity(tableName = "keyboard_themes")
data class ThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val isUserCreated: Boolean,
    val isFavorite: Boolean,
    val isCommunityTheme: Boolean,
    val createdAt: Long,
    val themeJson: String,
)

@Dao
interface ThemeDao {
    @Query("SELECT * FROM keyboard_themes ORDER BY isUserCreated DESC, createdAt DESC")
    fun observeAllThemes(): Flow<List<ThemeEntity>>

    @Query("SELECT * FROM keyboard_themes WHERE id = :id LIMIT 1")
    suspend fun getThemeById(id: String): ThemeEntity?

    @Query("SELECT COUNT(*) FROM keyboard_themes")
    suspend fun countThemes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTheme(entity: ThemeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertThemes(entities: List<ThemeEntity>)

    @Query("UPDATE keyboard_themes SET isFavorite = :isFavorite, themeJson = :updatedJson WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean, updatedJson: String)

    @Query("DELETE FROM keyboard_themes WHERE id = :id")
    suspend fun deleteThemeById(id: String)
}

@Database(
    entities = [ThemeEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AestheticKeysDatabase : RoomDatabase() {
    abstract fun themeDao(): ThemeDao

    companion object {
        @Volatile
        private var instance: AestheticKeysDatabase? = null

        fun getInstance(context: Context): AestheticKeysDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AestheticKeysDatabase::class.java,
                    "aesthetic_keys_db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
