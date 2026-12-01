package com.smaran.core.domain.repository

import com.smaran.core.model.NewNote
import com.smaran.core.model.Note
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

/** Read side of note storage. Screens that only display notes depend on this alone. */
interface NoteReader {
    fun observeNotesOn(date: LocalDate): Flow<List<Note>>

    /** Notes dated [from] or later, earliest date first. */
    fun observeNotesFrom(from: LocalDate): Flow<List<Note>>

    suspend fun getNote(id: Long): Note?

    /** Notes that are not done, have a reminder time, and are dated [from] or later. */
    suspend fun getOpenRemindersFrom(from: LocalDate): List<Note>
}

/** Write side of note storage. */
interface NoteWriter {
    /** Saves [note] and returns its new id. */
    suspend fun add(note: NewNote): Long

    suspend fun setDone(id: Long, done: Boolean)

    /** Remembers a snooze, or clears it with null. */
    suspend fun setSnoozedUntil(id: Long, until: Instant?)

    suspend fun delete(id: Long)
}
