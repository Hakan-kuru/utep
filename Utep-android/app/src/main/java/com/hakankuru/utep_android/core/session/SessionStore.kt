package com.hakankuru.utep_android.core.session

import com.hakankuru.utep_android.features.auth.data.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

// Uygulama oturumu: Firebase oturumuna karşılık gelen yerel kullanıcı profili. Kimlik bilgisi tutulmaz;
// token'ı Firebase SDK yönetir. Profil, açılışta ve giriş/kayıt sonrasında backend'den yüklenir.
@Singleton
class SessionStore @Inject constructor() {

    private val _session = MutableStateFlow<UserDto?>(null)
    val session: StateFlow<UserDto?> = _session.asStateFlow()

    // Açılıştaki oturum kontrolü bitmeden navigasyon başlamaz.
    private val _restored = MutableStateFlow(false)
    val restored: StateFlow<Boolean> = _restored.asStateFlow()

    fun current(): UserDto? = _session.value

    fun setUser(user: UserDto) {
        _session.value = user
    }

    fun clear() {
        _session.value = null
    }

    fun markRestored() {
        _restored.value = true
    }
}
