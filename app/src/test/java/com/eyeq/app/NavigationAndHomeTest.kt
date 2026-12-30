package com.eyeq.app

import com.eyeq.app.core.navigation.EyeQRoutes
import com.eyeq.app.domain.model.ActivityCategory
import com.eyeq.app.domain.model.ActivityType
import com.eyeq.app.features.home.HomeUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationAndHomeTest {

    @Test
    fun allRoutesAreUnique() {
        val routes = EyeQRoutes.allRoutes
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun homePrimaryButtonsMatchOriginalReportOrder() {
        val expectedRoutes = listOf(
            EyeQRoutes.VISUAL_ACUITY,
            EyeQRoutes.VISION_DIRECTIONAL,
            EyeQRoutes.COLOUR_BLINDNESS,
            EyeQRoutes.ODD_COLOUR_OUT,
            EyeQRoutes.EYE_AWARENESS_QUIZ,
            EyeQRoutes.FUN_IQ_GAMES
        )
        assertEquals(expectedRoutes, HomeUiState.defaultPrimaryButtons.map { it.route })
    }

    @Test
    fun funIqGamesButtonsMatchOriginalReportOrder() {
        val expectedRoutes = listOf(
            EyeQRoutes.TAP_GAME,
            EyeQRoutes.NUMBER_HUNT,
            EyeQRoutes.NUMBER_SEQUENCE,
            EyeQRoutes.MEMORY_MATCH,
            EyeQRoutes.MIND_MIRROR
        )
        assertEquals(expectedRoutes, HomeUiState.defaultFunIqGameButtons.map { it.route })
    }

    @Test
    fun allActivityTypesAreCategorizedCorrectly() {
        assertEquals(10, ActivityType.entries.size)
        assertEquals(5, ActivityType.entries.count { it.category == ActivityCategory.PRIMARY_TEST })
        assertEquals(5, ActivityType.entries.count { it.category == ActivityCategory.FUN_IQ_GAME })
    }

    @Test
    fun activityTypeLookupWorks() {
        assertEquals(ActivityType.VISUAL_ACUITY, ActivityType.fromId("visual_acuity"))
        assertEquals(ActivityType.MIND_MIRROR, ActivityType.fromId("mind_mirror"))
        assertNotNull(ActivityType.fromId("memory_match"))
        assertNull(ActivityType.fromId("nonexistent_activity"))
    }

    @Test
    fun everyMenuButtonPointsToRegisteredRoute() {
        val allMenuRoutes = (HomeUiState.defaultPrimaryButtons + HomeUiState.defaultFunIqGameButtons)
            .map { it.route }
        assertTrue(allMenuRoutes.all { it in EyeQRoutes.allRoutes })
    }
}
