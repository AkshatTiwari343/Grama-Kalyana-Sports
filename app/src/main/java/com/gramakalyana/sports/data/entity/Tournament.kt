package com.gramakalyana.sports.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class Tournament(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sportType: String, // e.g., "Cricket", "Kabaddi", "Volleyball"
    val startDate: Long,
    val status: String // "Upcoming", "Ongoing", "Completed"
)
