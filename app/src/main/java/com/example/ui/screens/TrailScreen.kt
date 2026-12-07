package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ProgressRepository
import com.example.data.UserStatsEntity
import com.example.domain.CharacterAvatar
import com.example.domain.CurriculumCatalog
import com.example.domain.TrailLessonNode
import com.example.domain.TrailNodeStatus
import com.example.domain.WoodlandRank
import com.example.habits.HabitState
import com.example.habits.HabitStore
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.components.avatarDrawableRes
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.ForestGreenLight
import com.example.ui.theme.GoldenOchre
import com.example.ui.theme.GoldenOchreSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import com.example.ui.theme.TerracottaCopper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrailUiState(
  val nodes: List<TrailLessonNode> = emptyList(),
  val stats: UserStatsEntity = UserStatsEntity(),
  val rank: WoodlandRank = CurriculumCatalog.ranks.first(),
  val currentAvatar: CharacterAvatar = CurriculumCatalog.avatars.first(),
  val nextAvatar: CharacterAvatar? = CurriculumCatalog.avatars.getOrNull(1),
  val completedCount: Int = 0,
  val totalLessons: Int = CurriculumCatalog.lessons.size,
  val activeLessonId: Int? = 1,
  val isFinalQuizUnlocked: Boolean = false,
  val extraUnitUnlocked: Boolean = false,
  val extraUnitRequiredXp: Int = 500,
  val extraUnitCostCoins: Int = 50,
  val ownedStoreAvatarIds: Set<Int> = emptySet(),
  val isXpBoostActive: Boolean = false,
  val acornCoins: Int = 0,
)

