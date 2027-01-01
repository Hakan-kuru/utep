package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.PresidencyRepository
import com.hakankuru.utep_android.features.clubs.data.PresidencyTransferDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PresidencyUiState(
    val myUserId: String = "",
    val myRole: ClubRoleDto? = null,
    // Kullanıcı kimliği -> "Ad Soyad"; talep kartında aday adını göstermek için.
    val memberNames: Map<String, String> = emptyMap(),
    val candidates: List<ClubMemberDto> = emptyList(),
    val transfers: List<PresidencyTransferDto> = emptyList(),
    val selectedCandidateId: String? = null,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val busy: Boolean = false,
    val actionMessage: String? = null,
)

@HiltViewModel
class PresidencyViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val members: ClubMembersRepository,
    private val presidency: PresidencyRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val clubId: String = checkNotNull(savedStateHandle["clubId"])

    private val _state = MutableStateFlow(PresidencyUiState())
    val state: StateFlow<PresidencyUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    fun selectCandidate(userId: String) = _state.update { it.copy(selectedCandidateId = userId, actionMessage = null) }

    fun requestTransfer() {
        val candidate = _state.value.selectedCandidateId ?: return
        runAction {
            presidency.request(clubId, candidate)
                .onSuccess { _state.update { it.copy(selectedCandidateId = null, actionMessage = "Devir talebi gönderildi") } }
        }
    }

    fun cancel(transferId: String) = runAction {
        presidency.cancel(transferId)
            .onSuccess { _state.update { it.copy(actionMessage = "Devir talebi iptal edildi") } }
    }

    private fun runAction(call: suspend () -> Result<*>) {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, actionMessage = null) }
            call()
                .onSuccess {
                    _state.update { it.copy(busy = false) }
                    load(keepMessage = true)
                }
                .onFailure { error ->
                    _state.update { it.copy(busy = false, actionMessage = error.toActionMessage()) }
                }
        }
    }

    private fun load(keepMessage: Boolean = false) {
        _state.update { it.copy(isLoading = true, loadError = null, actionMessage = if (keepMessage) it.actionMessage else null) }
        viewModelScope.launch {
            val myId = sessionStore.current()?.id
            val memberResult = members.members(clubId)
            val transferResult = presidency.listForClub(clubId)
            if (memberResult.isFailure || transferResult.isFailure) {
                val error = memberResult.exceptionOrNull() ?: transferResult.exceptionOrNull()
                _state.update { it.copy(isLoading = false, loadError = error.toLoadMessage()) }
                return@launch
            }
            val all = memberResult.getOrDefault(emptyList())
            val myRole = all.firstOrNull { it.user.id == myId }?.role
            val candidates = if (myId == null) emptyList() else transferCandidates(all, myId)
            _state.update {
                it.copy(
                    myUserId = myId.orEmpty(),
                    myRole = myRole,
                    memberNames = all.associate { m -> m.user.id to "${m.user.firstName} ${m.user.lastName}" },
                    candidates = candidates,
                    transfers = transferResult.getOrDefault(emptyList()),
                    selectedCandidateId = it.selectedCandidateId?.takeIf { id -> candidates.any { c -> c.user.id == id } },
                    isLoading = false,
                )
            }
        }
    }

    private fun Throwable?.toLoadMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu kulübün devir ekranını görme yetkiniz yok"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Devir bilgileri yüklenemedi. Tekrar deneyin"
    }

    private fun Throwable.toActionMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu işlem için yetkiniz yok"
        // Bekleyen bir talep zaten var ya da talep artık bekleyen durumda değil.
        is ClubError.Conflict -> "Bekleyen bir devir talebi zaten var ya da bu talep artık değiştirilemez"
        is ClubError.Invalid -> detail
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
