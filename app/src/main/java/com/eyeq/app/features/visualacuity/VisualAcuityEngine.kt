package com.eyeq.app.features.visualacuity

import kotlin.random.Random

enum class EyeSide(val label: String) {
    LEFT("Left Eye"),
    RIGHT("Right Eye")
}

data class VisualAcuityQuestion(
    val level: Int,
    val code: String,
    val fontSizeSp: Float,
    val options: List<String>
)

object VisualAcuityEngine {
    const val TOTAL_LEVELS = 20

    // Progressively smaller display sizes (informal screening only, NOT calibrated Snellen)
    fun fontSizeForLevel(level: Int): Float {
        val clamped = level.coerceIn(1, TOTAL_LEVELS)
        val start = 44f
        val end = 8f
        val t = (clamped - 1).toFloat() / (TOTAL_LEVELS - 1).toFloat()
        return start - (start - end) * t
    }

    fun generateQuestions(random: Random = Random.Default): List<VisualAcuityQuestion> {
        val digits = "23456789"
        return (1..TOTAL_LEVELS).map { level ->
            val length = when {
                level <= 10 -> 5
                else -> 5
            }
            val code = buildString {
                repeat(length) { append(digits[random.nextInt(digits.length)]) }
            }
            val options = mutableSetOf(code)
            while (options.size < 4) {
                val chars = code.toCharArray()
                val idx = random.nextInt(chars.size)
                val replacement = digits[random.nextInt(digits.length)]
                chars[idx] = replacement
                if (random.nextBoolean()) {
                    val idx2 = random.nextInt(chars.size)
                    chars[idx2] = digits[random.nextInt(digits.length)]
                }
                options.add(String(chars))
            }
            VisualAcuityQuestion(
                level = level,
                code = code,
                fontSizeSp = fontSizeForLevel(level),
                options = options.shuffled(random)
            )
        }
    }

    fun evaluateSummary(score: Int, eyeSide: EyeSide): String {
        val pct = (score * 100) / TOTAL_LEVELS
        return when {
            score >= 17 -> "Strong informal screening performance for your ${eyeSide.label.lowercase()} ($score/$TOTAL_LEVELS, $pct%)."
            score >= 12 -> "Moderate informal screening performance for your ${eyeSide.label.lowercase()} ($score/$TOTAL_LEVELS, $pct%)."
            else -> "You identified $score/$TOTAL_LEVELS ($pct%) with your ${eyeSide.label.lowercase()}. Consider repeating in good lighting."
        }
    }
}
