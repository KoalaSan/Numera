/* Original addition for Numera, distributed under GPL-3.0. */
package com.sadellie.unitto.core.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** Null on targets where native APK updates cannot be checked. */
val LocalSuiteUpdateCheck = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Null on targets where native diagnostic reporting is unavailable. */
val LocalSuiteReport = staticCompositionLocalOf<(() -> Unit)?> { null }
