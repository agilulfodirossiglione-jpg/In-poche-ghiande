package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.CurriculumCatalog
import com.example.habits.AvatarPurchaseResult
import com.example.habits.BoostPurchaseResult
import com.example.habits.ExtraUnitPurchaseResult
import com.example.habits.HabitStore
import com.example.habits.MissionId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HabitStoreTest {

  private lateinit var context: Context
  private var fakeNowMillis: Long = 1_750_000_000_000L // arbitrary UTC day anchor
  private val oneDayMillis: Long = 86_400_000L

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    fakeNowMillis = 1_750_032_000_000L // midday UTC
  }

  private fun newStore(prefsName: String): HabitStore {
    val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
    return HabitStore.createForTest(prefs = prefs, nowProvider = { fakeNowMillis })
  }

  @Test
  fun `consecutive days increment streak and remain idempotent within same day`() {
    val store = newStore("habits_test_consecutive")

    assertEquals(0, store.state.value.currentStreakDays)
    assertFalse(store.state.value.todayCompleted)

    store.recordDailyCheckIn()
    assertEquals(1, store.state.value.currentStreakDays)
    assertTrue(store.state.value.todayCompleted)

    // Same day podcast does not inflate streak past 1
    store.recordPodcastActivity()
    assertEquals(1, store.state.value.currentStreakDays)

    // Next day check-in increments to 2
    fakeNowMillis += oneDayMillis
    store.refreshForToday()
    assertEquals(1, store.state.value.currentStreakDays)
    assertFalse(store.state.value.todayCompleted)

    store.recordLessonCompleted()
    assertEquals(2, store.state.value.currentStreakDays)
    assertEquals(2, store.state.value.bestStreakDays)
    assertTrue(store.state.value.todayCompleted)
  }

  @Test
  fun `ghianda scudo protects one missed day gap automatically`() {
    val store = newStore("habits_test_shield_save")

    store.recordDailyCheckIn()
    assertEquals(1, store.state.value.currentStreakDays)
    assertEquals(1, store.state.value.shieldCount)

    // Skip 1 full day (jump +2 days)
    fakeNowMillis += 2 * oneDayMillis
    store.refreshForToday()
    // Visible streak stays alive because shieldCount > 0
    assertEquals(1, store.state.value.currentStreakDays)

    // Completing activity consumes 1 shield and increments streak to 2
    store.recordDailyCheckIn()
    assertEquals(2, store.state.value.currentStreakDays)
    assertEquals(0, store.state.value.shieldCount)
    assertTrue(store.state.value.shieldUsedNotice)
  }

  @Test
  fun `streak resets when two or more days are missed`() {
    val store = newStore("habits_test_reset")

    store.recordDailyCheckIn()
    fakeNowMillis += oneDayMillis
    store.recordDailyCheckIn()
    assertEquals(2, store.state.value.currentStreakDays)

    // Miss 2 full days (jump +3 days)
    fakeNowMillis += 3 * oneDayMillis
    store.refreshForToday()
    assertEquals(0, store.state.value.currentStreakDays)

    store.recordDailyCheckIn()
    assertEquals(1, store.state.value.currentStreakDays)
    assertEquals(2, store.state.value.bestStreakDays)
  }

  @Test
  fun `missions grant coins and allow buying extra shield at 50 coins`() {
    val store = newStore("habits_test_missions_coins")

    // Complete all 3 missions on day 1 (20 + 20 + 25 = 65 coins)
    store.recordLessonCompleted()
    store.recordPodcastActivity()
    store.recordLabOrQuizActivity()

    assertEquals(3, store.state.value.completedMissionsCount)
    assertEquals(3, store.state.value.claimableMissionsCount)

    assertEquals(20, store.claimMissionReward(MissionId.STUDY_MODULE))
    assertEquals(0, store.claimMissionReward(MissionId.STUDY_MODULE)) // cannot double claim
    assertEquals(20, store.claimMissionReward(MissionId.LISTEN_PODCAST))
    assertEquals(25, store.claimMissionReward(MissionId.EXPLORE_PRACTICE))

    assertEquals(65, store.state.value.acornCoins)
    assertEquals(0, store.state.value.claimableMissionsCount)

    // Buy 1 shield (starts with 1 -> 2, coins 65 -> 15)
    assertTrue(store.buyExtraShield())
    assertEquals(2, store.state.value.shieldCount)
    assertEquals(15, store.state.value.acornCoins)

    // Cannot buy second shield with only 15 coins
    assertFalse(store.buyExtraShield())

    // Next day resets mission progress while keeping coins, shields, and streak
    fakeNowMillis += oneDayMillis
    store.refreshForToday()
    assertEquals(0, store.state.value.completedMissionsCount)
    assertEquals(15, store.state.value.acornCoins)
    assertEquals(2, store.state.value.shieldCount)
    assertEquals(1, store.state.value.currentStreakDays)
  }

  @Test
  fun `extra unit requires both 500 xp and 50 coins`() {
    val store = newStore("habits_test_extra_unit")

    // With 0 coins and < 500 XP
    assertEquals(ExtraUnitPurchaseResult.INSUFFICIENT_XP, store.buyExtraUnit(totalXp = 450))
    // With >= 500 XP but 0 coins
    assertEquals(ExtraUnitPurchaseResult.INSUFFICIENT_COINS, store.buyExtraUnit(totalXp = 500))

    // Earn 65 coins via day 1 missions
    store.recordLessonCompleted()
    store.recordPodcastActivity()
    store.recordLabOrQuizActivity()
    store.claimMissionReward(MissionId.STUDY_MODULE)
    store.claimMissionReward(MissionId.LISTEN_PODCAST)
    store.claimMissionReward(MissionId.EXPLORE_PRACTICE)

    // Still fails if XP < 500
    assertEquals(ExtraUnitPurchaseResult.INSUFFICIENT_XP, store.buyExtraUnit(totalXp = 499))

    // Succeeds with 500 XP and 65 coins (65 -> 15)
    assertEquals(ExtraUnitPurchaseResult.SUCCESS, store.buyExtraUnit(totalXp = 500))
    assertTrue(store.state.value.extraUnitUnlocked)
    assertEquals(15, store.state.value.acornCoins)

    // Duplicate unlock rejected cleanly
    assertEquals(ExtraUnitPurchaseResult.ALREADY_UNLOCKED, store.buyExtraUnit(totalXp = 600))
  }

  @Test
  fun `xp boost doubles rewards for 24h and then expires`() {
    val store = newStore("habits_test_xp_boost")

    assertEquals(100, store.applyXpMultiplier(100))
    assertEquals(BoostPurchaseResult.INSUFFICIENT_COINS, store.buyXpBoost())

    // Earn 40 coins
    store.recordLessonCompleted()
    store.recordPodcastActivity()
    store.claimMissionReward(MissionId.STUDY_MODULE)
    store.claimMissionReward(MissionId.LISTEN_PODCAST)
    assertEquals(40, store.state.value.acornCoins)

    // Activate 2x XP Boost (cost 35 -> 5 left)
    assertEquals(BoostPurchaseResult.SUCCESS, store.buyXpBoost())
    assertTrue(store.state.value.isXpBoostActive)
    assertEquals(5, store.state.value.acornCoins)
    assertEquals(200, store.applyXpMultiplier(100))
    assertEquals(BoostPurchaseResult.ALREADY_ACTIVE, store.buyXpBoost())

    // Advance 25 hours -> boost expired
    fakeNowMillis += oneDayMillis + 3_600_000L
    store.refreshForToday()
    assertFalse(store.state.value.isXpBoostActive)
    assertEquals(100, store.applyXpMultiplier(100))
  }

  @Test
  fun `store avatars deduct coins, track ownership, and unlock in catalog`() {
    val store = newStore("habits_test_avatars")
    val banker = CurriculumCatalog.storeAvatars.first { it.id == 7 }
    val royal = CurriculumCatalog.storeAvatars.first { it.id == 9 }

    assertFalse(CurriculumCatalog.isAvatarUnlocked(banker, 0, store.state.value.ownedStoreAvatarIds))
    assertEquals(AvatarPurchaseResult.INSUFFICIENT_COINS, store.buyStoreAvatar(7))

    // Earn 65 coins
    store.recordLessonCompleted()
    store.recordPodcastActivity()
    store.recordLabOrQuizActivity()
    store.claimMissionReward(MissionId.STUDY_MODULE)
    store.claimMissionReward(MissionId.LISTEN_PODCAST)
    store.claimMissionReward(MissionId.EXPLORE_PRACTICE)

    // Buy banker (40 coins -> 25 coins left)
    assertEquals(AvatarPurchaseResult.SUCCESS, store.buyStoreAvatar(7))
    assertEquals(25, store.state.value.acornCoins)
    assertTrue(7 in store.state.value.ownedStoreAvatarIds)
    assertTrue(CurriculumCatalog.isAvatarUnlocked(banker, 0, store.state.value.ownedStoreAvatarIds))
    assertEquals(AvatarPurchaseResult.ALREADY_OWNED, store.buyStoreAvatar(7))

    // Cannot buy royal (80 coins) with 25 coins
    assertEquals(AvatarPurchaseResult.INSUFFICIENT_COINS, store.buyStoreAvatar(9))
    assertFalse(CurriculumCatalog.isAvatarUnlocked(royal, 1000, store.state.value.ownedStoreAvatarIds))
  }
}
