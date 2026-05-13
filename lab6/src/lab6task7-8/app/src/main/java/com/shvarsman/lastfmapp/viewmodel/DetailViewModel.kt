package com.shvarsman.lastfmapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shvarsman.lastfmapp.data.repository.PodcastRepository
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val podcastRepository: PodcastRepository,
    private val podcastId: String
) : ViewModel() {

    private val _episodes = MutableStateFlow<List<EpisodeEntity>>(emptyList())
    val episodes: StateFlow<List<EpisodeEntity>> = _episodes.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadEpisodes()
    }

    private fun loadEpisodes() {
        viewModelScope.launch {
            podcastRepository.getEpisodesByPodcast(podcastId).collect { eps ->
                _episodes.value = eps
                _isLoading.value = false
            }
        }
    }

    fun markAsPlayed(episodeId: String, duration: Long) {
        viewModelScope.launch {
            podcastRepository.markEpisodeAsPlayed(episodeId, podcastId, duration)
        }
    }

    fun updatePlaybackPosition(episodeId: String, position: Long) {
        viewModelScope.launch {
            podcastRepository.updatePlaybackPosition(episodeId, position)
        }
    }

    fun cachePodcast(episodes: List<EpisodeEntity>) {
        viewModelScope.launch {
            podcastRepository.insertEpisodes(episodes)
        }
    }
}