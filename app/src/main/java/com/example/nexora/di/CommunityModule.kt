package com.example.nexora.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.nexora.data.local.NexoraDatabase
import com.example.nexora.features.community.data.local.dao.CommunityDao
import com.example.nexora.features.community.data.repository.CommunityRepositoryImpl
import com.example.nexora.features.community.domain.repository.CommunityRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CommunityModule {

    @Binds
    @Singleton
    abstract fun bindCommunityRepository(
        impl: CommunityRepositoryImpl
    ): CommunityRepository

    companion object {
        @Provides
        @Singleton
        fun provideCommunityDao(database: NexoraDatabase): CommunityDao =
            database.communityDao()
    }
}
