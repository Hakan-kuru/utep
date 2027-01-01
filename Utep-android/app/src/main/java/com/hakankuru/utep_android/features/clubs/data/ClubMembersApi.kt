package com.hakankuru.utep_android.features.clubs.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Yetkili uç: AuthedRetrofit ile kullanılır.
interface ClubMembersApi {

    @GET("me/managed-clubs")
    suspend fun managedClubs(): List<ManagedClubDto>

    @GET("clubs/{clubId}/members")
    suspend fun members(@Path("clubId") clubId: String): List<ClubMemberDto>

    @GET("clubs/{clubId}/member-candidates")
    suspend fun candidates(
        @Path("clubId") clubId: String,
        @Query("q") query: String,
    ): List<MemberCandidateDto>

    @PATCH("clubs/{clubId}")
    suspend fun updateInfo(
        @Path("clubId") clubId: String,
        @Body request: UpdateClubRequest,
    ): ClubInfoDto

    // Yanıt gövdesi kullanılmaz: liste yeniden yüklenir.
    @POST("clubs/{clubId}/members")
    suspend fun addMember(
        @Path("clubId") clubId: String,
        @Body request: AddMemberRequest,
    )

    @DELETE("clubs/{clubId}/members/{userId}")
    suspend fun removeMember(
        @Path("clubId") clubId: String,
        @Path("userId") userId: String,
    )
}
