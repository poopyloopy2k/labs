package com.shvarsman.guessthenumber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shvarsman.guessthenumber.ui.theme.GuessTheNumberTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferencesManager(this)
        prefs.incrementLaunchCount()

        enableEdgeToEdge()
        setContent {
            GuessTheNumberTheme {
                var isLoggedIn by remember { mutableStateOf(prefs.isLoggedIn()) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!isLoggedIn) {
                        LoginScreen(modifier = Modifier.padding(innerPadding)) { email, pass ->
                            prefs.saveUserCredentials(email, pass)
                            isLoggedIn = true
                        }
                    } else {
                        val factory = GuessTheNumberViewModelFactory(prefs)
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