package com.eyeq.app.data.repository

import com.eyeq.app.core.database.AchievementDao
import com.eyeq.app.core.database.AchievementEntity
import com.eyeq.app.core.database.TestSessionDao
import com.eyeq.app.core.database.TestSessionEntity
import com.eyeq.app.core.database.UserProfileDao
import com.eyeq.app.core.database.UserProfileEntity
import com.eyeq.app.core.datastore.UserSettings
import com.eyeq.app.core.datastore.UserSettingsDataStore
import com.eyeq.app.domain.model.ActivityType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EyeQRepository @Inject constructor(
    private val profileDao: UserProfileDao,
    private val sessionDao: TestSessionDao,
    private val achievementDao: AchievementDao,
    private val settingsDataStore: UserSettingsDataStore
) {
    // Profiles
    val primaryProfile: Flow<UserProfileEntity?> = profileDao.observePrimaryProfile()
    val allProfiles: Flow<List<UserProfileEntity>> = profileDao.observeAllProfiles()

    suspend fun saveProfile(name: String, age: Int?, notes: String, isGuest: Boolean = false): Long {
        val trimmed = name.trim().ifEmpty { "Guest User" }
        val now = System.currentTimeMillis()
        return profileDao.insert(
            UserProfileEntity(
                name = trimmed,
                age = age?.takeIf { it in 1..120 },
                notes = notes.trim(),
                isGuest = isGuest,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun updateProfile(profile: UserProfileEntity, name: String, age: Int?, notes: String) {
        val trimmed = name.trim().ifEmpty { profile.name }
        profileDao.update(
            profile.copy(
                name = trimmed,
                age = age?.takeIf { it in 1..120 },
                notes = notes.trim(),
                isGuest = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProfile(profile: UserProfileEntity) {
        profileDao.delete(profile)
    }

    // Sessions / History
    val allSessions: Flow<List<TestSessionEntity>> = sessionDao.observeAllSessions()

    fun sessionsByActivity(activityId: String): Flow<List<TestSessionEntity>> =
        sessionDao.observeSessionsByActivity(activityId)

    suspend fun getAllSessionsOnce(): List<TestSessionEntity> = sessionDao.getAllOnce()

    suspend fun getSessionById(id: Long): TestSessionEntity? = sessionDao.getById(id)

    suspend fun recordCompletedSession(
        activity: ActivityType,
        score: Int,
        maxScore: Int,
        durationMillis: Long = 0L,
        correctCount: Int = score,
        incorrectCount: Int = (maxScore - score).coerceAtLeast(0),
        difficulty: String = "Standard",
        details: String = ""
    ): Long {
        val safeMax = maxScore.coerceAtLeast(0)
        val safeScore = score.coerceAtLeast(0)
        val accuracy = if (safeMax > 0) {
            ((correctCount.coerceAtLeast(0) * 100) / safeMax).coerceIn(0, 100)
        } else {
            val total = correctCount + incorrectCount
            if (total > 0) ((correctCount * 100) / total).coerceIn(0, 100) else 0
        }
        return sessionDao.insert(
            TestSessionEntity(
                activityId = activity.id,
                activityName = activity.displayName,
                score = safeScore,
                maxScore = safeMax,
                accuracyPercent = accuracy,
                durationMillis = durationMillis.coerceAtLeast(0L),
                correctCount = correctCount.coerceAtLeast(0),
                incorrectCount = incorrectCount.coerceAtLeast(0),
                difficulty = difficulty,
                details = details,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteById(id)
    }

    // Achievements / Milestones
    val achievements: Flow<List<AchievementEntity>> = achievementDao.observeAll()

    suspend fun saveUnlockedAchievement(id: String, title: String, description: String) {
        achievementDao.upsert(
            AchievementEntity(
                id = id,
                title = title,
                description = description,
                unlocked = true,
                unlockedAtMillis = System.currentTimeMillis()
            )
        )
    }

    // Settings
    val settings: Flow<UserSettings> = settingsDataStore.settings

    suspend fun setSoundEnabled(enabled: Boolean) = settingsDataStore.setSoundEnabled(enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = settingsDataStore.setVibrationEnabled(enabled)
    suspend fun setTextScale(scale: Float) = settingsDataStore.setTextScale(scale)
    suspend fun setThemeMode(mode: String) = settingsDataStore.setThemeMode(mode)

    suspend fun clearAllUserData() {
        sessionDao.deleteAll()
        achievementDao.deleteAll()
        profileDao.deleteAll()
        settingsDataStore.clearAll()
    }
}
