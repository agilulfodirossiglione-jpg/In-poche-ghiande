package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
  @PrimaryKey val lessonId: Int,
  val isCompleted: Boolean = false,
  val miniGameExplored: Boolean = false,
  val earnedXp: Int = 0,
  val completedAtMillis: Long = 0L,
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
  @PrimaryKey val id: Int = 1,
  val totalXp: Int = 0,
  val bestQuizScore: Int = 0,
  val quizCompletedCount: Int = 0,
  val selectedAvatarId: Int = 1,
)
