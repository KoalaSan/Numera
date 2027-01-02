/* SPDX-License-Identifier: Apache-2.0 */
package es.koalasan.suite.update

internal const val FOREGROUND_CHECK_INTERVAL_MS = 30_000L
internal const val FAILED_CHECK_INTERVAL_MS = 90_000L
internal const val UPDATE_SNOOZE_MS = 6L * 60L * 60L * 1000L

/** Elapsed-realtime timestamp, kept only in the current application process. */
internal data class AutoUpdateAttempt(val completedAt: Long, val failed: Boolean)

/** Automatic checks on foreground entry, with a short process-local backoff. */
internal fun shouldCheckUpdate(manual: Boolean, lastAttempt: AutoUpdateAttempt?, now: Long): Boolean {
    if (manual || lastAttempt == null || now < lastAttempt.completedAt) return true
    val delay = if (lastAttempt.failed) FAILED_CHECK_INTERVAL_MS else FOREGROUND_CHECK_INTERVAL_MS
    return now - lastAttempt.completedAt >= delay
}

/** Later snoozes just that version temporarily; a newer release and manual checks always win. */
internal fun shouldOfferUpdate(
    manual: Boolean,
    remoteVersion: Long,
    dismissedVersion: Long,
    dismissedAt: Long,
    now: Long,
): Boolean =
    manual ||
        remoteVersion != dismissedVersion ||
        dismissedAt <= 0L ||
        now < dismissedAt ||
        now - dismissedAt >= UPDATE_SNOOZE_MS
