# Get Video — Native Android Media Downloader

**Get Video** is a sleek, single-screen native Android media downloader crafted with Kotlin and Jetpack Compose, powered by the live `https://download.tmadhu.me` extraction engine. It enables instant video and studio-grade audio downloading from YouTube, YouTube Music, Facebook, Instagram, and TikTok via direct clipboard paste or Android's system Share sheet.

---

### User Review & Critical Decisions

> [!IMPORTANT]
> The following product and design choices have been aligned based on your preferences and the live backend specification:

- **Confirmed App Identity & Language**: Full English user interface matching the website's copy and status messages, with the application and header title set to **"Get Video"**.
- **Confirmed Screen Scope**: A focused, single-screen experience mirroring the core downloader workflow—free of admin panels, cookie settings, or extra navigation tabs.
- **Confirmed Visual Aesthetic**: Sleek obsidian dark theme (`#090C10` canvas, `#121722` elevated cards) paired with vibrant neon cyan-emerald accents (`#00E5A3` primary, `#00C2FF` secondary gradient) and authentic platform badges.

---

### 1. Overview & Core Concept

- **What It Does**: Lets users paste or share links from supported social/video platforms, inspect available video resolutions (`1080p`, `720p`, `Low`) or audio streams (`Original M4A`, `320 kbps MP3`), watch live server-side FFmpeg/stream preparation stages in real time, and save the finished media directly into the device's public `Downloads` folder via Android's native `DownloadManager`.
- **Target Audience / Persona**: Mobile users who want a fast, ad-free, one-tap native workflow to save public videos or music tracks directly from YouTube, YT Music, Facebook, Instagram, or TikTok using the Android Share menu or clipboard.
- **Key Value**: Eliminates browser tab switching by integrating directly into Android's `ACTION_SEND` share sheet and system `DownloadManager` notifications while preserving the exact multi-stage extraction, BotGuard PO-token handling, and FFmpeg remuxing power of the backend server.

---

### 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Direct Share Flow (`ACTION_SEND`)**: User taps *Share* inside YouTube, TikTok, Instagram, or Facebook and selects **Get Video** -> App opens with the shared URL extracted and populated -> Platform badge lights up immediately -> Link analysis begins automatically.
  2. **One-Tap Clipboard Paste Flow**: User taps the **Paste** button (or pastes into the URL field) -> App reads the clipboard text, validates the domain, displays the corresponding platform badge, and automatically triggers `/api/analyze`.
  3. **Mode Switching & Override Flow**: User toggles between **Video** (default) and **Audio** on the top segmented pill bar. If a media result is already loaded, switching modes automatically re-analyzes the current link in the new mode. If the server overrides the mode (e.g., YouTube Music links auto-switching to `audio`, or audio-only posts), the segmented toggle updates automatically and an informational notice banner displays `override_message`.
  4. **Preparation, Polling & Native Download Flow**: User taps a resolution/format option card -> UI locks interactive controls and reveals the live processing console with animated kinetic typography, live `stage` telemetry, and a smooth progress bar -> Once status reaches `ready`, after a 350ms pause, Android's native `DownloadManager` starts saving `/api/file/{job_id}` to `Downloads` using the server-provided `filename` and posts a system download notification.

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Precision dark utility with glassmorphic surface layering, crisp 1dp hairline borders, and tactile pill badges.
  - *Color Palette & Mood*:
    - `--background`: `#090C10` (Deep Obsidian)
    - `--surface`: `#121722` (Elevated Slate Card)
    - `--surface-variant`: `#1A2232` (Interactive Option Row & Input Container)
    - `--primary`: `#00E5A3` (Neon Mint-Emerald Accent)
    - `--secondary`: `#00C2FF` (Electric Cyan Progress & Glow Accent)
    - `--error`: `#FF4D6A` (High-Contrast Coral Red for Error Banners)
    - *Platform Brand Badges*:
      - **YouTube**: `#FF0033`
      - **YT Music**: `#FF0033`
      - **Facebook**: `#1877F2`
      - **Instagram**: `#E1306C`
      - **TikTok**: `#111318` (with crisp light stroke and icon contrast)
      - **Unsupported Link**: Muted warning badge (`Unsupported link`) with clear validation guidance.
  - *Typography & Hierarchy*:
    - **Display / Headers**: *Space Grotesk* (bold geometric title & resolution badges).
    - **Body / UI Labels**: *Plus Jakarta Sans* (clean, legible descriptions and metadata).
    - **Live Stage Telemetry & Size Badges**: *JetBrains Mono* (tabular monospace for real-time FFmpeg stages, percentages, and file sizes).
  - *Component Styling & Layout*: Edge-to-edge layout (`enableEdgeToEdge()`) with safe drawing insets, responsive width constraints (`widthIn(max = 600.dp)`) for foldables/tablets, and 48dp+ minimum touch targets across all buttons and option cards.

- **Interactive Feedback & Motion**:
  - Instant platform badge reveal as characters are typed or pasted.
  - Kinetic wave/pulse animation (`"wait, processing..."`) paired with an animated progress indicator during `/api/analyze` and `/api/status/{job_id}` polling.
  - Distinct Notice Banner (amber/info for mode overrides, emerald for download started) and Error Box (displaying exact server `detail` messages).

---

### 3. Key Product Decisions & Trade-Offs

- **Decision 1: Native `DownloadManager` for Final File Delivery**
  - *Chosen Approach*: Delegate the final `GET /api/file/{job_id}` transfer to Android's system `DownloadManager` targeting `Environment.DIRECTORY_DOWNLOADS` with `NOTIFY_COMPLETED`.
  - *Why*: Continues downloading reliably in the background even if the user switches apps, requires zero broad storage permissions on modern Android, and automatically surfaces the completed file in the system notification shade and Files app.
  - *Alternatives Considered*: Streaming bytes manually via OkHttp into app-private storage, which would require manual notification management and extra file-export steps.

