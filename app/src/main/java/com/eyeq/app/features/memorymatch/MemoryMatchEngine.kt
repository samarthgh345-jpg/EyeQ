package com.eyeq.app.features.memorymatch

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class MemoryDifficulty(val label: String, val pairCount: Int, val columns: Int, val timeSeconds: Int, val moveLimit: Int) {
    EASY("Easy", 4, 2, 60, 12),
    MEDIUM("Medium", 6, 3, 75, 18),
    HARD("Hard", 8, 4, 90, 24)
}

enum class MemoryMode(val label: String) {
    UNLIMITED("Unlimited"),
    MOVES_LIMITED("Moves-limited")
}

data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val color: Color,
    val symbol: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

object MemoryMatchEngine {
    private val pairPalette = listOf(
        Color(0xFFD32F2F) to "●",
        Color(0xFF1976D2) to "■",
        Color(0xFF388E3C) to "▲",
        Color(0xFFFBC02D) to "◆",
        Color(0xFF7B1FA2) to "★",
        Color(0xFFE64A19) to "✚",
        Color(0xFF0097A7) to "♥",
        Color(0xFF5D4037) to "♣"
    )

    fun createDeck(difficulty: MemoryDifficulty, random: Random = Random.Default): List<MemoryCard> {
        val pairs = pairPalette.take(difficulty.pairCount)
        val raw = mutableListOf<Pair<Int, Pair<Color, String>>>()
        pairs.forEachIndexed { idx, visual ->
            raw.add(idx to visual)
            raw.add(idx to visual)
        }
        return raw.shuffled(random).mapIndexed { cardIdx, (pairId, visual) ->
            MemoryCard(
                id = cardIdx,
                pairId = pairId,
                color = visual.first,
                symbol = visual.second
            )
        }
    }

    fun isMatch(first: MemoryCard, second: MemoryCard): Boolean {
        return first.id != second.id && first.pairId == second.pairId
    }
}
