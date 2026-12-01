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

/** Version 4 stops keeping a year for special days: only the day and month are stored. */
internal val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `occasions_new` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`kind` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`month` INTEGER NOT NULL, " +
                "`day` INTEGER NOT NULL, " +
                "`calendarEventId` INTEGER)",
        )
        db.execSQL(
            "INSERT INTO `occasions_new` (`id`, `kind`, `name`, `month`, `day`, `calendarEventId`) " +
                "SELECT `id`, `kind`, `name`, `month`, `day`, `calendarEventId` FROM `occasions`",
        )
        db.execSQL("DROP TABLE `occasions`")
        db.execSQL("ALTER TABLE `occasions_new` RENAME TO `occasions`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_occasions_month_day` ON `occasions` (`month`, `day`)")
    }
}

/** Version 5 adds the Notes section: plain notes with no date or reminder. */
internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `notebook_notes` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`createdAt` INTEGER NOT NULL, " +
                "`updatedAt` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_notebook_notes_updatedAt` ON `notebook_notes` (`updatedAt`)")
    }
}

/** Version 6 remembers "Remind me in 1 hour", so a snooze survives a phone restart. */
internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `notes` ADD COLUMN `snoozedUntil` INTEGER")
    }
}

internal val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
