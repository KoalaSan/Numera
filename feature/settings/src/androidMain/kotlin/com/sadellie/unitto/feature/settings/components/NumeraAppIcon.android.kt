/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.sadellie.unitto.feature.settings.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sadellie.unitto.core.designsystem.icons.symbols.Calculate
import com.sadellie.unitto.core.designsystem.icons.symbols.Symbols

@Composable
internal actual fun NumeraAppIcon() {
  val context = LocalContext.current
  val bitmap = remember(context) {
    runCatching {
      val icon = context.packageManager.getApplicationIcon(context.packageName)
      Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888).also { bitmap ->
        icon.setBounds(0, 0, bitmap.width, bitmap.height)
        icon.draw(Canvas(bitmap))
      }.asImageBitmap()
    }.getOrNull()
  }
  if (bitmap == null) Icon(Symbols.Calculate, contentDescription = null, modifier = Modifier.size(32.dp))
  else Image(bitmap, contentDescription = null, modifier = Modifier.size(56.dp))
}
