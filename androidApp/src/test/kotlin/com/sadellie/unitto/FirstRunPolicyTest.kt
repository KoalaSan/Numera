/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import com.sadellie.unitto.core.navigation.CalculatorStartRoute
import com.sadellie.unitto.core.navigation.ConverterStartRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstRunPolicyTest {
  @Test fun freshInstallationShowsOptionalWelcome() {
    assertTrue(shouldShowFirstRun(false, 1000L, 1000L, false))
  }

  @Test fun completedWizardIsNeverShownAgain() {
    assertFalse(shouldShowFirstRun(true, 1000L, 1000L, false))
    assertFalse(shouldShowFirstRun(true, 1000L, 2000L, false))
  }

  @Test fun inPlaceUpgradeDoesNotInterruptExistingInstallation() {
    assertFalse(shouldShowFirstRun(false, 1000L, 2000L, false))
  }

  @Test fun deepLinkDoesNotForceSetup() {
    assertFalse(shouldShowFirstRun(false, 1000L, 1000L, true))
  }

  @Test fun missingOrInvalidPackageMetadataFailsClosed() {
    assertFalse(shouldShowFirstRun(false, null, null, false))
    assertFalse(shouldShowFirstRun(false, 0L, 0L, false))
    assertFalse(shouldShowFirstRun(false, 1000L, null, false))
  }

  @Test fun wizardOnlyOffersTheTwoValidStartingTools() {
    assertEquals(CalculatorStartRoute, firstRunRoute(CalculatorStartRoute.routeId))
    assertEquals(ConverterStartRoute(), firstRunRoute(ConverterStartRoute().routeId))
    assertNull(firstRunRoute("settings_route"))
    assertNull(firstRunRoute(null))
  }
}
