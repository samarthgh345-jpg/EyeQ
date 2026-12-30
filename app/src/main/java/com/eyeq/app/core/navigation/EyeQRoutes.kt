package com.eyeq.app.core.navigation

/**
 * Single source of truth for all Navigation Compose destinations in EyeQ.
 */
object EyeQRoutes {
    const val HOME = "home"
    const val FUN_IQ_GAMES = "fun_iq_games"

    // Secondary navigation entry points (Profile, History, Settings)
    const val PROFILE = "profile"
    const val HISTORY = "history"
    const val SETTINGS = "settings"

    // Primary vision tests & modules
    const val VISUAL_ACUITY = "visual_acuity"
    const val VISION_DIRECTIONAL = "vision_directional"
    const val COLOUR_BLINDNESS = "colour_blindness"
    const val ODD_COLOUR_OUT = "odd_colour_out"
    const val EYE_AWARENESS_QUIZ = "eye_awareness_quiz"

    // Fun IQ Games
    const val TAP_GAME = "tap_game"
    const val NUMBER_HUNT = "number_hunt"
    const val NUMBER_SEQUENCE = "number_sequence"
    const val MEMORY_MATCH = "memory_match"
    const val MIND_MIRROR = "mind_mirror"

    val allRoutes: List<String> = listOf(
        HOME,
        FUN_IQ_GAMES,
        PROFILE,
        HISTORY,
        SETTINGS,
        VISUAL_ACUITY,
        VISION_DIRECTIONAL,
        COLOUR_BLINDNESS,
        ODD_COLOUR_OUT,
        EYE_AWARENESS_QUIZ,
        TAP_GAME,
        NUMBER_HUNT,
        NUMBER_SEQUENCE,
        MEMORY_MATCH,
        MIND_MIRROR
    )
}
