package com.hakankuru.utep_android.features.admin.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Yetkili uç: yalnızca ADMIN rolü (backend RolesGuard). AuthedRetrofit ile kullanılır.
interface AdminApi {

    // status null ise tüm başvurular listelenir; Retrofit null query parametresini göndermez.
    @GET("admin/club-applications")
    suspend fun listClubApplications(@Query("status") status: String? = null): List<AdminClubApplicationDto>

    @POST("admin/club-applications/{applicationId}/approve")
    suspend fun approveClubApplication(@Path("applicationId") applicationId: String): ClubApplicationDecisionDto

    @POST("admin/club-applications/{applicationId}/reject")
    suspend fun rejectClubApplication(@Path("applicationId") applicationId: String): ClubApplicationDecisionDto

    @GET("admin/presidency-transfers")
    suspend fun listPresidencyTransfers(): List<AdminPresidencyTransferDto>

    @POST("admin/presidency-transfers/{transferId}/approve")
    suspend fun approvePresidencyTransfer(@Path("transferId") transferId: String): com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto

    @POST("admin/presidency-transfers/{transferId}/reject")
    suspend fun rejectPresidencyTransfer(@Path("transferId") transferId: String): com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto

    @GET("admin/users")
    suspend fun searchUsers(@Query("q") query: String): List<AdminUserDto>

    @POST("admin/clubs")
    suspend fun createClub(@Body request: AdminCreateClubRequest): AdminCreatedClubDto
}
