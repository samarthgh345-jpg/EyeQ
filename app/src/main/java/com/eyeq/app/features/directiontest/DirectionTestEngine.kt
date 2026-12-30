package com.eyeq.app.features.directiontest

import kotlin.math.abs
import kotlin.random.Random

enum class SwipeDirection(val label: String, val symbol: String, val angleDegrees: Float) {
    UP("UP", "▲", -90f),
    RIGHT("RIGHT", "▶", 0f),
    DOWN("DOWN", "▼", 90f),
    LEFT("LEFT", "◀", 180f)
}

data class DirectionChallenge(
    val level: Int,
    val direction: SwipeDirection,
    val sizeDp: Float,
    val alpha: Float,
    val showWord: Boolean,
    val useLandoltC: Boolean
)

object DirectionTestEngine {
    const val TOTAL_LEVELS = 20
    const val SECONDS_PER_QUESTION = 5

    fun sizeForLevel(level: Int): Float {
        val clamped = level.coerceIn(1, TOTAL_LEVELS)
        val t = (clamped - 1).toFloat() / (TOTAL_LEVELS - 1).toFloat()
        return 76f - (76f - 18f) * t
    }

    fun alphaForLevel(level: Int): Float {
        val clamped = level.coerceIn(1, TOTAL_LEVELS)
        val t = (clamped - 1).toFloat() / (TOTAL_LEVELS - 1).toFloat()
        return 1.0f - 0.55f * t
    }

    fun generateChallenges(random: Random = Random.Default): List<DirectionChallenge> {
        val directions = SwipeDirection.entries
        return (1..TOTAL_LEVELS).map { level ->
            DirectionChallenge(
                level = level,
                direction = directions[random.nextInt(directions.size)],
                sizeDp = sizeForLevel(level),
                alpha = alphaForLevel(level),
                showWord = level <= 6 && level % 2 == 1,
                useLandoltC = level % 2 == 0
            )
        }
    }

    fun classifySwipe(dx: Float, dy: Float, minThreshold: Float = 50f): SwipeDirection? {
        if (abs(dx) < minThreshold && abs(dy) < minThreshold) return null
        return if (abs(dx) > abs(dy)) {
            if (dx > 0) SwipeDirection.RIGHT else SwipeDirection.LEFT
        } else {
            if (dy > 0) SwipeDirection.DOWN else SwipeDirection.UP
        }
    }

    fun evaluateSummary(score: Int): String {
        val pct = (score * 100) / TOTAL_LEVELS
        return when {
            score >= 17 -> "Great directional discrimination! ($pct% accuracy)"
            score >= 12 -> "Good effort! You got $score out of $TOTAL_LEVELS ($pct%)."
            else -> "You got $score out of $TOTAL_LEVELS ($pct%). Try again in a well-lit room."
        }
    }
}
