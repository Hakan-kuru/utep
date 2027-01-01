package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean
        get() = !isLoading && email.isNotBlank() && password.isNotEmpty()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChanged(value: String) = _state.update { it.copy(email = value, errorMessage = null) }
    fun onPasswordChanged(value: String) = _state.update { it.copy(password = value, errorMessage = null) }

    fun submit() {
        val current = _state.value
        if (!current.canSubmit) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.signIn(current.email.trim(), current.password)
                .onSuccess {
                    // Firebase girişi başarılı; profil yoksa loadProfile hatası döner ve oturum kapatılır.
                    sessionManager.loadProfile()
                        .onSuccess { _state.update { it.copy(isLoading = false) } }
                        .onFailure { _state.update { s -> s.copy(isLoading = false, errorMessage = PROFILE_MISSING) } }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toLoginMessage()) }
                }
        }
    }

    private fun Throwable.toLoginMessage(): String = when (this) {
        is AuthError.InvalidCredentials -> "E-posta veya şifre hatalı"
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Giriş yapılamadı. Tekrar deneyin"
    }

    companion object {
        const val PROFILE_MISSING = "Bu hesabın öğrenci profili bulunamadı. Kayıt olmayı deneyin"
    }
}
