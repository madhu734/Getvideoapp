package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AnalyzeResponse
import com.example.model.MediaMode
import com.example.model.PlatformInfo
import com.example.model.StreamOption
import com.example.ui.components.PlatformBadge
import com.example.ui.components.PlatformVectorIcon
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorBorder
import com.example.ui.theme.ErrorContainerBg
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.NoticeAmber
import com.example.ui.theme.NoticeBorder
import com.example.ui.theme.NoticeContainerBg
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.OnNeonEmerald
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SuccessGreenBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.DownloaderUiState
import kotlin.math.sin

@Composable
fun DownloaderScreen(
  uiState: DownloaderUiState,
  onUrlChanged: (String) -> Unit,
  onClearUrl: () -> Unit,
  onPasteText: (String?) -> Unit,
  onModeSelected: (MediaMode) -> Unit,
  onAnalyzeClick: () -> Unit,
  onOptionClick: (StreamOption) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBackground)
      .drawBehind {
        // Subtle ambient top radial glow
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              NeonEmerald.copy(alpha = 0.10f),
              ElectricCyan.copy(alpha = 0.04f),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.5f, 0f),
            radius = size.width * 0.85f,
          ),
          center = Offset(size.width * 0.5f, 0f),
          radius = size.width * 0.85f,
        )
      }
      .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 600.dp)
        .verticalScroll(scrollState)
        .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Header & Segmented Mode Toggle (Video | Audio)
      HeaderAndModeBar(
        currentMode = uiState.mode,
        isBusy = uiState.isBusy,
        onModeSelected = onModeSelected,
      )

      // 2. Link Input Card (Input box + Paste button + Analyze button + Live Platform Badge)
      UrlInputCard(
        urlInput = uiState.urlInput,
        detectedPlatform = uiState.detectedPlatform,
        isBusy = uiState.isBusy,
        onUrlChanged = onUrlChanged,
        onClearUrl = onClearUrl,
        onPasteClick = {
          focusManager.clearFocus()
          val clipboardText = readClipboardText(context)
          onPasteText(clipboardText)
        },
        onAnalyzeClick = {
          focusManager.clearFocus()
          onAnalyzeClick()
        },
      )

      // 3. Notice Banner (Mode override message or Download started message)
      AnimatedVisibility(
        visible = !uiState.noticeMessage.isNullOrBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        NoticeBanner(
          message = uiState.noticeMessage.orEmpty(),
          isSuccess = uiState.isNoticeSuccess,
        )
      }

      // 4. Error Banner (Server detail message or validation error)
      AnimatedVisibility(
        visible = !uiState.errorMessage.isNullOrBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        ErrorBanner(
          message = uiState.errorMessage.orEmpty(),
        )
      }

      // 5. Live Processing Console (Kinetic wave + live stage + progress bar)
      AnimatedVisibility(
        visible = uiState.isBusy,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        ProcessingConsoleCard(
          stageText = uiState.processingStage,
          progress = uiState.processingProgress,
        )
      }

      // 6. Media Result Card (Thumbnail, duration chip, platform badge, title, uploader, options)
      val analysis = uiState.analysisResult
      AnimatedVisibility(
        visible = analysis != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        if (analysis != null) {
          MediaResultCard(
            analysis = analysis,
            isBusy = uiState.isBusy,
            activeOptionId = uiState.activeOptionId,
            onOptionClick = onOptionClick,
          )
        }
      }

      // 7. Supported Platforms Footer Showcase when no result is loaded yet
      if (analysis == null && !uiState.isBusy) {
        SupportedPlatformsShowcase()
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun HeaderAndModeBar(
  currentMode: MediaMode,
  isBusy: Boolean,
  onModeSelected: (MediaMode) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Brand Header
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(NeonEmerald, ElectricCyan)
            )
          ),
      ) {
        Icon(
          imageVector = Icons.Filled.Download,
          contentDescription = null,
          tint = OnNeonEmerald,
          modifier = Modifier.size(22.dp),
        )
      }
      Column {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
          modifier = Modifier.testTag("app_header_title"),
        )
        Text(
          text = stringResource(R.string.app_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }

    // Segmented Mode Toggle (Video / Audio)
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = ObsidianSurface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
        .testTag("mode_toggle_container"),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        MediaMode.entries.forEach { mode ->
          val isSelected = currentMode == mode
          val tag = if (mode == MediaMode.VIDEO) "mode_toggle_video" else "mode_toggle_audio"
          val bgColor = if (isSelected) NeonEmerald else Color.Transparent
          val contentColor = when {
            isSelected -> OnNeonEmerald
            isBusy -> TextMuted
            else -> TextSecondary
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(bgColor)
              .clickable(
                enabled = !isBusy,
                role = Role.Tab,
                onClick = { onModeSelected(mode) },
              )
              .semantics { selected = isSelected }
              .testTag(tag)
              .padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = if (mode == MediaMode.VIDEO) Icons.Filled.Videocam else Icons.Filled.Audiotrack,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = mode.displayLabel,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UrlInputCard(
  urlInput: String,
  detectedPlatform: PlatformInfo?,
  isBusy: Boolean,
  onUrlChanged: (String) -> Unit,
  onClearUrl: () -> Unit,
  onPasteClick: () -> Unit,
  onAnalyzeClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = ObsidianSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedTextField(
        value = urlInput,
        onValueChange = onUrlChanged,
        enabled = !isBusy,
        singleLine = true,
        placeholder = {
          Text(
            text = stringResource(R.string.url_input_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Link,
            contentDescription = null,
            tint = if (urlInput.isNotBlank()) NeonEmerald else TextSecondary,
          )
        },
        trailingIcon = {
          if (urlInput.isNotEmpty() && !isBusy) {
            IconButton(
              onClick = onClearUrl,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("clear_url_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.btn_clear_url),
                tint = TextSecondary,
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Uri,
          imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(
          onGo = { onAnalyzeClick() }
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = ObsidianSurfaceElevated,
          unfocusedContainerColor = ObsidianSurfaceElevated,
          disabledContainerColor = ObsidianSurfaceElevated.copy(alpha = 0.6f),
          focusedBorderColor = NeonEmerald,
          unfocusedBorderColor = ObsidianBorder,
          disabledBorderColor = ObsidianBorder.copy(alpha = 0.5f),
          focusedTextColor = TextPrimary,
          unfocusedTextColor = TextPrimary,
          disabledTextColor = TextSecondary,
          cursorColor = NeonEmerald,
        ),
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("url_input_field"),
      )

      // Dynamic Platform Badge Row (shown immediately when URL input is non-empty)
      AnimatedVisibility(
        visible = urlInput.isNotBlank() && detectedPlatform != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        if (detectedPlatform != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("platform_badge_row"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PlatformBadge(
              platform = detectedPlatform,
              testTag = "input_platform_badge",
            )
          }
        }
      }

      // Action Buttons Row: Paste Button + Analyze Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onPasteClick,
          enabled = !isBusy,
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ObsidianSurfaceVariant,
            contentColor = TextPrimary,
            disabledContainerColor = ObsidianSurfaceVariant.copy(alpha = 0.4f),
            disabledContentColor = TextMuted,
          ),
          border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isBusy) ObsidianBorder.copy(alpha = 0.4f) else ObsidianBorder,
          ),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 50.dp)
            .testTag("paste_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.ContentPaste,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.btn_paste),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Button(
          onClick = onAnalyzeClick,
          enabled = !isBusy,
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = NeonEmerald,
            contentColor = OnNeonEmerald,
            disabledContainerColor = NeonEmerald.copy(alpha = 0.35f),
            disabledContentColor = OnNeonEmerald.copy(alpha = 0.6f),
          ),
          modifier = Modifier
            .weight(1.35f)
            .heightIn(min = 50.dp)
            .testTag("analyze_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.btn_analyze),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun NoticeBanner(
  message: String,
  isSuccess: Boolean,
) {
  val bgColor = if (isSuccess) SuccessGreenBg else NoticeContainerBg
  val borderColor = if (isSuccess) SuccessGreenBorder else NoticeBorder
  val accentColor = if (isSuccess) NeonEmerald else NoticeAmber
  val icon = if (isSuccess) Icons.Filled.CheckCircle else Icons.Filled.Info

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, borderColor, RoundedCornerShape(14.dp))
      .testTag("notice_banner"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = TextPrimary,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun ErrorBanner(
  message: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = ErrorContainerBg,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, ErrorBorder, RoundedCornerShape(14.dp))
      .testTag("error_box"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.ErrorOutline,
        contentDescription = null,
        tint = ErrorCoral,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = ErrorCoral,
        modifier = Modifier
          .weight(1f)
          .testTag("error_message_text"),
      )
    }
  }
}

@Composable
private fun ProcessingConsoleCard(
  stageText: String,
  progress: Float?,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "kinetic_wave")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 6.2831855f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wave_phase",
  )

  val kineticLabel = stringResource(R.string.processing_kinetic)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ObsidianSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, NeonEmerald.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
      .testTag("processing_card"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Animated Kinetic Text Row ("wait, processing...")
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          kineticLabel.forEachIndexed { index, ch ->
            val bounceY = sin(phase - index * 0.35f) * 3.5f
            Text(
              text = if (ch == ' ') "\u00A0" else ch.toString(),
              style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                color = NeonEmerald,
                fontSize = 13.sp,
              ),
              modifier = Modifier.offset(y = bounceY.dp),
            )
          }
        }

        if (progress != null) {
          Text(
            text = "${progress.toInt().coerceIn(0, 100)}%",
            style = MaterialTheme.typography.labelMedium,
            color = ElectricCyan,
            modifier = Modifier.testTag("processing_percentage"),
          )
        }
      }

      // Live Progress Bar (Determinate when progress is provided, indeterminate otherwise)
      if (progress != null) {
        val animatedProgress by animateFloatAsState(
          targetValue = (progress / 100f).coerceIn(0f, 1f),
          animationSpec = tween(durationMillis = 280),
          label = "download_progress",
        )
        LinearProgressIndicator(
          progress = { animatedProgress },
          color = NeonEmerald,
          trackColor = ObsidianSurfaceVariant,
          strokeCap = StrokeCap.Round,
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .testTag("processing_progress_bar"),
        )
      } else {
        LinearProgressIndicator(
          color = NeonEmerald,
          trackColor = ObsidianSurfaceVariant,
          strokeCap = StrokeCap.Round,
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .testTag("processing_progress_bar"),
        )
      }

      // Live Stage Telemetry Text from Server
      Text(
        text = stageText.ifBlank { stringResource(R.string.stage_connecting) },
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier.testTag("processing_stage_text"),
      )
    }
  }
}

