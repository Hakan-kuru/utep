package com.hakankuru.utep_android.features.clubs.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.features.clubs.data.ClubError
import com.hakankuru.utep_android.features.clubs.data.ClubApplicationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Backend kuralları (clubs.schemas.ts): ad 2–120 karakter, açıklama en fazla 2000 karakter.
private const val NAME_MIN = 2
private const val NAME_MAX = 120
private const val DESCRIPTION_MAX = 2000

data class ClubApplicationUiState(
    val name: String = "",
    val description: String = "",
    val nameError: String? = null,
    val descriptionError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val submitted: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !isLoading && !submitted
}

@HiltViewModel
class ClubApplicationViewModel @Inject constructor(
    private val repository: ClubApplicationRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ClubApplicationUiState())
    val state: StateFlow<ClubApplicationUiState> = _state.asStateFlow()

    fun onNameChanged(value: String) =
        _state.update { it.copy(name = value, nameError = null, errorMessage = null) }

    fun onDescriptionChanged(value: String) =
        _state.update { it.copy(description = value, descriptionError = null, errorMessage = null) }

    fun submit() {
        val current = _state.value
        if (!current.canSubmit) return

        val name = current.name.trim()
        val description = current.description.trim()
        val nameError = when {
            name.length < NAME_MIN -> "Kulüp adı en az $NAME_MIN karakter olmalı"
            name.length > NAME_MAX -> "Kulüp adı en fazla $NAME_MAX karakter olabilir"
            else -> null
        }
        val descriptionError = if (description.length > DESCRIPTION_MAX) {
            "Açıklama en fazla $DESCRIPTION_MAX karakter olabilir"
        } else {
            null
        }
        if (nameError != null || descriptionError != null) {
            _state.update { it.copy(nameError = nameError, descriptionError = descriptionError) }
            return
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.apply(name = name, description = description.ifEmpty { null })
                .onSuccess {
                    _state.update { it.copy(isLoading = false, submitted = true) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, errorMessage = error.toMessage()) }
                }
        }
    }

    private fun Throwable.toMessage(): String = when (this) {
        is ClubError.Invalid -> detail
        is ClubError.Network -> "Sunucuya ulaşılamadı. Bağlantınızı kontrol edin"
        else -> "Başvuru gönderilemedi. Lütfen tekrar deneyin"
    }
}
