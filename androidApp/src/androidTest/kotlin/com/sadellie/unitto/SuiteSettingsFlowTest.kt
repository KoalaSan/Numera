/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import android.view.KeyEvent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sadellie.unitto.core.datastore.UserPreferencesRepository
import io.github.sadellie.themmo.core.ThemingMode
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class SuiteSettingsFlowTest {
  @get:Rule val compose = createEmptyComposeRule()

  @Test fun settingsFromDrawerPreservesRoutesAndPreferencesAndShowsNumeraCredits() {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val oldLocale = AppCompatDelegate.getApplicationLocales()
    // Locale switch is confined to the test process and restored afterwards.
    try {
      ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        scenario.onActivity { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es")) }
        println("SuiteSettings: waiting for Spanish UI after activity locale change")
        try {
          compose.waitUntil(20_000L) {
            compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isNotEmpty() ||
              runCatching { compose.onNodeWithContentDescription("Abrir menú").fetchSemanticsNode() }.isSuccess
          }
        } catch (error: Throwable) {
          screenshot("00-locale-failure")
          throw error
        }
        if (compose.onAllNodesWithTag("numera_welcome_title").fetchSemanticsNodes().isNotEmpty()) {
          compose.onNodeWithTag("numera_welcome_skip").performScrollTo().performClick()
        }
        println("SuiteSettings: opening real drawer")
        compose.onNodeWithContentDescription("Abrir menú").performClick()
        compose.onNodeWithText("Ajustes").performClick()
        awaitTag("suite_settings_header")

        val repo = GlobalContext.get().get<UserPreferencesRepository>()
        val original = runBlocking { repo.appPrefs.first() }
        try {
          runBlocking {
            repo.updateDynamicTheme(false)
            repo.updateThemingMode(ThemingMode.FORCE_LIGHT)
          }
          compose.waitForIdle()
          screenshot("01-settings-light-es")

          // User-facing appearance route and back navigation.
          tap("suite_settings_appearance")
          compose.waitUntil(15_000L) {
            compose.onAllNodesWithText("Colores dinámicos").fetchSemanticsNodes().isNotEmpty()
          }
          back(scenario)
          awaitTag("suite_settings_header")

          // All app preference navigation entries remain wired.
          for ((tag, title) in listOf(
            "suite_settings_start" to "Pantalla inicial",
            "suite_settings_format" to "Formato",
            "suite_settings_calculator" to "Calculadora",
            "suite_settings_converter" to "Convertidor de unidades",
            "suite_settings_backup" to "Copia de seguridad",
          )) {
            tap(tag)
            compose.waitUntil(15_000L) {
              compose.onAllNodesWithTag("suite_settings_header").fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
            }
            back(scenario)
            awaitTag("suite_settings_header")
          }

          tap("suite_settings_vibration")
          compose.waitUntil(10_000L) { runBlocking { repo.appPrefs.first().enableVibrations } != original.enableVibrations }
          assertEquals(!original.enableVibrations, runBlocking { repo.appPrefs.first().enableVibrations })
          tap("suite_settings_keep_screen_on")
          compose.waitUntil(10_000L) { runBlocking { repo.appPrefs.first().enableKeepScreenOn } != original.enableKeepScreenOn }
          assertEquals(!original.enableKeepScreenOn, runBlocking { repo.appPrefs.first().enableKeepScreenOn })

          // Manual update and reporting are real callbacks, not imaginary destinations.
          compose.onNodeWithTag("suite_settings_auto_update").performScrollTo().assertIsDisplayed()
          compose.onNodeWithTag("suite_settings_update").performScrollTo().assertHasClickAction()
          screenshot("02-settings-updates-es")
          tap("suite_settings_report")
          // Native report dialog is opened locally only; never submit or share a report in tests.
          compose.waitUntil(10_000L) {
            val window = instrumentation.uiAutomation.rootInActiveWindow
            window?.findAccessibilityNodeInfosByText("Reportar un problema")?.isNotEmpty() == true ||
              window?.findAccessibilityNodeInfosByText("Report a problem")?.isNotEmpty() == true
          }
          instrumentation.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
          compose.waitForIdle()
          compose.onNodeWithTag("suite_settings_privacy").performScrollTo().assertHasClickAction()
          compose.onNodeWithTag("suite_settings_about").performScrollTo().assertIsDisplayed()
          screenshot("03-settings-diagnostics-es")

          tap("suite_settings_about")
          awaitTag("suite_about_identity")
          compose.onNodeWithText("Adaptación y mantenimiento: Nicolás Rivas (@KoalaSan)", substring = true).assertExists()
          screenshot("04-about-light-es")
          compose.onNodeWithTag("suite_about_gpl").performScrollTo().assertHasClickAction()
          compose.onNodeWithTag("suite_about_upstream").performScrollTo().assertIsDisplayed()
          compose.onNodeWithText("Basada en Unitto").assertExists()
          screenshot("05-about-credits-es")
          tap("suite_about_licenses")
          back(scenario)
          awaitTag("suite_about_identity")
          back(scenario)
          awaitTag("suite_settings_header")

          runBlocking { repo.updateThemingMode(ThemingMode.FORCE_DARK) }
          compose.onNodeWithTag("suite_settings_header").performScrollTo().assertIsDisplayed()
          screenshot("06-settings-dark-es")
          runBlocking { repo.updateDynamicTheme(true) }
          compose.waitForIdle()
          screenshot("07-settings-dynamic-es")
          assertTrue(runBlocking { repo.appPrefs.first().enableDynamicTheme })
        } finally {
          runBlocking {
            repo.updateVibrations(original.enableVibrations)
            repo.updateEnableKeepScreenOn(original.enableKeepScreenOn)
            repo.updateThemingMode(original.themingMode)
            repo.updateDynamicTheme(original.enableDynamicTheme)
          }
        }
      }
    } finally {
      instrumentation.runOnMainSync { AppCompatDelegate.setApplicationLocales(oldLocale) }
    }
  }

  private fun awaitTag(tag: String) {
    println("SuiteSettings: waiting for $tag")
    compose.waitUntil(20_000L) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
  }

  private fun tap(tag: String) {
    println("SuiteSettings: tapping $tag")
    compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
  }

  private fun back(scenario: ActivityScenario<MainActivity>) {
    scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
    compose.waitForIdle()
  }

  private fun screenshot(name: String) {
    compose.waitForIdle()
    // Store screenshots outside app data so Gradle may uninstall the test app
    // afterwards without losing the images. The emulator contains only test data.
    val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
    ParcelFileDescriptor.AutoCloseInputStream(
      automation.executeShellCommand("mkdir -p /data/local/tmp/numera-settings-evidence")
    ).use { it.readBytes() }
    ParcelFileDescriptor.AutoCloseInputStream(
      automation.executeShellCommand("screencap -p /data/local/tmp/numera-settings-evidence/$name.png")
    ).use { it.readBytes() }
  }
}
