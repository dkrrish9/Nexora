package com.example.nexora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import com.example.nexora.features.academics.data.local.entities.AssignmentEntity
import com.example.nexora.features.academics.data.local.entities.AttendanceEntity
import com.example.nexora.features.academics.data.local.entities.ExamScheduleEntity
import com.example.nexora.features.academics.data.local.entities.GradeEntity
import com.example.nexora.features.academics.data.local.entities.SubjectEntity
import com.example.nexora.features.academics.data.local.entities.TimetableEntity
import com.example.nexora.features.academics.data.local.AcademicsDao

@Database(
    entities = [
        UserEntity::class,
        TimetableEntity::class,
        AttendanceEntity::class,
        AssignmentEntity::class,
        SubjectEntity::class,
        ExamScheduleEntity::class,
        GradeEntity::class,
        com.example.nexora.features.document.data.local.DocumentEntity::class,
        com.example.nexora.features.academics.data.local.entities.PersonalActivityEntity::class,
        com.example.nexora.features.academics.data.local.entities.PersonalAttendanceRecordEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class NexoraDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun academicsDao(): AcademicsDao
    abstract fun documentDao(): com.example.nexora.features.document.data.local.DocumentDao
    abstract fun personalAttendanceDao(): com.example.nexora.features.academics.data.local.PersonalAttendanceDao
}
