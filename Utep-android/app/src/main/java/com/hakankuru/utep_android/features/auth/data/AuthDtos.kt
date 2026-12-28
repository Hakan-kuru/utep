package com.hakankuru.utep_android.features.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Mirrors backend/src/auth/auth.schemas.ts and the /users/me response shape.

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val studentNumber: String,
    val universityId: String,
    val departmentId: String,
)

@Serializable
data class LoginRequest(
    val universityId: String,
    val studentNumber: String,
    val password: String,
)

@Serializable
data class AuthResponse(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
)

// /auth/refresh ve /auth/logout gövdesi.
@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

// /auth/refresh yanıtı: kullanıcı bilgisi dönmez.
@Serializable
data class AuthTokensDto(
    val accessToken: String,
    val refreshToken: String,
)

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
    // Doğrulanmamış hesapta null. Backend yalnızca doğrulanmış tarihi döner.
    val emailVerifiedAt: String? = null,
)

@Serializable
enum class SystemRoleDto {
    @SerialName("USER") USER,
    @SerialName("ADMIN") ADMIN,
}

@Serializable
data class VerifyEmailRequest(
    val code: String,
)

@Serializable
data class ForgotPasswordRequest(
    val email: String,
)

@Serializable
data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String,
)
