package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.domain.CagrSeriesPoint
import com.example.domain.ForecastPoint
import com.example.domain.GrowthPoint
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldenOchre
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.TerracottaCopper
import com.example.ui.theme.WarmCream
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcornGrowthChart(
  points: List<GrowthPoint>,
  showSimpleLine: Boolean = true,
  showRealLine: Boolean = true,
  useLogScale: Boolean = false,
  modifier: Modifier = Modifier,
) {
  if (points.isEmpty()) return
  val woodland = LocalWoodlandColors.current
  val compoundColor = ForestGreen
  val simpleColor = GoldenOchre
  val realColor = TerracottaCopper
  val gridColor = woodland.cardBorder.copy(alpha = 0.7f)

  val rawMaxY =
    points
      .maxOf {
        max(
          it.nominalCompound,
          max(if (showSimpleLine) it.nominalSimple else 0.0, if (showRealLine) it.realCompound else 0.0),
        )
      }
      .coerceAtLeast(10.0) * 1.12
  val rawMinY =
    if (useLogScale) {
      points
        .minOf {
          min(
            it.nominalCompound,
            min(
              if (showSimpleLine) it.nominalSimple else it.nominalCompound,
              if (showRealLine) it.realCompound else it.nominalCompound,
            ),
          )
        }
        .coerceAtLeast(1.0) * 0.85
    } else {
      0.0
    }
  val totalYears = points.last().year.coerceAtLeast(1)

  fun transform(v: Double): Double =
    if (useLogScale) ln(v.coerceAtLeast(1.0)) else v

  val tMax = transform(rawMaxY)
  val tMin = transform(rawMinY)
  val tSpan = (tMax - tMin).coerceAtLeast(0.001)

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .semantics {
          contentDescription =
            "Grafico scorta di ghiande su $totalYears anni (${if (useLogScale) "scala logaritmica" else "scala lineare"}): valore finale composto ${points.last().nominalCompound.roundToInt()} ghiande"
        },
    shape = RoundedCornerShape(18.dp),
    color = WarmCream,
    border = BorderStroke(1.2.dp, woodland.cardBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (useLogScale) "Scala Logaritmica (ln)" else "Scala Lineare",
          style = MaterialTheme.typography.labelSmall,
          color = BarkBrown,
        )
        Text(
          text = "Picco: ${rawMaxY.roundToInt()} gh.",
          style = MaterialTheme.typography.labelSmall,
          color = InkMuted,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Canvas(modifier = Modifier.fillMaxWidth().height(205.dp)) {
        val padStart = 8.dp.toPx()
        val padEnd = 14.dp.toPx()
        val padTop = 14.dp.toPx()
        val padBottom = 14.dp.toPx()
        val chartW = (size.width - padStart - padEnd).coerceAtLeast(1f)
        val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

        fun xFor(year: Int): Float = padStart + (year.toFloat() / totalYears.toFloat()) * chartW
        fun yFor(value: Double): Float {
          val norm = ((transform(value) - tMin) / tSpan).toFloat().coerceIn(0f, 1f)
          return padTop + chartH * (1f - norm)
        }

        // Soft horizontal grid lines
        for (i in 0..4) {
          val y = padTop + chartH * (i / 4f)
          drawLine(
            color = gridColor,
            start = Offset(padStart, y),
            end = Offset(padStart + chartW, y),
            strokeWidth = 1.dp.toPx(),
          )
        }

        // Year 10 marker line if horizon > 10
        if (totalYears >= 10) {
          val x10 = xFor(10)
          drawLine(
            color = BarkBrown.copy(alpha = 0.28f),
            start = Offset(x10, padTop),
            end = Offset(x10, padTop + chartH),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
          )
        }

        // Soft area gradient under compound curve
        if (points.size > 1) {
          val areaPath = Path()
          points.forEachIndexed { idx, pt ->
            val x = xFor(pt.year)
            val y = yFor(pt.nominalCompound)
            if (idx == 0) areaPath.moveTo(x, y) else areaPath.lineTo(x, y)
          }
          areaPath.lineTo(xFor(points.last().year), padTop + chartH)
          areaPath.lineTo(xFor(points.first().year), padTop + chartH)
          areaPath.close()
          drawPath(
            path = areaPath,
            brush =
              Brush.verticalGradient(
                listOf(compoundColor.copy(alpha = 0.22f), compoundColor.copy(alpha = 0.02f))
              ),
          )
        }

        // Shaded inflation erosion gap
        if (showRealLine && points.size > 1) {
          val gapPath = Path()
          points.forEachIndexed { idx, pt ->
            val x = xFor(pt.year)
            val y = yFor(pt.nominalCompound)
            if (idx == 0) gapPath.moveTo(x, y) else gapPath.lineTo(x, y)
          }
          points.reversed().forEach { pt ->
            gapPath.lineTo(xFor(pt.year), yFor(pt.realCompound))
          }
          gapPath.close()
          drawPath(path = gapPath, color = realColor.copy(alpha = 0.16f))
        }

        // Simple interest dashed line
        if (showSimpleLine && points.size > 1) {
          val simplePath = Path()
          points.forEachIndexed { idx, pt ->
            val x = xFor(pt.year)
            val y = yFor(pt.nominalSimple)
            if (idx == 0) simplePath.moveTo(x, y) else simplePath.lineTo(x, y)
          }
          drawPath(
            path = simplePath,
            color = simpleColor,
            style =
              Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
              ),
          )
        }

        // Real purchasing power curve
        if (showRealLine && points.size > 1) {
          val realPath = Path()
          points.forEachIndexed { idx, pt ->
            val x = xFor(pt.year)
            val y = yFor(pt.realCompound)
            if (idx == 0) realPath.moveTo(x, y) else realPath.lineTo(x, y)
          }
          drawPath(
            path = realPath,
            color = realColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          val lastReal = points.last()
          drawChartAcorn(
            center = Offset(xFor(lastReal.year), yFor(lastReal.realCompound)),
            radius = 6.5.dp.toPx(),
            nutColor = realColor,
            capColor = BarkBrown,
          )
        }

        // Nominal compound curve + acorn endpoint marker
        if (points.size > 1) {
          val compoundPath = Path()
          points.forEachIndexed { idx, pt ->
            val x = xFor(pt.year)
            val y = yFor(pt.nominalCompound)
            if (idx == 0) compoundPath.moveTo(x, y) else compoundPath.lineTo(x, y)
          }
          drawPath(
            path = compoundPath,
            color = compoundColor,
            style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          val lastPt = points.last()
          drawChartAcorn(
            center = Offset(xFor(lastPt.year), yFor(lastPt.nominalCompound)),
            radius = 7.5.dp.toPx(),
            nutColor = GoldenOchre,
            capColor = BarkBrown,
          )
        }
      }

      // X-axis year ticks
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Anno 0", style = MaterialTheme.typography.labelSmall, color = InkMuted)
        if (totalYears >= 10) {
          Text("Anno 10", style = MaterialTheme.typography.labelSmall, color = BarkBrown)
        }
        Text("Anno $totalYears", style = MaterialTheme.typography.labelSmall, color = InkMuted)
      }

      Spacer(modifier = Modifier.height(10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ChartLegendChip(color = compoundColor, label = "Composto Nominale")
        if (showSimpleLine) {
          ChartLegendChip(color = simpleColor, label = "Semplice")
        }
        if (showRealLine) {
          ChartLegendChip(color = realColor, label = "Potere Reale (post-inflazione)")
        }
      }
    }
  }
}

