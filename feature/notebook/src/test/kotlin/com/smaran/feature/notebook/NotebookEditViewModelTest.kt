package com.smaran.feature.notebook

import androidx.lifecycle.SavedStateHandle
import com.smaran.core.domain.notebook.DeleteNotebookNoteUseCase
import com.smaran.core.domain.notebook.GetNotebookNoteUseCase
import com.smaran.core.domain.notebook.NotebookReader
import com.smaran.core.domain.notebook.NotebookWriter
import com.smaran.core.domain.notebook.SaveNotebookNoteUseCase
import com.smaran.core.model.NotebookNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class NotebookEditViewModelTest {
    private val notes = mutableMapOf<Long, NotebookNote>()
    private val repo = object : NotebookReader, NotebookWriter {
        override fun observeAll(): Flow<List<NotebookNote>> = MutableStateFlow(notes.values.toList())
        override suspend fun get(id: Long) = notes[id]
        override suspend fun add(text: String, at: Instant): Long {
            val id = notes.size + 1L
            notes[id] = NotebookNote(id, text, at, at)
            return id
        }
        override suspend fun update(id: Long, text: String, at: Instant) {
            notes[id] = notes.getValue(id).copy(text = text, updatedAt = at)
        }
        override suspend fun delete(id: Long) {
            notes.remove(id)
        }
    }
    private val clock = Clock.fixed(Instant.parse("2026-11-30T08:00:00Z"), ZoneOffset.UTC)

    private fun viewModel(id: Long?) = NotebookEditViewModel(
        SavedStateHandle(mapOf(NOTE_ID_ARG to (id ?: -1L))),
        GetNotebookNoteUseCase(repo),
        SaveNotebookNoteUseCase(repo, clock),
        DeleteNotebookNoteUseCase(repo),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a new note is saved`() {
        val vm = viewModel(null)
        vm.onTextChange("Gas cylinder number 12345")
        vm.save()

        assertTrue(vm.uiState.value.isFinished)
        assertEquals("Gas cylinder number 12345", notes.values.single().text)
    }

    @Test
    fun `an empty note shows an error and is not saved`() {
        val vm = viewModel(null)
        vm.onTextChange("  ")
        vm.save()

        assertEquals(NotebookEditError.Empty, vm.uiState.value.error)
        assertTrue(notes.isEmpty())
    }

    @Test
    fun `an existing note opens with its text and can be changed or deleted`() {
        notes[7L] = NotebookNote(7L, "Old", Instant.EPOCH, Instant.EPOCH)
        val vm = viewModel(7L)
        assertEquals("Old", vm.uiState.value.text)

        vm.onTextChange("New")
        vm.save()
        assertEquals("New", notes.getValue(7L).text)

        viewModel(7L).delete()
        assertTrue(notes.isEmpty())
    }
}
