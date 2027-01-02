/* SPDX-License-Identifier: Apache-2.0 */
package es.koalasan.suite.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePromptPolicyTest {
    @Test fun freshProcessAndManualChecksAreNeverDelayed() {
        assertTrue(shouldCheckUpdate(false, null, 100L))
        assertTrue(shouldCheckUpdate(true, AutoUpdateAttempt(100L, true), 101L))
    }

    @Test fun automaticChecksAvoidRepeatedRequestsInOneSession() {
        val last = AutoUpdateAttempt(100L, false)
        assertFalse(shouldCheckUpdate(false, last, 100L + FOREGROUND_CHECK_INTERVAL_MS - 1L))
        assertTrue(shouldCheckUpdate(false, last, 100L + FOREGROUND_CHECK_INTERVAL_MS))
    }

    @Test fun failuresBackOffLongerWithoutPreventingFutureChecks() {
        val last = AutoUpdateAttempt(100L, true)
        assertFalse(shouldCheckUpdate(false, last, 100L + FAILED_CHECK_INTERVAL_MS - 1L))
        assertTrue(shouldCheckUpdate(false, last, 100L + FAILED_CHECK_INTERVAL_MS))
    }

    @Test fun laterSnoozesOnlySameVersionAndOnlyForLimitedTime() {
        assertFalse(shouldOfferUpdate(false, 5L, 5L, 100L, 101L))
        assertTrue(shouldOfferUpdate(false, 6L, 5L, 100L, 101L))
        assertTrue(shouldOfferUpdate(false, 5L, 5L, 100L, 100L + UPDATE_SNOOZE_MS))
    }

    @Test fun manualChecksIgnoreSnoozeAndLegacyTimestampsAreNotPermanent() {
        assertTrue(shouldOfferUpdate(true, 5L, 5L, 100L, 101L))
        assertTrue(shouldOfferUpdate(false, 5L, 5L, 0L, 101L))
        assertTrue(shouldOfferUpdate(false, 5L, 5L, 100L, 99L))
        assertTrue(shouldCheckUpdate(false, AutoUpdateAttempt(100L, false), 99L))
    }
}
