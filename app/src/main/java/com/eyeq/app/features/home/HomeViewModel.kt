package com.eyeq.app.features.home

import androidx.lifecycle.ViewModel
import com.eyeq.app.core.navigation.EyeQRoutes
import com.eyeq.app.domain.model.ActivityType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class MenuAction(
    val id: String,
    val label: String,
    val route: String
)

data class HomeUiState(
    val primaryButtons: List<MenuAction> = defaultPrimaryButtons,
    val funIqGameButtons: List<MenuAction> = defaultFunIqGameButtons
) {
    companion object {
        val defaultPrimaryButtons = listOf(
            MenuAction(ActivityType.VISUAL_ACUITY.id, "VISUAL ACUITY TEST", EyeQRoutes.VISUAL_ACUITY),
            MenuAction(ActivityType.VISION_DIRECTIONAL.id, "VISION DIRECTIONAL TEST", EyeQRoutes.VISION_DIRECTIONAL),
            MenuAction(ActivityType.COLOUR_BLINDNESS.id, "COLOUR BLINDNESS TEST", EyeQRoutes.COLOUR_BLINDNESS),
            MenuAction(ActivityType.ODD_COLOUR_OUT.id, "ODD COLOUR OUT", EyeQRoutes.ODD_COLOUR_OUT),
            MenuAction(ActivityType.EYE_AWARENESS_QUIZ.id, "EYE AWARENESS QUIZ", EyeQRoutes.EYE_AWARENESS_QUIZ),
            MenuAction("fun_iq_games", "FUN IQ GAMES", EyeQRoutes.FUN_IQ_GAMES)
        )

        val defaultFunIqGameButtons = listOf(
            MenuAction(ActivityType.TAP_GAME.id, "TAP GAME", EyeQRoutes.TAP_GAME),
            MenuAction(ActivityType.NUMBER_HUNT.id, "NUMBER HUNT GAME", EyeQRoutes.NUMBER_HUNT),
            MenuAction(ActivityType.NUMBER_SEQUENCE.id, "NUMBER SEQUENCE GAME", EyeQRoutes.NUMBER_SEQUENCE),
            MenuAction(ActivityType.MEMORY_MATCH.id, "MEMORY MATCH GAME", EyeQRoutes.MEMORY_MATCH),
            MenuAction(ActivityType.MIND_MIRROR.id, "MIND MIRROR GAME", EyeQRoutes.MIND_MIRROR)
        )
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
}
