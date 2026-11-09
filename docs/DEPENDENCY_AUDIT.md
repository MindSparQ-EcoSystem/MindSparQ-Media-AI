# MindSparQ Media AI — Dependency Audit (Phase 0)
**Audit Date:** November 09, 2026  
**Auditor:** MindSparQ Engineering Architecture Team  
**Scope:** `gradle/libs.versions.toml`, root `build.gradle.kts`, and module dependencies

---

## 1. Version Catalog Audit Table

The table below itemizes every dependency declared in `gradle/libs.versions.toml`, its current version in the Audiofy baseline, its evaluated status, and the technical decision for **MindSparQ Media AI**:

| Group / Name | Current Version | Target Stable Baseline (2026-11-09) | Status / Evaluation | Decision |
| :--- | :--- | :--- | :--- | :--- |
| **Android Gradle Plugin (AGP)** | `9.5.0` | `9.5.0` | Active, stable | **Keep** |
| **Kotlin** | `2.4.21` | `2.4.21` | Active, stable compiler | **Keep** |
| **Compose UI & Foundation** | `1.8.3` | `1.8.3` | Stable Compose foundation | **Keep** |
| **AndroidX Media3** | `1.8.0` | `1.11.1` (or verified stable) | Media3 playback engine | **Keep & Upgrade** to latest verified stable Media3 |
| **Room Runtime / KTX / Compiler** | `2.7.2` | `2.7.2` | Core structured database | **Keep** |
| **Koin (koin-androidx-compose)** | `4.1.0` | `4.1.0` | Dependency injection | **Keep** (Single DI framework rule) |
| **Coil Compose** | `2.7.0` | `2.7.0` | Image loading for album artwork | **Keep** |
| **Glance AppWidget** | `1.1.1` | `1.1.1` | Modern Compose home screen widgets | **Keep** |
| **Navigation Compose** | `2.9.5` | `2.9.5` | Type-safe Compose navigation | **Keep** |
| **Coroutines Android** | `1.10.1` | `1.10.1` | Asynchronous Flow & concurrency | **Keep** |
| **Wavy Slider** | `2.1.0` | `2.1.0` | Custom scrub slider | **Audit & Isolate** (prevent M3 leakage into M2 theme) |
| **Haze (chrisbanes)** | `1.6.10` | `1.6.10` | Frosted glass / blur effects | **Keep** for premium aesthetic |
| **Lottie Compose** | `6.7.1` | `6.7.1` | Vector animations | **Keep** |
| **mp3agic** | `0.9.1` | `0.9.1` | ID3 metadata editing | **Keep** |
| **nextlib-media3ext** | `1.8.0-0.9.0`| Compatible with Media3 | Extra decoders/renderers | **Audit** for Media3 version alignment |
| **Unity Ads** (`unity-ads`) | `4.12.1` | — | Commercial ad SDK | **REMOVE** |
| **IronSource Mediation** | `8.4.0` | — | Commercial ad SDK | **REMOVE** |
| **IronSource Ad Quality** | `7.20.1` | — | Ad telemetry & tracking | **REMOVE** |
| **Unity Adapter** | `4.3.40` | — | Mediation adapter | **REMOVE** |
| **Play Billing KTX** | `8.0.0` | — | Google Play In-App Billing | **REMOVE** |
| **Play Review / App Update** | `2.0.1` / `2.1.0`| — | Promotional / update prompts | **REMOVE / Optionalize** |
| **Firebase Analytics KTX** | `22.5.0` | — | Cloud telemetry & tracking | **REMOVE** |
| **Firebase Crashlytics KTX**| `19.4.4` | — | Cloud crash reporting | **REMOVE / Replace** with local consent logging |

---

## 2. Dependency Hygiene Rules

1. **Strict Version Catalog Control:** All libraries, plugins, and bundle declarations must reside exclusively in `gradle/libs.versions.toml`. No inline dependencies in build scripts.
2. **Zero Alpha / Beta / Snapshot in Production:** Only stable, verified releases may be referenced for core runtime modules.
3. **Single DI Framework:** The project uses Koin 4.1.0 cleanly across view models and services. Do not introduce Hilt alongside Koin; keep Koin unified.
4. **No Third-Party Telemetry:** MindSparQ Media AI respects user privacy. Network traffic must be limited strictly to user-initiated tasks (such as AI queries to chosen endpoints or metadata searches).

