package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.PasswordResetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val RESET_EMAIL_ARG = "email"

data class PasswordResetUiState(
    val email: String = "",
    val code: String = "",
    val newPassword: String = "",
    val repeat: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val done: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !isLoading && code.isNotEmpty() && newPassword.isNotEmpty() && repeat.isNotEmpty()
}

// Kod ve yeni şifre formunun istemci tarafı kuralları. Sunucu yine doğrular.
fun passwordResetFormError(code: String, newPassword: String, repeat: String): String? = when {
    !Regex("^\\d{6}$").matches(code) -> "Kod 6 haneli rakamlardan oluşmalı"
    AuthValidation.validatePassword(newPassword) != null -> AuthValidation.validatePassword(newPassword)
    newPassword != repeat -> "Şifreler eşleşmiyor"
    else -> null
}

@HiltViewModel
class PasswordResetViewModel @Inject constructor(
    private val repository: PasswordResetRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(
        PasswordResetUiState(email = savedStateHandle.get<String>(RESET_EMAIL_ARG).orEmpty())
    )
    val state: StateFlow<PasswordResetUiState> = _state.asStateFlow()

    fun onCodeChanged(value: String) =
        _state.update { it.copy(code = value.filter(Char::isDigit).take(6), errorMessage = null) }

    fun onNewPasswordChanged(value: String) = _state.update { it.copy(newPassword = value, errorMessage = null) }
    fun onRepeatChanged(value: String) = _state.update { it.copy(repeat = value, errorMessage = null) }

    fun submit() {
        val current = _state.value
        if (!current.canSubmit) return
        passwordResetFormError(current.code, current.newPassword, current.repeat)?.let { message ->
            _state.update { it.copy(errorMessage = message) }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.reset(current.email, current.code, current.newPassword)
                .onSuccess { _state.update { it.copy(isLoading = false, done = true) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is AuthError.Invalid -> detail
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Şifre güncellenemedi. Tekrar deneyin"
    }
}
