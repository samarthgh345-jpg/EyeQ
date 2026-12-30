package com.eyeq.app.features.tapgame

import android.os.SystemClock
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

enum class TapGamePhase { INSTRUCTIONS, PLAYING, RESULTS }

data class TapGameUiState(
    val phase: TapGamePhase = TapGamePhase.INSTRUCTIONS,
    val timeLeftSeconds: Int = TapGameEngine.GAME_DURATION_SECONDS,
    val score: Int = 0,
    val misses: Int = 0,
    val target: TapTarget? = null,
    val reactionTimesMs: List<Long> = emptyList(),
    val showExitDialog: Boolean = false
) {
    val averageReactionMs: Long get() = TapGameEngine.averageReactionMs(reactionTimesMs)
    val bestReactionMs: Long get() = reactionTimesMs.minOrNull() ?: 0L
    val accuracyPercent: Int get() = TapGameEngine.accuracyPercent(score, misses)
}

@HiltViewModel
class TapGameViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TapGameUiState())
    val uiState: StateFlow<TapGameUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null
    private var lastHandledTargetId: Long = -1L
    private var nextTargetId: Long = 1L
    private var hasSavedCurrentRun: Boolean = false

    fun startGame() {
        timerJob?.cancel()
        lastHandledTargetId = -1L
        nextTargetId = 1L
        hasSavedCurrentRun = false
        val firstTarget = TapGameEngine.spawnTarget(nextTargetId++, SystemClock.elapsedRealtimeNanos())
        _uiState.value = TapGameUiState(
            phase = TapGamePhase.PLAYING,
            timeLeftSeconds = TapGameEngine.GAME_DURATION_SECONDS,
            target = firstTarget
        )
        timerJob = viewModelScope.launch {
            for (sec in TapGameEngine.GAME_DURATION_SECONDS downTo 1) {
                _uiState.update { it.copy(timeLeftSeconds = sec) }
                delay(1000L)
            }
            val finalState = _uiState.value
            _uiState.update {
                it.copy(
                    timeLeftSeconds = 0,
                    target = null,
                    phase = TapGamePhase.RESULTS
                )
            }
            if (!hasSavedCurrentRun) {
                hasSavedCurrentRun = true
                val avgRt = TapGameEngine.averageReactionMs(finalState.reactionTimesMs)
                repository.recordCompletedSession(
                    activity = ActivityType.TAP_GAME,
                    score = finalState.score,
                    maxScore = finalState.score + finalState.misses,
                    durationMillis = TapGameEngine.GAME_DURATION_SECONDS * 1000L,
                    correctCount = finalState.score,
                    incorrectCount = finalState.misses,
                    details = "Avg RT: ${avgRt}ms • Best: ${finalState.bestReactionMs}ms"
                )
            }
        }
    }

    fun onTargetTapped(targetId: Long) {
        val state = _uiState.value
        val current = state.target ?: return
        if (state.phase != TapGamePhase.PLAYING) return
        if (targetId != current.id || targetId == lastHandledTargetId) return
        lastHandledTargetId = targetId

        val now = SystemClock.elapsedRealtimeNanos()
        val rt = TapGameEngine.reactionTimeMs(current.spawnedAtNanos, now)
        val newTarget = TapGameEngine.spawnTarget(nextTargetId++, now)

        _uiState.update {
            it.copy(
                score = it.score + 1,
                reactionTimesMs = it.reactionTimesMs + rt,
                target = newTarget
            )
        }
    }

    fun onBackgroundTapped() {
        val state = _uiState.value
        if (state.phase != TapGamePhase.PLAYING) return
        _uiState.update { it.copy(misses = it.misses + 1) }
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
