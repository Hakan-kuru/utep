package com.hakankuru.utep_android

import com.hakankuru.utep_android.core.network.createHttpClient
import com.hakankuru.utep_android.core.network.createRetrofit
import com.hakankuru.utep_android.core.session.SessionStorage
import com.hakankuru.utep_android.core.session.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import retrofit2.Retrofit

internal val testJson = Json { ignoreUnknownKeys = true }

internal class MemorySessionStorage : SessionStorage {
    private var value: String? = null
    override suspend fun read(): String? = value
    override suspend fun write(value: String?) {
        this.value = value
    }
}

// "METHOD /path" anahtarına göre yanıt döner; tanımsız uçlar 404 alır.
internal class RoutingDispatcher(private val routes: Map<String, MockResponse>) : Dispatcher() {
    override fun dispatch(request: RecordedRequest): MockResponse =
        routes["${request.method} ${request.path}"] ?: MockResponse().setResponseCode(404)
}

internal fun jsonResponse(body: String, code: Int = 200): MockResponse =
    MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

internal fun MockWebServer.retrofit(): Retrofit =
    createRetrofit(url("/").toString(), createHttpClient(), testJson)

internal fun sessionStore(): SessionStore =
    SessionStore(
        storage = MemorySessionStorage(),
        json = testJson,
        scope = CoroutineScope(Dispatchers.Unconfined),
    )

internal const val AUTH_BODY = """
{
  "user": {
    "id": "u1",
    "email": "ali@example.com",
    "firstName": "Ali",
    "lastName": "Veli",
    "studentNumber": "S1",
    "systemRole": "USER",
    "universityId": "uni",
    "departmentId": "dep",
    "createdAt": "2026-01-01T00:00:00.000Z"
  },
  "accessToken": "access-1",
  "refreshToken": "refresh-1"
}
"""

internal const val UNIVERSITIES_BODY = """[{"id":"uni","name":"Üniversite"}]"""

internal const val UNIVERSITY_TREE_BODY = """
{
  "id": "uni",
  "name": "Üniversite",
  "faculties": [
    {
      "id": "fac",
      "name": "Mühendislik",
      "departments": [{ "id": "dep", "name": "Bilgisayar" }]
    }
  ]
}
"""

// Bir StateFlow/Flow koşulu sağlanana kadar bekler; ağ yanıtları asenkron geldiği için gerekli.
internal suspend fun <T> awaitState(flow: Flow<T>, predicate: (T) -> Boolean): T =
    withTimeout(5_000) { flow.first(predicate) }
