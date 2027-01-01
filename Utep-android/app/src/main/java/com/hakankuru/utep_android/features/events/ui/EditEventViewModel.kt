package com.hakankuru.utep_android.features.events.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.events.data.ApplicationTypeDto
import com.hakankuru.utep_android.features.events.data.EventDto
import com.hakankuru.utep_android.features.events.data.EventTypeDto
import com.hakankuru.utep_android.features.events.data.EventsRepository
import com.hakankuru.utep_android.features.events.data.UpdateEventRequest
import com.hakankuru.utep_android.features.events.data.formatEventDate
import com.hakankuru.utep_android.features.events.data.parseEventDate
import com.hakankuru.utep_android.features.events.data.parseIsoInstant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

data class EditEventUiState(
    val event: EventDto? = null,
    val description: String = "",
    val location: String = "",
    val onlineLink: String = "",
    // Boş bırakılırsa kontenjan değişmez.
    val capacity: String = "",
    val applicationType: ApplicationTypeDto = ApplicationTypeDto.PUBLIC,
    // "gg.aa.yyyy SS:dd" biçiminde, cihaz saat diliminde.
    val startAt: String = "",
    val endAt: String = "",
    val applicationStartAt: String = "",
    val applicationEndAt: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val formError: String? = null,
    val saved: Boolean = false,
)

// Form doğrulaması. Başvuru açıldıysa kontenjan yalnızca artırılabilir (UC02).
// Sunucu aynı kuralları ayrıca kontrol eder.
internal fun validateEditForm(
    event: EventDto,
    location: String,
    onlineLink: String,
    capacityText: String,
    now: Instant,
): String? {
    when (event.eventType) {
        EventTypeDto.PHYSICAL -> if (location.isBlank()) return "Konum boş bırakılamaz"
        EventTypeDto.ONLINE -> if (!onlineLink.trim().startsWith("http://") && !onlineLink.trim().startsWith("https://")) {
            return "Geçerli bir bağlantı girin (http:// ya da https:// ile başlamalı)"
        }
    }
    if (capacityText.isBlank()) return null
    val capacity = capacityText.trim().toIntOrNull()
    if (capacity == null || capacity <= 0) return "Kontenjan pozitif bir sayı olmalı"
    val applicationStart = parseIsoInstant(event.applicationStartAt)
    val applicationsOpen = applicationStart != null && !now.isBefore(applicationStart)
    val current = event.capacity
    if (applicationsOpen && current != null && capacity < current) {
        return "Başvuru başladıktan sonra kontenjan yalnızca artırılabilir"
    }
    return null
}

// Tarih alanları: biçim ve başvuru açıldıktan sonra başvuru başlangıcının değişmezliği. Sıralama sunucuda kontrol edilir.
internal fun validateEditDates(
    event: EventDto,
    startAt: String,
    endAt: String,
    applicationStartAt: String,
    applicationEndAt: String,
    now: Instant,
): String? {
    val fields = listOf(startAt, endAt, applicationStartAt, applicationEndAt)
    val originals = listOf(event.startAt, event.endAt, event.applicationStartAt, event.applicationEndAt).map { formatEventDate(it) }
    val changed = fields.indices.filter { fields[it].trim() != originals[it] }
    if (changed.isEmpty()) return null
    if (changed.any { parseEventDate(fields[it]) == null }) {
        return "Tarih biçimi gg.aa.yyyy SS:dd olmalı"
    }
    val applicationStart = parseIsoInstant(event.applicationStartAt)
    val applicationsOpen = applicationStart != null && !now.isBefore(applicationStart)
    if (applicationsOpen && 2 in changed) {
        return "Başvuru başladıktan sonra başvuru başlangıcı değiştirilemez"
    }
    return null
}

// Başvuru türü yalnızca başvuru başlamadan önce değiştirilebilir (UC02).
internal fun validateApplicationType(event: EventDto, applicationType: ApplicationTypeDto, now: Instant): String? {
    if (applicationType == event.applicationType) return null
    val applicationStart = parseIsoInstant(event.applicationStartAt)
    if (applicationStart != null && !now.isBefore(applicationStart)) {
        return "Başvuru başladıktan sonra başvuru türü değiştirilemez"
    }
    return null
}

