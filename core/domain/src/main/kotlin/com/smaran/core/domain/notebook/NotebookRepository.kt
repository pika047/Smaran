package com.smaran.core.domain.notebook

import com.smaran.core.model.NotebookNote
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface NotebookReader {
    /** Most recently changed first. */
    fun observeAll(): Flow<List<NotebookNote>>

    suspend fun get(id: Long): NotebookNote?
}

interface NotebookWriter {
    /** Saves a new note and returns its id. */
    suspend fun add(text: String, at: Instant): Long

    suspend fun update(id: Long, text: String, at: Instant)

    suspend fun delete(id: Long)
}
