package com.shvarsman.guessthenumber

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class GuessTheNumberViewModel(private val prefs: PreferencesManager) : ViewModel() {
    private val _state = MutableStateFlow<NumberState>(NumberState.Initial)
    val state = _state.asStateFlow()

    private val _showDialog = MutableStateFlow<DialogState>(DialogState.None)
    val showDialog = _showDialog.asStateFlow()

    private var randomNumber = Random.nextInt(1, 101)
    private var attempts = 0
    private val maxAttempts = 10

    fun processInput(input: Int?) {
        if (input == null) {
            _state.value = NumberState.Error(R.string.error_invalid)
            return
        }
        if (input !in 1..100) {
            _state.update { NumberState.Error(R.string.error_range) }
            return
        }

        attempts++
        if (input == randomNumber) {
            _showDialog.value = DialogState.Win
            _state.value = NumberState.Success(R.string.success)
            // Сохраняем рекорд
            if (attempts < prefs.bestScore) prefs.bestScore = attempts
        } else if (attempts >= maxAttempts) {
            _showDialog.value = DialogState.Lose
            _state.value = NumberState.Error(R.string.game_over)
        } else {
            val hint = if (input < randomNumber) R.string.hint_higher else R.string.hint_less
            _state.value = NumberState.Hint(hint)
        }
    }

    fun resetGame() {
        randomNumber = Random.nextInt(1, 101)
        attempts = 0
        _showDialog.value = DialogState.None
        _state.value = NumberState.Initial
    }

    fun dismissDialog() = _showDialog.update { DialogState.None }
    fun getAttemptsCount() = attempts
    fun getMaxAttempts() = maxAttempts
    fun getProgress() = attempts.toFloat() / maxAttempts

    sealed interface NumberState {
        object Initial : NumberState
        data class Success(val messageRes: Int) : NumberState
        data class Hint(val messageRes: Int) : NumberState
        data class Error(val messageRes: Int) : NumberState
    }

    sealed interface DialogState {
        object None : DialogState
        object Win : DialogState
        object Lose : DialogState
    }
}

// Фабрика для корректного создания ViewModel с параметрами
class GuessTheNumberViewModelFactory(private val prefs: PreferencesManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GuessTheNumberViewModel(prefs) as T
    }
}