package com.hakankuru.utep_android.features.auth.data

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.FirebaseNetworkException
import com.hakankuru.utep_android.core.auth.FirebaseAuthGateway
import com.hakankuru.utep_android.features.users.data.UsersApi
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

sealed class AuthError : Exception() {
    /** 400: validasyon veya bölümün üniversiteye ait olmaması. */
    data class Invalid(val detail: String) : AuthError()

    /** Firebase: e-posta/şifre yanlış veya hesap yok. */
    data object InvalidCredentials : AuthError()

    /** E-posta zaten kayıtlı (Firebase) ya da öğrenci numarası/hesap profili çakışıyor (409). */
    data object AlreadyRegistered : AuthError()

    /** Çok fazla deneme (Firebase veya backend). */
    data object TooManyRequests : AuthError()

    data object Network : AuthError()

    data class Unknown(val code: Int?) : AuthError()
}

// Giriş, kayıt ve hesap işlemleri. Kimlik işlemleri Firebase'de, profil backend'dedir.
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuthGateway,
    private val users: UsersApi,
) {

    suspend fun signIn(email: String, password: String): Result<Unit> =
        guard { auth.signIn(email, password) }

    // Firebase hesabı açılır, sonra profil oluşturulur. Profil başarısızsa Firebase hesabı silinir;
    // böylece profili olmayan yarım bir hesap kalmaz.
    suspend fun register(email: String, password: String, profile: CreateProfileRequest): Result<UserDto> {
        guard { auth.signUp(email, password) }.onFailure { return Result.failure(it) }
        return try {
            Result.success(users.createProfile(profile))
        } catch (e: HttpException) {
            rollback()
            Result.failure(e.code().toProfileError())
        } catch (e: IOException) {
            rollback()
            Result.failure(AuthError.Network)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> =
        guard { auth.sendPasswordReset(email) }

    suspend fun sendVerificationEmail(): Result<Unit> =
        guard { auth.sendVerificationEmail() }

    // Firebase'de doğrulama durumunu yeniler; doğrulandıysa true döner.
    suspend fun refreshVerification(): Result<Boolean> =
        guard {
            auth.reload()
            auth.isEmailVerified
        }

    private suspend fun rollback() {
        runCatching { auth.deleteAccount() }
    }

    private suspend fun <T> guard(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: FirebaseAuthException) {
            Result.failure(e.toAuthError())
        } catch (e: FirebaseNetworkException) {
            Result.failure(AuthError.Network)
        } catch (e: FirebaseException) {
            Result.failure(AuthError.Unknown(null))
        } catch (e: IOException) {
            Result.failure(AuthError.Network)
        }

    private fun FirebaseAuthException.toAuthError(): AuthError = when (errorCode) {
        "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_EMAIL" ->
            AuthError.InvalidCredentials
        "ERROR_EMAIL_ALREADY_IN_USE" -> AuthError.AlreadyRegistered
        "ERROR_WEAK_PASSWORD" -> AuthError.Invalid("Şifre en az 8 karakter, bir harf ve bir rakam içermeli")
        "ERROR_TOO_MANY_REQUESTS" -> AuthError.TooManyRequests
        "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.Network
        else -> AuthError.Unknown(null)
    }

    private fun Int.toProfileError(): AuthError = when (this) {
        400 -> AuthError.Invalid("Bilgiler geçersiz. Bölümün seçilen üniversiteye ait olduğundan emin olun.")
        409 -> AuthError.AlreadyRegistered
        else -> AuthError.Unknown(this)
    }
}
