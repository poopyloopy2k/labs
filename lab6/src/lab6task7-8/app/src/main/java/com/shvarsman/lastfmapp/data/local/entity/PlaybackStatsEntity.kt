package com.shvarsman.lastfmapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playback_stats")
data class PlaybackStatsEntity(
    @PrimaryKey val podcastId: String,
    val totalListenTime: Long = 0,
    val episodesPlayed: Int = 0,
    val lastPlayedDate: Long = 0
)