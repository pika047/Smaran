package com.smaran.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebook_notes ORDER BY updatedAt DESC, id DESC")
    fun observeAll(): Flow<List<NotebookNoteEntity>>

    @Query("SELECT * FROM notebook_notes WHERE id = :id")
    suspend fun getById(id: Long): NotebookNoteEntity?

    @Query("SELECT * FROM notebook_notes")
    suspend fun getAll(): List<NotebookNoteEntity>

    @Insert
    suspend fun insertAll(notes: List<NotebookNoteEntity>)

    @Query("DELETE FROM notebook_notes")
    suspend fun deleteAll()

    @Insert
    suspend fun insert(note: NotebookNoteEntity): Long

    @Query("UPDATE notebook_notes SET text = :text, updatedAt = :at WHERE id = :id")
    suspend fun update(id: Long, text: String, at: Instant)

    @Query("DELETE FROM notebook_notes WHERE id = :id")
    suspend fun delete(id: Long)
}
