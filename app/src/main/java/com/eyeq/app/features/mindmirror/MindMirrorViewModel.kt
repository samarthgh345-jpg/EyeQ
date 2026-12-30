package com.eyeq.app.features.mindmirror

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

enum class MindMirrorPhase { INSTRUCTIONS, PREVIEW, COMPARE, RESULTS }

data class MindMirrorUiState(
    val phase: MindMirrorPhase = MindMirrorPhase.INSTRUCTIONS,
    val difficulty: MindMirrorDifficulty = MindMirrorDifficulty.EASY,
    val round: Int = 1,
    val score: Int = 0,
    val puzzle: MindMirrorPuzzle = MindMirrorEngine.generatePuzzle(1),
    val lastAnswerCorrect: Boolean? = null,
    val showExitDialog: Boolean = false
) {
    val totalRounds: Int get() = MindMirrorEngine.TOTAL_ROUNDS
    val accuracyPercent: Int get() = MindMirrorEngine.accuracyPercent(score, totalRounds)
}

@HiltViewModel
class MindMirrorViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MindMirrorUiState())
    val uiState: StateFlow<MindMirrorUiState> = _uiState.asStateFlow()
    private var previewJob: Job? = null
    private var advanceJob: Job? = null
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun selectDifficulty(difficulty: MindMirrorDifficulty) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun startTest() {
        previewJob?.cancel()
        advanceJob?.cancel()
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        val puzzle = MindMirrorEngine.generatePuzzle(1)
        _uiState.update {
            it.copy(
                phase = MindMirrorPhase.PREVIEW,
                round = 1,
                score = 0,
                puzzle = puzzle,
                lastAnswerCorrect = null
            )
        }
        startPreviewTimer()
    }

    private fun startPreviewTimer() {
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            delay(_uiState.value.difficulty.showDurationMs)
            _uiState.update { it.copy(phase = MindMirrorPhase.COMPARE) }
        }
    }

    fun answer(userSaysSame: Boolean) {
        val state = _uiState.value
        if (state.phase != MindMirrorPhase.COMPARE || state.lastAnswerCorrect != null) return

        val correct = (userSaysSame == state.puzzle.areSame)
        val newScore = if (correct) state.score + 1 else state.score
        _uiState.update {
            it.copy(
                score = newScore,
                lastAnswerCorrect = correct
            )
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(650L)
            val nextRound = state.round + 1
            if (nextRound > MindMirrorEngine.TOTAL_ROUNDS) {
                _uiState.update { it.copy(phase = MindMirrorPhase.RESULTS) }
                if (!hasSavedCurrentRun) {
                    hasSavedCurrentRun = true
                    val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
                    repository.recordCompletedSession(
                        activity = ActivityType.MIND_MIRROR,
                        score = newScore,
                        maxScore = MindMirrorEngine.TOTAL_ROUNDS,
                        durationMillis = duration,
                        correctCount = newScore,
                        incorrectCount = (MindMirrorEngine.TOTAL_ROUNDS - newScore).coerceAtLeast(0),
                        difficulty = state.difficulty.name.lowercase().replaceFirstChar { it.uppercase() },
                        details = "${state.difficulty.label}"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        round = nextRound,
                        puzzle = MindMirrorEngine.generatePuzzle(nextRound),
                        lastAnswerCorrect = null,
                        phase = MindMirrorPhase.PREVIEW
                    )
                }
                startPreviewTimer()
            }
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
        previewJob?.cancel()
        advanceJob?.cancel()
    }
}
