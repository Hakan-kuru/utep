package com.hakankuru.utep_android.features.admin.data

import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.PresidencyStatusDto
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AdminPresidencyRepositoryTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun repository() = AdminPresidencyRepository(server.retrofit().create(AdminApi::class.java))

    @Test
    fun `pending transfers are decoded with club and people`() = runBlocking {
        server.enqueue(
            jsonResponse(
                """
                [{
                  "id": "t-1", "status": "PENDING", "createdAt": "2026-12-01T00:00:00.000Z",
                  "club": {"id":"c-1","name":"Satranç"},
                  "requestedBy": {"id":"u-1","firstName":"Ali","lastName":"Veli"},
                  "candidate": {"id":"u-2","firstName":"Ayşe","lastName":"Kaya"}
                }]
                """.trimIndent()
            )
        )

        val list = repository().pending().getOrThrow()

        assertEquals(1, list.size)
        assertEquals("Satranç", list[0].club.name)
        assertEquals(PresidencyStatusDto.PENDING, list[0].status)
        assertEquals("/admin/presidency-transfers", server.takeRequest().path)
    }

    @Test
    fun `approve posts to the approve endpoint`() = runBlocking {
        server.enqueue(
            jsonResponse(
                """{"id":"t-1","clubId":"c-1","requestedById":"u-1","candidateId":"u-2","status":"APPROVED","createdAt":"2026-12-01T00:00:00.000Z"}"""
            )
        )

        val result = repository().approve("t-1")

        assertEquals(PresidencyStatusDto.APPROVED, result.getOrNull()?.status)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/admin/presidency-transfers/t-1/approve", request.path)
    }

    @Test
    fun `approval conflict maps to the Conflict error`() = runBlocking {
        server.enqueue(jsonResponse("{}", 409))

        val result = repository().approve("t-1")

        assertTrue(result.exceptionOrNull() == ClubError.Conflict)
    }
}
