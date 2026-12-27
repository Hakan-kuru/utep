package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.applications.data.ApplicationsRepository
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
    val isActing: Boolean = false,
    val actionMessage: String? = null,
)

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
    private val applications: ApplicationsRepository,
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow(EventDetailUiState())
    val state: StateFlow<EventDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    fun apply() = act { applications.apply(eventId) }

    fun withdraw() = act { applications.withdraw(eventId) }

    private fun act(call: suspend () -> Result<*>) {
        if (_state.value.isActing) return
        viewModelScope.launch {
            _state.update { it.copy(isActing = true, actionMessage = null) }
            call()
                .onSuccess {
                    // Başvuru durumu sunucudan yeniden okunur; yerelde tahmin yürütülmez.
                    _state.update { it.copy(isActing = false) }
                    load()
                }
                .onFailure { error ->
                    _state.update { it.copy(isActing = false, actionMessage = error.toActionMessage()) }
                }
        }
    }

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

    private fun Throwable.toActionMessage(): String = when (this) {
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        // Sunucu 409 döner: pencere kapandı, etkinlik başladı, kontenjan veya mevcut başvuru gibi bir kural tuttu.
        is ClubError.Conflict -> "Bu işlem şu an yapılamıyor. Başvuru penceresini ve mevcut başvurunuzu kontrol edin"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
