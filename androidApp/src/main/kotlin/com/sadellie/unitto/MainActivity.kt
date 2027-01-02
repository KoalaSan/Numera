/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2025 Elshan Agaev
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sadellie.unitto

import android.content.pm.PackageInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eygraber.uri.toKmpUri
import com.sadellie.unitto.core.datastore.UserPreferencesRepository
import com.sadellie.unitto.core.designsystem.HapticFeedbackManagerImpl
import com.sadellie.unitto.core.designsystem.LocalHapticFeedbackManager
import com.sadellie.unitto.core.designsystem.LocalWindowSize
import com.sadellie.unitto.core.designsystem.theme.LocalNumberTypography
import com.sadellie.unitto.core.designsystem.theme.numberTypographyUnitto
import com.sadellie.unitto.core.navigation.Route
import com.sadellie.unitto.core.ui.LocalSuiteUpdateCheck
import com.sadellie.unitto.core.ui.LocalSuiteReport
import es.koalasan.suite.report.SuiteReports
import es.koalasan.suite.update.SuiteUpdates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

internal class MainActivity : AppCompatActivity(), KoinComponent {

  @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    val uri = intent.data
    val deepLinkRoute = uri?.let { Route.extractRouteFromDeeplink(uri.toKmpUri()) }
    val userPrefsRepository by inject<UserPreferencesRepository>()
    val welcomePrefs = getSharedPreferences(FIRST_RUN_PREFS, MODE_PRIVATE)
    val install = installedPackageInfo()
    val showWelcome = shouldShowFirstRun(
      completed = welcomePrefs.getBoolean(FIRST_RUN_COMPLETED, false),
      firstInstallTime = install?.firstInstallTime,
      lastUpdateTime = install?.lastUpdateTime,
      hasDeepLink = deepLinkRoute != null,
    )

    setContent {
      var welcomePending by rememberSaveable { mutableStateOf(showWelcome) }
      var initialRouteId by rememberSaveable { mutableStateOf<String?>(null) }
      val prefs = userPrefsRepository.appPrefs.collectAsStateWithLifecycle(null).value

      // Check on entry to the foreground, including when returning from Home.
      // Adding the observer after setup also checks immediately in the current session.
      DisposableEffect(welcomePending) {
        val observer = LifecycleEventObserver { _, event ->
          if (event == Lifecycle.Event.ON_START) {
            SuiteUpdates.attach(
              this@MainActivity,
              "KoalaSan/Numera",
              canInstall = { lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) },
            )
          }
        }
        // Do not put an update prompt on top of the first-run configuration.
        if (!welcomePending) lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
      }

      LaunchedEffect(prefs?.enableKeepScreenOn) {
        val enableKeepScreenOn = prefs?.enableKeepScreenOn ?: return@LaunchedEffect
        if (enableKeepScreenOn) {
          this@MainActivity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          this@MainActivity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }
      val view = LocalView.current
      val hapticFeedbackManager =
        remember(prefs?.enableVibrations) {
          HapticFeedbackManagerImpl(view, prefs?.enableVibrations ?: false)
        }

      val numberTypography = numberTypographyUnitto()
      CompositionLocalProvider(
        LocalNumberTypography provides numberTypography,
        LocalWindowSize provides calculateWindowSizeClass(this@MainActivity),
        LocalHapticFeedbackManager provides hapticFeedbackManager,
        LocalSuiteUpdateCheck provides { SuiteUpdates.checkNow(this@MainActivity, "KoalaSan/Numera") },
        LocalSuiteReport provides { SuiteReports.show(this@MainActivity, "KoalaSan/Numera") },
      ) {
        val welcomeContent: (@Composable () -> Unit)? = if (welcomePending) {
          {
            val calculator = userPrefsRepository.calculatorPrefs.collectAsStateWithLifecycle(null).value
            if (prefs != null && calculator != null) {
              NumeraWelcomeScreen(
                initialStartRoute = prefs.startingScreen.routeId,
                initialRadians = calculator.radianMode,
                initialVibrations = prefs.enableVibrations,
                onFinish = { selection ->
                  if (selection != null) {
                    val startRoute = firstRunRoute(selection.startRouteId)
                    if (startRoute != null && startRoute != prefs.startingScreen) {
                      userPrefsRepository.updateStartingScreen(startRoute.routeId)
                    }
                    if (selection.radians != calculator.radianMode) {
                      userPrefsRepository.updateRadianMode(selection.radians)
                    }
                    if (selection.vibrations != prefs.enableVibrations) {
                      userPrefsRepository.updateVibrations(selection.vibrations)
                    }
                    initialRouteId = startRoute?.routeId
                  }
                  // Skipping records completion but never writes an application preference.
                  withContext(Dispatchers.IO) {
                    check(welcomePrefs.edit().putBoolean(FIRST_RUN_COMPLETED, true).commit())
                  }
                  welcomePending = false
                },
              )
            }
          }
        } else null
        App(
          deepLinkRoute = deepLinkRoute ?: firstRunRoute(initialRouteId),
          prefs = prefs,
          welcomeContent = welcomeContent,
        )
      }
    }
  }

  @Suppress("DEPRECATION")
  private fun installedPackageInfo(): PackageInfo? =
    runCatching { packageManager.getPackageInfo(packageName, 0) }.getOrNull()
}
