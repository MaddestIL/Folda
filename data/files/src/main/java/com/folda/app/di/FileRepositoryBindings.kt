package com.folda.app.di

import com.folda.app.data.files.AndroidFileRepository
import com.folda.app.data.files.FileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class FileRepositoryBindings {
    @Binds
    @Singleton
    internal abstract fun bindFileRepository(implementation: AndroidFileRepository): FileRepository
}
