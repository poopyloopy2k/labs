package com.shvarsman.lastfmapp.data.local.dao


import androidx.room.*
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import com.shvarsman.lastfmapp.data.local.entity.PlaybackStatsEntity
import com.shvarsman.lastfmapp.data.local.entity.PodcastEntity
import com.shvarsman.lastfmapp.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PodcastDao {
    // Podcast operations
    @Query("SELECT * FROM podcasts ORDER BY lastUpdated DESC")
    fun getAllPodcasts(): Flow<List<PodcastEntity>>

    @Query("SELECT * FROM podcasts WHERE id = :podcastId")
    fun getPodcastById(podcastId: String): Flow<PodcastEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPodcast(podcast: PodcastEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPodcasts(podcasts: List<PodcastEntity>)

    @Update
    suspend fun updatePodcast(podcast: PodcastEntity)

    @Delete
    suspend fun deletePodcast(podcast: PodcastEntity)

    @Query("DELETE FROM podcasts WHERE id = :podcastId")
    suspend fun deletePodcastById(podcastId: String)

    // Episode operations
    @Query("SELECT * FROM episodes WHERE podcastId = :podcastId ORDER BY releaseDate DESC")
    fun getEpisodesByPodcast(podcastId: String): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE id = :episodeId")
    fun getEpisodeById(episodeId: String): Flow<EpisodeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: EpisodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Update
    suspend fun updateEpisode(episode: EpisodeEntity)

    @Query("UPDATE episodes SET isPlayed = :isPlayed WHERE id = :episodeId")
    suspend fun updateEpisodePlayedStatus(episodeId: String, isPlayed: Boolean)

    @Query("UPDATE episodes SET playbackPosition = :position WHERE id = :episodeId")
    suspend fun updatePlaybackPosition(episodeId: String, position: Long)

    @Query("DELETE FROM episodes WHERE podcastId = :podcastId")
    suspend fun deleteEpisodesByPodcast(podcastId: String)

    // Stats operations
    @Query("SELECT * FROM playback_stats")
    fun getPlaybackStats(): Flow<List<PlaybackStatsEntity>>

    @Query("SELECT * FROM playback_stats WHERE podcastId = :podcastId")
    fun getStatsByPodcast(podcastId: String): Flow<PlaybackStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: PlaybackStatsEntity)

    @Update
    suspend fun updateStats(stats: PlaybackStatsEntity)

    @Query("UPDATE playback_stats SET totalListenTime = totalListenTime + :addedTime, episodesPlayed = episodesPlayed + 1, lastPlayedDate = :timestamp WHERE podcastId = :podcastId")
    suspend fun incrementPlayStats(podcastId: String, addedTime: Long, timestamp: Long)

    // Search history operations
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 10")
    fun getSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(history: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}