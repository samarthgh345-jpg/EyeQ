package com.eyeq.app.features.colourblindness

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

/**
 * Original educational pseudoisochromatic colour-discrimination plate specification.
 * Does NOT copy or reproduce copyrighted Ishihara plates.
 */
data class ColourPlate(
    val id: Int,
    val expectedNumber: String,
    val fgPalette: List<Color>,
    val bgPalette: List<Color>,
    val seed: Int,
    val note: String
)

data class PlateDot(
    val x: Float,      // Normalized [-1, 1]
    val y: Float,      // Normalized [-1, 1]
    val radius: Float, // Normalized relative to plate radius
    val isForeground: Boolean,
    val colorIndex: Int
)

object ColourBlindnessEngine {
    val plates: List<ColourPlate> = listOf(
        ColourPlate(1, "12", listOf(Color(0xFFE65100), Color(0xFFFF7043), Color(0xFFF57C00)), listOf(Color(0xFF43A047), Color(0xFF66BB6A), Color(0xFF81C784)), 101, "High-contrast warm/cool demonstration plate."),
        ColourPlate(2, "8", listOf(Color(0xFFC62828), Color(0xFFE53935), Color(0xFFD84315)), listOf(Color(0xFF558B2F), Color(0xFF7CB342), Color(0xFF9CCC65)), 202, "Red-green contrast pattern."),
        ColourPlate(3, "5", listOf(Color(0xFFEF6C00), Color(0xFFFB8C00), Color(0xFFE64A19)), listOf(Color(0xFF2E7D32), Color(0xFF4CAF50), Color(0xFF689F38)), 303, "Orange-green discrimination pattern."),
        ColourPlate(4, "29", listOf(Color(0xFFD84315), Color(0xFFFF5722), Color(0xFFBF360C)), listOf(Color(0xFF689F38), Color(0xFF8BC34A), Color(0xFF558B2F)), 404, "Two-digit red-green screening pattern."),
        ColourPlate(5, "74", listOf(Color(0xFF43A047), Color(0xFF2E7D32), Color(0xFF558B2F)), listOf(Color(0xFFE65100), Color(0xFFF4511E), Color(0xFFFF7043)), 505, "Inverted green-on-orange pattern."),
        ColourPlate(6, "6", listOf(Color(0xFF1565C0), Color(0xFF1E88E5), Color(0xFF0288D1)), listOf(Color(0xFFFBC02D), Color(0xFFFFCA28), Color(0xFFFFD54F)), 606, "Blue-yellow contrast educational pattern."),
        ColourPlate(7, "45", listOf(Color(0xFFD32F2F), Color(0xFFE64A19), Color(0xFFF4511E)), listOf(Color(0xFF388E3C), Color(0xFF66BB6A), Color(0xFF7CB342)), 707, "Two-digit warm-on-green pattern."),
        ColourPlate(8, "3", listOf(Color(0xFFAD1457), Color(0xFFC2185B), Color(0xFFD81B60)), listOf(Color(0xFF455A64), Color(0xFF607D8B), Color(0xFF78909C)), 808, "Magenta-slate contrast pattern."),
        ColourPlate(9, "16", listOf(Color(0xFFF57C00), Color(0xFFFF8F00), Color(0xFFEF6C00)), listOf(Color(0xFF33691E), Color(0xFF558B2F), Color(0xFF689F38)), 909, "Amber-olive contrast pattern."),
        ColourPlate(10, "42", listOf(Color(0xFF00838F), Color(0xFF0097A7), Color(0xFF00ACC1)), listOf(Color(0xFFE57373), Color(0xFFEF5350), Color(0xFFFF8A65)), 1010, "Teal-coral discrimination pattern."),
        ColourPlate(11, "7", listOf(Color(0xFFC62828), Color(0xFFD32F2F), Color(0xFFE53935)), listOf(Color(0xFF7CB342), Color(0xFF9CCC65), Color(0xFF8BC34A)), 1111, "Single-digit red-green contrast."),
        ColourPlate(12, "9", listOf(Color(0xFF6A1B9A), Color(0xFF8E24AA), Color(0xFF7B1FA2)), listOf(Color(0xFFAFB42B), Color(0xFFC0CA33), Color(0xFFD4E157)), 1212, "Purple-lime educational contrast.")
    )

    // Simple 5x7 bitmap glyphs for crisp algorithmic dot-plate numbers
    private val glyphs: Map<Char, List<String>> = mapOf(
        '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
        '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
        '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
        '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
        '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
        '6' to listOf("01110", "10000", "11110", "10001", "10001", "10001", "01110"),
        '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "01110")
    )

    private fun isInsideNumber(text: String, nx: Float, ny: Float): Boolean {
        val count = text.length
        val charW = if (count == 1) 0.90f else 0.56f
        val gap = 0.14f
        val totalW = count * charW + (count - 1) * gap
        val charH = 1.05f
        val left = -totalW / 2f
        val top = -charH / 2f

        if (ny < top || ny > top + charH) return false
        val row = (((ny - top) / charH) * 7f).toInt().coerceIn(0, 6)

        for (i in text.indices) {
            val cLeft = left + i * (charW + gap)
            if (nx in cLeft..(cLeft + charW)) {
                val col = (((nx - cLeft) / charW) * 5f).toInt().coerceIn(0, 4)
                val glyph = glyphs[text[i]] ?: return false
                return glyph[row][col] == '1'
            }
        }
        return false
    }

    fun generateDots(plate: ColourPlate): List<PlateDot> {
        val rng = Random(plate.seed)
        val dots = mutableListOf<PlateDot>()
        // Structured jittered grid so dots are dense, crisp, and evenly distributed
        val grid = 19
        for (gy in 0 until grid) {
            for (gx in 0 until grid) {
                val baseX = -0.92f + (gx.toFloat() / (grid - 1)) * 1.84f
                val baseY = -0.92f + (gy.toFloat() / (grid - 1)) * 1.84f
                val x = baseX + (rng.nextFloat() - 0.5f) * 0.045f
                val y = baseY + (rng.nextFloat() - 0.5f) * 0.045f
                if (x * x + y * y > 0.92f * 0.92f) continue
                val fg = isInsideNumber(plate.expectedNumber, x, y)
                val radius = 0.032f + rng.nextFloat() * 0.020f
                val colorIndex = rng.nextInt(if (fg) plate.fgPalette.size else plate.bgPalette.size)
                dots.add(PlateDot(x, y, radius, fg, colorIndex))
            }
        }
        return dots
    }

    fun evaluateSummary(correct: Int, total: Int): String {
        val pct = if (total > 0) (correct * 100) / total else 0
        return when {
            pct >= 85 -> "Strong colour-discrimination performance ($correct/$total, $pct%) on these original educational plates."
            pct >= 60 -> "Moderate result ($correct/$total, $pct%). Screen brightness and colour filters can affect scores."
            else -> "You matched $correct/$total ($pct%) plates. Because displays vary widely, consult an eye care professional for clinical colour vision testing."
        }
    }
}
