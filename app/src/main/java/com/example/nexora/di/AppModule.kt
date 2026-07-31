package com.example.nexora.di

import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.data.repository.AuthRepositoryImpl
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.data.repository.UserRepositoryImpl
import com.example.nexora.features.academics.data.repository.PersonalAttendanceRepositoryImpl
import com.example.nexora.features.academics.domain.repository.PersonalAttendanceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindPersonalAttendanceRepository(
        impl: PersonalAttendanceRepositoryImpl
    ): PersonalAttendanceRepository

    @Binds
    @Singleton
    abstract fun bindDocumentRepository(
        impl: com.example.nexora.features.document.data.repository.DocumentRepositoryImpl
    ): com.example.nexora.features.document.domain.repository.DocumentRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: com.example.nexora.features.dashboard.data.repository.ProfileRepositoryImpl
    ): com.example.nexora.features.dashboard.domain.repository.ProfileRepository
}
