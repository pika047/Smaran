package com.smaran.app.di

import com.smaran.app.language.AndroidAppLanguageSettings
import com.smaran.core.domain.settings.AppLanguageSettings
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class LanguageModule {
    @Binds
    abstract fun bindAppLanguageSettings(impl: AndroidAppLanguageSettings): AppLanguageSettings
}
