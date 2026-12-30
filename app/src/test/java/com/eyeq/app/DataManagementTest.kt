package com.eyeq.app

import com.eyeq.app.core.database.AchievementEntity
import com.eyeq.app.core.database.TestSessionEntity
import com.eyeq.app.core.database.UserProfileEntity
import com.eyeq.app.core.utils.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataManagementTest {

    @Test
    fun csvExporterEscapesSpecialCharacters() {
        assertEquals("simple", CsvExporter.escapeCsv("simple"))
        assertEquals("\"hello, world\"", CsvExporter.escapeCsv("hello, world"))
        assertEquals("\"said \"\"hi\"\"\"", CsvExporter.escapeCsv("said \"hi\""))
        assertEquals("\"line1\nline2\"", CsvExporter.escapeCsv("line1\nline2"))
    }

    @Test
    fun csvExporterBuildsHeaderAndRowsCorrectly() {
        val sessions = listOf(
            TestSessionEntity(
                id = 1L,
                activityId = "visual_acuity",
                activityName = "Visual Acuity Test",
                score = 18,
                maxScore = 20,
                accuracyPercent = 90,
                durationMillis = 42_000L,
                correctCount = 18,
                incorrectCount = 2,
                difficulty = "Left Eye",
                details = "Left Eye, normal lighting",
                completedAtMillis = 1_735_555_200_000L
            ),
            TestSessionEntity(
                id = 2L,
                activityId = "tap_game",
                activityName = "Tap Game",
                score = 24,
                maxScore = 26,
                accuracyPercent = 92,
                durationMillis = 30_000L,
                correctCount = 24,
                incorrectCount = 2,
                difficulty = "Standard",
                details = "Avg RT: 310ms",
                completedAtMillis = 1_735_555_300_000L
            )
        )

        val csv = CsvExporter.buildCsv(sessions)
        val lines = csv.trim().lines()
        assertEquals(3, lines.size)
        assertTrue(lines[0].startsWith("id,activity_id,activity_name,score,max_score"))
        assertTrue(lines[1].contains("visual_acuity"))
        assertTrue(lines[1].contains("\"Left Eye, normal lighting\""))
        assertTrue(lines[2].contains("tap_game"))
    }

    @Test
    fun csvExporterHandlesEmptySessionList() {
        val csv = CsvExporter.buildCsv(emptyList())
        val lines = csv.trim().lines()
        assertEquals(1, lines.size)
        assertTrue(lines[0].startsWith("id,activity_id"))
    }

    @Test
    fun entitiesHoldExpectedFieldsAndDefaults() {
        val profile = UserProfileEntity(name = "Aarav", age = 22, notes = "Uses glasses")
        assertEquals("Aarav", profile.name)
        assertEquals(22, profile.age)
        assertFalse(profile.isGuest)

        val achievement = AchievementEntity(
            id = "flash",
            title = "Flash",
            description = "Speed Challenge under 15s",
            unlocked = true,
            unlockedAtMillis = 1000L
        )
        assertTrue(achievement.unlocked)
        assertEquals("Flash", achievement.title)
    }

    @Test
    fun testSessionAccuracyAndDurationCalculation() {
        val session = TestSessionEntity(
            activityId = "eye_awareness_quiz",
            activityName = "Eye Awareness Quiz",
            score = 8,
            maxScore = 10,
            accuracyPercent = 80,
            durationMillis = 65_000L,
            correctCount = 8,
            incorrectCount = 2
        )
        assertEquals(80, session.accuracyPercent)
        assertEquals(65L, session.durationMillis / 1000L)
        assertEquals("Standard", session.difficulty)
    }
}
