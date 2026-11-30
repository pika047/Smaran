package com.smaran.core.calendar.di

import com.smaran.core.calendar.AndroidOccasionCalendar
import com.smaran.core.domain.occasion.OccasionCalendar
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CalendarModule {
    @Binds abstract fun bindOccasionCalendar(impl: AndroidOccasionCalendar): OccasionCalendar
}
