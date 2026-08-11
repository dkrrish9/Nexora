package com.example.nexora.features.dashboard.di

import com.example.nexora.features.dashboard.data.repository.DashboardRepositoryImpl
import com.example.nexora.features.dashboard.data.repository.FeedbackRepositoryImpl
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.features.dashboard.domain.repository.FeedbackRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DashboardModule {

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(
        dashboardRepositoryImpl: DashboardRepositoryImpl
    ): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindFeedbackRepository(
        feedbackRepositoryImpl: FeedbackRepositoryImpl
    ): FeedbackRepository
}
