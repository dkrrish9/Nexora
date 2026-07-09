package com.example.nexora.di

import com.example.nexora.features.academics.data.repository.AcademicsRepositoryImpl
import com.example.nexora.features.academics.data.repository.GoogleClassroomRepositoryImpl
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.academics.domain.repository.GoogleClassroomRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AcademicsModule {

    @Binds
    abstract fun bindAcademicsRepository(
        academicsRepositoryImpl: AcademicsRepositoryImpl
    ): AcademicsRepository

    @Binds
    abstract fun bindGoogleClassroomRepository(
        googleClassroomRepositoryImpl: GoogleClassroomRepositoryImpl
    ): GoogleClassroomRepository
}
