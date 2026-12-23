package com.hakankuru.utep_android.features.universities.data

import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class UniversityRepository @Inject constructor(private val api: UniversityApi) {

    suspend fun list(): Result<List<UniversitySummaryDto>> = call { api.list() }

    suspend fun tree(universityId: String): Result<UniversityTreeDto> = call { api.tree(universityId) }

    // runCatching iptal (CancellationException) sinyalini de yutar; bu yüzden açık try/catch kullanılır.
    private suspend fun <T> call(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: HttpException) {
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        }
}
