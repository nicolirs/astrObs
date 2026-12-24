package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AstroObject::class, Observatory::class, Observation::class, GroupArticle::class],
    version = 2,
    exportSchema = false,
)
abstract class AstroDatabase : RoomDatabase() {
    abstract fun objectDao(): AstroObjectDao
    abstract fun observatoryDao(): ObservatoryDao
    abstract fun observationDao(): ObservationDao
    abstract fun groupArticleDao(): GroupArticleDao

    companion object {
        @Volatile
        private var INSTANCE: AstroDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `group_articles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `targetCollaboratorsNote` TEXT NOT NULL,
                        `overleafUrl` TEXT NOT NULL,
                        `driveUrl` TEXT NOT NULL,
                        `allowedEmailsCsv` TEXT NOT NULL,
                        `notes` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AstroDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AstroDatabase::class.java,
                    "astroplan.db",
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
