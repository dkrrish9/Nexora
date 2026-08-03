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
        com.example.nexora.features.academics.data.local.entities.PersonalAttendanceRecordEntity::class,
        com.example.nexora.features.resources.data.local.ResourceEntity::class,
        com.example.nexora.features.resources.data.local.DownloadEntity::class,
        com.example.nexora.features.resources.data.local.FavoriteEntity::class,
        com.example.nexora.features.mess.data.local.MealEntity::class,
        com.example.nexora.features.mess.data.local.TimingEntity::class,
        com.example.nexora.features.mess.data.local.AnnouncementEntity::class,
        com.example.nexora.features.events.data.local.entities.EventEntity::class,
        com.example.nexora.features.events.data.local.entities.EventRegistrationEntity::class,
        com.example.nexora.features.events.data.local.entities.SavedEventEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrganizationEntity::class,
        com.example.nexora.features.clubs.data.local.entities.ChildOrganizationEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgAnnouncementEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgDiscussionEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgGalleryMediaEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgProjectEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgResourceEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgWallOfFameEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgMemberEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgApplicationEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgTaskEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgAttendanceSessionEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgAttendanceRecordEntity::class,
        com.example.nexora.features.clubs.data.local.entities.OrgContributionEntity::class,
        com.example.nexora.features.community.data.local.entities.DiscussionEntity::class,
        com.example.nexora.features.community.data.local.entities.CommentEntity::class,
        com.example.nexora.features.community.data.local.entities.LostFoundEntity::class,
        com.example.nexora.features.community.data.local.entities.TeamEntity::class,
        com.example.nexora.features.community.data.local.entities.MarketplaceEntity::class,
        com.example.nexora.features.community.data.local.entities.NotificationEntity::class,
        com.example.nexora.features.community.data.local.entities.ReportEntity::class,
        com.example.nexora.features.calendar.data.local.entities.HolidayEntity::class,
        com.example.nexora.features.calendar.data.local.entities.PersonalTaskEntity::class,
        com.example.nexora.features.search.data.local.SearchHistoryEntity::class,
        com.example.nexora.features.dashboard.data.local.SkillEntity::class,
        com.example.nexora.features.dashboard.data.local.AchievementEntity::class,
        com.example.nexora.features.dashboard.data.local.RoleRequestEntity::class,
        com.example.nexora.features.dashboard.data.local.PrivacySettingsEntity::class,
        com.example.nexora.features.dashboard.data.local.NotificationPreferencesEntity::class,
        com.example.nexora.features.dashboard.data.local.LinkedAccountsEntity::class,
        PendingSyncEntity::class
    ],
    version = 19,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class NexoraDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun academicsDao(): AcademicsDao
    abstract fun documentDao(): com.example.nexora.features.document.data.local.DocumentDao
    abstract fun personalAttendanceDao(): com.example.nexora.features.academics.data.local.PersonalAttendanceDao
    abstract fun resourceDao(): com.example.nexora.features.resources.data.local.ResourceDao
    abstract fun messDao(): com.example.nexora.features.mess.data.local.MessDao
    abstract fun eventsDao(): com.example.nexora.features.events.data.local.dao.EventsDao
    abstract fun clubsDao(): com.example.nexora.features.clubs.data.local.dao.ClubsDao
    abstract fun communityDao(): com.example.nexora.features.community.data.local.dao.CommunityDao
    abstract fun calendarDao(): com.example.nexora.features.calendar.data.local.dao.CalendarDao
    abstract fun searchHistoryDao(): com.example.nexora.features.search.data.local.SearchHistoryDao
    abstract fun profileDao(): com.example.nexora.features.dashboard.data.local.ProfileDao
    abstract fun pendingSyncDao(): PendingSyncDao
}
