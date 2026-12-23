package com.hakankuru.utep_android.core.network

import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.core.session.TokenPair
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject

// Refresh token ile yeni token çifti alır.
// null: refresh token geçersiz (sunucu 401). Ağ hatası IOException olarak fırlar; oturum korunur.
fun interface TokenRefresher {
    @Throws(IOException::class)
    fun refresh(refreshToken: String): TokenPair?
}

private const val AUTH_HEADER = "Authorization"

// Oturum açıkken, auth uçları dışındaki her isteğe access token ekler.
class AuthInterceptor @Inject constructor(private val sessionStore: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // /auth/ uçları token taşımaz; buradaki 401 bir "oturum süresi doldu" değil, kimlik bilgisi hatasıdır.
        if (request.url.encodedPath.contains("/auth/") || request.header(AUTH_HEADER) != null) {
            return chain.proceed(request)
        }
        val token = sessionStore.current()?.accessToken ?: return chain.proceed(request)
        return chain.proceed(request.newBuilder().header(AUTH_HEADER, "Bearer $token").build())
    }
}

// Yetkili bir istek 401 alırsa token'ı yeniler ve isteği bir kez tekrarlar.
class TokenAuthenticator @Inject constructor(
    private val sessionStore: SessionStore,
    private val refresher: TokenRefresher,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Token taşımayan istekler (ör. yanlış şifreyle giriş) yenilenmez.
        val sentAuth = response.request.header(AUTH_HEADER) ?: return null
        // Bir kez yenilenmiş isteğin tekrar 401 alması sonsuz döngü demektir.
        if (responseCount(response) >= 2) return null

        synchronized(this) {
            val current = sessionStore.current() ?: return null
            val currentAuth = "Bearer ${current.accessToken}"

            // Başka bir istek zaten yenilemişse onun token'ı ile tekrarla.
            if (sentAuth != currentAuth) {
                return response.request.newBuilder().header(AUTH_HEADER, currentAuth).build()
            }

            val tokens = refresher.refresh(current.refreshToken)
            if (tokens == null) {
                sessionStore.clear()
                return null
            }
            sessionStore.updateTokens(tokens)
            return response.request.newBuilder()
                .header(AUTH_HEADER, "Bearer ${tokens.accessToken}")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
