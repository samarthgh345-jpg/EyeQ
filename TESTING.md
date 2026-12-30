# EyeQ — Phase 8 Quality Assurance & Testing Report

**Date:** 2026-12-30  
**Project:** `C:\Users\samar\.gemini\antigravity\scratch\EyeQ`  
**Environment:** OpenJDK `17.0.20.1`, Gradle `8.7`, AGP `8.4.0`, Android SDK `34`, Emulator `Pixel_7(AVD) - 17` (`emulator-5554`)

---

## 1. Summary of Executed Tests

| Suite | Type | Executed | Passed | Failed | Skipped |
|---|---|---:|---:|---:|---:|
| `com.eyeq.app.AllModulesEngineTest` | JVM Unit | 10 | 10 | 0 | 0 |
| `com.eyeq.app.NavigationAndHomeTest` | JVM Unit | 6 | 6 | 0 | 0 |
| `com.eyeq.app.DataManagementTest` | JVM Unit | 5 | 5 | 0 | 0 |
| `com.eyeq.app.SettingsAndPolishTest` | JVM Unit | 2 | 2 | 0 | 0 |
| `com.eyeq.app.EdgeCasesAndQaTest` | JVM Unit | 12 | 12 | 0 | 0 |
| `com.eyeq.app.EyeQDatabaseTest` | Android Instrumented (Room SQLite) | 3 | 3 | 0 | 0 |
| `com.eyeq.app.EyeQUiTest` | Android Instrumented (Compose UI / Espresso) | 3 | 0 | 3 | 0 |
| **Total** | | **41** | **38** | **3** | **0** |

---

## 2. Live Emulator Runtime Check (`emulator-5554`)

- **Install:** `adb install -r app-debug.apk` → `Success`
- **Cold Launch:** `am start -W -n com.eyeq.app/.MainActivity` → `Status: ok`, `LaunchState: COLD`, `TotalTime: 3606 ms`, PID `15738`
- **Crash Log Check (`AndroidRuntime:E`, `FATAL:E`):** **0 crashes / 0 exceptions**

---

## 3. Issues Found & Fixed

### Fixed During Project Phases
1. **Compose BOM 2024.04.01 API mismatches (Phase 2):** Replaced `quadraticTo` → `quadraticBezierTo` in `EyeQBranding.kt` and `material3.ripple` → `material.ripple.rememberRipple` in `EyeQButtons.kt`.
2. **Constant casing typo (Phase 3):** Fixed `TOTAL_LEVELS` → `totalLevels` in `DirectionTestViewModel.kt`.
3. **Scaled-text button clipping (Phase 7):** Changed `EyeQGradientPillButton` from fixed `.height(...)` to `.heightIn(min = ...)` so large text (`1.35×`) does not clip.
4. **Directional button TalkBack accessibility (Phase 7):** Added explicit `contentDescription` labels (`Select direction UP/DOWN/LEFT/RIGHT`).
5. **Test dependency update (Phase 8):** Upgraded `androidx.test.ext:junit` (`1.1.5` → `1.2.1`) and `espresso-core` (`3.5.1` → `3.6.1`).

### Unresolved Environment / Framework Failure
- **`EyeQUiTest` (3/3 failed on `Pixel_7(AVD) - 17`):**
  - Error: `java.lang.NoSuchMethodException: android.hardware.input.InputManager.getInstance []` inside `androidx.test.espresso.Espresso.onIdle`.
  - Root cause: Android 17 preview removed the hidden `InputManager.getInstance()` API that Espresso `3.5.1`/`3.6.1` calls reflectively.
  - This is an **upstream Espresso vs. Android 17 preview** issue, not an app crash (verified by live launch and zero logcat errors). To pass `EyeQUiTest` automatically, run it on an API 34/35 emulator or upgrade to a future Espresso version supporting Android 17.

---

## 4. Medical, Privacy & Security Audit

- **Permissions in `AndroidManifest.xml`:** Only `android.permission.VIBRATE` (minimal, no network/location/camera/storage permissions).
- **Backup:** `android:allowBackup="false"` so local screening history is not silently synced.
- **Offline-first:** Zero network calls or cloud SDKs.
- **Disclaimers:** All screening modules (`Visual Acuity`, `Vision Directional`, `Colour Blindness`, `Odd Colour Out`, `Eye Awareness Quiz`, `Settings`, `History` detail modal) clearly state results are informal educational/self-screening records and NOT a medical diagnosis.
- **Copyright safety:** `Colour Blindness Test` uses original algorithmically generated dot plates rather than copyrighted Ishihara images.
- **Clear All Data:** Clears Room tables (`test_sessions`, `achievements`, `user_profiles`) and DataStore preferences after explicit user confirmation.
