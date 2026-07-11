package com.example.nexora.features.events.di

import com.example.nexora.features.events.data.remote.FirestoreEventsDataSource
import com.example.nexora.features.events.data.repository.EventsRepositoryImpl
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EventsModule {

    @Provides
    @Singleton
    fun provideFirestoreEventsDataSource(firestore: FirebaseFirestore): FirestoreEventsDataSource {
        return FirestoreEventsDataSource(firestore)
    }

    @Provides
    @Singleton
    fun provideEventsRepository(
        impl: EventsRepositoryImpl
    ): EventsRepository = impl
}