@Composable
private fun MediaResultCard(
  analysis: AnalyzeResponse,
  isBusy: Boolean,
  activeOptionId: String?,
  onOptionClick: (StreamOption) -> Unit,
) {
  val platform = PlatformInfo.fromKey(analysis.platform)
  var thumbnailLoadFailed by remember(analysis.thumbnail) { mutableStateOf(false) }
  val showThumbnailImage = !analysis.thumbnail.isNullOrBlank() && !thumbnailLoadFailed

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = ObsidianSurface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
      .testTag("result_card"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Thumbnail Container with Platform Icon Fallback & Duration Chip Overlay
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(16.dp))
          .background(ObsidianSurfaceElevated)
          .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
          .testTag("thumbnail_container"),
        contentAlignment = Alignment.Center,
      ) {
        if (showThumbnailImage) {
          AsyncImage(
            model = analysis.thumbnail,
            contentDescription = analysis.title,
            contentScale = ContentScale.Crop,
            onError = { thumbnailLoadFailed = true },
            modifier = Modifier
              .fillMaxSize()
              .testTag("thumbnail_image"),
          )
        } else {
          // Fallback to Platform Vector Icon when thumbnail is missing or fails to load
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(
                if (platform == PlatformInfo.TIKTOK) {
                  Color(0xFF1F2430)
                } else {
                  platform.brandColor.copy(alpha = 0.16f)
                }
              )
              .testTag("thumbnail_fallback_icon"),
          ) {
            PlatformVectorIcon(
              platform = if (platform == PlatformInfo.UNSUPPORTED) PlatformInfo.YOUTUBE else platform,
              iconSize = 38.dp,
            )
          }
        }

        // Duration Text Chip Overlay on Thumbnail
        if (!analysis.durationText.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ObsidianBackground.copy(alpha = 0.86f),
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(10.dp)
              .border(1.dp, ObsidianBorder.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
              .testTag("duration_chip"),
          ) {
            Text(
              text = analysis.durationText,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
              ),
              color = TextPrimary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      // 2. Metadata Section: Platform Badge, Title, Uploader
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PlatformBadge(
          platform = platform,
          testTag = "result_platform_badge",
        )

        Text(
          text = analysis.title,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("media_title"),
        )

        if (!analysis.uploader.isNullOrBlank()) {
          Text(
            text = analysis.uploader,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("media_uploader"),
          )
        }
      }

      // 3. Stream Download Options List
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("options_list"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.available_streams_header),
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )

        analysis.options.forEachIndexed { index, option ->
          StreamOptionButton(
            option = option,
            index = index,
            enabled = !isBusy,
            isActive = activeOptionId != null && activeOptionId == option.id,
            onClick = { onOptionClick(option) },
          )
        }
      }
    }
  }
}

