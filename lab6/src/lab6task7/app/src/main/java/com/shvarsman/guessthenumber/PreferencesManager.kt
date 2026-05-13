package com.shvarsman.guessthenumber

import android.content.Context
import java.util.UUID

class PreferencesManager(context: Context) {
    private val appPrefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    private val userPrefs = context.getSharedPreferences("user_profile", Context.MODE_PRIVATE)

    // Файл 1: Настройки приложения
    fun incrementLaunchCount() {
        val count = appPrefs.getInt("launch_count", 0)
        appPrefs.edit().putInt("launch_count", count + 1).apply()
    }

    fun getLaunchCount(): Int = appPrefs.getInt("launch_count", 0)

    fun getOrCreateAppId(): String {
        var id = appPrefs.getString("unique_id", null)
        if (id == null) {
            id = UUID.randomUUID().toString()
            appPrefs.edit().putString("unique_id", id).apply()
        }
        return id
    }

    var bestScore: Int
        get() = appPrefs.getInt("best_score", 100) // По умолчанию 100 попыток (хуже некуда)
        set(value) = appPrefs.edit().putInt("best_score", value).apply()

    // Файл 2: Профиль пользователя
    fun saveUserCredentials(email: String, pass: String) {
        userPrefs.edit()
            .putString("email", email)
            .putString("password", pass)
            .putBoolean("is_logged_in", true)
            .apply()
    }

    fun isLoggedIn(): Boolean = userPrefs.getBoolean("is_logged_in", false)
}