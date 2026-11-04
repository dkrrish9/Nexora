package com.example.nexora.features.academics.data.repository

import com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment
import com.example.nexora.features.academics.domain.model.GoogleClassroomCourse
import com.example.nexora.features.academics.domain.repository.GoogleClassroomRepository
import kotlinx.coroutines.Dispatchers
import com.example.nexora.features.academics.domain.model.AssignmentStatus
import kotlinx.coroutines.async
import java.util.Calendar
import java.util.TimeZone
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleClassroomRepositoryImpl @Inject constructor(
    private val apiService: ClassroomApiService
) : GoogleClassroomRepository {

    override suspend fun getCourses(accessToken: String): Result<List<GoogleClassroomCourse>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCourses("Bearer $accessToken")
            val courses = response.courses?.map { dto ->
                GoogleClassroomCourse(
                    id = dto.id,
                    name = dto.name,
                    descriptionHeading = dto.descriptionHeading, 
                    courseState = dto.courseState,
                    alternateLink = dto.alternateLink
                )
            } ?: emptyList()
            Result.success(courses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAssignments(accessToken: String, courseId: String): Result<List<GoogleClassroomAssignment>> = withContext(Dispatchers.IO) {
        try {
            val bearer = "Bearer $accessToken"
            
            // Fetch courseWork and submissions concurrently
            val courseWorkDeferred = async { apiService.getCourseWork(courseId, bearer) }
            val submissionsDeferred = async { apiService.getStudentSubmissions(courseId, bearer) }
            
            val courseWorkResponse = courseWorkDeferred.await()
            val submissionsResponse = submissionsDeferred.await()
            
            val submissionsMap = submissionsResponse.studentSubmissions?.associateBy { it.courseWorkId } ?: emptyMap()
            val now = Calendar.getInstance(TimeZone.getTimeZone("UTC")).timeInMillis
            
            val assignments = courseWorkResponse.courseWork?.map { dto ->
                val dateStr = dto.dueDate?.let { String.format("%04d-%02d-%02d", it.year, it.month, it.day) }
                val timeStr = dto.dueTime?.let { String.format("%02d:%02d", it.hours ?: 0, it.minutes ?: 0) }
                
                var isPastDeadline = false
                if (dto.dueDate != null) {
                    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                    cal.set(dto.dueDate.year, dto.dueDate.month - 1, dto.dueDate.day, dto.dueTime?.hours ?: 23, dto.dueTime?.minutes ?: 59, 59)
                    isPastDeadline = cal.timeInMillis < now
                }
                
                val submission = submissionsMap[dto.id]
                val status = when {
                    submission == null -> if (isPastDeadline) AssignmentStatus.MISSED else AssignmentStatus.PENDING
                    submission.state == "RETURNED" -> AssignmentStatus.GRADED
                    submission.state == "TURNED_IN" -> if (submission.late == true) AssignmentStatus.TURNED_IN_LATE else AssignmentStatus.COMPLETED
                    else -> if (isPastDeadline) AssignmentStatus.MISSED else AssignmentStatus.PENDING
                }
                
                GoogleClassroomAssignment(
                    id = dto.id,
                    courseId = dto.courseId,
                    title = dto.title,
                    description = dto.description,
                    state = dto.state,
                    alternateLink = dto.alternateLink,
                    creationTime = dto.creationTime,
                    updateTime = dto.updateTime,
                    dueDate = dateStr,
                    dueTime = timeStr,
                    status = status
                )
            } ?: emptyList()
            Result.success(assignments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
