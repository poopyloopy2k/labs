package com.shvarsman.lastfmapp

import android.app.Application
import com.shvarsman.lastfmapp.data.local.AppDatabase
import com.shvarsman.lastfmapp.data.preferences.SettingsDataStore
import com.shvarsman.lastfmapp.data.repository.PodcastRepository
import com.shvarsman.lastfmapp.data.repository.SettingsRepository

class PodcastApplication : Application() {
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(this)
    }

    val podcastRepository: PodcastRepository by lazy {
        PodcastRepository(database.podcastDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(settingsDataStore)
    }
}