class TrailViewModel(
  private val repository: ProgressRepository,
  habitStore: HabitStore? = null,
) : ViewModel() {
  private val habitFlow: StateFlow<HabitState> = habitStore?.state ?: MutableStateFlow(HabitState())

  val uiState: StateFlow<TrailUiState> =
    combine(repository.trailNodes, repository.userStats, habitFlow) { nodes, stats, habits ->
        val completedCount = nodes.count { it.status == TrailNodeStatus.COMPLETED }
        val activeNode = nodes.firstOrNull { it.status == TrailNodeStatus.ACTIVE }
        val equipped = CurriculumCatalog.avatarById(stats.selectedAvatarId)
        val validEquipped =
          if (CurriculumCatalog.isAvatarUnlocked(equipped, stats.totalXp, habits.ownedStoreAvatarIds)) {
            equipped
          } else {
            CurriculumCatalog.highestUnlockedAvatar(stats.totalXp)
          }
        TrailUiState(
          nodes = nodes,
          stats = stats,
          rank = CurriculumCatalog.rankForXp(stats.totalXp),
          currentAvatar = validEquipped,
          nextAvatar = CurriculumCatalog.nextLockedAvatar(stats.totalXp),
          completedCount = completedCount,
          totalLessons = nodes.size.coerceAtLeast(CurriculumCatalog.lessons.size),
          activeLessonId = activeNode?.module?.id,
          isFinalQuizUnlocked = completedCount >= nodes.size && nodes.isNotEmpty(),
          extraUnitUnlocked = habits.extraUnitUnlocked,
          extraUnitRequiredXp = habits.extraUnitRequiredXp,
          extraUnitCostCoins = habits.extraUnitCostCoins,
          ownedStoreAvatarIds = habits.ownedStoreAvatarIds,
          isXpBoostActive = habits.isXpBoostActive,
          acornCoins = habits.acornCoins,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TrailUiState(),
      )

  fun selectAvatar(avatarId: Int) {
    viewModelScope.launch { repository.selectAvatar(avatarId) }
  }
}

// Smooth Duolingo-style S-curve horizontal offsets (-1f .. +1f)
private fun pathBiasForIndex(index: Int): Float {
  val pattern = listOf(0f, 0.58f, 0.88f, 0.58f, 0f, -0.58f, -0.88f, -0.58f)
  return pattern[index % pattern.size]
}

@Composable
fun TrailScreen(
  viewModel: TrailViewModel,
  onOpenLesson: (Int) -> Unit,
  onOpenFinalQuiz: () -> Unit,
  onOpenEmporio: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val woodland = LocalWoodlandColors.current

  val groupedUnits =
    remember(state.nodes) {
      state.nodes.groupBy { it.module.unitNumber to it.module.unitTitle }.toList()
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle = "DIECI MODULI, ZERO GERGO",
        badgeText = "${state.stats.totalXp} XP · ${state.completedCount}/${state.totalLessons}",
      )

      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        val availableWidth = maxWidth.coerceAtMost(700.dp)
        val curveAmplitude: Dp = ((availableWidth - 180.dp).coerceAtLeast(72.dp) / 2f).coerceAtMost(112.dp)

        LazyColumn(
          modifier = Modifier.widthIn(max = 700.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            CharacterXpJourneyCard(
              state = state,
              onSelectAvatar = { avatar ->
                val unlocked =
                  CurriculumCatalog.isAvatarUnlocked(
                    avatar = avatar,
                    totalXp = state.stats.totalXp,
                    ownedStoreAvatarIds = state.ownedStoreAvatarIds,
                  )
                if (unlocked) {
                  viewModel.selectAvatar(avatar.id)
                } else {
                  scope.launch {
                    snackbarHostState.showSnackbar(
                      if (avatar.isStoreExclusive) {
                        "Sblocca «${avatar.title}» nell'Emporio per ${avatar.priceCoins} Ghiande d'Oro!"
                      } else {
                        "Raggiungi ${avatar.requiredXp} XP per sbloccare «${avatar.title}»!"
                      }
                    )
                  }
                }
              },
              onContinueClick = {
                val activeId = state.activeLessonId
                when {
                  activeId != null -> onOpenLesson(activeId)
                  !state.extraUnitUnlocked -> onOpenEmporio()
                  else -> onOpenFinalQuiz()
                }
              },
            )
          }

          groupedUnits.forEach { (unitInfo, unitNodes) ->
            val (unitNumber, unitTitle) = unitInfo
            val unitCompletedCount = unitNodes.count { it.status == TrailNodeStatus.COMPLETED }

            if (unitNumber == 5) {
              item(key = "bonus_unit_5_slot") {
                Spacer(modifier = Modifier.height(4.dp))
                BonusUnitSlotCard(
                  isUnlocked = state.extraUnitUnlocked,
                  totalXp = state.stats.totalXp,
                  acornCoins = state.acornCoins,
                  requiredXp = state.extraUnitRequiredXp,
                  requiredCoins = state.extraUnitCostCoins,
                  onClick = {
                    if (state.extraUnitUnlocked) {
                      scope.launch {
                        snackbarHostState.showSnackbar(
                          "Unità 5 sbloccata! I moduli dal 11 al 14 sono ora attivi sul sentiero."
                        )
                      }
                    } else {
                      onOpenEmporio()
                    }
                  },
                )
                Spacer(modifier = Modifier.height(8.dp))
              }
            }

            item(key = "unit_banner_$unitNumber") {
              Spacer(modifier = Modifier.height(6.dp))
              DuolingoUnitBanner(
                unitNumber = unitNumber,
                unitTitle = unitTitle,
                completedCount = unitCompletedCount,
                totalCount = unitNodes.size,
              )
              Spacer(modifier = Modifier.height(6.dp))
            }

            unitNodes.forEachIndexed { localIdx, node ->
              val globalIndex = state.nodes.indexOfFirst { it.module.id == node.module.id }.coerceAtLeast(0)
              val nextNode = state.nodes.getOrNull(globalIndex + 1)
              val currentBias = pathBiasForIndex(globalIndex)
              val nextBias = pathBiasForIndex(globalIndex + 1)

              item(key = "node_${node.module.id}") {
                Column(modifier = Modifier.fillMaxWidth()) {
                  DuolingoStepRow(
                    node = node,
                    bias = currentBias,
                    amplitude = curveAmplitude,
                    onClick = {
                      if (node.status == TrailNodeStatus.LOCKED) {
                        scope.launch {
                          if (node.module.unitNumber == 5 && !state.extraUnitUnlocked) {
                            val res =
                              snackbarHostState.showSnackbar(
                                message =
                                  "Unità 5 bloccata! Sbloccala nell'Emporio con ${state.extraUnitRequiredXp} XP e ${state.extraUnitCostCoins} Ghiande d'Oro.",
                                actionLabel = "Emporio",
                              )
                            if (res == SnackbarResult.ActionPerformed) {
                              onOpenEmporio()
                            }
                          } else {
                            snackbarHostState.showSnackbar(
                              "Completa prima il Modulo ${"%02d".format(node.module.number - 1)} per avanzare sul sentiero!"
                            )
                          }
                        }
                      } else {
                        onOpenLesson(node.module.id)
                      }
                    },
                  )

                  if (localIdx < unitNodes.lastIndex && nextNode != null) {
                    WindingConnectorSegment(
                      startBias = currentBias,
                      endBias = nextBias,
                      amplitude = curveAmplitude,
                      isCompleted = node.status == TrailNodeStatus.COMPLETED,
                      completedColor = ForestGreen,
                      lockedColor = woodland.trailLine,
                    )
                  }
                }
              }
            }
          }

          if (state.nodes.isNotEmpty()) {
            val lastBias = pathBiasForIndex(state.nodes.lastIndex)
            item(key = "final_trophy_node") {
              WindingConnectorSegment(
                startBias = lastBias,
                endBias = 0f,
                amplitude = curveAmplitude,
                isCompleted = state.isFinalQuizUnlocked,
                completedColor = GoldenOchre,
                lockedColor = woodland.trailLine,
              )
              DuolingoFinalTrophyNode(
                isUnlocked = state.isFinalQuizUnlocked,
                completedCount = state.completedCount,
                totalLessons = state.totalLessons,
                bestScore = state.stats.bestQuizScore,
                onClick = {
                  if (state.isFinalQuizUnlocked) {
                    onOpenFinalQuiz()
                  } else {
                    scope.launch {
                      snackbarHostState.showSnackbar(
                        "Completa tutti i ${state.totalLessons} moduli (${state.completedCount}/${state.totalLessons}) per sbloccare il Trofeo Finale!"
                      )
                    }
                  }
                },
              )
            }
          }

          item { Spacer(modifier = Modifier.height(24.dp)) }
        }
      }
    }
  }
}

