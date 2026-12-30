package com.eyeq.app.features.numberhunt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyeq.app.data.repository.EyeQRepository
import com.eyeq.app.domain.model.ActivityType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NumberHuntPhase { INSTRUCTIONS, PLAYING, RESULTS }

data class NumberHuntUiState(
    val phase: NumberHuntPhase = NumberHuntPhase.INSTRUCTIONS,
    val numbers: List<Int> = emptyList(),
    val clearedNumbers: Set<Int> = emptySet(),
    val nextExpected: Int = 1,
    val score: Int = 0,
    val elapsedSeconds: Int = 0,
    val completedAll: Boolean = false,
    val wrongTappedNumber: Int? = null,
    val showExitDialog: Boolean = false
)

@HiltViewModel
class NumberHuntViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NumberHuntUiState())
    val uiState: StateFlow<NumberHuntUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null
    private var hasSavedCurrentRun: Boolean = false

    fun startGame() {
        timerJob?.cancel()
        hasSavedCurrentRun = false
        _uiState.value = NumberHuntUiState(
            phase = NumberHuntPhase.PLAYING,
            numbers = NumberHuntEngine.generateGrid()
        )
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    fun onNumberTapped(number: Int) {
        val state = _uiState.value
        if (state.phase != NumberHuntPhase.PLAYING || number in state.clearedNumbers) return

        val result = NumberHuntEngine.evaluateTap(number, state.nextExpected, state.score)
        if (result.isCorrect) {
            if (result.isCompleted) {
                timerJob?.cancel()
                _uiState.update {
                    it.copy(
                        clearedNumbers = it.clearedNumbers + number,
                        score = result.score,
                        completedAll = true,
                        phase = NumberHuntPhase.RESULTS
                    )
                }
                saveRun(result.score, state.elapsedSeconds, incorrect = 0, details = "Completed all 20")
            } else {
                _uiState.update {
                    it.copy(
                        clearedNumbers = it.clearedNumbers + number,
                        nextExpected = result.nextExpected,
                        score = result.score
                    )
                }
            }
        } else {
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    wrongTappedNumber = number,
                    completedAll = false,
                    phase = NumberHuntPhase.RESULTS
                )
            }
            saveRun(state.score, state.elapsedSeconds, incorrect = 1, details = "Wrong tap: $number (expected ${state.nextExpected})")
        }
    }

    private fun saveRun(score: Int, elapsedSeconds: Int, incorrect: Int, details: String) {
        if (hasSavedCurrentRun) return
        hasSavedCurrentRun = true
        viewModelScope.launch {
            repository.recordCompletedSession(
                activity = ActivityType.NUMBER_HUNT,
                score = score,
                maxScore = NumberHuntEngine.TOTAL_NUMBERS,
                durationMillis = elapsedSeconds * 1000L,
                correctCount = score,
                incorrectCount = incorrect,
                details = details
            )
        }
    }

    fun requestExit() {
        _uiState.update { it.copy(showExitDialog = true) }
    }

    fun dismissExit() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
