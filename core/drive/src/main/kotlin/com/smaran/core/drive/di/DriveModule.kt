package com.smaran.core.drive.di

import com.smaran.core.domain.backup.RemoteBackupStore
import com.smaran.core.drive.DriveAppDataStore
import com.smaran.core.drive.DriveAuthorizer
import com.smaran.core.drive.GoogleDriveAuthorizer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DriveModule {
    @Binds abstract fun bindAuthorizer(impl: GoogleDriveAuthorizer): DriveAuthorizer
    @Binds abstract fun bindBackupStore(impl: DriveAppDataStore): RemoteBackupStore
}
