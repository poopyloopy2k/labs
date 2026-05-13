package com.shvarsman.lastfmapp.data.repository

import com.shvarsman.lastfmapp.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDataStore: SettingsDataStore) {
    val darkTheme: Flow<Boolean> = settingsDataStore.darkTheme
    val fontSize: Flow<Int> = settingsDataStore.fontSize
    val language: Flow<String> = settingsDataStore.language
    val lastLoginDate: Flow<Long> = settingsDataStore.lastLoginDate
    val notificationsEnabled: Flow<Boolean> = settingsDataStore.notificationsEnabled

    suspend fun setDarkTheme(enabled: Boolean) = settingsDataStore.setDarkTheme(enabled)
    suspend fun setFontSize(size: Int) = settingsDataStore.setFontSize(size)
    suspend fun setLanguage(language: String) = settingsDataStore.setLanguage(language)
    suspend fun updateLastLoginDate() = settingsDataStore.updateLastLoginDate()
    suspend fun setNotificationsEnabled(enabled: Boolean) = settingsDataStore.setNotificationsEnabled(enabled)
}