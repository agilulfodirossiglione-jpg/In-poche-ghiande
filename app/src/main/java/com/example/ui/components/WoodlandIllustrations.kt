package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.MiniGameType
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenLight
import com.example.ui.theme.GoldenOchre
import com.example.ui.theme.IllustrationIvory
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.TerracottaCopper
import com.example.ui.theme.TerracottaSoft

data class HabitQuickAccess(
  val streakDays: Int,
  val todayCompleted: Boolean,
  val claimableMissions: Int,
  val onOpenHabits: () -> Unit,
)

val LocalHabitQuickAccess = staticCompositionLocalOf<HabitQuickAccess?> { null }

@Composable
fun EditorialBrandHeader(
  subtitle: String,
  badgeText: String,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  val habitAccess = LocalHabitQuickAccess.current
  val openHabitsCd = stringResource(R.string.cd_open_habits)
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f).padding(end = 8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = IllustrationIvory,
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.size(42.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_brand_squirrel),
              contentDescription = "Icona Economia in Poche Ghiande",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
          }
          Column {
            Text(
              text = "Economia in Poche Ghiande",
              style = MaterialTheme.typography.titleMedium,
              color = BarkBrown,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = subtitle.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = InkMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (habitAccess != null) {
            Box(
              modifier =
                Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .clickable(onClick = habitAccess.onOpenHabits)
                  .semantics { contentDescription = openHabitsCd }
                  .testTag("open_habits_button"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color =
                  if (habitAccess.todayCompleted) TerracottaSoft
                  else MaterialTheme.colorScheme.background,
                border =
                  BorderStroke(
                    width = 1.dp,
                    color =
                      if (habitAccess.todayCompleted || habitAccess.claimableMissions > 0) {
                        TerracottaCopper.copy(alpha = 0.55f)
                      } else {
                        woodland.cardBorder
                      },
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint =
                      if (habitAccess.streakDays > 0) TerracottaCopper
                      else InkMuted,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = "${habitAccess.streakDays}g",
                    style = MaterialTheme.typography.labelSmall,
                    color = BarkBrown,
                  )
                  if (habitAccess.claimableMissions > 0) {
                    Box(
                      modifier =
                        Modifier.size(7.dp)
                          .clip(CircleShape)
                          .background(GoldenOchre),
                    )
                  }
                }
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, woodland.cardBorder),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = BarkBrown,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }
      HorizontalDivider(color = woodland.cardBorder)
    }
  }
}

fun avatarDrawableRes(avatarId: Int): Int =
  when (avatarId) {
    1 -> R.drawable.avatar_squirrel_1
    2 -> R.drawable.avatar_squirrel_2
    3 -> R.drawable.avatar_squirrel_3
    4 -> R.drawable.avatar_squirrel_4
    5 -> R.drawable.avatar_squirrel_5
    6 -> R.drawable.avatar_squirrel_6
    7 -> R.drawable.img_avatar_shop_banker
    8 -> R.drawable.img_avatar_shop_explorer
    9 -> R.drawable.img_avatar_shop_royal
    else -> R.drawable.avatar_squirrel_1
  }

