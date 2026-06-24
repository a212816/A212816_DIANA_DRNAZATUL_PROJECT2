package com.example.a212816_diana_drnazatul_project

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── ROOM ENTITIES ──────────────────────────────────────────────────────────────

@Entity(tableName = "saved_orders")
data class SavedOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val foodPrice: String,
    val quantity: Int,
    val total: String,
    val statusLabel: String = "Preparing",
    val statusEmoji: String = "🔥",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_favourites")
data class SavedFavouriteEntity(
    @PrimaryKey val foodName: String,
    val foodPrice: String,
    val oldPrice: String,
    val emoji: String,
    val location: String,
    val rating: String
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1, // single-row table
    val name: String,
    val email: String,
    val location: String,
    val favoriteCuisine: String
)

// ── DAOs ───────────────────────────────────────────────────────────────────────

@Dao
interface OrderDao {
    @Query("SELECT * FROM saved_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<SavedOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: SavedOrderEntity)

    @Query("DELETE FROM saved_orders")
    suspend fun clearAll()
}

@Dao
interface FavouriteDao {
    @Query("SELECT * FROM saved_favourites")
    fun getAllFavourites(): Flow<List<SavedFavouriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavourite(item: SavedFavouriteEntity)

    @Delete
    suspend fun deleteFavourite(item: SavedFavouriteEntity)

    @Query("SELECT COUNT(*) FROM saved_favourites WHERE foodName = :name")
    suspend fun isFavourite(name: String): Int
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfileEntity)
}

// ── DATABASE ──────────────────────────────────────────────────────────────────

@Database(
    entities = [SavedOrderEntity::class, SavedFavouriteEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SurpluslyDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var INSTANCE: SurpluslyDatabase? = null

        fun getInstance(context: Context): SurpluslyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SurpluslyDatabase::class.java,
                    "surplusly_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
