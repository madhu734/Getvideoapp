package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ObsidianDarkColorScheme = darkColorScheme(
  primary = NeonEmerald,
  onPrimary = OnNeonEmerald,
  primaryContainer = NeonEmeraldContainer,
  onPrimaryContainer = NeonEmerald,
  secondary = ElectricCyan,
  onSecondary = ObsidianBackground,
  secondaryContainer = ElectricCyanContainer,
  onSecondaryContainer = ElectricCyan,
  tertiary = NeonEmeraldDark,
  background = ObsidianBackground,
  onBackground = TextPrimary,
  surface = ObsidianSurface,
  onSurface = TextPrimary,
  surfaceVariant = ObsidianSurfaceVariant,
  onSurfaceVariant = TextSecondary,
  outline = ObsidianBorder,
  error = ErrorCoral,
  errorContainer = ErrorContainerBg,
  onErrorContainer = ErrorCoral,
)

@Composable
fun GetVideoTheme(
  content: @Composable () -> Unit,
) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = ObsidianDarkColorScheme,
    typography = Typography,
    content = content,
  )
}

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  GetVideoTheme(content = content)
}
