package com.hakankuru.utep_android.features.clubs.data

import kotlinx.serialization.Serializable

// Backend: PATCH /clubs/:clubId (updateClubSchema). Yalnızca gönderilen alan değişir; ad en az 2, en çok 120 karakter.
@Serializable
data class UpdateClubRequest(
    val name: String? = null,
    val description: String? = null,
)

// Backend yanıtı: kulübün genel bilgisi (publicClubSelect).
@Serializable
data class ClubInfoDto(
    val id: String,
    val name: String,
    val description: String? = null,
)
