package com.hakankuru.utep_android.features.auth.ui

// İstemci tarafı ön kontrol. Asıl doğrulama backend'de yapılır
// (auth.schemas.ts); burada yalnızca gereksiz istekleri önlemek için aynı kurallar uygulanır.

object AuthValidation {

    private const val PASSWORD_MIN = 8
    private const val PASSWORD_MAX = 72
    private const val NAME_MAX = 100
    private const val STUDENT_NUMBER_MAX = 32

    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun validateEmail(email: String): String? =
        if (EMAIL_REGEX.matches(email.trim())) null else "Geçerli bir e-posta girin"

    fun validatePassword(password: String): String? = when {
        password.length < PASSWORD_MIN -> "Şifre en az $PASSWORD_MIN karakter olmalı"
        password.length > PASSWORD_MAX -> "Şifre en fazla $PASSWORD_MAX karakter olmalı"
        !password.any { it.isLetter() } -> "Şifre en az bir harf içermeli"
        !password.any { it.isDigit() } -> "Şifre en az bir rakam içermeli"
        else -> null
    }

    fun validateName(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Bu alan boş bırakılamaz"
            trimmed.length > NAME_MAX -> "En fazla $NAME_MAX karakter olabilir"
            else -> null
        }
    }

    fun validateStudentNumber(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Öğrenci numarası boş bırakılamaz"
            trimmed.length > STUDENT_NUMBER_MAX -> "En fazla $STUDENT_NUMBER_MAX karakter olabilir"
            else -> null
        }
    }
}
