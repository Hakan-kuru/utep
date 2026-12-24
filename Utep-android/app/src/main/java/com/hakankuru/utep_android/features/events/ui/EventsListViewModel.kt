package com.hakankuru.utep_android.features.events.ui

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

data class EventsListUiState(
    val events: List<EventDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class EventsListViewModel @Inject constructor(
    private val repository: EventsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EventsListUiState())
    val state: StateFlow<EventsListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.upcoming()
                .onSuccess { list -> _state.update { it.copy(events = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Etkinlikler yüklenemedi. Lütfen tekrar deneyin"
    }
}
