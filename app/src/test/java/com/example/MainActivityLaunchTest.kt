package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityLaunchTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `all drawable bitmaps decode cleanly without throwing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val drawableIds =
      listOf(
        R.drawable.app_icon_acorn,
        R.drawable.app_icon_squirrel_fg,
        R.drawable.avatar_squirrel_1,
        R.drawable.avatar_squirrel_2,
        R.drawable.avatar_squirrel_3,
        R.drawable.avatar_squirrel_4,
        R.drawable.avatar_squirrel_5,
        R.drawable.avatar_squirrel_6,
        R.drawable.img_avatar_shop_banker,
        R.drawable.img_avatar_shop_explorer,
        R.drawable.img_avatar_shop_royal,
        R.drawable.img_bosco_rischi,
        R.drawable.img_brand_squirrel,
        R.drawable.img_mod_1_oak,
        R.drawable.img_mod_2_ppa,
        R.drawable.img_mod_3_log,
        R.drawable.img_mod_4_inflation,
        R.drawable.img_mod_6_exchange,
        R.drawable.img_mod_7_cagr,
        R.drawable.img_mod_7_ecb,
        R.drawable.img_mod_8_btp,
        R.drawable.img_mod_9_blackrock,
        R.drawable.img_mod_11_azioni,
        R.drawable.img_mod_12_diversificazione,
        R.drawable.img_mod_12_forecast,
        R.drawable.img_mod_13_bolle,
        R.drawable.img_mod_14_pianificazione,
      )
    drawableIds.forEach { resId ->
      val bmp = BitmapFactory.decodeResource(context.resources, resId)
      assertNotNull("Drawable resource $resId failed to decode", bmp)
    }
  }

  @Test
  fun `main activity launches and navigates across core tabs`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("continue_trail_button").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_simulator").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_indicators").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_quiz").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_emporio").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_trail").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("continue_trail_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("lesson_back_button").assertIsDisplayed()
  }
}
