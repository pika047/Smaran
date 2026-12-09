package com.smaran.core.data.di

import android.content.Context
import androidx.room.Room
import com.smaran.core.data.db.ALL_MIGRATIONS
import com.smaran.core.data.db.OccasionDao
import com.smaran.core.data.db.NoteDao
import com.smaran.core.data.db.NotebookDao
import com.smaran.core.data.db.SmaranDatabase
import com.smaran.core.data.repository.OfflineOccasionRepository
import com.smaran.core.data.repository.RoomBackupData
import com.smaran.core.data.repository.OfflineNoteRepository
import com.smaran.core.data.repository.OfflineNotebookRepository
import com.smaran.core.domain.backup.AccountProtectedSealer
import com.smaran.core.domain.backup.BackupLocks
import com.smaran.core.domain.backup.LocalBackupData
import com.smaran.core.domain.notebook.NotebookReader
import com.smaran.core.domain.notebook.NotebookWriter
import com.smaran.core.domain.occasion.OccasionReader
import com.smaran.core.domain.occasion.OccasionWriter
import com.smaran.core.domain.repository.NoteReader
import com.smaran.core.domain.repository.NoteWriter
import com.smaran.core.security.DatabasePassphraseProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds abstract fun bindNoteReader(impl: OfflineNoteRepository): NoteReader
    @Binds abstract fun bindNoteWriter(impl: OfflineNoteRepository): NoteWriter
    @Binds abstract fun bindNotebookReader(impl: OfflineNotebookRepository): NotebookReader
    @Binds abstract fun bindNotebookWriter(impl: OfflineNotebookRepository): NotebookWriter
    @Binds abstract fun bindOccasionReader(impl: OfflineOccasionRepository): OccasionReader
    @Binds abstract fun bindOccasionWriter(impl: OfflineOccasionRepository): OccasionWriter
    @Binds abstract fun bindLocalBackupData(impl: RoomBackupData): LocalBackupData

    companion object {
        private const val DATABASE_NAME = "smaran.db"

        @Provides
        @Singleton
        fun provideDatabase(
            @ApplicationContext context: Context,
            passphraseProvider: DatabasePassphraseProvider,
        ): SmaranDatabase {
            System.loadLibrary("sqlcipher")
            val factory = SupportOpenHelperFactory(passphraseProvider.getPassphrase())
            return Room.databaseBuilder(context, SmaranDatabase::class.java, DATABASE_NAME)
                .openHelperFactory(factory)
                .addMigrations(*ALL_MIGRATIONS)
                .build()
        }

        /** Backups rely on the person's Google account for protection, so nobody can lose them to a forgotten PIN. */
        @Provides
        fun provideBackupLocks(): BackupLocks = BackupLocks(current = AccountProtectedSealer())

        @Provides
        fun provideNoteDao(database: SmaranDatabase): NoteDao = database.noteDao()

        @Provides
        fun provideNotebookDao(database: SmaranDatabase): NotebookDao = database.notebookDao()

        @Provides
        fun provideOccasionDao(database: SmaranDatabase): OccasionDao = database.occasionDao()
    }
}