@Composable
private fun CharacterXpJourneyCard(
  state: TrailUiState,
  onSelectAvatar: (CharacterAvatar) -> Unit,
  onContinueClick: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  val nextAvatar = state.nextAvatar
  val xpProgress =
    if (nextAvatar == null) 1f
    else {
      val prevThreshold =
        CurriculumCatalog.avatars.lastOrNull { it.requiredXp <= state.stats.totalXp }?.requiredXp ?: 0
      val span = (nextAvatar.requiredXp - prevThreshold).coerceAtLeast(1)
      ((state.stats.totalXp - prevThreshold).toFloat() / span).coerceIn(0f, 1f)
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top row: Equipped squirrel character icon + XP rank + progress to next icon unlock
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = woodland.illustrationCanvas,
          border = BorderStroke(2.dp, ForestGreen),
          modifier = Modifier.size(70.dp),
        ) {
          Image(
            painter = painterResource(id = avatarDrawableRes(state.currentAvatar.id)),
            contentDescription = state.currentAvatar.title,
            modifier = Modifier.fillMaxSize().padding(4.dp),
            contentScale = ContentScale.Fit,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = state.currentAvatar.title,
              style = MaterialTheme.typography.titleMedium,
              color = BarkBrown,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (state.isXpBoostActive) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = GoldenOchreSoft,
                  border = BorderStroke(1.dp, GoldenOchre),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Bolt,
                      contentDescription = "Boost 2x XP attivo",
                      tint = TerracottaCopper,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = "2x",
                      style = MonoMetricMedium,
                      color = TerracottaCopper,
                    )
                  }
                }
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = woodland.metaphorBackground,
              ) {
                Text(
                  text = "${state.stats.totalXp} XP",
                  style = MonoMetricMedium,
                  color = BarkBrown,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
              }
            }
          }

          Text(
            text =
              if (nextAvatar != null)
                "Prossima icona a ${nextAvatar.requiredXp} XP: ${nextAvatar.title}"
              else "Tutte le 6 icone XP sbloccate!",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
          )

          LinearProgressIndicator(
            progress = { xpProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
            color = GoldenOchre,
            trackColor = ParchmentTonal,
          )
        }
      }

      // Horizontal Character Evolution Track (XP avatars + Emporio exclusives)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "ICONE PERSONAGGIO (XP & EMPORIO)",
          style = MaterialTheme.typography.labelSmall,
          color = InkMuted,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CurriculumCatalog.allAvatars.forEach { avatar ->
            val unlocked =
              CurriculumCatalog.isAvatarUnlocked(
                avatar = avatar,
                totalXp = state.stats.totalXp,
                ownedStoreAvatarIds = state.ownedStoreAvatarIds,
              )
            val equipped = avatar.id == state.currentAvatar.id
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
              modifier =
                Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelectAvatar(avatar) }
                  .padding(2.dp)
                  .testTag("avatar_node_${avatar.id}"),
            ) {
              Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                  shape = CircleShape,
                  color = woodland.illustrationCanvas,
                  border =
                    BorderStroke(
                      width = if (equipped) 2.5.dp else 1.dp,
                      color =
                        when {
                          equipped -> ForestGreen
                          unlocked -> GoldenOchre
                          else -> woodland.cardBorder
                        },
                    ),
                  modifier = Modifier.size(54.dp),
                ) {
                  Image(
                    painter = painterResource(id = avatarDrawableRes(avatar.id)),
                    contentDescription = avatar.title,
                    modifier =
                      Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .alpha(if (unlocked) 1f else 0.36f),
                    contentScale = ContentScale.Fit,
                  )
                }

                if (equipped) {
                  Surface(
                    shape = CircleShape,
                    color = ForestGreen,
                    modifier = Modifier.size(18.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selezionato",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp),
                      )
                    }
                  }
                } else if (!unlocked) {
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, woodland.cardBorder),
                    modifier = Modifier.size(18.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Bloccato",
                        tint = InkMuted,
                        modifier = Modifier.size(11.dp),
                      )
                    }
                  }
                }
              }

              Text(
                text =
                  if (avatar.isStoreExclusive) {
                    if (unlocked) "Emporio" else "${avatar.priceCoins} G"
                  } else {
                    "${avatar.requiredXp} XP"
                  },
                style = MaterialTheme.typography.labelSmall,
                color = if (equipped) ForestGreen else if (unlocked) BarkBrown else InkMuted,
              )
            }
          }
        }
      }

      Button(
        onClick = onContinueClick,
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("continue_trail_button"),
        shape = RoundedCornerShape(999.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor =
              if (state.activeLessonId == null && !state.extraUnitUnlocked) TerracottaCopper
              else ForestGreen
          ),
      ) {
        Icon(
          imageVector =
            if (state.activeLessonId == null && !state.extraUnitUnlocked) Icons.Filled.Storefront
            else Icons.Filled.PlayArrow,
          contentDescription = null,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text =
            when {
              state.activeLessonId != null ->
                "Continua il percorso: Modulo ${"%02d".format(state.activeLessonId)}"
              !state.extraUnitUnlocked -> "Sblocca Unità 5 nell'Emporio"
              else -> "Apri il Trofeo Finale"
            },
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun DuolingoUnitBanner(
  unitNumber: Int,
  unitTitle: String,
  completedCount: Int,
  totalCount: Int,
) {
  val bannerColor =
    when (unitNumber) {
      1 -> ForestGreen
      2 -> Color(0xFF3A623F)
      3 -> Color(0xFF6B4C2B)
      4 -> Color(0xFF2B5470)
      else -> TerracottaCopper
    }
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = bannerColor,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "UNITÀ $unitNumber",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.85f),
        )
        Text(
          text = unitTitle,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
      }
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White.copy(alpha = 0.18f),
      ) {
        Text(
          text = "$completedCount/$totalCount",
          style = MonoMetricMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
      }
    }
  }
}

