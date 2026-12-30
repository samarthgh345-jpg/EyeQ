package com.eyeq.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.eyeQDataStore: DataStore<Preferences> by preferencesDataStore(name = "eyeq_settings")

data class UserSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val textScale: Float = 1.0f,
    val themeMode: String = "classic_eyeq",
    val disclaimerAccepted: Boolean = false
)

@Singleton
class UserSettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")
    }

    val settings: Flow<UserSettings> = context.eyeQDataStore.data.map { prefs ->
        UserSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
            themeMode = prefs[Keys.THEME_MODE] ?: "classic_eyeq",
            disclaimerAccepted = prefs[Keys.DISCLAIMER_ACCEPTED] ?: false
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.eyeQDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.eyeQDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setTextScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.35f)
        context.eyeQDataStore.edit { it[Keys.TEXT_SCALE] = clamped }
    }

    suspend fun setThemeMode(mode: String) {
        context.eyeQDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun clearAll() {
        context.eyeQDataStore.edit { it.clear() }
    }
}
