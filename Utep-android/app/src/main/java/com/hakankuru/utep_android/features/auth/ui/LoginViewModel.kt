package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.auth.data.LoginRequest
import com.hakankuru.utep_android.features.universities.data.UniversityRepository
import com.hakankuru.utep_android.features.universities.data.UniversitySummaryDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val universities: List<UniversitySummaryDto> = emptyList(),
    val universityId: String = "",
    val studentNumber: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean
        get() = !isLoading && universityId.isNotBlank() &&
            studentNumber.isNotBlank() && password.isNotEmpty()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val universityRepository: UniversityRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    init {
        loadUniversities()
    }

    fun onUniversityChanged(value: String) = _state.update { it.copy(universityId = value, errorMessage = null) }
    fun onStudentNumberChanged(value: String) = _state.update { it.copy(studentNumber = value, errorMessage = null) }
    fun onPasswordChanged(value: String) = _state.update { it.copy(password = value, errorMessage = null) }

    fun retryUniversities() = loadUniversities()

    fun submit() {
        val current = _state.value
        if (!current.canSubmit) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.login(
                LoginRequest(
                    universityId = current.universityId,
                    studentNumber = current.studentNumber.trim(),
                    password = current.password,
                )
            )
            result
                .onSuccess { session ->
                    _state.update { it.copy(isLoading = false) }
                    sessionStore.save(session)
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toLoginMessage()) }
                }
        }
    }

    private fun loadUniversities() {
        viewModelScope.launch {
            universityRepository.list()
                .onSuccess { list -> _state.update { it.copy(universities = list) } }
                .onFailure {
                    _state.update { it.copy(errorMessage = "Üniversite listesi yüklenemedi. Tekrar deneyin") }
                }
        }
    }

    private fun Throwable.toLoginMessage(): String = when (this) {
        is AuthError.InvalidCredentials -> "Üniversite, öğrenci numarası veya şifre hatalı"
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        is AuthError.Invalid -> detail
        else -> "Bir hata oluştu. Lütfen tekrar deneyin"
    }
}
