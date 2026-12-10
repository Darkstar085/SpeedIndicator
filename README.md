<p align="center">
  <img width="900" alt="Speed Indicator" src=".github/assets/banner.png" />
</p>

<p align="center">
  A modern Android network speed monitor that keeps real-time traffic speed and data usage visible at a glance.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2028%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android API 28+">
  <img src="https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Darkstar085/SpeedIndicator/main/.github/badges/kotlin.json&style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin version">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <br>
  <img src="https://img.shields.io/github/v/release/Darkstar085/SpeedIndicator?style=for-the-badge&label=Latest%20Release" alt="Latest release">
  <img src="https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Darkstar085/SpeedIndicator/main/.github/badges/downloads.json&style=for-the-badge&label=APK%20Downloads" alt="APK downloads">
  <a href="https://github.com/Darkstar085/SpeedIndicator/actions/workflows/release.yml"><img src="https://img.shields.io/github/actions/workflow/status/Darkstar085/SpeedIndicator/release.yml?style=for-the-badge&label=Build" alt="Build status"></a>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="MIT License">
</p>

---

## ✨ Features

- ⚡ Real-time download and upload speed monitoring
- 📊 Live speed waveform with peak speed, session duration, and daily reset countdown
- 📶 Separate Wi-Fi and mobile data usage tracking
- 📱 Per-app network data usage with search, sorting, and Wi-Fi/mobile breakdowns
- 📅 Historical usage logs across 7-day, monthly, and 3-month views
- 🎨 System, light, dark, and Pure Black OLED themes with dynamic color, preset accents, and custom solid/gradient colors
- 🔔 Persistent live speed status bar indicator with optional upload speed and lock-screen visibility controls
- 🔄 Automatic service recovery after process recreation and periodic six-hour recovery checks
- ♻️ Automatic retry when the live speed stream encounters an error
- 🔒 Usage Access, Battery Optimization, and OEM Auto-Start permission controls with guided Android 13+ restricted-settings help
- ⬇️ Background update checks with SHA-256 verified APK downloads and in-app installation
- 🚀 Foreground service with automatic startup after device boot
- 📱 Modern Jetpack Compose and Material 3 UI with Vitro glassmorphism overlays, categorized Settings, floating navigation bar, and predictive back transitions

## 🖼️ Screenshots

<p align="center">
  <img width="48%" alt="Dashboard" src=".github/assets/dashboard.png" />
  <img width="48%" alt="History" src=".github/assets/history.png" />
</p>
<p align="center">
  <img width="48%" alt="App Usage" src=".github/assets/app-usage.png" />
  <img width="48%" alt="Settings" src=".github/assets/settings.png" />
</p>

## 🧰 Tech Stack

| Area                    | Technology                                                                                                        |
|-------------------------|-------------------------------------------------------------------------------------------------------------------|
| Language                | Kotlin 2.4.21, Java 17                                                                                            |
| Android                 | Min API 28, compile API 37.2 / target API 37                                                                      |
| Build                   | Gradle 9.9.4, Android Gradle Plugin 9.5.3, KSP 2.3.15                                                             |
| UI                      | Jetpack Compose (BOM 2026.12.00), Material 3, Navigation Compose 2.10.2, Lifecycle 2.11.1                         |
| Dependency injection    | Hilt 2.61                                                                                                         |
| Local storage           | Room 2.8.5, Preferences DataStore 1.3.0                                                                           |
| Async & background work | Kotlin Coroutines / Flow, WorkManager 2.12.0, Android JobScheduler                                                |
| Serialization           | Kotlinx Serialization 1.13.0                                                                                      |
| UI libraries            | Lottie Compose 6.7.1, Vitro 0.1.0                                                                                 |
| Testing                 | JUnit 4.13.2, Robolectric 4.18.1, Coroutines Test 1.11.0, AndroidX Test Core 1.7.0, Espresso 3.7.0, Compose UI Test |

## 🗂️ Project Structure

The project is a single Android application module (`:app`), with the source organized into core,
data, domain, and UI packages.

