package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.habits.DailyMissionState
import com.example.habits.DailyReminderScheduler
import com.example.habits.DayActivitySlot
import com.example.habits.HabitState
import com.example.habits.HabitStore
import com.example.habits.MissionId
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.BerryRed
import com.example.ui.theme.BerryRedSoft
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.GoldenOchre
import com.example.ui.theme.GoldenOchreSoft
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import com.example.ui.theme.SkySlate
import com.example.ui.theme.SkySlateSoft
import com.example.ui.theme.TerracottaCopper
import com.example.ui.theme.TerracottaSoft
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HabitsViewModel(
  private val habitStore: HabitStore,
  private val appContext: Context,
) : ViewModel() {

  val uiState: StateFlow<HabitState> = habitStore.state

  fun refresh() {
    habitStore.refreshForToday()
  }

  fun checkInToday() {
    habitStore.recordDailyCheckIn()
  }

  fun claimMission(missionId: MissionId): Int {
    return habitStore.claimMissionReward(missionId)
  }

  fun buyShield(): Boolean {
    return habitStore.buyExtraShield()
  }

  fun setReminderEnabled(enabled: Boolean) {
    val current = habitStore.state.value
    habitStore.updateReminder(enabled, current.reminderHour, current.reminderMinute)
    if (enabled) {
      DailyReminderScheduler.scheduleDailyReminder(
        appContext,
        current.reminderHour,
        current.reminderMinute,
      )
    } else {
      DailyReminderScheduler.cancelDailyReminder(appContext)
    }
  }

  fun setReminderTime(hour: Int, minute: Int) {
    val safeHour = hour.coerceIn(0, 23)
    val safeMinute = minute.coerceIn(0, 59)
    val enabled = habitStore.state.value.reminderEnabled
    habitStore.updateReminder(enabled, safeHour, safeMinute)
    if (enabled) {
      DailyReminderScheduler.scheduleDailyReminder(appContext, safeHour, safeMinute)
    }
  }

  fun adjustReminderByMinutes(deltaMinutes: Int) {
    val current = habitStore.state.value
    val totalMinutes = ((current.reminderHour * 60 + current.reminderMinute + deltaMinutes) % 1440 + 1440) % 1440
    setReminderTime(totalMinutes / 60, totalMinutes % 60)
  }

  fun sendTestNotification(): Boolean {
    val current = habitStore.state.value
    return DailyReminderScheduler.showReminderNotificationNow(
      context = appContext,
      currentStreakDays = current.currentStreakDays,
      todayCompleted = current.todayCompleted,
      isTest = true,
    )
  }
}

