package com.hakankuru.utep_android.features.users.data

import com.hakankuru.utep_android.features.auth.data.UserDto
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class UserRepository @Inject constructor(private val api: UsersApi) {

    suspend fun me(): Result<UserDto> =
        try {
            Result.success(api.me())
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        }
}
