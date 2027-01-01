package com.hakankuru.utep_android.features.attendance.data

import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AttendanceRepositoryTest {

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

    private fun repository(): AttendanceRepository =
        AttendanceRepository(server.retrofit().create(AttendanceApi::class.java))

    @Test
    fun `scan sends the QR token and returns the recorded status`() = runBlocking {
        server.enqueue(jsonResponse("""{"id":"att-1","status":"ATTENDED","alreadyRecorded":false}"""))

        val result = repository().scan("event.1.sig")

        assertEquals(MyAttendanceStatusDto.ATTENDED, result.getOrNull()?.status)
        assertEquals(false, result.getOrNull()?.alreadyRecorded)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/attendance/scan", request.path)
        assertTrue(request.body.readUtf8().contains("\"token\":\"event.1.sig\""))
    }

    @Test
    fun `scan with an invalid QR maps to the Invalid error`() = runBlocking {
        server.enqueue(jsonResponse("{}", 400))

        val result = repository().scan("broken")

        assertTrue(result.exceptionOrNull() is ClubError.Invalid)
    }

    @Test
    fun `scan outside the event window maps to the Conflict error`() = runBlocking {
        server.enqueue(jsonResponse("{}", 409))

        val result = repository().scan("event.1.sig")

        assertEquals(ClubError.Conflict, result.exceptionOrNull())
    }

    @Test
    fun `event attendance list exposes the student for the manager`() = runBlocking {
        server.enqueue(
            jsonResponse(
                """
                [{
                  "id": "att-1",
                  "status": null,
                  "application": {
                    "id": "app-1",
                    "user": {"id":"u-1","firstName":"Ali","lastName":"Veli","email":"a@b.com","studentNumber":"1001"}
                  }
                }]
                """.trimIndent()
            )
        )

        val list = repository().listForEvent("ev-1").getOrThrow()

        assertEquals(1, list.size)
        assertEquals(null, list[0].status)
        assertEquals("1001", list[0].application.user.studentNumber)
        assertEquals("/events/ev-1/attendance", server.takeRequest().path)
    }
}
