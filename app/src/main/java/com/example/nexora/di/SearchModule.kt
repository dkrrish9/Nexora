package com.example.nexora.di

import com.example.nexora.features.search.data.repository.UniversalSearchRepositoryImpl
import com.example.nexora.features.search.domain.repository.UniversalSearchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {

    @Binds
    @Singleton
    abstract fun bindUniversalSearchRepository(
        impl: UniversalSearchRepositoryImpl
    ): UniversalSearchRepository
}
