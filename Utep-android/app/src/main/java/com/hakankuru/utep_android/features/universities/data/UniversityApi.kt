package com.hakankuru.utep_android.features.universities.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

// Backend: src/universities/universities.controller.ts
interface UniversityApi {

    @GET("universities")
    suspend fun list(): List<UniversitySummaryDto>

    @GET("universities/{universityId}")
    suspend fun tree(@Path("universityId") universityId: String): UniversityTreeDto
}

@Serializable
data class UniversitySummaryDto(
    val id: String,
    val name: String,
)

@Serializable
data class UniversityTreeDto(
    val id: String,
    val name: String,
    val faculties: List<FacultyDto>,
)

@Serializable
data class FacultyDto(
    val id: String,
    val name: String,
    val departments: List<DepartmentDto>,
)

@Serializable
data class DepartmentDto(
    val id: String,
    val name: String,
)
