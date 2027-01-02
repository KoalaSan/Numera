/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sadellie.unitto.core.navigation.CalculatorStartRoute
import com.sadellie.unitto.core.navigation.ConverterStartRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun NumeraWelcomeScreen(
  initialStartRoute: String,
  initialRadians: Boolean,
  initialVibrations: Boolean,
  onFinish: suspend (FirstRunSelection?) -> Unit,
) {
  val calculatorId = CalculatorStartRoute.routeId
  val converterId = ConverterStartRoute().routeId
  // If an older configuration was restored, leave any other starting route intact
  // unless the user explicitly selects one of the offered tools.
  var startRouteId by rememberSaveable { mutableStateOf(firstRunRoute(initialStartRoute)?.routeId) }
  var radians by rememberSaveable { mutableStateOf(initialRadians) }
  var vibrations by rememberSaveable { mutableStateOf(initialVibrations) }
  var busy by remember { mutableStateOf(false) }
  var failed by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  fun finish(selection: FirstRunSelection?) {
    if (busy) return
    busy = true
    failed = false
    scope.launch {
      try {
        onFinish(selection)
      } catch (cancelled: CancellationException) {
        throw cancelled
      } catch (_: Exception) {
        failed = true
      } finally {
        busy = false
      }
    }
  }

  Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
    Box(
      modifier = Modifier.fillMaxSize().safeDrawingPadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
          .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          shape = MaterialTheme.shapes.extraLarge,
        ) {
          Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("NUMERA", style = MaterialTheme.typography.labelLarge)
            Text(
              stringResource(R.string.numera_welcome_title),
              style = MaterialTheme.typography.headlineMedium,
              modifier = Modifier.testTag("numera_welcome_title"),
            )
            Text(
              stringResource(R.string.numera_welcome_intro),
              style = MaterialTheme.typography.bodyLarge,
            )
          }
        }

        Text(stringResource(R.string.numera_welcome_start), style = MaterialTheme.typography.titleLarge)
        if (startRouteId == null) {
          Text(
            stringResource(R.string.numera_welcome_keep_current),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
          Column(Modifier.selectableGroup().padding(4.dp)) {
            WelcomeRadio(
              label = stringResource(R.string.numera_welcome_calculator),
              detail = stringResource(R.string.numera_welcome_calculator_detail),
              selected = startRouteId == calculatorId,
              enabled = !busy,
              tag = "numera_welcome_calculator",
              onClick = { startRouteId = calculatorId },
            )
            WelcomeRadio(
              label = stringResource(R.string.numera_welcome_converter),
              detail = stringResource(R.string.numera_welcome_converter_detail),
              selected = startRouteId == converterId,
              enabled = !busy,
              tag = "numera_welcome_converter",
              onClick = { startRouteId = converterId },
            )
          }
        }

        Text(stringResource(R.string.numera_welcome_angle), style = MaterialTheme.typography.titleLarge)
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
          Column(Modifier.selectableGroup().padding(4.dp)) {
            WelcomeRadio(
              label = stringResource(R.string.numera_welcome_degrees),
              detail = stringResource(R.string.numera_welcome_degrees_detail),
              selected = !radians,
              enabled = !busy,
              tag = "numera_welcome_degrees",
              onClick = { radians = false },
            )
            WelcomeRadio(
              label = stringResource(R.string.numera_welcome_radians),
              detail = stringResource(R.string.numera_welcome_radians_detail),
              selected = radians,
              enabled = !busy,
              tag = "numera_welcome_radians",
              onClick = { radians = true },
            )
          }
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
              .testTag("numera_welcome_vibration")
              .toggleable(value = vibrations, enabled = !busy, role = Role.Switch) { vibrations = it }
              .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(stringResource(R.string.numera_welcome_vibration), style = MaterialTheme.typography.titleMedium)
              Text(
                stringResource(R.string.numera_welcome_vibration_detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(checked = vibrations, onCheckedChange = null, enabled = !busy)
          }
        }

        Text(
          stringResource(R.string.numera_welcome_settings_hint),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (failed) {
          Text(
            stringResource(R.string.numera_welcome_save_error),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
        Button(
          onClick = { finish(FirstRunSelection(startRouteId, radians, vibrations)) },
          enabled = !busy,
          modifier = Modifier.fillMaxWidth().testTag("numera_welcome_continue").heightIn(min = 52.dp),
        ) {
          Text(stringResource(if (busy) R.string.numera_welcome_saving else R.string.numera_welcome_continue))
        }
        TextButton(
          onClick = { finish(null) },
          enabled = !busy,
          modifier = Modifier.fillMaxWidth().testTag("numera_welcome_skip").heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.numera_welcome_skip))
        }
        Spacer(Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun WelcomeRadio(
  label: String,
  detail: String,
  selected: Boolean,
  enabled: Boolean,
  tag: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).testTag(tag)
      .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    RadioButton(selected = selected, onClick = null, enabled = enabled)
    Column(modifier = Modifier.weight(1f)) {
      Text(label, style = MaterialTheme.typography.titleMedium)
      Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
