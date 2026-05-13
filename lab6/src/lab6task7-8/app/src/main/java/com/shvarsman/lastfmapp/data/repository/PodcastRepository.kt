package com.shvarsman.lastfmapp.data.repository

import com.shvarsman.lastfmapp.data.local.dao.PodcastDao
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import com.shvarsman.lastfmapp.data.local.entity.PlaybackStatsEntity
import com.shvarsman.lastfmapp.data.local.entity.PodcastEntity
import com.shvarsman.lastfmapp.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

class PodcastRepository(
    private val dao: PodcastDao
) {
    // Podcast operations
    fun getAllPodcasts(): Flow<List<PodcastEntity>> = dao.getAllPodcasts()

    fun getPodcastById(podcastId: String): Flow<PodcastEntity?> = dao.getPodcastById(podcastId)

    suspend fun insertPodcast(podcast: PodcastEntity) {
        dao.insertPodcast(podcast)
    }

    suspend fun deletePodcast(podcastId: String) {
        dao.deletePodcastById(podcastId)
        dao.deleteEpisodesByPodcast(podcastId)
    }

    // Episode operations
    fun getEpisodesByPodcast(podcastId: String): Flow<List<EpisodeEntity>> =
        dao.getEpisodesByPodcast(podcastId)

    suspend fun insertEpisodes(episodes: List<EpisodeEntity>) {
        dao.insertEpisodes(episodes)
    }

    suspend fun markEpisodeAsPlayed(episodeId: String, podcastId: String, duration: Long) {
        dao.updateEpisodePlayedStatus(episodeId, true)
        dao.incrementPlayStats(podcastId, duration, System.currentTimeMillis())
    }

    suspend fun updatePlaybackPosition(episodeId: String, position: Long) {
        dao.updatePlaybackPosition(episodeId, position)
    }

    // Stats operations
    fun getPlaybackStats(): Flow<List<PlaybackStatsEntity>> = dao.getPlaybackStats()

    // Search history
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>> = dao.getSearchHistory()

    suspend fun addToSearchHistory(query: String) {
        dao.insertSearchHistory(
            SearchHistoryEntity(
                query = query,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearSearchHistory() {
        dao.clearSearchHistory()
    }
}