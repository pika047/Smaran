package com.smaran.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.smaran.core.model.NotebookNote
import java.time.Instant

@Entity(tableName = "notebook_notes", indices = [Index("updatedAt")])
data class NotebookNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)

fun NotebookNoteEntity.toModel() = NotebookNote(id, text, createdAt, updatedAt)
