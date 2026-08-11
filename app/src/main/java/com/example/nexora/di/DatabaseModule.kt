package com.example.nexora.di

import android.content.Context
import androidx.room.Room
import com.example.nexora.data.local.NexoraDatabase
import com.example.nexora.data.local.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nexora.data.local.PendingSyncDao

val MIGRATION_18_19 = object : Migration(18, 19) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `pending_sync_actions` (
                `id` TEXT NOT NULL, 
                `actionType` TEXT NOT NULL, 
                `serializedData` TEXT NOT NULL, 
                `createdAt` INTEGER NOT NULL, 
                PRIMARY KEY(`id`)
            )
        """.trimIndent())
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideNexoraDatabase(@ApplicationContext context: Context): NexoraDatabase =
        Room.databaseBuilder(
            context,
            NexoraDatabase::class.java,
            "nexora_db"
        )
        .addMigrations(MIGRATION_18_19)
        .fallbackToDestructiveMigration()
        .build()


    @Provides
    @Singleton
    fun provideUserDao(database: NexoraDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideAcademicsDao(database: NexoraDatabase) = database.academicsDao()

    @Provides
    @Singleton
    fun provideDocumentDao(database: NexoraDatabase) = database.documentDao()

    @Provides
    @Singleton
    fun providePersonalAttendanceDao(database: NexoraDatabase) = database.personalAttendanceDao()

    @Provides
    @Singleton
    fun provideResourceDao(database: NexoraDatabase) = database.resourceDao()

    @Provides
    @Singleton
    fun provideMessDao(database: NexoraDatabase) = database.messDao()

    @Provides
    @Singleton
    fun provideEventsDao(database: NexoraDatabase) = database.eventsDao()

    @Provides
    @Singleton
    fun provideCalendarDao(database: NexoraDatabase): com.example.nexora.features.calendar.data.local.dao.CalendarDao =
        database.calendarDao()

    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: NexoraDatabase): com.example.nexora.features.search.data.local.SearchHistoryDao =
        database.searchHistoryDao()

    @Provides
    @Singleton
    fun provideProfileDao(database: NexoraDatabase): com.example.nexora.features.dashboard.data.local.ProfileDao =
        database.profileDao()

    @Provides
    @Singleton
    fun providePendingSyncDao(database: NexoraDatabase): PendingSyncDao =
        database.pendingSyncDao()

    @Provides
    @Singleton
    fun provideWeatherCacheDao(database: NexoraDatabase): com.example.nexora.features.weather.data.local.WeatherCacheDao =
        database.weatherCacheDao()
}
