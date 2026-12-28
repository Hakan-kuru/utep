package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.EmailVerificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmailVerificationUiState(
    val email: String = "",
    val verified: Boolean = false,
    val code: String = "",
    val codeRequested: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    // Doğrulama tamamlandığında true olur; profil ekranı bunu okuyup yeniler.
    val verifiedNow: Boolean = false,
)

@HiltViewModel
class EmailVerificationViewModel @Inject constructor(
    private val repository: EmailVerificationRepository,
    sessionStore: SessionStore,
) : ViewModel() {

    private val user = sessionStore.current()?.user

    private val _state = MutableStateFlow(
        EmailVerificationUiState(
            email = user?.email.orEmpty(),
            verified = user?.emailVerifiedAt != null,
        )
    )
    val state: StateFlow<EmailVerificationUiState> = _state.asStateFlow()

    fun onCodeChanged(value: String) =
        _state.update { it.copy(code = value.filter(Char::isDigit).take(6), errorMessage = null) }

    fun requestCode() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            repository.requestCode()
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            codeRequested = true,
                            infoMessage = "Doğrulama kodu ${it.email} adresine gönderildi",
                        )
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    fun confirm() {
        val current = _state.value
        if (current.isLoading || current.code.length != 6) return
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.confirm(current.code)
                .onSuccess {
                    _state.update { it.copy(isLoading = false, verified = true, verifiedNow = true, infoMessage = "E-posta doğrulandı") }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is AuthError.Invalid -> detail
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem yapılamadı. Tekrar deneyin"
    }
}
