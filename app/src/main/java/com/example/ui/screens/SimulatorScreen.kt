package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.CurriculumCatalog
import com.example.domain.FinancialMathEngine
import com.example.ui.components.CagrComparisonChart
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.components.InPocheGhiandeSimulatorWidget
import com.example.ui.components.LabeledSlider
import com.example.ui.components.MetricBadge
import com.example.ui.components.TwoEconomiesScaleChart
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

enum class SimulatorMode {
  COMPOUND_AND_INFLATION,
  CAGR,
  LOG_SCALE,
}

data class SimulatorUiState(
  val mode: SimulatorMode = SimulatorMode.COMPOUND_AND_INFLATION,
  val initialAcorns: Int = 200,
  val interestRatePct: Float = 7.0f,
  val inflationRatePct: Float = 2.5f,
  val horizonYears: Int = 15,
  val showSimpleComparison: Boolean = true,
  val showRealPurchasingPower: Boolean = true,
  val cagrReturns: List<Float> = listOf(-15f, 22f, 18f, -5f, 24f),
  val bigEconomyGrowthPct: Float = 3.5f,
  val smallEconomyGrowthPct: Float = 7.5f,
  val scaleUseLog: Boolean = true,
)

class SimulatorViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(SimulatorUiState())
  val uiState: StateFlow<SimulatorUiState> = _uiState.asStateFlow()

  fun setMode(mode: SimulatorMode) = _uiState.update { it.copy(mode = mode) }
  fun setInitialAcorns(v: Int) = _uiState.update { it.copy(initialAcorns = v) }
  fun setInterestRate(v: Float) = _uiState.update { it.copy(interestRatePct = v) }
  fun setInflationRate(v: Float) = _uiState.update { it.copy(inflationRatePct = v) }
  fun setHorizonYears(v: Int) = _uiState.update { it.copy(horizonYears = v) }
  fun setShowSimple(v: Boolean) = _uiState.update { it.copy(showSimpleComparison = v) }
  fun setShowReal(v: Boolean) = _uiState.update { it.copy(showRealPurchasingPower = v) }
  fun setBigEconomyRate(v: Float) = _uiState.update { it.copy(bigEconomyGrowthPct = v) }
  fun setSmallEconomyRate(v: Float) = _uiState.update { it.copy(smallEconomyGrowthPct = v) }
  fun setScaleUseLog(v: Boolean) = _uiState.update { it.copy(scaleUseLog = v) }

  fun applyInterestPreset(acorns: Int, interest: Float, inflation: Float, years: Int) {
    _uiState.update {
      it.copy(
        initialAcorns = acorns,
        interestRatePct = interest,
        inflationRatePct = inflation,
        horizonYears = years,
      )
    }
  }

  fun updateCagrYear(index: Int, value: Float) {
    _uiState.update { state ->
      val updated = state.cagrReturns.toMutableList()
      if (index in updated.indices) updated[index] = value
      state.copy(cagrReturns = updated)
    }
  }

  fun applyCagrPreset(returns: List<Float>) {
    _uiState.update { it.copy(cagrReturns = returns) }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorScreen(
  viewModel: SimulatorViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val woodland = LocalWoodlandColors.current

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle = "LABORATORIO INTERATTIVO",
        badgeText = "10–20 anni · CAGR · Log",
      )

      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Simulatore In Poche Ghiande",
                style = MaterialTheme.typography.headlineMedium,
                color = BarkBrown,
              )
              Text(
                text = "Esplora visivamente interesse composto, inflazione, CAGR e scala logaritmica.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
              )
            }
          }

        item {
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
              selected = state.mode == SimulatorMode.COMPOUND_AND_INFLATION,
              onClick = { viewModel.setMode(SimulatorMode.COMPOUND_AND_INFLATION) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
              modifier = Modifier.testTag("sim_mode_compound"),
            ) {
              Text("Composto")
            }
            SegmentedButton(
              selected = state.mode == SimulatorMode.CAGR,
              onClick = { viewModel.setMode(SimulatorMode.CAGR) },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
              modifier = Modifier.testTag("sim_mode_cagr"),
            ) {
              Text("CAGR")
            }
            SegmentedButton(
              selected = state.mode == SimulatorMode.LOG_SCALE,
              onClick = { viewModel.setMode(SimulatorMode.LOG_SCALE) },
              shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
              modifier = Modifier.testTag("sim_mode_log"),
            ) {
              Text("Scala Log")
            }
          }
        }

        when (state.mode) {
          SimulatorMode.COMPOUND_AND_INFLATION -> {
            item {
              val netBeatsInflation = state.interestRatePct >= state.inflationRatePct
              SimulatorStoryBanner(
                primaryImageRes =
                  if (netBeatsInflation) R.drawable.img_mod_8_btp
                  else R.drawable.img_mod_4_inflation,
                secondaryImageRes = R.drawable.img_mod_1_oak,
                title =
                  if (netBeatsInflation) "La Quercia premia la pazienza"
                  else "Attento al topolino dell'inflazione!",
                subtitle =
                  if (netBeatsInflation)
                    "L'interesse composto supera i prezzi e fa crescere la scorta su ${state.horizonYears} anni."
                  else
                    "L'inflazione (${String.format("%.1f%%", state.inflationRatePct)}) rosicchia il potere d'acquisto reale.",
              )
            }

            item {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                FilterChip(
                  selected = false,
                  onClick = { viewModel.applyInterestPreset(200, 3.5f, 2.0f, 10) },
                  label = { Text("BTP Prudente (10a)") },
                )
                FilterChip(
                  selected = false,
                  onClick = { viewModel.applyInterestPreset(250, 8.0f, 2.0f, 20) },
                  label = { Text("Palla di Neve 8% (20a)") },
                )
                FilterChip(
                  selected = false,
                  onClick = { viewModel.applyInterestPreset(300, 2.0f, 7.5f, 15) },
                  label = { Text("Topolino Aggressivo") },
                )
              }
            }

            item {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                InPocheGhiandeSimulatorWidget(
                  initialAcorns = state.initialAcorns,
                  onInitialAcornsChange = viewModel::setInitialAcorns,
                  interestRatePct = state.interestRatePct,
                  onInterestRateChange = viewModel::setInterestRate,
                  inflationRatePct = state.inflationRatePct,
                  onInflationRateChange = viewModel::setInflationRate,
                  horizonYears = state.horizonYears,
                  onHorizonYearsChange = viewModel::setHorizonYears,
                  showSimpleComparison = state.showSimpleComparison,
                  onToggleSimpleComparison = viewModel::setShowSimple,
                  showRealPurchasingPower = state.showRealPurchasingPower,
                  onToggleRealPurchasingPower = viewModel::setShowReal,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          }

          SimulatorMode.CAGR -> {
            item {
              SimulatorStoryBanner(
                primaryImageRes = R.drawable.img_mod_7_cagr,
                secondaryImageRes = R.drawable.img_mod_12_forecast,
                title = "Livellare le montagne russe",
                subtitle =
                  "Il CAGR trasforma anni di raccolti altalenanti in un unico tasso annuo composto.",
              )
            }

            item {
              val (cagrPct, points) =
                remember(state.cagrReturns) {
                  FinancialMathEngine.simulateCagrSeries(
                    initialValue = 100.0,
                    yearlyReturnsPct = state.cagrReturns.map { it.toDouble() },
                  )
                }

              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  FilterChip(
                    selected = false,
                    onClick = { viewModel.applyCagrPreset(listOf(-15f, 22f, 18f, -5f, 24f)) },
                    label = { Text("Montagne Russe") },
                  )
                  FilterChip(
                    selected = false,
                    onClick = { viewModel.applyCagrPreset(listOf(-35f, 35f, 20f, 12f, 15f)) },
                    label = { Text("Shock & Rimbalzo") },
                  )
                  FilterChip(
                    selected = false,
                    onClick = { viewModel.applyCagrPreset(listOf(7f, 8f, 6f, 7f, 8f)) },
                    label = { Text("Bosco Costante") },
                  )
                }

                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, woodland.cardBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      MetricBadge(
                        label = "CAGR Annuo Liscio",
                        value = String.format("%.2f%%", cagrPct),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                      )
                      MetricBadge(
                        label = "Da 100 gh. a...",
                        value = "${points.last().actualValue.roundToInt()} gh.",
                        containerColor = woodland.metaphorBackground,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                      )
                    }

                    CagrComparisonChart(points = points)

                    state.cagrReturns.forEachIndexed { idx, value ->
                      LabeledSlider(
                        label = "Rendimento Anno ${idx + 1}",
                        valueLabel = "${value.roundToInt()}%",
                        value = value,
                        valueRange = -45f..50f,
                        testTag = "sim_cagr_year_$idx",
                        onValueChange = { viewModel.updateCagrYear(idx, it.roundToInt().toFloat()) },
                      )
                    }
                  }
                }
              }
            }
          }

          SimulatorMode.LOG_SCALE -> {
            item {
              SimulatorStoryBanner(
                primaryImageRes = R.drawable.img_mod_3_log,
                secondaryImageRes = R.drawable.img_mod_2_ppa,
                title = "Scala Lineare vs Scala Logaritmica",
                subtitle =
                  "Confronta il PIL di un gigante e di un piccolo bosco: in scala logaritmica contano le velocità %.",
              )
            }

            item {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                      selected = !state.scaleUseLog,
                      onClick = { viewModel.setScaleUseLog(false) },
                      label = { Text("Scala Lineare (Additiva)") },
                      modifier = Modifier.testTag("sim_scale_linear"),
                    )
                    FilterChip(
                      selected = state.scaleUseLog,
                      onClick = { viewModel.setScaleUseLog(true) },
                      label = { Text("Scala Log (Moltiplicativa)") },
                      modifier = Modifier.testTag("sim_scale_log"),
                    )
                  }

                  TwoEconomiesScaleChart(
                    bigInitial = 10000.0,
                    bigRatePct = state.bigEconomyGrowthPct.toDouble(),
                    smallInitial = 200.0,
                    smallRatePct = state.smallEconomyGrowthPct.toDouble(),
                    years = 20,
                    useLogScale = state.scaleUseLog,
                  )

                  LabeledSlider(
                    label = "Crescita Grande Quercia (10.000 gh.)",
                    valueLabel = String.format("%.1f%% / anno", state.bigEconomyGrowthPct),
                    value = state.bigEconomyGrowthPct,
                    valueRange = 0.5f..12f,
                    testTag = "sim_big_economy_slider",
                    onValueChange = { viewModel.setBigEconomyRate((it * 2f).roundToInt() / 2f) },
                  )

                  LabeledSlider(
                    label = "Crescita Boschetto Emergente (200 gh.)",
                    valueLabel = String.format("%.1f%% / anno", state.smallEconomyGrowthPct),
                    value = state.smallEconomyGrowthPct,
                    valueRange = 0.5f..12f,
                    accentColor = woodland.terracottaAccent,
                    testTag = "sim_small_economy_slider",
                    onValueChange = { viewModel.setSmallEconomyRate((it * 2f).roundToInt() / 2f) },
                  )

                  Text(
                    text = "Confronto rapido: Additiva (+10) vs Moltiplicativa (×10)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  CurriculumCatalog.scaleComparisonRows.forEach { row ->
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                      ) {
                        Text(
                          text = row.feature,
                          style = MaterialTheme.typography.labelLarge,
                          color = MaterialTheme.colorScheme.primary,
                        )
                        Text("Lineare: ${row.linearDesc}", style = MaterialTheme.typography.bodySmall)
                        Text("Log: ${row.logDesc}", style = MaterialTheme.typography.bodySmall)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
      }
    }
  }
}

@Composable
private fun SimulatorStoryBanner(
  primaryImageRes: Int,
  secondaryImageRes: Int,
  title: String,
  subtitle: String,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = woodland.illustrationCanvas,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(width = 116.dp, height = 94.dp)
            .background(woodland.illustrationCanvas, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = primaryImageRes),
          contentDescription = title,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Fit,
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = BarkBrown,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = InkMuted,
        )
      }
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = woodland.illustrationCanvas,
        border = BorderStroke(1.dp, woodland.cardBorder),
        modifier = Modifier.size(48.dp),
      ) {
        Image(
          painter = painterResource(id = secondaryImageRes),
          contentDescription = null,
          modifier = Modifier.fillMaxSize().padding(3.dp),
          contentScale = ContentScale.Fit,
        )
      }
    }
  }
}
