package com.smaran.core.calendar.di

import com.smaran.core.calendar.AndroidBirthdayCalendar
import com.smaran.core.domain.birthday.BirthdayCalendar
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CalendarModule {
    @Binds abstract fun bindBirthdayCalendar(impl: AndroidBirthdayCalendar): BirthdayCalendar
}