@Composable
private fun StreamOptionButton(
  option: StreamOption,
  index: Int,
  enabled: Boolean,
  isActive: Boolean,
  onClick: () -> Unit,
) {
  val tagId = option.id.ifBlank { index.toString() }
  val borderColor = when {
    isActive -> NeonEmerald
    enabled -> ObsidianBorder
    else -> ObsidianBorder.copy(alpha = 0.45f)
  }
  val containerColor = when {
    isActive -> NeonEmeraldContainer.copy(alpha = 0.55f)
    enabled -> ObsidianSurfaceElevated
    else -> ObsidianSurfaceElevated.copy(alpha = 0.55f)
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 68.dp)
      .clip(RoundedCornerShape(16.dp))
      .border(1.dp, borderColor, RoundedCornerShape(16.dp))
      .clickable(
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      )
      .testTag("option_button_$tagId"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Left: Resolution Badge (e.g., 1080p, 720p, ORIGINAL, 320 KBPS)
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .widthIn(min = 74.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(NeonEmeraldContainer)
          .border(1.dp, NeonEmerald.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
          .padding(horizontal = 8.dp, vertical = 8.dp),
      ) {
        Text(
          text = option.resolution,
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            color = NeonEmerald,
          ),
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("option_resolution_$tagId"),
        )
      }

      // Middle: Label & Description
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = option.label,
          style = MaterialTheme.typography.titleMedium,
          color = if (enabled) TextPrimary else TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("option_label_$tagId"),
        )
        if (option.description.isNotBlank()) {
          Text(
            text = option.description,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("option_desc_$tagId"),
          )
        }
      }

      // Right: Size Text (e.g., ~15.2 MB) & Format (MP4, M4A, MP3)
      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = option.sizeText?.takeIf { it.isNotBlank() } ?: stringResource(R.string.size_na),
          style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
          ),
          color = TextPrimary,
          modifier = Modifier.testTag("option_size_$tagId"),
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ObsidianSurfaceVariant)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        ) {
          Text(
            text = option.format,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              color = ElectricCyan,
            ),
            modifier = Modifier.testTag("option_format_$tagId"),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupportedPlatformsShowcase() {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ObsidianSurface.copy(alpha = 0.7f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, ObsidianBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.supported_platforms_label),
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          PlatformInfo.YOUTUBE,
          PlatformInfo.YTMUSIC,
          PlatformInfo.FACEBOOK,
          PlatformInfo.INSTAGRAM,
          PlatformInfo.TIKTOK,
        ).forEach { platform ->
          PlatformBadge(
            platform = platform,
            testTag = "supported_badge_${platform.key}",
          )
        }
      }

      Text(
        text = stringResource(R.string.share_tip_text),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }
  }
}

private fun readClipboardText(context: Context): String? {
  return try {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = cm?.primaryClip
    if (clip != null && clip.itemCount > 0) {
      clip.getItemAt(0).coerceToText(context)?.toString()
    } else {
      null
    }
  } catch (_: Exception) {
    null
  }
}
