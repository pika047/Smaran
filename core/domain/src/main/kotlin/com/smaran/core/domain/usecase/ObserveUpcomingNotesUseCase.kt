package com.smaran.core.domain.usecase

import com.smaran.core.domain.repository.NoteReader
import com.smaran.core.model.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Notes from tomorrow onwards, grouped by day in date order. Today has its own screen. */
class ObserveUpcomingNotesUseCase @Inject constructor(
    private val reader: NoteReader,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Map<LocalDate, List<Note>>> =
        clock.todayFlow()
            .flatMapLatest { today -> reader.observeNotesFrom(today.plusDays(1)) }
            .map { notes -> notes.groupBy { it.date }.toSortedMap() }
}
