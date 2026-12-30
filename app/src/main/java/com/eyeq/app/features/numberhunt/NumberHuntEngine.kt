package com.eyeq.app.features.numberhunt

import kotlin.random.Random

data class HuntTapResult(
    val isCorrect: Boolean,
    val isCompleted: Boolean,
    val nextExpected: Int,
    val score: Int
)

object NumberHuntEngine {
    const val TOTAL_NUMBERS = 20

    fun generateGrid(random: Random = Random.Default): List<Int> {
        return (1..TOTAL_NUMBERS).shuffled(random)
    }

    fun evaluateTap(tappedNumber: Int, expectedNumber: Int, currentScore: Int): HuntTapResult {
        return if (tappedNumber == expectedNumber) {
            val newScore = currentScore + 1
            val completed = expectedNumber == TOTAL_NUMBERS
            HuntTapResult(
                isCorrect = true,
                isCompleted = completed,
                nextExpected = if (completed) expectedNumber else expectedNumber + 1,
                score = newScore
            )
        } else {
            HuntTapResult(
                isCorrect = false,
                isCompleted = false,
                nextExpected = expectedNumber,
                score = currentScore
            )
        }
    }
}
