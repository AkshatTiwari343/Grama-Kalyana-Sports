package com.gramakalyana.sports.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "score_events")
data class ScoreEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val teamId: Long,
    val playerId: Long?,
    val points: Int,
    val eventType: String, // e.g., "Run", "Wicket", "Raid", "Tackle", "SetPoint"
    val timestamp: Long
)
