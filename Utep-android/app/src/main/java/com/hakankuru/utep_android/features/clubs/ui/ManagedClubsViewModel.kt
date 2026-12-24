package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import com.hakankuru.utep_android.features.clubs.data.ManagedClubDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManagedClubsUiState(
    val clubs: List<ManagedClubDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class ManagedClubsViewModel @Inject constructor(
    private val repository: ClubMembersRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ManagedClubsUiState())
    val state: StateFlow<ManagedClubsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.managedClubs()
                .onSuccess { list -> _state.update { it.copy(clubs = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = when (error) {
                                is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
                                else -> "Kulüpler yüklenemedi. Lütfen tekrar deneyin"
                            },
                        )
                    }
                }
        }
    }
}
