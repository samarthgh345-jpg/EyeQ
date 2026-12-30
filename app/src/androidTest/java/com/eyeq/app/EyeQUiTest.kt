package com.eyeq.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EyeQUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenDisplaysAllPrimaryButtonsAndNavigatesToFunIqGames() {
        composeRule.onNodeWithText("EYEQ APP").assertIsDisplayed()
        composeRule.onNodeWithText("VISUAL ACUITY TEST").assertIsDisplayed()
        composeRule.onNodeWithText("VISION DIRECTIONAL TEST").assertIsDisplayed()
        composeRule.onNodeWithText("COLOUR BLINDNESS TEST").assertIsDisplayed()
        composeRule.onNodeWithText("ODD COLOUR OUT").assertIsDisplayed()
        composeRule.onNodeWithText("EYE AWARENESS QUIZ").assertIsDisplayed()
        composeRule.onNodeWithText("FUN IQ GAMES").performScrollTo().performClick()

        composeRule.onNodeWithText("TAP GAME").assertIsDisplayed()
        composeRule.onNodeWithText("NUMBER HUNT GAME").assertIsDisplayed()
        composeRule.onNodeWithText("NUMBER SEQUENCE GAME").assertIsDisplayed()
        composeRule.onNodeWithText("MEMORY MATCH GAME").assertIsDisplayed()
        composeRule.onNodeWithText("MIND MIRROR GAME").assertIsDisplayed()
    }

    @Test
    fun visualAcuityInstructionsAndTestScreenOpen() {
        composeRule.onNodeWithText("VISUAL ACUITY TEST").performClick()
        composeRule.onNodeWithText("What is a Visual Acuity Test?").assertIsDisplayed()
        composeRule.onNodeWithText("TEST LEFT EYE").performScrollTo().performClick()
        composeRule.onNodeWithText("STOP").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun profileHistoryAndSettingsScreensOpenFromToolbar() {
        composeRule.onNodeWithContentDescription("Profile").performClick()
        composeRule.onNodeWithText("EYEQ PROFILE").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithContentDescription("History").performClick()
        composeRule.onNodeWithText("HISTORY").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithText("CLEAR ALL USER DATA").performScrollTo().assertIsDisplayed()
    }
}
