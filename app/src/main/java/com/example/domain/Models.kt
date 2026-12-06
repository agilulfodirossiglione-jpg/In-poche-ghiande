package com.example.domain

enum class MiniGameType {
  GDP_BASKET,
  GDP_PPA_PER_CAPITA,
  LOG_SCALE_EXPLORER,
  INFLATION_THERMOSTAT,
  ECB_RATES_TRANSMISSION,
  INTEREST_ACORN_SIMULATOR,
  EXCHANGE_BALANCE_SCALE,
  CAGR_ROLLER_COASTER,
  BTP_PRICE_YIELD_SEESAW,
  BLACKROCK_ETF_ALLOCATOR,
  PMI_INDICATORS_GAUGE,
  STATISTICAL_SURVEY_BUILDER,
  FORECAST_CONFIDENCE_CONE,
}

enum class TrailNodeStatus {
  COMPLETED,
  ACTIVE,
  LOCKED,
}

data class EconomicIndicator(
  val name: String,
  val shortCode: String,
  val description: String,
)

data class ScaleComparisonRow(
  val feature: String,
  val linearDesc: String,
  val logDesc: String,
)

data class CheckpointQuestion(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val feedbackCorrect: String,
  val feedbackIncorrect: String,
)

data class LessonModule(
  val id: Int,
  val number: Int,
  val unitNumber: Int,
  val unitTitle: String,
  val shortTitle: String,
  val fullTitle: String,
  val subtitle: String,
  val badgeName: String,
  val xpReward: Int,
  val squirrelStory: String,
  val realMechanisms: String,
  val evidenceAndFoundations: String,
  val concreteImpact: String,
  val goldenRule: String,
  val visualDescription: String,
  val miniGameTitle: String,
  val miniGameHint: String,
  val miniGameType: MiniGameType,
  val checkpoint: CheckpointQuestion,
  val podcastAudioResId: Int? = null,
)

data class TrailLessonNode(
  val module: LessonModule,
  val status: TrailNodeStatus,
  val miniGameExplored: Boolean,
  val earnedXp: Int,
)

data class QuizQuestion(
  val id: Int,
  val topicLabel: String,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

data class WoodlandBadge(
  val id: String,
  val title: String,
  val subtitle: String,
  val requiredCondition: String,
  val isUnlocked: Boolean,
)

data class WoodlandRank(
  val title: String,
  val minXp: Int,
  val nextRankXp: Int?,
)

data class CharacterAvatar(
  val id: Int,
  val title: String,
  val subtitle: String,
  val requiredXp: Int,
  val priceCoins: Int = 0,
  val isStoreExclusive: Boolean = false,
)

data class GlossaryTerm(
  val id: String,
  val term: String,
  val shortTag: String,
  val unitNumber: Int,
  val definition: String,
  val squirrelAnalogy: String? = null,
  val example: String? = null,
)

