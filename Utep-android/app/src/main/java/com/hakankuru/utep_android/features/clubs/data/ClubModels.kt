package com.hakankuru.utep_android.features.clubs.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.HttpException
import java.io.IOException

// Backend: utep-backend/src/club-applications (başvuru), src/admin (onay/red).
// Kulüp, başvuru onaylanınca açılır; başvuru ile kulüp ayrı kayıtlardır.

// description null ise alan gönderilmez (backend'de null kabul edilmez, yalnızca eksik alan).
@Serializable
data class CreateClubApplicationRequest(
    val name: String,
    val description: String? = null,
)

@Serializable
enum class ClubApplicationStatusDto {
    @SerialName("PENDING") PENDING,
    @SerialName("APPROVED") APPROVED,
    @SerialName("REJECTED") REJECTED,
}

@Serializable
data class ClubApplicationDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val status: ClubApplicationStatusDto,
    val universityId: String,
    val applicantId: String,
    val representativeId: String,
    // Yalnızca onaylanan başvuruda dolu; kulübün kimliği.
    val clubId: String? = null,
    val createdAt: String,
    val reviewedAt: String? = null,
)

sealed class ClubError : Exception() {
    /** 400: istek doğrulamadan geçmedi. */
    data class Invalid(val detail: String) : ClubError()

    /** 403: bu işlem için kulüpte yetkin yok. */
    data object Forbidden : ClubError()

    /** 404: kayıt bulunamadı. */
    data object NotFound : ClubError()

    /** 409: kayıt bu durumda değil (ör. başvuru zaten onaylanmış). */
    data object Conflict : ClubError()

    data object Network : ClubError()

    data class Unknown(val code: Int?) : ClubError()
}

// Ortak hata eşleme: repository'ler bunu kullanır.
internal suspend fun <T> clubCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: HttpException) {
        Result.failure(e.toClubError())
    } catch (e: IOException) {
        Result.failure(ClubError.Network)
    }

private fun HttpException.toClubError(): ClubError = when (code()) {
    400 -> ClubError.Invalid("Kulüp bilgileri geçersiz. Adı ve açıklamayı kontrol edin")
    403 -> ClubError.Forbidden
    404 -> ClubError.NotFound
    409 -> ClubError.Conflict
    else -> ClubError.Unknown(code())
}
