package com.hakankuru.utep_android.features.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.admin.data.AdminClubCreationRepository
import com.hakankuru.utep_android.features.admin.data.AdminUserDto
import com.hakankuru.utep_android.features.clubs.data.ClubError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Backend kuralları (admin.schemas.ts, clubs.schemas.ts): ad 2–120, açıklama en fazla 2000 karakter, arama en az 2 karakter.
private const val NAME_MIN = 2
private const val NAME_MAX = 120
private const val DESCRIPTION_MAX = 2000
private const val QUERY_MIN = 2

data class AdminCreateClubUiState(
    val name: String = "",
    val description: String = "",
    val nameError: String? = null,
    val query: String = "",
    val results: List<AdminUserDto> = emptyList(),
    val president: AdminUserDto? = null,
    val presidentError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val createdName: String? = null,
) {
    val canSubmit: Boolean
        get() = !isLoading && createdName == null
}

@HiltViewModel
class AdminCreateClubViewModel @Inject constructor(
    private val repository: AdminClubCreationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AdminCreateClubUiState())
    val state: StateFlow<AdminCreateClubUiState> = _state.asStateFlow()

    fun onNameChanged(value: String) =
        _state.update { it.copy(name = value, nameError = null, errorMessage = null) }

    fun onDescriptionChanged(value: String) =
        _state.update { it.copy(description = value, errorMessage = null) }

    fun onQueryChanged(value: String) = _state.update { it.copy(query = value, errorMessage = null) }

    fun search() {
        val query = _state.value.query.trim()
        if (query.length < QUERY_MIN) {
            _state.update { it.copy(errorMessage = "Aramak için en az $QUERY_MIN karakter girin") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.searchUsers(query)
                .onSuccess { list -> _state.update { it.copy(results = list, isLoading = false) } }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) } }
        }
    }

    fun selectPresident(user: AdminUserDto) =
        _state.update { it.copy(president = user, presidentError = null) }

    fun submit() {
        val current = _state.value
        val name = current.name.trim()
        val description = current.description.trim().ifEmpty { null }
        val president = current.president

        val nameError = when {
            name.length < NAME_MIN -> "Kulüp adı en az $NAME_MIN karakter olmalı"
            name.length > NAME_MAX -> "Kulüp adı en fazla $NAME_MAX karakter olabilir"
            else -> null
        }
        val descriptionError = if (current.description.trim().length > DESCRIPTION_MAX) {
            "Açıklama en fazla $DESCRIPTION_MAX karakter olabilir"
        } else {
            null
        }
        val presidentError = if (president == null) "Başkan olacak kullanıcıyı seçin" else null

        if (nameError != null || presidentError != null || descriptionError != null) {
            _state.update {
                it.copy(nameError = nameError, presidentError = presidentError, errorMessage = descriptionError)
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            repository.createClub(name, description, requireNotNull(president).id)
                .onSuccess { club -> _state.update { it.copy(isLoading = false, createdName = club.name) } }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) } }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Invalid -> detail
        is ClubError.Forbidden -> "Bu işlem için admin yetkisi gerekiyor"
        is ClubError.NotFound -> "Seçilen kullanıcı bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
