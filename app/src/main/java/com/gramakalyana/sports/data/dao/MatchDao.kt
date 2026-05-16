package com.gramakalyana.sports.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.gramakalyana.sports.data.entity.Match
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches")
    fun getAllMatches(): Flow<List<Match>>

    @Query("SELECT * FROM matches WHERE tournamentId = :tournamentId")
    fun getMatchesForTournament(tournamentId: Long): Flow<List<Match>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun getMatchById(matchId: Long): Flow<Match>

    @Insert
    suspend fun insert(match: Match): Long

    @Update
    suspend fun update(match: Match)
}
