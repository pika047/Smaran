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

/**
 * Version 3 turns birthdays into general yearly days (birthday or anniversary).
 * Existing birthdays keep their ids, so their alarms and calendar links still match.
 */
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `occasions` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`kind` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`month` INTEGER NOT NULL, " +
                "`day` INTEGER NOT NULL, " +
                "`year` INTEGER, " +
                "`calendarEventId` INTEGER)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_occasions_month_day` ON `occasions` (`month`, `day`)")
        db.execSQL(
            "INSERT INTO `occasions` (`id`, `kind`, `name`, `month`, `day`, `year`, `calendarEventId`) " +
                "SELECT `id`, 'Birthday', `name`, `month`, `day`, `year`, `calendarEventId` FROM `birthdays`",
        )
        db.execSQL("DROP TABLE `birthdays`")
    }
}

internal val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