@Composable
fun HabitsScreen(
  viewModel: HabitsViewModel,
  onNavigateBack: () -> Unit,
  onOpenTrail: () -> Unit,
  onOpenQuiz: () -> Unit,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val woodland = LocalWoodlandColors.current

  var hasPermission by remember {
    mutableStateOf(DailyReminderScheduler.hasNotificationPermission(context))
  }
  var permissionDeniedNotice by remember { mutableStateOf(false) }
  var pendingTestNotification by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasPermission = granted || DailyReminderScheduler.hasNotificationPermission(context)
      permissionDeniedNotice = !hasPermission
      if (hasPermission) {
        if (pendingTestNotification) {
          pendingTestNotification = false
          val sent = viewModel.sendTestNotification()
          scope.launch {
            snackbarHostState.showSnackbar(
              if (sent) "Notifica di prova inviata!" else "Impossibile inviare la notifica."
            )
          }
        } else {
          viewModel.setReminderEnabled(true)
          scope.launch { snackbarHostState.showSnackbar("Promemoria quotidiano attivato") }
        }
      } else {
        pendingTestNotification = false
        viewModel.setReminderEnabled(false)
      }
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
        hasPermission = DailyReminderScheduler.hasNotificationPermission(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun handleToggleReminder(enable: Boolean) {
    if (!enable) {
      permissionDeniedNotice = false
      viewModel.setReminderEnabled(false)
      return
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !DailyReminderScheduler.hasNotificationPermission(context)
    ) {
      pendingTestNotification = false
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      permissionDeniedNotice = false
      viewModel.setReminderEnabled(true)
      scope.launch { snackbarHostState.showSnackbar("Promemoria impostato alle %02d:%02d".format(state.reminderHour, state.reminderMinute)) }
    }
  }

  fun handleTestNotification() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !DailyReminderScheduler.hasNotificationPermission(context)
    ) {
      pendingTestNotification = true
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      val sent = viewModel.sendTestNotification()
      scope.launch {
        snackbarHostState.showSnackbar(
          if (sent) "Notifica di prova inviata!" else "Attiva il permesso notifiche per ricevere i promemoria."
        )
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .windowInsetsPadding(WindowInsets.statusBars),
    ) {
      // Dedicated top header (separate from main app screens)
      Surface(color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(48.dp).testTag("habits_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.cd_habits_back),
                  tint = BarkBrown,
                )
              }
              Column {
                Text(
                  text = stringResource(R.string.habits_screen_title),
                  style = MaterialTheme.typography.titleLarge,
                  color = BarkBrown,
                )
                Text(
                  text = stringResource(R.string.habits_screen_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = InkMuted,
                )
              }
            }

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = GoldenOchreSoft,
              border = BorderStroke(1.dp, woodland.metaphorBorder),
              modifier = Modifier.padding(end = 8.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Savings,
                  contentDescription = stringResource(R.string.cd_acorn_coins),
                  tint = TerracottaCopper,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${state.acornCoins}",
                  style = MonoMetricMedium,
                  color = BarkBrown,
                  modifier = Modifier.testTag("habits_coins_counter"),
                )
              }
            }
          }
          HorizontalDivider(color = woodland.cardBorder)
        }
      }

      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 720.dp)
              .windowInsetsPadding(WindowInsets.navigationBars),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            StreakAndShieldCard(
              state = state,
              onCheckInToday = {
                viewModel.checkInToday()
                scope.launch {
                  snackbarHostState.showSnackbar("Check-in di oggi registrato! Serie aggiornata.")
                }
              },
              onBuyShield = {
                if (viewModel.buyShield()) {
                  scope.launch {
                    snackbarHostState.showSnackbar("Nuova Ghianda Scudo aggiunta alla scorta!")
                  }
                }
              },
            )
          }

          item {
            DailyMissionsCard(
              state = state,
              onClaimMission = { mission ->
                val reward = viewModel.claimMission(mission)
                if (reward > 0) {
                  scope.launch {
                    snackbarHostState.showSnackbar("+$reward Ghiande d'Oro riscattate!")
                  }
                }
              },
              onQuickAction = { missionId ->
                when (missionId) {
                  MissionId.STUDY_MODULE, MissionId.LISTEN_PODCAST -> onOpenTrail()
                  MissionId.EXPLORE_PRACTICE -> onOpenQuiz()
                }
              },
            )
          }

          item {
            OfflineReminderCard(
              state = state,
              hasPermission = hasPermission,
              permissionDeniedNotice = permissionDeniedNotice,
              onToggleReminder = ::handleToggleReminder,
              onSelectPresetTime = { h, m -> viewModel.setReminderTime(h, m) },
              onAdjustMinutes = { delta -> viewModel.adjustReminderByMinutes(delta) },
              onSendTestNotification = ::handleTestNotification,
            )
          }

          item { Spacer(modifier = Modifier.height(12.dp)) }
        }
      }
    }
  }
}

