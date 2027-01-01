package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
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
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    // Doğrulama tamamlandığında true olur; profil ekranı bunu okuyup yeniler.
    val verifiedNow: Boolean = false,
)

@HiltViewModel
class EmailVerificationViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager,
    sessionStore: SessionStore,
) : ViewModel() {

    private val user = sessionStore.current()

    private val _state = MutableStateFlow(
        EmailVerificationUiState(
            email = user?.email.orEmpty(),
            verified = user?.emailVerifiedAt != null,
        )
    )
    val state: StateFlow<EmailVerificationUiState> = _state.asStateFlow()

    fun sendLink() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            repository.sendVerificationEmail()
                .onSuccess {
                    _state.update {
                        it.copy(isLoading = false, infoMessage = "Doğrulama bağlantısı ${it.email} adresine gönderildi")
                    }
                }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) } }
        }
    }

    // Kullanıcı bağlantıya tıkladıktan sonra çağrılır: Firebase durumu yenilenir, profil de güncellenir.
    fun checkVerified() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
        viewModelScope.launch {
            repository.refreshVerification()
                .onSuccess { verified ->
                    if (!verified) {
                        _state.update { it.copy(isLoading = false, infoMessage = "Henüz doğrulanmamış. Bağlantıya tıklayıp tekrar deneyin") }
                        return@onSuccess
                    }
                    sessionManager.loadProfile()
                    _state.update { it.copy(isLoading = false, verified = true, verifiedNow = true, infoMessage = "E-posta doğrulandı") }
                }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) } }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem yapılamadı. Tekrar deneyin"
    }
}
