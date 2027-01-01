package com.hakankuru.utep_android.features.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.admin.data.AdminPresidencyRepository
import com.hakankuru.utep_android.features.admin.data.AdminPresidencyTransferDto
import com.hakankuru.utep_android.features.clubs.data.ClubError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminPresidencyUiState(
    val transfers: List<AdminPresidencyTransferDto> = emptyList(),
    val isLoading: Boolean = false,
    // Üzerinde işlem yapılan talep: o satırın butonları kilitlenir.
    val busyId: String? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class AdminPresidencyViewModel @Inject constructor(
    private val repository: AdminPresidencyRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AdminPresidencyUiState())
    val state: StateFlow<AdminPresidencyUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    fun approve(transferId: String) = decide(transferId, "Devir onaylandı") { repository.approve(transferId) }

    fun reject(transferId: String) = decide(transferId, "Devir talebi reddedildi") { repository.reject(transferId) }

    private fun decide(transferId: String, success: String, call: suspend () -> Result<*>) {
        if (_state.value.busyId != null) return
        viewModelScope.launch {
            _state.update { it.copy(busyId = transferId, infoMessage = null, errorMessage = null) }
            call()
                .onSuccess {
                    _state.update { it.copy(busyId = null, infoMessage = success) }
                    load(keepInfo = true)
                }
                .onFailure { error ->
                    _state.update { it.copy(busyId = null, errorMessage = error.toDecisionMessage()) }
                }
        }
    }

    private fun load(keepInfo: Boolean = false) {
        _state.update { it.copy(isLoading = true, errorMessage = null, infoMessage = if (keepInfo) it.infoMessage else null) }
        viewModelScope.launch {
            repository.pending()
                .onSuccess { list -> _state.update { it.copy(transfers = list, isLoading = false) } }
                .onFailure { error -> _state.update { it.copy(isLoading = false, errorMessage = error.toLoadMessage()) } }
        }
    }

    private fun Throwable.toLoadMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu ekrana yalnızca yönetici erişebilir"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Devir talepleri yüklenemedi. Lütfen tekrar deneyin"
    }

    private fun Throwable.toDecisionMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu işlem için yönetici yetkisi gerekli"
        // Onay: kulübün aktif başkanı yoksa ya da aday artık aktif üye değilse yapılamaz.
        is ClubError.Conflict -> "Talep şu an işlenemiyor. Kulübün aktif başkanı olmayabilir ya da aday artık üye olmayabilir"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
