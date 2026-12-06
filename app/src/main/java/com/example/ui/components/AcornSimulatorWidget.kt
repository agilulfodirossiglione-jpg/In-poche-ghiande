package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.FinancialMathEngine
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InPocheGhiandeSimulatorWidget(
  initialAcorns: Int,
  onInitialAcornsChange: (Int) -> Unit,
  interestRatePct: Float,
  onInterestRateChange: (Float) -> Unit,
  inflationRatePct: Float,
  onInflationRateChange: (Float) -> Unit,
  horizonYears: Int,
  onHorizonYearsChange: (Int) -> Unit,
  showSimpleComparison: Boolean,
  onToggleSimpleComparison: (Boolean) -> Unit,
  showRealPurchasingPower: Boolean,
  onToggleRealPurchasingPower: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  var useLogScale by remember { mutableStateOf(false) }

  val points =
    remember(initialAcorns, interestRatePct, inflationRatePct, horizonYears) {
      FinancialMathEngine.simulateAcornGrowth(
        initialAcorns = initialAcorns.toDouble(),
        annualInterestRatePct = interestRatePct.toDouble(),
        annualInflationRatePct = inflationRatePct.toDouble(),
        years = horizonYears,
      )
    }

  val year10Point = points.getOrNull(10)
  val finalPoint = points.last()

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MetricBadge(
        label = "Anno $horizonYears (Composto)",
        value = "${finalPoint.nominalCompound.roundToInt()} gh.",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Potere Reale",
        value = "${finalPoint.realCompound.roundToInt()} gh.",
        containerColor = woodland.inflationContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      if (year10Point != null && horizonYears > 10) {
        MetricBadge(
          label = "Tappa Anno 10",
          value = "${year10Point.nominalCompound.roundToInt()} gh.",
          containerColor = woodland.metaphorBackground,
          contentColor = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
      }
    }

    AcornGrowthChart(
      points = points,
      showSimpleLine = showSimpleComparison,
      showRealLine = showRealPurchasingPower,
      useLogScale = useLogScale,
    )

    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      FilterChip(
        selected = showSimpleComparison,
        onClick = { onToggleSimpleComparison(!showSimpleComparison) },
        label = { Text("Confronta Semplice") },
        modifier = Modifier.testTag("toggle_simple_comparison"),
      )
      FilterChip(
        selected = showRealPurchasingPower,
        onClick = { onToggleRealPurchasingPower(!showRealPurchasingPower) },
        label = { Text("Mostra Inflazione") },
        modifier = Modifier.testTag("toggle_real_inflation"),
      )
      FilterChip(
        selected = useLogScale,
        onClick = { useLogScale = !useLogScale },
        label = { Text("Scala Logaritmica") },
        modifier = Modifier.testTag("toggle_log_scale"),
      )
    }

    LabeledSlider(
      label = "Scorta iniziale",
      valueLabel = "$initialAcorns ghiande",
      value = initialAcorns.toFloat(),
      valueRange = 50f..1000f,
      steps = 18,
      onValueChange = { onInitialAcornsChange((it / 50f).roundToInt() * 50) },
      testTag = "slider_initial_acorns",
    )

    LabeledSlider(
      label = "Tasso di interesse annuo",
      valueLabel = String.format("%.1f%%", interestRatePct),
      value = interestRatePct,
      valueRange = 0f..15f,
      steps = 29,
      onValueChange = { onInterestRateChange((it * 2f).roundToInt() / 2f) },
      testTag = "slider_interest_rate",
    )

    LabeledSlider(
      label = "Inflazione annua (topolino)",
      valueLabel = String.format("%.1f%%", inflationRatePct),
      value = inflationRatePct,
      valueRange = 0f..10f,
      steps = 19,
      accentColor = woodland.inflationAccent,
      onValueChange = { onInflationRateChange((it * 2f).roundToInt() / 2f) },
      testTag = "slider_inflation_rate",
    )

    LabeledSlider(
      label = "Orizzonte temporale",
      valueLabel = "$horizonYears anni",
      value = horizonYears.toFloat(),
      valueRange = 10f..20f,
      steps = 9,
      accentColor = MaterialTheme.colorScheme.secondary,
      onValueChange = { onHorizonYearsChange(it.roundToInt()) },
      testTag = "slider_horizon_years",
    )

    val netRealRate = interestRatePct - inflationRatePct
    val summaryMessage =
      when {
        useLogScale ->
          "In scala logaritmica la curva esponenziale dell'interesse composto diventa una linea retta!"
        netRealRate > 0.2f ->
          "Il tasso reale netto è circa +${String.format("%.1f%%", netRealRate)} l'anno: la tua dispensa batte il topolino dell'inflazione!"
        netRealRate < -0.2f ->
          "Attenzione! L'inflazione supera l'interesse di ${String.format("%.1f%%", -netRealRate)}: anche se il numero nominale cresce, compri meno cose."
        else ->
          "Pareggio perfetto: gli interessi compensano esattamente l'aumento dei prezzi."
      }
    Text(
      text = summaryMessage,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun LabeledSlider(
  label: String,
  valueLabel: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int = 0,
  accentColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
  testTag: String,
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = valueLabel,
        style = MonoMetricMedium,
        color = accentColor,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      steps = steps,
      colors =
        SliderDefaults.colors(
          thumbColor = accentColor,
          activeTrackColor = accentColor,
          inactiveTrackColor = accentColor.copy(alpha = 0.24f),
        ),
      modifier = Modifier.fillMaxWidth().testTag(testTag),
    )
  }
}

@Composable
fun MetricBadge(
  label: String,
  value: String,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.78f),
        maxLines = 1,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MonoMetricMedium.copy(fontWeight = FontWeight.Bold),
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}
