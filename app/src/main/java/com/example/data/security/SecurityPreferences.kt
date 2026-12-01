package com.example.data.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tasleemDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasleem_security_prefs")

data class SecuritySettings(
    val biometricLockEnabled: Boolean = true,
    val restrictedGamesLockEnabled: Boolean = false,
    val totalFocusMinutes: Int = 0
)

class SecurityPreferences(private val context: Context) {

    companion object {
        const val RESTRICTED_ACCESS_KEY = "Ayangamer95"
        private val KEY_BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock_enabled")
        private val KEY_RESTRICTED_GAMES = booleanPreferencesKey("restricted_games_lock")
        private val KEY_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")

        fun verifyAccessKey(input: String): Boolean {
            return input.trim() == RESTRICTED_ACCESS_KEY
        }
    }

    val settingsFlow: Flow<SecuritySettings> = context.tasleemDataStore.data.map { prefs ->
        SecuritySettings(
            biometricLockEnabled = prefs[KEY_BIOMETRIC_LOCK] ?: true,
            restrictedGamesLockEnabled = prefs[KEY_RESTRICTED_GAMES] ?: false,
            totalFocusMinutes = prefs[KEY_FOCUS_MINUTES] ?: 0
        )
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_LOCK] = enabled
        }
    }

    suspend fun setRestrictedGamesLockEnabled(enabled: Boolean) {
        context.tasleemDataStore.edit { prefs ->
            prefs[KEY_RESTRICTED_GAMES] = enabled
        }
    }

    suspend fun addFocusMinutes(minutes: Int) {
        if (minutes <= 0) return
        context.tasleemDataStore.edit { prefs ->
            val current = prefs[KEY_FOCUS_MINUTES] ?: 0
            prefs[KEY_FOCUS_MINUTES] = current + minutes
        }
    }
}
