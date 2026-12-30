package com.eyeq.app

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

class AllModulesEngineTest {

    // 1. Visual Acuity
    @Test
    fun visualAcuityGenerates20LevelsWithShrinkingFontsAndUniqueOptions() {
        val questions = VisualAcuityEngine.generateQuestions(Random(42))
        assertEquals(20, questions.size)
        assertTrue(questions.first().fontSizeSp > questions.last().fontSizeSp)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.code in q.options)
        }
        assertTrue(VisualAcuityEngine.evaluateSummary(18, EyeSide.LEFT).contains("18/20"))
    }

    // 2. Vision Directional
    @Test
    fun directionTestClassifiesSwipesAndShrinksChallenges() {
        assertEquals(SwipeDirection.RIGHT, DirectionTestEngine.classifySwipe(120f, 10f))
        assertEquals(SwipeDirection.LEFT, DirectionTestEngine.classifySwipe(-120f, 10f))
        assertEquals(SwipeDirection.DOWN, DirectionTestEngine.classifySwipe(10f, 120f))
        assertEquals(SwipeDirection.UP, DirectionTestEngine.classifySwipe(10f, -120f))
        assertNull(DirectionTestEngine.classifySwipe(10f, 15f))

        val challenges = DirectionTestEngine.generateChallenges(Random(7))
        assertEquals(20, challenges.size)
        assertTrue(challenges.first().sizeDp > challenges.last().sizeDp)
        assertTrue(challenges.first().alpha > challenges.last().alpha)
    }

    // 3. Colour Blindness
    @Test
    fun colourBlindnessGeneratesOriginalPlatesWithForegroundAndBackgroundDots() {
        assertTrue(ColourBlindnessEngine.plates.size >= 10)
        val firstPlate = ColourBlindnessEngine.plates.first()
        val dots = ColourBlindnessEngine.generateDots(firstPlate)
        assertTrue(dots.any { it.isForeground })
        assertTrue(dots.any { !it.isForeground })
        assertTrue(ColourBlindnessEngine.evaluateSummary(10, 12).contains("10/12"))
    }

    // 4. Odd Colour Out
    @Test
    fun oddColourProgressesGridSizeAndUnlocksMilestones() {
        assertEquals(2, OddColourEngine.gridSizeForLevel(1))
        assertEquals(4, OddColourEngine.gridSizeForLevel(3))
        assertEquals(7, OddColourEngine.gridSizeForLevel(12))

        val puzzle = OddColourEngine.generatePuzzle(5, Random(11))
        assertNotEquals(puzzle.baseColor, puzzle.oddColor)
        assertTrue(puzzle.oddIndex in 0 until puzzle.gridSize * puzzle.gridSize)

        val unlocked = OddColourEngine.evaluateUnlocks(OddColourMode.FIND_THE_ODD_ONE, 15, 0, emptySet())
        assertTrue("level_up" in unlocked && "sharp_eye" in unlocked)
        val speedUnlocked = OddColourEngine.evaluateUnlocks(OddColourMode.SPEED_CHALLENGE, 10, 14, emptySet())
        assertTrue("flash" in speedUnlocked)
    }

    // 5. Eye Awareness Quiz
    @Test
    fun eyeQuizBankIsValid() {
        assertEquals(10, EyeQuizBank.questions.size)
        EyeQuizBank.questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.explanation.isNotBlank())
        }
    }

    // 6. Tap Game
    @Test
    fun tapGameComputesReactionTimeAndAccuracySafely() {
        assertEquals(250L, TapGameEngine.reactionTimeMs(1_000_000_000L, 1_250_000_000L))
        assertEquals(0L, TapGameEngine.reactionTimeMs(1_500_000_000L, 1_000_000_000L))
        assertEquals(200L, TapGameEngine.averageReactionMs(listOf(100L, 200L, 300L)))
        assertEquals(0L, TapGameEngine.averageReactionMs(emptyList()))
        assertEquals(80, TapGameEngine.accuracyPercent(8, 2))
        assertEquals(0, TapGameEngine.accuracyPercent(0, 0))
    }

    // 7. Number Hunt
    @Test
    fun numberHuntValidatesAscendingOrderAndCompletion() {
        val grid = NumberHuntEngine.generateGrid(Random(3))
        assertEquals((1..20).toSet(), grid.toSet())

        val correct = NumberHuntEngine.evaluateTap(1, 1, 0)
        assertTrue(correct.isCorrect)
        assertEquals(2, correct.nextExpected)
        assertEquals(1, correct.score)

        val wrong = NumberHuntEngine.evaluateTap(5, 2, 1)
        assertFalse(wrong.isCorrect)
        assertEquals(2, wrong.nextExpected)

        val done = NumberHuntEngine.evaluateTap(20, 20, 19)
        assertTrue(done.isCorrect && done.isCompleted)
        assertEquals(20, done.score)
    }

    // 8. Number Sequence
    @Test
    fun numberSequenceExtendsAndValidatesSteps() {
        val seq = NumberSequenceEngine.extendSequence(listOf(1, 5), Random(9))
        assertEquals(3, seq.size)
        assertTrue(seq.last() in 1..9)
        assertTrue(NumberSequenceEngine.isStepCorrect(seq, 1, 5))
        assertFalse(NumberSequenceEngine.isStepCorrect(seq, 1, 9))
        assertFalse(NumberSequenceEngine.isStepCorrect(seq, 99, 1))
    }

    // 9. Memory Match
    @Test
    fun memoryMatchCreatesPairsAndMatchesCorrectly() {
        val deck = MemoryMatchEngine.createDeck(MemoryDifficulty.MEDIUM, Random(5))
        assertEquals(12, deck.size)
        deck.groupBy { it.pairId }.values.forEach { pair ->
            assertEquals(2, pair.size)
            assertTrue(MemoryMatchEngine.isMatch(pair[0], pair[1]))
            assertFalse(MemoryMatchEngine.isMatch(pair[0], pair[0]))
        }
        val otherPair = deck.first { it.pairId != deck.first().pairId }
        assertFalse(MemoryMatchEngine.isMatch(deck.first(), otherPair))
    }

    // 10. Mind Mirror
    @Test
    fun mindMirrorGeneratesConsistentSameAndDifferentPuzzles() {
        repeat(20) { i ->
            val p = MindMirrorEngine.generatePuzzle(i + 1, Random(i))
            if (p.areSame) {
                assertEquals(p.leftSegments, p.rightSegments)
            } else {
                assertNotEquals(p.leftSegments, p.rightSegments)
            }
        }
        assertEquals(70, MindMirrorEngine.accuracyPercent(7, 10))
        assertEquals(0, MindMirrorEngine.accuracyPercent(0, 0))
    }
}
