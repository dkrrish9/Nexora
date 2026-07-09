package com.example.nexora.features.academics.data.repository

import com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment
import com.example.nexora.features.academics.domain.model.GoogleClassroomCourse
import com.example.nexora.features.academics.domain.repository.GoogleClassroomRepository
import kotlinx.coroutines.Dispatchers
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
            val response = apiService.getCourseWork(courseId, "Bearer $accessToken")
            val assignments = response.courseWork?.map { dto ->
                val dateStr = dto.dueDate?.let { String.format("%04d-%02d-%02d", it.year, it.month, it.day) }
                GoogleClassroomAssignment(
                    id = dto.id,
                    courseId = dto.courseId,
                    title = dto.title,
                    description = dto.description,
                    state = dto.state,
                    alternateLink = dto.alternateLink,
                    creationTime = dto.creationTime,
                    updateTime = dto.updateTime,
                    dueDate = dateStr
                )
            } ?: emptyList()
            Result.success(assignments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
