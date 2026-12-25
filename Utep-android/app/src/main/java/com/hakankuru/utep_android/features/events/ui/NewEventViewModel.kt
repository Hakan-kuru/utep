package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.events.data.EventsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewEventUiState(
    val form: NewEventForm = NewEventForm(),
    val errors: Map<EventField, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val published: Boolean = false,
)

// Etkinlik oluşturma ve yayınlama tek adımdır (requirements §11.1).
@HiltViewModel
class NewEventViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
) : ViewModel() {

    private val clubId: String = checkNotNull(savedStateHandle["clubId"])

    private val _state = MutableStateFlow(NewEventUiState())
    val state: StateFlow<NewEventUiState> = _state.asStateFlow()

    fun edit(transform: (NewEventForm) -> NewEventForm) =
        _state.update { it.copy(form = transform(it.form), errorMessage = null) }

    fun submit() {
        if (_state.value.isSubmitting || _state.value.published) return

        when (val result = _state.value.form.validate()) {
            is NewEventResult.Invalid -> _state.update { it.copy(errors = result.errors, errorMessage = null) }
            is NewEventResult.Valid -> viewModelScope.launch {
                _state.update { it.copy(errors = emptyMap(), isSubmitting = true, errorMessage = null) }
                repository.create(clubId, result.request)
                    .onSuccess { _state.update { it.copy(isSubmitting = false, published = true) } }
                    .onFailure { error -> _state.update { it.copy(isSubmitting = false, errorMessage = error.toMessage()) } }
            }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Invalid -> "Etkinlik bilgilerini kontrol edin"
        is ClubError.Forbidden -> "Bu kulüpte etkinlik yayınlama yetkiniz yok"
        is ClubError.Conflict -> "Kulüp onaylı değil veya etkinlik bu durumda yayınlanamıyor"
        is ClubError.NotFound -> "Kulüp bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Etkinlik yayınlanamadı. Lütfen tekrar deneyin"
    }
}
