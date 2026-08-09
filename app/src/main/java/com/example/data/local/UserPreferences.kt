package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ideavault_user_prefs", Context.MODE_PRIVATE)

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isAppLockEnabled = MutableStateFlow(prefs.getBoolean(KEY_APP_LOCK_ENABLED, false))
    val isAppLockEnabled: StateFlow<Boolean> = _isAppLockEnabled.asStateFlow()

    private val _pinHash = MutableStateFlow<String?>(prefs.getString(KEY_PIN_HASH, null))
    val pinHash: StateFlow<String?> = _pinHash.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _isDarkMode.value = enabled
    }

    fun setAppLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, enabled).apply()
        _isAppLockEnabled.value = enabled
    }

    fun setPinCode(pin: String?) {
        if (pin != null && pin.length == 4) {
            val hash = hashPin(pin)
            prefs.edit()
                .putString(KEY_PIN_HASH, hash)
                .putBoolean(KEY_APP_LOCK_ENABLED, true)
                .apply()
            _pinHash.value = hash
            _isAppLockEnabled.value = true
        } else if (pin == null) {
            prefs.edit()
                .remove(KEY_PIN_HASH)
                .putBoolean(KEY_APP_LOCK_ENABLED, false)
                .putBoolean(KEY_BIOMETRIC_ENABLED, false)
                .apply()
            _pinHash.value = null
            _isAppLockEnabled.value = false
            _isBiometricEnabled.value = false
        }
    }

    fun verifyPin(pin: String): Boolean {
        val currentHash = _pinHash.value ?: return false
        return hashPin(pin) == currentHash
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
        _isBiometricEnabled.value = enabled
    }

    private fun hashPin(pin: String): String {
        val bytes = ("ideavault_salt_" + pin).toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_APP_LOCK_ENABLED = "key_app_lock_enabled"
        private const val KEY_PIN_HASH = "key_pin_hash"
        private const val KEY_BIOMETRIC_ENABLED = "key_biometric_enabled"
    }
}
