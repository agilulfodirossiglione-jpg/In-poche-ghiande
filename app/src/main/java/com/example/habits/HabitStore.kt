package com.example.habits

import android.content.Context
import android.content.SharedPreferences
import com.example.domain.CurriculumCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.TimeZone

enum class MissionId(
  val key: String,
  val title: String,
  val subtitle: String,
  val target: Int,
  val rewardCoins: Int,
) {
  STUDY_MODULE(
    key = "study_module",
    title = "Completa una tappa o check-in",
    subtitle = "Completa un modulo del sentiero oppure registra il tuo check-in quotidiano",
    target = 1,
    rewardCoins = 20,
  ),
  LISTEN_PODCAST(
    key = "listen_podcast",
    title = "Ascolta un episodio podcast",
    subtitle = "Avvia l'ascolto di un episodio audio in qualsiasi modulo",
    target = 1,
    rewardCoins = 20,
  ),
  EXPLORE_PRACTICE(
    key = "explore_practice",
    title = "Allenati con un laboratorio o Sfida",
    subtitle = "Sperimenta un laboratorio interattivo o completa la Sfida Finale",
    target = 1,
    rewardCoins = 25,
  ),
}

data class DailyMissionState(
  val id: MissionId,
  val progress: Int,
  val isClaimed: Boolean,
) {
  val isCompleted: Boolean
    get() = progress >= id.target
}

data class DayActivitySlot(
  val epochDay: Long,
  val shortLabel: String,
  val isToday: Boolean,
  val isActive: Boolean,
)

enum class ExtraUnitPurchaseResult {
  SUCCESS,
  INSUFFICIENT_XP,
  INSUFFICIENT_COINS,
  ALREADY_UNLOCKED,
}

enum class BoostPurchaseResult {
  SUCCESS,
  INSUFFICIENT_COINS,
  ALREADY_ACTIVE,
}

enum class AvatarPurchaseResult {
  SUCCESS,
  INSUFFICIENT_COINS,
  ALREADY_OWNED,
  UNKNOWN_AVATAR,
}

data class HabitState(
  val currentStreakDays: Int = 0,
  val bestStreakDays: Int = 0,
  val shieldCount: Int = 1,
  val maxShields: Int = 3,
  val shieldCostCoins: Int = 50,
  val acornCoins: Int = 0,
  val todayCompleted: Boolean = false,
  val shieldUsedNotice: Boolean = false,
  val last7Days: List<DayActivitySlot> = emptyList(),
  val missions: List<DailyMissionState> = emptyList(),
  val reminderEnabled: Boolean = false,
  val reminderHour: Int = 19,
  val reminderMinute: Int = 0,
  val extraUnitUnlocked: Boolean = false,
  val extraUnitCostCoins: Int = 50,
  val extraUnitRequiredXp: Int = 500,
  val ownedStoreAvatarIds: Set<Int> = emptySet(),
  val xpBoostExpiresAtMillis: Long = 0L,
  val xpBoostCostCoins: Int = 35,
  val isXpBoostActive: Boolean = false,
  val xpBoostRemainingMillis: Long = 0L,
) {
  val completedMissionsCount: Int
    get() = missions.count { it.isCompleted }

  val claimableMissionsCount: Int
    get() = missions.count { it.isCompleted && !it.isClaimed }
}

internal object HabitCalendar {
  fun epochDayForMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
    val local = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
      }
    return utc.timeInMillis / 86_400_000L
  }

  fun shortWeekdayLabelForEpochDay(epochDay: Long): String {
    val utc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = epochDay * 86_400_000L
      }
    return when (utc.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "L"
      Calendar.TUESDAY -> "M"
      Calendar.WEDNESDAY -> "M"
      Calendar.THURSDAY -> "G"
      Calendar.FRIDAY -> "V"
      Calendar.SATURDAY -> "S"
      else -> "D"
    }
  }
}

internal data class StreakTransitionResult(
  val newStreak: Int,
  val newBestStreak: Int,
  val newShieldCount: Int,
  val shieldConsumed: Boolean,
)

