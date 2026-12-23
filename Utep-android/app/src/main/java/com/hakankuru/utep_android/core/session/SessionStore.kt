package com.hakankuru.utep_android.core.session

import com.hakankuru.utep_android.core.di.ApplicationScope
import com.hakankuru.utep_android.features.auth.data.AuthResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class TokenPair(val accessToken: String, val refreshToken: String)

// Aktif oturum. Bellekteki değer tek doğruluk kaynağıdır; kalıcı kopya SessionStorage'a arka planda yazılır.
@Singleton
class SessionStore @Inject constructor(
    private val storage: SessionStorage,
    private val json: Json,
    @ApplicationScope private val scope: CoroutineScope,
) {

    private val _session = MutableStateFlow<AuthResponse?>(null)
    val session: StateFlow<AuthResponse?> = _session.asStateFlow()

    // Açılıştaki geri yükleme bitmeden navigasyon başlamaz; yoksa oturum "yokmuş" gibi görünür.
    private val _restored = MutableStateFlow(false)
    val restored: StateFlow<Boolean> = _restored.asStateFlow()

    // save/clear geri yüklemeden önce çağrılırsa, eski kalıcı değer bu değişikliğin üzerine yazmaz.
    private var changedBeforeRestore = false

    init {
        scope.launch {
            val stored = storage.read()?.let { raw ->
                runCatching { json.decodeFromString<AuthResponse>(raw) }.getOrNull()
            }
            synchronized(this@SessionStore) {
                if (!changedBeforeRestore) _session.value = stored
                _restored.value = true
            }
        }
    }

    @Synchronized
    fun current(): AuthResponse? = _session.value

    @Synchronized
    fun save(response: AuthResponse) {
        write(response)
    }

    // Yenilenen token çifti: kullanıcı ve oturum aynı kalır.
    @Synchronized
    fun updateTokens(tokens: TokenPair) {
        val current = _session.value ?: return
        write(current.copy(accessToken = tokens.accessToken, refreshToken = tokens.refreshToken))
    }

    @Synchronized
    fun clear() {
        write(null)
    }

    private fun write(response: AuthResponse?) {
        changedBeforeRestore = true
        _session.value = response
        val encoded = response?.let { json.encodeToString(it) }
        // Scope tek iş parçacıklı olduğundan yazmalar gönderildikleri sırayla uygulanır.
        scope.launch { storage.write(encoded) }
    }
}
