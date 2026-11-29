package com.smaran.core.domain.usecase

import com.smaran.core.domain.repository.NoteReader
import com.smaran.core.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Notes from tomorrow onwards, grouped by day in date order. Today has its own screen. */
class ObserveUpcomingNotesUseCase @Inject constructor(
    private val reader: NoteReader,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<Map<LocalDate, List<Note>>> =
        reader.observeNotesFrom(LocalDate.now(clock).plusDays(1))
            .map { notes -> notes.groupBy { it.date }.toSortedMap() }
}
