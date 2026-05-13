package com.shvarsman.lastfmapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.shvarsman.lastfmapp.data.local.dao.PodcastDao
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import com.shvarsman.lastfmapp.data.local.entity.PlaybackStatsEntity
import com.shvarsman.lastfmapp.data.local.entity.PodcastEntity
import com.shvarsman.lastfmapp.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        PodcastEntity::class,
        EpisodeEntity::class,
        PlaybackStatsEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun podcastDao(): PodcastDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "podcast_database"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}