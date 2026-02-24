# MinLauncher — Claude Code Implementation Guide

## 1. Required Claude Code Skills

### Core Android / Kotlin Skills

| Skill | Why It's Needed | Where in the Project |
|-------|----------------|---------------------|
| **Kotlin language** | Primary language for the entire project | Every `.kt` file |
| **Android SDK / APIs** | PackageManager, UsageStatsManager, SharedPreferences, BroadcastReceiver, Intent system | AppLoader, UsageStatsHelper, FavoritesManager, app launching |
| **Android Activity lifecycle** | Launcher has unusual lifecycle (singleTask, no back stack) | HomeActivity, all screen transitions |
| **RecyclerView + Adapters** | All lists: favorites, app drawer, usage stats | 3 adapters, drag-to-reorder |
| **Android XML layouts** | View-based UI (not Compose) | All `res/layout/*.xml` files |
| **ViewBinding** | Type-safe view access | All activities |
| **SharedPreferences** | Persisting favorites, settings, theme selection | FavoritesManager, PrefsManager |
| **GestureDetector** | Swipe up/right navigation from home screen | HomeActivity touch handling |
| **BroadcastReceiver** | App install/uninstall detection, time tick updates | HomeActivity, AppDrawerActivity |
| **Typeface / Font management** | Applying 5 font options dynamically | ThemeManager |
| **Android Manifest / Intent Filters** | Registering as HOME launcher | AndroidManifest.xml |
| **Gradle Kotlin DSL** | Build configuration | build.gradle.kts files |

### Secondary Skills (Nice to Have)

| Skill | Why |
|-------|-----|
| **ItemTouchHelper** | Drag-to-reorder favorites |
| **Android theming / styles** | Dynamic dark theme switching |
| **Material Components** | Dialog styling, ripple effects |
| **Android permissions model** | Usage Access is a special permission, not runtime |
| **ADB proficiency** | Debugging, installing, resetting default launcher |

### What Claude Code Does NOT Need

- Jetpack Compose (we're using Views)
- Room / SQLite (SharedPreferences is sufficient)
- Retrofit / networking (zero network calls)
- Dagger / Hilt (app is too small for DI frameworks)
- Firebase / analytics (intentionally excluded)
- JUnit / Espresso (manual testing on device is more practical for a launcher)


---

## 2. Testing on Linux Ubuntu

### Prerequisites

#### Install Android SDK command-line tools

```bash
# Option A: Install Android Studio (recommended — includes everything)
sudo snap install android-studio --classic

# Option B: Command-line tools only (lighter)
sudo apt update
sudo apt install -y openjdk-17-jdk wget unzip

# Download command-line tools
mkdir -p ~/android-sdk/cmdline-tools
cd ~/android-sdk/cmdline-tools
wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip commandlinetools-linux-*.zip
mv cmdline-tools latest

# Add to PATH (add to ~/.bashrc or ~/.zshrc)
export ANDROID_HOME=~/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools

# Accept licenses and install required packages
sdkmanager --licenses
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```

#### Enable USB Debugging on your Pixel

1. Settings → About phone → Tap "Build number" 7 times
2. Settings → System → Developer options → Enable "USB debugging"
3. Connect Pixel via USB cable
4. On the phone, tap "Allow" on the USB debugging authorization prompt

#### Verify connection

```bash
adb devices
# Should show something like:
# List of devices attached
# XXXXXXXX    device
```

### Build and Install

```bash
cd MinLauncher/

# Build debug APK
./gradlew assembleDebug

# Install on connected Pixel
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Set as default launcher (or press Home and pick MinLauncher)
# To set via ADB without the picker dialog:
adb shell cmd package set-home-activity com.minlauncher/.HomeActivity
```

### Testing Workflow

```bash
# ── Quick iteration cycle ──

# 1. Build + install in one command
./gradlew installDebug

# 2. Force-stop and relaunch (useful after crashes)
adb shell am force-stop com.minlauncher
adb shell am start -n com.minlauncher/.HomeActivity

# 3. View logs in real-time (filter to your app)
adb logcat -s "MinLauncher" --pid=$(adb shell pidof com.minlauncher)

# Or broader Kotlin/Android errors:
adb logcat *:E | grep -i "minlauncher\|AndroidRuntime"

# 4. Grant usage stats permission via ADB (skip manual settings)
adb shell appops set com.minlauncher GET_USAGE_STATS allow

# 5. Take screenshot for visual verification
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png ~/Desktop/

# 6. Record screen (for gesture testing)
adb shell screenrecord /sdcard/demo.mp4
# Press Ctrl+C to stop, then:
adb pull /sdcard/demo.mp4 ~/Desktop/
```

### Recovery (if launcher crashes and you're locked out)

```bash
# Reset default launcher to Pixel Launcher
adb shell cmd package set-home-activity com.google.android.apps.nexuslauncher/.NexusLauncherActivity

# Or uninstall MinLauncher entirely
adb uninstall com.minlauncher

# Nuclear option: reboot into safe mode
adb reboot
# During boot, hold Volume Down until "Safe mode" appears
```

### Testing Checklist

| Test | How to Verify |
|------|--------------|
| Home screen renders | Press Home → see clock, date, favorites |
| App launching | Tap any favorite or drawer app → it opens |
| Swipe up → drawer | Swipe up on home → app list appears |
| Search filtering | Type in drawer → list filters instantly |
| Add to favorites | Long-press app in drawer → "Add to favorites" |
| Remove favorite | Long-press favorite on home → removed |
| 20 favorites limit | Add 21st → should show error toast |
| Favorites scroll | Add 15+ favorites → list should scroll |
| Screen time label | Home screen shows "Screen time: Xh Ym" |
| Screen time detail | Tap label → see per-app breakdown |
| Today/Week toggle | Tap "Today" → switches to "This Week" |
| Font change | Settings → pick Monospace → all text changes |
| Theme change | Settings → pick Deep Blue → background changes |
| App install detection | Install any APK → appears in drawer without relaunch |
| App uninstall | Uninstall a favorited app → removed from favorites too |
| Reboot persistence | Reboot phone → MinLauncher is still default, settings preserved |
| Crash recovery | Force crash via ADB → can still access phone |


---

## 3. Claude Code Agent Prompt

See the file `CLAUDE_CODE_PROMPT.md` for the full prompt to paste into Claude Code.
