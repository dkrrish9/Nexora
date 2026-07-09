package com.example.nexora.di

import com.example.nexora.features.resources.data.repository.DownloadRepositoryImpl
import com.example.nexora.features.resources.data.repository.ResourceRepositoryImpl
import com.example.nexora.features.resources.domain.repository.DownloadRepository
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ResourcesModule {

    @Binds
    abstract fun bindResourceRepository(
        resourceRepositoryImpl: ResourceRepositoryImpl
    ): ResourceRepository

    @Binds
    abstract fun bindDownloadRepository(
        downloadRepositoryImpl: DownloadRepositoryImpl
    ): DownloadRepository
}
