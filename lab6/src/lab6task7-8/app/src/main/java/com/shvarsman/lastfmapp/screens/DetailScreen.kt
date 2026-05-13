package com.shvarsman.lastfmapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lastfmapp.PodcastApplication
import com.shvarsman.lastfmapp.data.local.entity.EpisodeEntity
import com.shvarsman.lastfmapp.viewmodel.DetailViewModel
import com.shvarsman.lastfmapp.viewmodel.DetailViewModelFactory

@Composable
fun DetailScreen(
    podcastId: String,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(
        factory = DetailViewModelFactory(
            (LocalContext.current.applicationContext as PodcastApplication).podcastRepository,
            podcastId
        )
    )
) {
    val episodes by viewModel.episodes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = "Эпизоды",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn {
                items(episodes) { episode ->
                    EpisodeCard(
                        episode = episode,
                        onMarkPlayed = {
                            viewModel.markAsPlayed(episode.id, episode.duration)
                        },
                        onCache = {
                            viewModel.cachePodcast(episodes)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EpisodeCard(
    episode: EpisodeEntity,
    onMarkPlayed: () -> Unit,
    onCache: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = episode.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Длительность: ${episode.duration / 60} мин",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                Button(onClick = onMarkPlayed, modifier = Modifier.weight(1f)) {
                    Text(if (episode.isPlayed) "Прослушано" else "Отметить")
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = onCache, modifier = Modifier.weight(1f)) {
                    Text("Кешировать")
                }
            }
        }
    }
}