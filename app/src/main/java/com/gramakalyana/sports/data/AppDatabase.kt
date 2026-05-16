package com.gramakalyana.sports.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gramakalyana.sports.data.dao.*
import com.gramakalyana.sports.data.entity.*

@Database(
    entities = [Tournament::class, Team::class, Player::class, Match::class, ScoreEvent::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tournamentDao(): TournamentDao
    abstract fun teamDao(): TeamDao
    abstract fun playerDao(): PlayerDao
    abstract fun matchDao(): MatchDao
    abstract fun scoreEventDao(): ScoreEventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grama_kalyana_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
