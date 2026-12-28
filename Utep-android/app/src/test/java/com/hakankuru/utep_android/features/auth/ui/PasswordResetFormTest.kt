package com.hakankuru.utep_android.features.auth.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PasswordResetFormTest {

    @Test
    fun `a six digit code with a valid matching password passes`() {
        assertNull(passwordResetFormError("123456", "Yeni12345", "Yeni12345"))
    }

    @Test
    fun `a code that is not exactly six digits is rejected`() {
        assertEquals("Kod 6 haneli rakamlardan oluşmalı", passwordResetFormError("12345", "Yeni12345", "Yeni12345"))
        assertEquals("Kod 6 haneli rakamlardan oluşmalı", passwordResetFormError("12a456", "Yeni12345", "Yeni12345"))
    }

    @Test
    fun `a weak password reports the registration rule message`() {
        assertEquals("Şifre en az 8 karakter olmalı", passwordResetFormError("123456", "Ye1", "Ye1"))
        assertEquals("Şifre en az bir rakam içermeli", passwordResetFormError("123456", "Yeniyeni", "Yeniyeni"))
    }

    @Test
    fun `mismatched repeat is rejected`() {
        assertEquals("Şifreler eşleşmiyor", passwordResetFormError("123456", "Yeni12345", "Yeni12346"))
    }
}
