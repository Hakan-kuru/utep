package com.hakankuru.utep_android

import com.hakankuru.utep_android.core.auth.FirebaseAuthGateway
import java.io.IOException

// Firebase'e gitmeden test etmek için sahte kimlik kapısı. Çağrılar sırayla kaydedilir.
internal class FakeFirebaseAuth(
    var signedIn: Boolean = false,
    var verified: Boolean = false,
    private val failSignIn: Boolean = false,
) : FirebaseAuthGateway {
    val calls = mutableListOf<String>()

    override val isSignedIn: Boolean get() = signedIn
    override val isEmailVerified: Boolean get() = verified

    override suspend fun signIn(email: String, password: String) {
        calls += "signIn:$email"
        if (failSignIn) throw IOException("offline")
        signedIn = true
    }

    override suspend fun signUp(email: String, password: String) {
        calls += "signUp:$email"
        signedIn = true
    }

    override suspend fun sendVerificationEmail() {
        calls += "verify"
    }

    override suspend fun reload() {
        calls += "reload"
    }

    override suspend fun sendPasswordReset(email: String) {
        calls += "reset:$email"
    }

    override suspend fun deleteAccount() {
        calls += "delete"
        signedIn = false
    }

    override fun signOut() {
        calls += "signOut"
        signedIn = false
    }

    override fun idTokenBlocking(): String? = if (signedIn) "test-token" else null
}

internal const val USER_JSON = """
{
  "id": "user-1",
  "email": "a@b.com",
  "firstName": "Ali",
  "lastName": "Veli",
  "studentNumber": "1001",
  "systemRole": "USER",
  "universityId": "uni-1",
  "departmentId": "dep-1",
  "createdAt": "2026-01-01T00:00:00.000Z",
  "emailVerifiedAt": null
}
"""
