package com.shvarsman.guessthenumber

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GuessTheNumberViewModel(private val dataStore: DataStoreManager) : ViewModel() {
    private val _state = MutableStateFlow<NumberState>(NumberState.Initial)
    val state = _state.asStateFlow()

    private val _showDialog = MutableStateFlow<DialogState>(DialogState.None)
    val showDialog = _showDialog.asStateFlow()

    // Наблюдаем за лучшим результатом из DataStore
    val bestScore = dataStore.bestScoreFlow.stateIn(viewModelScope, SharingStarted.Lazily, 100)

    private var randomNumber = Random.nextInt(1, 101)
    private var attempts = 0
    private val maxAttempts = 10

    fun processInput(input: Int?) {
        if (input == null) {
            _state.value = NumberState.Error(R.string.error_invalid)
            return
        }

        attempts++
        viewModelScope.launch {
            if (input == randomNumber) {
                _showDialog.value = DialogState.Win
                _state.value = NumberState.Success(R.string.success)
                if (attempts < bestScore.value) {
                    dataStore.saveBestScore(attempts)
                }
            } else if (attempts >= maxAttempts) {
                _showDialog.value = DialogState.Lose
                _state.value = NumberState.Error(R.string.game_over)
            } else {
                val hint = if (input < randomNumber) R.string.hint_higher else R.string.hint_less
                _state.value = NumberState.Hint(hint)
            }
        }
    }

    fun resetGame() {
        randomNumber = Random.nextInt(1, 101)
        attempts = 0
        _showDialog.value = DialogState.None
        _state.value = NumberState.Initial
    }

    fun dismissDialog() { _showDialog.value = DialogState.None }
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

class GuessTheNumberViewModelFactory(private val dataStore: DataStoreManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = GuessTheNumberViewModel(dataStore) as T
}