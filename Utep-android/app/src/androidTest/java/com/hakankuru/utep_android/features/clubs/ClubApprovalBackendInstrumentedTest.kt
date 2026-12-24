package com.hakankuru.utep_android.features.clubs

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hakankuru.utep_android.BuildConfig
import com.hakankuru.utep_android.core.network.AuthInterceptor
import com.hakankuru.utep_android.core.network.TokenAuthenticator
import com.hakankuru.utep_android.core.network.createHttpClient
import com.hakankuru.utep_android.core.network.createRetrofit
import com.hakankuru.utep_android.core.session.SessionStorage
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.admin.data.AdminApi
import com.hakankuru.utep_android.features.admin.data.AdminClubApplicationRepository
import com.hakankuru.utep_android.features.auth.data.AuthApi
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.auth.data.AuthTokenRefresher
import com.hakankuru.utep_android.features.auth.data.LoginRequest
import com.hakankuru.utep_android.features.auth.data.RegisterRequest
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationRepository
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationStatusDto
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationsApi
import com.hakankuru.utep_android.features.universities.data.UniversityApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

// Cihazda çalışan uçtan uca kulüp akışı. Önkoşullar:
//  - backend ayakta, cihazda `adb reverse tcp:3000 tcp:3000`
//  - admin hesabı: instr-admin@example.com / secret123, backend'de ADMIN (npm run admin:promote)
// Başvuru sahibi her çalıştırmada yeni oluşturulur.
@RunWith(AndroidJUnit4::class)
class ClubApprovalBackendInstrumentedTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val publicRetrofit = createRetrofit(BuildConfig.API_BASE_URL, createHttpClient(), json)
    private val authRepository = AuthRepository(publicRetrofit.create(AuthApi::class.java))

    // Her oturum kendi SessionStore'unu ve yetkili istemcisini kullanır (uygulamadaki zincirin aynısı).
    private class Session(
        val store: SessionStore,
        val clubs: ClubApplicationRepository,
        val admin: AdminClubApplicationRepository,
    )

    private fun sessionFor(baseJson: Json, authApi: AuthApi): (com.hakankuru.utep_android.features.auth.data.AuthResponse) -> Session =
        { response ->
            val store = SessionStore(
                storage = object : SessionStorage {
                    private var value: String? = null
                    override suspend fun read(): String? = value
                    override suspend fun write(value: String?) {
                        this.value = value
                    }
                },
                json = baseJson,
                scope = CoroutineScope(Dispatchers.Unconfined),
            )
            store.save(response)
            val retrofit = createRetrofit(
                BuildConfig.API_BASE_URL,
                createHttpClient().newBuilder()
                    .addInterceptor(AuthInterceptor(store))
                    .authenticator(TokenAuthenticator(store, AuthTokenRefresher(authApi)))
                    .build(),
                baseJson,
            )
            Session(
                store = store,
                clubs = ClubApplicationRepository(retrofit.create(ClubApplicationsApi::class.java)),
                admin = AdminClubApplicationRepository(retrofit.create(AdminApi::class.java)),
            )
        }

    private fun firstDepartment(): Pair<String, String> = runBlocking {
        val universityApi = publicRetrofit.create(UniversityApi::class.java)
        for (university in universityApi.list()) {
            val department = universityApi.tree(university.id).faculties
                .flatMap { it.departments }.firstOrNull()
            if (department != null) return@runBlocking university.id to department.id
        }
        fail("Backend'de bölümü olan bir üniversite yok")
        error("unreachable")
    }

    @Test
    fun applicantCreatesClubAndAdminApprovesIt() = runBlocking {
        val authApi = publicRetrofit.create(AuthApi::class.java)
        val makeSession = sessionFor(json, authApi)
        val (universityId, departmentId) = firstDepartment()

        // 1) Başvuru sahibi kayıt olur ve kulüp başvurusu yapar.
        val stamp = System.currentTimeMillis()
        val applicantAuth = authRepository.register(
            RegisterRequest(
                email = "club-applicant-$stamp@example.com",
                password = "secret123",
                firstName = "Başvuru",
                lastName = "Sahibi",
                studentNumber = "C$stamp",
                universityId = universityId,
                departmentId = departmentId,
            )
        ).getOrThrow()
        val applicant = makeSession(applicantAuth)

        val clubName = "Test Kulübü $stamp"
        val application = applicant.clubs.apply(clubName, "Otomatik test başvurusu").getOrThrow()
        assertEquals(clubName, application.name)
        assertEquals(ClubApplicationStatusDto.PENDING, application.status)
        assertEquals(applicantAuth.user.id, application.representativeId)

        // 2) Admin giriş yapar, bekleyen başvurular arasında kulübü görür ve onaylar.
        val adminAuth = authRepository.login(
            LoginRequest(universityId = universityId, studentNumber = "TADMIN01", password = "secret123")
        ).getOrElse {
            fail("Admin girişi başarısız: ${it.message}. Önce admin hesabını oluşturup ADMIN yapın.")
            error("unreachable")
        }
        val admin = makeSession(adminAuth)

        val pending = admin.admin.pendingApplications().getOrThrow()
        assertTrue("Bekleyen listede başvuru yok", pending.any { it.id == application.id })

        val approved = admin.admin.approve(application.id).getOrThrow()
        assertEquals(ClubApplicationStatusDto.APPROVED, approved.status)
        // Onay, başvuruyu bir kulübe bağlamalı ve o kulüp açılmış olmalı.
        assertNotNull("Onaylanan başvuru bir kulübe bağlanmadı", approved.clubId)

        // 3) Onaylanan kulüp artık bekleyen listede olmamalı.
        val stillPending = admin.admin.pendingApplications().getOrThrow()
        assertTrue("Onaylanan kulüp hâlâ bekleyen listede", stillPending.none { it.id == application.id })

        // 4) Aynı kulübü tekrar onaylamak çakışma (409) vermeli.
        val again = admin.admin.approve(application.id).exceptionOrNull()
        assertEquals(
            com.hakankuru.utep_android.features.clubs.data.ClubError.Conflict,
            again,
        )
    }
}
