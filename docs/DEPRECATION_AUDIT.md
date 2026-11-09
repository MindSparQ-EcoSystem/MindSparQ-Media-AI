# MindSparQ Media AI — Deprecation & API Compliance Audit (Phase 0)
**Audit Date:** November 09, 2026  
**Auditor:** MindSparQ Engineering Architecture Team  
**Scope:** Android platform APIs, AndroidX Media3 deprecated symbols, legacy SDKs

---

## 1. Non-Negotiable Deprecation Rules

According to the MindSparQ Media AI Engineering Specification (dated 2026-11-09):
1. **No Deprecated Platform Audio APIs:**
   - **`android.media.audiofx.Virtualizer`:** Deprecated starting with Android API 35. Do not use Virtualizer as the basis for modern spatial audio. Instead, use the Android platform `Spatializer` capability and `AudioAttributes.Builder.setSpatializationBehavior(...)`.
   - **Audio Session 0:** Do not attach effects (Equalizer, BassBoost, etc.) to the global audio session `0`. Always query the player's real active audio session ID from `ExoPlayer.getAudioSessionId()`.
   - **`DynamicsProcessing`:** For advanced audio control (per-channel EQ, multi-band compression, limiter), check runtime capability using `AudioEffect.queryEffects()` before instantiation. Gracefully fall back if unsupported.
2. **Media3 Deprecated Symbols:**
   - Replace any references to deprecated ExoPlayer packages. For instance, replace legacy `androidx.media3.exoplayer.MetadataRetriever` with `androidx.media3.inspector.MetadataRetriever`.
   - Use current Media3 Session command extensions and listener callbacks.
3. **Android Storage & Scoped Storage:**
   - Deprecate `requestLegacyExternalStorage="true"`.
   - Use Android 13+ granular media permissions (`READ_MEDIA_AUDIO`, `READ_MEDIA_VIDEO`) with proper fallback for legacy devices (maxSdkVersion 32 for `READ_EXTERNAL_STORAGE`).
   - Use Storage Access Framework (SAF) tree URIs for user-selected external folders.

---

## 2. Deprecations Found in Baseline Codebase

| File / Component | Deprecated Item / Pattern | Modern Replacement in MindSparQ Media AI |
| :--- | :--- | :--- |
| `ads/src/main/java/com/zs/ads/AdManagerImpl.kt` | Deprecated IronSource `loadBanner` methods | **Module Removed Completely** |
| `core/src/main/java/com/zs/core/playback/Playback.kt:597` | `Equalizer(0, audioSessionId)` with static priority 0 and no capability validation | Implement `AudioEngine` with `AudioEffect.queryEffects()`, dynamic priority, and error recovery. |
| `app/src/main/java/com/prime/media/old/effects/AudioFx.kt` | Legacy `AudioFx` interface using raw `Equalizer` calls without limiter protection | Redesign into `SoundStudioEngine` with 10-band EQ, clipping protection, and `DynamicsProcessing`. |
| `app/src/main/AndroidManifest.xml:34` | `android:requestLegacyExternalStorage="true"` | Remove legacy attribute; conform strictly to modern Scoped Storage and MediaStore. |
| `app/src/main/AndroidManifest.xml:28` | `<uses-permission android:name="com.google.android.gms.permission.AD_ID" />` | Remove AD_ID permission entirely. |
| `app/src/main/java/com/prime/media/MainActivity.kt` | Hardcoded promotional logic and Play Store review dialogs | Remove promotional triggers and in-app purchase reminders. |

---

## 3. Compliance Verification Strategy

- Run `./gradlew compileDebugKotlin` with `-Werror` or individual compiler warnings inspection to verify that zero deprecated API warnings remain in the active codebase.
- Verify on Android API 35/36 emulators and physical devices that spatialization and audio sessions attach without platform deprecation warnings in logcat.

