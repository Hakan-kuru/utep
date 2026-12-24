package com.hakankuru.utep_android.features.auth

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hakankuru.utep_android.BuildConfig
import com.hakankuru.utep_android.core.network.AuthInterceptor
import com.hakankuru.utep_android.core.network.TokenAuthenticator
import com.hakankuru.utep_android.core.network.createHttpClient
import com.hakankuru.utep_android.core.network.createRetrofit
import com.hakankuru.utep_android.core.session.SessionStorage
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthApi
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.auth.data.AuthTokenRefresher
import com.hakankuru.utep_android.features.auth.data.LoginRequest
import com.hakankuru.utep_android.features.auth.data.RegisterRequest
import com.hakankuru.utep_android.features.users.data.UsersApi
import com.hakankuru.utep_android.features.universities.data.UniversityApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

// Cihazda çalışan gerçek backend testi. Önkoşul: backend ayakta ve cihazda `adb reverse tcp:3000 tcp:3000`.
// Her çalıştırma benzersiz bir kullanıcı oluşturur (backend'de silme ucu yok).
@RunWith(AndroidJUnit4::class)
class AuthBackendInstrumentedTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val publicRetrofit = createRetrofit(BuildConfig.API_BASE_URL, createHttpClient(), json)
    private val authApi = publicRetrofit.create(AuthApi::class.java)
    private val authRepository = AuthRepository(authApi)

    private val sessionStore = SessionStore(
        storage = object : SessionStorage {
            private var value: String? = null
            override suspend fun read(): String? = value
            override suspend fun write(value: String?) {
                this.value = value
            }
        },
        json = json,
        scope = CoroutineScope(Dispatchers.Unconfined),
    )

    // Oturum gerektiren uçlar: access token ekler, 401'de yeniler (uygulamadaki ile aynı zincir).
    private val authedRetrofit = createRetrofit(
        BuildConfig.API_BASE_URL,
        createHttpClient().newBuilder()
            .addInterceptor(AuthInterceptor(sessionStore))
            .authenticator(TokenAuthenticator(sessionStore, AuthTokenRefresher(authApi)))
            .build(),
        json,
    )
    private val usersApi = authedRetrofit.create(UsersApi::class.java)

    private val stamp = System.currentTimeMillis()
    private val email = "instr-$stamp@example.com"
    private val studentNumber = "T$stamp"
    private val password = "secret123"

    private fun firstDepartment(): Pair<String, String> = runBlocking {
        val universities = publicRetrofit.create(UniversityApi::class.java).list()
        for (university in universities) {
            val tree = publicRetrofit.create(UniversityApi::class.java).tree(university.id)
            val department = tree.faculties.flatMap { it.departments }.firstOrNull()
            if (department != null) return@runBlocking university.id to department.id
        }
        fail("Backend'de bölümü olan bir üniversite yok")
        error("unreachable")
    }

    @Test
    fun registerLoginAndLogout() = runBlocking {
        val (universityId, departmentId) = firstDepartment()

        val registered = authRepository.register(
            RegisterRequest(
                email = email,
                password = password,
                firstName = "Test",
                lastName = "Kullanıcı",
                studentNumber = studentNumber,
                universityId = universityId,
                departmentId = departmentId,
            )
        ).getOrThrow()
        assertEquals(email, registered.user.email)
        assertTrue(registered.accessToken.isNotBlank())
        assertTrue(registered.refreshToken.isNotBlank())

        // Aynı bilgilerle tekrar kayıt: 409.
        val duplicate = authRepository.register(
            RegisterRequest(email, password, "Test", "Kullanıcı", studentNumber, universityId, departmentId)
        ).exceptionOrNull()
        assertEquals(AuthError.AlreadyRegistered, duplicate)

        val session = authRepository.login(
            LoginRequest(universityId, studentNumber, password)
        ).getOrThrow()
        assertEquals(registered.user.id, session.user.id)

        // Yanlış şifre: 401.
        val wrong = authRepository.login(
            LoginRequest(universityId, studentNumber, "wrong1234")
        ).exceptionOrNull()
        assertEquals(AuthError.InvalidCredentials, wrong)

        assertTrue(authRepository.logout(session.refreshToken).isSuccess)
    }

    @Test
    fun expiredAccessTokenIsRefreshedTransparently() = runBlocking {
        val (universityId, departmentId) = firstDepartment()
        val session = authRepository.register(
            RegisterRequest(email, password, "Test", "Kullanıcı", studentNumber, universityId, departmentId)
        ).getOrThrow()

        // Geçersiz bir access token ile oturum kur; gerçek refresh token'ı koru.
        sessionStore.save(session.copy(accessToken = "expired.or.invalid.token"))

        // Otomatik yenileme: 401 -> /auth/refresh -> aynı istek tekrar, başarılı olmalı.
        val me = usersApi.me()
        assertEquals(session.user.id, me.id)

        val refreshed = sessionStore.current()
        assertNotNull(refreshed)
        assertNotEquals("expired.or.invalid.token", refreshed!!.accessToken)
        assertNotEquals(session.refreshToken, refreshed.refreshToken)
    }

    @Test
    fun reusedRefreshTokenRevokesAllSessions() = runBlocking {
        val (universityId, departmentId) = firstDepartment()
        val session = authRepository.register(
            RegisterRequest(email, password, "Test", "Kullanıcı", studentNumber, universityId, departmentId)
        ).getOrThrow()

        // İlk yenileme başarılı ve eski token'ı döndürür.
        val refresher = AuthTokenRefresher(authApi)
        val rotated = refresher.refresh(session.refreshToken)
        assertNotNull(rotated)

        // Eski refresh token'ın tekrar kullanımı: sunucu tüm oturumları iptal eder.
        val reused = refresher.refresh(session.refreshToken)
        assertEquals(null, reused)

        // Yeni çiftin refresh token'ı da artık geçersiz olmalı.
        val afterRevoke = refresher.refresh(rotated!!.refreshToken)
        assertEquals(null, afterRevoke)
    }
}
