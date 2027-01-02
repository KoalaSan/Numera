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

package com.sadellie.unitto.feature.settings.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sadellie.unitto.core.common.Config
import com.sadellie.unitto.core.designsystem.icons.symbols.Calculate
import com.sadellie.unitto.core.designsystem.icons.symbols.Code
import com.sadellie.unitto.core.designsystem.icons.symbols.Copyright
import com.sadellie.unitto.core.designsystem.icons.symbols.Help
import com.sadellie.unitto.core.designsystem.icons.symbols.Info
import com.sadellie.unitto.core.designsystem.icons.symbols.NewReleases
import com.sadellie.unitto.core.designsystem.icons.symbols.Policy
import com.sadellie.unitto.core.designsystem.icons.symbols.PrivacyTip
import com.sadellie.unitto.core.designsystem.icons.symbols.Symbols
import com.sadellie.unitto.core.ui.LocalSuiteUpdateCheck
import com.sadellie.unitto.core.ui.LocalSuiteReport
import com.sadellie.unitto.core.ui.NavigateUpButton
import com.sadellie.unitto.core.ui.ScaffoldWithLargeTopBar
import com.sadellie.unitto.core.ui.SuiteSettingsAction
import com.sadellie.unitto.core.ui.SuiteSettingsHeader
import com.sadellie.unitto.core.ui.SuiteSettingsSection
import com.sadellie.unitto.core.ui.rememberLinkOpener
import com.sadellie.unitto.feature.settings.components.NumeraAppIcon
import org.jetbrains.compose.resources.stringResource
import unitto.core.common.generated.resources.*

@Composable
internal fun AboutRoute(
  navigateUpAction: () -> Unit,
  navigateToThirdParty: () -> Unit,
  navigateToAdvanced: () -> Unit,
) {
  AboutScreen(
    navigateUpAction = navigateUpAction,
    navigateToThirdParty = navigateToThirdParty,
    navigateToAdvanced = navigateToAdvanced,
  )
}

@Composable
private fun AboutScreen(
  navigateUpAction: () -> Unit,
  navigateToThirdParty: () -> Unit,
  navigateToAdvanced: () -> Unit,
) {
  var showDialog by rememberSaveable { mutableStateOf(false) }
  var aboutItemClick by rememberSaveable { mutableIntStateOf(0) }
  val linkOpener = rememberLinkOpener()
  val checkNow = LocalSuiteUpdateCheck.current
  val report = LocalSuiteReport.current

  ScaffoldWithLargeTopBar(
    title = stringResource(Res.string.settings_about_unitto),
    navigationIcon = { NavigateUpButton(navigateUpAction) },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(padding).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SuiteSettingsHeader(
        title = stringResource(Res.string.app_name),
        subtitle = stringResource(Res.string.suite_settings_maintainer),
        detail = stringResource(Res.string.suite_settings_version, Config.VERSION_NAME, Config.VERSION_CODE),
        icon = Symbols.Calculate,
        iconContent = { NumeraAppIcon() },
        modifier = Modifier.testTag("suite_about_identity"),
      )
      SuiteSettingsSection(stringResource(Res.string.suite_settings_about)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_version_name),
          subtitle = "${Config.VERSION_NAME} (${Config.VERSION_CODE})",
          icon = Symbols.Info,
          modifier = Modifier.testTag("suite_about_version"),
          onClick = {
            // Preserve the existing hidden advanced-settings access.
            aboutItemClick++
            if (aboutItemClick > 7) {
              aboutItemClick = 0
              navigateToAdvanced()
            }
          },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_view_source_code),
          subtitle = stringResource(Res.string.suite_settings_source_support),
          icon = Symbols.Code,
          modifier = Modifier.testTag("suite_about_source"),
          onClick = { linkOpener.launch(Config.SOURCE_CODE_LINK) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_currency_rates_note_title),
          subtitle = stringResource(Res.string.suite_settings_currency_support),
          icon = Symbols.Help,
          onClick = { showDialog = true },
        )
      }
      if (checkNow != null || report != null) {
        SuiteSettingsSection(stringResource(Res.string.suite_settings_support)) {
          if (checkNow != null) SuiteSettingsAction(
            title = stringResource(Res.string.settings_check_updates),
            subtitle = stringResource(Res.string.settings_check_updates_support),
            icon = Symbols.NewReleases,
            onClick = checkNow,
          )
          if (report != null) SuiteSettingsAction(
            title = stringResource(Res.string.settings_report_problem),
            subtitle = stringResource(Res.string.settings_report_problem_support),
            icon = Symbols.Help,
            onClick = report,
          )
        }
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_legal)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_terms_and_conditions),
          subtitle = stringResource(Res.string.suite_settings_terms_support),
          icon = Symbols.PrivacyTip,
          onClick = { linkOpener.launch(Config.TERMS_LINK) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_privacy_policy),
          subtitle = stringResource(Res.string.suite_settings_privacy_support),
          icon = Symbols.Policy,
          onClick = { linkOpener.launch(Config.PRIVACY_LINK) },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.suite_settings_gpl),
          subtitle = stringResource(Res.string.suite_settings_gpl_support),
          icon = Symbols.Copyright,
          modifier = Modifier.testTag("suite_about_gpl"),
          onClick = { linkOpener.launch("https://github.com/KoalaSan/Numera/blob/HEAD/LICENSE") },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.settings_third_party_licenses),
          subtitle = stringResource(Res.string.suite_settings_thirdparty_support),
          icon = Symbols.Copyright, destination = true,
          modifier = Modifier.testTag("suite_about_licenses"),
          onClick = navigateToThirdParty,
        )
      }
      SuiteSettingsSection(stringResource(Res.string.suite_settings_credits)) {
        SuiteSettingsAction(
          title = stringResource(Res.string.suite_settings_upstream_title),
          subtitle = stringResource(Res.string.suite_settings_upstream_support),
          icon = Symbols.Copyright,
          modifier = Modifier.testTag("suite_about_upstream"),
          onClick = { linkOpener.launch("https://github.com/sadellie/unitto") },
        )
        SuiteSettingsAction(
          title = stringResource(Res.string.suite_settings_upstream_author),
          subtitle = "@sadellie",
          icon = Symbols.Info,
          onClick = { linkOpener.launch(Config.AUTHOR_LINK) },
        )
      }
    }
  }

  if (showDialog) {
    AlertDialog(
      title = { Text(stringResource(Res.string.settings_note)) },
      text = { Text(stringResource(Res.string.settings_currency_rates_note_text)) },
      confirmButton = {
        TextButton(onClick = { showDialog = false }, shapes = ButtonDefaults.shapes()) {
          Text(stringResource(Res.string.common_ok))
        }
      },
      onDismissRequest = { showDialog = false },
    )
  }
}

@Preview
@Composable
private fun PreviewAboutScreen() {
  AboutScreen(navigateUpAction = {}, navigateToThirdParty = {}, navigateToAdvanced = {})
}
