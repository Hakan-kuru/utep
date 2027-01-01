package com.hakankuru.utep_android.features.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Backend sözleşmesi: GET /users/me, POST /users/me. Kimlik bilgisi Firebase'de tutulur.

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String,
    val systemRole: SystemRoleDto,
    val universityId: String,
    val departmentId: String,
    val createdAt: String,
    // Doğrulanmamış hesapta null.
    val emailVerifiedAt: String? = null,
)

// POST /users/me: Firebase'de hesap açıldıktan sonra yerel profil. E-posta token'dan alınır.
@Serializable
data class CreateProfileRequest(
    val universityId: String,
    val departmentId: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String,
)

@Serializable
enum class SystemRoleDto {
    @SerialName("USER") USER,
    @SerialName("ADMIN") ADMIN,
}
