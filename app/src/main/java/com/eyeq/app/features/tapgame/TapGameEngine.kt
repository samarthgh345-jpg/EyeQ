package com.eyeq.app.features.tapgame

import kotlin.random.Random

data class TapTarget(
    val id: Long,
    val xFraction: Float, // [0.12, 0.88]
    val yFraction: Float, // [0.12, 0.88]
    val spawnedAtNanos: Long
)

object TapGameEngine {
    const val GAME_DURATION_SECONDS = 30

    fun spawnTarget(id: Long, nowNanos: Long, random: Random = Random.Default): TapTarget {
        return TapTarget(
            id = id,
            xFraction = 0.14f + random.nextFloat() * 0.72f,
            yFraction = 0.14f + random.nextFloat() * 0.72f,
            spawnedAtNanos = nowNanos
        )
    }

    fun reactionTimeMs(spawnedAtNanos: Long, tappedAtNanos: Long): Long {
        if (tappedAtNanos <= spawnedAtNanos) return 0L
        return (tappedAtNanos - spawnedAtNanos) / 1_000_000L
    }

    fun averageReactionMs(times: List<Long>): Long {
        if (times.isEmpty()) return 0L
        return times.sum() / times.size
    }

    fun accuracyPercent(hits: Int, misses: Int): Int {
        val total = hits + misses
        if (total <= 0) return 0
        return (hits * 100) / total
    }
}
