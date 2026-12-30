package com.eyeq.app.features.eyequiz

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

enum class EyeQuizPhase { INSTRUCTIONS, PLAYING, RESULTS }

data class EyeQuizUiState(
    val phase: EyeQuizPhase = EyeQuizPhase.INSTRUCTIONS,
    val questions: List<EyeQuizQuestion> = EyeQuizBank.questions,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isSubmitted: Boolean = false,
    val score: Int = 0,
    val skippedCount: Int = 0,
    val showExitDialog: Boolean = false
) {
    val currentQuestion: EyeQuizQuestion? get() = questions.getOrNull(currentIndex)
    val totalQuestions: Int get() = questions.size
    val isLastCorrect: Boolean
        get() = isSubmitted && selectedOptionIndex == currentQuestion?.correctIndex
}

@HiltViewModel
class EyeQuizViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EyeQuizUiState())
    val uiState: StateFlow<EyeQuizUiState> = _uiState.asStateFlow()
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun startQuiz() {
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        _uiState.value = EyeQuizUiState(phase = EyeQuizPhase.PLAYING)
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isSubmitted) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val selected = state.selectedOptionIndex ?: return
        if (state.isSubmitted) return

        val correct = selected == question.correctIndex
        _uiState.update {
            it.copy(
                isSubmitted = true,
                score = if (correct) it.score + 1 else it.score
            )
        }
    }

    fun skipQuestion() {
        val state = _uiState.value
        if (state.phase != EyeQuizPhase.PLAYING) return
        _uiState.update { it.copy(skippedCount = it.skippedCount + 1) }
        advance()
    }

    fun nextQuestion() {
        advance()
    }

    private fun advance() {
        val state = _uiState.value
        val next = state.currentIndex + 1
        if (next >= state.questions.size) {
            _uiState.update { it.copy(phase = EyeQuizPhase.RESULTS) }
            if (!hasSavedCurrentRun) {
                hasSavedCurrentRun = true
                val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
                viewModelScope.launch {
                    repository.recordCompletedSession(
                        activity = ActivityType.EYE_AWARENESS_QUIZ,
                        score = state.score,
                        maxScore = state.questions.size,
                        durationMillis = duration,
                        correctCount = state.score,
                        incorrectCount = (state.questions.size - state.score).coerceAtLeast(0),
                        details = "Skipped: ${state.skippedCount}"
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    currentIndex = next,
                    selectedOptionIndex = null,
                    isSubmitted = false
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
