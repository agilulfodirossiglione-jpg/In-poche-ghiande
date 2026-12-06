package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.data.ProgressRepository
import com.example.data.UserStatsEntity
import com.example.domain.CharacterAvatar
import com.example.domain.CurriculumCatalog
import com.example.domain.QuizQuestion
import com.example.domain.WoodlandBadge
import com.example.domain.WoodlandRank
import androidx.compose.material3.ButtonDefaults
import com.example.habits.HabitState
import com.example.habits.HabitStore
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.components.avatarDrawableRes
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuizAndBadgesUiState(
  val stats: UserStatsEntity = UserStatsEntity(),
  val rank: WoodlandRank = CurriculumCatalog.ranks.first(),
  val currentAvatar: CharacterAvatar = CurriculumCatalog.avatars.first(),
  val completedLessonsCount: Int = 0,
  val isQuizUnlocked: Boolean = false,
  val badges: List<WoodlandBadge> = emptyList(),
  val ownedStoreAvatarIds: Set<Int> = emptySet(),
)

class QuizViewModel(
  private val repository: ProgressRepository,
  habitStore: HabitStore? = null,
) : ViewModel() {
  private val habitFlow: StateFlow<HabitState> = habitStore?.state ?: MutableStateFlow(HabitState())

  val uiState: StateFlow<QuizAndBadgesUiState> =
    combine(repository.allProgressRows, repository.userStats, habitFlow) { rows, stats, habits ->
        val completedIds = rows.filter { it.isCompleted }.map { it.lessonId }.toSet()
        val exploredCount = rows.count { it.miniGameExplored }
        val equipped = CurriculumCatalog.avatarById(stats.selectedAvatarId)
        val validEquipped =
          if (CurriculumCatalog.isAvatarUnlocked(equipped, stats.totalXp, habits.ownedStoreAvatarIds)) {
            equipped
          } else {
            CurriculumCatalog.highestUnlockedAvatar(stats.totalXp)
          }
        QuizAndBadgesUiState(
          stats = stats,
          rank = CurriculumCatalog.rankForXp(stats.totalXp),
          currentAvatar = validEquipped,
          completedLessonsCount = completedIds.size,
          isQuizUnlocked = completedIds.size >= CurriculumCatalog.lessons.size,
          badges = CurriculumCatalog.buildBadges(completedIds, exploredCount, stats.bestQuizScore),
          ownedStoreAvatarIds = habits.ownedStoreAvatarIds,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuizAndBadgesUiState(),
      )

  fun selectAvatar(avatarId: Int) {
    viewModelScope.launch { repository.selectAvatar(avatarId) }
  }

  fun submitQuizScore(score: Int, onXpAwarded: (Int) -> Unit) {
    viewModelScope.launch {
      val earned = repository.recordQuizCompletion(score)
      onXpAwarded(earned)
    }
  }

  fun resetProgress() {
    viewModelScope.launch { repository.resetAllProgress() }
  }
}

@Composable
fun QuizAndBadgesScreen(
  viewModel: QuizViewModel,
  onNavigateToTrail: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val woodland = LocalWoodlandColors.current

  var showResetDialog by remember { mutableStateOf(false) }
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedOption by remember { mutableStateOf<Int?>(null) }
  var score by remember { mutableIntStateOf(0) }
  var quizFinished by remember { mutableStateOf(false) }
  var lastXpAwarded by remember { mutableIntStateOf(0) }

  val questions: List<QuizQuestion> = CurriculumCatalog.finalQuizQuestions

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle = "SFIDA FINALE & TROFEI",
        badgeText = "${state.stats.totalXp} XP · italiano",
      )

      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Sfida & Trofei del Bosco",
                  style = MaterialTheme.typography.headlineMedium,
                  color = BarkBrown,
                )
                Text(
                  text = "${state.rank.title} · ${state.stats.totalXp} XP",
                  style = MaterialTheme.typography.bodyMedium,
                  color = InkMuted,
                )
              }
              TextButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.testTag("reset_progress_button"),
              ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Azzera")
              }
            }
          }

          // Final 5-question quiz card
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.2.dp, woodland.acornGold),
              modifier = Modifier.fillMaxWidth(),
            ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = if (state.isQuizUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                  contentDescription = null,
                  tint = woodland.acornGold,
                )
                Text(
                  text = "MINI-QUIZ FINALE (5 DOMANDE)",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }

              if (!state.isQuizUnlocked) {
                val totalModules = CurriculumCatalog.lessons.size
                Text(
                  text =
                    "Completa tutte le $totalModules tappe del percorso per sbloccare la Sfida Finale del Bosco. Al momento sei a ${state.completedLessonsCount}/$totalModules tappe.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                  progress = { state.completedLessonsCount / totalModules.toFloat() },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                )
                Button(
                  onClick = onNavigateToTrail,
                  modifier = Modifier.fillMaxWidth().height(48.dp),
                  shape = RoundedCornerShape(999.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                  Text("Torna al Sentiero")
                }
              } else if (quizFinished) {
                Text(
                  text = "Sfida Completata: $score su ${questions.size}!",
                  style = MaterialTheme.typography.headlineSmall,
                  color = ForestGreen,
                )
                Text(
                  text =
                    if (score >= 4) "Straordinario! Sei un vero Custode della Quercia. Hai guadagnato +$lastXpAwarded XP!"
                    else "Ottimo allenamento! Ripassa le tappe o riprova per ottenere il badge Scoiattolo Maestro (+$lastXpAwarded XP).",
                  style = MaterialTheme.typography.bodyMedium,
                  color = BarkBrown,
                )
                Button(
                  onClick = {
                    currentIndex = 0
                    selectedOption = null
                    score = 0
                    quizFinished = false
                  },
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("replay_quiz_button"),
                  shape = RoundedCornerShape(999.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                  Text("Riprova il Quiz")
                }
              } else {
                val currentQ = questions[currentIndex]
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Domanda ${currentIndex + 1} di ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = currentQ.topicLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                LinearProgressIndicator(
                  progress = { (currentIndex + 1) / questions.size.toFloat() },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                )

                Text(
                  text = currentQ.question,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                currentQ.options.forEachIndexed { idx, opt ->
                  val answered = selectedOption != null
                  val isSelected = selectedOption == idx
                  val isCorrect = idx == currentQ.correctIndex
                  val bg =
                    when {
                      !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                      isCorrect -> MaterialTheme.colorScheme.primaryContainer
                      isSelected && !isCorrect -> woodland.inflationContainer
                      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border =
                      BorderStroke(
                        1.2.dp,
                        if (answered && isCorrect) MaterialTheme.colorScheme.primary else woodland.cardBorder,
                      ),
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !answered) {
                          selectedOption = idx
                          if (idx == currentQ.correctIndex) score++
                        }
                        .testTag("final_quiz_option_$idx"),
                  ) {
                    Row(
                      modifier = Modifier.padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                      )
                      if (answered && isCorrect) {
                        Icon(
                          imageVector = Icons.Filled.CheckCircle,
                          contentDescription = "Risposta esatta",
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                  }
                }

                AnimatedVisibility(visible = selectedOption != null) {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = woodland.metaphorBackground,
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Text(
                        text = currentQ.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                      )
                    }
                    Button(
                      onClick = {
                        if (currentIndex < questions.lastIndex) {
                          currentIndex++
                          selectedOption = null
                        } else {
                          quizFinished = true
                          viewModel.submitQuizScore(score) { xp -> lastXpAwarded = xp }
                        }
                      },
                      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("final_quiz_next"),
                      shape = RoundedCornerShape(14.dp),
                    ) {
                      Text(
                        text = if (currentIndex < questions.lastIndex) "Prossima Domanda" else "Vedi Risultato",
                      )
                    }
                  }
                }
              }
            }
          }
        }

        item {
          Text(
            text = "Icone Personaggio (XP & Emporio)",
            style = MaterialTheme.typography.headlineSmall,
            color = BarkBrown,
          )
        }

        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CurriculumCatalog.allAvatars.forEach { avatar ->
                val unlocked =
                  CurriculumCatalog.isAvatarUnlocked(
                    avatar = avatar,
                    totalXp = state.stats.totalXp,
                    ownedStoreAvatarIds = state.ownedStoreAvatarIds,
                  )
                val equipped = avatar.id == state.currentAvatar.id
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = if (equipped) MaterialTheme.colorScheme.primaryContainer else woodland.illustrationCanvas,
                  border =
                    BorderStroke(
                      width = if (equipped) 2.dp else 1.dp,
                      color = if (equipped) ForestGreen else woodland.cardBorder,
                    ),
                  modifier =
                    Modifier
                      .width(126.dp)
                      .clip(RoundedCornerShape(16.dp))
                      .clickable(enabled = unlocked) { viewModel.selectAvatar(avatar.id) },
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    Image(
                      painter = painterResource(id = avatarDrawableRes(avatar.id)),
                      contentDescription = avatar.title,
                      modifier = Modifier.size(62.dp).alpha(if (unlocked) 1f else 0.35f),
                      contentScale = ContentScale.Fit,
                    )
                    Text(
                      text = avatar.title,
                      style = MaterialTheme.typography.labelMedium,
                      color = BarkBrown,
                      maxLines = 1,
                    )
                    Text(
                      text =
                        when {
                          equipped -> "In uso"
                          unlocked -> "Tocca per usare"
                          avatar.isStoreExclusive -> "Emporio · ${avatar.priceCoins} G"
                          else -> "${avatar.requiredXp} XP"
                        },
                      style = MonoMetricMedium,
                      color = if (equipped) ForestGreen else InkMuted,
                    )
                  }
                }
              }
            }
          }
        }

        item {
          Text(
            text = "Trofei del Bosco",
            style = MaterialTheme.typography.headlineSmall,
            color = BarkBrown,
          )
        }

        items(state.badges, key = { it.id }) { badge ->
          BadgeCard(badge = badge)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Azzerare i progressi?") },
      text = {
        Text("Tutte le tappe torneranno all'inizio e i punti XP locali verranno azzerati.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showResetDialog = false
            currentIndex = 0
            selectedOption = null
            score = 0
            quizFinished = false
            viewModel.resetProgress()
          },
        ) {
          Text("Azzera")
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showResetDialog = false }) { Text("Annulla") }
      },
    )
  }
}

@Composable
private fun BadgeCard(badge: WoodlandBadge) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(18.dp),
    color =
      if (badge.isUnlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border =
      BorderStroke(
        1.2.dp,
        if (badge.isUnlocked) MaterialTheme.colorScheme.primary else woodland.cardBorder,
      ),
    modifier = Modifier.fillMaxWidth().alpha(if (badge.isUnlocked) 1f else 0.72f),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = if (badge.isUnlocked) woodland.acornGold else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (badge.isUnlocked) Icons.Filled.WorkspacePremium else Icons.Filled.Lock,
            contentDescription = badge.title,
            tint = if (badge.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = badge.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = badge.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = if (badge.isUnlocked) "Sbloccato!" else badge.requiredCondition,
          style = MonoMetricMedium,
          color = if (badge.isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
