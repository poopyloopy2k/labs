package com.shvarsman.guessthenumber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.guessthenumber.ui.theme.GuessTheNumberTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dataStore = DataStoreManager(this)

        // Инкремент счетчика при запуске
        lifecycleScope.launch {
            dataStore.incrementLaunchCount()
        }

        enableEdgeToEdge()
        setContent {
            GuessTheNumberTheme {
                // Подписываемся на статус авторизации
                val isLoggedIn by dataStore.isLoggedInFlow.collectAsState(initial = false)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!isLoggedIn) {
                        LoginScreen(modifier = Modifier.padding(innerPadding)) { email, pass ->
                            lifecycleScope.launch { dataStore.saveUser(email, pass) }
                        }
                    } else {
                        val factory = GuessTheNumberViewModelFactory(dataStore)
                        GuessTheNumber(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = viewModel(factory = factory)
                        )
                    }
                }
            }
        }
    }
}