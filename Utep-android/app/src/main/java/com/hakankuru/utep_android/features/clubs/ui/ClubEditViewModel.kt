package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClubEditUiState(
    val clubName: String = "",
    val name: String = "",
    val description: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val formError: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class ClubEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ClubMembersRepository,
) : ViewModel() {

    private val clubId: String = checkNotNull(savedStateHandle["clubId"])

    private val _state = MutableStateFlow(ClubEditUiState())
    val state: StateFlow<ClubEditUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onNameChanged(value: String) = _state.update { it.copy(name = value, formError = null) }
    fun onDescriptionChanged(value: String) = _state.update { it.copy(description = value, formError = null) }

    fun retry() = load()

    fun save() {
        val current = _state.value
        if (current.isSaving || current.isLoading || current.loadError != null) return

        validateClubInfo(current.name, current.description)?.let { message ->
            _state.update { it.copy(formError = message) }
            return
        }

        _state.update { it.copy(isSaving = true, formError = null) }
        viewModelScope.launch {
            repository.updateInfo(clubId, current.name.trim(), current.description.trim())
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { error -> _state.update { it.copy(isSaving = false, formError = error.toSaveMessage()) } }
        }
    }

    // Kulüp bilgisi yönetilen kulüplerden okunur; rol kontrolü burada da yapılır.
    private fun load() {
        _state.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            repository.managedClubs()
                .onSuccess { clubs ->
                    val club = clubs.firstOrNull { it.id == clubId }
                    when {
                        club == null -> _state.update { it.copy(isLoading = false, loadError = "Kulüp bulunamadı") }
                        !canEditClubInfo(club.role) -> _state.update {
                            it.copy(isLoading = false, loadError = "Bu kulübün bilgilerini düzenleme yetkiniz yok")
                        }
                        else -> _state.update {
                            it.copy(
                                isLoading = false,
                                clubName = club.name,
                                name = club.name,
                                description = club.description.orEmpty(),
                            )
                        }
                    }
                }
                .onFailure { error -> _state.update { it.copy(isLoading = false, loadError = error.toLoadMessage()) } }
        }
    }

    private fun Throwable.toLoadMessage(): String = when (this) {
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Kulüp bilgisi yüklenemedi. Tekrar deneyin"
    }

    private fun Throwable.toSaveMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu kulübü düzenleme yetkiniz yok"
        // Kulüp onaylı değilse ya da kayıt bu durumda değilse.
        is ClubError.Conflict -> "Kulüp şu an düzenlenemez"
        is ClubError.Invalid -> detail
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Kaydedilemedi. Tekrar deneyin"
    }
}
