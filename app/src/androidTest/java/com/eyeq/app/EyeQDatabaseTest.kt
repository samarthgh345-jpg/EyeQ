package com.eyeq.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.eyeq.app.core.database.AchievementEntity
import com.eyeq.app.core.database.EyeQDatabase
import com.eyeq.app.core.database.TestSessionEntity
import com.eyeq.app.core.database.UserProfileEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EyeQDatabaseTest {

    private lateinit var db: EyeQDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, EyeQDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun profileCrudWorksEndToEnd() = runBlocking {
        val dao = db.userProfileDao()
        assertNull(dao.observePrimaryProfile().first())

        val id = dao.insert(UserProfileEntity(name = "Samarth", age = 21, notes = "Wears glasses"))
        val inserted = dao.observePrimaryProfile().first()
        assertNotNull(inserted)
        assertEquals(id, inserted!!.id)
        assertEquals("Samarth", inserted.name)

        dao.update(inserted.copy(name = "Samarth G", age = 22))
        val updated = dao.observePrimaryProfile().first()
        assertEquals("Samarth G", updated!!.name)
        assertEquals(22, updated.age)

        dao.delete(updated)
        assertNull(dao.observePrimaryProfile().first())
    }

    @Test
    fun sessionInsertFilterDeleteAndClearAllWork() = runBlocking {
        val dao = db.testSessionDao()
        val s1 = dao.insert(
            TestSessionEntity(
                activityId = "visual_acuity",
                activityName = "Visual Acuity Test",
                score = 16,
                maxScore = 20,
                accuracyPercent = 80,
                durationMillis = 35_000L,
                correctCount = 16,
                incorrectCount = 4
            )
        )
        dao.insert(
            TestSessionEntity(
                activityId = "tap_game",
                activityName = "Tap Game",
                score = 22,
                maxScore = 25,
                accuracyPercent = 88,
                durationMillis = 30_000L,
                correctCount = 22,
                incorrectCount = 3
            )
        )

        assertEquals(2, dao.getAllOnce().size)
        assertEquals(1, dao.observeSessionsByActivity("visual_acuity").first().size)
        assertNotNull(dao.getById(s1))

        dao.deleteById(s1)
        assertNull(dao.getById(s1))
        assertEquals(1, dao.getAllOnce().size)

        dao.deleteAll()
        assertTrue(dao.getAllOnce().isEmpty())
    }

    @Test
    fun achievementUpsertAndClearWork() = runBlocking {
        val dao = db.achievementDao()
        dao.upsert(
            AchievementEntity(
                id = "flash",
                title = "Flash",
                description = "Speed Challenge under 15s",
                unlocked = true,
                unlockedAtMillis = 12345L
            )
        )
        val list = dao.observeAll().first()
        assertEquals(1, list.size)
        assertEquals("flash", list.first().id)
        assertTrue(list.first().unlocked)

        dao.deleteAll()
        assertTrue(dao.observeAll().first().isEmpty())
    }
}
