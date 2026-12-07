package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LessonProgressEntity
import com.example.data.ProgressDao
import com.example.data.ProgressRepository
import com.example.data.UserStatsEntity
import com.example.domain.TrailNodeStatus
import com.example.habits.ExtraUnitPurchaseResult
import com.example.habits.HabitStore
import com.example.habits.MissionId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("In Poche Ghiande", appName)
  }

  @Test
  fun `unit 5 remains locked after module 10 until purchased in emporio`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("unit5_lock_test", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
    val store = HabitStore.createForTest(prefs = prefs, nowProvider = { 1_750_032_000_000L })
    val dao = FakeProgressDao()
    val repo = ProgressRepository(dao = dao, habitStore = store)

    for (id in 1..10) {
      repo.markLessonCompleted(id)
    }

    val nodesBeforePurchase = repo.trailNodes.first()
    assertEquals(TrailNodeStatus.COMPLETED, nodesBeforePurchase.first { it.module.id == 10 }.status)
    for (id in 11..14) {
      assertEquals(TrailNodeStatus.LOCKED, nodesBeforePurchase.first { it.module.id == id }.status)
    }

    // Direct writes to Unit 5 must be rejected while locked
    assertEquals(0, repo.markMiniGameExplored(11))
    assertEquals(0, repo.markLessonCompleted(11))

    // Earn 65 coins & buy Unit 5 with >= 500 XP
    store.recordLessonCompleted()
    store.recordPodcastActivity()
    store.recordLabOrQuizActivity()
    store.claimMissionReward(MissionId.STUDY_MODULE)
    store.claimMissionReward(MissionId.LISTEN_PODCAST)
    store.claimMissionReward(MissionId.EXPLORE_PRACTICE)
    val totalXp = repo.userStats.first().totalXp
    assertEquals(ExtraUnitPurchaseResult.SUCCESS, store.buyExtraUnit(totalXp))

    val nodesAfterPurchase = repo.trailNodes.first()
    assertEquals(TrailNodeStatus.ACTIVE, nodesAfterPurchase.first { it.module.id == 11 }.status)
    assertEquals(TrailNodeStatus.LOCKED, nodesAfterPurchase.first { it.module.id == 12 }.status)

    // Completing Module 11 now works and unlocks Module 12
    assertEquals(120, repo.markLessonCompleted(11))
    val nodesAfter11 = repo.trailNodes.first()
    assertEquals(TrailNodeStatus.COMPLETED, nodesAfter11.first { it.module.id == 11 }.status)
    assertEquals(TrailNodeStatus.ACTIVE, nodesAfter11.first { it.module.id == 12 }.status)
  }

  private class FakeProgressDao : ProgressDao {
    private val progressFlow = MutableStateFlow<List<LessonProgressEntity>>(emptyList())
    private val statsFlow = MutableStateFlow<UserStatsEntity?>(null)

    override fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>> = progressFlow

    override fun observeLessonProgress(lessonId: Int): Flow<LessonProgressEntity?> =
      progressFlow.map { list -> list.firstOrNull { it.lessonId == lessonId } }

    override suspend fun getLessonProgressOnce(lessonId: Int): LessonProgressEntity? =
      progressFlow.value.firstOrNull { it.lessonId == lessonId }

    override suspend fun upsertLessonProgress(entity: LessonProgressEntity) {
      val updated = progressFlow.value.filterNot { it.lessonId == entity.lessonId } + entity
      progressFlow.value = updated.sortedBy { it.lessonId }
    }

    override fun observeUserStats(): Flow<UserStatsEntity?> = statsFlow

    override suspend fun getUserStatsOnce(): UserStatsEntity? = statsFlow.value

    override suspend fun upsertUserStats(stats: UserStatsEntity) {
      statsFlow.value = stats
    }

    override suspend fun clearLessonProgress() {
      progressFlow.value = emptyList()
    }

    override suspend fun clearUserStats() {
      statsFlow.value = null
    }
  }
}
