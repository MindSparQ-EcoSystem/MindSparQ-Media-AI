# MindSparQ Media AI — Feature Gap Analysis (Phase 0)
**Audit Date:** November 09, 2026  
**Auditor:** MindSparQ Engineering Architecture Team  
**Comparison:** Audiofy Baseline vs. MindSparQ Media AI Specification

---

## 1. Feature Comparison Matrix

| Domain | Feature | Audiofy Baseline | MindSparQ Media AI (Target) | Gap / Required Work |
| :--- | :--- | :---: | :---: | :--- |
| **Audio Playback** | Basic playback (MP3, FLAC, AAC, WAV) | Yes | Yes | Retain Media3 ExoPlayer audio pipeline. |
| | Gapless playback & crossfade | Partial | Full | Implement seamless crossfade and gapless transitions. |
| | ReplayGain & loudness normalizer | No | Yes | Extract ReplayGain tags and apply dynamic volume normalization. |
| | Lyrics display & sync | Static | Synced + AI | Support LRC synchronized lyrics and offline fetching. |
| | Tag & metadata editor | Basic (mp3agic) | Advanced + AI auto-tag | Preserve mp3agic; add AI metadata auto-fill capability. |
| | Sleep timer & bookmarks | Basic | Full | Retain sleep timer; add persistent timestamp bookmarks. |
| **Sound Studio** | 10-band Equalizer | 5-band raw | Professional 10-band | Configure standard 10 bands (31Hz–16kHz) with device capability fallback. |
| | Sound Presets | 5 system presets | 13+ Studio presets | Add Bass Boost, Deep Bass, Vocal, Podcast, Classical, Cinema, etc. |
| | Bass Boost & Treble Enhancer | No | Yes | Implement capability-aware BassBoost and high-shelf DSP filters. |
| | DynamicsProcessing (EQ + Limiter) | No | Yes | Add DynamicsProcessing multi-band compression on supported devices. |
| | Peak Limiter / Anti-Clipping | No | Yes | Hard software/DSP peak limiter to protect hearing and prevent distortion. |
| | Real-time Spectrum Visualizer | No | Yes | Fast Fourier Transform (FFT) visualizer rendered via Compose Canvas. |
| | Spatial Audio Platform Integration | No | Yes | Connect to Android 13+ Spatializer API without deprecated Virtualizer. |
| **Video Player** | Basic video playback surface | Basic | Advanced Cinema | Replace basic video view with custom gesture-enabled player. |
| | Gesture controls (swipe volume/brightness) | No | Full | Vertical edge gestures for volume (right) and brightness (left). |
| | Horizontal seek gestures | No | Full | Precision scrub gesture with timestamp preview. |
| | Picture-in-Picture (PiP) | No | Yes | Native Android PiP mode with playback action controls. |
| | Subtitle rendering (SRT, ASS, VTT) | Basic | Full + Delay sync | Multi-track subtitle selector, styling, and ±5000ms delay adjustment. |
| | Audio track selector & audio delay | No | Yes | Multi-language audio track switching with audio-video sync delay. |
| | Aspect ratio & zoom modes | Fit only | Fit, Fill, Zoom, 16:9, 4:3 | Dynamic scale/crop modes via Compose layout modifiers. |
| | Video screenshot capture | No | Yes | Capture high-res frame from video stream to media storage. |
| **AI Studio** | Voice Assistant | No | Yes | Offline + Remote voice command parser for playback and controls. |
| | Speech-to-Text Transcription | No | Yes | Generate timecoded transcripts from lectures, podcasts, or videos. |
| | Subtitle Generation & Translation | No | Yes | Transcribe audio into subtitles and translate into Nepali/English. |
| | Lecture Summarization & Quiz | No | Yes | Extract key takeaways, timestamped notes, and study quizzes. |
| | Semantic Media Search | No | Yes | Vector embeddings search over transcripts and song metadata. |
| **Monetization & Ads**| Ad Networks & Tracking | Present | Completely Removed | Remove IronSource, Unity Ads, ad telemetry, and ad permissions. |
| | Billing & Paywalls | Present | Completely Removed | Remove Google Play Billing and paywall restrictions. |

---

## 2. Priority Phasing Alignment

To ensure rock-solid stability, implementation proceeds in sequential tiers:
- **Tier 1 (Release 1.0):** Clean architecture, ad removal, stable audio/video playback, 10-band EQ, bass boost, limiter, subtitle manager, gestures, and dark/light UI.
- **Tier 2 (Release 1.1):** AI Voice Assistant, speech transcription, video summarization, and subtitle translation.
- **Tier 3 (Release 1.2):** Offline local AI (llama.cpp / sherpa-onnx), semantic search, and advanced DSP profiles.

