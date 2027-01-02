---
name: build-and-deploy
description: >-
  Builds, tests, installs, and benchmarks Smooth Quran (QuranApp) for macOS Desktop
  (fast distributable) and connected Android devices (R8-optimized 120Hz profile APK).
  Use whenever building, installing, verifying on a device, or profiling frame times.
---

# Build & Deploy Smooth Quran

## Standard Build & macOS Desktop Update (Fast Iteration)

1. Close any running desktop instance:
   ```bash
   pkill -f "Smooth Quran|MainKt" 2>/dev/null || true
   ```
2. Run host unit tests and build the fast macOS distributable (add `:androidApp:assembleProfile` when deploying to Android, or `:androidApp:assembleDebug` if verifying debug compilation):
   ```bash
   ./gradlew :shared:testAndroidHostTest :desktopApp:createDistributable --console=plain
   ```
3. Install and launch the macOS desktop app:
   ```bash
   rm -rf "$HOME/Applications/Smooth Quran.app"
   ditto desktopApp/build/compose/binaries/main/app/"Smooth Quran.app" "$HOME/Applications/Smooth Quran.app"
   open "$HOME/Applications/Smooth Quran.app"
   ```

## Android Device Deploy (Always R8-Optimized `profile` APK)

Never deploy the unoptimized `debug` APK for device testing — Compose debug builds run 3-5x slower on Android ART. Always build and install `profile`:

1. Build the R8-optimized, debug-signed `profile` APK:
   ```bash
   ./gradlew :androidApp:assembleProfile --console=plain
   ```
2. Install over `com.pratamalabs.smoothquran.debug` (preserves user data/bookmarks/settings) and launch explicitly:
   ```bash
   APK=$(ls androidApp/build/outputs/apk/profile/QuranApp-*-profile.apk | head -1)
   adb install -r "$APK"
   adb shell am force-stop com.pratamalabs.smoothquran.debug
   adb shell monkey -p com.pratamalabs.smoothquran.debug -c android.intent.category.LAUNCHER 1
   ```
   *(If multiple devices are connected, pass `-s <serial>`.)*
3. **Always close emulators when done:** After finishing verification on an Android emulator, shut it down so it does not stay running in the background:
   ```bash
   adb -s emulator-5554 emu kill 2>/dev/null || true
   ```

## 120Hz Frame-Time Verification on Android

```bash
adb shell "dumpsys gfxinfo com.pratamalabs.smoothquran.debug reset > /dev/null"
adb shell "input swipe 1000 2400 1000 500 280; sleep 0.9; input swipe 1000 2400 1000 500 280; sleep 0.9; dumpsys gfxinfo com.pratamalabs.smoothquran.debug | head -38"
```

Target: `50th <= 6ms`, `90th <= 9ms`, `GPU 50th <= 3ms`, `Number Missed Vsync: 0`, jank `< 1%`.

## Commit & Push

```bash
GIT_TERMINAL_PROMPT=0 git push origin master
```
