package com.hakankuru.utep_android.features.auth.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `valid email is accepted`() {
        assertNull(AuthValidation.validateEmail("ali@example.com"))
        assertNull(AuthValidation.validateEmail("  ali@example.com  "))
    }

    @Test
    fun `invalid email is rejected`() {
        assertEquals("Geçerli bir e-posta girin", AuthValidation.validateEmail("ali"))
        assertEquals("Geçerli bir e-posta girin", AuthValidation.validateEmail("ali@example"))
        assertEquals("Geçerli bir e-posta girin", AuthValidation.validateEmail("a b@example.com"))
    }

    @Test
    fun `password shorter than 8 characters is rejected`() {
        assertEquals("Şifre en az 8 karakter olmalı", AuthValidation.validatePassword("abc123"))
    }

    @Test
    fun `password longer than 72 characters is rejected`() {
        val tooLong = "a1" + "a".repeat(71)
        assertEquals("Şifre en fazla 72 karakter olmalı", AuthValidation.validatePassword(tooLong))
    }

    @Test
    fun `password must contain a letter and a digit`() {
        assertEquals("Şifre en az bir harf içermeli", AuthValidation.validatePassword("12345678"))
        assertEquals("Şifre en az bir rakam içermeli", AuthValidation.validatePassword("abcdefgh"))
    }

    @Test
    fun `valid password is accepted at both length limits`() {
        assertNull(AuthValidation.validatePassword("abcdefg1"))
        assertNull(AuthValidation.validatePassword("a1" + "a".repeat(70)))
    }

    @Test
    fun `blank name is rejected and whitespace is trimmed`() {
        assertEquals("Bu alan boş bırakılamaz", AuthValidation.validateName("   "))
        assertNull(AuthValidation.validateName("  Ali  "))
    }

    @Test
    fun `name longer than 100 characters is rejected`() {
        assertEquals("En fazla 100 karakter olabilir", AuthValidation.validateName("a".repeat(101)))
        assertNull(AuthValidation.validateName("a".repeat(100)))
    }

    @Test
    fun `blank student number is rejected and long one is too`() {
        assertEquals("Öğrenci numarası boş bırakılamaz", AuthValidation.validateStudentNumber(" "))
        assertEquals("En fazla 32 karakter olabilir", AuthValidation.validateStudentNumber("9".repeat(33)))
        assertNull(AuthValidation.validateStudentNumber("S2024001"))
    }
}
