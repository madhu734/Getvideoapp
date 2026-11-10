package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlatformInfo
import com.example.ui.theme.ErrorBorder
import com.example.ui.theme.ErrorContainerBg
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextPrimary

private const val YOUTUBE_PATH =
  "M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"

private const val FACEBOOK_PATH =
  "M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"

private const val TIKTOK_PATH =
  "M12.525.02c1.31-.02 2.61-.01 3.91-.02.08 1.53.63 3.09 1.75 4.17 1.12 1.11 2.7 1.62 4.24 1.79v4.03c-1.44-.05-2.89-.35-4.2-.97-.57-.26-1.1-.59-1.62-.93-.01 2.92.01 5.84-.02 8.75-.08 1.4-.54 2.79-1.35 3.94-1.31 1.92-3.58 3.17-5.91 3.21-1.43.08-2.86-.31-4.08-1.03-2.02-1.19-3.44-3.37-3.65-5.71-.02-.5-.03-1-.01-1.49.18-1.9 1.12-3.72 2.58-4.96 1.66-1.44 3.98-2.13 6.15-1.72.02 1.48-.04 2.96-.04 4.44-.99-.32-2.15-.23-3.02.37-.63.41-1.11 1.04-1.36 1.75-.21.51-.15 1.07-.14 1.61.24 1.64 1.82 3.02 3.5 2.87 1.12-.01 2.19-.66 2.77-1.61.19-.33.4-.67.41-1.06.1-1.79.06-3.57.07-5.36.01-4.03-.01-8.05.02-12.07z"

/**
 * Renders the authentic vector icon for each supported platform matching the SVG icons in app.js.
 */
@Composable
fun PlatformVectorIcon(
  platform: PlatformInfo,
  iconSize: Dp = 16.dp,
  tintOverride: Color? = null,
  modifier: Modifier = Modifier,
) {
  if (platform == PlatformInfo.UNSUPPORTED) {
    Icon(
      imageVector = Icons.Outlined.WarningAmber,
      contentDescription = platform.label,
      tint = tintOverride ?: ErrorCoral,
      modifier = modifier.size(iconSize),
    )
    return
  }

  val drawColor = tintOverride ?: when (platform) {
    PlatformInfo.TIKTOK -> Color.White
    else -> platform.brandColor
  }

  Canvas(modifier = modifier.size(iconSize)) {
    val scaleX = size.width / 24f
    val scaleY = size.height / 24f

    when (platform) {
      PlatformInfo.YOUTUBE -> {
        val path = PathParser().parsePathString(YOUTUBE_PATH).toPath()
        val matrix = androidx.compose.ui.graphics.Matrix()
        matrix.scale(scaleX, scaleY)
        path.transform(matrix)
        drawPath(path = path, color = drawColor)
      }
      PlatformInfo.YTMUSIC -> {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
          color = drawColor,
          radius = 11f * scaleX,
          center = center,
        )
        drawCircle(
          color = Color.White,
          radius = 7.2f * scaleX,
          center = center,
          style = Stroke(width = 1.4f * scaleX),
        )
        val playPath = Path().apply {
          moveTo(10f * scaleX, 8.6f * scaleY)
          lineTo(10f * scaleX, 15.4f * scaleY)
          lineTo(15.6f * scaleX, 12f * scaleY)
          close()
        }
        drawPath(path = playPath, color = Color.White)
      }
      PlatformInfo.FACEBOOK -> {
        val path = PathParser().parsePathString(FACEBOOK_PATH).toPath()
        val matrix = androidx.compose.ui.graphics.Matrix()
        matrix.scale(scaleX, scaleY)
        path.transform(matrix)
        drawPath(path = path, color = drawColor)
      }
      PlatformInfo.INSTAGRAM -> {
        val strokeWidth = 2.2f * scaleX
        drawRoundRect(
          color = drawColor,
          topLeft = Offset(2.5f * scaleX, 2.5f * scaleY),
          size = Size(19f * scaleX, 19f * scaleY),
          cornerRadius = CornerRadius(5.5f * scaleX, 5.5f * scaleY),
          style = Stroke(width = strokeWidth),
        )
        drawCircle(
          color = drawColor,
          radius = 4.4f * scaleX,
          center = Offset(12f * scaleX, 12f * scaleY),
          style = Stroke(width = strokeWidth),
        )
        drawCircle(
          color = drawColor,
          radius = 1.2f * scaleX,
          center = Offset(17.6f * scaleX, 6.4f * scaleY),
        )
      }
      PlatformInfo.TIKTOK -> {
        val path = PathParser().parsePathString(TIKTOK_PATH).toPath()
        val matrix = androidx.compose.ui.graphics.Matrix()
        matrix.scale(scaleX, scaleY)
        path.transform(matrix)
        drawPath(path = path, color = drawColor)
      }
      PlatformInfo.UNSUPPORTED -> Unit
    }
  }
}

/**
 * Renders the platform pill badge with the required brand hex color:
 * - YouTube (#FF0033)
 * - YT Music (#FF0033)
 * - Facebook (#1877F2)
 * - Instagram (#E1306C)
 * - TikTok (#111318)
 * - Unsupported link
 */
@Composable
fun PlatformBadge(
  platform: PlatformInfo,
  modifier: Modifier = Modifier,
  testTag: String = "platform_badge",
) {
  val isUnsupported = platform == PlatformInfo.UNSUPPORTED
  val isTikTok = platform == PlatformInfo.TIKTOK

  val backgroundColor = when {
    isUnsupported -> ErrorContainerBg
    isTikTok -> platform.brandColor // #111318
    else -> platform.brandColor.copy(alpha = 0.16f)
  }

  val borderColor = when {
    isUnsupported -> ErrorBorder
    isTikTok -> ObsidianBorder
    else -> platform.brandColor.copy(alpha = 0.55f)
  }

  val labelColor = when {
    isUnsupported -> ErrorCoral
    else -> TextPrimary
  }

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(7.dp),
    modifier = modifier
      .testTag(testTag)
      .clip(RoundedCornerShape(50))
      .background(backgroundColor)
      .border(1.dp, borderColor, RoundedCornerShape(50))
      .padding(horizontal = 12.dp, vertical = 6.dp),
  ) {
    if (!isUnsupported) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(20.dp)
          .clip(RoundedCornerShape(50))
          .background(
            if (isTikTok) Color(0xFF1F2430) else platform.brandColor.copy(alpha = 0.22f)
          ),
      ) {
        PlatformVectorIcon(
          platform = platform,
          iconSize = 13.dp,
        )
      }
    } else {
      PlatformVectorIcon(
        platform = platform,
        iconSize = 15.dp,
      )
    }

    Text(
      text = platform.label,
      style = MaterialTheme.typography.labelLarge.copy(
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
      ),
      color = labelColor,
    )
  }
}
