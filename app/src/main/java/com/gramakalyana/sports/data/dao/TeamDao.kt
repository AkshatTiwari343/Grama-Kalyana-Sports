package com.gramakalyana.sports.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gramakalyana.sports.data.entity.Team
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams")
    fun getAllTeams(): Flow<List<Team>>

    @Query("SELECT * FROM teams WHERE tournamentId = :tournamentId")
    fun getTeamsForTournament(tournamentId: Long): Flow<List<Team>>

    @Insert
    suspend fun insert(team: Team): Long
}
