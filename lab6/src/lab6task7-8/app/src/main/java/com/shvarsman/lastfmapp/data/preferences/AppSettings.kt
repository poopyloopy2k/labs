package com.shvarsman.lastfmapp.data.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object AppSettings {
    val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    val KEY_FONT_SIZE = intPreferencesKey("font_size")
    val KEY_LANGUAGE = stringPreferencesKey("language")
    val KEY_LAST_LOGIN = longPreferencesKey("last_login_date")
    val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
}