@HiltViewModel
class EditEventViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val events: EventsRepository,
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow(EditEventUiState())
    val state: StateFlow<EditEventUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onDescriptionChanged(value: String) = _state.update { it.copy(description = value, formError = null) }
    fun onLocationChanged(value: String) = _state.update { it.copy(location = value, formError = null) }
    fun onOnlineLinkChanged(value: String) = _state.update { it.copy(onlineLink = value, formError = null) }
    fun onCapacityChanged(value: String) = _state.update { it.copy(capacity = value.filter(Char::isDigit), formError = null) }
    fun onApplicationTypeChanged(value: ApplicationTypeDto) = _state.update { it.copy(applicationType = value, formError = null) }
    fun onStartAtChanged(value: String) = _state.update { it.copy(startAt = value, formError = null) }
    fun onEndAtChanged(value: String) = _state.update { it.copy(endAt = value, formError = null) }
    fun onApplicationStartAtChanged(value: String) = _state.update { it.copy(applicationStartAt = value, formError = null) }
    fun onApplicationEndAtChanged(value: String) = _state.update { it.copy(applicationEndAt = value, formError = null) }

    fun retry() = load()

    fun save() {
        val current = _state.value
        val event = current.event ?: return
        if (current.isSaving) return

        val now = Instant.now()
        (validateEditForm(event, current.location, current.onlineLink, current.capacity, now)
            ?: validateEditDates(event, current.startAt, current.endAt, current.applicationStartAt, current.applicationEndAt, now)
            ?: validateApplicationType(event, current.applicationType, now))?.let { message ->
            _state.update { it.copy(formError = message) }
            return
        }

        val isPhysical = event.eventType == EventTypeDto.PHYSICAL
        // Değişmeyen tarihler gönderilmez; yalnızca değişenler güncellenir.
        fun changedDate(input: String, original: String): String? =
            if (input.trim() == original) null else parseEventDate(input)?.toString()
        val request = UpdateEventRequest(
            description = current.description.trim(),
            location = if (isPhysical) current.location.trim() else null,
            onlineLink = if (!isPhysical) current.onlineLink.trim() else null,
            capacity = current.capacity.trim().toIntOrNull(),
            startAt = changedDate(current.startAt, formatEventDate(event.startAt)),
            endAt = changedDate(current.endAt, formatEventDate(event.endAt)),
            applicationStartAt = changedDate(current.applicationStartAt, formatEventDate(event.applicationStartAt)),
            applicationEndAt = changedDate(current.applicationEndAt, formatEventDate(event.applicationEndAt)),
            applicationType = current.applicationType.takeIf { it != event.applicationType },
        )

        _state.update { it.copy(isSaving = true, formError = null) }
        viewModelScope.launch {
            events.update(eventId, request)
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { error -> _state.update { it.copy(isSaving = false, formError = error.toSaveMessage()) } }
        }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            events.detail(eventId)
                .onSuccess { event ->
                    _state.update {
                        it.copy(
                            event = event,
                            description = event.description.orEmpty(),
                            location = event.location.orEmpty(),
                            onlineLink = event.onlineLink.orEmpty(),
                            capacity = event.capacity?.toString().orEmpty(),
                            applicationType = event.applicationType,
                            startAt = formatEventDate(event.startAt),
                            endAt = formatEventDate(event.endAt),
                            applicationStartAt = formatEventDate(event.applicationStartAt),
                            applicationEndAt = formatEventDate(event.applicationEndAt),
                            isLoading = false,
                        )
                    }
                }
                .onFailure { error -> _state.update { it.copy(isLoading = false, loadError = error.toLoadMessage()) } }
        }
    }

    private fun Throwable.toLoadMessage(): String = when (this) {
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Etkinlik yüklenemedi. Tekrar deneyin"
    }

    private fun Throwable.toSaveMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu etkinliği düzenleme yetkiniz yok"
        // Etkinlik başlamış ya da bu alanlar kilitli.
        is ClubError.Conflict -> "Bu değişiklik şu an yapılamaz. Etkinlik başlamış ya da alan kilitli olabilir"
        is ClubError.Invalid -> detail
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Kaydedilemedi. Tekrar deneyin"
    }
}
