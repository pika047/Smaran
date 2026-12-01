package com.smaran.core.domain.backup

import com.smaran.core.model.Note
import com.smaran.core.model.NotebookNote
import com.smaran.core.model.Occasion
import java.time.Instant

/** Everything the person wrote in Smaran, as it is at [takenAt]. */
data class BackupSnapshot(
    val takenAt: Instant,
    val notes: List<Note>,
    val notebook: List<NotebookNote>,
    val occasions: List<Occasion>,
) {
    val isEmpty: Boolean get() = notes.isEmpty() && notebook.isEmpty() && occasions.isEmpty()

    val summary: BackupSummary get() = BackupSummary(notes.size, notebook.size, occasions.size)
}

/** How much a backup holds, to tell the person in words. */
data class BackupSummary(val reminders: Int, val notes: Int, val specialDays: Int)

/** The app's own data on this phone. */
interface LocalBackupData {
    suspend fun snapshot(at: Instant): BackupSnapshot

    /** Deletes everything on this phone and puts [snapshot] in its place, all or nothing. */
    suspend fun replaceWith(snapshot: BackupSnapshot)
}
