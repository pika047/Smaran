package com.smaran.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Every schema change bumps [version] and adds a hand-written migration to [ALL_MIGRATIONS],
 * so people never lose notes when they update the app.
 */
@Database(entities = [NoteEntity::class, OccasionEntity::class, NotebookNoteEntity::class], version = 6, exportSchema = true)
@TypeConverters(Converters::class)
abstract class SmaranDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    abstract fun occasionDao(): OccasionDao

    abstract fun notebookDao(): NotebookDao
}
