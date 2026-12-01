package com.smaran.core.domain.usecase

import com.smaran.core.domain.repository.NoteReader
import com.smaran.core.model.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.Clock
import javax.inject.Inject

/** Today's notes, open ones first, moving on to the new day at midnight. Ordering is done by the data layer. */
class ObserveTodayNotesUseCase @Inject constructor(
    private val reader: NoteReader,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<Note>> = clock.todayFlow().flatMapLatest { reader.observeNotesOn(it) }
}