@Composable
private fun DuolingoStepRow(
  node: TrailLessonNode,
  bias: Float,
  amplitude: Dp,
  onClick: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  val isCompleted = node.status == TrailNodeStatus.COMPLETED
  val isActive = node.status == TrailNodeStatus.ACTIVE
  val isLocked = node.status == TrailNodeStatus.LOCKED

  val faceColor =
    when {
      isCompleted -> ForestGreen
      isActive -> GoldenOchre
      else -> ParchmentTonal
    }
  val lipColor =
    when {
      isCompleted -> Color(0xFF17321B)
      isActive -> Color(0xFF966316)
      else -> Color(0xFFCFC6B1)
    }
  val ringColor =
    when {
      isActive -> ForestGreen
      isCompleted -> ForestGreenLight
      else -> woodland.cardBorder
    }

  val xShift = amplitude * bias

  Box(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.offset(x = xShift),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (isActive) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = ForestGreen,
          shadowElevation = 2.dp,
        ) {
          Text(
            text = "INIZIA · +${node.module.xpReward} XP",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier
            .size(width = 76.dp, height = 80.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("trail_lesson_${node.module.id}"),
        contentAlignment = Alignment.TopCenter,
      ) {
        Box(
          modifier =
            Modifier
              .align(Alignment.BottomCenter)
              .size(72.dp)
              .clip(CircleShape)
              .background(lipColor)
        )
        Surface(
          shape = CircleShape,
          color = faceColor,
          border = BorderStroke(if (isActive) 3.dp else 2.dp, ringColor),
          modifier = Modifier.size(72.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            when {
              isCompleted ->
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Modulo completato",
                  tint = Color.White,
                  modifier = Modifier.size(30.dp),
                )
              isActive ->
                Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = "Modulo attivo",
                  tint = Color.White,
                  modifier = Modifier.size(30.dp),
                )
              else ->
                Icon(
                  imageVector = Icons.Filled.Lock,
                  contentDescription = "Modulo bloccato",
                  tint = InkMuted,
                  modifier = Modifier.size(22.dp),
                )
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color =
          when {
            isActive -> MaterialTheme.colorScheme.surface
            isCompleted -> ForestGreenContainer
            else -> MaterialTheme.colorScheme.surface
          },
        border = BorderStroke(1.dp, if (isActive) ForestGreen else woodland.cardBorder),
        modifier =
          Modifier
            .widthIn(max = 200.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val modThumb =
            when (node.module.id) {
              11 -> R.drawable.img_mod_11_azioni
              12 -> R.drawable.img_mod_12_diversificazione
              13 -> R.drawable.img_mod_13_bolle
              14 -> R.drawable.img_mod_14_pianificazione
              else -> null
            }
          if (modThumb != null) {
            Image(
              painter = painterResource(id = modThumb),
              contentDescription = null,
              modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)),
              contentScale = ContentScale.Crop,
            )
          }
          Text(
            text = "${"%02d".format(node.module.number)} · ${node.module.shortTitle}",
            style = MaterialTheme.typography.labelMedium,
            color =
              when {
                isCompleted -> ForestGreen
                isLocked -> InkMuted
                else -> BarkBrown
              },
            textAlign = TextAlign.Center,
            maxLines = 2,
          )
        }
      }
    }
  }
}

