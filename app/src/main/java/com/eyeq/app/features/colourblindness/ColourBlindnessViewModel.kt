package com.eyeq.app.features.colourblindness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eyeq.app.data.repository.EyeQRepository
import com.eyeq.app.domain.model.ActivityType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ColourBlindnessPhase { INSTRUCTIONS, PLAYING, RESULTS }

data class ColourBlindnessUiState(
    val phase: ColourBlindnessPhase = ColourBlindnessPhase.INSTRUCTIONS,
    val plates: List<ColourPlate> = ColourBlindnessEngine.plates,
    val currentIndex: Int = 0,
    val enteredInput: String = "",
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val feedbackText: String? = null,
    val isLastCorrect: Boolean? = null,
    val showExitDialog: Boolean = false
) {
    val currentPlate: ColourPlate? get() = plates.getOrNull(currentIndex)
    val totalPlates: Int get() = plates.size
}

@HiltViewModel
class ColourBlindnessViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ColourBlindnessUiState())
    val uiState: StateFlow<ColourBlindnessUiState> = _uiState.asStateFlow()
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun startTest() {
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        _uiState.value = ColourBlindnessUiState(phase = ColourBlindnessPhase.PLAYING)
    }

    fun appendDigit(digit: String) {
        if (_uiState.value.feedbackText != null) return
        if (_uiState.value.enteredInput.length >= 3) return
        _uiState.update { it.copy(enteredInput = it.enteredInput + digit) }
    }

    fun clearInput() {
        if (_uiState.value.feedbackText != null) return
        _uiState.update { it.copy(enteredInput = "") }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val plate = state.currentPlate ?: return
        if (state.feedbackText != null || state.enteredInput.isBlank()) return

        val correct = state.enteredInput.trim() == plate.expectedNumber
        _uiState.update {
            it.copy(
                correctCount = if (correct) it.correctCount + 1 else it.correctCount,
                incorrectCount = if (!correct) it.incorrectCount + 1 else it.incorrectCount,
                isLastCorrect = correct,
                feedbackText = if (correct) {
                    "Correct! Number shown: ${plate.expectedNumber}"
                } else {
                    "Incorrect. Pattern shown: ${plate.expectedNumber}"
                }
            )
        }
    }

    fun nextPlate() {
        val state = _uiState.value
        val next = state.currentIndex + 1
        if (next >= state.plates.size) {
            _uiState.update { it.copy(phase = ColourBlindnessPhase.RESULTS) }
            if (!hasSavedCurrentRun) {
                hasSavedCurrentRun = true
                val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
                viewModelScope.launch {
                    repository.recordCompletedSession(
                        activity = ActivityType.COLOUR_BLINDNESS,
                        score = state.correctCount,
                        maxScore = state.plates.size,
                        durationMillis = duration,
                        correctCount = state.correctCount,
                        incorrectCount = state.incorrectCount,
                        details = "Original dot-pattern plates (non-clinical)"
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = next,
                    enteredInput = "",
                    feedbackText = null,
                    isLastCorrect = null
                )
            }
        }
    }

    fun requestExit() {
        _uiState.update { it.copy(showExitDialog = true) }
    }

    fun dismissExit() {
        _uiState.update { it.copy(showExitDialog = false) }
    }
}
