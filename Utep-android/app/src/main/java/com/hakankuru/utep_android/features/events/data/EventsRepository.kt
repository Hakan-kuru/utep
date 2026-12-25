package com.hakankuru.utep_android.features.events.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class EventsRepository @Inject constructor(private val api: EventsApi) {

    suspend fun upcoming(limit: Int = 50): Result<List<EventDto>> =
        clubCall { api.list(upcoming = true, limit = limit) }

    suspend fun detail(eventId: String): Result<EventDto> =
        clubCall { api.detail(eventId) }

    suspend fun forClub(clubId: String): Result<List<EventDto>> =
        clubCall { api.listForClub(clubId = clubId, limit = 100) }

    suspend fun create(clubId: String, request: CreateEventRequest): Result<EventDto> =
        clubCall { api.create(clubId, request) }
}
