package com.example.nexora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class NexoraDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
