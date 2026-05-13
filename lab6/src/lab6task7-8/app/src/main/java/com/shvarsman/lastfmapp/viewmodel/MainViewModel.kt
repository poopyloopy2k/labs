package com.shvarsman.lastfmapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shvarsman.lastfmapp.data.local.entity.PodcastEntity
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import com.shvarsman.lastfmapp.data.repository.PodcastRepository
import com.shvarsman.lastfmapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(
    private val podcastRepository: PodcastRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadPodcasts()
        viewModelScope.launch {
            settingsRepository.updateLastLoginDate()
        }
    }

    private fun loadPodcasts() {
        viewModelScope.launch {
            try {
                podcastRepository.getAllPodcasts().collect { podcasts ->
                    _uiState.value = MainUiState.Success(podcasts)
                }
            } catch (e: Exception) {
                _uiState.value = MainUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun searchPodcast(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            podcastRepository.addToSearchHistory(query)
        }
    }

    fun addPodcast(title: String, author: String, description: String, imageUrl: String) {
        viewModelScope.launch {
            val podcast = PodcastEntity(
                id = UUID.randomUUID().toString(),
                title = title,
                author = author,
                description = description,
                imageUrl = imageUrl,
                lastUpdated = System.currentTimeMillis()
            )
            podcastRepository.insertPodcast(podcast)
        }
    }

    fun deletePodcast(podcastId: String) {
        viewModelScope.launch {
            podcastRepository.deletePodcast(podcastId)
        }
    }

    fun cachePodcast(podcastId: String, episodes: List<EpisodeEntity>) {
        viewModelScope.launch {
            podcastRepository.insertEpisodes(episodes)
        }
    }
}

sealed class MainUiState {
    object Loading : MainUiState()
    data class Success(val podcasts: List<PodcastEntity>) : MainUiState()
    data class Error(val message: String) : MainUiState()
}