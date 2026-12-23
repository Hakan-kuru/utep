package com.hakankuru.utep_android.core.session

import com.hakankuru.utep_android.core.di.ApplicationScope
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val sessionStore: SessionStore,
    private val authRepository: AuthRepository,
    @ApplicationScope private val scope: CoroutineScope,
) {

    // Yerel oturum hemen temizlenir; sunucudaki refresh token iptali arka planda yapılır.
    fun signOut() {
        val refreshToken = sessionStore.current()?.refreshToken
        sessionStore.clear()
        if (refreshToken != null) {
            scope.launch { authRepository.logout(refreshToken) }
        }
    }
}
