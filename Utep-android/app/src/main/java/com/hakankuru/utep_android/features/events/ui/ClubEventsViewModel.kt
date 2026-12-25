package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClubEventsUiState(
    val events: List<EventDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

// Kulübün etkinlikleri (yönetici görünümü). Liste PUBLISHED ve COMPLETED etkinlikleri döner.
@HiltViewModel
class ClubEventsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
) : ViewModel() {

    private val clubId: String = checkNotNull(savedStateHandle["clubId"])

    private val _state = MutableStateFlow(ClubEventsUiState())
    val state: StateFlow<ClubEventsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.forClub(clubId)
                .onSuccess { list -> _state.update { it.copy(events = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = when (error) {
                                is ClubError.Forbidden -> "Bu kulübün etkinliklerini görme yetkiniz yok"
                                is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
                                else -> "Etkinlikler yüklenemedi. Lütfen tekrar deneyin"
                            },
                        )
                    }
                }
        }
    }
}
