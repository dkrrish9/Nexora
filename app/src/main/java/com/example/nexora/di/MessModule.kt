package com.example.nexora.di

import com.example.nexora.features.mess.data.repository.MessRepositoryImpl
import com.example.nexora.features.mess.domain.repository.MessRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MessModule {

    @Binds
    @Singleton
    abstract fun bindMessRepository(
        messRepositoryImpl: MessRepositoryImpl
    ): MessRepository
}
