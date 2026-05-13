package com.shvarsman.lastfmapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shvarsman.lastfmapp.data.repository.PodcastRepository
import com.shvarsman.lastfmapp.data.local.entity.PlaybackStatsEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel(private val podcastRepository: PodcastRepository) : ViewModel() {

    private val _stats = MutableStateFlow<List<PlaybackStatsEntity>>(emptyList())
    val stats: StateFlow<List<PlaybackStatsEntity>> = _stats.asStateFlow()

    private val _totalListenTime = MutableStateFlow(0L)
    val totalListenTime: StateFlow<Long> = _totalListenTime.asStateFlow()

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            podcastRepository.getPlaybackStats().collect { statsList ->
                _stats.value = statsList
                _totalListenTime.value = statsList.sumOf { it.totalListenTime }
            }
        }
    }

    fun formatTime(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return "${hours}ч ${minutes}мин"
    }
}