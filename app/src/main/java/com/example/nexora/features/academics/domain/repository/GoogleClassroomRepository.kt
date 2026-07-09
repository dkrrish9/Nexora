package com.example.nexora.features.academics.domain.repository

import com.example.nexora.features.academics.domain.model.GoogleClassroomAssignment
import com.example.nexora.features.academics.domain.model.GoogleClassroomCourse

interface GoogleClassroomRepository {
    suspend fun getCourses(accessToken: String): Result<List<GoogleClassroomCourse>>
    suspend fun getAssignments(accessToken: String, courseId: String): Result<List<GoogleClassroomAssignment>>
}
