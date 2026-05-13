package com.shvarsman.lastfmapp.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shvarsman.lastfmapp.FileHelper
import com.shvarsman.lastfmapp.R

@Composable
fun SavedTracksScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var savedLines by remember { mutableStateOf(listOf<String>()) }

    LaunchedEffect(Unit) {
        savedLines = FileHelper.readTracksFromFile(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.saved_tracks),
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = onNavigateBack) {
                Text("Назад")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (savedLines.isEmpty()) {
            Text(stringResource(R.string.empty_file))
        } else {
            LazyColumn {
                items(savedLines.reversed()) { line ->
                    val parts = line.split(";")
                    if (parts.size == 5) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "${stringResource(R.string.artist)}: ${parts[1]}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "${stringResource(R.string.track)}: ${parts[2]}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "${stringResource(R.string.listenings)}: ${parts[3]}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "${stringResource(R.string.listeners)}: ${parts[4]}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}