package com.eyeq.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.eyeq.app.features.colourblindness.ColourBlindnessScreen
import com.eyeq.app.features.directiontest.DirectionTestScreen
import com.eyeq.app.features.eyequiz.EyeAwarenessQuizScreen
import com.eyeq.app.features.history.HistoryScreen
import com.eyeq.app.features.home.FunIqGamesScreen
import com.eyeq.app.features.home.HomeScreen
import com.eyeq.app.features.memorymatch.MemoryMatchScreen
import com.eyeq.app.features.mindmirror.MindMirrorScreen
import com.eyeq.app.features.numberhunt.NumberHuntScreen
import com.eyeq.app.features.numbersequence.NumberSequenceScreen
import com.eyeq.app.features.oddcolourout.OddColourOutScreen
import com.eyeq.app.features.profile.ProfileScreen
import com.eyeq.app.features.profile.SettingsScreen
import com.eyeq.app.features.tapgame.TapGameScreen
import com.eyeq.app.features.visualacuity.VisualAcuityScreen

@Composable
fun EyeQNavHost(
    navController: NavHostController = rememberNavController()
) {
    val goHome: () -> Unit = {
        navController.popBackStack(EyeQRoutes.HOME, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = EyeQRoutes.HOME
    ) {
        composable(EyeQRoutes.HOME) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) },
                onProfileClick = { navController.navigate(EyeQRoutes.PROFILE) },
                onHistoryClick = { navController.navigate(EyeQRoutes.HISTORY) },
                onSettingsClick = { navController.navigate(EyeQRoutes.SETTINGS) }
            )
        }

        composable(EyeQRoutes.FUN_IQ_GAMES) {
            FunIqGamesScreen(
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Secondary screens (Room + DataStore)
        composable(EyeQRoutes.PROFILE) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onMainMenu = goHome
            )
        }

        composable(EyeQRoutes.HISTORY) {
            HistoryScreen(
                onBackClick = { navController.popBackStack() },
                onMainMenu = goHome
            )
        }

        composable(EyeQRoutes.SETTINGS) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onMainMenu = goHome
            )
        }

        // All 10 functional modules
        composable(EyeQRoutes.VISUAL_ACUITY) {
            VisualAcuityScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.VISION_DIRECTIONAL) {
            DirectionTestScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.COLOUR_BLINDNESS) {
            ColourBlindnessScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.ODD_COLOUR_OUT) {
            OddColourOutScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.EYE_AWARENESS_QUIZ) {
            EyeAwarenessQuizScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.TAP_GAME) {
            TapGameScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.NUMBER_HUNT) {
            NumberHuntScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.NUMBER_SEQUENCE) {
            NumberSequenceScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.MEMORY_MATCH) {
            MemoryMatchScreen(onMainMenu = goHome)
        }

        composable(EyeQRoutes.MIND_MIRROR) {
            MindMirrorScreen(onMainMenu = goHome)
        }
    }
}
