# ShuiJiao (睡覺) — Traditional Chinese Dictionary & Learning App

An offline-first Android app built with **Kotlin + Jetpack Compose (Material 3)** in a **Cambridge Dictionary–inspired** UI to help users learn, search, and practice **Traditional Chinese (繁體中文)** with **English** and **Vietnamese** translation.

## Download APK for Android Phone

1. Open [releases/ShuiJiao-1.0-release.apk](releases/ShuiJiao-1.0-release.apk) on your Android phone.
2. Tap **Download raw file** (or the download icon).
3. Open the downloaded `.apk` and allow **Install unknown apps** if prompted.
4. On first launch, tap the yellow **Offline Packs** cloud icon in the top bar and tap **Download All** on Wi-Fi to cache all offline handwriting and sentence-translation packs.

## Features

- **Dictionary (`字典`)**:
  - 3-way translation & lookup: **Traditional Chinese (`zh-TW`) ↔ English (`en`) ↔ Vietnamese (`vi`)**.
  - **Pinyin**, **Zhuyin (`注音符號`)**, **Hán-Việt (Sino-Vietnamese)** readings, **TOCFL** bands, parts of speech, bilingual cross-references, and examples.
  - **Offline-first 3-tier engine**: Bundled SQLite dictionary (106+ TOCFL entries with instant search-as-you-type autocomplete) → Online enrichment → **ML Kit On-Device Offline Translate** + Taiwan Traditional Chinese converter.
  - **Multi-modal input**: On-device **ML Kit Traditional Chinese Handwriting (`zh-Hant-TW`)** on a Mizige (`米字格`) grid with live character recommendations, **Offline Camera OCR** (ML Kit Chinese Text Recognition), and **Voice Search**.
  - Persistent **Search History** and **Saved Bookmarks**.
- **Write (`筆順`)**:
  - Character breakdown (radical, stroke count, component decomposition, Hán-Việt, Pinyin, 注音).
  - **Animated stroke-by-stroke playback** and **interactive stroke-order tracing practice**.
- **Study (`學習`)**:
  - **TOCFL A1 / A2 / B1** vocabulary decks.
  - SQLite-backed **Spaced-Repetition Flashcards (SRS)** and **Multiple-Choice Quizzes** with streak tracking.

## Build from Source

```bash
./gradlew assembleDebug testDebugUnitTest
```
