/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto.feature.settings.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadellie.unitto.core.designsystem.icons.symbols.Calculate
import com.sadellie.unitto.core.designsystem.icons.symbols.Symbols

@Composable
internal actual fun NumeraAppIcon() {
  Icon(Symbols.Calculate, contentDescription = null, modifier = Modifier.size(32.dp))
}
