# BodyFlow — Zero-Equipment Calisthenics Tracker

**BodyFlow** is a native, offline-first Android calisthenics workout tracker built with **Kotlin**, **Jetpack Compose**, and **Material 3**. Designed around **≤ 20-minute daily bodyweight sessions**, it requires **zero gym equipment**, **no account**, and **no internet connection**.

<p align="center">
  <a href="https://github.com/YOUR_USERNAME/YOUR_REPO/releases/latest/download/BodyFlow-debug.apk">
    <img src="https://img.shields.io/badge/DOWNLOAD_APK-Install_on_Android-CCFF00?style=for-the-badge&logo=android&logoColor=0B0D10&labelColor=0B0D10" alt="Download BodyFlow APK for Android" height="44" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/YOUR_USERNAME/YOUR_REPO/releases/latest">
    <img src="https://img.shields.io/badge/GitHub-Latest_Release-151A22?style=flat-square&logo=github&logoColor=white" alt="Latest Release" />
  </a>
  <a href="https://github.com/YOUR_USERNAME/YOUR_REPO/actions/workflows/build-apk.yml">
    <img src="https://img.shields.io/badge/APK_Build-GitHub_Actions-22C55E?style=flat-square&logo=githubactions&logoColor=white" alt="Build Android APK" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B_(API_24)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Equipment-Zero_Equipment-CCFF00?style=flat-square&labelColor=0B0D10" alt="Zero Equipment" />
</p>

> **Repo owner setup:** Replace `YOUR_USERNAME/YOUR_REPO` in the download links above with your GitHub username and repository name after pushing. Pushing to `main` automatically builds and attaches `BodyFlow-debug.apk` to your latest GitHub Release so the button works immediately.

---

## Features

### 1. Level-Based Progression Trees (L1–L6) & Animated Demos
- **5 Zero-Equipment Pillars** with 6 progressive levels each:
  - **Push:** Wall Push-up → Incline → Knee → Standard → Diamond → Archer / Pseudo-Planche Push-up
  - **Legs:** Assisted Squat → Bodyweight Squat → Reverse Lunge → Split Squat → Shrimp Squat → Pistol Squat
  - **Back & Posterior (Floor):** Glute Bridge → Prone Superman → Reverse Snow Angels → Single-Leg Glute Bridge → Floor Y-T-W Raises → Prone Floor Pulls / Bridge Hold
  - **Shoulders:** Pike Hold → Pike Push-up → Elevated Pike Push-up → Chest-to-Wall Handstand Hold → Wall Handstand Shoulder Taps → Wall Handstand Push-up
  - **Core:** Dead Bug → Plank Hold → Hollow Body Hold → Lying Leg Raises → V-Ups → Floor L-Sit / Tuck Planche Hold
- Looping **vector movement demos**, form cues, target muscles, **Auto Level-Up** when you hit Mastery Targets, and support for custom bodyweight exercises.

### 2. Drag-and-Drop Custom Routine Studio & Live BodyFlow Score
- Build custom routines by dragging exercises directly from the bottom tray into the routine drop zone and reordering them with drag handles.
- Real-time **BodyFlow Score (0–100)** calculated automatically from **Intensity**, **5-Pillar Muscle Group Balance**, and **20-Minute Session Fit**, with live coaching tips.
- Includes 3 editable starter plans, **Live Duration Estimator**, **Warm-up sets**, **Supersets**, **Planned Deload Weeks** (~35% recovery reduction), and **PDF Plan Printing**.

### 3. Active 20-Minute Workout Experience
- One-tap **Start Today's 20-Min Session** with a live 20-minute header progress bar and optional **Screen Wake Lock**.
- **Unilateral Per-Side Logging:** Side-by-side `L` / `R` rep inputs with a `=` sync toggle.
- **Swipe Gestures:** Swipe right on any set to copy it, or swipe left to delete with an Undo bar.
- Built-in **Isometric Hold Timer**, auto-starting **Rest Timer** (with audio beep & optional screen flash), mid-workout **-1 / +1 Level Swap**, **Form Quality** tags (`Clean`, `Grind`, `Form Breakdown`), and live **PR Detection**.

