package com.eyeq.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val age: Int? = null,
    val notes: String = "",
    val isGuest: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_sessions")
data class TestSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val activityId: String,
    val activityName: String,
    val score: Int,
    val maxScore: Int,
    val accuracyPercent: Int,
    val durationMillis: Long,
    val correctCount: Int,
    val incorrectCount: Int,
    val difficulty: String = "Standard",
    val details: String = "",
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val unlockedAtMillis: Long? = null
)
