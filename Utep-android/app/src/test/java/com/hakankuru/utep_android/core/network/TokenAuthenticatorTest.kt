package com.hakankuru.utep_android.core.network

import com.hakankuru.utep_android.core.session.SessionStorage
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.core.session.TokenPair
import com.hakankuru.utep_android.features.auth.data.AuthResponse
import com.hakankuru.utep_android.features.auth.data.SystemRoleDto
import com.hakankuru.utep_android.features.auth.data.UserDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

private class InMemoryStorage : SessionStorage {
    private var value: String? = null
    override suspend fun read(): String? = value
    override suspend fun write(value: String?) {
        this.value = value
    }
}

class TokenAuthenticatorTest {

    private lateinit var server: MockWebServer
    private lateinit var store: SessionStore

    private val user = UserDto(
        id = "u1",
        email = "a@example.com",
        firstName = "Ali",
        lastName = "Veli",
        studentNumber = "S1",
        systemRole = SystemRoleDto.USER,
        universityId = "uni",
        departmentId = "dep",
        createdAt = "2026-01-01T00:00:00.000Z",
    )

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        // Unconfined: yazma ve geri yükleme anında tamamlanır, testler senkron kalır.
        store = SessionStore(
            storage = InMemoryStorage(),
            json = Json { ignoreUnknownKeys = true },
            scope = CoroutineScope(Dispatchers.Unconfined),
        )
        store.save(AuthResponse(user = user, accessToken = "old-access", refreshToken = "refresh-1"))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun client(refresher: TokenRefresher): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(store))
            .authenticator(TokenAuthenticator(store, refresher))
            .build()

    private fun get(path: String, client: OkHttpClient) =
        client.newCall(Request.Builder().url(server.url(path)).build()).execute()

    @Test
    fun adds_bearer_token_to_authorized_requests() {
        server.enqueue(MockResponse().setResponseCode(200))

        get("/users/me", client(TokenRefresher { throw AssertionError("refresh should not run") }))

        assertEquals("Bearer old-access", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun refreshes_on_401_and_retries_once_with_new_token() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(200))
        val refreshCalls = AtomicInteger(0)
        val refresher = TokenRefresher { token ->
            refreshCalls.incrementAndGet()
            assertEquals("refresh-1", token)
            TokenPair(accessToken = "new-access", refreshToken = "refresh-2")
        }

        val response = get("/users/me", client(refresher))

        assertEquals(200, response.code)
        assertEquals(1, refreshCalls.get())
        assertEquals("Bearer old-access", server.takeRequest().getHeader("Authorization"))
        assertEquals("Bearer new-access", server.takeRequest().getHeader("Authorization"))
        // Refresh token döner: yeni çift kalıcı oturuma yazılmış olmalı.
        assertEquals("new-access", store.current()?.accessToken)
        assertEquals("refresh-2", store.current()?.refreshToken)
    }

    @Test
    fun clears_session_when_refresh_token_is_rejected() {
        server.enqueue(MockResponse().setResponseCode(401))

        val response = get("/users/me", client(TokenRefresher { null }))

        assertEquals(401, response.code)
        assertNull(store.current())
    }

    @Test
    fun gives_up_after_one_retry_when_still_unauthorized() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(401))
        val refreshCalls = AtomicInteger(0)
        val refresher = TokenRefresher {
            refreshCalls.incrementAndGet()
            TokenPair(accessToken = "new-access", refreshToken = "refresh-2")
        }

        val response = get("/users/me", client(refresher))

        assertEquals(401, response.code)
        assertEquals(1, refreshCalls.get())
    }

    @Test
    fun does_not_refresh_auth_endpoints() {
        server.enqueue(MockResponse().setResponseCode(401))
        val refresher = TokenRefresher { throw AssertionError("auth endpoints must not refresh") }

        val response = get("/auth/login", client(refresher))

        assertEquals(401, response.code)
        // Yanlış şifre gibi bir auth hatası oturumu silmemeli.
        assertEquals("refresh-1", store.current()?.refreshToken)
    }
}
