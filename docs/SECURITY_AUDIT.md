# MindSparQ Media AI — Security & Privacy Audit (Phase 0)
**Audit Date:** November 09, 2026  
**Auditor:** MindSparQ Engineering Architecture Team  
**Scope:** Permissions, secrets, cloud integrations, network configuration, and AI privacy

---

## 1. Secrets & Credentials Inspection

### 1.1 Findings in Baseline
1. **`app/google-services.json`:**
   - Contains live Google Cloud / Firebase API keys (`AIzaSyBKeIYrSFPr7tbeSiAj07kHWOUG0w3fFRg`), Project ID (`audiofy-4ce6c`), and OAuth client IDs (`395273193376-25rhk3332e3gntapskvshc4lv3g0jm03.apps.googleusercontent.com`).
   - Risk: Exposing production Firebase credentials in open-source version control.
   - **Remediation:** Remove `google-services.json` and remove Firebase plugins from the build chain. MindSparQ Media AI operates independently of third-party telemetry.

2. **BuildConfig Secrets (`app/build.gradle.kts`):**
   - References `ADS_APP_ID` and `PLAY_CONSOLE_APP_RSA_KEY` via `System.getenv(...)`.
   - Injects In-App Purchase product keys into BuildConfig fields.
   - **Remediation:** Eliminate ad keys and billing keys from BuildConfig. For optional AI providers (e.g. Gemini, OpenRouter), user-supplied API keys must be securely stored in Android Keystore / encrypted preferences—never baked into source code or build artifacts.

---

## 2. Permissions Audit

| Permission | Current Status | MindSparQ Media AI Policy | Technical Rationale |
| :--- | :--- | :--- | :--- |
| `READ_MEDIA_AUDIO` | In manifest | **Keep** | Essential for indexing and playing local music files on Android 13+. |
| `READ_MEDIA_VIDEO` | In manifest | **Keep** | Essential for indexing and playing local video files on Android 13+. |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | In manifest | **Keep** | Required by Android 14+ for background playback services. |
| `WAKE_LOCK` | In manifest | **Keep** | Needed by Media3 ExoPlayer to maintain audio stream when screen is off. |
| `READ_MEDIA_VISUAL_USER_SELECTED` | In manifest | **Keep** | Handles partial media selection under Android 14 photo/video picker. |
| `ACCESS_MEDIA_LOCATION` | In manifest | **Keep (Video/Photo only)** | Optional: only query when extracting location metadata explicitly requested by user. |
| `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` | In manifest (`maxSdkVersion=32/29`) | **Keep for legacy** | Ensures backward compatibility for Android 9/10/11/12 devices. |
| `com.google.android.gms.permission.AD_ID` | In manifest | **REMOVE** | Advertising identifier is completely unnecessary for an ad-free media player. |
| `RECORD_AUDIO` | Missing in manifest | **Add (Conditional/Runtime only)** | Required for AI Voice Assistant and audio visualizer microphone input (runtime consent required). |

---

## 3. AI Privacy & Data Minimization Architecture

MindSparQ Media AI adheres to a strict "Offline-First & User-Consent" privacy contract:
1. **Zero Silent Cloud Uploads:** No media files, transcripts, or personal listening logs are ever uploaded to any cloud service without explicit, user-initiated action.
2. **Provider Transparency:** The UI will clearly denote whether an operation is performed **Local / Offline** (using on-device llama.cpp or sherpa-onnx) or **Remote AI** (using Gemini API or user-configured endpoint).
3. **Data Erasure:** Provide a one-click "Purge AI History & Transcripts" function in Settings that completely deletes Room database tables storing generated summaries, transcriptions, and embeddings.
4. **Network Security:** Enforce strict HTTPS and standard Android Network Security Config.