@Composable
fun LessonVisualHeader(
  miniGameType: MiniGameType,
  caption: String,
  modifier: Modifier = Modifier,
  moduleId: Int? = null,
) {
  val woodland = LocalWoodlandColors.current
  val userImageRes: Int? =
    when (moduleId) {
      11 -> R.drawable.img_mod_11_azioni
      12 -> R.drawable.img_mod_12_diversificazione
      13 -> R.drawable.img_mod_13_bolle
      14 -> R.drawable.img_mod_14_pianificazione
      else ->
        when (miniGameType) {
          MiniGameType.GDP_BASKET -> R.drawable.img_mod_1_oak
          MiniGameType.GDP_PPA_PER_CAPITA -> R.drawable.img_mod_2_ppa
          MiniGameType.LOG_SCALE_EXPLORER -> R.drawable.img_mod_3_log
          MiniGameType.INFLATION_THERMOSTAT -> R.drawable.img_mod_4_inflation
          MiniGameType.ECB_RATES_TRANSMISSION -> R.drawable.img_mod_7_ecb
          MiniGameType.EXCHANGE_BALANCE_SCALE -> R.drawable.img_mod_6_exchange
          MiniGameType.INTEREST_ACORN_SIMULATOR,
          MiniGameType.CAGR_ROLLER_COASTER -> R.drawable.img_mod_7_cagr
          MiniGameType.BTP_PRICE_YIELD_SEESAW -> R.drawable.img_mod_8_btp
          MiniGameType.BLACKROCK_ETF_ALLOCATOR -> R.drawable.img_mod_9_blackrock
          MiniGameType.FORECAST_CONFIDENCE_CONE -> R.drawable.img_mod_12_forecast
          else -> null
        }
    }

  Column(modifier = modifier.fillMaxWidth()) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = IllustrationIvory,
      border = BorderStroke(1.dp, woodland.cardBorder),
      modifier =
        Modifier.fillMaxWidth()
          .height(225.dp)
          .semantics { contentDescription = caption },
    ) {
      Box(
        modifier = Modifier.fillMaxSize().background(IllustrationIvory),
        contentAlignment = Alignment.Center,
      ) {
        if (userImageRes != null) {
          Image(
            painter = painterResource(id = userImageRes),
            contentDescription = caption,
            modifier = Modifier.fillMaxSize().padding(8.dp),
            contentScale = ContentScale.Fit,
          )
        } else {
          Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            when (miniGameType) {
              MiniGameType.GDP_PPA_PER_CAPITA -> drawPpaBasketsScene()
              MiniGameType.LOG_SCALE_EXPLORER -> drawLogVsLinearScene()
              MiniGameType.ECB_RATES_TRANSMISSION -> drawEcbMonetaryScene()
              MiniGameType.INTEREST_ACORN_SIMULATOR -> drawSnowballAcornScene()
              MiniGameType.PMI_INDICATORS_GAUGE -> drawPmiDashboardScene()
              MiniGameType.STATISTICAL_SURVEY_BUILDER -> drawSurveyStepsScene()
              else -> Unit
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = caption,
      style = MaterialTheme.typography.bodySmall,
      color = InkMuted,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
  }
}

private fun DrawScope.drawAcorn(
  center: Offset,
  radius: Float,
  nutColor: Color = GoldenOchre,
  capColor: Color = BarkBrown,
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
  drawLine(
    color = capColor,
    start = Offset(center.x, center.y - radius * 0.7f),
    end = Offset(center.x + radius * 0.16f, center.y - radius * 1.05f),
    strokeWidth = radius * 0.18f,
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawGdpForestScene() {
  val w = size.width
  val h = size.height
  // Clean ground horizon
  drawLine(
    color = BarkBrown.copy(alpha = 0.25f),
    start = Offset(w * 0.06f, h * 0.88f),
    end = Offset(w * 0.94f, h * 0.88f),
    strokeWidth = 2.dp.toPx(),
    cap = StrokeCap.Round,
  )
  // Grand Oak on left
  drawRect(color = BarkBrown, topLeft = Offset(w * 0.20f, h * 0.44f), size = Size(w * 0.08f, h * 0.44f))
  drawCircle(color = ForestGreenLight, radius = h * 0.27f, center = Offset(w * 0.24f, h * 0.34f))
  drawCircle(color = ForestGreen, radius = h * 0.20f, center = Offset(w * 0.15f, h * 0.42f))
  drawCircle(color = GoldenOchre, radius = h * 0.13f, center = Offset(w * 0.33f, h * 0.39f))

  // Small Hazel Grove on right
  drawRect(color = BarkBrown, topLeft = Offset(w * 0.72f, h * 0.64f), size = Size(w * 0.042f, h * 0.24f))
  drawCircle(color = TerracottaCopper, radius = h * 0.15f, center = Offset(w * 0.74f, h * 0.56f))

  // Falling acorns
  drawAcorn(Offset(w * 0.47f, h * 0.78f), 14.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.56f, h * 0.81f), 12.dp.toPx(), TerracottaCopper, BarkBrown)
  drawAcorn(Offset(w * 0.86f, h * 0.80f), 12.dp.toPx(), GoldenOchre, BarkBrown)
}

private fun DrawScope.drawInflationThermostatScene() {
  val w = size.width
  val h = size.height
  // Clean thermometer
  drawRoundRect(
    color = BarkBrown.copy(alpha = 0.14f),
    topLeft = Offset(w * 0.18f, h * 0.10f),
    size = Size(24.dp.toPx(), h * 0.68f),
    cornerRadius = CornerRadius(12.dp.toPx()),
  )
  drawRoundRect(
    color = TerracottaCopper,
    topLeft = Offset(w * 0.18f + 5.dp.toPx(), h * 0.26f),
    size = Size(14.dp.toPx(), h * 0.52f),
    cornerRadius = CornerRadius(7.dp.toPx()),
  )
  drawCircle(color = TerracottaCopper, radius = 17.dp.toPx(), center = Offset(w * 0.18f + 12.dp.toPx(), h * 0.80f))

  // Acorn pantry
  drawRoundRect(
    color = BarkBrown.copy(alpha = 0.14f),
    topLeft = Offset(w * 0.44f, h * 0.22f),
    size = Size(w * 0.36f, h * 0.65f),
    cornerRadius = CornerRadius(16.dp.toPx()),
  )
  drawAcorn(Offset(w * 0.55f, h * 0.44f), 14.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.68f, h * 0.48f), 14.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.61f, h * 0.70f), 14.dp.toPx(), ForestGreen, BarkBrown)

  // Escaping mouse silhouette
  drawOval(color = BarkBrown.copy(alpha = 0.78f), topLeft = Offset(w * 0.83f, h * 0.73f), size = Size(26.dp.toPx(), 15.dp.toPx()))
  drawCircle(color = BarkBrown.copy(alpha = 0.78f), radius = 6.dp.toPx(), center = Offset(w * 0.85f, h * 0.71f))
}

private fun DrawScope.drawSnowballAcornScene() {
  val w = size.width
  val h = size.height
  val start = Offset(w * 0.10f, h * 0.84f)
  val simpleEnd = Offset(w * 0.88f, h * 0.52f)

  drawLine(
    color = GoldenOchre,
    start = start,
    end = simpleEnd,
    strokeWidth = 3.5.dp.toPx(),
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
  )
  val path =
    Path().apply {
      moveTo(start.x, start.y)
      quadraticTo(w * 0.58f, h * 0.76f, w * 0.88f, h * 0.14f)
    }
  drawPath(
    path = path,
    color = ForestGreen,
    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  drawAcorn(Offset(w * 0.14f, h * 0.78f), 11.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.86f, h * 0.22f), 19.dp.toPx(), TerracottaCopper, BarkBrown)
}

private fun DrawScope.drawCagrCurveScene() {
  val w = size.width
  val h = size.height
  val pts =
    listOf(
      Offset(w * 0.10f, h * 0.80f),
      Offset(w * 0.29f, h * 0.42f),
      Offset(w * 0.48f, h * 0.72f),
      Offset(w * 0.68f, h * 0.28f),
      Offset(w * 0.88f, h * 0.18f),
    )
  val jagged = Path()
  pts.forEachIndexed { idx, offset -> if (idx == 0) jagged.moveTo(offset.x, offset.y) else jagged.lineTo(offset.x, offset.y) }
  drawPath(
    path = jagged,
    color = TerracottaCopper,
    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  drawLine(
    color = ForestGreen,
    start = pts.first(),
    end = pts.last(),
    strokeWidth = 3.5.dp.toPx(),
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f)),
  )
  drawAcorn(pts.last(), 16.dp.toPx(), GoldenOchre, BarkBrown)
}

