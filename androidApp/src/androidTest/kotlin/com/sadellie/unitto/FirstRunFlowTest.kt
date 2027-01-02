/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sadellie.unitto.core.datastore.UserPreferencesRepository
import com.sadellie.unitto.core.navigation.ConverterStartRoute
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class FirstRunFlowTest {
  @get:Rule val compose = createEmptyComposeRule()

  private val context: Context get() = ApplicationProvider.getApplicationContext()
  private val marker get() = context.getSharedPreferences(FIRST_RUN_PREFS, Context.MODE_PRIVATE)

  @Test fun setupPersistsSelectedPreferencesAndDoesNotReappear() {
    openWelcome().use { scenario ->
      val repo = GlobalContext.get().get<UserPreferencesRepository>()
      val initial = runBlocking { repo.appPrefs.first() }
      val expectedVibration = !initial.enableVibrations

      tap("numera_welcome_converter")
      tap("numera_welcome_degrees")
      tap("numera_welcome_vibration")
      tap("numera_welcome_continue")
      awaitCompletion()

      runBlocking {
        assertEquals(ConverterStartRoute(), repo.appPrefs.first().startingScreen)
        assertFalse(repo.calculatorPrefs.first().radianMode)
        assertEquals(expectedVibration, repo.appPrefs.first().enableVibrations)
      }

      scenario.recreate()
      compose.waitForIdle()
      assertTrue(marker.getBoolean(FIRST_RUN_COMPLETED, false))
      assertTrue(compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isEmpty())
    }

    ActivityScenario.launch(MainActivity::class.java).use {
      compose.waitForIdle()
      assertTrue(compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isEmpty())
    }
  }

  @Test fun skipDiscardsUncommittedSelectionsAndPersistsCompletion() {
    openWelcome().use {
      val repo = GlobalContext.get().get<UserPreferencesRepository>()
      val appBefore = runBlocking { repo.appPrefs.first() }
      val calculatorBefore = runBlocking { repo.calculatorPrefs.first() }
      val alternate = if (appBefore.startingScreen == ConverterStartRoute())
        "numera_welcome_calculator" else "numera_welcome_converter"
      tap(alternate)
      tap(if (calculatorBefore.radianMode) "numera_welcome_degrees" else "numera_welcome_radians")
      tap("numera_welcome_vibration")
      tap("numera_welcome_skip")
      awaitCompletion()
      runBlocking {
        val after = repo.appPrefs.first()
        assertEquals(appBefore.startingScreen, after.startingScreen)
        assertEquals(appBefore.enableVibrations, after.enableVibrations)
        assertEquals(calculatorBefore.radianMode, repo.calculatorPrefs.first().radianMode)
      }
    }
  }

  private fun openWelcome(): ActivityScenario<MainActivity> {
    // CI runs against the freshly-installed debug APK. Do not query GitHub during UI tests.
    assertTrue(marker.edit().remove(FIRST_RUN_COMPLETED).commit())
    context.getSharedPreferences("suite_updates", Context.MODE_PRIVATE).edit()
      .putLong("last_checked", System.currentTimeMillis()).commit()
    val scenario = ActivityScenario.launch(MainActivity::class.java)
    compose.waitUntil(20_000L) {
      compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isNotEmpty()
    }
    compose.onNodeWithTag("numera_welcome_title").assertIsDisplayed()
    return scenario
  }

  private fun tap(tag: String) {
    compose.onNodeWithTag(tag).performScrollTo().performClick()
  }

  private fun awaitCompletion() {
    compose.waitUntil(20_000L) {
      marker.getBoolean(FIRST_RUN_COMPLETED, false) &&
        compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isEmpty()
    }
  }
}