@Composable
private fun StreakAndShieldCard(
  state: HabitState,
  onCheckInToday: () -> Unit,
  onBuyShield: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(52.dp)
                .clip(CircleShape)
                .background(if (state.todayCompleted) TerracottaSoft else ParchmentTonal),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.LocalFireDepartment,
              contentDescription = stringResource(R.string.cd_daily_streak),
              tint = if (state.currentStreakDays > 0) TerracottaCopper else InkMuted,
              modifier = Modifier.size(28.dp),
            )
          }
          Column {
            Text(
              text = "SERIE GIORNALIERA",
              style = MaterialTheme.typography.labelSmall,
              color = TerracottaCopper,
            )
            Row(
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "${state.currentStreakDays}",
                style = MonoMetricLarge,
                color = BarkBrown,
                modifier = Modifier.testTag("habits_streak_value"),
              )
              Text(
                text = if (state.currentStreakDays == 1) "giorno" else "giorni",
                style = MaterialTheme.typography.titleMedium,
                color = InkCharcoal,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ParchmentTonal,
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End,
          ) {
            Text(
              text = "RECORD",
              style = MaterialTheme.typography.labelSmall,
              color = InkMuted,
            )
            Text(
              text = "${state.bestStreakDays} g",
              style = MonoMetricMedium,
              color = BarkBrown,
            )
          }
        }
      }

      if (state.shieldUsedNotice) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = SkySlateSoft,
          border = BorderStroke(1.dp, SkySlate.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Shield,
              contentDescription = null,
              tint = SkySlate,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Una Ghianda Scudo ha protetto la tua serie dal giorno di pausa!",
              style = MaterialTheme.typography.bodySmall,
              color = SkySlate,
            )
          }
        }
      }

      // Last 7 days strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        state.last7Days.forEach { slot ->
          DayPill(slot = slot)
        }
      }

      if (state.todayCompleted) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ForestGreenContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Giornata completata! Torna domani per far crescere la tua serie.",
              style = MaterialTheme.typography.bodyMedium,
              color = ForestGreen,
            )
          }
        }
      } else {
        Button(
          onClick = onCheckInToday,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ForestGreen,
              contentColor = Color.White,
            ),
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("habits_checkin_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Registra check-in di oggi",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      HorizontalDivider(color = woodland.cardBorder)

      // Ghianda Scudo (Streak Freeze)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = SkySlateSoft,
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = stringResource(R.string.cd_acorn_shield),
                tint = SkySlate,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Column {
            Text(
              text = "Ghiande Scudo: ${state.shieldCount}/${state.maxShields}",
              style = MaterialTheme.typography.titleSmall,
              color = BarkBrown,
            )
            Text(
              text = "Salva la serie se salti un giorno intero",
              style = MaterialTheme.typography.bodySmall,
              color = InkMuted,
            )
          }
        }

        val canBuy = state.shieldCount < state.maxShields && state.acornCoins >= state.shieldCostCoins
        FilledTonalButton(
          onClick = onBuyShield,
          enabled = canBuy,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = SkySlateSoft,
              contentColor = SkySlate,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("habits_buy_shield_button"),
        ) {
          Text(
            text =
              if (state.shieldCount >= state.maxShields) "Scorta piena"
              else "Prendi (${state.shieldCostCoins})",
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}

@Composable
private fun DayPill(slot: DayActivitySlot) {
  val bgColor =
    when {
      slot.isActive -> ForestGreen
      slot.isToday -> GoldenOchreSoft
      else -> ParchmentTonal
    }
  val textColor =
    when {
      slot.isActive -> Color.White
      slot.isToday -> BarkBrown
      else -> InkMuted
    }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = slot.shortLabel,
      style = MaterialTheme.typography.labelSmall,
      color = if (slot.isToday) BarkBrown else InkMuted,
      fontWeight = if (slot.isToday) FontWeight.Bold else FontWeight.Medium,
    )
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(CircleShape)
          .background(bgColor),
      contentAlignment = Alignment.Center,
    ) {
      if (slot.isActive) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = "Giorno completato",
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
      } else {
        Box(
          modifier =
            Modifier.size(8.dp)
              .clip(CircleShape)
              .background(textColor.copy(alpha = 0.35f)),
        )
      }
    }
  }
}

@Composable
private fun DailyMissionsCard(
  state: HabitState,
  onClaimMission: (MissionId) -> Unit,
  onQuickAction: (MissionId) -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.TaskAlt,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(22.dp),
          )
          Column {
            Text(
              text = "MISSIONI DI OGGI",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
            )
            Text(
              text = "Obiettivi quotidiani nel bosco",
              style = MaterialTheme.typography.titleMedium,
              color = BarkBrown,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = ForestGreenContainer,
        ) {
          Text(
            text = "${state.completedMissionsCount}/${state.missions.size}",
            style = MonoMetricMedium,
            color = ForestGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      state.missions.forEach { mission ->
        MissionItemRow(
          mission = mission,
          onClaim = { onClaimMission(mission.id) },
          onGo = { onQuickAction(mission.id) },
        )
      }
    }
  }
}

