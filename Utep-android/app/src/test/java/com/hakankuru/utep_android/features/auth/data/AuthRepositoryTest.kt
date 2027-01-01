package com.hakankuru.utep_android.features.auth.data

import com.hakankuru.utep_android.FakeFirebaseAuth
import com.hakankuru.utep_android.RoutingDispatcher
import com.hakankuru.utep_android.USER_JSON
import com.hakankuru.utep_android.features.users.data.UsersApi
import com.hakankuru.utep_android.jsonResponse
import com.hakankuru.utep_android.retrofit
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {

    private lateinit var server: MockWebServer

    private val profile = CreateProfileRequest(
        universityId = "uni-1",
        departmentId = "dep-1",
        firstName = "Ali",
        lastName = "Veli",
        studentNumber = "1001",
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun repository(auth: FakeFirebaseAuth, routes: Map<String, MockResponse>): AuthRepository {
        server.dispatcher = RoutingDispatcher(routes)
        return AuthRepository(auth, server.retrofit().create(UsersApi::class.java))
    }

    @Test
    fun `register creates the Firebase account and then the local profile`() = runBlocking {
        val auth = FakeFirebaseAuth()
        val result = repository(auth, mapOf("POST /users/me" to jsonResponse(USER_JSON, 201)))
            .register("a@b.com", "Secret123", profile)

        assertTrue(result.isSuccess)
        assertEquals(listOf("signUp:a@b.com"), auth.calls)
    }

    @Test
    fun `register deletes the Firebase account when profile creation conflicts`() = runBlocking {
        val auth = FakeFirebaseAuth()
        val result = repository(auth, mapOf("POST /users/me" to jsonResponse("{}", 409)))
            .register("a@b.com", "Secret123", profile)

        assertEquals(AuthError.AlreadyRegistered, result.exceptionOrNull())
        assertEquals(listOf("signUp:a@b.com", "delete"), auth.calls)
    }

    @Test
    fun `refreshVerification reloads Firebase and reports the verified state`() = runBlocking {
        val auth = FakeFirebaseAuth(signedIn = true, verified = true)
        val result = repository(auth, emptyMap()).refreshVerification()

        assertEquals(true, result.getOrNull())
        assertEquals(listOf("reload"), auth.calls)
    }

    @Test
    fun `sign-in network failure maps to the Network error`() = runBlocking {
        val auth = FakeFirebaseAuth(failSignIn = true)
        val result = repository(auth, emptyMap()).signIn("a@b.com", "Secret123")

        assertEquals(AuthError.Network, result.exceptionOrNull())
    }
}
