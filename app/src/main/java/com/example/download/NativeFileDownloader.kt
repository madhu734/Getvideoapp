package com.example.download

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.network.ApiClient

interface FileDownloadHandler {
  fun enqueueDownload(jobId: String, serverFilename: String?, titleFallback: String?): Long
}

class NativeFileDownloader(private val context: Context) : FileDownloadHandler {

  override fun enqueueDownload(
    jobId: String,
    serverFilename: String?,
    titleFallback: String?,
  ): Long {
    val downloadUrl = ApiClient.buildFileDownloadUrl(jobId)
    val sanitizedFilename = sanitizeFilename(
      rawName = serverFilename ?: titleFallback ?: "get_video_$jobId.mp4"
    )
    val mimeType = resolveMimeType(sanitizedFilename)

    val request = DownloadManager.Request(Uri.parse(downloadUrl))
      .setTitle(sanitizedFilename)
      .setDescription("Downloading media via Get Video")
      .setMimeType(mimeType)
      .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
      .setAllowedOverMetered(true)
      .setAllowedOverRoaming(true)
      .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, sanitizedFilename)

    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    return dm.enqueue(request)
  }

  private fun sanitizeFilename(rawName: String): String {
    val cleaned = rawName
      .replace(Regex("[\\\\/:*?\"<>|\\x00-\\x1F]"), "_")
      .trim()
      .trimStart('.')
    return cleaned.ifEmpty { "get_video_download.mp4" }
  }

  private fun resolveMimeType(filename: String): String {
    val lower = filename.lowercase()
    return when {
      lower.endsWith(".mp4") -> "video/mp4"
      lower.endsWith(".m4a") -> "audio/mp4"
      lower.endsWith(".mp3") -> "audio/mpeg"
      else -> "application/octet-stream"
    }
  }
}
