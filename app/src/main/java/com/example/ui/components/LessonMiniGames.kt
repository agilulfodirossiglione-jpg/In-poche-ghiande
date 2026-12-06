package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.FinancialMathEngine
import com.example.domain.MiniGameType
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
fun LessonInteractiveCard(
  miniGameType: MiniGameType,
  title: String,
  hint: String,
  isExplored: Boolean,
  onFirstInteraction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = androidx.compose.foundation.BorderStroke(1.dp, woodland.cardBorder),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "LABORATORIO INTERATTIVO",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (isExplored) MaterialTheme.colorScheme.primaryContainer
            else woodland.metaphorBackground,
        ) {
          Text(
            text = if (isExplored) "+25 XP presi" else "+25 XP",
            style = MaterialTheme.typography.labelMedium,
            color =
              if (isExplored) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Text(
        text = hint,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      when (miniGameType) {
        MiniGameType.GDP_BASKET -> GdpBasketMiniGame(onInteract = onFirstInteraction)
        MiniGameType.GDP_PPA_PER_CAPITA -> GdpPpaPerCapitaMiniGame(onInteract = onFirstInteraction)
        MiniGameType.LOG_SCALE_EXPLORER -> LogScaleMiniGame(onInteract = onFirstInteraction)
        MiniGameType.INFLATION_THERMOSTAT -> InflationThermostatMiniGame(onInteract = onFirstInteraction)
        MiniGameType.ECB_RATES_TRANSMISSION -> EcbRatesTransmissionMiniGame(onInteract = onFirstInteraction)
        MiniGameType.INTEREST_ACORN_SIMULATOR -> InterestAcornDetailSimulator(onInteract = onFirstInteraction)
        MiniGameType.EXCHANGE_BALANCE_SCALE -> ExchangeScaleMiniGame(onInteract = onFirstInteraction)
        MiniGameType.CAGR_ROLLER_COASTER -> CagrMiniGame(onInteract = onFirstInteraction)
        MiniGameType.BTP_PRICE_YIELD_SEESAW -> BtpSeesawMiniGame(onInteract = onFirstInteraction)
        MiniGameType.BLACKROCK_ETF_ALLOCATOR -> BlackRockEtfMiniGame(onInteract = onFirstInteraction)
        MiniGameType.PMI_INDICATORS_GAUGE -> PmiIndicatorsMiniGame(onInteract = onFirstInteraction)
        MiniGameType.STATISTICAL_SURVEY_BUILDER -> StatisticalSurveyMiniGame(onInteract = onFirstInteraction)
        MiniGameType.FORECAST_CONFIDENCE_CONE -> ForecastConeMiniGame(onInteract = onFirstInteraction)
      }
    }
  }
}

