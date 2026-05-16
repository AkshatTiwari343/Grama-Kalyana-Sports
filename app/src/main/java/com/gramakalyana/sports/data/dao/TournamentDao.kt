package com.gramakalyana.sports.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gramakalyana.sports.data.entity.Tournament
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments")
    fun getAllTournaments(): Flow<List<Tournament>>

    @Insert
    suspend fun insert(tournament: Tournament): Long

    @Update
    suspend fun update(tournament: Tournament)
}
