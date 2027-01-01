package com.hakankuru.utep_android.features.attendance.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.attendance.data.AttendanceRepository
import com.hakankuru.utep_android.features.attendance.data.EventAttendanceDto
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.events.data.MyAttendanceStatusDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Backend QR penceresi 30 saniye; token bu aralıkla yenilenir.
private const val QR_REFRESH_MILLIS = 15_000L

data class ManageEventAttendanceUiState(
    val qrToken: String? = null,
    val qrMessage: String? = null,
    val items: List<EventAttendanceDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actingOn: String? = null,
    val actionMessage: String? = null,
)

@HiltViewModel
class ManageEventAttendanceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AttendanceRepository,
) : ViewModel() {

    private val eventId: String = checkNotNull(savedStateHandle["eventId"])

    private val _state = MutableStateFlow(ManageEventAttendanceUiState())
    val state: StateFlow<ManageEventAttendanceUiState> = _state.asStateFlow()

    private var qrJob: Job? = null

    init {
        load()
        startQrRefresh()
    }

    fun refresh() = load()

    fun markAttended(attendanceId: String) = update(attendanceId, MyAttendanceStatusDto.ATTENDED)

    fun markNotAttended(attendanceId: String) = update(attendanceId, MyAttendanceStatusDto.NOT_ATTENDED)

    // QR, etkinlik devam ederken periyodik olarak yenilenir. Etkinlik dışındaysa sunucu 409 döner ve mesaj gösterilir.
    private fun startQrRefresh() {
        qrJob?.cancel()
        qrJob = viewModelScope.launch {
            while (true) {
                repository.currentQr(eventId)
                    .onSuccess { qr -> _state.update { it.copy(qrToken = qr.token, qrMessage = null) } }
                    .onFailure { error ->
                        _state.update { it.copy(qrToken = null, qrMessage = error.toQrMessage()) }
                    }
                delay(QR_REFRESH_MILLIS)
            }
        }
    }

    private fun update(attendanceId: String, status: MyAttendanceStatusDto) {
        if (_state.value.actingOn != null) return
        viewModelScope.launch {
            _state.update { it.copy(actingOn = attendanceId, actionMessage = null) }
            repository.update(attendanceId, status)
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
            repository.listForEvent(eventId)
                .onSuccess { list -> _state.update { it.copy(items = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toLoadMessage()) }
                }
        }
    }

    private fun Throwable.toQrMessage(): String = when (this) {
        is ClubError.Conflict -> "QR yalnızca etkinlik devam ederken gösterilir"
        is ClubError.Forbidden -> "Bu etkinlik için yoklama yönetme yetkiniz yok"
        is ClubError.Network -> "Sunucuya ulaşılamadı"
        else -> "QR alınamadı"
    }

    private fun Throwable.toLoadMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu etkinliğin yoklamasını görme yetkiniz yok"
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Yoklama listesi yüklenemedi. Lütfen tekrar deneyin"
    }

    private fun Throwable.toActionMessage(): String = when (this) {
        is ClubError.Forbidden -> "Bu işlem için yetkiniz yok"
        // Etkinlik bitmeden "katılmadı" yazılamaz; iptal edilmiş etkinlikte değişiklik yapılamaz.
        is ClubError.Conflict -> "Bu yoklama şu an değiştirilemez. Etkinlik durumunu kontrol edin"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "İşlem tamamlanamadı. Lütfen tekrar deneyin"
    }
}
