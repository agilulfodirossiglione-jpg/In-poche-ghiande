package com.example

import com.example.domain.CurriculumCatalog
import com.example.domain.FinancialMathEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialMathEngineTest {

  @Test
  fun compoundGrowthExceedsSimpleOverTenToTwentyYears() {
    val points =
      FinancialMathEngine.simulateAcornGrowth(
        initialAcorns = 100.0,
        annualInterestRatePct = 10.0,
        annualInflationRatePct = 3.0,
        years = 20,
      )
    assertEquals(21, points.size)
    val year10 = points[10]
    val year20 = points[20]
    assertTrue(year10.nominalCompound > year10.nominalSimple)
    assertTrue(year20.nominalCompound > year20.nominalSimple)
    assertTrue(year20.realCompound < year20.nominalCompound)
    assertEquals(100.0, points[0].nominalCompound, 0.001)
  }

  @Test
  fun cagrMatchesPromptExample() {
    // 100 -> -20% (80) -> +25% (100) -> +21% (121) => CAGR = 6.56%
    val (cagr, series) = FinancialMathEngine.simulateCagrSeries(100.0, listOf(-20.0, 25.0, 21.0))
    assertEquals(6.56, cagr, 0.05)
    assertEquals(121.0, series.last().actualValue, 0.01)
    assertEquals(121.0, series.last().smoothCagrValue, 0.01)
  }

  @Test
  fun btpPriceMovesInverselyToMarketYield() {
    val priceAtLowerYield = FinancialMathEngine.calculateBtpMarketPrice(4.0, 2.5, 10)
    val priceAtParYield = FinancialMathEngine.calculateBtpMarketPrice(4.0, 4.0, 10)
    val priceAtHigherYield = FinancialMathEngine.calculateBtpMarketPrice(4.0, 6.0, 10)
    assertTrue(priceAtLowerYield > priceAtParYield)
    assertEquals(100.0, priceAtParYield, 0.05)
    assertTrue(priceAtHigherYield < priceAtParYield)
  }

  @Test
  fun forecastConeWidensOverTime() {
    val points = FinancialMathEngine.simulateForecastCone(horizonYears = 10, uncertaintyMultiplier = 1.0)
    val future = points.filter { it.isForecast }
    val firstSpread = future.first().upperBound - future.first().lowerBound
    val lastSpread = future.last().upperBound - future.last().lowerBound
    assertTrue(lastSpread > firstSpread)
  }

  @Test
  fun mortgagePaymentRisesWithEcbRates() {
    val lowRatePayment = FinancialMathEngine.calculateMonthlyMortgagePayment(150_000.0, 1.5, 25)
    val highRatePayment = FinancialMathEngine.calculateMonthlyMortgagePayment(150_000.0, 5.0, 25)
    assertEquals(600.0, lowRatePayment, 10.0)
    assertEquals(877.0, highRatePayment, 10.0)
    assertTrue(highRatePayment > lowRatePayment)
  }

  @Test
  fun curriculumHasFourteenUnifiedModulesAndFiveQuizQuestions() {
    assertEquals(14, CurriculumCatalog.lessons.size)
    assertEquals(5, CurriculumCatalog.finalQuizQuestions.size)
    assertEquals(11, CurriculumCatalog.economicIndicators.size)
    assertEquals(5, CurriculumCatalog.scaleComparisonRows.size)
    assertEquals(6, CurriculumCatalog.avatars.size)
    assertEquals(1, CurriculumCatalog.highestUnlockedAvatar(0).id)
    assertEquals(3, CurriculumCatalog.highestUnlockedAvatar(350).id)
    assertEquals(6, CurriculumCatalog.highestUnlockedAvatar(1200).id)

    CurriculumCatalog.lessons.forEachIndexed { index, module ->
      assertEquals(index + 1, module.id)
      assertEquals(index + 1, module.number)
      assertTrue(module.podcastAudioResId != null)
      assertTrue(module.checkpoint.correctIndex in module.checkpoint.options.indices)
      assertTrue(module.squirrelStory.length >= 200)
      assertTrue(module.realMechanisms.length >= 150)
      assertTrue(module.evidenceAndFoundations.length >= 100)
      assertTrue(module.concreteImpact.length >= 80)
      assertTrue(!module.squirrelStory.contains("$"))
      assertTrue(!module.realMechanisms.contains("$"))
      assertTrue(!module.evidenceAndFoundations.contains("$"))
      assertTrue(!module.concreteImpact.contains("$"))
    }
  }

  @Test
  fun speechSanitizerStripsMarkdownAndChunksLongStories() {
    val firstModule = CurriculumCatalog.lessons.first()
    val sanitized = com.example.ui.components.sanitizeTextForSpeech(firstModule.realMechanisms)
    assertTrue(!sanitized.contains("**"))
    assertTrue(!sanitized.contains("Y = C + I + G + NX"))
    assertTrue(sanitized.contains("Y uguale C più I più G più NX"))

    val chunks = com.example.ui.components.buildSpeechChunks(firstModule.squirrelStory)
    assertTrue(chunks.isNotEmpty())
    assertTrue(chunks.all { it.length <= 500 })
  }

  @Test
  fun formatAudioTimeFormatsMinutesAndSeconds() {
    assertEquals("00:00", com.example.ui.components.formatAudioTime(0))
    assertEquals("00:00", com.example.ui.components.formatAudioTime(-500))
    assertEquals("01:24", com.example.ui.components.formatAudioTime(84_000))
    assertEquals("12:05", com.example.ui.components.formatAudioTime(725_500))
  }
}
