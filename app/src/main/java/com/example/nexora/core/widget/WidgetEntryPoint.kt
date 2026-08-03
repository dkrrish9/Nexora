package com.example.nexora.core.widget

import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.dashboard.domain.repository.ProfileRepository
import com.example.nexora.features.mess.domain.repository.MessRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun academicsRepository(): AcademicsRepository
    fun messRepository(): MessRepository
    fun authRepository(): AuthRepository
    fun profileRepository(): ProfileRepository
    fun widgetPreferenceManager(): WidgetPreferenceManager
    fun userDao(): UserDao
}
