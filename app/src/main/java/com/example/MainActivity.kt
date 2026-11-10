package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.download.NativeFileDownloader
import com.example.network.ApiClient
import com.example.ui.DownloaderScreen
import com.example.ui.theme.GetVideoTheme
import com.example.ui.theme.ObsidianBackground
import com.example.viewmodel.DownloaderViewModel

class MainActivity : ComponentActivity() {

  private val viewModel: DownloaderViewModel by viewModels {
    DownloaderViewModel.provideFactory(
      apiService = ApiClient.service,
      fileDownloader = NativeFileDownloader(applicationContext),
    )
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    if (savedInstanceState == null) {
      handleIncomingShareIntent(intent)
    }

    setContent {
      GetVideoTheme {
        // Request POST_NOTIFICATIONS on Android 13+ so DownloadManager completion notifications are visible
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { /* DownloadManager proceeds regardless */ },
          )
          LaunchedEffect(Unit) {
            if (
              ContextCompat.checkSelfPermission(
                this@MainActivity,
                Manifest.permission.POST_NOTIFICATIONS,
              ) != PackageManager.PERMISSION_GRANTED
            ) {
              permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
          }
        }

        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = ObsidianBackground,
        ) {
          DownloaderScreen(
            uiState = uiState,
            onUrlChanged = { viewModel.onUrlChanged(it) },
            onClearUrl = { viewModel.clearUrl() },
            onPasteText = { viewModel.onPasteFromClipboard(it) },
            onModeSelected = { viewModel.onModeSelected(it) },
            onAnalyzeClick = { viewModel.analyze() },
            onOptionClick = { viewModel.startDownload(it) },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleIncomingShareIntent(intent)
  }

  private fun handleIncomingShareIntent(intent: Intent?) {
    if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
      val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
      if (!sharedText.isNullOrBlank()) {
        viewModel.onSharedTextReceived(sharedText)
      }
    }
  }
}