@Composable
fun CagrComparisonChart(
  points: List<CagrSeriesPoint>,
  modifier: Modifier = Modifier,
) {
  if (points.size < 2) return
  val woodland = LocalWoodlandColors.current
  val actualColor = TerracottaCopper
  val cagrColor = ForestGreen
  val gridColor = woodland.cardBorder.copy(alpha = 0.7f)

  val maxY = points.maxOf { max(it.actualValue, it.smoothCagrValue) }.coerceAtLeast(10.0) * 1.12
  val minY = (points.minOf { minOf(it.actualValue, it.smoothCagrValue) } * 0.85).coerceAtLeast(0.0)
  val totalYears = points.last().year.coerceAtLeast(1)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = WarmCream,
    border = BorderStroke(1.2.dp, woodland.cardBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Canvas(modifier = Modifier.fillMaxWidth().height(185.dp)) {
        val pad = 14.dp.toPx()
        val chartW = (size.width - pad * 2).coerceAtLeast(1f)
        val chartH = (size.height - pad * 2).coerceAtLeast(1f)
        val span = (maxY - minY).coerceAtLeast(1.0)

        fun xFor(year: Int): Float = pad + (year.toFloat() / totalYears.toFloat()) * chartW
        fun yFor(v: Double): Float {
          val norm = ((v - minY) / span).toFloat().coerceIn(0f, 1f)
          return pad + chartH * (1f - norm)
        }

        for (i in 0..3) {
          val y = pad + chartH * (i / 3f)
          drawLine(color = gridColor, start = Offset(pad, y), end = Offset(pad + chartW, y), strokeWidth = 1.dp.toPx())
        }

        val actualPath = Path()
        val smoothPath = Path()
        points.forEachIndexed { idx, pt ->
          val x = xFor(pt.year)
          val yActual = yFor(pt.actualValue)
          val ySmooth = yFor(pt.smoothCagrValue)
          if (idx == 0) {
            actualPath.moveTo(x, yActual)
            smoothPath.moveTo(x, ySmooth)
          } else {
            actualPath.lineTo(x, yActual)
            smoothPath.lineTo(x, ySmooth)
          }
        }

        drawPath(
          path = actualPath,
          color = actualColor,
          style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
          path = smoothPath,
          color = cagrColor,
          style =
            Stroke(
              width = 3.2.dp.toPx(),
              cap = StrokeCap.Round,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f)),
            ),
        )

        points.forEach { pt ->
          drawCircle(
            color = actualColor,
            radius = 4.5.dp.toPx(),
            center = Offset(xFor(pt.year), yFor(pt.actualValue)),
          )
        }
        val endPt = points.last()
        drawChartAcorn(
          center = Offset(xFor(endPt.year), yFor(endPt.smoothCagrValue)),
          radius = 7.5.dp.toPx(),
          nutColor = GoldenOchre,
          capColor = BarkBrown,
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        ChartLegendChip(color = actualColor, label = "Raccolto reale (montagne russe)")
        ChartLegendChip(color = cagrColor, label = "CAGR liscio")
      }
    }
  }
}

