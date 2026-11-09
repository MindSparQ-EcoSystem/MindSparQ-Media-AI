# MindSparQ Media AI — Next-Generation Audio & Cinema Video Player

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-purple.svg?logo=kotlin)](https://kotlinlang.org)
[![AndroidX Media3](https://img.shields.io/badge/Media3-1.8.0-blue.svg?logo=android)](https://developer.android.com/media/media3)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-1.7.8-4285F4.svg?logo=jetpackcompose)](https://developer.android.com/compose)
[![minSdk](https://img.shields.io/badge/minSdk-26%20(Android%208.0+)-green.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Zero Telemetry](https://img.shields.io/badge/Privacy-100%25%20Zero%20Telemetry-brightgreen.svg)]()
[![Ad-Free](https://img.shields.io/badge/Ads-100%25%20Ad--Free-success.svg)]()

**MindSparQ Media AI** is an advanced, AI-powered native Android Audio & Cinema Video Player designed for true audiophiles and cinema enthusiasts. Engineered with a clean modern Jetpack Compose interface, 10-band capability-aware DSP audio engine, hardware-accelerated video renderer with Picture-in-Picture, offline deterministic voice control, and a pluggable AI Media Studio.

---

## ✨ Key Capabilities

### 🎧 Professional Sound Studio
- **10-Band Precision Equalizer:** Dynamically queries hardware-supported frequency bands and safely attaches to the real player audio session ID (never session 0 per Android recommendations).
- **DynamicsProcessing & Peak Limiter:** Studio-grade multi-band compression and anti-clipping peak limiter for crystal-clear sound at high volumes.
- **Bass Boost & Loudness Enhancer:** Fine-grained sub-bass amplification and loudness enhancement for headphones and external DACs.
- **Real-Time FFT Spectrum Visualizer:** 30fps dynamic audio visualizer with 16-band reactive frequency bars.
- **12 Studio Presets:** Flat, Bass Boost, Deep Bass, Vocal, Podcast, Classical, Jazz, Rock, Pop, Electronic, Acoustic, and Cinema.

### 🎬 Advanced Cinema Video Experience
- **Hardware-Accelerated Decoders:** 4K, HDR, and high-framerate playback powered by AndroidX Media3 / ExoPlayer with FFmpeg audio fallback.
- **Subtitle Sync Engine:** Real-time millisecond calibration (`-5000ms` to `+5000ms`) with multi-track SRT, VTT, SSA/ASS support.
- **Picture-in-Picture (PiP):** Seamless multitasking with background audio playback toggle.
- **Audio & Subtitle Track Selection:** Native multi-lingual track selection.

### 🧠 AI Studio & Intelligence Engine
- **Deterministic Voice Parser:** Zero-latency natural language voice assistant for hands-free media control (*"play"*, *"pause"*, *"increase bass"*, *"rock preset"*, *"next track"*).
- **Offline AI Media Studio:** On-device summarization, key-point extraction, and smart contextual playlist grouping without sending data to the cloud.
- **Google Gemini Provider:** Optional cloud-assisted lecture notes and deep content analysis.
- **Resilient & Decoupled:** AI operations run purely asynchronously in background coroutines; media playback never stutters or crashes if AI is offline.

### 🛡️ Privacy & Performance First
- **Zero Ads & Zero Telemetry:** Completely stripped of ad SDKs, third-party analytics, and Firebase tracking.
- **100% Free & Unlocked:** No paywalls, no subscriptions.
- **Optimized for Modern Android:** Target SDK 37, Min SDK 26 (Android 8.0+), leveraging Android 12+ dynamic theming and high-refresh screens.

---

## 🏛️ Architecture & Tech Stack

```mermaid
graph TD
    A[MindSparQ Media AI] --> B[UI Layer: Jetpack Compose]
    A --> C[Playback Engine: AndroidX Media3 / ExoPlayer]
    A --> D[Sound Studio: Android AudioFX + DynamicsProcessing]
    A --> E[AI Intelligence: Offline Parser + Gemini Provider]
    B --> F[Unified 5-Tab Navigation]
    F --> F1[Music Library]
    F --> F2[Cinema Videos]
    F --> F3[Sound Studio]
    F --> F4[AI Studio]
    F --> F5[Settings]
```

- **Language:** Kotlin 2.4.21
- **UI Toolkit:** Jetpack Compose 1.7.8 + Material 2/3 Bridge
- **Media Engine:** AndroidX Media3 (ExoPlayer)
- **Dependency Injection:** Koin
- **Storage & Settings:** DataStore + Preferences DataStore
- **Image Pipeline:** Coil
- **Build System:** Gradle 9.8.2 + AGP 9.5.0

---

## 👨‍💻 Developer & Author Information

- **Lead Developer & Architect:** **Samay Budhathoki Chhetri**
- **Brand / Organization:** **MindSparQ**
- **Email:** [roadofriot@gmail.com](mailto:roadofriot@gmail.com)
- **GitHub:** [@roadofriot](https://github.com/roadofriot)
- **Repository:** [https://github.com/roadofriot/MindSparQ-Media-AI](https://github.com/roadofriot/MindSparQ-Media-AI)

---

## 🚀 Building & Running

### Prerequisites
- JDK 17 or higher
- Android SDK (API 26 to 37)
- ADB configured with an active device or emulator

### Build Steps
```bash
# Clone the repository
git clone https://github.com/roadofriot/MindSparQ-Media-AI.git
cd MindSparQ-Media-AI

# Assemble debug APK
./gradlew assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📄 License
This project is licensed under the Apache License 2.0. See the [LICENSE](LICENSE) file for details.
