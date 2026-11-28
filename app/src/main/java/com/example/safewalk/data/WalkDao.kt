package com.example.safewalk.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WalkDao {

    // all walks, the newest first
    @Query("SELECT * FROM walks ORDER BY startTime DESC")
    fun getAllWalks(): Flow<List<Walk>>

    // only the last 3 walks for the Home screen
    @Query("SELECT * FROM walks ORDER BY startTime DESC LIMIT 3")
    fun getRecentWalks(): Flow<List<Walk>>

    @Insert
    suspend fun insertWalk(walk: Walk)
}