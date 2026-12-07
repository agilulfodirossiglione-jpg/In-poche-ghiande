package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.data.ProgressRepository
import com.example.domain.CurriculumCatalog
import com.example.domain.LessonModule
import com.example.domain.TrailLessonNode
import com.example.domain.TrailNodeStatus
import com.example.habits.HabitState
import com.example.habits.HabitStore
import com.example.ui.components.AudioSection
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.components.LessonAudioPlayerBar
import com.example.ui.components.LessonInteractiveCard
import com.example.ui.components.LessonVisualHeader
import com.example.ui.components.rememberLessonAudioController
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import com.example.ui.theme.TerracottaCopper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LessonDetailUiState(
  val module: LessonModule = CurriculumCatalog.lessons.first(),
  val allNodes: List<TrailLessonNode> = emptyList(),
  val isCompleted: Boolean = false,
  val miniGameExplored: Boolean = false,
  val earnedXp: Int = 0,
  val hasNextLesson: Boolean = true,
  val isCurrentLessonLocked: Boolean = false,
  val nextLessonIsLockedUnit5: Boolean = false,
  val extraUnitUnlocked: Boolean = false,
  val extraUnitRequiredXp: Int = 500,
  val extraUnitCostCoins: Int = 50,
  val totalXp: Int = 0,
  val acornCoins: Int = 0,
)

