package com.hakankuru.utep_android.features.attendance.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.attendance.data.AttendanceRepository
import com.hakankuru.utep_android.features.attendance.data.MyAttendanceDto
import com.hakankuru.utep_android.features.attendance.data.ScanResultDto
import com.hakankuru.utep_android.features.clubs.data.ClubError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyAttendanceUiState(
    val items: List<MyAttendanceDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val scanning: Boolean = false,
    val scanMessage: String? = null,
)

@HiltViewModel
class MyAttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MyAttendanceUiState())
    val state: StateFlow<MyAttendanceUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    // Tarayıcıdan gelen QR metni. Sonuç mesajı ekranda gösterilir.
    fun onScanned(token: String) {
        _state.update { it.copy(scanning = true, scanMessage = null) }
        viewModelScope.launch {
            repository.scan(token)
                .onSuccess { result ->
                    _state.update { it.copy(scanning = false, scanMessage = result.toMessage()) }
                    load()
                }
                .onFailure { error ->
                    _state.update { it.copy(scanning = false, scanMessage = error.toScanMessage()) }
                }
        }
    }

    fun onCameraDenied() {
        _state.update { it.copy(scanMessage = "QR okutmak için kamera izni gerekli. Ayarlardan izin verebilirsiniz") }
    }

    fun onScanFailed() {
        _state.update { it.copy(scanMessage = "QR okutulamadı. Tekrar deneyin") }
    }

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.listMine()
                .onSuccess { list -> _state.update { it.copy(items = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toLoadMessage()) }
                }
        }
    }

    private fun ScanResultDto.toMessage(): String =
        if (alreadyRecorded) "Yoklamanız zaten alınmış" else "Yoklamanız alındı"

    private fun Throwable.toScanMessage(): String = when (this) {
        is ClubError.Invalid -> "QR kodu geçersiz ya da süresi dolmuş"
        is ClubError.Forbidden -> "Bu etkinlik için kabul edilmiş başvurunuz yok"
        is ClubError.Conflict -> "Yoklama şu an alınamıyor. Etkinlik devam etmiyor olabilir"
        is ClubError.NotFound -> "Etkinlik bulunamadı"
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Yoklama kaydedilemedi. Tekrar deneyin"
    }

    private fun Throwable.toLoadMessage(): String = when (this) {
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Yoklamalar yüklenemedi. Lütfen tekrar deneyin"
    }
}
