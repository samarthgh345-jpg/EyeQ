package com.eyeq.app.features.oddcolourout

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class OddColourMode(val title: String) {
    FIND_THE_ODD_ONE("Find The Odd One"),
    SPEED_CHALLENGE("Speed Challenge")
}

data class OddColourMilestone(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean = false
)

data class OddColourPuzzle(
    val level: Int,
    val gridSize: Int,
    val baseColor: Color,
    val oddColor: Color,
    val oddIndex: Int
)

object OddColourEngine {
    const val MAX_GRID = 7
    const val SPEED_CHALLENGE_LEVELS = 10

    val defaultMilestones: List<OddColourMilestone> = listOf(
        OddColourMilestone("level_up", "Level Up", "Reach level 10 in Find The Odd One"),
        OddColourMilestone("sharp_eye", "Sharp Eye", "Reach level 15 in Find The Odd One"),
        OddColourMilestone("colour_master", "Colour Master", "Reach level 20 in Find The Odd One"),
        OddColourMilestone("quick_finder", "Quick Finder", "Complete Speed Challenge under 40s"),
        OddColourMilestone("speedster", "Speedster", "Complete Speed Challenge under 25s"),
        OddColourMilestone("flash", "Flash", "Complete Speed Challenge under 15s")
    )

    fun gridSizeForLevel(level: Int): Int {
        return when {
            level <= 1 -> 2
            level <= 2 -> 3
            level <= 4 -> 4
            level <= 6 -> 5
            level <= 8 -> 6
            else -> MAX_GRID
        }
    }

    /**
     * Generates an RGB colour difference that starts clear and narrows progressively
     * while remaining distinguishable across typical mobile displays.
     */
    fun generatePuzzle(level: Int, random: Random = Random.Default): OddColourPuzzle {
        val gridSize = gridSizeForLevel(level)
        val totalCells = gridSize * gridSize

        val r = 60 + random.nextInt(140)
        val g = 60 + random.nextInt(140)
        val b = 60 + random.nextInt(140)

        val delta = (46 - level * 2).coerceAtLeast(10)
        val sign = if (r > 160 && g > 160) -1 else 1
        val oddR = (r + sign * delta).coerceIn(0, 255)
        val oddG = (g + sign * (delta * 0.85f).toInt()).coerceIn(0, 255)
        val oddB = (b + sign * delta).coerceIn(0, 255)

        return OddColourPuzzle(
            level = level,
            gridSize = gridSize,
            baseColor = Color(r, g, b),
            oddColor = Color(oddR, oddG, oddB),
            oddIndex = random.nextInt(totalCells)
        )
    }

    fun evaluateUnlocks(
        mode: OddColourMode,
        levelReached: Int,
        elapsedSeconds: Int,
        existing: Set<String>
    ): Set<String> {
        val unlocked = existing.toMutableSet()
        if (mode == OddColourMode.FIND_THE_ODD_ONE) {
            if (levelReached >= 10) unlocked.add("level_up")
            if (levelReached >= 15) unlocked.add("sharp_eye")
            if (levelReached >= 20) unlocked.add("colour_master")
        } else {
            if (elapsedSeconds <= 40) unlocked.add("quick_finder")
            if (elapsedSeconds <= 25) unlocked.add("speedster")
            if (elapsedSeconds <= 15) unlocked.add("flash")
        }
        return unlocked
    }
}
