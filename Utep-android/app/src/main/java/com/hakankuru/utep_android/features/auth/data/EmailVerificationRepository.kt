package com.hakankuru.utep_android.features.auth.data

import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class EmailVerificationRepository @Inject constructor(private val api: EmailVerificationApi) {

    // 204 döner: kod e-postaya gönderildi (ya da hesap zaten doğrulanmış).
    suspend fun requestCode(): Result<Unit> = try {
        val response = api.request()
        if (response.isSuccessful) Result.success(Unit)
        else Result.failure(response.code().toAccountError())
    } catch (e: HttpException) {
        Result.failure(e.code().toAccountError())
    } catch (e: IOException) {
        Result.failure(AuthError.Network)
    }

    suspend fun confirm(code: String): Result<UserDto> = try {
        Result.success(api.confirm(VerifyEmailRequest(code)))
    } catch (e: HttpException) {
        Result.failure(e.code().toAccountError())
    } catch (e: IOException) {
        Result.failure(AuthError.Network)
    }
}

// Ortak hata eşlemesi: doğrulama ve sıfırlama uçları aynı durum kodlarını kullanır.
internal fun Int.toAccountError(): AuthError = when (this) {
    400 -> AuthError.Invalid("Kod geçersiz veya süresi dolmuş")
    429 -> AuthError.TooManyRequests
    503 -> AuthError.Invalid("E-posta gönderilemedi, lütfen tekrar deneyin")
    else -> AuthError.Unknown(this)
}
