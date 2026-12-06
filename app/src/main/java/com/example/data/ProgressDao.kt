package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

  @Query("SELECT * FROM lesson_progress ORDER BY lessonId ASC")
  fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

  @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
  fun observeLessonProgress(lessonId: Int): Flow<LessonProgressEntity?>

  @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
  suspend fun getLessonProgressOnce(lessonId: Int): LessonProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertLessonProgress(entity: LessonProgressEntity)

  @Query("SELECT * FROM user_stats WHERE id = 1")
  fun observeUserStats(): Flow<UserStatsEntity?>

  @Query("SELECT * FROM user_stats WHERE id = 1")
  suspend fun getUserStatsOnce(): UserStatsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUserStats(stats: UserStatsEntity)

  @Query("DELETE FROM lesson_progress")
  suspend fun clearLessonProgress()

  @Query("DELETE FROM user_stats")
  suspend fun clearUserStats()
}