private fun DrawScope.drawPpaBasketsScene() {
  val w = size.width
  val h = size.height
  // Two equal shopping baskets representing purchasing power parity across different populations
  drawRoundRect(
    color = BarkBrown.copy(alpha = 0.14f),
    topLeft = Offset(w * 0.10f, h * 0.34f),
    size = Size(w * 0.32f, h * 0.48f),
    cornerRadius = CornerRadius(14.dp.toPx()),
  )
  drawRoundRect(
    color = ForestGreen.copy(alpha = 0.16f),
    topLeft = Offset(w * 0.58f, h * 0.34f),
    size = Size(w * 0.32f, h * 0.48f),
    cornerRadius = CornerRadius(14.dp.toPx()),
  )
  drawAcorn(Offset(w * 0.21f, h * 0.58f), 14.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.32f, h * 0.60f), 12.dp.toPx(), TerracottaCopper, BarkBrown)
  drawAcorn(Offset(w * 0.69f, h * 0.58f), 14.dp.toPx(), ForestGreen, BarkBrown)
  drawAcorn(Offset(w * 0.80f, h * 0.60f), 12.dp.toPx(), GoldenOchre, BarkBrown)
  // Equality bridge
  drawLine(
    color = ForestGreen,
    start = Offset(w * 0.45f, h * 0.54f),
    end = Offset(w * 0.55f, h * 0.54f),
    strokeWidth = 3.5.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = ForestGreen,
    start = Offset(w * 0.45f, h * 0.64f),
    end = Offset(w * 0.55f, h * 0.64f),
    strokeWidth = 3.5.dp.toPx(),
    cap = StrokeCap.Round,
  )
}

