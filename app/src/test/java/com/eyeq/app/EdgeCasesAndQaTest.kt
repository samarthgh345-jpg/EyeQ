package com.eyeq.app

import com.eyeq.app.core.datastore.UserSettings
import com.eyeq.app.core.utils.CsvExporter
import com.eyeq.app.features.colourblindness.ColourBlindnessEngine
import com.eyeq.app.features.directiontest.DirectionTestEngine
import com.eyeq.app.features.directiontest.SwipeDirection
import com.eyeq.app.features.eyequiz.EyeQuizBank
import com.eyeq.app.features.memorymatch.MemoryDifficulty
import com.eyeq.app.features.memorymatch.MemoryMatchEngine
import com.eyeq.app.features.mindmirror.MindMirrorEngine
import com.eyeq.app.features.numberhunt.NumberHuntEngine
import com.eyeq.app.features.numbersequence.NumberSequenceEngine
import com.eyeq.app.features.oddcolourout.OddColourEngine
import com.eyeq.app.features.oddcolourout.OddColourMode
import com.eyeq.app.features.tapgame.TapGameEngine
import com.eyeq.app.features.visualacuity.EyeSide
import com.eyeq.app.features.visualacuity.VisualAcuityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EdgeCasesAndQaTest {

    @Test
    fun visualAcuityFontSizeClampsOutOfRangeLevels() {
        assertEquals(VisualAcuityEngine.fontSizeForLevel(1), VisualAcuityEngine.fontSizeForLevel(-10), 0.001f)
        assertEquals(VisualAcuityEngine.fontSizeForLevel(20), VisualAcuityEngine.fontSizeForLevel(999), 0.001f)
        assertTrue(VisualAcuityEngine.evaluateSummary(0, EyeSide.RIGHT).contains("right eye"))
    }

    @Test
    fun directionTestIgnoresTinySwipesAndClampsAlpha() {
        assertNull(DirectionTestEngine.classifySwipe(0f, 0f))
        assertNull(DirectionTestEngine.classifySwipe(49f, -49f))
        assertEquals(SwipeDirection.LEFT, DirectionTestEngine.classifySwipe(-80f, 20f))
        assertEquals(DirectionTestEngine.alphaForLevel(1), DirectionTestEngine.alphaForLevel(0), 0.001f)
        assertEquals(DirectionTestEngine.alphaForLevel(20), DirectionTestEngine.alphaForLevel(50), 0.001f)
    }

    @Test
    fun colourBlindnessSummaryHandlesZeroAndFullScore() {
        assertTrue(ColourBlindnessEngine.evaluateSummary(0, 0).contains("0/0"))
        assertTrue(ColourBlindnessEngine.evaluateSummary(12, 12).contains("100%"))
        assertTrue(ColourBlindnessEngine.plates.all { it.expectedNumber.isNotBlank() })
    }

    @Test
    fun oddColourEngineDoesNotExceedMaxGridOrCollapseDelta() {
        assertEquals(7, OddColourEngine.gridSizeForLevel(100))
        val deepPuzzle = OddColourEngine.generatePuzzle(50, Random(99))
        assertNotEquals(deepPuzzle.baseColor, deepPuzzle.oddColor)
        val noUnlock = OddColourEngine.evaluateUnlocks(OddColourMode.SPEED_CHALLENGE, 10, 999, emptySet())
        assertTrue(noUnlock.isEmpty())
    }

    @Test
    fun eyeQuizSummaryCoversAllScoreBands() {
        assertTrue(EyeQuizBank.evaluateSummary(10, 10).contains("great"))
        assertTrue(EyeQuizBank.evaluateSummary(6, 10).contains("60%"))
        assertTrue(EyeQuizBank.evaluateSummary(2, 10).contains("2/10"))
    }

    @Test
    fun tapGameTargetStaysWithinSafeViewportBounds() {
        repeat(50) { i ->
            val t = TapGameEngine.spawnTarget(i.toLong(), 0L, Random(i))
            assertTrue(t.xFraction in 0.14f..0.86f)
            assertTrue(t.yFraction in 0.14f..0.86f)
        }
    }

    @Test
    fun numberHuntIgnoresOutOfOrderTapWithoutChangingScore() {
        val wrong = NumberHuntEngine.evaluateTap(10, 3, 2)
        assertFalse(wrong.isCorrect)
        assertFalse(wrong.isCompleted)
        assertEquals(2, wrong.score)
        assertEquals(3, wrong.nextExpected)
    }

    @Test
    fun numberSequenceRejectsNegativeAndOutOfBoundsStep() {
        val seq = listOf(2, 4, 6)
        assertFalse(NumberSequenceEngine.isStepCorrect(seq, -1, 2))
        assertFalse(NumberSequenceEngine.isStepCorrect(seq, 3, 6))
        assertTrue(NumberSequenceEngine.isStepCorrect(seq, 0, 2))
    }

    @Test
    fun memoryMatchDeckSizesMatchEveryDifficulty() {
        MemoryDifficulty.entries.forEach { diff ->
            val deck = MemoryMatchEngine.createDeck(diff, Random(123))
            assertEquals(diff.pairCount * 2, deck.size)
            assertEquals(diff.pairCount, deck.map { it.pairId }.toSet().size)
        }
    }

    @Test
    fun mindMirrorAlwaysProducesValidSegmentIndices() {
        repeat(30) { i ->
            val p = MindMirrorEngine.generatePuzzle(i + 1, Random(i + 100))
            assertTrue(p.leftSegments.all { it in 0 until MindMirrorEngine.TOTAL_SEGMENTS })
            assertTrue(p.rightSegments.all { it in 0 until MindMirrorEngine.TOTAL_SEGMENTS })
        }
    }

    @Test
    fun csvExporterHandlesCarriageReturnAndQuotesTogether() {
        val escaped = CsvExporter.escapeCsv("a,\"b\"\rc")
        assertEquals("\"a,\"\"b\"\"\rc\"", escaped)
    }

    @Test
    fun userSettingsDefaultThemeIsClassicEyeQ() {
        val s = UserSettings()
        assertEquals("classic_eyeq", s.themeMode)
        assertEquals(1.0f, s.textScale, 0.001f)
    }
}
