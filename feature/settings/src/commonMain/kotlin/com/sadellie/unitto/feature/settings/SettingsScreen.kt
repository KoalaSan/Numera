/*
 * Unitto is a calculator for Android
 * Copyright (c) 2022-2026 Elshan Agaev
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

package com.sadellie.unitto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sadellie.unitto.core.common.Config
import com.sadellie.unitto.core.common.collectAsStateWithLifecycleKMP
import com.sadellie.unitto.core.designsystem.LocalWindowSize
import com.sadellie.unitto.core.designsystem.icons.symbols.BacklightHigh
import com.sadellie.unitto.core.designsystem.icons.symbols.Cached
import com.sadellie.unitto.core.designsystem.icons.symbols.Calculate
import com.sadellie.unitto.core.designsystem.icons.symbols.Help
import com.sadellie.unitto.core.designsystem.icons.symbols.History
import com.sadellie.unitto.core.designsystem.icons.symbols.Home
import com.sadellie.unitto.core.designsystem.icons.symbols.Info
import com.sadellie.unitto.core.designsystem.icons.symbols.NewReleases
import com.sadellie.unitto.core.designsystem.icons.symbols.Palette
import com.sadellie.unitto.core.designsystem.icons.symbols.Policy
import com.sadellie.unitto.core.designsystem.icons.symbols.RestorePage
import com.sadellie.unitto.core.designsystem.icons.symbols.SwapHoriz
import com.sadellie.unitto.core.designsystem.icons.symbols.Symbols
import com.sadellie.unitto.core.designsystem.icons.symbols.Vibration
import com.sadellie.unitto.core.designsystem.icons.symbols._123
import com.sadellie.unitto.core.navigation.Route
import com.sadellie.unitto.core.ui.AndroidExclusiveDialog
import com.sadellie.unitto.core.ui.DrawerButton
import com.sadellie.unitto.core.ui.EmptyScreen
import com.sadellie.unitto.core.ui.LocalSuiteUpdateCheck
import com.sadellie.unitto.core.ui.LocalSuiteReport
import com.sadellie.unitto.core.ui.LocalPlatform
import com.sadellie.unitto.core.ui.Platform
import com.sadellie.unitto.core.ui.ScaffoldWithLargeTopBar
import com.sadellie.unitto.core.ui.SuiteSettingsAction
import com.sadellie.unitto.core.ui.SuiteSettingsHeader
import com.sadellie.unitto.core.ui.SuiteSettingsInfo
import com.sadellie.unitto.core.ui.SuiteSettingsSection
import com.sadellie.unitto.core.ui.SuiteSettingsToggle
import com.sadellie.unitto.core.ui.rememberLinkOpener
import com.sadellie.unitto.feature.settings.components.NumeraAppIcon
import com.sadellie.unitto.feature.settings.navigation.AboutRoute
import com.sadellie.unitto.feature.settings.navigation.BackupRoute
import com.sadellie.unitto.feature.settings.navigation.CalculatorSettingsRoute
import com.sadellie.unitto.feature.settings.navigation.ConverterSettingsRoute
import com.sadellie.unitto.feature.settings.navigation.DisplayRoute
import com.sadellie.unitto.feature.settings.navigation.FormattingRoute
import com.sadellie.unitto.feature.settings.navigation.StartingScreenRoute
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import unitto.core.common.generated.resources.*

@Composable
internal fun SettingsRoute(openDrawer: () -> Unit, navControllerAction: (route: Route) -> Unit) {
  val viewModel: SettingsViewModel = koinViewModel()
  var showAndroidExclusiveDialog by rememberSaveable { mutableStateOf(false) }
  val platform = LocalPlatform.current

  when (val uiState: SettingsUIState = viewModel.uiState.collectAsStateWithLifecycleKMP().value) {
    SettingsUIState.Loading -> EmptyScreen()
    is SettingsUIState.Ready ->
      SettingsScreen(
        uiState = uiState,
        openDrawer = openDrawer,
        navControllerAction = navControllerAction,
        updateLastReadChangelog = viewModel::updateLastReadChangelog,
        updateVibrations = {
          if (platform == Platform.Android) viewModel.updateVibrations(it)
          else showAndroidExclusiveDialog = true
        },
        updateKeepScreenOn = {
          if (platform == Platform.Android) viewModel.updateEnableKeepScreenOn(it)
          else showAndroidExclusiveDialog = true
        },
        clearCache = viewModel::clearCache,
      )
  }
  if (showAndroidExclusiveDialog) {
    AndroidExclusiveDialog { showAndroidExclusiveDialog = false }
  }
}

@Composable
private fun SettingsScreen(
  uiState: SettingsUIState.Ready,
  openDrawer: () -> Unit,
  navControllerAction: (Route) -> Unit,
  updateLastReadChangelog: (String) -> Unit,
  updateVibrations: (Boolean) -> Unit,
  updateKeepScreenOn: (Boolean) -> Unit,
  clearCache: () -> Unit,
) {
  val linkOpener = rememberLinkOpener()
  val checkNow = LocalSuiteUpdateCheck.current
  val report = LocalSuiteReport.current
  ScaffoldWithLargeTopBar(
    title = stringResource(Res.string.settings_title),
    navigationIcon = {
      if (LocalWindowSize.current.widthSizeClass != WindowWidthSizeClass.Expanded) {
        DrawerButton(openDrawer)
      }
    },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(padding).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SuiteSettingsHeader(
        title = stringResource(Res.string.app_name),
        subtitle = stringResource(Res.string.suite_settings_intro),
        icon = Symbols.Calculate,
        iconContent = { NumeraAppIcon() },
        detail = stringResource(Res.string.suite_settings_version, Config.VERSION_NAME, Config.VERSION_CODE),
        modifier = Modifier.testTag("suite_settings_header"),
      )
      SuiteSettingsSection(stringResource(Res.string.suite_settings_appearance)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.suite_settings_theme_language),
          subtitle = stringResource(Res.string.suite_settings_theme_language_support),
          icon = Symbols.Palette, destination = true,
          modifier = Modifier.testTag("suite_settings_appearance"),
          onClick = { navControllerAction(DisplayRoute) },
        )
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_preferences)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_starting_screen),
          subtitle = stringResource(Res.string.settings_starting_screen_support),
          icon = Symbols.Home, destination = true,
          modifier = Modifier.testTag("suite_settings_start"),
          onClick = { navControllerAction(StartingScreenRoute) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_formatting),
          subtitle = stringResource(Res.string.settings_formatting_support),
          icon = Symbols._123, destination = true,
          modifier = Modifier.testTag("suite_settings_format"),
          onClick = { navControllerAction(FormattingRoute) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.calculator_title),
          subtitle = stringResource(Res.string.settings_calculator_support),
          icon = Symbols.Calculate, destination = true,
          modifier = Modifier.testTag("suite_settings_calculator"),
          onClick = { navControllerAction(CalculatorSettingsRoute) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.converter_title),
          subtitle = stringResource(Res.string.settings_converter_support),
          icon = Symbols.SwapHoriz, destination = true,
          modifier = Modifier.testTag("suite_settings_converter"),
          onClick = { navControllerAction(ConverterSettingsRoute) },
        )
        SuiteSettingsToggle(
          title = stringResource(Res.string.settings_vibrations),
          subtitle = stringResource(Res.string.settings_vibrations_support),
          icon = Symbols.Vibration,
          checked = uiState.enableVibrations,
          modifier = Modifier.testTag("suite_settings_vibration"),
          onCheckedChange = updateVibrations,
        )
        SuiteSettingsToggle(
          title = stringResource(Res.string.settings_keep_screen_on),
          subtitle = stringResource(Res.string.settings_keep_screen_on_support),
          icon = Symbols.BacklightHigh,
          checked = uiState.enableKeepScreenOn,
          modifier = Modifier.testTag("suite_settings_keep_screen_on"),
          onCheckedChange = updateKeepScreenOn,
        )
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_updates)) {
        if (checkNow != null) {
          SuiteSettingsInfo(
            title = stringResource(Res.string.suite_settings_automatic_updates),
            subtitle = stringResource(Res.string.suite_settings_automatic_updates_support),
            icon = Symbols.NewReleases,
            modifier = Modifier.testTag("suite_settings_auto_update"),
          )
          SuiteSettingsAction(
            title = stringResource(Res.string.settings_check_updates),
            subtitle = stringResource(Res.string.settings_check_updates_support),
            icon = Symbols.NewReleases,
            modifier = Modifier.testTag("suite_settings_update"),
            onClick = checkNow,
          )
        }
        SuiteSettingsAction(
          title = if (uiState.showUpdateChangelog)
            stringResource(Res.string.settings_updated, stringResource(Res.string.app_name))
          else stringResource(Res.string.suite_settings_release_notes),
          subtitle = stringResource(Res.string.settings_updated_support, Config.VERSION_NAME),
          icon = Symbols.History,
          modifier = Modifier.testTag("suite_settings_notes"),
          onClick = {
            linkOpener.launch("https://github.com/KoalaSan/Numera/releases/latest")
            updateLastReadChangelog(Config.VERSION_CODE)
          },
        )
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_diagnostics)) {
        if (report != null) {
          SuiteSettingsAction(
            title = stringResource(Res.string.settings_report_problem),
            subtitle = stringResource(Res.string.settings_report_problem_support),
            icon = Symbols.Help,
            modifier = Modifier.testTag("suite_settings_report"),
            onClick = report,
          )
        }
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_privacy_policy),
          subtitle = stringResource(Res.string.suite_settings_privacy_support),
          icon = Symbols.Policy,
          modifier = Modifier.testTag("suite_settings_privacy"),
          onClick = { linkOpener.launch(Config.PRIVACY_LINK) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_backup),
          subtitle = stringResource(Res.string.settings_backup_support),
          icon = Symbols.RestorePage, destination = true,
          modifier = Modifier.testTag("suite_settings_backup"),
          onClick = { navControllerAction(BackupRoute) },
        )
        if (uiState.cacheSize > 0) {
          SuiteSettingsAction(
            title = stringResource(Res.string.settings_clear_cache),
            subtitle = stringResource(Res.string.suite_settings_cache_support),
            icon = Symbols.Cached,
            modifier = Modifier.testTag("suite_settings_clear_cache"),
            onClick = clearCache,
          )
        }
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_about)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_about_unitto),
          subtitle = stringResource(Res.string.suite_settings_about_support),
          icon = Symbols.Info, destination = true,
          modifier = Modifier.testTag("suite_settings_about"),
          onClick = { navControllerAction(AboutRoute) },
        )
      }
    }
  }
}

@Preview
@Composable
private fun PreviewSettingsScreen() {
  var uiState by remember {
    mutableStateOf(
      SettingsUIState.Ready(
        enableVibrations = false,
        cacheSize = 2,
        showUpdateChangelog = true,
        enableKeepScreenOn = false,
      )
    )
  }

  SettingsScreen(
    uiState = uiState,
    openDrawer = {},
    navControllerAction = {},
    updateLastReadChangelog = { uiState = uiState.copy(showUpdateChangelog = false) },
    updateVibrations = { uiState = uiState.copy(enableVibrations = it) },
    updateKeepScreenOn = { uiState = uiState.copy(enableKeepScreenOn = it) },
    clearCache = { uiState = uiState.copy(cacheSize = 0) },
  )
}
