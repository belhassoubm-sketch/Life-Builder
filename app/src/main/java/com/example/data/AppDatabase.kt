package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgendaItemEntity::class,
        NoteEntity::class,
        ProjectEntity::class,
        SubprojectEntity::class,
        ProjectTaskEntity::class,
        ExpenseEntity::class,
        HabitEntity::class,
        LearningSessionEntity::class,
        HealthLogEntity::class,
        ArticleProgressEntity::class,
        PrayerEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LifeBuilderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "life_builder_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