internal fun computeStreakOnActivity(
  storedStreak: Int,
  bestStreak: Int,
  lastActiveEpochDay: Long,
  todayEpochDay: Long,
  shieldCount: Int,
): StreakTransitionResult {
  if (lastActiveEpochDay == todayEpochDay) {
    val safeStreak = storedStreak.coerceAtLeast(1)
    return StreakTransitionResult(
      newStreak = safeStreak,
      newBestStreak = maxOf(bestStreak, safeStreak),
      newShieldCount = shieldCount,
      shieldConsumed = false,
    )
  }

  val gapDays = if (lastActiveEpochDay < 0L) Long.MAX_VALUE else todayEpochDay - lastActiveEpochDay
  return when {
    gapDays == 1L -> {
      val next = storedStreak + 1
      StreakTransitionResult(
        newStreak = next,
        newBestStreak = maxOf(bestStreak, next),
        newShieldCount = shieldCount,
        shieldConsumed = false,
      )
    }
    gapDays == 2L && storedStreak > 0 && shieldCount > 0 -> {
      val next = storedStreak + 1
      StreakTransitionResult(
        newStreak = next,
        newBestStreak = maxOf(bestStreak, next),
        newShieldCount = shieldCount - 1,
        shieldConsumed = true,
      )
    }
    else -> {
      StreakTransitionResult(
        newStreak = 1,
        newBestStreak = maxOf(bestStreak, 1),
        newShieldCount = shieldCount,
        shieldConsumed = false,
      )
    }
  }
}

internal fun computeVisibleStreak(
  storedStreak: Int,
  lastActiveEpochDay: Long,
  todayEpochDay: Long,
  shieldCount: Int,
): Int {
  if (storedStreak <= 0 || lastActiveEpochDay < 0L) return 0
  val gap = todayEpochDay - lastActiveEpochDay
  return when {
    gap <= 1L -> storedStreak
    gap == 2L && shieldCount > 0 -> storedStreak
    else -> 0
  }
}

