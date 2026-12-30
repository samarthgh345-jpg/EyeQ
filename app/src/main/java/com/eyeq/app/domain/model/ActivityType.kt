package com.eyeq.app.domain.model

enum class ActivityCategory {
    PRIMARY_TEST,
    FUN_IQ_GAME
}

enum class ActivityType(
    val id: String,
    val displayName: String,
    val category: ActivityCategory,
    val plannedPhase: String
) {
    VISUAL_ACUITY(
        id = "visual_acuity",
        displayName = "Visual Acuity Test",
        category = ActivityCategory.PRIMARY_TEST,
        plannedPhase = "Phase 3"
    ),
    VISION_DIRECTIONAL(
        id = "vision_directional",
        displayName = "Vision Directional Test",
        category = ActivityCategory.PRIMARY_TEST,
        plannedPhase = "Phase 3"
    ),
    COLOUR_BLINDNESS(
        id = "colour_blindness",
        displayName = "Colour Blindness Test",
        category = ActivityCategory.PRIMARY_TEST,
        plannedPhase = "Phase 3"
    ),
    ODD_COLOUR_OUT(
        id = "odd_colour_out",
        displayName = "Odd Colour Out",
        category = ActivityCategory.PRIMARY_TEST,
        plannedPhase = "Phase 4"
    ),
    EYE_AWARENESS_QUIZ(
        id = "eye_awareness_quiz",
        displayName = "Eye Awareness Quiz",
        category = ActivityCategory.PRIMARY_TEST,
        plannedPhase = "Phase 4"
    ),
    TAP_GAME(
        id = "tap_game",
        displayName = "Tap Game",
        category = ActivityCategory.FUN_IQ_GAME,
        plannedPhase = "Phase 5"
    ),
    NUMBER_HUNT(
        id = "number_hunt",
        displayName = "Number Hunt Game",
        category = ActivityCategory.FUN_IQ_GAME,
        plannedPhase = "Phase 5"
    ),
    NUMBER_SEQUENCE(
        id = "number_sequence",
        displayName = "Number Sequence Game",
        category = ActivityCategory.FUN_IQ_GAME,
        plannedPhase = "Phase 5"
    ),
    MEMORY_MATCH(
        id = "memory_match",
        displayName = "Memory Match Game",
        category = ActivityCategory.FUN_IQ_GAME,
        plannedPhase = "Phase 5"
    ),
    MIND_MIRROR(
        id = "mind_mirror",
        displayName = "Mind Mirror Game",
        category = ActivityCategory.FUN_IQ_GAME,
        plannedPhase = "Phase 5"
    );

    companion object {
        fun fromId(id: String): ActivityType? = entries.find { it.id == id }
    }
}
