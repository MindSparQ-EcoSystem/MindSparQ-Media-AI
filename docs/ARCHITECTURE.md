# MindSparQ Media AI — System Architecture (Phase 0)
**Document Version:** 1.0.0  
**Effective Date:** November 09, 2026  
**Architecture Style:** Clean Architecture + MVVM + Modular Jetpack Compose

---

## 1. High-Level Architectural Vision

MindSparQ Media AI is designed around four decoupled, isolated core engines:

```mermaid
graph TD
    UI["Jetpack Compose UI Layer (Screens & ViewModels)"]
    
    subgraph CoreEngines ["Four Isolated Engines"]
        PlaybackEngine["Media Playback Engine (Media3 / ExoPlayer / MediaSession)"]
        AudioEngine["Audio Processing Engine (Equalizer / Dynamics / Limiter / FFT)"]
        AIEngine["AI Intelligence Engine (Voice Assistant / Summarizer / Transcriber)"]
        DataEngine["Application Data Engine (Room DB / DataStore / MediaStore)"]
    end
    
    UI --> PlaybackEngine
    UI --> AudioEngine
    UI --> AIEngine
    UI --> DataEngine
    
    PlaybackEngine -.-> AudioEngine
    AIEngine -.-> PlaybackEngine
    AIEngine -.-> DataEngine
```

### The Four Engine Isolation Contract
1. **Media Playback Engine:** Encapsulates AndroidX Media3 `ExoPlayer`, `MediaLibraryService`, `MediaSession`, track selection, and audio focus. It must never depend on the AI Engine. If AI is unavailable or failing, playback remains 100% operational.
2. **Audio Processing Engine:** Connects to the active playback audio session ID. Manages capability-aware effects (`Equalizer`, `BassBoost`, `DynamicsProcessing`, `LoudnessEnhancer`) and provides soft clipping prevention. Never attaches to global session 0.
3. **AI Intelligence Engine:** Defines an abstract `AIProvider` interface. Supports remote providers (Gemini API, OpenRouter, OpenAI compatible) and on-device offline models (llama.cpp, sherpa-onnx). Operates completely asynchronously; network latency or token exhaustion never blocks the audio pipeline.
4. **Application Data Engine:** Built with Room 2.7.2 for structured persistence (tracks, playlists, bookmarks, AI transcripts, summaries) and Jetpack DataStore for user preferences.

---

## 2. Package and Module Structure

```
MindSparQ-Media-AI/
├── app/
│   ├── src/main/java/com/mindsparq/media/
│   │   ├── core/
│   │   │   ├── common/             # Common utilities, dispatchers, extensions
│   │   │   ├── designsystem/       # Modern Dark/Light theme, glassmorphism, shapes
│   │   │   ├── di/                 # Koin dependency injection modules
│   │   │   └── navigation/         # Compose destination routes
│   │   ├── media/
│   │   │   ├── playback/           # Media3 service connection, controller wrapper
│   │   │   ├── session/            # MediaSession callbacks & lock screen controls
│   │   │   └── video/              # Advanced cinema video surface & gestures
│   │   ├── audio/
│   │   │   ├── engine/             # AudioEffect wrapper, session manager
│   │   │   ├── equalizer/          # 10-band EQ controller & frequency bands
│   │   │   ├── dynamics/           # DynamicsProcessing & limiter
│   │   │   └── visualizer/         # Real-time FFT audio spectrum visualizer
│   │   ├── ai/
│   │   │   ├── provider/           # AIProvider interface & model configs
│   │   │   ├── assistant/          # Deterministic & LLM voice assistant
│   │   │   ├── transcription/      # Audio-to-text pipeline
│   │   │   ├── summarization/      # Video & lecture notes summarizer
│   │   │   └── local/              # On-device offline inference runner
│   │   ├── data/
│   │   │   ├── database/           # Room DB entities, DAOs, migrations
│   │   │   ├── datastore/          # DataStore preferences repository
│   │   │   └── repository/         # Media, Playlist, and AI history repos
│   │   └── feature/
│   │       ├── home/               # Hub: recents, shortcuts, quick controls
│   │       ├── music/              # Songs, albums, artists, folders, playlists
│   │       ├── video/              # Cinema player, gestures, subtitles, PiP
│   │       ├── soundstudio/        # 10-band EQ, bass boost, presets, limiter
│   │       ├── aistudio/           # Voice commands, transcripts, summaries
│   │       └── settings/           # Audio output info, AI config, privacy purge
├── core/                           # Reusable background playback service & database
├── core-ui/                        # Core UI components, typography, icons
├── widget/                         # Glance & RemoteViews homescreen widgets
└── docs/                           # Architecture, audit, and roadmap documentation
```

---

## 3. UI/UX Design System Guidelines

- **Color Palette & Glassmorphism:** Deep obsidian dark background (`#0A0E17`) with cyan/teal accent (`#00E5FF`) and violet secondary (`#7C4DFF`). Restrained frosted glass surfaces using `dev.chrisbanes.haze:haze`.
- **Responsive Layout:** Adaptive single-pane navigation for portrait phones, multi-column navigation rail for tablets and foldable displays.
- **Accessibility:** 100% of interactive controls possess descriptive `contentDescription` attributes and minimum 48dp touch targets.

