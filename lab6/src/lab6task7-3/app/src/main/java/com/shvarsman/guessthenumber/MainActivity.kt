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
        val protoManager = ProtoManager(this)

        // Фоновые задачи при старте
        lifecycleScope.launch {
            protoManager.incrementLaunchCount()
            protoManager.ensureUniqueId()
        }

        enableEdgeToEdge()
        setContent {
            val userProfile by protoManager.userProfileFlow.collectAsState(initial = UserProfile.getDefaultInstance())

            GuessTheNumberTheme {
                Scaffold { innerPadding ->
                    if (!userProfile.isLoggedIn) {
                        LoginScreen(modifier = Modifier.padding(innerPadding)) { email, pass ->
                            lifecycleScope.launch { protoManager.login(email, pass) }
                        }
                    } else {
                        val factory = GuessTheNumberViewModelFactory(protoManager)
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