class HabitStore private constructor(
  private val prefs: SharedPreferences,
  private val nowProvider: () -> Long = { System.currentTimeMillis() },
) {
  private val lock = Any()
  private val _state = MutableStateFlow(buildStateLocked())
  val state: StateFlow<HabitState> = _state.asStateFlow()

  fun refreshForToday() {
    synchronized(lock) {
      ensureMissionDayFreshLocked(HabitCalendar.epochDayForMillis(nowProvider()))
      _state.value = buildStateLocked()
    }
  }

  fun recordDailyCheckIn() {
    recordMissionProgress(MissionId.STUDY_MODULE)
  }

  fun recordLessonCompleted() {
    recordMissionProgress(MissionId.STUDY_MODULE)
  }

  fun recordPodcastActivity() {
    recordMissionProgress(MissionId.LISTEN_PODCAST)
  }

  fun recordLabOrQuizActivity() {
    recordMissionProgress(MissionId.EXPLORE_PRACTICE)
  }

  fun claimMissionReward(missionId: MissionId): Int {
    synchronized(lock) {
      val today = HabitCalendar.epochDayForMillis(nowProvider())
      ensureMissionDayFreshLocked(today)
      val progress = prefs.getInt(keyMissionProgress(missionId), 0)
      val claimed = prefs.getBoolean(keyMissionClaimed(missionId), false)
      if (progress < missionId.target || claimed) return 0

      val currentCoins = prefs.getInt(KEY_COINS, 0)
      prefs.edit()
        .putBoolean(keyMissionClaimed(missionId), true)
        .putInt(KEY_COINS, currentCoins + missionId.rewardCoins)
        .apply()
      _state.value = buildStateLocked()
      return missionId.rewardCoins
    }
  }

  fun buyExtraShield(): Boolean {
    synchronized(lock) {
      val shields = prefs.getInt(KEY_SHIELDS, 1)
      val coins = prefs.getInt(KEY_COINS, 0)
      if (shields >= MAX_SHIELDS || coins < SHIELD_COST_COINS) return false
      prefs.edit()
        .putInt(KEY_SHIELDS, shields + 1)
        .putInt(KEY_COINS, coins - SHIELD_COST_COINS)
        .apply()
      _state.value = buildStateLocked()
      return true
    }
  }

  fun buyExtraUnit(totalXp: Int): ExtraUnitPurchaseResult {
    synchronized(lock) {
      if (prefs.getBoolean(KEY_EXTRA_UNIT_UNLOCKED, false)) {
        return ExtraUnitPurchaseResult.ALREADY_UNLOCKED
      }
      if (totalXp < EXTRA_UNIT_REQUIRED_XP) {
        return ExtraUnitPurchaseResult.INSUFFICIENT_XP
      }
      val coins = prefs.getInt(KEY_COINS, 0)
      if (coins < EXTRA_UNIT_COST_COINS) {
        return ExtraUnitPurchaseResult.INSUFFICIENT_COINS
      }
      prefs.edit()
        .putBoolean(KEY_EXTRA_UNIT_UNLOCKED, true)
        .putInt(KEY_COINS, coins - EXTRA_UNIT_COST_COINS)
        .apply()
      _state.value = buildStateLocked()
      return ExtraUnitPurchaseResult.SUCCESS
    }
  }

  fun buyXpBoost(): BoostPurchaseResult {
    synchronized(lock) {
      val now = nowProvider()
      val expiresAt = prefs.getLong(KEY_XP_BOOST_EXPIRES_AT, 0L)
      if (expiresAt > now) {
        return BoostPurchaseResult.ALREADY_ACTIVE
      }
      val coins = prefs.getInt(KEY_COINS, 0)
      if (coins < XP_BOOST_COST_COINS) {
        return BoostPurchaseResult.INSUFFICIENT_COINS
      }
      prefs.edit()
        .putInt(KEY_COINS, coins - XP_BOOST_COST_COINS)
        .putLong(KEY_XP_BOOST_EXPIRES_AT, now + XP_BOOST_DURATION_MILLIS)
        .apply()
      _state.value = buildStateLocked()
      return BoostPurchaseResult.SUCCESS
    }
  }

  fun buyStoreAvatar(avatarId: Int): AvatarPurchaseResult {
    synchronized(lock) {
      val avatar =
        CurriculumCatalog.storeAvatars.firstOrNull { it.id == avatarId }
          ?: return AvatarPurchaseResult.UNKNOWN_AVATAR
      val owned = readOwnedAvatarsLocked().toMutableSet()
      if (avatarId in owned) {
        return AvatarPurchaseResult.ALREADY_OWNED
      }
      val coins = prefs.getInt(KEY_COINS, 0)
      if (coins < avatar.priceCoins) {
        return AvatarPurchaseResult.INSUFFICIENT_COINS
      }
      owned.add(avatarId)
      prefs.edit()
        .putInt(KEY_COINS, coins - avatar.priceCoins)
        .putString(KEY_OWNED_AVATARS, owned.sorted().joinToString(","))
        .apply()
      _state.value = buildStateLocked()
      return AvatarPurchaseResult.SUCCESS
    }
  }

  fun isXpBoostActiveNow(): Boolean {
    synchronized(lock) {
      val active = prefs.getLong(KEY_XP_BOOST_EXPIRES_AT, 0L) > nowProvider()
      if (_state.value.isXpBoostActive != active) {
        _state.value = buildStateLocked()
      }
      return active
    }
  }

  fun applyXpMultiplier(baseXp: Int): Int {
    if (baseXp <= 0) return baseXp
    return if (isXpBoostActiveNow()) baseXp * 2 else baseXp
  }

  fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
    synchronized(lock) {
      prefs.edit()
        .putBoolean(KEY_REMINDER_ENABLED, enabled)
        .putInt(KEY_REMINDER_HOUR, hour.coerceIn(0, 23))
        .putInt(KEY_REMINDER_MINUTE, minute.coerceIn(0, 59))
        .apply()
      _state.value = buildStateLocked()
    }
  }

  private fun recordMissionProgress(missionId: MissionId) {
    synchronized(lock) {
      val today = HabitCalendar.epochDayForMillis(nowProvider())
      ensureMissionDayFreshLocked(today)

      val storedStreak = prefs.getInt(KEY_STREAK, 0)
      val bestStreak = prefs.getInt(KEY_BEST_STREAK, 0)
      val lastActive = prefs.getLong(KEY_LAST_ACTIVE_DAY, -1L)
      val shields = prefs.getInt(KEY_SHIELDS, 1)
      val transition =
        computeStreakOnActivity(
          storedStreak = storedStreak,
          bestStreak = bestStreak,
          lastActiveEpochDay = lastActive,
          todayEpochDay = today,
          shieldCount = shields,
        )

      val currentProgress = prefs.getInt(keyMissionProgress(missionId), 0)
      val updatedProgress = (currentProgress + 1).coerceAtMost(missionId.target)

      val activeDays = readActiveDaysLocked().toMutableSet()
      activeDays.add(today)
      val prunedDays = activeDays.filter { it >= today - 30L }.toSet()

      val editor =
        prefs.edit()
          .putInt(KEY_STREAK, transition.newStreak)
          .putInt(KEY_BEST_STREAK, transition.newBestStreak)
          .putLong(KEY_LAST_ACTIVE_DAY, today)
          .putInt(KEY_SHIELDS, transition.newShieldCount)
          .putInt(keyMissionProgress(missionId), updatedProgress)
          .putString(KEY_ACTIVE_DAYS, prunedDays.joinToString(","))

      if (transition.shieldConsumed) {
        editor.putLong(KEY_SHIELD_USED_DAY, today)
      }
      editor.apply()

      _state.value = buildStateLocked()
    }
  }

  private fun ensureMissionDayFreshLocked(todayEpochDay: Long) {
    val missionDay = prefs.getLong(KEY_MISSION_DAY, -1L)
    if (missionDay != todayEpochDay) {
      val editor = prefs.edit().putLong(KEY_MISSION_DAY, todayEpochDay)
      MissionId.entries.forEach { mission ->
        editor.putInt(keyMissionProgress(mission), 0)
        editor.putBoolean(keyMissionClaimed(mission), false)
      }
      editor.apply()
    }
  }

  private fun readActiveDaysLocked(): Set<Long> {
    val raw = prefs.getString(KEY_ACTIVE_DAYS, "") ?: ""
    if (raw.isBlank()) return emptySet()
    return raw.split(",").mapNotNull { it.trim().toLongOrNull() }.toSet()
  }

  private fun readOwnedAvatarsLocked(): Set<Int> {
    val raw = prefs.getString(KEY_OWNED_AVATARS, "") ?: ""
    if (raw.isBlank()) return emptySet()
    return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
  }

  private fun buildStateLocked(): HabitState {
    val now = nowProvider()
    val today = HabitCalendar.epochDayForMillis(now)
    val storedStreak = prefs.getInt(KEY_STREAK, 0)
    val bestStreak = prefs.getInt(KEY_BEST_STREAK, 0)
    val lastActive = prefs.getLong(KEY_LAST_ACTIVE_DAY, -1L)
    val shields = prefs.getInt(KEY_SHIELDS, 1)
    val coins = prefs.getInt(KEY_COINS, 0)
    val missionDay = prefs.getLong(KEY_MISSION_DAY, -1L)
    val activeDays = readActiveDaysLocked()
    val shieldUsedToday = prefs.getLong(KEY_SHIELD_USED_DAY, -1L) == today
    val extraUnitUnlocked = prefs.getBoolean(KEY_EXTRA_UNIT_UNLOCKED, false)
    val ownedAvatars = readOwnedAvatarsLocked()
    val boostExpiresAt = prefs.getLong(KEY_XP_BOOST_EXPIRES_AT, 0L)
    val boostRemaining = (boostExpiresAt - now).coerceAtLeast(0L)
    val isBoostActive = boostRemaining > 0L

    val visibleStreak =
      computeVisibleStreak(
        storedStreak = storedStreak,
        lastActiveEpochDay = lastActive,
        todayEpochDay = today,
        shieldCount = shields,
      )

    val last7 =
      (6 downTo 0).map { offset ->
        val day = today - offset
        DayActivitySlot(
          epochDay = day,
          shortLabel = HabitCalendar.shortWeekdayLabelForEpochDay(day),
          isToday = day == today,
          isActive = day in activeDays,
        )
      }

    val missions =
      MissionId.entries.map { mission ->
        val progress = if (missionDay == today) prefs.getInt(keyMissionProgress(mission), 0) else 0
        val claimed = if (missionDay == today) prefs.getBoolean(keyMissionClaimed(mission), false) else false
        DailyMissionState(id = mission, progress = progress, isClaimed = claimed)
      }

    return HabitState(
      currentStreakDays = visibleStreak,
      bestStreakDays = bestStreak,
      shieldCount = shields,
      maxShields = MAX_SHIELDS,
      shieldCostCoins = SHIELD_COST_COINS,
      acornCoins = coins,
      todayCompleted = lastActive == today,
      shieldUsedNotice = shieldUsedToday,
      last7Days = last7,
      missions = missions,
      reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false),
      reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 19),
      reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0),
      extraUnitUnlocked = extraUnitUnlocked,
      extraUnitCostCoins = EXTRA_UNIT_COST_COINS,
      extraUnitRequiredXp = EXTRA_UNIT_REQUIRED_XP,
      ownedStoreAvatarIds = ownedAvatars,
      xpBoostExpiresAtMillis = boostExpiresAt,
      xpBoostCostCoins = XP_BOOST_COST_COINS,
      isXpBoostActive = isBoostActive,
      xpBoostRemainingMillis = boostRemaining,
    )
  }

  companion object {
    private const val PREFS_NAME = "woodland_habits_prefs"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_BEST_STREAK = "best_streak_days"
    private const val KEY_LAST_ACTIVE_DAY = "last_active_epoch_day"
    private const val KEY_SHIELDS = "shield_count"
    private const val KEY_SHIELD_USED_DAY = "shield_used_epoch_day"
    private const val KEY_COINS = "acorn_coins"
    private const val KEY_ACTIVE_DAYS = "active_days_csv"
    private const val KEY_MISSION_DAY = "mission_epoch_day"
    private const val KEY_REMINDER_ENABLED = "reminder_enabled"
    private const val KEY_REMINDER_HOUR = "reminder_hour"
    private const val KEY_REMINDER_MINUTE = "reminder_minute"
    private const val KEY_EXTRA_UNIT_UNLOCKED = "extra_unit_unlocked"
    private const val KEY_OWNED_AVATARS = "owned_store_avatars_csv"
    private const val KEY_XP_BOOST_EXPIRES_AT = "xp_boost_expires_at_millis"

    private const val MAX_SHIELDS = 3
    private const val SHIELD_COST_COINS = 50
    const val EXTRA_UNIT_COST_COINS = 50
    const val EXTRA_UNIT_REQUIRED_XP = 500
    const val XP_BOOST_COST_COINS = 35
    const val XP_BOOST_DURATION_MILLIS = 24L * 60L * 60L * 1000L

    private fun keyMissionProgress(id: MissionId): String = "mission_prog_${id.key}"
    private fun keyMissionClaimed(id: MissionId): String = "mission_claimed_${id.key}"

    @Volatile private var INSTANCE: HabitStore? = null

    fun getInstance(context: Context): HabitStore {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: HabitStore(
                prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
              )
              .also { INSTANCE = it }
        }
    }

    internal fun createForTest(
      prefs: SharedPreferences,
      nowProvider: () -> Long,
    ): HabitStore = HabitStore(prefs = prefs, nowProvider = nowProvider)
  }
}
