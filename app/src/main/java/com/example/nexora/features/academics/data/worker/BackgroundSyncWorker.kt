package com.example.nexora.features.academics.data.worker

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.model.AssignmentStatus
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.academics.domain.repository.GoogleClassroomRepository
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.example.nexora.features.notifications.domain.model.Notification
import com.example.nexora.features.notifications.domain.model.NotificationCategory
import com.example.nexora.features.notifications.domain.model.NotificationPriority
import com.example.nexora.features.notifications.domain.model.NotificationType
import com.example.nexora.features.notifications.domain.model.TargetType
import com.example.nexora.features.notifications.domain.repository.NotificationsRepository
import com.example.nexora.features.notifications.domain.util.AlarmScheduler
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@HiltWorker
class BackgroundSyncWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val academicsRepository: AcademicsRepository,
    private val userRepository: UserRepository,
    private val googleClassroomRepository: GoogleClassroomRepository,
    private val eventsRepository: EventsRepository,
    private val clubsRepository: ClubsRepository,
    private val dashboardRepository: DashboardRepository,
    private val notificationsRepository: NotificationsRepository,
    private val alarmScheduler: AlarmScheduler,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val uid = auth.currentUser?.uid ?: return Result.success()
        return try {
            val user = userRepository.getUser(uid)
            if (user != null && user.branch.isNotEmpty() && user.semester > 0) {
                // 1. Sync Timetable Alarms
                try {
                    academicsRepository.observeTimetable(
                        branch = user.branch,
                        semester = user.semester,
                        isGlobal = false,
                        scheduleAlarms = true
                    ).first()
                } catch (e: Exception) {
                    Log.e("BackgroundSync", "Timetable sync failed", e)
                }

                // 2. Sync Google Classroom Assignments
                try {
                    val email = user.email
                    if (email.isNotEmpty()) {
                        val account = Account(email, "com.google")
                        val scopes = "oauth2:https://www.googleapis.com/auth/classroom.courses.readonly https://www.googleapis.com/auth/classroom.coursework.me"
                        val token = GoogleAuthUtil.getToken(context, account, scopes)
                        
                        val coursesResult = googleClassroomRepository.getCourses(token)
                        if (coursesResult.isSuccess) {
                            val courses = coursesResult.getOrThrow()
                            for (course in courses) {
                                val assignmentsResult = googleClassroomRepository.getAssignments(token, course.id)
                                if (assignmentsResult.isSuccess) {
                                    val assignments = assignmentsResult.getOrThrow()
                                    for (assignment in assignments) {
                                        if (assignment.status == AssignmentStatus.PENDING) {
                                            scheduleAssignmentAlarms(assignment, uid)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("BackgroundSync", "Classroom sync failed (likely needs auth)", e)
                }

                val prefs = context.getSharedPreferences("nexora_alarms", Context.MODE_PRIVATE)

                // 3. Sync Events
                try {
                    val events = eventsRepository.observeEvents().first()
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                    val now = System.currentTimeMillis()
                    for (event in events) {
                        try {
                            val dateString = "${event.startDate} ${event.startTime}"
                            val date = sdf.parse(dateString)
                            if (date != null) {
                                val eventTime = date.time
                                val triggerTime = eventTime - (30 * 60 * 1000L) // 30 mins before
                                
                                val notif = Notification(
                                    id = "event_${event.eventId}",
                                    recipientId = uid,
                                    title = "Event Starting Soon!",
                                    message = "${event.title} is starting in 30 minutes at ${event.venue}.",
                                    type = NotificationType.SYSTEM,
                                    targetType = TargetType.EVENT,
                                    targetId = event.eventId,
                                    category = NotificationCategory.EVENT,
                                    priority = NotificationPriority.HIGH,
                                    deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH
                                )

                                if (triggerTime > now) {
                                    alarmScheduler.scheduleNotification(notif, triggerTime)
                                } else if (eventTime > now) {
                                    val key = "fired_${notif.id}"
                                    if (!prefs.getBoolean(key, false)) {
                                        alarmScheduler.scheduleNotification(notif, now + 1000L)
                                        prefs.edit().putBoolean(key, true).apply()
                                    }
                                }
                            }
                        } catch (e: Exception) { }
                    }
                } catch (e: Exception) {
                    Log.e("BackgroundSync", "Events sync failed", e)
                }

                // 4. Sync Clubs (and alarms)
                try {
                    clubsRepository.syncOrganizations()
                    val orgs = clubsRepository.observeOrganizations().first()
                    val now = System.currentTimeMillis()
                    for (org in orgs) {
                        clubsRepository.syncOrgAnnouncements(org.organizationId)
                        if (org.hasChildren) {
                            clubsRepository.syncChildOrganizations(org.organizationId)
                            val children = clubsRepository.observeChildOrganizations(org.organizationId).first()
                            for (child in children) {
                                clubsRepository.syncOrgAnnouncements(child.childId)
                            }
                        }
                        if (org.recruitmentOpen && org.currentRecruitmentCycleId != null) {
                            val cycleResult = clubsRepository.getRecruitmentCycle(org.organizationId, null)
                            if (cycleResult.isSuccess) {
                                val cycle = cycleResult.getOrNull()
                                if (cycle != null && cycle.status == com.example.nexora.features.clubs.domain.model.RecruitmentStatus.OPEN && cycle.deadline != null && cycle.deadline > now) {
                                    val triggerTime = cycle.deadline - (2 * 60 * 60 * 1000L) // 2 hours before
                                    
                                    val notif = Notification(
                                        id = "club_deadline_${cycle.cycleId}",
                                        recipientId = uid,
                                        title = "Application Deadline Approaching",
                                        message = "Recruitment for ${org.name} closes in 2 hours!",
                                        type = NotificationType.SYSTEM,
                                        targetType = TargetType.CLUB,
                                        targetId = cycle.orgId,
                                        category = NotificationCategory.CLUB,
                                        priority = NotificationPriority.HIGH,
                                        deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH
                                    )

                                    if (triggerTime > now) {
                                        alarmScheduler.scheduleNotification(notif, triggerTime)
                                    } else if (cycle.deadline > now) {
                                        val key = "fired_${notif.id}"
                                        if (!prefs.getBoolean(key, false)) {
                                            alarmScheduler.scheduleNotification(notif, now + 1000L)
                                            prefs.edit().putBoolean(key, true).apply()
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("BackgroundSync", "Clubs sync failed", e)
                }

                // 5. Sync Mess Menu
                try {
                    val messMenu = dashboardRepository.observeTodayMessMenu().first()
                    val cal = Calendar.getInstance(TimeZone.getDefault())
                    val now = cal.timeInMillis

                    fun scheduleMessAlarm(type: String, items: List<String>, hourOfDay: Int, minute: Int) {
                        if (items.isNotEmpty()) {
                            val messCal = Calendar.getInstance(TimeZone.getDefault())
                            messCal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            messCal.set(Calendar.MINUTE, minute)
                            messCal.set(Calendar.SECOND, 0)
                            messCal.set(Calendar.MILLISECOND, 0)
                            
                            val triggerTime = messCal.timeInMillis - (10 * 60 * 1000L) // 10 mins before
                            
                            val notif = Notification(
                                id = "mess_${type}_${messCal.timeInMillis}",
                                recipientId = uid,
                                title = "$type is ready!",
                                message = "Menu: ${items.joinToString(", ")}",
                                type = NotificationType.SYSTEM,
                                targetType = TargetType.SYSTEM,
                                targetId = "mess_$type",
                                category = NotificationCategory.MESS,
                                priority = NotificationPriority.DEFAULT,
                                deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH
                            )

                            if (triggerTime > now) {
                                alarmScheduler.scheduleNotification(notif, triggerTime)
                            } else if (messCal.timeInMillis > now) {
                                val key = "fired_${notif.id}"
                                if (!prefs.getBoolean(key, false)) {
                                    alarmScheduler.scheduleNotification(notif, now + 1000L)
                                    prefs.edit().putBoolean(key, true).apply()
                                }
                            }
                        }
                    }

                    scheduleMessAlarm("Breakfast", messMenu.breakfast, 8, 0)
                    scheduleMessAlarm("Lunch", messMenu.lunch, 13, 0)
                    scheduleMessAlarm("Snacks", messMenu.snacks, 17, 0)
                    scheduleMessAlarm("Dinner", messMenu.dinner, 20, 0)

                } catch (e: Exception) {
                    Log.e("BackgroundSync", "Mess sync failed", e)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("BackgroundSyncWorker", "Error in background sync", e)
            Result.retry()
        }
    }

    private fun scheduleAssignmentAlarms(assignment: com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment, uid: String) {
        if (assignment.dueDate == null) return
        try {
            // dueDate is "YYYY-MM-DD"
            val parts = assignment.dueDate.split("-")
            if (parts.size == 3) {
                val cal = Calendar.getInstance(TimeZone.getDefault())
                cal.set(Calendar.YEAR, parts[0].toInt())
                cal.set(Calendar.MONTH, parts[1].toInt() - 1)
                cal.set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                
                if (assignment.dueTime != null) {
                    val timeParts = assignment.dueTime.split(":")
                    cal.set(Calendar.HOUR_OF_DAY, if (timeParts.isNotEmpty()) timeParts[0].toInt() else 23)
                    cal.set(Calendar.MINUTE, if (timeParts.size > 1) timeParts[1].toInt() else 59)
                } else {
                    cal.set(Calendar.HOUR_OF_DAY, 23)
                    cal.set(Calendar.MINUTE, 59)
                }
                
                val deadlineMillis = cal.timeInMillis
                val now = System.currentTimeMillis()
                
                // 24h alarm
                val trigger24h = deadlineMillis - (24 * 60 * 60 * 1000L)
                val notif24 = Notification(
                    id = "assign_24h_${assignment.id}",
                    recipientId = uid,
                    title = "Assignment Due Tomorrow",
                    message = "${assignment.title} is due in 24 hours.",
                    type = NotificationType.DEADLINE,
                    targetType = TargetType.ACADEMICS,
                    targetId = assignment.id,
                    category = NotificationCategory.ACADEMIC,
                    priority = NotificationPriority.HIGH,
                    deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH
                )
                if (trigger24h > now) {
                    alarmScheduler.scheduleNotification(notif24, trigger24h)
                } else if (deadlineMillis > now) {
                    val key = "fired_${notif24.id}"
                    val prefs = context.getSharedPreferences("nexora_alarms", Context.MODE_PRIVATE)
                    if (!prefs.getBoolean(key, false)) {
                        alarmScheduler.scheduleNotification(notif24, now + 1000L)
                        prefs.edit().putBoolean(key, true).apply()
                    }
                }

                // 2h alarm
                val trigger2h = deadlineMillis - (2 * 60 * 60 * 1000L)
                val notif2h = Notification(
                    id = "assign_2h_${assignment.id}",
                    recipientId = uid,
                    title = "Assignment Due Soon",
                    message = "${assignment.title} is due in 2 hours!",
                    type = NotificationType.DEADLINE,
                    targetType = TargetType.ACADEMICS,
                    targetId = assignment.id,
                    category = NotificationCategory.ACADEMIC,
                    priority = NotificationPriority.MAX,
                    deliveryType = com.example.nexora.features.notifications.domain.model.DeliveryType.BOTH
                )
                if (trigger2h > now) {
                    alarmScheduler.scheduleNotification(notif2h, trigger2h)
                } else if (deadlineMillis > now) {
                    val key = "fired_${notif2h.id}"
                    val prefs = context.getSharedPreferences("nexora_alarms", Context.MODE_PRIVATE)
                    if (!prefs.getBoolean(key, false)) {
                        alarmScheduler.scheduleNotification(notif2h, now + 1000L)
                        prefs.edit().putBoolean(key, true).apply()
                    }
                }
            }
        } catch (e: Exception) { }
    }
}
