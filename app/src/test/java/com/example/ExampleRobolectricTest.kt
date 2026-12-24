package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.download.FileDownloadHandler
import com.example.model.AnalyzeRequest
import com.example.model.AnalyzeResponse
import com.example.model.JobStatusResponse
import com.example.model.MediaMode
import com.example.model.PlatformDetector
import com.example.model.PlatformInfo
import com.example.model.PrepareRequest
import com.example.model.PrepareResponse
import com.example.model.StreamOption
import com.example.network.ApunApiService
import com.example.viewmodel.DownloaderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun generatedAdaptersReadApiPayloads() {
    val moshi = com.example.network.ApiClient.moshi
    val response = moshi.adapter(PrepareResponse::class.java).fromJson("""{"job_id":"example"}""")
    assertEquals("example", response?.jobId)
    assertTrue(moshi.adapter(AnalyzeRequest::class.java).toJson(AnalyzeRequest("demo")).contains("video"))
  }

  @Test
  fun `read string from context matches Get Video`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Get Video", appName)
  }

  @Test
  fun `platform detector accurately identifies all 5 supported domains and rejects others`() {
    assertEquals(PlatformInfo.YOUTUBE, PlatformDetector.detectPlatform("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
    assertEquals(PlatformInfo.YOUTUBE, PlatformDetector.detectPlatform("youtu.be/dQw4w9WgXcQ"))
    assertEquals(PlatformInfo.YTMUSIC, PlatformDetector.detectPlatform("https://music.youtube.com/watch?v=abc"))
    assertEquals(PlatformInfo.FACEBOOK, PlatformDetector.detectPlatform("https://fb.watch/xyz123/"))
    assertEquals(PlatformInfo.INSTAGRAM, PlatformDetector.detectPlatform("https://www.instagram.com/reel/C12345/"))
    assertEquals(PlatformInfo.TIKTOK, PlatformDetector.detectPlatform("https://vm.tiktok.com/ZM1234/"))
    assertEquals(PlatformInfo.UNSUPPORTED, PlatformDetector.detectPlatform("https://vimeo.com/123456"))
    assertNull(PlatformDetector.detectPlatform("   "))
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `viewmodel handles mode override and triggers native download on ready`() = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
      var enqueuedJobId: String? = null
      var enqueuedFilename: String? = null

      val fakeApi = object : ApunApiService {
        override suspend fun analyze(request: AnalyzeRequest): Response<AnalyzeResponse> {
          return Response.success(
            AnalyzeResponse(
              platform = "ytmusic",
              platformLabel = "YT Music",
              mode = "audio",
              modeOverridden = true,
              overrideMessage = "YouTube Music links are audio-first, so we switched to Audio Only.",
              url = request.url,
              title = "Test Track",
              uploader = "Test Artist",
              duration = 215.0,
              durationText = "3:35",
              thumbnail = "https://example.com/thumb.jpg",
              options = listOf(
                StreamOption(
                  id = "m4a",
                  kind = "m4a",
                  label = "Original Studio Audio",
                  description = "Untouched master stream",
                  resolution = "ORIGINAL",
                  format = "M4A",
                  sizeText = "~4.2 MB",
                  formatSelector = null,
                )
              ),
            )
          )
        }

        override suspend fun prepare(request: PrepareRequest): Response<PrepareResponse> {
          return Response.success(PrepareResponse(jobId = "job_abc123"))
        }

        override suspend fun getStatus(jobId: String): Response<JobStatusResponse> {
          return Response.success(
            JobStatusResponse(
              status = "ready",
              stage = "Ready. Starting your download...",
              progress = 100f,
              error = null,
              filename = "Test Track.m4a",
            )
          )
        }
      }

      val fakeDownloader = object : FileDownloadHandler {
        override fun enqueueDownload(jobId: String, serverFilename: String?, titleFallback: String?): Long {
          enqueuedJobId = jobId
          enqueuedFilename = serverFilename
          return 42L
        }
      }

      val vm = DownloaderViewModel(fakeApi, fakeDownloader)
      vm.onPasteFromClipboard("https://music.youtube.com/watch?v=test123")
      advanceUntilIdle()

      val stateAfterAnalyze = vm.uiState.value
      assertEquals(MediaMode.AUDIO, stateAfterAnalyze.mode)
      assertEquals("YouTube Music links are audio-first, so we switched to Audio Only.", stateAfterAnalyze.noticeMessage)
      assertEquals("Test Track", stateAfterAnalyze.analysisResult?.title)

      val option = stateAfterAnalyze.analysisResult!!.options.first()
      vm.startDownload(option)
      advanceUntilIdle()

      assertEquals("job_abc123", enqueuedJobId)
      assertEquals("Test Track.m4a", enqueuedFilename)
      assertTrue(vm.uiState.value.isNoticeSuccess)
      vm.onUrlChanged("invalid")
      assertNull(vm.uiState.value.analysisResult)
      assertNull(vm.uiState.value.noticeMessage)
      vm.clearUrl()
      assertNull(vm.uiState.value.analysisResult)
    } finally {
      Dispatchers.resetMain()
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `viewmodel parses detail field from non-200 error response`() = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
      val fakeApi = object : ApunApiService {
        override suspend fun analyze(request: AnalyzeRequest): Response<AnalyzeResponse> {
          val errorJson = """{"detail":"This link belongs to a private Facebook group or restricted post."}"""
          return Response.error(403, errorJson.toResponseBody("application/json".toMediaType()))
        }

        override suspend fun prepare(request: PrepareRequest): Response<PrepareResponse> {
          throw UnsupportedOperationException()
        }

        override suspend fun getStatus(jobId: String): Response<JobStatusResponse> {
          throw UnsupportedOperationException()
        }
      }

      val fakeDownloader = object : FileDownloadHandler {
        override fun enqueueDownload(jobId: String, serverFilename: String?, titleFallback: String?): Long = 1L
      }

      val vm = DownloaderViewModel(fakeApi, fakeDownloader)
      vm.onUrlChanged("https://www.facebook.com/groups/123/posts/456", autoAnalyzeOnPaste = false)
      vm.analyze()
      advanceUntilIdle()

      assertEquals(
        "This link belongs to a private Facebook group or restricted post.",
        vm.uiState.value.errorMessage,
      )
    } finally {
      Dispatchers.resetMain()
    }
  }
}
