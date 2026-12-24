package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.ClubMemberDto
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import com.hakankuru.utep_android.features.clubs.data.ClubRoleDto
import com.hakankuru.utep_android.features.clubs.data.MemberCandidateDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Backend: aday aramanın en az 2 karakteri var (clubs.schemas.ts).
private const val QUERY_MIN = 2

data class ClubMembersUiState(
    val members: List<ClubMemberDto> = emptyList(),
    val query: String = "",
    val candidates: List<MemberCandidateDto> = emptyList(),
    val isLoading: Boolean = false,
    val busy: Boolean = false,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class ClubMembersViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ClubMembersRepository,
) : ViewModel() {

    val clubId: String = checkNotNull(savedStateHandle["clubId"])

    // Rol, kulüp listesinden gelen kullanıcının kendi rolüdür; işlem kurallarını belirler.
    val myRole: ClubRoleDto = savedStateHandle.get<String>("role")
        ?.let { runCatching { ClubRoleDto.valueOf(it) }.getOrNull() }
        ?: ClubRoleDto.MANAGER

    private val _state = MutableStateFlow(ClubMembersUiState())
    val state: StateFlow<ClubMembersUiState> = _state.asStateFlow()

    init {
        loadMembers()
    }

    fun onQueryChanged(value: String) = _state.update { it.copy(query = value, errorMessage = null) }

    fun search() {
        val query = _state.value.query.trim()
        if (query.length < QUERY_MIN) {
            _state.update { it.copy(errorMessage = "En az $QUERY_MIN karakter girin") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.candidates(clubId, query)
                .onSuccess { list -> _state.update { it.copy(candidates = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    fun assign(candidate: MemberCandidateDto, role: ClubRoleDto) = act(
        successMessage = "${candidate.firstName} ${candidate.lastName} ${role.label()} olarak atandı",
    ) { repository.addMember(clubId, candidate.id, role) }

    fun remove(member: ClubMemberDto) = act(
        successMessage = "${member.user.firstName} ${member.user.lastName} kulüpten çıkarıldı",
    ) { repository.removeMember(clubId, member.user.id) }

    private fun loadMembers() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            repository.members(clubId)
                .onSuccess { list -> _state.update { it.copy(members = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    // Başarıdan sonra üye listesi yeniden yüklenir; arama açıksa sonuçlar da güncellenir.
    private fun act(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true, infoMessage = null, errorMessage = null) }
            block()
                .onSuccess {
                    _state.update { it.copy(busy = false, infoMessage = successMessage) }
                    loadMembersSuspend()
                    if (_state.value.candidates.isNotEmpty()) search()
                }
                .onFailure { error ->
                    _state.update { it.copy(busy = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private suspend fun loadMembersSuspend() {
        repository.members(clubId)
            .onSuccess { list -> _state.update { it.copy(members = list) } }
            .onFailure { error -> _state.update { it.copy(errorMessage = error.toMessage()) } }
    }

    private fun ClubRoleDto.label(): String = when (this) {
        ClubRoleDto.PRESIDENT -> "başkan"
        ClubRoleDto.VICE_PRESIDENT -> "başkan yardımcısı"
        ClubRoleDto.MANAGER -> "yönetici"
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Invalid -> detail
        is ClubError.Forbidden -> "Bu işlem için kulüpte yetkiniz yok"
        is ClubError.Conflict -> "Başkanın rolü yalnızca başkanlık devriyle değişir"
        is ClubError.NotFound -> "Kulüp ya da kullanıcı bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
