/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import com.sadellie.unitto.core.navigation.CalculatorStartRoute
import com.sadellie.unitto.core.navigation.ConverterStartRoute
import com.sadellie.unitto.core.navigation.TopLevelRoute

internal const val FIRST_RUN_PREFS = "numera_first_run"
internal const val FIRST_RUN_COMPLETED = "completed"

/**
 * New installations get one optional setup. An in-place update must never
 * interrupt existing users. Unknown installation metadata fails closed.
 * A launch from a widget/shortcut is also left alone, without completing setup.
 */
internal fun shouldShowFirstRun(
  completed: Boolean,
  firstInstallTime: Long?,
  lastUpdateTime: Long?,
  hasDeepLink: Boolean,
): Boolean =
  !completed &&
    !hasDeepLink &&
    firstInstallTime != null &&
    firstInstallTime > 0L &&
    firstInstallTime == lastUpdateTime

/** Only the two explicitly offered tools can be selected in the welcome screen. */
internal fun firstRunRoute(routeId: String?): TopLevelRoute? =
  when (routeId) {
    CalculatorStartRoute.routeId -> CalculatorStartRoute
    ConverterStartRoute().routeId -> ConverterStartRoute()
    else -> null
  }

internal data class FirstRunSelection(
  val startRouteId: String?,
  val radians: Boolean,
  val vibrations: Boolean,
)
