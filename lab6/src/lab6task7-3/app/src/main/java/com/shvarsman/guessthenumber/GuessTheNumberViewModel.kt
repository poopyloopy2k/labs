package com.shvarsman.guessthenumber

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GuessTheNumberViewModel(private val proto: ProtoManager) : ViewModel() {
    private val _state = MutableStateFlow<NumberState>(NumberState.Initial)
    val state = _state.asStateFlow()

    private val _showDialog = MutableStateFlow<DialogState>(DialogState.None)
    val showDialog = _showDialog.asStateFlow()

    val appSettings = proto.appSettingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings.getDefaultInstance())

    private var randomNumber = Random.nextInt(1, 101)
    private var attempts = 0
    private val maxAttempts = 10

    fun processInput(input: Int?) {
        if (input == null) {
            _state.value = NumberState.Error(R.string.error_invalid)
            return
        }
        attempts++

        if (input == randomNumber) {
            _showDialog.value = DialogState.Win
            _state.value = NumberState.Success(R.string.success)

            viewModelScope.launch {
                val currentBest = appSettings.value.bestScore
                if (currentBest == 0 || attempts < currentBest) {
                    proto.saveBestScore(attempts)
                }
            }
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

    fun dismissDialog() { _showDialog.value = DialogState.None }
    fun getAttemptsCount() = attempts
    fun getMaxAttempts() = maxAttempts
    fun getProgress() = attempts.toFloat() / maxAttempts
}

class GuessTheNumberViewModelFactory(private val proto: ProtoManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = GuessTheNumberViewModel(proto) as T
}