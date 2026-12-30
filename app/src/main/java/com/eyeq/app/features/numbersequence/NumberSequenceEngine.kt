package com.eyeq.app.features.numbersequence

import kotlin.random.Random

object NumberSequenceEngine {
    const val GRID_SIZE = 9

    fun extendSequence(current: List<Int>, random: Random = Random.Default): List<Int> {
        return current + (1 + random.nextInt(GRID_SIZE))
    }

    fun isStepCorrect(sequence: List<Int>, stepIndex: Int, tappedTile: Int): Boolean {
        return stepIndex in sequence.indices && sequence[stepIndex] == tappedTile
    }
}
