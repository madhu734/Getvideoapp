package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PlatformFacebookBlue
import com.example.ui.theme.PlatformInstagramPink
import com.example.ui.theme.PlatformTikTokDark
import com.example.ui.theme.PlatformYouTubeRed
import com.example.ui.theme.PlatformYtMusicRed
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.net.URI

enum class MediaMode(val apiValue: String, val displayLabel: String) {
  VIDEO("video", "Video"),
  AUDIO("audio", "Audio");

  companion object {
    fun fromApiValue(value: String?): MediaMode {
      return if (value?.lowercase() == "audio") AUDIO else VIDEO
    }
  }
}

enum class PlatformInfo(
  val key: String,
  val label: String,
  val brandColor: Color,
) {
  YOUTUBE("youtube", "YouTube", PlatformYouTubeRed),
  YTMUSIC("ytmusic", "YT Music", PlatformYtMusicRed),
  FACEBOOK("facebook", "Facebook", PlatformFacebookBlue),
  INSTAGRAM("instagram", "Instagram", PlatformInstagramPink),
  TIKTOK("tiktok", "TikTok", PlatformTikTokDark),
  UNSUPPORTED("unsupported", "Unsupported link", Color(0xFFFF4D6A));

  companion object {
    fun fromKey(key: String?): PlatformInfo {
      return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: UNSUPPORTED
    }
  }
}

object PlatformDetector {
  private val SCHEME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
  private val URL_FINDER_REGEX = Regex("(https?://[^\\s\"'<>]+)", RegexOption.IGNORE_CASE)

  /**
   * Extracts a clean URL from shared text payloads (e.g., when TikTok or Facebook
   * shares "Check out this video! https://vm.tiktok.com/...").
   */
  fun extractUrlFromSharedText(rawText: String?): String {
    val trimmed = rawText?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    val match = URL_FINDER_REGEX.find(trimmed)
    return match?.value?.trimEnd('.', ',', ')', ']', ';') ?: trimmed
  }

  /**
   * Mirrors the exact platform detection logic from app.js and main.py:
   * - music.youtube.com -> ytmusic (#FF0033)
   * - youtube.com, youtube-nocookie.com, youtu.be -> youtube (#FF0033)
   * - facebook.com, fb.watch, fb.gg -> facebook (#1877F2)
   * - instagram.com -> instagram (#E1306C)
   * - tiktok.com -> tiktok (#111318)
   * Returns null if input is blank, or PlatformInfo.UNSUPPORTED if outside the 5 supported platforms.
   */
  fun detectPlatform(raw: String?): PlatformInfo? {
    var url = raw?.trim().orEmpty()
    if (url.isEmpty()) return null
    if (!SCHEME_REGEX.containsMatchIn(url)) {
      url = "https://$url"
    }
    val host = try {
      val uri = URI(url)
      val scheme = uri.scheme?.lowercase()
      if (scheme != "http" && scheme != "https") return PlatformInfo.UNSUPPORTED
      uri.host?.lowercase() ?: return PlatformInfo.UNSUPPORTED
    } catch (_: Exception) {
      return PlatformInfo.UNSUPPORTED
    }

    fun isHost(vararg domains: String): Boolean {
      return domains.any { d -> host == d || host.endsWith(".$d") }
    }

    return when {
      host == "music.youtube.com" -> PlatformInfo.YTMUSIC
      isHost("youtube.com", "youtube-nocookie.com") || host == "youtu.be" -> PlatformInfo.YOUTUBE
      isHost("facebook.com", "fb.watch", "fb.gg") -> PlatformInfo.FACEBOOK
      isHost("instagram.com") -> PlatformInfo.INSTAGRAM
      isHost("tiktok.com") -> PlatformInfo.TIKTOK
      else -> PlatformInfo.UNSUPPORTED
    }
  }
}

@JsonClass(generateAdapter = true)
data class AnalyzeRequest(
  @Json(name = "url") val url: String,
  @Json(name = "mode") val mode: String = "video",
)

@JsonClass(generateAdapter = true)
data class StreamOption(
  @Json(name = "id") val id: String = "",
  @Json(name = "kind") val kind: String,
  @Json(name = "label") val label: String,
  @Json(name = "description") val description: String = "",
  @Json(name = "resolution") val resolution: String,
  @Json(name = "format") val format: String,
  @Json(name = "size_bytes") val sizeBytes: Long? = null,
  @Json(name = "size_text") val sizeText: String? = null,
  @Json(name = "format_selector") val formatSelector: String? = null,
)

@JsonClass(generateAdapter = true)
data class AnalyzeResponse(
  @Json(name = "platform") val platform: String,
  @Json(name = "platform_label") val platformLabel: String? = null,
  @Json(name = "mode") val mode: String,
  @Json(name = "mode_overridden") val modeOverridden: Boolean = false,
  @Json(name = "override_message") val overrideMessage: String? = null,
  @Json(name = "url") val url: String,
  @Json(name = "title") val title: String,
  @Json(name = "uploader") val uploader: String? = null,
  @Json(name = "duration") val duration: Double? = null,
  @Json(name = "duration_text") val durationText: String? = null,
  @Json(name = "thumbnail") val thumbnail: String? = null,
  @Json(name = "options") val options: List<StreamOption> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PrepareRequest(
  @Json(name = "url") val url: String,
  @Json(name = "kind") val kind: String,
  @Json(name = "format_selector") val formatSelector: String? = null,
)

@JsonClass(generateAdapter = true)
data class PrepareResponse(
  @Json(name = "job_id") val jobId: String,
)

@JsonClass(generateAdapter = true)
data class JobStatusResponse(
  @Json(name = "status") val status: String,
  @Json(name = "stage") val stage: String? = null,
  @Json(name = "progress") val progress: Float? = null,
  @Json(name = "error") val error: String? = null,
  @Json(name = "filename") val filename: String? = null,
)
