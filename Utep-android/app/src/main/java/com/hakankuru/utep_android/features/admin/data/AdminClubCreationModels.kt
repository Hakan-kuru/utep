package com.hakankuru.utep_android.features.admin.data

import kotlinx.serialization.Serializable

// Backend: utep-backend/src/admin (searchUsers, createClub). Admin kulübü doğrudan açar; başkan seçilen kullanıcıdır.

@Serializable
data class AdminUserDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String? = null,
    val universityId: String,
)

@Serializable
data class AdminCreateClubRequest(
    val name: String,
    // null ise alan gönderilmez (backend isteğe bağlı kabul eder).
    val description: String? = null,
    val presidentId: String,
)

@Serializable
data class AdminCreatedClubDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val status: String,
    val universityId: String,
    val representativeId: String,
    val createdAt: String,
)
