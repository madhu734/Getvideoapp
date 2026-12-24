package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.download.FileDownloadHandler
import com.example.model.AnalyzeRequest
import com.example.model.AnalyzeResponse
import com.example.model.MediaMode
import com.example.model.PlatformDetector
import com.example.model.PlatformInfo
import com.example.model.PrepareRequest
import com.example.model.StreamOption
import com.example.network.ApiClient
import com.example.network.ApiHttpException
import com.example.network.ApunApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DownloaderUiState(
  val urlInput: String = "",
  val detectedPlatform: PlatformInfo? = null,
  val mode: MediaMode = MediaMode.VIDEO,
  val isBusy: Boolean = false,
  val processingStage: String = "",
  val processingProgress: Float? = null,
  val noticeMessage: String? = null,
  val isNoticeSuccess: Boolean = false,
  val errorMessage: String? = null,
  val analysisResult: AnalyzeResponse? = null,
  val activeOptionId: String? = null,
)

class DownloaderViewModel(
  private val apiService: ApunApiService,
  private val fileDownloader: FileDownloadHandler,
) : ViewModel() {

  private val _uiState = MutableStateFlow(DownloaderUiState())
  val uiState: StateFlow<DownloaderUiState> = _uiState.asStateFlow()

  private var activeJob: Job? = null

  /**
   * Updates the URL input field and immediately detects the platform domain
   * to display the corresponding platform badge (or "Unsupported link" badge).
   * If `autoAnalyzeOnPaste` is true (e.g. user pasted a full URL into the input box),
   * automatically triggers link analysis.
   */
  fun onUrlChanged(newText: String, autoAnalyzeOnPaste: Boolean = false) {
    if (_uiState.value.isBusy) return
    val previousText = _uiState.value.urlInput
    val platform = PlatformDetector.detectPlatform(newText)
    val errorForUnsupported = if (platform == PlatformInfo.UNSUPPORTED && newText.trim().length > 4) {
      "Unsupported link. Paste a YouTube, YT Music, Facebook, Instagram or TikTok URL."
    } else {
      null
    }

    _uiState.update { state ->
      state.copy(
        urlInput = newText,
        analysisResult = state.analysisResult.takeIf { previousText.trim() == newText.trim() },
        noticeMessage = null,
        isNoticeSuccess = false,
        detectedPlatform = platform,
        errorMessage = errorForUnsupported,
      )
    }

    // Detect if the user pasted a complete link directly into the text field via keyboard/context menu
    val deltaLength = newText.trim().length - previousText.trim().length
    val looksLikePaste = autoAnalyzeOnPaste || (
      deltaLength >= 10 &&
        newText.trim().isNotEmpty() &&
        platform != null &&
        platform != PlatformInfo.UNSUPPORTED
      )

    if (looksLikePaste && !_uiState.value.isBusy) {
      analyze()
    }
  }

  fun clearUrl() {
    if (_uiState.value.isBusy) return
    _uiState.update { state ->
      state.copy(
        urlInput = "",
        analysisResult = null,
        detectedPlatform = null,
        errorMessage = null,
        noticeMessage = null,
        isNoticeSuccess = false,
      )
    }
  }

  /**
   * Invoked when the user taps the Paste button.
   * Immediately populates the input box, updates the platform badge, and starts analysis.
   */
  fun onPasteFromClipboard(clipboardText: String?) {
    if (_uiState.value.isBusy) return
    clearMessages()
    val cleaned = clipboardText?.trim().orEmpty()
    if (cleaned.isEmpty()) {
      showError("Your clipboard is empty. Copy a link first.")
      return
    }
    val extractedUrl = PlatformDetector.extractUrlFromSharedText(cleaned)
    val platform = PlatformDetector.detectPlatform(extractedUrl)
    _uiState.update { state ->
      state.copy(
        urlInput = extractedUrl,
        analysisResult = null,
        processingStage = "",
        processingProgress = null,
        activeOptionId = null,
        isNoticeSuccess = false,
        detectedPlatform = platform,
      )
    }
    analyze()
  }

  /**
   * Invoked when an Android Share Intent (ACTION_SEND) arrives from YouTube,
   * Facebook, Instagram, TikTok, or YT Music.
   */
  fun onSharedTextReceived(sharedText: String?) {
    val extractedUrl = PlatformDetector.extractUrlFromSharedText(sharedText)
    if (extractedUrl.isEmpty()) return
    activeJob?.cancel()
    val platform = PlatformDetector.detectPlatform(extractedUrl)
    _uiState.update { state ->
      state.copy(
        urlInput = extractedUrl,
        analysisResult = null,
        processingStage = "",
        processingProgress = null,
        activeOptionId = null,
        isNoticeSuccess = false,
        detectedPlatform = platform,
        isBusy = false,
        errorMessage = null,
        noticeMessage = null,
      )
    }
    analyze()
  }

  /**
   * Toggles between Video and Audio modes.
   * If a result is currently displayed and the URL input is non-empty,
   * automatically triggers re-analysis for the current link in the new mode.
   */
  fun onModeSelected(newMode: MediaMode) {
    val current = _uiState.value
    if (current.isBusy || current.mode == newMode) return

    _uiState.update { it.copy(mode = newMode) }

    if (current.analysisResult != null && current.urlInput.trim().isNotEmpty()) {
      analyze()
    }
  }

  /**
   * Step 1: Analyzes the URL via POST /api/analyze with {"url": url, "mode": mode}.
   */
  fun analyze() {
    val current = _uiState.value
    if (current.isBusy) return

    val url = current.urlInput.trim()
    clearMessages()

    if (url.isEmpty()) {
      showError("Paste a link first.")
      return
    }

    val platform = PlatformDetector.detectPlatform(url)
    _uiState.update { it.copy(detectedPlatform = platform) }

    if (platform == null || platform == PlatformInfo.UNSUPPORTED) {
      showError("Unsupported link. Paste a YouTube, YT Music, Facebook, Instagram or TikTok URL.")
      return
    }

    activeJob = viewModelScope.launch {
      _uiState.update { state ->
        state.copy(
          isBusy = true,
          analysisResult = null,
          processingStage = "Analyzing link & reading available streams...",
          processingProgress = null,
          activeOptionId = null,
        )
      }

      try {
        val response = apiService.analyze(
          AnalyzeRequest(url = url, mode = _uiState.value.mode.apiValue)
        )
        if (!response.isSuccessful) {
          throw ApiHttpException(response.code(), ApiClient.extractErrorMessage(response))
        }
        val data = response.body()
          ?: throw ApiHttpException(500, "Something went wrong. Please try again.")

        val resolvedMode = MediaMode.fromApiValue(data.mode)
        val resolvedPlatform = PlatformInfo.fromKey(data.platform)
        val overrideNotice = if (data.modeOverridden && !data.overrideMessage.isNullOrBlank()) {
          data.overrideMessage
        } else {
          null
        }

        _uiState.update { state ->
          state.copy(
            mode = resolvedMode,
            detectedPlatform = resolvedPlatform,
            analysisResult = data,
            noticeMessage = overrideNotice,
            isNoticeSuccess = false,
            errorMessage = null,
          )
        }
      } catch (cancelled: CancellationException) {
        throw cancelled
      } catch (err: Exception) {
        if (isActive) showError(ApiClient.mapThrowableToUserMessage(err))
      } finally {
        if (isActive) _uiState.update { state ->
          state.copy(
            isBusy = false,
            processingStage = "",
            processingProgress = null,
          )
        }
      }
    }
  }

  /**
   * Steps 2, 3, and 4:
   * - Step 2: POST /api/prepare -> job_id
   * - Step 3: Poll GET /api/status/{job_id} every 600ms (up to 5 retries at 900ms on network failure)
   * - Step 4: When status == "ready", wait 350ms and trigger Android native DownloadManager
   */
  fun startDownload(option: StreamOption) {
    val current = _uiState.value
    val analysis = current.analysisResult ?: return
    if (current.isBusy) return

    clearMessages()

    activeJob = viewModelScope.launch {
      _uiState.update { state ->
        state.copy(
          isBusy = true,
          activeOptionId = option.id,
          processingStage = "Connecting to upstream server...",
          processingProgress = null,
        )
      }

      try {
        val prepResponse = apiService.prepare(
          PrepareRequest(
            url = analysis.url,
            kind = option.kind,
            formatSelector = option.formatSelector,
          )
        )
        if (!prepResponse.isSuccessful) {
          throw ApiHttpException(prepResponse.code(), ApiClient.extractErrorMessage(prepResponse))
        }
        val jobId = prepResponse.body()?.jobId
          ?: throw ApiHttpException(500, "Something went wrong. Please try again.")

        pollJobUntilReady(jobId = jobId, titleFallback = analysis.title)
      } catch (cancelled: CancellationException) {
        throw cancelled
      } catch (err: Exception) {
        if (isActive) showError(ApiClient.mapThrowableToUserMessage(err))
      } finally {
        if (isActive) _uiState.update { state ->
          state.copy(
            isBusy = false,
            activeOptionId = null,
            processingStage = "",
            processingProgress = null,
          )
        }
      }
    }
  }

  private suspend fun pollJobUntilReady(jobId: String, titleFallback: String) {
    var failures = 0
    while (true) {
      val statusData = try {
        val res = apiService.getStatus(jobId)
        if (!res.isSuccessful) {
          throw ApiHttpException(res.code(), ApiClient.extractErrorMessage(res))
        }
        val body = res.body()
          ?: throw ApiHttpException(500, "Something went wrong. Please try again.")
        failures = 0
        body
      } catch (cancelled: CancellationException) {
        throw cancelled
      } catch (err: Exception) {
        // Non-200 HTTP errors from the server (such as 404 expired job) should still respect retry or fail
        if (err is ApiHttpException && err.code in listOf(400, 403, 404, 422)) {
          throw err
        }
        failures++
        if (failures >= 5) {
          throw err
        }
        delay(900L)
        continue
      }

      _uiState.update { state ->
        state.copy(
          processingStage = statusData.stage ?: state.processingStage,
          processingProgress = statusData.progress,
        )
      }

      when (statusData.status) {
        "error" -> {
          throw ApiHttpException(
            422,
            statusData.error?.takeIf { it.isNotBlank() } ?: "The download failed."
          )
        }
        "ready" -> {
          delay(350L)
          fileDownloader.enqueueDownload(
            jobId = jobId,
            serverFilename = statusData.filename,
            titleFallback = titleFallback,
          )
          _uiState.update { state ->
            state.copy(
              noticeMessage = "Your download has started. Check your downloads folder.",
              isNoticeSuccess = true,
              errorMessage = null,
            )
          }
          return
        }
        else -> {
          delay(600L)
        }
      }
    }
  }

  private fun clearMessages() {
    _uiState.update { state ->
      state.copy(
        noticeMessage = null,
        isNoticeSuccess = false,
        errorMessage = null,
      )
    }
  }

  private fun showError(message: String) {
    _uiState.update { state ->
      state.copy(
        errorMessage = message,
        noticeMessage = null,
        isNoticeSuccess = false,
      )
    }
  }

  companion object {
    fun provideFactory(
      apiService: ApunApiService,
      fileDownloader: FileDownloadHandler,
    ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DownloaderViewModel(apiService, fileDownloader) as T
      }
    }
  }
}
