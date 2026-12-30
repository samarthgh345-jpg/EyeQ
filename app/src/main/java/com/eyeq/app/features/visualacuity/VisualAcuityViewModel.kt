package com.eyeq.app.features.visualacuity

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

enum class VisualAcuityPhase { INSTRUCTIONS, PLAYING, RESULTS }

data class VisualAcuityUiState(
    val phase: VisualAcuityPhase = VisualAcuityPhase.INSTRUCTIONS,
    val eyeSide: EyeSide = EyeSide.LEFT,
    val questions: List<VisualAcuityQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val incorrectCount: Int = 0,
    val selectedOption: String? = null,
    val feedbackText: String? = null,
    val isLastCorrect: Boolean? = null,
    val showExitDialog: Boolean = false
) {
    val currentQuestion: VisualAcuityQuestion?
        get() = questions.getOrNull(currentIndex)
    val totalLevels: Int get() = VisualAcuityEngine.TOTAL_LEVELS
    val summaryMessage: String
        get() = VisualAcuityEngine.evaluateSummary(score, eyeSide)
}

@HiltViewModel
class VisualAcuityViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(VisualAcuityUiState())
    val uiState: StateFlow<VisualAcuityUiState> = _uiState.asStateFlow()
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun startTest(eyeSide: EyeSide) {
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        _uiState.value = VisualAcuityUiState(
            phase = VisualAcuityPhase.PLAYING,
            eyeSide = eyeSide,
            questions = VisualAcuityEngine.generateQuestions()
        )
    }

    fun selectOption(option: String) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.phase != VisualAcuityPhase.PLAYING || state.selectedOption != null) return

        val correct = option == question.code
        _uiState.update {
            it.copy(
                selectedOption = option,
                score = if (correct) it.score + 1 else it.score,
                incorrectCount = if (!correct) it.incorrectCount + 1 else it.incorrectCount,
                isLastCorrect = correct,
                feedbackText = if (correct) "Correct" else "Incorrect (Shown: ${question.code})"
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.phase != VisualAcuityPhase.PLAYING) return
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            completeAndSave(state.score, state.incorrectCount, state.eyeSide, earlyStop = false)
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedOption = null,
                    feedbackText = null,
                    isLastCorrect = null
                )
            }
        }
    }

    fun stopTestEarly() {
        val state = _uiState.value
        completeAndSave(state.score, state.incorrectCount, state.eyeSide, earlyStop = true)
    }

    private fun completeAndSave(score: Int, incorrect: Int, eyeSide: EyeSide, earlyStop: Boolean) {
        _uiState.update { it.copy(phase = VisualAcuityPhase.RESULTS) }
        if (hasSavedCurrentRun) return
        hasSavedCurrentRun = true
        val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.recordCompletedSession(
                activity = ActivityType.VISUAL_ACUITY,
                score = score,
                maxScore = VisualAcuityEngine.TOTAL_LEVELS,
                durationMillis = duration,
                correctCount = score,
                incorrectCount = incorrect,
                difficulty = eyeSide.label,
                details = if (earlyStop) "${eyeSide.label} (stopped early)" else eyeSide.label
            )
        }
    }

    fun retry() {
        startTest(_uiState.value.eyeSide)
    }

    fun requestExit() {
        _uiState.update { it.copy(showExitDialog = true) }
    }

    fun dismissExit() {
        _uiState.update { it.copy(showExitDialog = false) }
    }
}
