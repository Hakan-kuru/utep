package com.hakankuru.utep_android.core.network

import com.hakankuru.utep_android.core.auth.FirebaseAuthGateway
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

private const val AUTH_HEADER = "Authorization"

// Firebase oturumu varsa her isteğe ID token ekler. Süresi dolmuş token Firebase SDK tarafından yenilenir.
class AuthInterceptor @Inject constructor(private val auth: FirebaseAuthGateway) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(AUTH_HEADER) != null) return chain.proceed(request)
        val token = auth.idTokenBlocking() ?: return chain.proceed(request)
        return chain.proceed(request.newBuilder().header(AUTH_HEADER, "Bearer $token").build())
    }
}
