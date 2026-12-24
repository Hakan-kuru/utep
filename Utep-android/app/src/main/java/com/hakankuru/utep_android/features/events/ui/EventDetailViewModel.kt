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

data class EventDetailUiState(
    val event: EventDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow(EventDetailUiState())
    val state: StateFlow<EventDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.detail(eventId)
                .onSuccess { event -> _state.update { it.copy(event = event, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Etkinlik yüklenemedi. Lütfen tekrar deneyin"
    }
}
