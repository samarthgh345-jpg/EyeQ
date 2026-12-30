# EYEQ — Google Play Store Listing & Deployment Guide

## 1. Store Listing Metadata

- **App Name:** EYEQ — Eye Testing & IQ Games
- **Package / Application ID:** `com.eyeq.app`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Category:** Education / Health & Fitness (informational & self-screening)
- **Short Description (≤80 chars):**
  `Fun offline eye screening activities, colour tests, and visual IQ games.`

- **Full Description:**
  EYEQ brings together 10 fun, interactive vision-awareness activities and brain games in a clean, offline-first Android app.

  **Primary Vision Activities:**
  • Visual Acuity Test — Progressive chalkboard number-reading challenge (informal screening)
  • Vision Directional Test — Compass arrow and Landolt C directional challenge with swipe and accessible button controls
  • Colour Blindness Test — Original algorithmically generated dot-pattern plates (non-Ishihara)
  • Odd Colour Out — Dynamic 2×2 to 7×7 shade-discrimination grid with Speed Challenge and milestones
  • Eye Awareness Quiz — 10 educational questions with instant explanations

  **Fun IQ Games:**
  • Tap Game — 30-second reaction-time challenge
  • Number Hunt — Ascending 1–20 speed grid
  • Number Sequence — Yellow-highlight memory sequence challenge
  • Memory Match — Card-pair matching with difficulty & move-limit modes
  • Mind Mirror — Visual memory & pattern comparison game

  **Privacy First:**
  • Works 100% offline — no account, no cloud upload, no ads
  • Local history, profile editing, CSV export, and one-tap Clear All Data

  **Important Disclaimer:** EYEQ is for educational and informal self-screening purposes only. It is not a medical device, does not provide clinical prescriptions or diagnoses, and does not replace regular examinations by a qualified eye care professional.

---

## 2. Google Play Data Safety Declaration

| Question | Answer |
|---|---|
| Does the app collect or share user data off-device? | **No** |
| Is data encrypted in transit? | N/A (no network transmission) |
| Do you provide a way for users to request data deletion? | **Yes** (in-app Settings → Clear All User Data & Delete Profile) |
| Permissions declared | `android.permission.VIBRATE` only |
| Cloud backup enabled? | **No** (`android:allowBackup="false"`) |

---

## 3. Privacy Policy Summary (Host on Public URL for Play Console)

> **EYEQ Privacy Policy**  
> EYEQ operates completely offline. Any profile details, test/game scores, or preferences you enter are stored exclusively on your device using Android Room and DataStore. EYEQ does not transmit personal or screening data to any server, third party, or analytics provider. You may export your history as a CSV file via the Android share sheet or permanently erase all stored data at any time from **Settings → Clear All User Data**. EYEQ is intended for educational and informal self-screening purposes only and is not a medical diagnostic tool.

---

## 4. Play Console Submission Checklist

- [ ] Generate a private release keystore and populate `keystore.properties` (never commit secrets).
- [ ] Run `gradle testDebugUnitTest assembleRelease bundleRelease --no-daemon`.
- [ ] Verify signed `app-release.aab` and `app-release.apk`.
- [ ] Capture screenshots from a real device/emulator: Home, Fun IQ Games, Visual Acuity, Vision Directional, Colour Blindness, Odd Colour Out, Eye Quiz, Tap Game, Memory Match, History.
- [ ] Prepare 512×512 PNG store icon and 1024×500 feature graphic.
- [ ] Host the Privacy Policy at a public HTTPS URL and paste it into Play Console.
- [ ] Complete Content Rating, Target Audience, Medical Disclaimer, and Data Safety forms.
- [ ] Upload `app-release.aab` to an **Internal Testing** track first and verify on a real Android device before rolling out to Production.
