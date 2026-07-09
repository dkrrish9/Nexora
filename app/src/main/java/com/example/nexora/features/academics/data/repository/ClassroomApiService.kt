package com.example.nexora.features.academics.data.repository

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface ClassroomApiService {
    @GET("v1/courses")
    suspend fun getCourses(
        @Header("Authorization") authHeader: String,
        @Query("courseStates") courseStates: String = "ACTIVE"
    ): CoursesResponse

    @GET("v1/courses/{courseId}/courseWork")
    suspend fun getCourseWork(
        @Path("courseId") courseId: String,
        @Header("Authorization") authHeader: String
    ): CourseWorkResponse
}

data class CoursesResponse(
    val courses: List<CourseDto>?
)

data class CourseDto(
    val id: String,
    val name: String,
    val descriptionHeading: String?,
    val courseState: String,
    val alternateLink: String
)

data class CourseWorkResponse(
    val courseWork: List<CourseWorkDto>?
)

data class CourseWorkDto(
    val id: String,
    val courseId: String,
    val title: String,
    val description: String?,
    val state: String,
    val alternateLink: String,
    val creationTime: String,
    val updateTime: String,
    val dueDate: DueDateDto?
)

data class DueDateDto(
    val year: Int,
    val month: Int,
    val day: Int
)