class LessonViewModel(
  private val repository: ProgressRepository,
  habitStore: HabitStore? = null,
) : ViewModel() {
  private val selectedLessonId = MutableStateFlow(1)
  private val habitFlow: StateFlow<HabitState> = habitStore?.state ?: MutableStateFlow(HabitState())

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  val uiState: StateFlow<LessonDetailUiState> =
    selectedLessonId
      .flatMapLatest { id ->
        combine(
          repository.observeLessonStatus(id),
          repository.trailNodes,
          repository.userStats,
          habitFlow,
        ) { node, allNodes, stats, habits ->
          val module =
            node?.module
              ?: CurriculumCatalog.lessons.firstOrNull { it.id == id }
              ?: CurriculumCatalog.lessons.first()
          val nextModule = CurriculumCatalog.lessons.firstOrNull { it.id == module.id + 1 }
          val isCurrentLocked =
            when {
              module.unitNumber == 5 && !habits.extraUnitUnlocked -> true
              node != null -> node.status == TrailNodeStatus.LOCKED
              else -> false
            }
          val nextIsLockedUnit5 =
            nextModule?.unitNumber == 5 && !habits.extraUnitUnlocked
          LessonDetailUiState(
            module = module,
            allNodes = allNodes,
            isCompleted = node?.status == TrailNodeStatus.COMPLETED,
            miniGameExplored = node?.miniGameExplored == true,
            earnedXp = node?.earnedXp ?: 0,
            hasNextLesson = nextModule != null,
            isCurrentLessonLocked = isCurrentLocked,
            nextLessonIsLockedUnit5 = nextIsLockedUnit5,
            extraUnitUnlocked = habits.extraUnitUnlocked,
            extraUnitRequiredXp = habits.extraUnitRequiredXp,
            extraUnitCostCoins = habits.extraUnitCostCoins,
            totalXp = stats.totalXp,
            acornCoins = habits.acornCoins,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LessonDetailUiState(),
      )

  fun loadLesson(lessonId: Int) {
    if (selectedLessonId.value != lessonId) {
      selectedLessonId.value = lessonId
    }
  }

  fun onMiniGameInteracted(lessonId: Int) {
    viewModelScope.launch { repository.markMiniGameExplored(lessonId) }
  }

  fun onCheckpointPassed(lessonId: Int) {
    viewModelScope.launch { repository.markLessonCompleted(lessonId) }
  }
}

@Composable
fun LessonDetailScreen(
  lessonId: Int,
  viewModel: LessonViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToLesson: (Int) -> Unit,
  onNavigateToFinalQuiz: () -> Unit,
  onNavigateToEmporio: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  viewModel.loadLesson(lessonId)
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val module = state.module
  val woodland = LocalWoodlandColors.current
  val audioController = rememberLessonAudioController()

  LaunchedEffect(lessonId, module.podcastAudioResId, state.isCurrentLessonLocked) {
    audioController.stop()
    if (!state.isCurrentLessonLocked) {
      audioController.preparePodcastIfAvailable(module)
    }
  }

  var selectedAnswerIdx by remember(lessonId) { mutableStateOf<Int?>(null) }
  val isAnsweredCorrect = selectedAnswerIdx == module.checkpoint.correctIndex

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle = "DIECI MODULI, ZERO GERGO",
        badgeText = "${CurriculumCatalog.lessons.size} moduli · italiano",
      )

      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        val isWideLayout = maxWidth >= 680.dp

        LazyColumn(
          modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          // Back link ("← TUTTI I MODULI") + Module Pill Bar matching reference screenshot
          item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onNavigateBack)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .testTag("lesson_back_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Torna a tutti i moduli",
                  tint = InkMuted,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "TUTTI I MODULI",
                  style = MaterialTheme.typography.labelSmall,
                  color = InkMuted,
                )
              }

              // Horizontal module selector pills (01 .. 08)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                state.allNodes.forEach { node ->
                  val isCurrent = node.module.id == module.id
                  val isLocked = node.status == TrailNodeStatus.LOCKED
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color =
                      when {
                        isCurrent -> ForestGreen
                        else -> MaterialTheme.colorScheme.surface
                      },
                    border =
                      if (isCurrent) null
                      else BorderStroke(1.dp, woodland.cardBorder),
                    modifier =
                      Modifier.clip(RoundedCornerShape(999.dp))
                        .clickable(enabled = !isLocked) {
                          if (!isCurrent) onNavigateToLesson(node.module.id)
                        }
                        .testTag("pill_module_${node.module.id}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      if (isLocked) {
                        Icon(
                          imageVector = Icons.Filled.Lock,
                          contentDescription = null,
                          tint = InkMuted,
                          modifier = Modifier.size(12.dp),
                        )
                      }
                      Text(
                        text = "${"%02d".format(node.module.number)} ${node.module.shortTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color =
                          when {
                            isCurrent -> Color.White
                            isLocked -> InkMuted.copy(alpha = 0.6f)
                            else -> BarkBrown
                          },
                      )
                    }
                  }
                }
              }
            }
          }

          // Hero Editorial Section: if locked, show Emporio/trail gate instead of lesson content
          if (state.isCurrentLessonLocked) {
            item {
              LockedLessonGateCard(
                module = module,
                needsEmporioUnlock = module.unitNumber == 5 && !state.extraUnitUnlocked,
                totalXp = state.totalXp,
                requiredXp = state.extraUnitRequiredXp,
                acornCoins = state.acornCoins,
                requiredCoins = state.extraUnitCostCoins,
                onNavigateToEmporio = onNavigateToEmporio,
                onNavigateBack = onNavigateBack,
              )
            }
          } else {
          // Hero Editorial Section: 2-column on wide screens, stacked on phones
          item {
            if (isWideLayout) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Column(
                  modifier = Modifier.weight(1.05f),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  ModuleTitleBlock(module = module)
                  Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                  )
                }
                Box(modifier = Modifier.weight(0.95f).padding(top = 4.dp)) {
                  LessonVisualHeader(
                    miniGameType = module.miniGameType,
                    caption = module.visualDescription,
                    moduleId = module.id,
                  )
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ModuleTitleBlock(module = module)
                Text(
                  text = module.subtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = InkMuted,
                )
                LessonVisualHeader(
                  miniGameType = module.miniGameType,
                  caption = module.visualDescription,
                  moduleId = module.id,
                )
              }
            }
          }

          // Audio player bar (native offline TTS)
          item {
            LessonAudioPlayerBar(
              controller = audioController,
              module = module,
            )
          }

          // PARTE 1: La spiegazione con scoiattoli e ghiande
          item {
            SquirrelStoryCard(
              story = module.squirrelStory,
              showInlineAudio = module.podcastAudioResId == null,
              isPlaying = audioController.activeSection == AudioSection.PART_1_STORY,
              isAudioReady = audioController.isReady,
              onToggleAudio = { audioController.toggleSection(AudioSection.PART_1_STORY, module) },
            )
          }

          // PARTE 2: Come funziona nell'economia reale (Meccanismi, Prove, Impatto)
          item {
            RealEconomySectionCard(
              module = module,
              showInlineAudio = module.podcastAudioResId == null,
              isPlaying = audioController.activeSection == AudioSection.PART_2_REAL,
              isAudioReady = audioController.isReady,
              onToggleAudio = { audioController.toggleSection(AudioSection.PART_2_REAL, module) },
            )
          }

          // REGOLA D'ORO
          item {
            EditorialCalloutCard(
              badge = "REGOLA D'ORO",
              icon = Icons.Filled.Star,
              body = module.goldenRule,
              containerColor = woodland.goldenRuleBackground,
              borderColor = ForestGreen.copy(alpha = 0.5f),
              accentColor = ForestGreen,
            )
          }

          // Interactive UI Component tailored to this lesson
          item {
            LessonInteractiveCard(
              miniGameType = module.miniGameType,
              title = module.miniGameTitle,
              hint = module.miniGameHint,
              isExplored = state.miniGameExplored,
              onFirstInteraction = { viewModel.onMiniGameInteracted(module.id) },
            )
          }

          // VERIFICA RAPIDA (Checkpoint to unlock next stage)
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.2.dp, ForestGreen.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  text = "VERIFICA RAPIDA • SBLOCCA IL MODULO SUCCESSIVO (+${module.xpReward} XP)",
                  style = MaterialTheme.typography.labelSmall,
                  color = ForestGreen,
                )
                Text(
                  text = module.checkpoint.question,
                  style = MaterialTheme.typography.titleMedium,
                  color = BarkBrown,
                )

                module.checkpoint.options.forEachIndexed { idx, optionText ->
                  val isSelected = selectedAnswerIdx == idx
                  val isCorrectOption = idx == module.checkpoint.correctIndex
                  val bg =
                    when {
                      selectedAnswerIdx == null -> MaterialTheme.colorScheme.background
                      isSelected && isCorrectOption -> MaterialTheme.colorScheme.primaryContainer
                      isSelected && !isCorrectOption -> woodland.inflationContainer
                      else -> MaterialTheme.colorScheme.background
                    }
                  val border =
                    when {
                      isSelected && isCorrectOption -> ForestGreen
                      isSelected && !isCorrectOption -> woodland.inflationAccent
                      else -> woodland.cardBorder
                    }

                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier =
                      Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                          selectedAnswerIdx = idx
                          if (idx == module.checkpoint.correctIndex) {
                            viewModel.onCheckpointPassed(module.id)
                          }
                        }
                        .testTag("checkpoint_option_$idx"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                      )
                      if (isSelected && isCorrectOption) {
                        Icon(
                          imageVector = Icons.Filled.CheckCircle,
                          contentDescription = "Risposta corretta",
                          tint = ForestGreen,
                        )
                      }
                    }
                  }
                }

                AnimatedVisibility(visible = selectedAnswerIdx != null) {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color =
                      if (isAnsweredCorrect) MaterialTheme.colorScheme.primaryContainer
                      else woodland.inflationContainer,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text =
                        if (isAnsweredCorrect) module.checkpoint.feedbackCorrect
                        else module.checkpoint.feedbackIncorrect,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(12.dp),
                    )
                  }
                }

                AnimatedVisibility(visible = state.isCompleted || isAnsweredCorrect) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    OutlinedButton(
                      onClick = onNavigateBack,
                      modifier = Modifier.weight(1f).height(48.dp),
                      shape = RoundedCornerShape(999.dp),
                    ) {
                      Text("Percorso")
                    }
                    Button(
                      onClick = {
                        when {
                          state.nextLessonIsLockedUnit5 -> onNavigateToEmporio()
                          state.hasNextLesson -> onNavigateToLesson(module.id + 1)
                          else -> onNavigateToFinalQuiz()
                        }
                      },
                      modifier = Modifier.weight(1.4f).height(48.dp).testTag("next_lesson_button"),
                      shape = RoundedCornerShape(999.dp),
                      colors =
                        ButtonDefaults.buttonColors(
                          containerColor =
                            if (state.nextLessonIsLockedUnit5) TerracottaCopper else ForestGreen
                        ),
                    ) {
                      if (state.nextLessonIsLockedUnit5) {
                        Icon(
                          imageVector = Icons.Filled.Storefront,
                          contentDescription = null,
                          modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sblocca Unità 5")
                      } else {
                        Text(
                          text =
                            if (state.hasNextLesson) "Modulo ${"%02d".format(module.id + 1)}"
                            else "Sfida Finale",
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                          contentDescription = null,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
          }

          item { Spacer(modifier = Modifier.height(20.dp)) }
        }
      }
    }
  }
}

