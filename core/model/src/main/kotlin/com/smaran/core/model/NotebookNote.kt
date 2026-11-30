package com.smaran.core.model

import java.time.Instant

/** A plain note in the Notes section: just text, with no date or reminder. */
data class NotebookNote(
    val id: Long,
    val text: String,
    val createdAt: Instant,
    val updatedAt: Instant,
)
