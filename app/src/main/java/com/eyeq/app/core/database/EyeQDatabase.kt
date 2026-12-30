package com.eyeq.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        TestSessionEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EyeQDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun testSessionDao(): TestSessionDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        const val DATABASE_NAME = "eyeq_database.db"
    }
}
