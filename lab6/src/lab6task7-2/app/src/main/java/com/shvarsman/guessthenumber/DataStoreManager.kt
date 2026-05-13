package com.shvarsman.guessthenumber

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

// Расширения для создания двух разных файлов
val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")
val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

class DataStoreManager(private val context: Context) {

    // Ключи для app_settings
    private object AppKeys {
        val LAUNCH_COUNT = intPreferencesKey("launch_count")
        val UNIQUE_ID = stringPreferencesKey("unique_id")
        val BEST_SCORE = intPreferencesKey("best_score")
    }

    // Ключи для user_profile
    private object UserKeys {
        val EMAIL = stringPreferencesKey("email")
        val PASSWORD = stringPreferencesKey("password")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    // --- Методы для App Settings ---
    val launchCountFlow: Flow<Int> = context.appDataStore.data.map { it[AppKeys.LAUNCH_COUNT] ?: 0 }
    val bestScoreFlow: Flow<Int> = context.appDataStore.data.map { it[AppKeys.BEST_SCORE] ?: 100 }

    suspend fun incrementLaunchCount() {
        context.appDataStore.edit { prefs ->
            val current = prefs[AppKeys.LAUNCH_COUNT] ?: 0
            prefs[AppKeys.LAUNCH_COUNT] = current + 1
        }
    }

    suspend fun getOrCreateId(): String {
        val prefs = context.appDataStore.data.first()
        var id = prefs[AppKeys.UNIQUE_ID]
        if (id == null) {
            id = UUID.randomUUID().toString()
            context.appDataStore.edit { it[AppKeys.UNIQUE_ID] = id!! }
        }
        return id!!
    }

    suspend fun saveBestScore(score: Int) {
        context.appDataStore.edit { it[AppKeys.BEST_SCORE] = score }
    }

    // --- Методы для User Profile ---
    val isLoggedInFlow: Flow<Boolean> = context.userDataStore.data.map { it[UserKeys.IS_LOGGED_IN] ?: false }

    suspend fun saveUser(email: String, pass: String) {
        context.userDataStore.edit { prefs ->
            prefs[UserKeys.EMAIL] = email
            prefs[UserKeys.PASSWORD] = pass
            prefs[UserKeys.IS_LOGGED_IN] = true
        }
    }
}