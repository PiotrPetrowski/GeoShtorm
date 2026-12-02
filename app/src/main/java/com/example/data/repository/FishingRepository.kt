package com.example.data.repository

import android.content.Context
import com.example.data.db.FishingDatabase
import com.example.data.model.FishingTrip
import com.example.data.model.SavedFishingSpot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FishingRepository(context: Context) {
    private val dao = FishingDatabase.getInstance(context).fishingDao()

    val savedSpotsFlow: Flow<List<SavedFishingSpot>> = dao.getAllSpotsFlow()
    val savedTripsFlow: Flow<List<FishingTrip>> = dao.getAllTripsFlow()

    suspend fun saveSpot(spot: SavedFishingSpot): Long = withContext(Dispatchers.IO) {
        dao.insertSpot(spot)
    }

    suspend fun updateSpot(spot: SavedFishingSpot) = withContext(Dispatchers.IO) {
        dao.updateSpot(spot)
    }

    suspend fun deleteSpot(spot: SavedFishingSpot) = withContext(Dispatchers.IO) {
        dao.deleteSpot(spot)
    }

    suspend fun deleteSpotById(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteSpotById(id)
    }

    suspend fun saveTrip(trip: FishingTrip): Long = withContext(Dispatchers.IO) {
        dao.insertTrip(trip)
    }

    suspend fun deleteTrip(trip: FishingTrip) = withContext(Dispatchers.IO) {
        dao.deleteTrip(trip)
    }
}
