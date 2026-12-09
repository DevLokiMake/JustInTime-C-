package com.justintime.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.justintime.app.core.HistoryEntry
import com.justintime.app.core.ScheduledTask

/**
 * Локальная база задач и журнала. Деструктивных миграций нет намеренно: при смене структуры нужна настоящая
 * миграция, иначе приложение не стартует, но пользовательские задачи не будут молча удалены.
 */
@Database(entities = [ScheduledTask::class, HistoryEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao

    abstract fun history(): HistoryDao

    companion object {
        /** Версия 2: у задач появились получатель и текст сообщения. У существующих задач они пустые. */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN recipient TEXT")
                db.execSQL("ALTER TABLE tasks ADD COLUMN messageText TEXT")
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "justintime.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
