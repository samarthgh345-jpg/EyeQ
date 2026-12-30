package com.eyeq.app

import com.eyeq.app.core.datastore.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsAndPolishTest {

    @Test
    fun userSettingsDefaultValuesAreSafeAndAccessible() {
        val defaults = UserSettings()
        assertTrue(defaults.soundEnabled)
        assertTrue(defaults.vibrationEnabled)
        assertEquals(1.0f, defaults.textScale, 0.001f)
        assertEquals("classic_eyeq", defaults.themeMode)
        assertFalse(defaults.disclaimerAccepted)
    }

    @Test
    fun userSettingsCopyUpdatesThemeAndScaleIndependently() {
        val updated = UserSettings().copy(
            themeMode = "high_contrast",
            textScale = 1.25f,
            soundEnabled = false
        )
        assertEquals("high_contrast", updated.themeMode)
        assertEquals(1.25f, updated.textScale, 0.001f)
        assertFalse(updated.soundEnabled)
        assertTrue(updated.vibrationEnabled)
    }
}
