package com.eyeq.app.features.memorymatch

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

enum class MemoryMatchPhase { INSTRUCTIONS, SETUP, PLAYING, RESULTS }

data class MemoryMatchUiState(
    val phase: MemoryMatchPhase = MemoryMatchPhase.INSTRUCTIONS,
    val difficulty: MemoryDifficulty = MemoryDifficulty.EASY,
    val mode: MemoryMode = MemoryMode.UNLIMITED,
    val cards: List<MemoryCard> = emptyList(),
    val score: Int = 0,
    val highScore: Int = 0,
    val movesUsed: Int = 0,
    val timeLeftSeconds: Int = MemoryDifficulty.EASY.timeSeconds,
    val elapsedSeconds: Int = 0,
    val firstFlippedId: Int? = null,
    val isResolving: Boolean = false,
    val didWin: Boolean = false,
    val showExitDialog: Boolean = false
) {
    val movesLeft: Int?
        get() = if (mode == MemoryMode.MOVES_LIMITED) {
            (difficulty.moveLimit - movesUsed).coerceAtLeast(0)
        } else null
}

@HiltViewModel
class MemoryMatchViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MemoryMatchUiState())
    val uiState: StateFlow<MemoryMatchUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null
    private var resolveJob: Job? = null
    private var hasSavedCurrentRun: Boolean = false

    fun openSetup() {
        timerJob?.cancel()
        resolveJob?.cancel()
        _uiState.update { it.copy(phase = MemoryMatchPhase.SETUP) }
    }

    fun selectDifficulty(difficulty: MemoryDifficulty) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun selectMode(mode: MemoryMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun startGame() {
        timerJob?.cancel()
        resolveJob?.cancel()
        hasSavedCurrentRun = false
        val diff = _uiState.value.difficulty
        val currentHigh = _uiState.value.highScore
        _uiState.value = MemoryMatchUiState(
            phase = MemoryMatchPhase.PLAYING,
            difficulty = diff,
            mode = _uiState.value.mode,
            cards = MemoryMatchEngine.createDeck(diff),
            highScore = currentHigh,
            timeLeftSeconds = diff.timeSeconds
        )
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var finishedState: MemoryMatchUiState? = null
                _uiState.update { st ->
                    if (st.phase != MemoryMatchPhase.PLAYING) return@update st
                    val left = st.timeLeftSeconds - 1
                    if (left <= 0) {
                        val updated = st.copy(
                            timeLeftSeconds = 0,
                            elapsedSeconds = st.elapsedSeconds + 1,
                            didWin = false,
                            phase = MemoryMatchPhase.RESULTS
                        )
                        finishedState = updated
                        updated
                    } else {
                        st.copy(timeLeftSeconds = left, elapsedSeconds = st.elapsedSeconds + 1)
                    }
                }
                finishedState?.let {
                    saveRun(it)
                    return@launch
                }
            }
        }
    }

    fun onCardClicked(cardId: Int) {
        val state = _uiState.value
        if (state.phase != MemoryMatchPhase.PLAYING || state.isResolving) return
        val card = state.cards.find { it.id == cardId } ?: return
        if (card.isFaceUp || card.isMatched) return

        val flippedCards = state.cards.map { if (it.id == cardId) it.copy(isFaceUp = true) else it }
        val firstId = state.firstFlippedId

        if (firstId == null) {
            _uiState.update { it.copy(cards = flippedCards, firstFlippedId = cardId) }
            return
        }

        val firstCard = flippedCards.find { it.id == firstId } ?: return
        val newMoves = state.movesUsed + 1

        if (MemoryMatchEngine.isMatch(firstCard, card)) {
            val matchedCards = flippedCards.map {
                if (it.id == firstId || it.id == cardId) it.copy(isMatched = true, isFaceUp = true) else it
            }
            val newScore = state.score + 1
            val allMatched = matchedCards.all { it.isMatched }
            val outOfMoves = state.mode == MemoryMode.MOVES_LIMITED && newMoves >= state.difficulty.moveLimit && !allMatched
            val isOver = allMatched || outOfMoves
            if (isOver) timerJob?.cancel()
            val updated = state.copy(
                cards = matchedCards,
                firstFlippedId = null,
                score = newScore,
                highScore = maxOf(state.highScore, newScore),
                movesUsed = newMoves,
                didWin = allMatched,
                phase = if (isOver) MemoryMatchPhase.RESULTS else MemoryMatchPhase.PLAYING
            )
            _uiState.value = updated
            if (isOver) saveRun(updated)
        } else {
            _uiState.update {
                it.copy(
                    cards = flippedCards,
                    movesUsed = newMoves,
                    isResolving = true
                )
            }
            resolveJob = viewModelScope.launch {
                delay(650L)
                var finishedState: MemoryMatchUiState? = null
                _uiState.update { st ->
                    val reset = st.cards.map {
                        if (it.id == firstId || it.id == cardId) it.copy(isFaceUp = false) else it
                    }
                    val outOfMoves = st.mode == MemoryMode.MOVES_LIMITED && st.movesUsed >= st.difficulty.moveLimit
                    if (outOfMoves) timerJob?.cancel()
                    val updated = st.copy(
                        cards = reset,
                        firstFlippedId = null,
                        isResolving = false,
                        didWin = false,
                        phase = if (outOfMoves) MemoryMatchPhase.RESULTS else st.phase
                    )
                    if (outOfMoves) finishedState = updated
                    updated
                }
                finishedState?.let { saveRun(it) }
            }
        }
    }

    private fun saveRun(state: MemoryMatchUiState) {
        if (hasSavedCurrentRun) return
        hasSavedCurrentRun = true
        viewModelScope.launch {
            repository.recordCompletedSession(
                activity = ActivityType.MEMORY_MATCH,
                score = state.score,
                maxScore = state.difficulty.pairCount,
                durationMillis = state.elapsedSeconds * 1000L,
                correctCount = state.score,
                incorrectCount = (state.movesUsed - state.score).coerceAtLeast(0),
                difficulty = "${state.difficulty.label} (${state.mode.label})",
                details = "Moves: ${state.movesUsed} • ${if (state.didWin) "Won" else "Ended"}"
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
        resolveJob?.cancel()
    }
}
