# MindSparQ Media AI — Implementation Roadmap & Execution Plan
**Roadmap Version:** 1.0.0  
**Effective Date:** November 09, 2026  
**Engineering Cadence:** Phased, gated development with automated build and test verification

---

## 1. Multi-Phase Execution Strategy

```mermaid
flowchart TD
    P0["Phase 0: Audit & Baseline Check"] --> P1["Phase 1: Cleanup & Branding"]
    P1 --> P2["Phase 2: Architecture & Modular Setup"]
    P2 --> P3["Phase 3: Media3 Playback Stabilization"]
    P3 --> P4["Phase 4: Music Player & Library Engine"]
    P4 --> P5["Phase 5: Professional Sound Studio"]
    P5 --> P6["Phase 6: Advanced Cinema Video Player"]
    P6 --> P7["Phase 7: AI Provider Infrastructure"]
    P7 --> P8["Phase 8: AI Studio & Voice Assistant"]
    P8 --> P9["Phase 9: Offline AI & Local Models"]
    P9 --> P10["Phase 10: Security, Privacy & Performance"]
    P10 --> P11["Phase 11: Release Verification & QA"]
```

---

## 2. Phase-by-Phase Checkpoints

### Phase 0: Baseline & Audits (CURRENT)
- [x] Full codebase structure, dependency, and security audit.
- [x] Initial build baseline verification (`./gradlew :app:assembleDebug`).
- [x] Generate audit documentation (`PROJECT_AUDIT.md`, `DEPENDENCY_AUDIT.md`, `DEPRECATION_AUDIT.md`, `SECURITY_AUDIT.md`, `FEATURE_GAP_ANALYSIS.md`, `ARCHITECTURE.md`, `IMPLEMENTATION_ROADMAP.md`).
- *Checkpoint:* Original project successfully builds and audit documents established.

### Phase 1: Cleanup & Rebranding
- [ ] Remove `:ads` module and delete Unity Ads & IronSource dependencies.
- [ ] Remove `google-services.json` and Firebase telemetry plugins.
- [ ] Remove dead code (`app/src/main/java/com/prime/media/old/*`).
- [ ] Remove Play Billing integration (`core/src/main/java/com/zs/core/paymaster/*`).
- [ ] Update app branding: Name -> "MindSparQ Media AI", App ID -> `com.mindsparq.media.ai`.
- [ ] Clean up `MainActivity.kt` promotional popups and rating dialogs.
- *Checkpoint:* Clean compile without ad or billing libraries.

### Phase 2: Modern Android Architecture
- [ ] Modularize navigation routes in Compose (`Home`, `Music`, `Video`, `SoundStudio`, `AIStudio`, `Settings`).
- [ ] Configure Koin 4.1.0 dependency injection modules cleanly.
- [ ] Setup modern Room database schema with migration plan.
- *Checkpoint:* Modular navigation and Koin DI graph compile and execute cleanly.

### Phase 3 & 4: Media3 Playback & Music Library Engine
- [ ] Ensure Media3 `ExoPlayer` handles audio focus, becoming noisy, and lockscreen MediaSession seamlessly.
- [ ] Connect MediaStore indexer with incremental background scanning and SAF folder browsing.
- [ ] Implement gapless playback, crossfade, queue management, and playlist persistence.
- *Checkpoint:* Stable audio playback and fast library indexing verified.

### Phase 5: Professional Sound Studio
- [ ] Build 10-band Equalizer (31 Hz – 16 kHz) with device capability fallback.
- [ ] Implement 13+ Studio sound presets (Flat, Bass Boost, Deep Bass, Vocal, Podcast, Cinema, Rock, etc.).
- [ ] Add capability-aware `DynamicsProcessing` for multi-band compression and limiter.
- [ ] Integrate clipping protection and dynamic peak limiter.
- [ ] Create real-time Compose Canvas FFT audio spectrum visualizer.
- *Checkpoint:* Sound studio controls audio session directly without digital distortion or crashes.

### Phase 6: Advanced Cinema Video Player
- [ ] Implement gesture controls: vertical swipe for brightness (left) and volume (right), horizontal scrub.
- [ ] Integrate multi-track subtitle selector with delay adjustment (±5000ms) and SRT/ASS/VTT styling.
- [ ] Add audio track selection and audio-video sync delay offset.
- [ ] Add Picture-in-Picture (PiP) support with playback action buttons.
- [ ] Add Aspect Ratio selector (Fit, Fill, Zoom, 16:9, 4:3) and video screenshot capture.
- *Checkpoint:* Smooth video playback with gestures, subtitles, and PiP operational.

### Phase 7 & 8: AI Foundation & AI Studio
- [ ] Create provider-independent `AIProvider` interface (`generateText`, `transcribe`, `summarize`, `translate`).
- [ ] Implement Gemini API provider with user API key configuration in encrypted DataStore.
- [ ] Implement AI Voice Assistant with natural voice command dispatching to playback controller.
- [ ] Add speech-to-text audio transcription and timecoded lecture summarizer.
- [ ] Add subtitle translation (Nepali, English, and major languages).
- *Checkpoint:* AI features execute asynchronously; AI failures or offline state never disrupt media playback.

### Phase 9: Offline AI & Local Processing
- [ ] Design downloadable model manager for optional local speech models (e.g. sherpa-onnx / whisper) and language models.
- [ ] Implement CPU/RAM usage monitoring to protect low-end devices.
- *Checkpoint:* Local offline inference executes when models are installed, with graceful remote/offline toggling.

### Phase 10 & 11: Security, Performance & Release QA
- [ ] Perform security and privacy validation (zero telemetry, encrypted keys, privacy purge).
- [ ] Execute automated unit, audio DSP, and video player tests.
- [ ] Build signed release APK and Android App Bundle with ProGuard optimization.
- *Checkpoint:* Production-ready APK generated with 100% verified test suite.

