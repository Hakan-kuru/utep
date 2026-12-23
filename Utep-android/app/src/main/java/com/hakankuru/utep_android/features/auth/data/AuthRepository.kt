package com.hakankuru.utep_android.features.auth.data

import com.hakankuru.utep_android.core.network.TokenRefresher
import com.hakankuru.utep_android.core.session.TokenPair
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

sealed class AuthError : Exception() {
    /** 400: validasyon veya bölümün üniversiteye ait olmaması. */
    data class Invalid(val detail: String) : AuthError()

    /** 401: yanlış üniversite / öğrenci numarası / şifre kombinasyonu. */
    data object InvalidCredentials : AuthError()

    /** 409: e-posta veya öğrenci numarası zaten kayıtlı. */
    data object AlreadyRegistered : AuthError()

    /** 429: auth uçlarında dakikada 20 istek sınırı aşıldı. */
    data object TooManyRequests : AuthError()

    data object Network : AuthError()

    data class Unknown(val code: Int?) : AuthError()
}

class AuthRepository @Inject constructor(private val api: AuthApi) {

    suspend fun register(request: RegisterRequest): Result<AuthResponse> =
        call { api.register(request) }

    suspend fun login(request: LoginRequest): Result<AuthResponse> =
        call { api.login(request) }

    // Sunucu tarafında refresh token'ı iptal eder. Yerel oturum bundan bağımsız temizlenir.
    suspend fun logout(refreshToken: String): Result<Unit> =
        try {
            val response = api.logout(RefreshRequest(refreshToken))
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(AuthError.Unknown(response.code()))
        } catch (e: IOException) {
            Result.failure(AuthError.Network)
        }

    private suspend fun call(block: suspend () -> AuthResponse): Result<AuthResponse> =
        try {
            Result.success(block())
        } catch (e: HttpException) {
            Result.failure(e.toAuthError())
        } catch (e: IOException) {
            Result.failure(AuthError.Network)
        }

    private fun HttpException.toAuthError(): AuthError = when (code()) {
        400 -> AuthError.Invalid(
            "Bilgiler geçersiz. Bölümün seçilen üniversiteye ait olduğundan emin olun."
        )
        401 -> AuthError.InvalidCredentials
        409 -> AuthError.AlreadyRegistered
        429 -> AuthError.TooManyRequests
        else -> AuthError.Unknown(code())
    }
}

// TokenAuthenticator için yenileme: /auth/refresh çağrısını senkron yapar.
class AuthTokenRefresher @Inject constructor(private val api: AuthApi) : TokenRefresher {

    override fun refresh(refreshToken: String): TokenPair? {
        val response = api.refresh(RefreshRequest(refreshToken)).execute()
        if (response.isSuccessful) {
            val body = response.body() ?: throw IOException("Boş yenileme yanıtı")
            return TokenPair(accessToken = body.accessToken, refreshToken = body.refreshToken)
        }
        // 401: refresh token geçersiz veya yeniden kullanıldı (sunucu tüm oturumları iptal etmiş olur).
        if (response.code() == 401) return null
        throw IOException("Oturum yenilenemedi (HTTP ${response.code()})")
    }
}
