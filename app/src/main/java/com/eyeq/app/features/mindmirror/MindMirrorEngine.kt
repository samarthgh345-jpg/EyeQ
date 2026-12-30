package com.eyeq.app.features.mindmirror

import kotlin.random.Random

enum class MindMirrorDifficulty(val label: String, val showDurationMs: Long) {
    EASY("Easy (4s preview)", 4000L),
    MEDIUM("Medium (2.5s preview)", 2500L),
    HARD("Hard (1.5s preview)", 1500L)
}

/**
 * Each puzzle consists of two 3x3 black-and-white geometric line-art patterns.
 * First the reference pattern is shown briefly, then both patterns are compared
 * as SAME or DIFFERENT (combining original Fig 6.2.14 visual discrimination with memory).
 */
data class MindMirrorPuzzle(
    val round: Int,
    val leftSegments: Set<Int>,
    val rightSegments: Set<Int>,
    val areSame: Boolean
)

object MindMirrorEngine {
    const val TOTAL_ROUNDS = 10
    const val TOTAL_SEGMENTS = 12 // 6 horizontal/vertical outer+mid + 6 diagonals/accents

    fun generatePuzzle(round: Int, random: Random = Random.Default): MindMirrorPuzzle {
        val activeCount = (4 + round / 2).coerceAtMost(9)
        val left = (0 until TOTAL_SEGMENTS).shuffled(random).take(activeCount).toSet()
        val same = random.nextBoolean()
        val right = if (same) {
            left
        } else {
            val mutable = left.toMutableSet()
            val candidateToToggle = random.nextInt(TOTAL_SEGMENTS)
            if (candidateToToggle in mutable) mutable.remove(candidateToToggle)
            else mutable.add(candidateToToggle)
            mutable
        }
        return MindMirrorPuzzle(
            round = round,
            leftSegments = left,
            rightSegments = right,
            areSame = same
        )
    }

    fun accuracyPercent(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        return (correct * 100) / total
    }
}
