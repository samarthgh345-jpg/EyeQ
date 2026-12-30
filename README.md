# EYEQ — A Fun and Interactive Eye Testing Application

EYEQ is an offline-first native Android application built with **Kotlin** and **Jetpack Compose**, recreating the visual identity and all 10 interactive modules specified in the EyeQ project report (`EyeQ.pdf`).

> **Medical Disclaimer:** EyeQ provides informal educational self-screening activities and cognitive/vision games only. It does **not** diagnose eye diseases, provide clinically calibrated Snellen prescriptions, or replace a professional eye examination.

---

## Features & Modules

### Primary Vision Tests (Home Screen — Mint-to-Cyan Gradient Buttons)
1. **Visual Acuity Test** — 20 progressive chalkboard screens, Left/Right eye selection, 4 answer options, early `STOP`, score `/20`.
2. **Vision Directional Test** — 20 progressive compass screens with arrows, words, and Landolt C optotypes, 5s countdown, swipe & accessible TalkBack directional buttons.
3. **Colour Blindness Test** — 12 original algorithmically generated dot-pattern plates (non-Ishihara), custom 3×4 numeric keypad (`SUBMIT`/`CLEAR`).
4. **Odd Colour Out** — `LET'S PLAY!` hub, `2×2 → 7×7` tile grid, *Find The Odd One* & *Speed Challenge* modes, `RECOLOR` helper, and 6 persistent milestones.
5. **Eye Awareness Quiz** — 10 educational multiple-choice questions with instant explanations, `SKIP` control, and fun fact callout.

### Fun IQ Games (Submenu — Purple Pill Buttons)
6. **Tap Game** — 30-second countdown, random orange target, monotonic `SystemClock.elapsedRealtimeNanos()` reaction timing, double-tap guard, miss & accuracy tracking.
7. **Number Hunt Game** — Shuffled 4×5 grid (`1–20`) tapped in ascending order; wrong tap ends the run.
8. **Number Sequence Game** — 3×3 yellow-highlighted sequence memory game with progressive length.
9. **Memory Match Game** — `Easy` / `Medium` / `Hard` difficulties, `Unlimited` / `Moves-limited` modes, animated color + symbol flips.
10. **Mind Mirror Game** — Brief preview memory phase + side-by-side geometric line-art comparison (`SAME` / `DIFFERENT`) across 10 rounds and 3 difficulties.

### Data Management & Accessibility
- **Local Room Database:** Stores user profiles, completed test/game sessions (never incomplete runs), and unlocked milestones.
- **DataStore Preferences:** Persistent Sound, Vibration, Global Text Scale (`0.85×–1.35×`), and Theme Mode (`Classic EyeQ` / `High Contrast`).
- **Profile CRUD:** Guest mode or local profile creation, editing, and deletion.
- **History & Export:** Module filter chips, session detail modal, delete single entry, and RFC-4180 **CSV export** via Android `FileProvider` share sheet.
- **Clear All User Data:** Confirmed wipe of Room tables and DataStore preferences.

---

## Tech Stack & Architecture

- **Language:** Kotlin `1.9.23`
- **UI:** Jetpack Compose (BOM `2024.04.01`), Material 3
- **Architecture:** MVVM + `StateFlow` + Pure Kotlin module engines
- **Navigation:** Navigation Compose `2.7.7`
- **Dependency Injection:** Hilt `2.51.1` (KSP)
- **Persistence:** Room `2.6.1`, Preferences DataStore `1.1.1`
- **Build:** Gradle `8.7` (Kotlin DSL), AGP `8.4.0`, `compileSdk 34`, `minSdk 24`, `targetSdk 34`, Java 17

---

## Project Setup & Build Commands

### Debug Build & Unit Tests
```powershell
gradle testDebugUnitTest assembleDebug --no-daemon
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK & Android App Bundle (AAB)
```powershell
gradle assembleRelease bundleRelease --no-daemon
```
Outputs:
- Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk` (or `app-release.apk` when signed)
- Release AAB: `app/build/outputs/bundle/release/app-release.aab`

### Configuring Release Signing (Play Store Distribution)
1. Generate a release keystore (store it safely **outside** the repository):
   ```powershell
   keytool -genkey -v -keystore eyeq-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias eyeq-release
   ```
2. Copy `keystore.properties.example` to `keystore.properties` (already in `.gitignore`) and fill in your `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.
3. Re-run `gradle assembleRelease bundleRelease --no-daemon` to generate signed artifacts.

**Never commit `.jks`, `.keystore`, or `keystore.properties` to Git.**

---

## Testing & Documentation
- QA & Test Results: see [TESTING.md](TESTING.md)
- Development History: see [DEVELOPMENT_PROGRESS.md](DEVELOPMENT_PROGRESS.md)
- Play Store Listing & Data Safety: see [PLAY_STORE_LISTING.md](PLAY_STORE_LISTING.md)

## Demo Video

[Watch the EyeQ Application Demo](https://drive.google.com/file/d/1r1AnATwB9dbL_ExX0WpaKX2R0yS3Y9qf/view?usp=sharing)

## Privacy & Security
- Only `android.permission.VIBRATE` is requested.
- `android:allowBackup="false"` prevents silent cloud backup of personal results.
- 100% offline — no analytics, ads, trackers, or network permissions.