@Composable
private fun WindingConnectorSegment(
  startBias: Float,
  endBias: Float,
  amplitude: Dp,
  isCompleted: Boolean,
  completedColor: Color,
  lockedColor: Color,
) {
  val density = LocalDensity.current
  val ampPx = with(density) { amplitude.toPx() }

  Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
    val midX = size.width / 2f
    val startX = midX + ampPx * startBias
    val endX = midX + ampPx * endBias
    val path =
      Path().apply {
        moveTo(startX, 0f)
        cubicTo(
          startX,
          size.height * 0.55f,
          endX,
          size.height * 0.45f,
          endX,
          size.height,
        )
      }
    drawPath(
      path = path,
      color = if (isCompleted) completedColor else lockedColor,
      style =
        Stroke(
          width = 5.5.dp.toPx(),
          cap = StrokeCap.Round,
          pathEffect = if (isCompleted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        ),
    )
  }
}

@Composable
private fun DuolingoFinalTrophyNode(
  isUnlocked: Boolean,
  completedCount: Int,
  totalLessons: Int,
  bestScore: Int,
  onClick: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier
          .size(width = 86.dp, height = 90.dp)
          .clip(CircleShape)
          .clickable(onClick = onClick)
          .testTag("trail_final_quiz_node"),
      contentAlignment = Alignment.TopCenter,
    ) {
      Box(
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .size(82.dp)
            .clip(CircleShape)
            .background(if (isUnlocked) Color(0xFF946113) else Color(0xFFCFC6B1))
      )
      Surface(
        shape = CircleShape,
        color = if (isUnlocked) GoldenOchre else ParchmentTonal,
        border = BorderStroke(2.5.dp, if (isUnlocked) ForestGreen else woodland.cardBorder),
        modifier = Modifier.size(82.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
            contentDescription = "Verifica Finale del Bosco",
            tint = if (isUnlocked) Color.White else InkMuted,
            modifier = Modifier.size(34.dp),
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = if (isUnlocked) woodland.metaphorBackground else MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, if (isUnlocked) GoldenOchre else woodland.cardBorder),
      modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = "TRAGUARDO FINALE · SFIDA 5 DOMANDE",
          style = MaterialTheme.typography.labelSmall,
          color = if (isUnlocked) ForestGreen else InkMuted,
        )
        Text(
          text =
            if (isUnlocked) {
              if (bestScore > 0) "Sbloccato · Miglior punteggio: $bestScore/5"
              else "Tocca il trofeo per iniziare!"
            } else {
              "Completa $totalLessons moduli ($completedCount/$totalLessons) per sbloccare"
            },
          style = MaterialTheme.typography.bodySmall,
          color = BarkBrown,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun BonusUnitSlotCard(
  isUnlocked: Boolean,
  totalXp: Int,
  acornCoins: Int,
  requiredXp: Int,
  requiredCoins: Int,
  onClick: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = if (isUnlocked) ForestGreenContainer.copy(alpha = 0.55f) else ParchmentTonal,
    border = BorderStroke(1.2.dp, if (isUnlocked) ForestGreen else woodland.cardBorder),
    modifier =
      Modifier.fillMaxWidth()
        .alpha(if (isUnlocked) 1f else 0.9f)
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("trail_bonus_unit_5"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = if (isUnlocked) ForestGreen else Color(0xFFD5CEBE),
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
              contentDescription = if (isUnlocked) "Unità 5 sbloccata" else "Unità 5 bloccata",
              tint = if (isUnlocked) Color.White else InkMuted,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (isUnlocked) "UNITÀ 5 BONUS · SBLOCCATA" else "UNITÀ 5 EXTRA · BLOCCATA",
            style = MaterialTheme.typography.labelSmall,
            color = if (isUnlocked) ForestGreen else InkMuted,
          )
          Text(
            text = "Il Bosco dei Rischi",
            style = MaterialTheme.typography.titleMedium,
            color = if (isUnlocked) BarkBrown else InkMuted,
          )
        }
      }

      Text(
        text =
          if (isUnlocked) {
            "Sbloccata! I 4 moduli su azioni, diversificazione, bolle e PAC sono ora accessibili."
          } else {
            "Acquistala nell'Emporio con $requiredXp XP ($totalXp/$requiredXp) e $requiredCoins Ghiande d'Oro ($acornCoins/$requiredCoins) per sbloccare i moduli 11–14."
          },
        style = MaterialTheme.typography.bodySmall,
        color = if (isUnlocked) BarkBrown else InkMuted,
      )

      if (!isUnlocked) {
        OutlinedButton(
          onClick = onClick,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, woodland.cardBorder),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Sblocca nell'Emporio",
            style = MaterialTheme.typography.labelLarge,
            color = BarkBrown,
          )
        }
      }
    }
  }
}
