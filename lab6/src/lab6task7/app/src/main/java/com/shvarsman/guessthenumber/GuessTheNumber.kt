package com.shvarsman.guessthenumber

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GuessTheNumber(
    modifier: Modifier = Modifier,
    viewModel: GuessTheNumberViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    var query by remember { mutableStateOf("") }

    val alphaAnim = animateFloatAsState(
        targetValue = if (state is GuessTheNumberViewModel.NumberState.Success) 1f else 0.7f,
        animationSpec = tween(500),
        label = "alphaAnim"
    )

    val scaleAnim = animateFloatAsState(
        targetValue = if (state is GuessTheNumberViewModel.NumberState.Error) 1.1f else 1f,
        animationSpec = tween(300),
        label = "scaleAnim"
    )

    val rotationAnim = animateFloatAsState(
        targetValue = if (state is GuessTheNumberViewModel.NumberState.Success) 360f else 0f,
        animationSpec = tween(1000),
        label = "rotationAnim"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(
                id = when (state) {
                    is GuessTheNumberViewModel.NumberState.Success -> R.drawable.ic_success
                    is GuessTheNumberViewModel.NumberState.Error if showDialog is GuessTheNumberViewModel.DialogState.Lose -> R.drawable.ic_game_over
                    is GuessTheNumberViewModel.NumberState.Error -> R.drawable.ic_error
                    is GuessTheNumberViewModel.NumberState.Hint -> R.drawable.ic_hint
                    else -> R.drawable.ic_question
                }
            ),
            contentDescription = "Game State",
            modifier = Modifier
                .size(120.dp)
                .alpha(alphaAnim.value)
                .scale(scaleAnim.value)
                .rotate(rotationAnim.value)
        )

        Text(
            text = stringResource(R.string.title),
            textAlign = TextAlign.Center,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold
        )

        ProgressBarWithAttempts(viewModel)

        InputBar(
            query = query,
            onQueryChange = { query = it }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.weight(2f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (val currentState = state) {
                        is GuessTheNumberViewModel.NumberState.Error ->
                            stringResource(currentState.messageRes)

                        is GuessTheNumberViewModel.NumberState.Hint ->
                            stringResource(currentState.messageRes)

                        GuessTheNumberViewModel.NumberState.Initial -> " "
                        is GuessTheNumberViewModel.NumberState.Success ->
                            stringResource(currentState.messageRes)
                    },
                    textAlign = TextAlign.Center,
                    color = when (state) {
                        is GuessTheNumberViewModel.NumberState.Error ->
                            MaterialTheme.colorScheme.error

                        is GuessTheNumberViewModel.NumberState.Hint ->
                            MaterialTheme.colorScheme.secondary

                        GuessTheNumberViewModel.NumberState.Initial ->
                            MaterialTheme.colorScheme.onSurface

                        is GuessTheNumberViewModel.NumberState.Success ->
                            MaterialTheme.colorScheme.primary
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        val number = query.toIntOrNull()
                        viewModel.processInput(number)
                        query = ""
                    }
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.check),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (state is GuessTheNumberViewModel.NumberState.Success ||
            showDialog is GuessTheNumberViewModel.DialogState.Lose
        ) {
            Button(
                onClick = { viewModel.resetGame() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(stringResource(R.string.new_game))
            }
        }
    }

    when (showDialog) {
        is GuessTheNumberViewModel.DialogState.Win -> {
            GameDialog(
                isWin = true,
                onDismiss = { viewModel.dismissDialog() },
                onNewGame = { viewModel.resetGame() }
            )
        }

        is GuessTheNumberViewModel.DialogState.Lose -> {
            GameDialog(
                isWin = false,
                onDismiss = { viewModel.dismissDialog() },
                onNewGame = { viewModel.resetGame() }
            )
        }

        else -> {}
    }
}

@Composable
fun GameDialog(
    isWin: Boolean,
    onDismiss: () -> Unit,
    onNewGame: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isWin) stringResource(R.string.congratulations)
                else stringResource(R.string.game_over_title),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = if (isWin) stringResource(R.string.success_dialog)
                else stringResource(R.string.lose_dialog),
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onNewGame()
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.new_game))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ProgressBarWithAttempts(viewModel: GuessTheNumberViewModel) {
    val attempts = viewModel.getAttemptsCount()
    val maxAttempts = viewModel.getMaxAttempts()
    val progress = viewModel.getProgress()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            color = when {
                progress > 0.8f -> MaterialTheme.colorScheme.error
                progress > 0.5f -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.primary
            }
        )
        Text(
            text = "${stringResource(R.string.attempts)}: $attempts / $maxAttempts",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun InputBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = query,
        onValueChange = {
            val filtered = it.filter { char -> char.isDigit() }
            onQueryChange(filtered)
        },
        label = { Text(stringResource(R.string.enter_number)) },
        shape = RoundedCornerShape(20.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}