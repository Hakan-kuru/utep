package com.hakankuru.utep_android.features.applications.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.applications.data.ApplicationsRepository
import com.hakankuru.utep_android.features.applications.data.MyApplicationDto
import com.hakankuru.utep_android.features.clubs.data.ClubError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MyApplicationsUiState(
    val applications: List<MyApplicationDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class MyApplicationsViewModel @Inject constructor(
    private val repository: ApplicationsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MyApplicationsUiState())
    val state: StateFlow<MyApplicationsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() = load()

    private fun load() {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.listMine()
                .onSuccess { list -> _state.update { it.copy(applications = list, isLoading = false) } }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Başvurularınız yüklenemedi. Lütfen tekrar deneyin"
    }
}
