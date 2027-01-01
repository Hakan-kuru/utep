package com.hakankuru.utep_android.core.session

import com.hakankuru.utep_android.core.auth.FirebaseAuthGateway
import com.hakankuru.utep_android.features.auth.data.UserDto
import com.hakankuru.utep_android.features.users.data.UserRepository
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val store: SessionStore,
    private val auth: FirebaseAuthGateway,
    private val users: UserRepository,
) {

    // Açılışta Firebase oturumu varsa profili yükler. Backend hesabı tanımıyorsa (401) Firebase oturumu kapatılır.
    suspend fun restore() {
        if (auth.isSignedIn) {
            users.me()
                .onSuccess { store.setUser(it) }
                .onFailure { error ->
                    if (error.isUnauthorized()) auth.signOut()
                }
        }
        store.markRestored()
    }

    // Giriş sonrası profil yüklenir. Profil yoksa Firebase oturumu kapatılır.
    suspend fun loadProfile(): Result<UserDto> =
        users.me()
            .onSuccess { store.setUser(it) }
            .onFailure { error -> if (error.isUnauthorized()) auth.signOut() }

    fun adopt(user: UserDto) = store.setUser(user)

    fun signOut() {
        auth.signOut()
        store.clear()
    }

    private fun Throwable.isUnauthorized(): Boolean = this is HttpException && code() == 401
}