- **Decision 2: Strict Timeout & Resilient Status Polling**
  - *Chosen Approach*: Configure the HTTP client with a 95-second timeout for `/api/analyze` (satisfying the >=90s requirement for cold extraction) and implement a coroutine polling loop at 600ms intervals with up to 5 automatic retries (at 900ms intervals) on transient network errors.
  - *Why*: Matches the exact timing contract of the web client and backend job lifecycle so temporary mobile network hiccups do not abort an active FFmpeg remux job.

- **Decision 3: Client-Side URL Extraction & Domain Validation**
  - *Chosen Approach*: Extract the first valid URL from shared text payloads (handling apps like TikTok or Facebook that prepend caption text when sharing) and run exact hostname suffix matching (`youtube.com`, `youtu.be`, `music.youtube.com`, `facebook.com`, `fb.watch`, `fb.gg`, `instagram.com`, `tiktok.com`) before calling the API.
  - *Why*: Provides zero-latency visual badge feedback while preventing unnecessary server round-trips for unsupported domains.

---

### 4. Technical Architecture & Data Strategy *(Technical Reference)*

- **Architecture & Component Diagram**:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     Android System & External Apps                      │
│   [ Share Sheet (ACTION_SEND) ]    [ Clipboard ]    [ DownloadManager ] │
└─────────────────┬────────────────────────┬───────────────────▲──────────┘
                  │                        │                   │
                  ▼                        ▼                   │
┌─────────────────────────────────────────────────────────────────────────┐
│                  Get Video UI Layer (Jetpack Compose)                   │
│  ┌───────────────────────────────────────────────────────────────────┐  │
│  │ Header ("Get Video") + Segmented Mode Toggle (Video | Audio)      │  │
│  ├───────────────────────────────────────────────────────────────────┤  │
│  │ URL Input Field + Auto-Paste Button + Analyze Action Button       │  │
│  │ Dynamic Platform Badge (YouTube/YTMusic/FB/IG/TikTok/Unsupported) │  │
│  ├───────────────────────────────────────────────────────────────────┤  │
│  │ Status Banners: Override Notice Banner | Detailed Error Box       │  │
│  │ Live Telemetry Card: Kinetic Loader + Stage Text + Progress Bar   │  │
│  ├───────────────────────────────────────────────────────────────────┤  │
│  │ Media Result Card:                                                │  │
│  │  • 16:9 Thumbnail (Platform Vector Fallback) + Duration Chip      │  │
│  │  • Platform Badge + Title + Uploader / Artist                     │  │
│  │  • Stream Option Cards (Resolution | Label & Desc | Size & Format)│  │
│  └───────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────┬───────────────────────────────────────┘
                                  │ StateFlow<DownloaderUiState>
                                  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│               DownloaderViewModel & MediaRepository                     │
│  • URL Normalizer & 5-Platform Domain Detector                          │
│  • Mode Toggle Re-Analysis Coordinator                                  │
│  • Polling Engine (600ms interval, 5x retry @ 900ms, 350ms ready delay) │
│  • Non-200 HTTP Error Body Parser (extracts JSON `detail` field)        │
└─────────────────────────────────┬───────────────────────────────────────┘
                                  │ Retrofit + OkHttp (95s Timeout)
                                  ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                 Live Backend (https://download.tmadhu.me)               │
│   POST /api/analyze  ──►  POST /api/prepare  ──►  GET /api/status/{id}  │
│                                                        │                │
│                                                        ▼                │
│                                              GET /api/file/{id}         │
└─────────────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**:
  - `PlatformType`: Enum defining `YOUTUBE` (`#FF0033`), `YTMUSIC` (`#FF0033`), `FACEBOOK` (`#1877F2`), `INSTAGRAM` (`#E1306C`), `TIKTOK` (`#111318`), and `UNSUPPORTED`.
  - `AnalyzeRequest` / `AnalyzeResponse`: Mirrors `/api/analyze` payload including `platform`, `platform_label`, `mode`, `mode_overridden`, `override_message`, `url`, `title`, `uploader`, `duration`, `duration_text`, `thumbnail`, and `options` (`id`, `kind`, `label`, `description`, `resolution`, `format`, `size_bytes`, `size_text`, `format_selector`).
  - `PrepareRequest` / `PrepareResponse`: Sends `url`, `kind`, `format_selector` to `/api/prepare` and receives `job_id`.
  - `JobStatusResponse`: Maps `/api/status/{job_id}` fields (`status`, `stage`, `progress`, `error`, `filename`).
  - `DownloaderUiState`: Single immutable state holding `urlInput`, `detectedPlatform`, `mode` (`"video"` or `"audio"`), `isBusy`, `processingStage`, `processingProgress`, `noticeMessage`, `isNoticeSuccess`, `errorMessage`, and `analysisResult`.

- **Interactive Component & State Mapping**:
  - **URL Input & Live Badge**: Updating text runs `detectPlatform(url)` synchronously; if non-empty, renders the platform badge or `"Unsupported link"`.
  - **Paste Button & Field Paste Detection**: Reads clipboard text (or intercepts multi-character paste into the text field), populates `urlInput`, and immediately invokes `analyze()`.
  - **Segmented Mode Toggle**: Disabled while `isBusy == true`. When tapped in idle state, updates `mode`; if `analysisResult != null` and `urlInput.isNotBlank()`, immediately calls `analyze()` with the newly selected mode.
  - **Option Card Tap**: Invokes `startDownload(option)`, locking all buttons (`isBusy = true`), posting to `/api/prepare`, and entering `pollJob(jobId)` until `status == "ready"` or `"error"`.
