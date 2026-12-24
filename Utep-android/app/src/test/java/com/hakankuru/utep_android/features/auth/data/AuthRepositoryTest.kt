package com.hakankuru.utep_android.features.auth.data

import com.hakankuru.utep_android.AUTH_BODY
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepository

    private val loginRequest = LoginRequest(
        universityId = "uni",
        studentNumber = "S1",
        password = "secret123",
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        repository = AuthRepository(server.retrofit().create(AuthApi::class.java))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `login returns the session on 200`() = runBlocking {
        server.enqueue(jsonResponse(AUTH_BODY))

        val session = repository.login(loginRequest).getOrThrow()

        assertEquals("access-1", session.accessToken)
        assertEquals("refresh-1", session.refreshToken)
        assertEquals("/auth/login", server.takeRequest().path)
    }

    @Test
    fun `login maps 401 to InvalidCredentials`() = runBlocking {
        server.enqueue(jsonResponse("""{"message":"Invalid credentials"}""", code = 401))

        val error = repository.login(loginRequest).exceptionOrNull()

        assertEquals(AuthError.InvalidCredentials, error)
    }

    @Test
    fun `login maps 429 to TooManyRequests`() = runBlocking {
        server.enqueue(jsonResponse("{}", code = 429))

        val error = repository.login(loginRequest).exceptionOrNull()

        assertEquals(AuthError.TooManyRequests, error)
    }

    @Test
    fun `register maps 409 to AlreadyRegistered`() = runBlocking {
        server.enqueue(jsonResponse("{}", code = 409))

        val error = repository.register(
            RegisterRequest(
                email = "ali@example.com",
                password = "secret123",
                firstName = "Ali",
                lastName = "Veli",
                studentNumber = "S1",
                universityId = "uni",
                departmentId = "dep",
            )
        ).exceptionOrNull()

        assertEquals(AuthError.AlreadyRegistered, error)
    }

    @Test
    fun `register maps 400 to Invalid with a message`() = runBlocking {
        server.enqueue(jsonResponse("{}", code = 400))

        val error = repository.register(
            RegisterRequest("a@b.co", "secret123", "A", "B", "S1", "uni", "dep")
        ).exceptionOrNull()

        assertTrue(error is AuthError.Invalid)
        assertTrue((error as AuthError.Invalid).detail.isNotBlank())
    }

    @Test
    fun `logout succeeds on 204`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(204))

        val result = repository.logout("refresh-1")

        assertTrue(result.isSuccess)
        assertEquals("/auth/logout", server.takeRequest().path)
    }

    @Test
    fun `logout reports failure on server error`() = runBlocking {
        server.enqueue(jsonResponse("{}", code = 500))

        assertFalse(repository.logout("refresh-1").isSuccess)
    }
}
