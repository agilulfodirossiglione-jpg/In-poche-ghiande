package com.example.domain

import kotlin.math.pow
import kotlin.math.sqrt

data class GrowthPoint(
  val year: Int,
  val nominalCompound: Double,
  val nominalSimple: Double,
  val realCompound: Double,
)

data class CagrSeriesPoint(
  val year: Int,
  val actualValue: Double,
  val smoothCagrValue: Double,
)

data class ForecastPoint(
  val yearOffset: Int,
  val value: Double,
  val upperBound: Double,
  val lowerBound: Double,
  val isForecast: Boolean,
)

object FinancialMathEngine {

  /**
   * Simulates how an initial stash of acorns evolves over [years] (e.g. 10-20 years)
   * comparing compound interest, simple interest, and inflation-adjusted real purchasing power.
   */
  fun simulateAcornGrowth(
    initialAcorns: Double,
    annualInterestRatePct: Double,
    annualInflationRatePct: Double,
    years: Int,
  ): List<GrowthPoint> {
    val safeYears = years.coerceIn(1, 30)
    val r = annualInterestRatePct / 100.0
    val inf = annualInflationRatePct / 100.0

    return (0..safeYears).map { year ->
      val compound = initialAcorns * (1.0 + r).pow(year.toDouble())
      val simple = initialAcorns * (1.0 + r * year.toDouble())
      val inflationFactor = (1.0 + inf).pow(year.toDouble()).coerceAtLeast(0.0001)
      val realCompound = compound / inflationFactor
      GrowthPoint(
        year = year,
        nominalCompound = compound,
        nominalSimple = simple,
        realCompound = realCompound,
      )
    }
  }

  /**
   * Computes Compound Annual Growth Rate as a percentage (e.g. 6.56 for 6.56%).
   */
  fun calculateCagrPct(initialValue: Double, finalValue: Double, years: Int): Double {
    if (initialValue <= 0.0 || finalValue <= 0.0 || years <= 0) return 0.0
    return ((finalValue / initialValue).pow(1.0 / years.toDouble()) - 1.0) * 100.0
  }

  /**
   * Generates both the jagged actual harvest series and the smooth CAGR curve from yearly returns.
   */
  fun simulateCagrSeries(
    initialValue: Double,
    yearlyReturnsPct: List<Double>,
  ): Pair<Double, List<CagrSeriesPoint>> {
    var current = initialValue
    val actualValues = mutableListOf(initialValue)
    yearlyReturnsPct.forEach { pct ->
      current *= (1.0 + pct / 100.0).coerceAtLeast(0.05)
      actualValues.add(current)
    }

    val years = yearlyReturnsPct.size.coerceAtLeast(1)
    val cagrPct = calculateCagrPct(initialValue, actualValues.last(), years)
    val cagrDecimal = cagrPct / 100.0

    val points =
      actualValues.mapIndexed { idx, actual ->
        val smooth = initialValue * (1.0 + cagrDecimal).pow(idx.toDouble())
        CagrSeriesPoint(year = idx, actualValue = actual, smoothCagrValue = smooth)
      }
    return cagrPct to points
  }

  /**
   * Simplified present-value BTP market price model per 100 acorns par value
   * showing the inverse relationship between market yield and bond price.
   */
  fun calculateBtpMarketPrice(
    couponRatePct: Double,
    marketYieldPct: Double,
    yearsToMaturity: Int = 10,
  ): Double {
    val par = 100.0
    val coupon = par * (couponRatePct / 100.0)
    val y = (marketYieldPct / 100.0).coerceAtLeast(0.002)
    var price = 0.0
    for (t in 1..yearsToMaturity) {
      price += coupon / (1.0 + y).pow(t.toDouble())
    }
    price += par / (1.0 + y).pow(yearsToMaturity.toDouble())
    return price
  }

  /**
   * Generates a 5-year historical acorn forest GDP trend followed by a widening
   * statistical confidence cone over [horizonYears].
   */
  fun simulateForecastCone(
    horizonYears: Int,
    uncertaintyMultiplier: Double,
  ): List<ForecastPoint> {
    val history = listOf(82.0, 88.0, 91.0, 96.0, 102.0)
    val slope = 4.9
    val lastVal = history.last()

    val historicalPoints =
      history.mapIndexed { index, value ->
        ForecastPoint(
          yearOffset = index - (history.size - 1),
          value = value,
          upperBound = value,
          lowerBound = value,
          isForecast = false,
        )
      }

    val futurePoints =
      (1..horizonYears.coerceIn(1, 15)).map { step ->
        val expected = lastVal + slope * step
        val spread = 3.5 * sqrt(step.toDouble()) * uncertaintyMultiplier
        ForecastPoint(
          yearOffset = step,
          value = expected,
          upperBound = expected + spread,
          lowerBound = (expected - spread).coerceAtLeast(20.0),
          isForecast = true,
        )
      }

    return historicalPoints + futurePoints
  }

  /**
   * Standard French amortization monthly payment for a mortgage of [principalEuro]
   * at nominal [annualRatePct] over [years], used to demonstrate ECB rate transmission.
   */
  fun calculateMonthlyMortgagePayment(
    principalEuro: Double,
    annualRatePct: Double,
    years: Int,
  ): Double {
    val months = (years * 12).coerceAtLeast(1)
    if (annualRatePct <= 0.0) return principalEuro / months
    val monthlyRate = (annualRatePct / 100.0) / 12.0
    val factor = (1.0 + monthlyRate).pow(months.toDouble())
    return principalEuro * (monthlyRate * factor) / (factor - 1.0)
  }
}
