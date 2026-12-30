package com.eyeq.app.features.numbersequence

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

enum class NumberSequencePhase { INSTRUCTIONS, SHOWING, INPUT, RESULTS }

data class NumberSequenceUiState(
    val phase: NumberSequencePhase = NumberSequencePhase.INSTRUCTIONS,
    val sequence: List<Int> = emptyList(),
    val inputIndex: Int = 0,
    val highlightedTile: Int? = null,
    val score: Int = 0,
    val maxSequenceLength: Int = 0,
    val showExitDialog: Boolean = false
)

@HiltViewModel
class NumberSequenceViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NumberSequenceUiState())
    val uiState: StateFlow<NumberSequenceUiState> = _uiState.asStateFlow()
    private var playbackJob: Job? = null
    private var startedAtMillis: Long = 0L
    private var hasSavedCurrentRun: Boolean = false

    fun startGame() {
        playbackJob?.cancel()
        startedAtMillis = System.currentTimeMillis()
        hasSavedCurrentRun = false
        val initial = NumberSequenceEngine.extendSequence(emptyList())
        _uiState.value = NumberSequenceUiState(
            phase = NumberSequencePhase.SHOWING,
            sequence = initial,
            score = 0,
            maxSequenceLength = 0
        )
        playSequence(initial)
    }

    private fun playSequence(seq: List<Int>) {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            _uiState.update { it.copy(phase = NumberSequencePhase.SHOWING, highlightedTile = null, inputIndex = 0) }
            delay(450L)
            for (tile in seq) {
                _uiState.update { it.copy(highlightedTile = tile) }
                delay(550L)
                _uiState.update { it.copy(highlightedTile = null) }
                delay(220L)
            }
            _uiState.update { it.copy(phase = NumberSequencePhase.INPUT) }
        }
    }

    fun onTileTapped(tileNumber: Int) {
        val state = _uiState.value
        if (state.phase != NumberSequencePhase.INPUT) return

        val ok = NumberSequenceEngine.isStepCorrect(state.sequence, state.inputIndex, tileNumber)
        if (!ok) {
            playbackJob?.cancel()
            _uiState.update { it.copy(phase = NumberSequencePhase.RESULTS) }
            if (!hasSavedCurrentRun) {
                hasSavedCurrentRun = true
                val duration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
                viewModelScope.launch {
                    repository.recordCompletedSession(
                        activity = ActivityType.NUMBER_SEQUENCE,
                        score = state.score,
                        maxScore = maxOf(state.score, state.sequence.size),
                        durationMillis = duration,
                        correctCount = state.score,
                        incorrectCount = 1,
                        details = "Longest sequence: ${state.maxSequenceLength}"
                    )
                }
            }
            return
        }

        val nextIdx = state.inputIndex + 1
        if (nextIdx >= state.sequence.size) {
            val completedLen = state.sequence.size
            val nextSeq = NumberSequenceEngine.extendSequence(state.sequence)
            _uiState.update {
                it.copy(
                    score = it.score + 1,
                    maxSequenceLength = maxOf(it.maxSequenceLength, completedLen),
                    sequence = nextSeq,
                    inputIndex = 0
                )
            }
            playSequence(nextSeq)
        } else {
            _uiState.update { it.copy(inputIndex = nextIdx) }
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
        playbackJob?.cancel()
    }
}
