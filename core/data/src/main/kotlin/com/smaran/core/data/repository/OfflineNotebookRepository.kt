package com.smaran.core.data.repository

import com.smaran.core.data.db.NotebookDao
import com.smaran.core.data.db.NotebookNoteEntity
import com.smaran.core.data.db.toModel
import com.smaran.core.domain.notebook.NotebookReader
import com.smaran.core.domain.notebook.NotebookWriter
import com.smaran.core.model.NotebookNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Plain notes, kept only on this phone in the encrypted database. */
@Singleton
internal class OfflineNotebookRepository @Inject constructor(
    private val dao: NotebookDao,
) : NotebookReader, NotebookWriter {
    override fun observeAll(): Flow<List<NotebookNote>> = dao.observeAll().map { list -> list.map { it.toModel() } }

    override suspend fun get(id: Long): NotebookNote? = dao.getById(id)?.toModel()

    override suspend fun add(text: String, at: Instant): Long =
        dao.insert(NotebookNoteEntity(text = text, createdAt = at, updatedAt = at))

    override suspend fun update(id: Long, text: String, at: Instant) = dao.update(id, text, at)

    override suspend fun delete(id: Long) = dao.delete(id)
}
