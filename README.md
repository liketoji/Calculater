# ClearCalc

A clean, comfortable, offline standard calculator for Android built with Kotlin and Jetpack Compose.

## Features

- **Exact decimal math** (`BigDecimal`) — no floating-point surprises like `0.1 + 0.2 = 0.30000000000000004`
- **Live result preview** as you type, plus operator precedence, parentheses `( )`, sign toggle `±`, and smart `%`
- **Comfortable for everyone** — Light, Dark, System, and **High Contrast** themes, optional Material You dynamic colors, large-key comfort mode, and haptic feedback
- **Global number formats** — `1,234.56`, `1 234.56`, `1.234,56`, or plain `1234.56`, plus configurable decimal precision (`Auto`, `2`, `4`, `8`)
- **Saved local history** — grouped by *Today* and *Earlier*; tap to reuse a result, long-press to edit the original expression
- **Optional memory bar** (`MC`, `MR`, `M+`, `M−`), undo, one-tap copy, and keep-screen-awake mode
- **Adaptive layout** — tailored for phones, foldables, tablets, and landscape mode
- **Private & lightweight** — works 100% offline with zero ads, zero accounts, and zero permissions

## Installing from GitHub Releases

1. Open the **Releases** tab of this repository.
2. Download the latest `.apk` file under **Assets**.
3. Open the downloaded file on your Android device and allow installation if prompted.

## Building from Source

```bash
./gradlew assembleDebug
```

Run unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

## Tech Stack

- Kotlin + Jetpack Compose + Material Design 3
- `BigDecimal` recursive-descent expression parser
- Local `SharedPreferences` persistence for settings, history, and memory
- Bundled Google Fonts (`Space Grotesk` & `Plus Jakarta Sans`)
