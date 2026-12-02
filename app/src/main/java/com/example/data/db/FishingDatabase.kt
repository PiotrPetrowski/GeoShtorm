package com.example.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.FishingTrip
import com.example.data.model.SavedFishingSpot
import kotlinx.coroutines.flow.Flow

@Dao
interface FishingDao {
    @Query("SELECT * FROM saved_fishing_spots ORDER BY timestamp DESC")
    fun getAllSpotsFlow(): Flow<List<SavedFishingSpot>>

    @Query("SELECT * FROM saved_fishing_spots ORDER BY timestamp DESC")
    suspend fun getAllSpots(): List<SavedFishingSpot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpot(spot: SavedFishingSpot): Long

    @Update
    suspend fun updateSpot(spot: SavedFishingSpot)

    @Delete
    suspend fun deleteSpot(spot: SavedFishingSpot)

    @Query("DELETE FROM saved_fishing_spots WHERE id = :id")
    suspend fun deleteSpotById(id: Long)

    @Query("SELECT * FROM fishing_trips ORDER BY startTimeMs DESC")
    fun getAllTripsFlow(): Flow<List<FishingTrip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: FishingTrip): Long

    @Delete
    suspend fun deleteTrip(trip: FishingTrip)
}

@Database(entities = [SavedFishingSpot::class, FishingTrip::class], version = 1, exportSchema = false)
abstract class FishingDatabase : RoomDatabase() {
    abstract fun fishingDao(): FishingDao

    companion object {
        @Volatile
        private var INSTANCE: FishingDatabase? = null

        fun getInstance(context: Context): FishingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FishingDatabase::class.java,
                    "geoshtorm_fishing_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
