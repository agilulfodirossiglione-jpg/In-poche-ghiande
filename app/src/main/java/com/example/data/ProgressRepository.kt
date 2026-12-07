package com.example.data

import com.example.domain.CurriculumCatalog
import com.example.domain.TrailLessonNode
import com.example.domain.TrailNodeStatus
import com.example.habits.HabitStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ProgressRepository(
  private val dao: ProgressDao,
  private val habitStore: HabitStore? = null,
) {

  private val extraUnitUnlockedFlow: Flow<Boolean> =
    habitStore?.state?.map { it.extraUnitUnlocked }?.distinctUntilChanged() ?: flowOf(false)

  val userStats: Flow<UserStatsEntity> =
    dao.observeUserStats().map { it ?: UserStatsEntity() }

  val trailNodes: Flow<List<TrailLessonNode>> =
    combine(dao.observeAllLessonProgress(), extraUnitUnlockedFlow) { rows, extraUnitUnlocked ->
      val byId = rows.associateBy { it.lessonId }
      var previousCompleted = true
      CurriculumCatalog.lessons.map { module ->
        val saved = byId[module.id]
        val isCompleted = saved?.isCompleted == true
        val isBlockedByEmporio = module.unitNumber == 5 && !extraUnitUnlocked
        val status =
          when {
            isBlockedByEmporio -> TrailNodeStatus.LOCKED
            isCompleted -> TrailNodeStatus.COMPLETED
            previousCompleted -> TrailNodeStatus.ACTIVE
            else -> TrailNodeStatus.LOCKED
          }
        previousCompleted = isCompleted && !isBlockedByEmporio
        TrailLessonNode(
          module = module,
          status = status,
          miniGameExplored = saved?.miniGameExplored == true,
          earnedXp = saved?.earnedXp ?: 0,
        )
      }
    }

  fun observeLessonStatus(lessonId: Int): Flow<TrailLessonNode?> =
    trailNodes.map { nodes -> nodes.firstOrNull { it.module.id == lessonId } }

  val allProgressRows: Flow<List<LessonProgressEntity>> = dao.observeAllLessonProgress()

  private fun isLessonBlockedByEmporio(lessonId: Int): Boolean {
    val module = CurriculumCatalog.lessons.firstOrNull { it.id == lessonId } ?: return false
    if (module.unitNumber != 5) return false
    return !(habitStore?.state?.value?.extraUnitUnlocked ?: false)
  }

  suspend fun markMiniGameExplored(lessonId: Int): Int {
    if (isLessonBlockedByEmporio(lessonId)) return 0
    val existing = dao.getLessonProgressOnce(lessonId) ?: LessonProgressEntity(lessonId = lessonId)
    if (existing.miniGameExplored) return 0

    val bonusXp = habitStore?.applyXpMultiplier(25) ?: 25
    dao.upsertLessonProgress(
      existing.copy(miniGameExplored = true, earnedXp = existing.earnedXp + bonusXp)
    )
    addXpToUserStats(bonusXp)
    habitStore?.recordLabOrQuizActivity()
    return bonusXp
  }

  suspend fun markLessonCompleted(lessonId: Int): Int {
    if (isLessonBlockedByEmporio(lessonId)) return 0
    val existing = dao.getLessonProgressOnce(lessonId) ?: LessonProgressEntity(lessonId = lessonId)
    if (existing.isCompleted) return 0

    val baseReward = CurriculumCatalog.lessons.firstOrNull { it.id == lessonId }?.xpReward ?: 100
    val rewardXp = habitStore?.applyXpMultiplier(baseReward) ?: baseReward
    dao.upsertLessonProgress(
      existing.copy(
        isCompleted = true,
        earnedXp = existing.earnedXp + rewardXp,
        completedAtMillis = System.currentTimeMillis(),
      )
    )
    addXpToUserStats(rewardXp)
    habitStore?.recordLessonCompleted()
    return rewardXp
  }

  suspend fun recordQuizCompletion(score: Int): Int {
    val current = dao.getUserStatsOnce() ?: UserStatsEntity()
    val isFirstCompletion = current.quizCompletedCount == 0
    val isNewBest = score > current.bestQuizScore
    val baseXp =
      when {
        isFirstCompletion -> score * 50 + if (score >= 4) 100 else 0
        isNewBest -> (score - current.bestQuizScore) * 50 + if (score >= 4 && current.bestQuizScore < 4) 100 else 0
        else -> 20 // practice bonus
      }
    val xpEarned = habitStore?.applyXpMultiplier(baseXp) ?: baseXp

    val newXp = current.totalXp + xpEarned
    val prevHighest = CurriculumCatalog.highestUnlockedAvatar(current.totalXp).id
    val nextHighest = CurriculumCatalog.highestUnlockedAvatar(newXp).id
    val currentIsStoreAvatar = CurriculumCatalog.avatarById(current.selectedAvatarId).isStoreExclusive
    val updatedAvatar =
      if (!currentIsStoreAvatar && nextHighest > prevHighest) nextHighest
      else current.selectedAvatarId

    dao.upsertUserStats(
      current.copy(
        totalXp = newXp,
        bestQuizScore = maxOf(current.bestQuizScore, score),
        quizCompletedCount = current.quizCompletedCount + 1,
        selectedAvatarId = updatedAvatar,
      )
    )
    habitStore?.recordLabOrQuizActivity()
    return xpEarned
  }

  suspend fun selectAvatar(avatarId: Int) {
    val current = dao.getUserStatsOnce() ?: UserStatsEntity()
    val target = CurriculumCatalog.avatarById(avatarId)
    val ownedStoreIds = habitStore?.state?.value?.ownedStoreAvatarIds ?: emptySet()
    if (CurriculumCatalog.isAvatarUnlocked(target, current.totalXp, ownedStoreIds)) {
      dao.upsertUserStats(current.copy(selectedAvatarId = target.id))
    }
  }

  suspend fun resetAllProgress() {
    dao.clearLessonProgress()
    dao.clearUserStats()
  }

  private suspend fun addXpToUserStats(delta: Int) {
    val current = dao.getUserStatsOnce() ?: UserStatsEntity()
    val newXp = current.totalXp + delta
    val prevHighest = CurriculumCatalog.highestUnlockedAvatar(current.totalXp).id
    val nextHighest = CurriculumCatalog.highestUnlockedAvatar(newXp).id
    val currentIsStoreAvatar = CurriculumCatalog.avatarById(current.selectedAvatarId).isStoreExclusive
    val updatedAvatar =
      if (!currentIsStoreAvatar && nextHighest > prevHighest) nextHighest
      else current.selectedAvatarId
    dao.upsertUserStats(current.copy(totalXp = newXp, selectedAvatarId = updatedAvatar))
  }
}