@Composable
fun TwoEconomiesScaleChart(
  bigInitial: Double,
  bigRatePct: Double,
  smallInitial: Double,
  smallRatePct: Double,
  years: Int,
  useLogScale: Boolean,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  val bigSeries = (0..years).map { y -> bigInitial * (1.0 + bigRatePct / 100.0).pow(y.toDouble()) }
  val smallSeries = (0..years).map { y -> smallInitial * (1.0 + smallRatePct / 100.0).pow(y.toDouble()) }

  val rawMax = max(bigSeries.max(), smallSeries.max()).coerceAtLeast(100.0) * 1.15
  val rawMin = if (useLogScale) min(bigSeries.min(), smallSeries.min()).coerceAtLeast(1.0) * 0.8 else 0.0
  fun tr(v: Double): Double = if (useLogScale) ln(v.coerceAtLeast(1.0)) else v
  val tMax = tr(rawMax)
  val tMin = tr(rawMin)
  val tSpan = (tMax - tMin).coerceAtLeast(0.01)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = WarmCream,
    border = BorderStroke(1.2.dp, woodland.cardBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (useLogScale) "Scala Logaritmica: pendenze = velocità %" else "Scala Lineare: il piccolo è schiacciato",
          style = MaterialTheme.typography.labelSmall,
          color = BarkBrown,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Canvas(modifier = Modifier.fillMaxWidth().height(190.dp)) {
        val pad = 14.dp.toPx()
        val chartW = (size.width - pad * 2).coerceAtLeast(1f)
        val chartH = (size.height - pad * 2).coerceAtLeast(1f)
        fun xFor(y: Int): Float = pad + (y.toFloat() / years.toFloat()) * chartW
        fun yFor(v: Double): Float {
          val norm = ((tr(v) - tMin) / tSpan).toFloat().coerceIn(0f, 1f)
          return pad + chartH * (1f - norm)
        }

        for (i in 0..3) {
          val y = pad + chartH * (i / 3f)
          drawLine(color = woodland.cardBorder.copy(alpha = 0.7f), start = Offset(pad, y), end = Offset(pad + chartW, y), strokeWidth = 1.dp.toPx())
        }

        val bigPath = Path()
        val smallPath = Path()
        (0..years).forEach { y ->
          val x = xFor(y)
          if (y == 0) {
            bigPath.moveTo(x, yFor(bigSeries[y]))
            smallPath.moveTo(x, yFor(smallSeries[y]))
          } else {
            bigPath.lineTo(x, yFor(bigSeries[y]))
            smallPath.lineTo(x, yFor(smallSeries[y]))
          }
        }
        drawPath(path = bigPath, color = ForestGreen, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path = smallPath, color = TerracottaCopper, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
        drawChartAcorn(Offset(xFor(years), yFor(bigSeries.last())), 7.dp.toPx(), ForestGreen, BarkBrown)
        drawChartAcorn(Offset(xFor(years), yFor(smallSeries.last())), 7.dp.toPx(), GoldenOchre, BarkBrown)
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        ChartLegendChip(color = ForestGreen, label = "Grande Quercia (${bigSeries.last().roundToInt()} gh.)")
        ChartLegendChip(color = TerracottaCopper, label = "Boschetto (${smallSeries.last().roundToInt()} gh.)")
      }
    }
  }
}

