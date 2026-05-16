package com.gramakalyana.sports.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Long,
    val team1Id: Long,
    val team2Id: Long,
    val status: String, // "Scheduled", "Live", "Completed"
    val team1Score: Int = 0,
    val team2Score: Int = 0,
    val extraStats: String? = null // JSON for sport-specific state like Over, Wickets
)
