package com.hakankuru.utep_android.features.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.features.auth.data.UserDto
import com.hakankuru.utep_android.features.clubs.data.ClubMembersRepository
import com.hakankuru.utep_android.features.users.data.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val user: UserDto?,
    // Kulüp paneli yalnızca yönetici olunan kulüp varsa profilde gösterilir; yetki yine backend'de kontrol edilir.
    val hasManagedClubs: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val clubs: ClubMembersRepository,
    private val sessionManager: SessionManager,
    sessionStore: SessionStore,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState(user = sessionStore.current()?.user))
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        // Açılışta oturum ve kulüp yetkisi sunucudan doğrulanır. Token süresi dolmuşsa AuthInterceptor/TokenAuthenticator yeniler;
        // refresh token da geçersizse oturum temizlenir ve yönlendirme başlangıç ekranına gider.
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            userRepository.me()
                .onSuccess { fresh -> _state.update { it.copy(user = fresh, errorMessage = null) } }
                .onFailure { _state.update { it.copy(errorMessage = "Profil güncellenemedi") } }
        }
        viewModelScope.launch {
            clubs.managedClubs()
                .onSuccess { list -> _state.update { it.copy(hasManagedClubs = list.isNotEmpty()) } }
        }
    }

    fun signOut() = sessionManager.signOut()
}
