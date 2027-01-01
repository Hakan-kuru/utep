package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // Firebase bağlantıyı yalnızca kayıtlı adrese gönderir; yanıt her durumda aynıdır.
    val sent: Boolean = false,
)

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordUiState())
    val state: StateFlow<ForgotPasswordUiState> = _state.asStateFlow()

    fun onEmailChanged(value: String) = _state.update { it.copy(email = value, errorMessage = null) }

    fun submit() {
        val email = _state.value.email.trim()
        AuthValidation.validateEmail(email)?.let { message ->
            _state.update { it.copy(errorMessage = message) }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.sendPasswordReset(email)
                .onSuccess { _state.update { it.copy(isLoading = false, sent = true) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem yapılamadı. Tekrar deneyin"
    }
}
