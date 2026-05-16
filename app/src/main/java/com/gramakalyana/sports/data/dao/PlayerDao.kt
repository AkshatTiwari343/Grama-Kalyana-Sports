package com.gramakalyana.sports.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.gramakalyana.sports.data.entity.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players")
    fun getAllPlayers(): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE teamId = :teamId")
    fun getPlayersForTeam(teamId: Long): Flow<List<Player>>

    @Query("SELECT * FROM players WHERE name LIKE '%' || :query || '%'")
    fun searchPlayers(query: String): Flow<List<Player>>

    @Insert
    suspend fun insert(player: Player): Long
}