@Composable
fun ForecastConeChart(
  points: List<ForecastPoint>,
  modifier: Modifier = Modifier,
) {
  if (points.size < 2) return
  val woodland = LocalWoodlandColors.current
  val historyColor = BarkBrown
  val forecastColor = TerracottaCopper
  val gridColor = woodland.cardBorder.copy(alpha = 0.7f)

  val minOffset = points.first().yearOffset
  val maxOffset = points.last().yearOffset
  val offsetSpan = (maxOffset - minOffset).coerceAtLeast(1)
  val maxY = points.maxOf { it.upperBound }.coerceAtLeast(50.0) * 1.08
  val minY = (points.minOf { it.lowerBound } * 0.85).coerceAtLeast(0.0)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = WarmCream,
    border = BorderStroke(1.2.dp, woodland.cardBorder),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Canvas(modifier = Modifier.fillMaxWidth().height(175.dp)) {
        val pad = 12.dp.toPx()
        val chartW = (size.width - pad * 2).coerceAtLeast(1f)
        val chartH = (size.height - pad * 2).coerceAtLeast(1f)
        val ySpan = (maxY - minY).coerceAtLeast(1.0)

        fun xFor(offset: Int): Float = pad + ((offset - minOffset).toFloat() / offsetSpan.toFloat()) * chartW
        fun yFor(v: Double): Float {
          val norm = ((v - minY) / ySpan).toFloat().coerceIn(0f, 1f)
          return pad + chartH * (1f - norm)
        }

        for (i in 0..3) {
          val y = pad + chartH * (i / 3f)
          drawLine(color = gridColor, start = Offset(pad, y), end = Offset(pad + chartW, y), strokeWidth = 1.dp.toPx())
        }

        val todayX = xFor(0)
        drawLine(
          color = historyColor.copy(alpha = 0.45f),
          start = Offset(todayX, pad),
          end = Offset(todayX, pad + chartH),
          strokeWidth = 1.5.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )

        val futureStartIdx = points.indexOfFirst { it.yearOffset == 0 }.coerceAtLeast(0)
        val futureSlice = points.drop(futureStartIdx)
        if (futureSlice.size > 1) {
          val conePath = Path()
          futureSlice.forEachIndexed { idx, pt ->
            val x = xFor(pt.yearOffset)
            val y = yFor(pt.upperBound)
            if (idx == 0) conePath.moveTo(x, y) else conePath.lineTo(x, y)
          }
          futureSlice.reversed().forEach { pt ->
            conePath.lineTo(xFor(pt.yearOffset), yFor(pt.lowerBound))
          }
          conePath.close()
          drawPath(path = conePath, color = GoldenOchre.copy(alpha = 0.35f))

          val trendPath = Path()
          futureSlice.forEachIndexed { idx, pt ->
            val x = xFor(pt.yearOffset)
            val y = yFor(pt.value)
            if (idx == 0) trendPath.moveTo(x, y) else trendPath.lineTo(x, y)
          }
          drawPath(
            path = trendPath,
            color = forecastColor,
            style =
              Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
              ),
          )
        }

        val historySlice = points.filter { !it.isForecast }
        if (historySlice.size > 1) {
          val histPath = Path()
          historySlice.forEachIndexed { idx, pt ->
            val x = xFor(pt.yearOffset)
            val y = yFor(pt.value)
            if (idx == 0) histPath.moveTo(x, y) else histPath.lineTo(x, y)
          }
          drawPath(
            path = histPath,
            color = historyColor,
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          historySlice.forEach { pt ->
            drawCircle(color = historyColor, radius = 4.dp.toPx(), center = Offset(xFor(pt.yearOffset), yFor(pt.value)))
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        ChartLegendChip(color = historyColor, label = "Passato certo")
        ChartLegendChip(color = GoldenOchre, label = "Cono di incertezza futuro")
      }
    }
  }
}

private fun DrawScope.drawChartAcorn(
  center: Offset,
  radius: Float,
  nutColor: Color,
  capColor: Color,
) {
  drawOval(
    color = nutColor,
    topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.35f),
    size = Size(radius * 1.44f, radius * 1.45f),
  )
  drawArc(
    color = capColor,
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = true,
    topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.72f),
    size = Size(radius * 1.7f, radius * 0.9f),
  )
}

@Composable
private fun ChartLegendChip(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
    Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
  }
}
