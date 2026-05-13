package com.shvarsman.lastfmapp.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.lastfmapp.PodcastApplication
import com.shvarsman.lastfmapp.R
import com.shvarsman.lastfmapp.viewmodel.SettingsViewModel
import com.shvarsman.lastfmapp.viewmodel.SettingsViewModelFactory

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(
            (LocalContext.current.applicationContext as PodcastApplication).settingsRepository
        )
    )
) {
    val darkTheme by viewModel.darkTheme.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()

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
                text = "Настройки",
                style = MaterialTheme.typography.headlineMedium
            )
            Button(onClick = onNavigateBack) {
                Text("Назад")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Тёмная тема")
            Switch(
                checked = darkTheme,
                onCheckedChange = { viewModel.setDarkTheme(it) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Размер шрифта: $fontSize")
        Slider(
            value = fontSize.toFloat(),
            onValueChange = { viewModel.setFontSize(it.toInt()) },
            valueRange = 10f..24f,
            steps = 14
        )
    }
}