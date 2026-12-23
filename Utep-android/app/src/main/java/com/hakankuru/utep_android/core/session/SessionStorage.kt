package com.hakankuru.utep_android.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

// Oturumun kalıcı saklama sözleşmesi. Değer düz metin JSON'dur; şifreleme implementasyonun işi.
interface SessionStorage {
    suspend fun read(): String?
    suspend fun write(value: String?)
}

internal val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "utep_session")

// DataStore'da tutulan, Android Keystore anahtarıyla AES-256-GCM şifrelenmiş oturum.
// Anahtar cihazdan çıkarılamaz; DataStore dosyası tek başına okunamaz.
@Singleton
class SecureSessionStorage @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SessionStorage {

    override suspend fun read(): String? {
        val blob = dataStore.data.first()[BLOB_KEY] ?: return null
        // Anahtar kaybolduysa (ör. cihaz sıfırlandıysa) oturum okunamaz: yeniden giriş yapılır.
        return runCatching { decrypt(blob) }.getOrNull()
    }

    override suspend fun write(value: String?) {
        if (value == null) {
            dataStore.edit { it.remove(BLOB_KEY) }
            return
        }
        val blob = encrypt(value)
        dataStore.edit { it[BLOB_KEY] = blob }
    }

    // Biçim: base64(iv) ":" base64(şifreli veri). Her yazmada yeni IV üretilir.
    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return "${Base64.encodeToString(cipher.iv, Base64.NO_WRAP)}:" +
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(blob: String): String {
        val parts = blob.split(":", limit = 2)
        require(parts.size == 2) { "Bozuk oturum verisi" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8)
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "utep_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
        val BLOB_KEY = stringPreferencesKey("auth_session_blob")
    }
}
