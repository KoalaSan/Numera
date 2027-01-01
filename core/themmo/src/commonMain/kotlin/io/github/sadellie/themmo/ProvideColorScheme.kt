/*
 * Unitto is a calculator for Android
 * Copyright (c) 2025 Elshan Agaev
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

package io.github.sadellie.themmo

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import io.github.sadellie.themmo.core.MonetMode
import io.github.sadellie.themmo.core.ThemingMode

@Composable
fun commonProvideColorScheme(
  isSystemDark: Boolean,
  currentThemingMode: ThemingMode,
  isDynamicThemeEnabled: Boolean,
  currentCustomColor: Color,
  currentMonetMode: MonetMode,
  lightColorScheme: ColorScheme,
  darkColorScheme: ColorScheme,
  isAmoledThemeEnabled: Boolean,
): ColorScheme {
  return when (currentThemingMode) {
    ThemingMode.AUTO -> {
      if (isSystemDark) {
        provideDarkColorScheme(
          isDynamicThemeEnabled = isDynamicThemeEnabled,
          currentCustomColor = currentCustomColor,
          currentMonetMode = currentMonetMode,
          darkColorScheme = darkColorScheme,
          isAmoledThemeEnabled = isAmoledThemeEnabled,
        )
      } else {
        provideLightColorScheme(
          isDynamicThemeEnabled = isDynamicThemeEnabled,
          currentCustomColor = currentCustomColor,
          currentMonetMode = currentMonetMode,
          lightColorScheme = lightColorScheme,
        )
      }
    }

    ThemingMode.FORCE_LIGHT ->
      provideLightColorScheme(
        isDynamicThemeEnabled = isDynamicThemeEnabled,
        currentCustomColor = currentCustomColor,
        currentMonetMode = currentMonetMode,
        lightColorScheme = lightColorScheme,
      )

    ThemingMode.FORCE_DARK ->
      provideDarkColorScheme(
        isDynamicThemeEnabled = isDynamicThemeEnabled,
        currentCustomColor = currentCustomColor,
        currentMonetMode = currentMonetMode,
        darkColorScheme = darkColorScheme,
        isAmoledThemeEnabled = isAmoledThemeEnabled,
      )
  }
}

@Composable
private fun provideLightColorScheme(
  isDynamicThemeEnabled: Boolean,
  currentCustomColor: Color,
  currentMonetMode: MonetMode,
  lightColorScheme: ColorScheme,
): ColorScheme {
  return when {
    isDynamicThemeEnabled ->
      provideDynamicColorScheme(isDark = false, defaultColorScheme = lightColorScheme)
    currentCustomColor.isSpecified ->
      remember(currentCustomColor, currentMonetMode) {
        generateColorScheme(keyColor = currentCustomColor, isDark = false, style = currentMonetMode)
      }
    else -> lightColorScheme
  }
}

@Composable
private fun provideDarkColorScheme(
  isDynamicThemeEnabled: Boolean,
  currentCustomColor: Color,
  currentMonetMode: MonetMode,
  darkColorScheme: ColorScheme,
  isAmoledThemeEnabled: Boolean,
): ColorScheme {
  val darkColorScheme: ColorScheme =
    when {
      isDynamicThemeEnabled ->
        provideDynamicColorScheme(isDark = true, defaultColorScheme = darkColorScheme)
      currentCustomColor.isSpecified ->
        remember(currentCustomColor, currentMonetMode) {
          generateColorScheme(
            keyColor = currentCustomColor,
            isDark = true,
            style = currentMonetMode,
          )
        }
      else -> darkColorScheme
    }

  return if (isAmoledThemeEnabled) darkColorScheme.toAmoled() else darkColorScheme
}

@Composable
internal expect fun provideDynamicColorScheme(
  isDark: Boolean,
  defaultColorScheme: ColorScheme,
): ColorScheme

@Stable
fun ColorScheme.toAmoled(): ColorScheme = copy(
  background = Color(0xFF000000),
  surface = Color(0xFF000000),
  surfaceDim = Color(0xFF000000),
  surfaceContainerLowest = Color(0xFF000000),
  surfaceContainerLow = Color(0xFF0B0B0B),
  surfaceContainer = Color(0xFF111111),
  surfaceContainerHigh = Color(0xFF191919),
  surfaceContainerHighest = Color(0xFF222222),
  surfaceBright = Color(0xFF222222),
)
