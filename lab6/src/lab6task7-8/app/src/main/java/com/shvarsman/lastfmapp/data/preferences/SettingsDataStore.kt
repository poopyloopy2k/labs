package com.shvarsman.lastfmapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class SettingsDataStore(private val context: Context) {
    private val dataStore = context.settingsDataStore

    val darkTheme: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[AppSettings.KEY_DARK_THEME] ?: false
    }

    val fontSize: Flow<Int> = dataStore.data.map { preferences ->
        preferences[AppSettings.KEY_FONT_SIZE] ?: 14
    }

    val language: Flow<String> = dataStore.data.map { preferences ->
        preferences[AppSettings.KEY_LANGUAGE] ?: "ru"
    }

    val lastLoginDate: Flow<Long> = dataStore.data.map { preferences ->
        preferences[AppSettings.KEY_LAST_LOGIN] ?: 0L
    }

    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[AppSettings.KEY_NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AppSettings.KEY_DARK_THEME] = enabled
        }
    }

    suspend fun setFontSize(size: Int) {
        dataStore.edit { preferences ->
            preferences[AppSettings.KEY_FONT_SIZE] = size
        }
    }

    suspend fun setLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[AppSettings.KEY_LANGUAGE] = language
        }
    }

    suspend fun updateLastLoginDate() {
        dataStore.edit { preferences ->
            preferences[AppSettings.KEY_LAST_LOGIN] = System.currentTimeMillis()
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AppSettings.KEY_NOTIFICATIONS_ENABLED] = enabled
        }
    }
}