@Composable
private fun ModuleTitleBlock(module: LessonModule) {
  val woodland = LocalWoodlandColors.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = woodland.metaphorBackground,
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "%02d".format(module.number),
            style = MonoMetricMedium,
            color = BarkBrown,
          )
        }
      }
      Text(
        text = module.shortTitle.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = InkMuted,
      )
    }

    Text(
      text = module.fullTitle,
      style = MaterialTheme.typography.displaySmall,
      color = BarkBrown,
    )
  }
}

@Composable
private fun SquirrelStoryCard(
  story: String,
  showInlineAudio: Boolean,
  isPlaying: Boolean,
  isAudioReady: Boolean,
  onToggleAudio: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = woodland.metaphorBackground,
    border = BorderStroke(1.dp, woodland.metaphorBorder.copy(alpha = 0.7f)),
    modifier = Modifier.fillMaxWidth().testTag("lesson_part1_card"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Filled.AutoStories,
            contentDescription = null,
            tint = BarkBrown,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "PARTE 1 · LA SPIEGAZIONE CON SCOIATTOLI E GHIANDE",
            style = MaterialTheme.typography.labelSmall,
            color = BarkBrown,
          )
        }
        if (showInlineAudio) {
          InlineAudioPill(
            isPlaying = isPlaying,
            enabled = isAudioReady,
            onClick = onToggleAudio,
            testTag = "inline_audio_part1",
          )
        }
      }
      FormattedSectionContent(
        raw = story,
        isStory = true,
        headingAccentColor = TerracottaCopper,
        bodyColor = BarkBrown,
      )
    }
  }
}

