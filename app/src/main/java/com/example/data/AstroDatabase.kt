package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AstroObject::class, Observatory::class, Observation::class],
    version = 1,
    exportSchema = false,
)
abstract class AstroDatabase : RoomDatabase() {
    abstract fun objectDao(): AstroObjectDao
    abstract fun observatoryDao(): ObservatoryDao
    abstract fun observationDao(): ObservationDao

    companion object {
        @Volatile
        private var INSTANCE: AstroDatabase? = null

        fun getInstance(context: Context): AstroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AstroDatabase::class.java,
                    "astroplan.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
