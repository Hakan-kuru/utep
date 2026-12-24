package com.hakankuru.utep_android.features.events.data

import com.hakankuru.utep_android.features.clubs.data.clubCall
import javax.inject.Inject

class EventsRepository @Inject constructor(private val api: EventsApi) {

    suspend fun upcoming(limit: Int = 50): Result<List<EventDto>> =
        clubCall { api.list(upcoming = true, limit = limit) }

    suspend fun detail(eventId: String): Result<EventDto> =
        clubCall { api.detail(eventId) }
}
