package com.smaran.core.domain.notebook

import com.smaran.core.model.NotebookNote
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import javax.inject.Inject

/** Saves a plain note: a new one when [id] is null, otherwise changes the existing one. */
class SaveNotebookNoteUseCase @Inject constructor(
    private val writer: NotebookWriter,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: Long?, text: String): Result {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return Result.Empty
        if (cleaned.length > MAX_LENGTH) return Result.TooLong(MAX_LENGTH)
        val now = clock.instant()
        return if (id == null) {
            Result.Saved(writer.add(cleaned, now))
        } else {
            writer.update(id, cleaned, now)
            Result.Saved(id)
        }
    }

    sealed interface Result {
        data class Saved(val id: Long) : Result
        data object Empty : Result
        data class TooLong(val maxLength: Int) : Result
    }

    companion object {
        const val MAX_LENGTH = 10_000
    }
}

class ObserveNotebookUseCase @Inject constructor(private val reader: NotebookReader) {
    operator fun invoke(): Flow<List<NotebookNote>> = reader.observeAll()
}

class GetNotebookNoteUseCase @Inject constructor(private val reader: NotebookReader) {
    suspend operator fun invoke(id: Long): NotebookNote? = reader.get(id)
}

class DeleteNotebookNoteUseCase @Inject constructor(private val writer: NotebookWriter) {
    suspend operator fun invoke(id: Long) = writer.delete(id)
}
