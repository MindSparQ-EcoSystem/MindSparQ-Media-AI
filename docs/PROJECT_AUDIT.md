# MindSparQ Media AI — Project Audit (Phase 0)
**Audit Date:** November 09, 2026  
**Auditor:** MindSparQ Engineering Architecture Team  
**Repository Baseline:** Audiofy (v3.11.13, build code 1064, master branch)  
**Target Transformation:** MindSparQ Media AI  
**Tagline:** Experience Sound. See Beyond. Powered by AI.

---

## 1. Executive Summary

This audit assesses the state of the cloned Audiofy codebase as the foundation for the transformed **MindSparQ Media AI** product. The existing codebase is built around Kotlin, Jetpack Compose, AndroidX Media3, Room, and Koin. It provides a baseline local audio player with experimental video capabilities and homescreen widgets.

However, the repository contains significant technical debt, deprecated API usages, legacy remnants (`com.prime.media.old.*`), embedded third-party ad networks (IronSource, Unity Ads), Google Play Billing integrations, hardcoded configuration secrets, and an incomplete video playback and sound studio architecture.

The project is structurally viable for transformation. We will preserve the high-performance Media3 core and MediaSession pipeline, eliminate all advertising and tracking cruft, refactor the audio effects away from legacy APIs toward modern `DynamicsProcessing` and capability-aware platform audio features, and build out the AI studio, smart media library, and advanced video experience.

---

## 2. Project & Module Inventory

The repository is configured as a multi-module Gradle project:

| Module | Namespace | Role / Purpose | Recommended Action |
| :--- | :--- | :--- | :--- |
| **`:app`** | `com.prime.media` (target: `com.mindsparq.media.ai`) | Main application entry point, Compose UI navigation, screens, viewmodels, initializers | **Keep & Refactor:** Rebrand to MindSparQ Media AI, modernize UI, integrate AI & Sound Studio. |
| **`:core`** | `com.zs.core` (target: `com.mindsparq.media.core`) | Playback service (`Playback.kt`), MediaItem handling, Room playlists db, media store resolver | **Keep & Enhance:** Core Media3 playback engine, upgrade audio effect session management, expand metadata extractor. |
| **`:core-ui`** | `com.zs.core_ui` | Common UI widgets, colors, typography, theme wrappers | **Keep & Refine:** Unify design system, eliminate legacy Material 2 / Material 3 conflicts, remove leaky dependencies. |
| **`:widget`** | `com.zs.widget` | Android Home Screen widgets using Glance and RemoteViews | **Keep & Modernize:** Simplify widget layouts, remove IAP locks for widget themes. |
| **`:ads`** | `com.zs.ads` | Ad network wrappers (IronSource, Unity Ads) | **Remove completely:** MindSparQ Media AI is a clean, ad-free, premium experience. Remove module and references. |
| **`:codex`** | `com.prime.codex` | Dynamic feature module for audio tags / codex | **Audit & Merge / Reorganize:** Clean up dynamic feature configuration or fold into core if essential. |

---

## 3. Codebase Inspection & Cruft Analysis

### 3.1 Legacy & Deprecated Remnants (`com.prime.media.old.*`)
The codebase contains an entire directory of old code (`app/src/main/java/com/prime/media/old/`):
- `old/console/` (Old audio player console view)
- `old/effects/` (`AudioFx.kt` using deprecated Equalizer instantiation)
- `old/editor/` (`TagEditorViewModel.kt`)
- `old/directory/` (Legacy directory view)
- `old/impl/` (Old ViewModels and system delegates)
- `old/core/` (Old playback remote controller)

**Resolution:** These files are dead code remnants from an earlier architecture. They duplicate current ViewModels and must be systematically removed during Phase 1 cleanup.

### 3.2 Monetization & Ad Network Remnants
- `:ads` module with Unity Ads 4.12.1 and IronSource Mediation 8.4.0.
- `AdNetworkInitializer` invoked via `androidx.startup.InitializationProvider`.
- `play-billing-ktx` 8.0.0 and `PaymasterImpl.kt` (`core/src/main/java/com/zs/core/paymaster`).
- In-App Purchase string constants in `app/build.gradle.kts` (`IAP_TAG_EDITOR_PRO`, `IAP_NO_ADS`, `IAP_WIDGETS_PLATFORM`, etc.).
- Promotional toasts and periodic Play Store rate-app prompts in `MainActivity.kt`.

**Resolution:** Strip all ad SDKs, billing handlers, and nagging promotional logic. All features, sound enhancements, and widget layouts will be unlocked natively without paywalls.

### 3.3 Analytics & Firebase Services
- `com.google.firebase.crashlytics` and `firebase-analytics-ktx` 22.5.0 in version catalog.
- `app/google-services.json` containing live project IDs (`audiofy-4ce6c`) and OAuth / API keys.
- `FirebaseInitializer` in `androidx.startup`.

**Resolution:** Remove hardcoded third-party Firebase files and analytics trackers to ensure privacy-conscious, local-first operation. If crash reporting is needed, provide an opt-in, non-telemetry consent-aware logging mechanism.

---

## 4. Playback & Sound Engine Current State

### 4.1 Media3 & ExoPlayer
- Current version: AndroidX Media3 `1.8.0`.
- Service implementation: `Playback.kt` extends `MediaLibraryService()`.
- Supports MediaSession, background playback, notification integration, and audio focus management.
- Video playback: Handled via Compose `PlayerView.kt` and `RouteConsole.kt`, but lacks fine-grained gesture controls (vertical brightness/volume sweeps), subtitle delay/sync, PiP integration, and advanced aspect-ratio zoom modes.

### 4.2 Equalizer & Audio Effects
- Current implementation in `Playback.kt` (lines 584-608):
  - Uses standard Android `android.media.audiofx.Equalizer(0, audioSessionId)`.
  - Attaches to the ExoPlayer audio session ID (good).
  - Lacks runtime capability checks for device-supported audio effect UUIDs.
  - No limiter or clipping protection (`DynamicsProcessing` or software peak limiter).
  - No Bass Boost, Treble Boost, Loudness Enhancement, or Dialogue Clarity filters.

---

## 5. Build Environment & Compatibility Verification

- **JDK:** OpenJDK 21.0.12.1 (LTS).
- **Gradle:** Upgraded to Gradle 9.8.2.
- **Android Gradle Plugin (AGP):** 9.5.0.
- **Kotlin:** 2.4.21.
- **Android SDK:** Installed at `/home/mindsparq/Android/Sdk` (platform `android-36`, build-tools `36.0.0`, `35.0.0`).
- **Target SDK:** 37, **Compile SDK:** 36, **Min SDK:** 21.

---

## 6. Phase 0 Audit Conclusion & Approval

The baseline architecture has a solid foundation in modern Android components (Compose, Media3, Flow). The primary work required is:
1. Complete removal of all advertising, billing, and dead legacy code.
2. Upgrade and stabilization of the Media3 playback engine to stable 2026 baselines.
3. Implementation of a capability-aware Professional Sound Studio (10-band EQ, limiter, dynamic range control).
4. Creation of an AI Engine with provider abstraction (Gemini, OpenRouter, local offline inference).
5. Delivery of the modern, glass-styled MindSparQ Media AI interface.

