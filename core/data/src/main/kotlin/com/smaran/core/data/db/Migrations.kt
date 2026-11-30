package com.smaran.core.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Version 2 adds birthdays. Existing notes are left untouched. */
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `birthdays` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`month` INTEGER NOT NULL, " +
                "`day` INTEGER NOT NULL, " +
                "`year` INTEGER, " +
                "`calendarEventId` INTEGER)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_birthdays_month_day` ON `birthdays` (`month`, `day`)")
    }
}

internal val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2)
