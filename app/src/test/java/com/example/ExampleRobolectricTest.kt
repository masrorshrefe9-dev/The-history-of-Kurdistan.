package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.history.HistoryViewModel
import com.example.history.KurdishHistoryApp
import com.example.ui.theme.WeatherAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("مێژوویا کوردان", appName)
  }

  @Test
  fun `chapters list opens detail screen cleanly`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = HistoryViewModel(app)
    composeTestRule.setContent {
      WeatherAppTheme(darkTheme = true) {
        KurdishHistoryApp(viewModel = vm)
      }
    }

    composeTestRule.onNodeWithTag("chapter_card_anfal_1988").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("detail_back_button").assertIsDisplayed()
  }
}