### 4. Interactive Human Body SVG Muscle Map & Progress Tracking
- Custom Canvas **anatomical front-and-back Human Body SVG** with tap-to-inspect muscles and live Room-backed color states for **Volume (7-day sets)**, **Recovery (0–100% readiness)**, and **Untrained (14d+)** modes.
- Daily streak counter, 84-day activity heatmap, body-weight trend chart with weekly rate & goal line, and offline **Progress Photos** with a draggable **Before / After** slider.

### 5. Android Home Screen Widget
- Compact home screen widget displaying your **Daily Streak**, **Muscle Recovery %**, and a one-tap **Start 20-Min Session** button.
- Can be added via the Android widget picker or pinned directly from **Settings → Home Screen Widget**.

### 6. 100% Offline Data Ownership & Localization
- Stored locally on device using **Room SQLite**, **DataStore Preferences**, and private app storage.
- Full **JSON Backup / Restore** and **CSV Import / Export** (supports Strong, Hevy, and FitNotes CSV formats).
- Available in **26 languages** with automatic RTL layout support, plus an **Obsidian & Electric Lime** dark theme and light mode toggle.

---

## How to Download & Install on Android via GitHub

Because GitHub hosts source code, you install the app on your Android phone by downloading a compiled **`.apk`** file from **GitHub Releases** or **GitHub Actions**.

### Method 1: Download from GitHub Releases (Easiest on Android)
1. On your Android phone, open this repository in Chrome or your browser.
2. Scroll down and tap **Releases** (or open `https://github.com/<your-username>/<your-repo>/releases/latest`).
3. Under **Assets**, tap the `.apk` file (for example, `BodyFlow-debug.apk`) to download it.
4. Once downloaded, tap the file in your notification shade or open the **Files** app → **Downloads**.
5. If Android asks for permission to install apps from your browser:
   - Tap **Settings** → toggle on **Allow from this source** → go back and tap **Install**.
6. Tap **Open** to launch **BodyFlow**!

### Method 2: Download an Auto-Built APK from GitHub Actions
This repository includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`) that automatically builds an installable Android APK on every push to `main`.
1. Open the **Actions** tab at the top of the GitHub repository (you must be signed into a GitHub account to download Actions artifacts).
2. Tap the latest green **Build Android APK** workflow run.
3. Scroll down to the **Artifacts** section and tap **`BodyFlow-debug-apk`** to download the `.zip` archive.
4. Open your Android **Files** app, extract the `.zip` file, and tap **`app-debug.apk`** (or `BodyFlow-debug.apk`) to install.

### Method 3: Publish Your Own Release APK on GitHub (For Repo Owners)
If you just pushed this project to your own GitHub repository and want a direct download link for Android:
- **Automatic Release via Git Tag:** Push a version tag (e.g., `v1.0.0`):
  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```
  GitHub Actions will automatically build `BodyFlow-debug.apk` and publish it under **Releases → v1.0.0**!
- **Manual Release Upload:**
  1. Export an APK from **Google AI Studio** (Settings menu → Export APK) or build locally in Android Studio (**Build → Build Bundle(s) / APK(s) → Build APK(s)**).
  2. On GitHub, go to **Releases → Draft a new release**, create a tag like `v1.0.0`, drag-and-drop your `.apk` into **Attach binaries**, and click **Publish release**.

---

## Building Locally (Developers)

### Requirements
- **Android Studio** (Meerkat / Narwhal or newer) with **Android SDK 36**
- **JDK 17+** (or JDK 11+ compatible with Gradle 9.3)

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
   ```
2. Decode the included debug keystore so the `debugConfig` signing configuration resolves cleanly:
   - **macOS / Linux:**
     ```bash
     base64 -d debug.keystore.base64 > debug.keystore
     ```
   - **Windows (PowerShell):**
     ```powershell
     [IO.File]::WriteAllBytes("debug.keystore", [Convert]::FromBase64String((Get-Content debug.keystore.base64 -Raw)))
     ```
3. Open the folder in **Android Studio**, let Gradle sync, and click **Run** (or build the APK via `gradle :app:assembleDebug`).
4. Find the compiled APK at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Custom Canvas SVG Rendering
- **Architecture:** MVVM with `StateFlow` & Coroutines
- **Local Storage:** Room SQLite (`KSP`), Jetpack DataStore Preferences
- **Media:** Coil 2, Android Zero-Permission Photo Picker (`PickVisualMedia`)
- **Widget:** Android `AppWidgetProvider` + `RemoteViews` synced directly with Room
