package com.eyeq.app.features.oddcolourout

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

enum class OddColourPhase { INSTRUCTIONS, HUB, PLAYING, RESULTS, MILESTONES }

data class OddColourUiState(
    val phase: OddColourPhase = OddColourPhase.INSTRUCTIONS,
    val mode: OddColourMode = OddColourMode.FIND_THE_ODD_ONE,
    val level: Int = 1,
    val score: Int = 0,
    val elapsedSeconds: Int = 0,
    val bestSpeedTimeSeconds: Int? = null,
    val puzzle: OddColourPuzzle = OddColourEngine.generatePuzzle(1),
    val unlockedMilestoneIds: Set<String> = emptySet(),
    val newlyUnlockedTitle: String? = null,
    val mistakes: Int = 0,
    val showExitDialog: Boolean = false
) {
    val milestones: List<OddColourMilestone>
        get() = OddColourEngine.defaultMilestones.map {
            it.copy(unlocked = it.id in unlockedMilestoneIds)
        }
}

@HiltViewModel
class OddColourViewModel @Inject constructor(
    private val repository: EyeQRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(OddColourUiState())
    val uiState: StateFlow<OddColourUiState> = _uiState.asStateFlow()
    private var timerJob: Job? = null
    private var hasSavedCurrentRun: Boolean = false

    init {
        viewModelScope.launch {
            repository.achievements.collect { saved ->
                val ids = saved.filter { it.unlocked }.map { it.id }.toSet()
                _uiState.update { it.copy(unlockedMilestoneIds = it.unlockedMilestoneIds + ids) }
            }
        }
    }

    fun openHub() {
        timerJob?.cancel()
        _uiState.update { it.copy(phase = OddColourPhase.HUB, newlyUnlockedTitle = null) }
    }

    fun openMilestones() {
        _uiState.update { it.copy(phase = OddColourPhase.MILESTONES) }
    }

    fun startMode(mode: OddColourMode) {
        timerJob?.cancel()
        hasSavedCurrentRun = false
        _uiState.update {
            it.copy(
                phase = OddColourPhase.PLAYING,
                mode = mode,
                level = 1,
                score = 0,
                elapsedSeconds = 0,
                mistakes = 0,
                newlyUnlockedTitle = null,
                puzzle = OddColourEngine.generatePuzzle(1)
            )
        }
        startTimer()
    }

    fun onTileSelected(index: Int) {
        val state = _uiState.value
        if (state.phase != OddColourPhase.PLAYING) return

        if (index == state.puzzle.oddIndex) {
            val newScore = state.score + 1
            val nextLevel = state.level + 1
            if (state.mode == OddColourMode.SPEED_CHALLENGE && newScore >= OddColourEngine.SPEED_CHALLENGE_LEVELS) {
                finishGame(finalScore = newScore, levelReached = state.level)
            } else {
                val unlocked = OddColourEngine.evaluateUnlocks(
                    mode = state.mode,
                    levelReached = nextLevel,
                    elapsedSeconds = state.elapsedSeconds,
                    existing = state.unlockedMilestoneIds
                )
                persistNewUnlocks(unlocked - state.unlockedMilestoneIds)
                val newTitle = (unlocked - state.unlockedMilestoneIds)
                    .firstOrNull()
                    ?.let { id -> OddColourEngine.defaultMilestones.find { it.id == id }?.title }
                _uiState.update {
                    it.copy(
                        score = newScore,
                        level = nextLevel,
                        puzzle = OddColourEngine.generatePuzzle(nextLevel),
                        unlockedMilestoneIds = unlocked,
                        newlyUnlockedTitle = newTitle ?: it.newlyUnlockedTitle
                    )
                }
            }
        } else {
            val newMistakes = state.mistakes + 1
            if (state.mode == OddColourMode.FIND_THE_ODD_ONE) {
                finishGame(finalScore = state.score, levelReached = state.level, mistakes = newMistakes)
            } else {
                _uiState.update { it.copy(mistakes = newMistakes) }
            }
        }
    }

    fun recolorCurrent() {
        val state = _uiState.value
        if (state.phase != OddColourPhase.PLAYING) return
        _uiState.update { it.copy(puzzle = OddColourEngine.generatePuzzle(state.level)) }
    }

    private fun finishGame(finalScore: Int, levelReached: Int, mistakes: Int = _uiState.value.mistakes) {
        timerJob?.cancel()
        val state = _uiState.value
        val unlocked = OddColourEngine.evaluateUnlocks(
            mode = state.mode,
            levelReached = levelReached,
            elapsedSeconds = state.elapsedSeconds,
            existing = state.unlockedMilestoneIds
        )
        persistNewUnlocks(unlocked - state.unlockedMilestoneIds)
        val newTitle = (unlocked - state.unlockedMilestoneIds)
            .firstOrNull()
            ?.let { id -> OddColourEngine.defaultMilestones.find { it.id == id }?.title }
        val newBest = if (state.mode == OddColourMode.SPEED_CHALLENGE) {
            listOfNotNull(state.bestSpeedTimeSeconds, state.elapsedSeconds).minOrNull()
        } else {
            state.bestSpeedTimeSeconds
        }
        _uiState.update {
            it.copy(
                phase = OddColourPhase.RESULTS,
                score = finalScore,
                mistakes = mistakes,
                bestSpeedTimeSeconds = newBest,
                unlockedMilestoneIds = unlocked,
                newlyUnlockedTitle = newTitle ?: it.newlyUnlockedTitle
            )
        }
        if (!hasSavedCurrentRun) {
            hasSavedCurrentRun = true
            viewModelScope.launch {
                val maxScore = if (state.mode == OddColourMode.SPEED_CHALLENGE) {
                    OddColourEngine.SPEED_CHALLENGE_LEVELS
                } else {
                    maxOf(finalScore, levelReached)
                }
                repository.recordCompletedSession(
                    activity = ActivityType.ODD_COLOUR_OUT,
                    score = finalScore,
                    maxScore = maxScore,
                    durationMillis = state.elapsedSeconds * 1000L,
                    correctCount = finalScore,
                    incorrectCount = mistakes,
                    difficulty = state.mode.title,
                    details = "${state.mode.title} • Level reached: $levelReached"
                )
            }
        }
    }

    private fun persistNewUnlocks(newIds: Set<String>) {
        if (newIds.isEmpty()) return
        viewModelScope.launch {
            newIds.forEach { id ->
                OddColourEngine.defaultMilestones.find { it.id == id }?.let { milestone ->
                    repository.saveUnlockedAchievement(milestone.id, milestone.title, milestone.description)
                }
            }
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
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
        timerJob?.cancel()
    }
}
