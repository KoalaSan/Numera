/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto

import org.junit.Assert.assertFalse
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

  @Test fun inconsistentInstallTimestampsDoNotShowSetup() {
    assertFalse(shouldShowFirstRun(false, 2000L, 1000L, false))
    assertFalse(shouldShowFirstRun(false, -1L, -1L, false))
  }
}
