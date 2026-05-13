package com.shvarsman.lastfmapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.shvarsman.lastfmapp.data.repository.PodcastRepository
import com.shvarsman.lastfmapp.data.repository.SettingsRepository

class MainViewModelFactory(
    private val podcastRepository: PodcastRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(podcastRepository, settingsRepository) as T
    }
}

class DetailViewModelFactory(
    private val podcastRepository: PodcastRepository,
    private val podcastId: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return DetailViewModel(podcastRepository, podcastId) as T
    }
}

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return SettingsViewModel(settingsRepository) as T
    }
}

class StatsViewModelFactory(
    private val podcastRepository: PodcastRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return StatsViewModel(podcastRepository) as T
    }
}