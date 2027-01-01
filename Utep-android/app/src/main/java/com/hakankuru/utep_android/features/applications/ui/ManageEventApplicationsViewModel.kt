package com.hakankuru.utep_android.features.applications.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationDto
import com.hakankuru.utep_android.features.applications.data.ManagerApplicationsRepository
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

data class ManageEventApplicationsUiState(
    val event: EventDto? = null,
    val applications: List<ManagerApplicationDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actingOn: String? = null,
    val actionMessage: String? = null,
    // Etkinlik silinince true olur; ekran geri döner.
    val deleted: Boolean = false,
)

@HiltViewModel
class ManageEventApplicationsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val events: EventsRepository,
    private val applications: ManagerApplicationsRepository,
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow(ManageEventApplicationsUiState())
    val state: StateFlow<ManageEventApplicationsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    fun accept(applicationId: String) = decide(applicationId) { applications.accept(applicationId) }

    fun reject(applicationId: String) = decide(applicationId) { applications.reject(applicationId) }

    fun waitlist(applicationId: String) = decide(applicationId) { applications.waitlist(applicationId) }

    // Yalnızca UC02 kuralına uygunsa ekranda gösterilir; sunucu yine kontrol eder.
    fun cancelEvent() = eventAction { events.cancel(eventId) }

    fun deleteEvent() = eventAction { events.delete(eventId).onSuccess { _state.update { it.copy(deleted = true) } } }

    private fun eventAction(call: suspend () -> Result<*>) {
        if (_state.value.actingOn != null) return
        viewModelScope.launch {
            _state.update { it.copy(actingOn = eventId, actionMessage = null) }
            call()
                .onSuccess {
                    _state.update { it.copy(actingOn = null) }
                    if (!_state.value.deleted) load()
                }
                .onFailure { error ->
                    _state.update { it.copy(actingOn = null, actionMessage = error.toEventActionMessage()) }
                }
        }
    }

    private fun Throwable.toEventActionMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu etkinlik için yetkiniz yok"
        // Başlamış etkinlik ya da başvurusu olan etkinlik silinemez.
        is ClubError.Conflict -> "Bu işlem şu an yapılamaz. Etkinlik başlamış ya da başvuru kaydı olabilir"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }

    private fun decide(applicationId: String, call: suspend () -> Result<*>) {
        if (_state.value.actingOn != null) return
        viewModelScope.launch {
            _state.update { it.copy(actingOn = applicationId, actionMessage = null) }
            call()
                .onSuccess {
                    _state.update { it.copy(actingOn = null) }
                    load()
                }
                .onFailure { error ->
                    _state.update { it.copy(actingOn = null, actionMessage = error.toActionMessage()) }
                }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val event = events.detail(eventId)
            val list = applications.forEvent(eventId)
            if (event.isSuccess && list.isSuccess) {
                _state.update {
                    it.copy(
                        event = event.getOrNull(),
                        applications = list.getOrDefault(emptyList()),
                        isLoading = false,
                    )
                }
            } else {
                val error = event.exceptionOrNull() ?: list.exceptionOrNull()
                _state.update { it.copy(isLoading = false, errorMessage = error.toLoadMessage()) }
            }
        }
    }

    private fun Throwable?.toLoadMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu etkinliğin başvurularını görme yetkiniz yok"
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Başvurular yüklenemedi. Lütfen tekrar deneyin"
    }

    private fun Throwable.toActionMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu işlem için kulüpte yetkiniz yok"
        // Kontenjan dolu, geçiş kuralı tutmuyor ya da etkinlik başladı.
        is ClubError.Conflict -> "Bu karar şu an uygulanamıyor. Kontenjanı ve başvuru durumunu kontrol edin"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
