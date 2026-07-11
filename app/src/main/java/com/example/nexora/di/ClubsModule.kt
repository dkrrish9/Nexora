package com.example.nexora.di

import com.example.nexora.features.clubs.data.repository.ClubsRepositoryImpl
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ClubsModule {

    @Binds
    @Singleton
    abstract fun bindClubsRepository(
        clubsRepositoryImpl: ClubsRepositoryImpl
    ): ClubsRepository
}
