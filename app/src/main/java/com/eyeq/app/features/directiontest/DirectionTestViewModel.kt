package com.eyeq.app.features.directiontest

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

enum class DirectionPhase { INSTRUCTIONS, PLAYING, RESULTS }

data class DirectionUiState(
    val phase: DirectionPhase = DirectionPhase.INSTRUCTIONS,
    val challenges: List<DirectionChallenge> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val secondsLeft: Int = DirectionTestEngine.SECONDS_PER_QUESTION,
    val feedbackText: String? = null,
    val isLastCorrect: Boolean? = null,
    val showExitDialog: Boolean = false
) {
    val currentChallenge: DirectionChallenge? get() = challenges.getOrNull(currentIndex)
    val totalLevels: Int get() = DirectionTestEngine.TOTAL_LEVELS
    val accuracyPercent: Int get() = (score * 100) / totalLevels
}

@HiltViewModel
class DirectionTestViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DirectionUiState())
    val uiState: StateFlow<DirectionUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null
    private var advanceJob: Job? = null
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun startTest() {
        timerJob?.cancel()
        advanceJob?.cancel()
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        _uiState.value = DirectionUiState(
            phase = DirectionPhase.PLAYING,
            challenges = DirectionTestEngine.generateChallenges(),
            secondsLeft = DirectionTestEngine.SECONDS_PER_QUESTION
        )
        startCountdown()
    }

    fun submitDirection(direction: SwipeDirection) {
        val state = _uiState.value
        val challenge = state.currentChallenge ?: return
        if (state.phase != DirectionPhase.PLAYING || state.feedbackText != null) return

        timerJob?.cancel()
        val correct = direction == challenge.direction
        _uiState.update {
            it.copy(
                score = if (correct) it.score + 1 else it.score,
                isLastCorrect = correct,
                feedbackText = if (correct) "Correct!" else "Incorrect Swipe! (${challenge.direction.label})"
            )
        }
        scheduleNext()
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (sec in DirectionTestEngine.SECONDS_PER_QUESTION downTo 1) {
                _uiState.update { it.copy(secondsLeft = sec) }
                delay(1000L)
            }
            val current = _uiState.value.currentChallenge ?: return@launch
            _uiState.update {
                it.copy(
                    secondsLeft = 0,
                    isLastCorrect = false,
                    feedbackText = "Time's up! (${current.direction.label})"
                )
            }
            scheduleNext()
        }
    }

    private fun scheduleNext() {
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(650L)
            val state = _uiState.value
            val next = state.currentIndex + 1
            if (next >= state.challenges.size) {
                _uiState.update { it.copy(phase = DirectionPhase.RESULTS, feedbackText = null) }
                saveCompletedRun(state.score)
            } else {
                _uiState.update {
                    it.copy(
                        currentIndex = next,
                        secondsLeft = DirectionTestEngine.SECONDS_PER_QUESTION,
                        feedbackText = null,
                        isLastCorrect = null
                    )
                }
                startCountdown()
            }
        }
    }

    private fun saveCompletedRun(score: Int) {
        if (hasSavedCurrentRun) return
        hasSavedCurrentRun = true
        val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.recordCompletedSession(
                activity = ActivityType.VISION_DIRECTIONAL,
                score = score,
                maxScore = DirectionTestEngine.TOTAL_LEVELS,
                durationMillis = duration,
                correctCount = score,
                incorrectCount = (DirectionTestEngine.TOTAL_LEVELS - score).coerceAtLeast(0),
                details = "Landolt C & Directional Compass"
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
        advanceJob?.cancel()
    }
}