private fun DrawScope.drawLogVsLinearScene() {
  val w = size.width
  val h = size.height
  drawLine(
    color = BarkBrown.copy(alpha = 0.3f),
    start = Offset(w * 0.08f, h * 0.85f),
    end = Offset(w * 0.92f, h * 0.85f),
    strokeWidth = 2.dp.toPx(),
  )
  // Straight log-scale parallel lines for big & small economies
  drawLine(
    color = ForestGreen,
    start = Offset(w * 0.12f, h * 0.62f),
    end = Offset(w * 0.88f, h * 0.22f),
    strokeWidth = 4.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = TerracottaCopper,
    start = Offset(w * 0.12f, h * 0.80f),
    end = Offset(w * 0.88f, h * 0.40f),
    strokeWidth = 4.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawAcorn(Offset(w * 0.88f, h * 0.22f), 13.dp.toPx(), GoldenOchre, BarkBrown)
  drawAcorn(Offset(w * 0.88f, h * 0.40f), 11.dp.toPx(), TerracottaCopper, BarkBrown)
}

private fun DrawScope.drawPmiDashboardScene() {
  val w = size.width
  val h = size.height
  val center = Offset(w * 0.5f, h * 0.78f)
  val radius = h * 0.56f
  // Left contraction arc (< 50)
  drawArc(
    color = TerracottaCopper,
    startAngle = 180f,
    sweepAngle = 90f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2, radius * 2),
    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
  )
  // Right expansion arc (>= 50)
  drawArc(
    color = ForestGreen,
    startAngle = 270f,
    sweepAngle = 90f,
    useCenter = false,
    topLeft = Offset(center.x - radius, center.y - radius),
    size = Size(radius * 2, radius * 2),
    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
  )
  // Needle pointing into expansion
  drawLine(
    color = BarkBrown,
    start = center,
    end = Offset(center.x + radius * 0.55f, center.y - radius * 0.68f),
    strokeWidth = 4.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawCircle(color = GoldenOchre, radius = 9.dp.toPx(), center = center)
}

private fun DrawScope.drawSurveyStepsScene() {
  val w = size.width
  val h = size.height
  val stepColors = listOf(GoldenOchre, TerracottaCopper, ForestGreenLight, ForestGreen)
  stepColors.forEachIndexed { idx, col ->
    val x = w * (0.14f + idx * 0.24f)
    val y = h * (0.72f - idx * 0.14f)
    if (idx < stepColors.lastIndex) {
      val nextX = w * (0.14f + (idx + 1) * 0.24f)
      val nextY = h * (0.72f - (idx + 1) * 0.14f)
      drawLine(
        color = BarkBrown.copy(alpha = 0.28f),
        start = Offset(x, y),
        end = Offset(nextX, nextY),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
    drawCircle(color = col, radius = 17.dp.toPx(), center = Offset(x, y))
  }
}

private fun DrawScope.drawEcbMonetaryScene() {
  val w = size.width
  val h = size.height
  val source = Offset(w * 0.50f, h * 0.23f)
  val leftNode = Offset(w * 0.18f, h * 0.75f)
  val centerNode = Offset(w * 0.50f, h * 0.78f)
  val rightNode = Offset(w * 0.82f, h * 0.75f)

  // Transmission channels from Central Oak (ECB) to Mortgage, Savings, and Inflation
  listOf(leftNode, centerNode, rightNode).forEach { target ->
    drawLine(
      color = ForestGreen.copy(alpha = 0.45f),
      start = source,
      end = target,
      strokeWidth = 3.5.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
      cap = StrokeCap.Round,
    )
  }

  // Central Bank dial (Frankfurt Oak)
  drawCircle(color = ForestGreen.copy(alpha = 0.16f), radius = 34.dp.toPx(), center = source)
  drawCircle(color = ForestGreen, radius = 24.dp.toPx(), center = source)
  drawCircle(color = GoldenOchre, radius = 9.dp.toPx(), center = source)

  // 3 target pillars: Euribor/Mortgage, Deposits, Prices
  drawRoundRect(
    color = TerracottaCopper.copy(alpha = 0.22f),
    topLeft = Offset(leftNode.x - 24.dp.toPx(), leftNode.y - 20.dp.toPx()),
    size = Size(48.dp.toPx(), 40.dp.toPx()),
    cornerRadius = CornerRadius(12.dp.toPx()),
  )
  drawAcorn(leftNode, 12.dp.toPx(), TerracottaCopper, BarkBrown)

  drawRoundRect(
    color = GoldenOchre.copy(alpha = 0.24f),
    topLeft = Offset(centerNode.x - 24.dp.toPx(), centerNode.y - 20.dp.toPx()),
    size = Size(48.dp.toPx(), 40.dp.toPx()),
    cornerRadius = CornerRadius(12.dp.toPx()),
  )
  drawAcorn(centerNode, 12.dp.toPx(), GoldenOchre, BarkBrown)

  drawRoundRect(
    color = ForestGreenLight.copy(alpha = 0.24f),
    topLeft = Offset(rightNode.x - 24.dp.toPx(), rightNode.y - 20.dp.toPx()),
    size = Size(48.dp.toPx(), 40.dp.toPx()),
    cornerRadius = CornerRadius(12.dp.toPx()),
  )
  drawAcorn(rightNode, 12.dp.toPx(), ForestGreen, BarkBrown)
}

