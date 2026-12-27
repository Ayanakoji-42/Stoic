package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.StoicDao
import com.example.data.local.entity.EveningReflectionEntity
import com.example.data.local.entity.LearningSessionEntity
import com.example.data.local.entity.LessonEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.PersonalThoughtEntity
import com.example.data.local.entity.SavedPrincipleEntity

@Database(
    entities = [
        LessonEntity::class,
        LessonProgressEntity::class,
        PersonalThoughtEntity::class,
        SavedPrincipleEntity::class,
        LearningSessionEntity::class,
        EveningReflectionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class StoicDatabase : RoomDatabase() {
    abstract fun stoicDao(): StoicDao

    companion object {
        private const val DB_NAME = "stoic_journal.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `evening_reflections` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date_epoch_day` INTEGER NOT NULL,
                        `handled_well` TEXT NOT NULL,
                        `approach_more_wisely` TEXT NOT NULL,
                        `principle_carried_forward` TEXT NOT NULL,
                        `created_at_epoch_millis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_evening_reflections_date_epoch_day` ON `evening_reflections` (`date_epoch_day`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_evening_reflections_created_at_epoch_millis` ON `evening_reflections` (`created_at_epoch_millis`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: StoicDatabase? = null

        fun getInstance(context: Context): StoicDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StoicDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
