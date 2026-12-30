package com.eyeq.app.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles ORDER BY id ASC LIMIT 1")
    fun observePrimaryProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles ORDER BY id ASC")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfileEntity): Long

    @Update
    suspend fun update(profile: UserProfileEntity)

    @Delete
    suspend fun delete(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles")
    suspend fun deleteAll()
}

@Dao
interface TestSessionDao {
    @Query("SELECT * FROM test_sessions ORDER BY completedAtMillis DESC")
    fun observeAllSessions(): Flow<List<TestSessionEntity>>

    @Query("SELECT * FROM test_sessions WHERE activityId = :activityId ORDER BY completedAtMillis DESC")
    fun observeSessionsByActivity(activityId: String): Flow<List<TestSessionEntity>>

    @Query("SELECT * FROM test_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TestSessionEntity?

    @Query("SELECT * FROM test_sessions ORDER BY completedAtMillis DESC")
    suspend fun getAllOnce(): List<TestSessionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: TestSessionEntity): Long

    @Query("DELETE FROM test_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM test_sessions")
    suspend fun deleteAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(achievements: List<AchievementEntity>)

    @Query("DELETE FROM achievements")
    suspend fun deleteAll()
}
