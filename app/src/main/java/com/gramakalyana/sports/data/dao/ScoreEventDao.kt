package com.gramakalyana.sports.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gramakalyana.sports.data.entity.ScoreEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreEventDao {
    @Query("SELECT * FROM score_events WHERE playerId = :playerId")
    fun getEventsForPlayer(playerId: Long): Flow<List<ScoreEvent>>

    @Query("SELECT * FROM score_events WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getEventsForMatch(matchId: Long): Flow<List<ScoreEvent>>

    @Insert
    suspend fun insert(event: ScoreEvent): Long
}