@Composable
private fun GdpBasketMiniGame(onInteract: () -> Unit) {
  var pies by remember { mutableIntStateOf(10) }
  var priceInflated by remember { mutableStateOf(false) }

  val pricePerPie = if (priceInflated) 12 else 10
  val realGdp = pies * 10 + 100
  val nominalGdp = pies * pricePerPie + (if (priceInflated) 120 else 100)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = {
          pies = (pies + 2).coerceAtMost(30)
          onInteract()
        },
        modifier = Modifier.weight(1f).testTag("gdp_add_pie"),
      ) {
        Text("+2 Torte ($pies)")
      }
      OutlinedButton(
        onClick = {
          pies = (pies - 2).coerceAtLeast(2)
          onInteract()
        },
        modifier = Modifier.weight(1f).testTag("gdp_remove_pie"),
      ) {
        Text("-2 Torte")
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Rincara solo i prezzi (+20%):", style = MaterialTheme.typography.bodyMedium)
      Switch(
        checked = priceInflated,
        onCheckedChange = {
          priceInflated = it
          onInteract()
        },
        modifier = Modifier.testTag("gdp_price_switch"),
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "PIL Nominale",
        value = "$nominalGdp gh.",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "PIL Reale (beni)",
        value = "$realGdp gh.",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
    }
    Text(
      text =
        if (priceInflated) "I prezzi sono saliti ma produci le stesse torte: il PIL Nominale sale a $nominalGdp, quello Reale resta $realGdp!"
        else "A prezzi costanti il PIL Nominale coincide col PIL Reale ($realGdp ghiande).",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun GdpPpaPerCapitaMiniGame(onInteract: () -> Unit) {
  var population by remember { mutableIntStateOf(50) }
  var localPriceIndex by remember { mutableFloatStateOf(0.75f) } // 1.0 = Grande Quercia
  val totalGdp = 10000.0
  val perCapita = totalGdp / population
  val ppaPerCapita = perCapita / localPriceIndex

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "PIL Pro Capite",
        value = "${perCapita.roundToInt()} gh.",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "PIL PPA Pro Capite",
        value = "${ppaPerCapita.roundToInt()} gh.",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Popolazione del bosco (abitanti)",
      valueLabel = "$population scoiattoli",
      value = population.toFloat(),
      valueRange = 20f..200f,
      testTag = "ppa_population_slider",
      onValueChange = {
        population = it.roundToInt()
        onInteract()
      },
    )

    LabeledSlider(
      label = "Costo della vita locale (1.0 = media)",
      valueLabel = String.format("%.2fx", localPriceIndex),
      value = localPriceIndex,
      valueRange = 0.5f..1.5f,
      accentColor = MaterialTheme.colorScheme.tertiary,
      testTag = "ppa_price_level_slider",
      onValueChange = {
        localPriceIndex = (it * 20f).roundToInt() / 20f
        onInteract()
      },
    )
    Text(
      text =
        if (localPriceIndex < 1f) "Poiché la vita locale costa meno (${String.format("%.2fx", localPriceIndex)}), il potere d'acquisto PPA sale a ${ppaPerCapita.roundToInt()} ghiande equivalenti!"
        else "Con prezzi locali alti (${String.format("%.2fx", localPriceIndex)}), con lo stesso reddito compri meno beni rispetto alla media.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun LogScaleMiniGame(onInteract: () -> Unit) {
  var useLog by remember { mutableStateOf(true) }
  var bigRate by remember { mutableFloatStateOf(3.0f) }
  var smallRate by remember { mutableFloatStateOf(7.0f) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !useLog,
        onClick = {
          useLog = false
          onInteract()
        },
        label = { Text("Scala Lineare (+10)") },
      )
      FilterChip(
        selected = useLog,
        onClick = {
          useLog = true
          onInteract()
        },
        label = { Text("Scala Logaritmica (×10)") },
      )
    }

    TwoEconomiesScaleChart(
      bigInitial = 10000.0,
      bigRatePct = bigRate.toDouble(),
      smallInitial = 200.0,
      smallRatePct = smallRate.toDouble(),
      years = 20,
      useLogScale = useLog,
    )

    LabeledSlider(
      label = "Crescita Grande Quercia (10.000 gh.)",
      valueLabel = String.format("%.1f%%", bigRate),
      value = bigRate,
      valueRange = 1f..10f,
      testTag = "log_big_rate",
      onValueChange = {
        bigRate = (it * 2f).roundToInt() / 2f
        onInteract()
      },
    )
    LabeledSlider(
      label = "Crescita Boschetto (200 gh.)",
      valueLabel = String.format("%.1f%%", smallRate),
      value = smallRate,
      valueRange = 1f..10f,
      accentColor = LocalWoodlandColors.current.terracottaAccent,
      testTag = "log_small_rate",
      onValueChange = {
        smallRate = (it * 2f).roundToInt() / 2f
        onInteract()
      },
    )
  }
}

