package com.hakankuru.utep_android.features.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.admin.data.AdminClubApplicationDto
import com.hakankuru.utep_android.features.admin.data.AdminClubApplicationRepository
import com.hakankuru.utep_android.features.clubs.data.ClubError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminClubApprovalsUiState(
    val clubs: List<AdminClubApplicationDto> = emptyList(),
    val isLoading: Boolean = false,
    // Üzerinde işlem yapılan kulüp: o satırın butonları kilitlenir.
    val busyClubId: String? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class AdminClubApprovalsViewModel @Inject constructor(
    private val repository: AdminClubApplicationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AdminClubApprovalsUiState())
    val state: StateFlow<AdminClubApprovalsUiState> = _state.asStateFlow()

    init {
        load()
    }

    // Kullanıcının başlattığı yenileme: önceki hata mesajını da temizler.
    fun refresh() {
        _state.update { it.copy(errorMessage = null) }
        load()
    }

    // Hata mesajına dokunmaz: 409 sonrası yenileme, kullanıcıya gösterilen açıklamayı silmemeli.
    private fun load() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            repository.pendingApplications()
                .onSuccess { list -> _state.update { it.copy(clubs = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    fun approve(clubId: String) = act(clubId, "Kulüp onaylandı") { repository.approve(clubId) }

    fun reject(clubId: String) = act(clubId, "Kulüp reddedildi") { repository.reject(clubId) }

    private fun act(
        clubId: String,
        successMessage: String,
        request: suspend () -> Result<*>,
    ) {
        if (_state.value.busyClubId != null) return

        _state.update { it.copy(busyClubId = clubId, infoMessage = null, errorMessage = null) }
        viewModelScope.launch {
            request()
                .onSuccess {
                    // Karar verilen kulüp artık bekleyen listede değil.
                    _state.update {
                        it.copy(
                            clubs = it.clubs.filterNot { club -> club.id == clubId },
                            busyClubId = null,
                            infoMessage = successMessage,
                        )
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(busyClubId = null, errorMessage = error.toMessage()) }
                    // Durum başka biri tarafından değişmiş olabilir (409); listeyi yenile.
                    if (error is ClubError.Conflict) load()
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Conflict -> "Kulüp artık beklemede değil. Liste yenileniyor"
        is ClubError.NotFound -> "Kulüp bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
