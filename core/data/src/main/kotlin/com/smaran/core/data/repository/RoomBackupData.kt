package com.smaran.core.data.repository

import androidx.room.withTransaction
import com.smaran.core.data.db.NoteEntity
import com.smaran.core.data.db.NotebookNoteEntity
import com.smaran.core.data.db.OccasionEntity
import com.smaran.core.data.db.SmaranDatabase
import com.smaran.core.data.db.toModel
import com.smaran.core.domain.backup.BackupSnapshot
import com.smaran.core.domain.backup.LocalBackupData
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Reads and replaces the whole database for backup and restore. */
@Singleton
internal class RoomBackupData @Inject constructor(
    private val database: SmaranDatabase,
) : LocalBackupData {

    override suspend fun snapshot(at: Instant): BackupSnapshot = database.withTransaction {
        BackupSnapshot(
            takenAt = at,
            notes = database.noteDao().getAll().map { it.toModel() },
            notebook = database.notebookDao().getAll().map { it.toModel() },
            occasions = database.occasionDao().getAll().map { it.toModel() },
        )
    }

    override suspend fun replaceWith(snapshot: BackupSnapshot) = database.withTransaction {
        database.noteDao().deleteAll()
        database.notebookDao().deleteAll()
        database.occasionDao().deleteAll()
        // Ids are kept, so reminders and notifications set from them stay consistent.
        database.noteDao().insertAll(
            snapshot.notes.map { NoteEntity(it.id, it.text, it.date, it.remindAt, it.isDone, it.createdAt, it.snoozedUntil) },
        )
        database.notebookDao().insertAll(
            snapshot.notebook.map { NotebookNoteEntity(it.id, it.text, it.createdAt, it.updatedAt) },
        )
        database.occasionDao().insertAll(
            snapshot.occasions.map {
                OccasionEntity(it.id, it.kind, it.name, it.monthDay.monthValue, it.monthDay.dayOfMonth, it.calendarEventId)
            },
        )
    }
}
