package com.gramakalyana.sports.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val teamId: Long,
    val name: String,
    val jerseyNumber: Int,
    val photoUri: String?,
    val position: String?
)
