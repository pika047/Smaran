package com.smaran.core.domain

import com.smaran.core.domain.notebook.NotebookReader
import com.smaran.core.domain.notebook.NotebookWriter
import com.smaran.core.domain.notebook.ObserveNotebookUseCase
import com.smaran.core.domain.notebook.SaveNotebookNoteUseCase
import com.smaran.core.model.NotebookNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class FakeNotebook : NotebookReader, NotebookWriter {
    private val items = MutableStateFlow<List<NotebookNote>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<NotebookNote>> = items.map { list -> list.sortedByDescending { it.updatedAt } }
    override suspend fun get(id: Long) = items.value.firstOrNull { it.id == id }
    override suspend fun add(text: String, at: Instant): Long {
        val id = nextId++
        items.value = items.value + NotebookNote(id, text, at, at)
        return id
    }
    override suspend fun update(id: Long, text: String, at: Instant) {
        items.value = items.value.map { if (it.id == id) it.copy(text = text, updatedAt = at) else it }
    }
    override suspend fun delete(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }
}

class NotebookUseCasesTest {
    private val repo = FakeNotebook()
    private fun clockAt(s: String) = Clock.fixed(Instant.parse(s), ZoneOffset.UTC)

    @Test
    fun `saving a new note trims it and keeps the time`() = runTest {
        val result = SaveNotebookNoteUseCase(repo, clockAt("2026-11-30T08:00:00Z"))(null, "  Pension papers in the blue file  ")

        val id = (result as SaveNotebookNoteUseCase.Result.Saved).id
        val note = repo.get(id)!!
        assertEquals("Pension papers in the blue file", note.text)
        assertEquals(Instant.parse("2026-11-30T08:00:00Z"), note.createdAt)
    }

    @Test
    fun `editing moves the note to the top and keeps when it was created`() = runTest {
        val first = (SaveNotebookNoteUseCase(repo, clockAt("2026-11-30T08:00:00Z"))(null, "A") as SaveNotebookNoteUseCase.Result.Saved).id
        SaveNotebookNoteUseCase(repo, clockAt("2026-11-30T09:00:00Z"))(null, "B")
        SaveNotebookNoteUseCase(repo, clockAt("2026-11-30T10:00:00Z"))(first, "A, changed")

        val all = ObserveNotebookUseCase(repo)().first()
        assertEquals(listOf("A, changed", "B"), all.map { it.text })
        assertEquals(Instant.parse("2026-11-30T08:00:00Z"), all.first().createdAt)
    }

    @Test
    fun `empty and very long notes are refused`() = runTest {
        val save = SaveNotebookNoteUseCase(repo, clockAt("2026-11-30T08:00:00Z"))
        assertEquals(SaveNotebookNoteUseCase.Result.Empty, save(null, "   "))
        assertEquals(
            SaveNotebookNoteUseCase.Result.TooLong(SaveNotebookNoteUseCase.MAX_LENGTH),
            save(null, "a".repeat(SaveNotebookNoteUseCase.MAX_LENGTH + 1)),
        )
        assertTrue(repo.observeAll().first().isEmpty())
    }
}
