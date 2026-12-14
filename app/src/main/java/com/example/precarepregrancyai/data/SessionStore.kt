package com.example.precarepregrancyai.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Sign-in tokens, encrypted with an AES key that lives in the Android Keystore (it never leaves
 * the device). If a value cannot be decrypted (key lost, restored from another device) the
 * session is simply treated as signed out.
 */
class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    @Volatile
    private var cachedAccess: String? = read(KEY_ACCESS)

    @Volatile
    private var cachedRefresh: String? = read(KEY_REFRESH)

    private val _signedIn = MutableStateFlow(cachedRefresh != null)

    /** True while a refresh token is stored. Turns false on logout or when the session expires. */
    val signedIn: StateFlow<Boolean> = _signedIn.asStateFlow()

    val accessToken: String? get() = cachedAccess
    val refreshToken: String? get() = cachedRefresh

    @Synchronized
    fun save(accessToken: String, refreshToken: String) {
        cachedAccess = accessToken
        cachedRefresh = refreshToken
        prefs.edit {
            putString(KEY_ACCESS, encrypt(accessToken))
            putString(KEY_REFRESH, encrypt(refreshToken))
        }
        _signedIn.value = true
    }

    @Synchronized
    fun clear() {
        cachedAccess = null
        cachedRefresh = null
        prefs.edit { clear() }
        _signedIn.value = false
    }

    private fun read(key: String): String? {
        val stored = prefs.getString(key, null) ?: return null
        return try {
            decrypt(stored)
        } catch (e: Exception) {
            prefs.edit { clear() }
            null
        }
    }

    // ---- crypto

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val iv = cipher.iv
        val body = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv + body, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes, 0, IV_BYTES))
        return String(cipher.doFinal(bytes, IV_BYTES, bytes.size - IV_BYTES), Charsets.UTF_8)
    }

    private companion object {
        const val FILE = "precare_session"
        const val KEY_ACCESS = "access"
        const val KEY_REFRESH = "refresh"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "precare_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
    }
}

/** Small non-secret, device-local preferences. */
class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("precare_prefs", Context.MODE_PRIVATE)

    var permissionsAsked: Boolean
        get() = prefs.getBoolean("permissions_asked", false)
        set(value) = prefs.edit { putBoolean("permissions_asked", value) }

    var reportReminders: Boolean
        get() = prefs.getBoolean("report_reminders", true)
        set(value) = prefs.edit { putBoolean("report_reminders", value) }

    var pushNotifications: Boolean
        get() = prefs.getBoolean("push_notifications", true)
        set(value) = prefs.edit { putBoolean("push_notifications", value) }
}