@Composable
private fun InlineAudioPill(
  isPlaying: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = if (isPlaying) ForestGreen else MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, if (isPlaying) ForestGreen else woodland.cardBorder),
    modifier =
      Modifier
        .height(48.dp)
        .clip(RoundedCornerShape(999.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
        contentDescription = if (isPlaying) "Ferma lettura" else "Ascolta sezione",
        tint = if (isPlaying) Color.White else ForestGreen,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = if (isPlaying) "Ferma" else "Ascolta",
        style = MaterialTheme.typography.labelMedium,
        color = if (isPlaying) Color.White else BarkBrown,
      )
    }
  }
}

@Composable
private fun EditorialCalloutCard(
  badge: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  body: String,
  containerColor: Color,
  borderColor: Color,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
        )
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun RealEconomySectionCard(
  module: LessonModule,
  showInlineAudio: Boolean,
  isPlaying: Boolean,
  isAudioReady: Boolean,
  onToggleAudio: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("lesson_part2_card"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Filled.AccountBalance,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "PARTE 2 · COME FUNZIONA NELL'ECONOMIA REALE",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
          )
        }
        if (showInlineAudio) {
          InlineAudioPill(
            isPlaying = isPlaying,
            enabled = isAudioReady,
            onClick = onToggleAudio,
            testTag = "inline_audio_part2",
          )
        }
      }

      RealEconomySubBlock(
        title = "1. I meccanismi reali",
        body = module.realMechanisms,
        accentColor = BarkBrown,
      )

      HorizontalDivider(color = woodland.cardBorder.copy(alpha = 0.7f))

      RealEconomySubBlock(
        title = "2. Le prove e i fondamenti",
        body = module.evidenceAndFoundations,
        accentColor = woodland.forecastBlue,
      )

      HorizontalDivider(color = woodland.cardBorder.copy(alpha = 0.7f))

      RealEconomySubBlock(
        title = "3. L'impatto concreto",
        body = module.concreteImpact,
        accentColor = ForestGreen,
      )

      if (module.id == 3) {
        HorizontalDivider(color = woodland.cardBorder.copy(alpha = 0.7f))
        Text(
          text = "Confronto rapido: Scala Lineare vs Scala Logaritmica",
          style = MaterialTheme.typography.titleSmall,
          color = ForestGreen,
        )
        CurriculumCatalog.scaleComparisonRows.forEach { row ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(row.feature, style = MaterialTheme.typography.labelLarge, color = BarkBrown)
              Text("• Lineare: ${row.linearDesc}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
              Text("• Logaritmica: ${row.logDesc}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RealEconomySubBlock(
  title: String,
  body: String,
  accentColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = accentColor,
    )
    FormattedSectionContent(
      raw = body,
      isStory = false,
      headingAccentColor = accentColor,
      bodyColor = MaterialTheme.colorScheme.onSurface,
    )
  }
}

private sealed interface CopySegment {
  data class ParagraphTitle(val title: String) : CopySegment
  data class Formula(val expression: String) : CopySegment
  data class Body(val text: String) : CopySegment
}

private fun splitFormattedSegments(raw: String): List<CopySegment> {
  val segments = mutableListOf<CopySegment>()
  val blocks = raw.split("\n\n")
  for (block in blocks) {
    val lines = block.split("\n")
    val bodyBuffer = mutableListOf<String>()
    fun flushBody() {
      if (bodyBuffer.isNotEmpty()) {
        segments.add(CopySegment.Body(bodyBuffer.joinToString("\n")))
        bodyBuffer.clear()
      }
    }
    for (line in lines) {
      val trimmed = line.trim()
      if (trimmed.isEmpty()) continue
      val isStandaloneTitle =
        trimmed.startsWith("**") &&
          trimmed.endsWith("**") &&
          trimmed.length > 4 &&
          trimmed.indexOf("**", 2) == trimmed.length - 2
      val isFormula =
        trimmed.startsWith("Y = ") ||
          trimmed.startsWith("log(") ||
          trimmed.startsWith("V_t = ") ||
          trimmed.startsWith("r_reale = ") ||
          trimmed.startsWith("CAGR = ")
      when {
        isStandaloneTitle -> {
          flushBody()
          segments.add(CopySegment.ParagraphTitle(trimmed.removePrefix("**").removeSuffix("**")))
        }
        isFormula -> {
          flushBody()
          segments.add(CopySegment.Formula(trimmed))
        }
        else -> bodyBuffer.add(line)
      }
    }
    flushBody()
  }
  return segments
}

@Composable
private fun FormattedSectionContent(
  raw: String,
  isStory: Boolean,
  headingAccentColor: Color,
  bodyColor: Color,
) {
  val woodland = LocalWoodlandColors.current
  val segments = remember(raw) { splitFormattedSegments(raw) }
  Column(verticalArrangement = Arrangement.spacedBy(if (isStory) 8.dp else 7.dp)) {
    segments.forEachIndexed { index, segment ->
      when (segment) {
        is CopySegment.ParagraphTitle -> {
          if (index > 0) {
            Spacer(modifier = Modifier.height(if (isStory) 4.dp else 3.dp))
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Box(
              modifier =
                Modifier
                  .width(3.5.dp)
                  .height(if (isStory) 18.dp else 16.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(headingAccentColor)
            )
            Text(
              text = segment.title,
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FrauncesFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = if (isStory) 17.sp else 15.5.sp,
                  lineHeight = if (isStory) 23.sp else 21.sp,
                ),
              color = BarkBrown,
            )
          }
        }
        is CopySegment.Formula -> {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isStory) MaterialTheme.colorScheme.surface else ParchmentTonal,
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = segment.expression,
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.5.sp,
                ),
              color = ForestGreen,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
          }
        }
        is CopySegment.Body -> {
          Text(
            text = remember(segment.text) { parseFormattedCopy(segment.text) },
            style = if (isStory) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            color = bodyColor,
          )
        }
      }
    }
  }
}