@Composable
private fun MissionItemRow(
  mission: DailyMissionState,
  onClaim: () -> Unit,
  onGo: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  val icon: ImageVector =
    when (mission.id) {
      MissionId.STUDY_MODULE -> Icons.Filled.MenuBook
      MissionId.LISTEN_PODCAST -> Icons.Filled.Headphones
      MissionId.EXPLORE_PRACTICE -> Icons.Filled.Science
    }
  val progressFraction =
    (mission.progress.toFloat() / mission.id.target.coerceAtLeast(1)).coerceIn(0f, 1f)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (mission.isClaimed) ForestGreenContainer.copy(alpha = 0.55f) else ParchmentTonal,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (mission.isCompleted && !mission.isClaimed) GoldenOchre else woodland.cardBorder,
      ),
    modifier = Modifier.fillMaxWidth().testTag("mission_row_${mission.id.key}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (mission.isCompleted) ForestGreen else MaterialTheme.colorScheme.surface,
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (mission.isClaimed) Icons.Filled.Check else icon,
              contentDescription = null,
              tint = if (mission.isCompleted) Color.White else BarkBrown,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = mission.id.title,
            style = MaterialTheme.typography.titleSmall,
            color = BarkBrown,
          )
          Text(
            text = mission.id.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
          )
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = GoldenOchreSoft,
        ) {
          Text(
            text = "+${mission.id.rewardCoins}",
            style = MonoMetricMedium,
            color = TerracottaCopper,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LinearProgressIndicator(
          progress = { progressFraction },
          modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(999.dp)),
          color = if (mission.isCompleted) ForestGreen else GoldenOchre,
          trackColor = MaterialTheme.colorScheme.surface,
        )
        Text(
          text = "${mission.progress}/${mission.id.target}",
          style = MonoMetricMedium,
          color = BarkBrown,
        )
      }

      when {
        mission.isClaimed -> {
          Text(
            text = "Ricompensa riscattata",
            style = MaterialTheme.typography.labelMedium,
            color = ForestGreen,
          )
        }
        mission.isCompleted -> {
          Button(
            onClick = onClaim,
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = GoldenOchre,
                contentColor = Color.White,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("claim_mission_${mission.id.key}"),
          ) {
            Text(
              text = "Riscatta +${mission.id.rewardCoins} Ghiande d'Oro",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
        else -> {
          OutlinedButton(
            onClick = onGo,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
          ) {
            Text(
              text =
                when (mission.id) {
                  MissionId.STUDY_MODULE, MissionId.LISTEN_PODCAST -> "Vai al Percorso"
                  MissionId.EXPLORE_PRACTICE -> "Vai alla Sfida Finale"
                },
              style = MaterialTheme.typography.labelLarge,
              color = BarkBrown,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfflineReminderCard(
  state: HabitState,
  hasPermission: Boolean,
  permissionDeniedNotice: Boolean,
  onToggleReminder: (Boolean) -> Unit,
  onSelectPresetTime: (Int, Int) -> Unit,
  onAdjustMinutes: (Int) -> Unit,
  onSendTestNotification: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  val presets = listOf(8 to 30, 13 to 0, 19 to 0, 21 to 0)
  val formattedTime = "%02d:%02d".format(state.reminderHour, state.reminderMinute)

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector =
              if (state.reminderEnabled) Icons.Filled.NotificationsActive
              else Icons.Outlined.Notifications,
            contentDescription = null,
            tint = if (state.reminderEnabled) ForestGreen else InkMuted,
            modifier = Modifier.size(24.dp),
          )
          Column {
            Text(
              text = "PROMEMORIA DI STUDIO",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
            )
            Text(
              text = "Avviso locale offline",
              style = MaterialTheme.typography.titleMedium,
              color = BarkBrown,
            )
            Text(
              text = "Nessuna connessione richiesta",
              style = MaterialTheme.typography.bodySmall,
              color = InkMuted,
            )
          }
        }

        Switch(
          checked = state.reminderEnabled,
          onCheckedChange = onToggleReminder,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = ForestGreen,
            ),
          modifier = Modifier.testTag("habits_reminder_switch"),
        )
      }

      if (permissionDeniedNotice || (!hasPermission && state.reminderEnabled)) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = BerryRedSoft,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              "Permesso notifiche non concesso. Concedilo dalle impostazioni del dispositivo per ricevere il promemoria giornaliero.",
            style = MaterialTheme.typography.bodySmall,
            color = BerryRed,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      // Time adjustment row
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ParchmentTonal,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Schedule,
              contentDescription = null,
              tint = BarkBrown,
              modifier = Modifier.size(20.dp),
            )
            Column {
              Text(
                text = "Orario scelto",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
              )
              Text(
                text = formattedTime,
                style = MonoMetricLarge,
                color = BarkBrown,
                modifier = Modifier.testTag("habits_reminder_time_text"),
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = { onAdjustMinutes(-15) },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, woodland.cardBorder),
              contentPadding = PaddingValues(horizontal = 10.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("habits_time_minus_15"),
            ) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = "Anticipa di 15 minuti",
                tint = BarkBrown,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text("15m", style = MonoMetricMedium, color = BarkBrown)
            }

            OutlinedButton(
              onClick = { onAdjustMinutes(15) },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, woodland.cardBorder),
              contentPadding = PaddingValues(horizontal = 10.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("habits_time_plus_15"),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Posticipa di 15 minuti",
                tint = BarkBrown,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text("15m", style = MonoMetricMedium, color = BarkBrown)
            }
          }
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.forEach { (h, m) ->
          val label = "%02d:%02d".format(h, m)
          val selected = state.reminderHour == h && state.reminderMinute == m
          Surface(
            onClick = { onSelectPresetTime(h, m) },
            shape = RoundedCornerShape(999.dp),
            color = if (selected) ForestGreen else ParchmentTonal,
            border = BorderStroke(1.dp, if (selected) ForestGreen else woodland.cardBorder),
            modifier = Modifier.heightIn(min = 48.dp),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MonoMetricMedium,
                color = if (selected) Color.White else BarkBrown,
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = onSendTestNotification,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, woodland.cardBorder),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("habits_test_notification_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = null,
          tint = ForestGreen,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Invia notifica di prova",
          style = MaterialTheme.typography.labelLarge,
          color = ForestGreen,
        )
      }
    }
  }
}