```text
.
├── .github/
│   ├── assets/                         # README banner and screenshots
│   ├── badges/                         # Generated Kotlin and APK download badge data
│   ├── scripts/                        # Build, release, badge, and cleanup scripts
│   └── workflows/                      # Debug, release, badge, and cleanup workflows
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── res/                    # App resources
│       │   └── kotlin/com/sipun/netspeedindicator/
│       │       ├── MainActivity.kt
│       │       ├── NetSpeedApplication.kt
│       │       ├── core/
│       │       │   ├── di/
│       │       │   ├── network/
│       │       │   ├── receiver/
│       │       │   ├── service/
│       │       │   ├── state/
│       │       │   ├── update/
│       │       │   └── util/
│       │       ├── data/
│       │       │   ├── datasource/
│       │       │   ├── local/
│       │       │   │   ├── dao/
│       │       │   │   └── entity/
│       │       │   ├── mapper/
│       │       │   ├── preferences/
│       │       │   └── repository/
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── usecase/
│       │       └── ui/
│       │           ├── components/
│       │           ├── navigation/
│       │           ├── screens/
│       │           │   ├── main/
│       │           │   │   ├── appusage/
│       │           │   │   ├── history/
│       │           │   │   ├── home/
│       │           │   │   └── settings/
│       │           │   └── onboarding/
│       │           ├── theme/
│       │           └── util/
│       ├── androidTest/
│       │   └── kotlin/com/sipun/netspeedindicator/
│       │       └── ui/                 # Instrumented Compose UI tests
│       └── test/
│           └── kotlin/com/sipun/netspeedindicator/
│               ├── core/
│               ├── data/
│               ├── domain/
│               ├── ui/
│               └── MainDispatcherRule.kt
├── gradle/
│   ├── libs.versions.toml              # Central dependency versions
│   └── wrapper/                        # Gradle wrapper configuration
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

### Architecture Overview

- **`core`** — app-wide dependency injection, connectivity monitoring, foreground services, shared
  traffic state, update handling, permissions, and notification utilities.
- **`data`** — traffic and app-usage data sources, Room persistence, preferences, data mapping, and
  repository implementations.
- **`domain`** — usage and speed models, repository contracts, and application use cases.
- **`ui`** — Jetpack Compose screens, ViewModels, navigation, reusable components, and theming.

## 🚀 Quick Start

### Requirements

- Android Studio
- JDK 17
- Android SDK 37.2 for development
- Android 9.0 (API 28) or newer for the app

### Clone

```bash
git clone https://github.com/Darkstar085/SpeedIndicator.git
cd SpeedIndicator
```

### Build

```bash
./gradlew assembleDebug
```

The generated debug APK is available under `app/build/outputs/apk/debug/`.

## 📦 Releases

Download the latest APK from
the [latest release](https://github.com/Darkstar085/SpeedIndicator/releases/latest), or browse all
available builds on the [Releases](https://github.com/Darkstar085/SpeedIndicator/releases) page.

## 🔐 Permissions

Speed Indicator uses Android's network and usage statistics APIs to measure traffic and present
usage information. Some features require additional system access, which can be enabled from
**Settings** inside the app.

- **Usage Access** — required for data usage tracking.
  > **Note for sideloaded APKs (Android 13+):** If **Allow permission** is greyed out with *"Controlled by restricted setting"*, tap the disabled toggle once, then open **Settings → Apps → Net Speed Indicator → `⋮` → Allow restricted settings** and return to **Usage Access**. (On Samsung One UI, if `⋮` is hidden, check **Settings → Security and privacy → Auto Blocker**.)
- **Battery Optimization** — can be disabled to improve continuous monitoring reliability.
- **Install Unknown Apps** — required when installing updates downloaded directly by the app.

## 💡 Inspiration

The project was inspired by the open-source
**[NetSpeedIndicator](https://github.com/ronyaburaihan/NetSpeedIndicator)**. It influenced the
initial concept of building an Android network speed and data usage monitor.

## 🤝 Contributing

Bug reports, suggestions, and improvements are welcome. Please keep contributions focused and follow
the existing Kotlin and Jetpack Compose conventions.

## 📄 License

Speed Indicator is licensed under the [MIT License](LICENSE).

---

<p align="center">
  <strong>Speed Indicator</strong> — Know your network at a glance.
</p>
