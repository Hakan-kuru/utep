package com.hakankuru.utep_android.core.auth

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// Firebase Auth üzerinde uygulamanın kullandığı işlemler. Testlerde sahte bir uygulama verilir.
interface FirebaseAuthGateway {
    val isSignedIn: Boolean
    val isEmailVerified: Boolean
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    suspend fun sendVerificationEmail()
    suspend fun reload()
    suspend fun sendPasswordReset(email: String)
    suspend fun deleteAccount()
    fun signOut()

    // OkHttp interceptor'ı arka plan iş parçacığında çalışır; token'ı bloklayarak alır.
    fun idTokenBlocking(): String?
}

class FirebaseAuthClient @Inject constructor(private val auth: FirebaseAuth) : FirebaseAuthGateway {

    override val isSignedIn: Boolean get() = auth.currentUser != null

    override val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified == true

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override suspend fun sendVerificationEmail() {
        val user = auth.currentUser ?: throw IllegalStateException("No signed-in user")
        user.sendEmailVerification().await()
    }

    override suspend fun reload() {
        auth.currentUser?.reload()?.await()
    }

    override suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun deleteAccount() {
        auth.currentUser?.delete()?.await()
    }

    override fun signOut() {
        auth.signOut()
    }

    override fun idTokenBlocking(): String? =
        auth.currentUser?.let { Tasks.await(it.getIdToken(false)).token }
}