@Composable
private fun PmiIndicatorsMiniGame(onInteract: () -> Unit) {
  var pmi by remember { mutableFloatStateOf(53f) }
  val isExpanding = pmi >= 50f
  val woodland = LocalWoodlandColors.current

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Indice PMI",
        value = "${pmi.roundToInt()}",
        containerColor = if (isExpanding) MaterialTheme.colorScheme.primaryContainer else woodland.inflationContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Segnale",
        value = if (isExpanding) "Espansione" else "Contrazione",
        containerColor = woodland.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Sondaggio Direttori Acquisti (Soglia = 50)",
      valueLabel = "${pmi.roundToInt()} pt",
      value = pmi,
      valueRange = 35f..65f,
      accentColor = if (isExpanding) MaterialTheme.colorScheme.primary else woodland.inflationAccent,
      testTag = "lesson_pmi_slider",
      onValueChange = {
        pmi = it.roundToInt().toFloat()
        onInteract()
      },
    )

    Text(
      text =
        if (isExpanding) "Sopra 50: ordini industriali e fiducia dei consumatori spingono la crescita."
        else "Sotto 50: le imprese tagliano gli acquisti; attenzione a produzione industriale e occupazione.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun StatisticalSurveyMiniGame(onInteract: () -> Unit) {
  val phases =
    listOf(
      "1. Progettazione" to "Definisci l'obiettivo e scegli un campione non distorto di scoiattoli.",
      "2. Rilevazione" to "Raccogli i dati sul campo con questionari o registri reali.",
      "3. Elaborazione" to "Pulisci gli errori e calcola medie, rapporti e numeri indice.",
      "4. Interpretazione" to "Dai un significato economico ai numeri prima di fare previsioni.",
    )
  var selectedStep by remember { mutableIntStateOf(0) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      phases.forEachIndexed { idx, _ ->
        val active = idx == selectedStep
        Button(
          onClick = {
            selectedStep = idx
            onInteract()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
              contentColor =
                if (active) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
            ),
          shape = RoundedCornerShape(999.dp),
          modifier = Modifier.weight(1f).testTag("survey_step_$idx"),
        ) {
          Text("F${idx + 1}")
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = LocalWoodlandColors.current.metaphorBackground,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = phases[selectedStep].first,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = phases[selectedStep].second,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun InflationThermostatMiniGame(onInteract: () -> Unit) {
  var inflation by remember { mutableFloatStateOf(5.0f) }
  var centralBankRate by remember { mutableFloatStateOf(3.0f) }
  var years by remember { mutableIntStateOf(15) }

  // Effective inflation cools when central bank rate rises above 2%
  val cooledInflation = (inflation - (centralBankRate - 2f).coerceAtLeast(0f) * 0.45f).coerceAtLeast(0.5f)
  val points =
    remember(cooledInflation, centralBankRate, years) {
      FinancialMathEngine.simulateAcornGrowth(
        initialAcorns = 100.0,
        annualInterestRatePct = centralBankRate.toDouble(),
        annualInflationRatePct = cooledInflation.toDouble(),
        years = years,
      )
    }
  val woodland = LocalWoodlandColors.current

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    AcornGrowthChart(points = points, showSimpleLine = false, showRealLine = true)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Inflazione effettiva",
        value = String.format("%.1f%%", cooledInflation),
        containerColor = woodland.inflationContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Potere d'acquisto ($years a.)",
        value = "${points.last().realCompound.roundToInt()} gh.",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Pressione prezzi iniziale",
      valueLabel = String.format("%.1f%%", inflation),
      value = inflation,
      valueRange = 1f..12f,
      accentColor = woodland.inflationAccent,
      testTag = "inflation_pressure_slider",
      onValueChange = {
        inflation = (it * 2f).roundToInt() / 2f
        onInteract()
      },
    )

    LabeledSlider(
      label = "Termostato Banca Centrale (Tassi)",
      valueLabel = String.format("%.1f%%", centralBankRate),
      value = centralBankRate,
      valueRange = 0f..10f,
      accentColor = MaterialTheme.colorScheme.primary,
      testTag = "central_bank_rate_slider",
      onValueChange = {
        centralBankRate = (it * 2f).roundToInt() / 2f
        onInteract()
      },
    )

    LabeledSlider(
      label = "Orizzonte (10–20 anni)",
      valueLabel = "$years anni",
      value = years.toFloat(),
      valueRange = 10f..20f,
      steps = 9,
      accentColor = MaterialTheme.colorScheme.secondary,
      testTag = "inflation_years_slider",
      onValueChange = {
        years = it.roundToInt()
        onInteract()
      },
    )
  }
}

@Composable
private fun EcbRatesTransmissionMiniGame(onInteract: () -> Unit) {
  var dfrRate by remember { mutableFloatStateOf(2.50f) }
  val mroRate = dfrRate + 0.15f
  val euribor3m = dfrRate + 0.10f
  val mortgageRate = euribor3m + 1.15f
  val monthlyPayment =
    remember(mortgageRate) {
      FinancialMathEngine.calculateMonthlyMortgagePayment(
        principalEuro = 150_000.0,
        annualRatePct = mortgageRate.toDouble(),
        years = 25,
      )
    }
  val depositYield = (dfrRate - 0.35f).coerceAtLeast(0.10f)
  val woodland = LocalWoodlandColors.current

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Euribor 3M stimato",
        value = String.format("%.2f%%", euribor3m),
        containerColor = woodland.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Rata mutuo 150k / 25a",
        value = "${monthlyPayment.roundToInt()} €/mese",
        containerColor =
          if (dfrRate >= 3.25f) woodland.inflationContainer
          else MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Tasso Rifinanz. (MRO)",
        value = String.format("%.2f%%", mroRate),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Rendimento Depositi",
        value = String.format("%.2f%%", depositYield),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Tasso Depositi BCE (DFR)",
      valueLabel = String.format("%.2f%%", dfrRate),
      value = dfrRate,
      valueRange = 0.0f..4.5f,
      accentColor = MaterialTheme.colorScheme.primary,
      testTag = "ecb_dfr_slider",
      onValueChange = {
        dfrRate = (it * 4f).roundToInt() / 4f
        onInteract()
      },
    )

    val transmissionNote =
      when {
        dfrRate >= 3.5f ->
          "Politica restrittiva: credito caro (${monthlyPayment.roundToInt()} €/mese di rata), depositi più remunerativi e raffreddamento dell'inflazione in 12–18 mesi."
        dfrRate <= 1.25f ->
          "Politica espansiva: mutui molto leggeri (${monthlyPayment.roundToInt()} €/mese) e stimolo a consumi e investimenti aziendali."
        else ->
          "Assetto intermedio: tasso BCE al ${String.format("%.2f%%", dfrRate)} con trasmissione graduale su prestiti bancari e risparmi."
      }
    Text(
      text = transmissionNote,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ExchangeScaleMiniGame(onInteract: () -> Unit) {
  var rate by remember { mutableFloatStateOf(2.0f) } // 1 Acorn = rate Hazelnuts
  val holidayCostHazelnuts = 20f
  val costInAcorns = holidayCostHazelnuts / rate
  val brown = MaterialTheme.colorScheme.secondary
  val ochre = MaterialTheme.colorScheme.tertiary
  val green = MaterialTheme.colorScheme.primary

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Canvas(
      modifier =
        Modifier.fillMaxWidth()
          .height(92.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
          .padding(12.dp)
    ) {
      val cx = size.width / 2f
      val tilt = ((rate - 2.0f) * 14f).coerceIn(-22f, 22f)
      drawLine(color = brown, start = Offset(cx, 12.dp.toPx()), end = Offset(cx, size.height - 6.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
      drawLine(
        color = brown,
        start = Offset(size.width * 0.18f, size.height * 0.4f + tilt),
        end = Offset(size.width * 0.82f, size.height * 0.4f - tilt),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawCircle(color = ochre, radius = 14.dp.toPx(), center = Offset(size.width * 0.22f, size.height * 0.65f + tilt * 0.8f))
      drawCircle(color = green, radius = 14.dp.toPx(), center = Offset(size.width * 0.78f, size.height * 0.65f - tilt * 0.8f))
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Cambio attuale",
        value = "1 Gh = ${String.format("%.1f", rate)} Noc.",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Albergo da 20 Nocciole",
        value = "${String.format("%.1f", costInAcorns)} Gh.",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Forza della Ghianda (Nocciole per 1 Ghianda)",
      valueLabel = String.format("%.1f", rate),
      value = rate,
      valueRange = 0.5f..4.0f,
      testTag = "exchange_rate_slider",
      onValueChange = {
        rate = (it * 10f).roundToInt() / 10f
        onInteract()
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InterestAcornDetailSimulator(onInteract: () -> Unit) {
  var showCagrTab by remember { mutableStateOf(false) }
  var initialAcorns by remember { mutableIntStateOf(200) }
  var interestRate by remember { mutableFloatStateOf(7.0f) }
  var inflationRate by remember { mutableFloatStateOf(2.5f) }
  var horizonYears by remember { mutableIntStateOf(20) }
  var showSimple by remember { mutableStateOf(true) }
  var showReal by remember { mutableStateOf(true) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = !showCagrTab,
        onClick = {
          showCagrTab = false
          onInteract()
        },
        label = { Text("Composto & Regola 72") },
      )
      FilterChip(
        selected = showCagrTab,
        onClick = {
          showCagrTab = true
          onInteract()
        },
        label = { Text("CAGR & Media Geometrica") },
      )
    }

    if (!showCagrTab) {
      InPocheGhiandeSimulatorWidget(
        initialAcorns = initialAcorns,
        onInitialAcornsChange = {
          initialAcorns = it
          onInteract()
        },
        interestRatePct = interestRate,
        onInterestRateChange = {
          interestRate = it
          onInteract()
        },
        inflationRatePct = inflationRate,
        onInflationRateChange = {
          inflationRate = it
          onInteract()
        },
        horizonYears = horizonYears,
        onHorizonYearsChange = {
          horizonYears = it
          onInteract()
        },
        showSimpleComparison = showSimple,
        onToggleSimpleComparison = {
          showSimple = it
          onInteract()
        },
        showRealPurchasingPower = showReal,
        onToggleRealPurchasingPower = {
          showReal = it
          onInteract()
        },
      )
    } else {
      CagrMiniGame(onInteract = onInteract)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CagrMiniGame(onInteract: () -> Unit) {
  var y1 by remember { mutableFloatStateOf(10f) }
  var y2 by remember { mutableFloatStateOf(-10f) }
  var y3 by remember { mutableFloatStateOf(30f) }

  val (cagrPct, points) =
    remember(y1, y2, y3) {
      FinancialMathEngine.simulateCagrSeries(100.0, listOf(y1.toDouble(), y2.toDouble(), y3.toDouble()))
    }
  val simpleAvg = (y1 + y2 + y3) / 3f

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    CagrComparisonChart(points = points)

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = false,
        onClick = {
          y1 = 10f; y2 = -10f; y3 = 30f
          onInteract()
        },
        label = { Text("Raccolto (+10/-10/+30)") },
      )
      FilterChip(
        selected = false,
        onClick = {
          y1 = -20f; y2 = 25f; y3 = 21f
          onInteract()
        },
        label = { Text("Ottovolante (-20/+25/+21)") },
      )
      FilterChip(
        selected = false,
        onClick = {
          y1 = -40f; y2 = 40f; y3 = 15f
          onInteract()
        },
        label = { Text("Crollo & Ripresa") },
      )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "CAGR Liscio Reale",
        value = "${String.format("%.2f%%", cagrPct)} / anno",
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Valore Finale",
        value = "${points.last().actualValue.roundToInt()} gh.",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }

    Text(
      text = "Nota: la media aritmetica semplice sarebbe ${String.format("%.1f%%", simpleAvg)}, ma il vero tasso composto costante è ${String.format("%.2f%%", cagrPct)}!",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    LabeledSlider(
      label = "Anno 1",
      valueLabel = "${y1.roundToInt()}%",
      value = y1,
      valueRange = -45f..50f,
      testTag = "cagr_y1_slider",
      onValueChange = {
        y1 = it.roundToInt().toFloat()
        onInteract()
      },
    )
    LabeledSlider(
      label = "Anno 2",
      valueLabel = "${y2.roundToInt()}%",
      value = y2,
      valueRange = -45f..50f,
      testTag = "cagr_y2_slider",
      onValueChange = {
        y2 = it.roundToInt().toFloat()
        onInteract()
      },
    )
    LabeledSlider(
      label = "Anno 3",
      valueLabel = "${y3.roundToInt()}%",
      value = y3,
      valueRange = -45f..50f,
      testTag = "cagr_y3_slider",
      onValueChange = {
        y3 = it.roundToInt().toFloat()
        onInteract()
      },
    )
  }
}

@Composable
private fun BtpSeesawMiniGame(onInteract: () -> Unit) {
  var marketYield by remember { mutableFloatStateOf(4.0f) }
  val fixedCoupon = 4.0
  val marketPrice =
    remember(marketYield) {
      FinancialMathEngine.calculateBtpMarketPrice(fixedCoupon, marketYield.toDouble(), 10)
    }
  val spreadBps = ((marketYield - 2.3f).coerceAtLeast(0.2f) * 100f).roundToInt()

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Prezzo BTP (su 100)",
        value = String.format("%.1f gh.", marketPrice),
        containerColor =
          if (marketPrice >= 99.5) MaterialTheme.colorScheme.primaryContainer
          else LocalWoodlandColors.current.inflationContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Spread stimato",
        value = "$spreadBps pt",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Rendimento nuovi BTP sul mercato",
      valueLabel = String.format("%.1f%%", marketYield),
      value = marketYield,
      valueRange = 1.5f..7.5f,
      accentColor = MaterialTheme.colorScheme.primary,
      testTag = "btp_market_yield_slider",
      onValueChange = {
        marketYield = (it * 2f).roundToInt() / 2f
        onInteract()
      },
    )

    val note =
      when {
        marketYield > 4.2f ->
          "I nuovi BTP offrono di più del tuo vecchio BTP al 4%: per venderlo prima della scadenza devi scendere a ${String.format("%.1f", marketPrice)} ghiande!"
        marketYield < 3.8f ->
          "I tassi sono scesi sotto il 4%! Il tuo vecchio BTP è prezioso e sul mercato vale ${String.format("%.1f", marketPrice)} ghiande."
        else ->
          "Il rendimento di mercato coincide con la tua cedola (4%): il prezzo resta vicino alla pari (100 ghiande)."
      }
    Text(text = note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun BlackRockEtfMiniGame(onInteract: () -> Unit) {
  var techWeight by remember { mutableFloatStateOf(40f) }
  var energyWeight by remember { mutableFloatStateOf(30f) }
  val bondWeight = (100f - techWeight - energyWeight).coerceAtLeast(0f)
  val total = (techWeight + energyWeight + bondWeight).coerceAtLeast(1f)
  val techPct = ((techWeight / total) * 100f).roundToInt()
  val energyPct = ((energyWeight / total) * 100f).roundToInt()
  val bondPct = (100 - techPct - energyPct).coerceAtLeast(0)
  val diversificationScore =
    if (techPct in 20..50 && energyPct in 20..50 && bondPct in 20..50) "Ottima (Bilanciata)"
    else if (maxOf(techPct, energyPct, bondPct) >= 70) "Concentrata (Rischio alto)"
    else "Discreta"

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge("Tech", "$techPct%", LocalWoodlandColors.current.forecastContainer, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
      MetricBadge("Energia", "$energyPct%", LocalWoodlandColors.current.metaphorBackground, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
      MetricBadge("Titoli Stato", "$bondPct%", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f))
    }

    Text(
      text = "Analisi Aladdin: Diversificazione $diversificationScore",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )

    LabeledSlider(
      label = "Quota Alberi Tecnologia",
      valueLabel = "$techPct%",
      value = techWeight,
      valueRange = 10f..70f,
      accentColor = LocalWoodlandColors.current.forecastBlue,
      testTag = "etf_tech_slider",
      onValueChange = {
        techWeight = it.roundToInt().toFloat()
        if (techWeight + energyWeight > 95f) energyWeight = 95f - techWeight
        onInteract()
      },
    )

    LabeledSlider(
      label = "Quota Alberi Energia & Materie",
      valueLabel = "$energyPct%",
      value = energyWeight,
      valueRange = 5f..(95f - techWeight).coerceAtLeast(10f),
      accentColor = MaterialTheme.colorScheme.tertiary,
      testTag = "etf_energy_slider",
      onValueChange = {
        energyWeight = it.roundToInt().toFloat()
        onInteract()
      },
    )
  }
}

@Composable
private fun ForecastConeMiniGame(onInteract: () -> Unit) {
  var horizonYears by remember { mutableIntStateOf(6) }
  var highStorm by remember { mutableStateOf(false) }

  val points =
    remember(horizonYears, highStorm) {
      FinancialMathEngine.simulateForecastCone(
        horizonYears = horizonYears,
        uncertaintyMultiplier = if (highStorm) 1.9 else 1.0,
      )
    }
  val endPt = points.last()

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    ForecastConeChart(points = points)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      MetricBadge(
        label = "Stima centrale (+$horizonYears a.)",
        value = "${endPt.value.roundToInt()} gh.",
        containerColor = LocalWoodlandColors.current.forecastContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      MetricBadge(
        label = "Forbice probabile",
        value = "${endPt.lowerBound.roundToInt()}–${endPt.upperBound.roundToInt()}",
        containerColor = LocalWoodlandColors.current.metaphorBackground,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }

    LabeledSlider(
      label = "Anni nel futuro",
      valueLabel = "$horizonYears anni",
      value = horizonYears.toFloat(),
      valueRange = 2f..15f,
      steps = 12,
      accentColor = LocalWoodlandColors.current.forecastBlue,
      testTag = "forecast_horizon_slider",
      onValueChange = {
        horizonYears = it.roundToInt()
        onInteract()
      },
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Simula shock imprevisti (temporale):", style = MaterialTheme.typography.bodyMedium)
      Switch(
        checked = highStorm,
        onCheckedChange = {
          highStorm = it
          onInteract()
        },
        modifier = Modifier.testTag("forecast_storm_switch"),
      )
    }
  }
}
