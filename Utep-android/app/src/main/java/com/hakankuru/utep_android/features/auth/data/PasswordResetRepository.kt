package com.hakankuru.utep_android.features.auth.data

import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PasswordResetRepository @Inject constructor(private val api: AuthApi) {

    // Hesabın varlığı sızmasın diye sunucu her durumda 204 döner.
    suspend fun forgot(email: String): Result<Unit> = execute(
        { api.forgotPassword(ForgotPasswordRequest(email)) }
    )

    suspend fun reset(email: String, code: String, newPassword: String): Result<Unit> = execute(
        { api.resetPassword(ResetPasswordRequest(email, code, newPassword)) }
    )

    private suspend fun execute(block: suspend () -> retrofit2.Response<okhttp3.ResponseBody>): Result<Unit> = try {
        val response = block()
        if (response.isSuccessful) Result.success(Unit)
        else Result.failure(response.code().toAccountError())
    } catch (e: HttpException) {
        Result.failure(e.code().toAccountError())
    } catch (e: IOException) {
        Result.failure(AuthError.Network)
    }
}
