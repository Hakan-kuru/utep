package com.hakankuru.utep_android.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.features.auth.data.AuthError
import com.hakankuru.utep_android.features.auth.data.AuthRepository
import com.hakankuru.utep_android.features.auth.data.CreateProfileRequest
import com.hakankuru.utep_android.features.universities.data.FacultyDto
import com.hakankuru.utep_android.features.universities.data.UniversityRepository
import com.hakankuru.utep_android.features.universities.data.UniversitySummaryDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val universities: List<UniversitySummaryDto> = emptyList(),
    val faculties: List<FacultyDto> = emptyList(),
    val email: String = "",
    val password: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val studentNumber: String = "",
    val universityId: String = "",
    // Fakülte yalnızca arayüz seçimidir; backend'e yalnızca departmentId gönderilir.
    val facultyId: String = "",
    val departmentId: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<Field, String> = emptyMap(),
) {
    enum class Field { EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, STUDENT_NUMBER, UNIVERSITY, DEPARTMENT }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val universityRepository: UniversityRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    init {
        loadUniversities()
    }

    fun onEmailChanged(value: String) = edit { copy(email = value) }
    fun onPasswordChanged(value: String) = edit { copy(password = value) }
    fun onFirstNameChanged(value: String) = edit { copy(firstName = value) }
    fun onLastNameChanged(value: String) = edit { copy(lastName = value) }
    fun onStudentNumberChanged(value: String) = edit { copy(studentNumber = value) }
    fun onFacultyChanged(value: String) = edit { copy(facultyId = value, departmentId = "") }
    fun onDepartmentChanged(value: String) = edit { copy(departmentId = value) }

    fun onUniversityChanged(universityId: String) {
        edit { copy(universityId = universityId, faculties = emptyList(), facultyId = "", departmentId = "") }
        if (universityId.isBlank()) return

        viewModelScope.launch {
            universityRepository.tree(universityId)
                .onSuccess { tree ->
                    // Kullanıcı bu sırada başka bir üniversite seçtiyse eski sonucu uygulama.
                    _state.update {
                        if (it.universityId == universityId) it.copy(faculties = tree.faculties) else it
                    }
                }
                .onFailure {
                    _state.update { it.copy(errorMessage = "Fakülte ve bölümler yüklenemedi. Tekrar deneyin") }
                }
        }
    }

    fun retryUniversities() = loadUniversities()

    fun submit() {
        val current = _state.value
        val errors = validate(current)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val result = repository.register(
                email = current.email.trim().lowercase(),
                password = current.password,
                profile = CreateProfileRequest(
                    universityId = current.universityId,
                    departmentId = current.departmentId,
                    firstName = current.firstName.trim(),
                    lastName = current.lastName.trim(),
                    studentNumber = current.studentNumber.trim(),
                ),
            )
            result
                .onSuccess { user ->
                    _state.update { it.copy(isLoading = false) }
                    sessionManager.adopt(user)
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toRegisterMessage()) }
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

    private fun edit(transform: RegisterUiState.() -> RegisterUiState) =
        _state.update { it.transform().copy(errorMessage = null) }

    private fun validate(s: RegisterUiState): Map<RegisterUiState.Field, String> =
        buildMap {
            AuthValidation.validateEmail(s.email)?.let { put(RegisterUiState.Field.EMAIL, it) }
            AuthValidation.validatePassword(s.password)?.let { put(RegisterUiState.Field.PASSWORD, it) }
            AuthValidation.validateName(s.firstName)?.let { put(RegisterUiState.Field.FIRST_NAME, it) }
            AuthValidation.validateName(s.lastName)?.let { put(RegisterUiState.Field.LAST_NAME, it) }
            AuthValidation.validateStudentNumber(s.studentNumber)
                ?.let { put(RegisterUiState.Field.STUDENT_NUMBER, it) }
            if (s.universityId.isBlank()) put(RegisterUiState.Field.UNIVERSITY, "Üniversite seçin")
            if (s.departmentId.isBlank()) put(RegisterUiState.Field.DEPARTMENT, "Bölüm seçin")
        }

    private fun Throwable.toRegisterMessage(): String = when (this) {
        is AuthError.AlreadyRegistered -> "Bu e-posta veya öğrenci numarası zaten kayıtlı"
        is AuthError.TooManyRequests -> "Çok fazla deneme yapıldı. Lütfen bir dakika sonra tekrar deneyin"
        is AuthError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        is AuthError.Invalid -> detail
        else -> "Bir hata oluştu. Lütfen tekrar deneyin"
    }
}