private fun parseFormattedCopy(raw: String): AnnotatedString =
  buildAnnotatedString {
    var i = 0
    while (i < raw.length) {
      if (raw.startsWith("**", i)) {
        val end = raw.indexOf("**", i + 2)
        if (end != -1) {
          withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            append(raw.substring(i + 2, end))
          }
          i = end + 2
          continue
        }
      } else if (raw[i] == '*') {
        val end = raw.indexOf('*', i + 1)
        if (end != -1 && !raw.substring(i + 1, end).contains('\n')) {
          withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
            append(raw.substring(i + 1, end))
          }
          i = end + 1
          continue
        }
      }
      append(raw[i])
      i++
    }
  }

@Composable
private fun LockedLessonGateCard(
  module: LessonModule,
  needsEmporioUnlock: Boolean,
  totalXp: Int,
  requiredXp: Int,
  acornCoins: Int,
  requiredCoins: Int,
  onNavigateToEmporio: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("locked_lesson_gate_card"),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = ParchmentTonal,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Modulo bloccato",
            tint = TerracottaCopper,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      Text(
        text =
          if (needsEmporioUnlock) "Unità 5 · Il Bosco dei Rischi bloccata"
          else "Modulo ${"%02d".format(module.number)} bloccato",
        style = MaterialTheme.typography.titleLarge,
        color = BarkBrown,
      )

      Text(
        text =
          if (needsEmporioUnlock) {
            "Per accedere al Modulo ${"%02d".format(module.number)} (${module.fullTitle}) e a tutta l'Unità 5 devi prima acquistarla nell'Emporio con $requiredXp XP ($totalXp/$requiredXp) e $requiredCoins Ghiande d'Oro ($acornCoins/$requiredCoins)."
          } else {
            "Completa prima i moduli precedenti del sentiero per sbloccare questa lezione."
          },
        style = MaterialTheme.typography.bodyMedium,
        color = InkMuted,
      )

      if (needsEmporioUnlock) {
        Button(
          onClick = onNavigateToEmporio,
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("locked_gate_emporio_button"),
          shape = RoundedCornerShape(999.dp),
          colors = ButtonDefaults.buttonColors(containerColor = TerracottaCopper),
        ) {
          Icon(
            imageVector = Icons.Filled.Storefront,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Vai all'Emporio per sbloccare")
        }
      }

      OutlinedButton(
        onClick = onNavigateBack,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(999.dp),
      ) {
        Text("Torna al Percorso")
      }
    }
  }
}

