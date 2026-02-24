# MinLauncher - Claude Code Project Guide

## Project Overview

MinLauncher is a minimalist Android home launcher — text-only, icon-free interface inspired by [Minimalist Phone](https://www.minimalistphone.com/). Focuses on reducing screen time and promoting intentional phone use.

## Build & Run

```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Set as default launcher
adb shell cmd package set-home-activity com.minlauncher/.HomeActivity

# Grant usage stats permission
adb shell appops set com.minlauncher GET_USAGE_STATS allow

# Restore stock launcher (recovery)
adb shell cmd package set-home-activity com.google.android.apps.nexuslauncher/.NexusLauncherActivity
```

## Tech Stack

- **Language**: Kotlin 2.0.21
- **Min SDK**: 26 (Android 8.0) / **Target SDK**: 34 (Android 14)
- **Build**: AGP 8.7.3, Gradle 8.11.1, Java 17
- **UI**: View Binding, ConstraintLayout, RecyclerView, no Jetpack Compose
- **Threading**: Raw `Thread { }` + `runOnUiThread { }` — no coroutines
- **Storage**: SharedPreferences only (no Room/SQLite)

## Architecture

```
app/src/main/java/com/minlauncher/
├── HomeActivity.kt          # Home screen: clock, date, screen time, favorites, gestures
├── AppDrawerActivity.kt     # All apps: search, A-Z scroller, settings gear
├── UsageStatsActivity.kt    # Screen time breakdown (today/week)
├── SettingsActivity.kt      # Font, font size, theme, screen time toggle, favorites, hidden apps, reset
├── adapters/
│   ├── AppListAdapter.kt    # Shared adapter for favorites + drawer lists
│   ├── UsageStatsAdapter.kt # Per-app usage rows
│   └── FontPreviewAdapter.kt
├── models/
│   └── AppInfo.kt           # label, packageName, activityName
├── utils/
│   ├── PrefsManager.kt      # SharedPreferences singleton (font, theme, screen time, font scale)
│   ├── ThemeManager.kt      # 5 themes + 5 fonts + 4 font scales, applyTheme() returns ThemeConfig
│   ├── FavoritesManager.kt  # Favorites CRUD (max 20)
│   ├── HiddenAppsManager.kt # Hidden apps CRUD (hide/unhide/manage)
│   ├── AppLoader.kt         # PackageManager query, excludes self + hidden apps
│   └── UsageStatsHelper.kt  # Usage stats queries + permission check
└── views/
    └── AlphabetScrollView.kt # A-Z fast scroller
```

## Key Design Decisions

1. **No icons anywhere** — pure text-based, consistent with minimalist philosophy
2. **Fonts via code only** — `setTypeface()` in code, no `android:fontFamily` in XML
3. **Background via code only** — `setBackgroundColor()` in code, no hardcoded XML backgrounds
4. **ThemeManager.applyTheme() before super.onCreate()** — returns `ThemeConfig(colors, typeface, fontScale)`, destructure with `val (colors, typeface, fontScale) = ...`
5. **Single adapter** — `AppListAdapter` reused for both favorites and full app drawer
6. **Max 20 favorites** — prevent home screen clutter
7. **Font scale** — applied to all TextViews via `textSize = baseSize * fontScale`; clock capped at 1.2x

## Gesture Map (HomeActivity)

| Gesture | Action |
|---------|--------|
| Swipe up | Open Google Search |
| Swipe down | Expand notification shade |
| Swipe right | Open AppDrawerActivity |
| Tap clock | Open system Clock app |
| Long-press clock | Open SettingsActivity |
| Tap screen time | Open UsageStatsActivity |
| Long-press favorite | Remove from favorites |
| Drag favorite | Reorder favorites |
| Long-press app (drawer) | Options: Add/Remove favorite, Hide app, App info |
| Tap Phone (bottom) | Open phone dialer |
| Tap Camera (bottom) | Open camera |

## Conventions

- All activities call `PrefsManager.init()`, `FavoritesManager.init()`, `HiddenAppsManager.init()`, and `ThemeManager.applyTheme()` before `super.onCreate()`
- Edge-to-edge: `WindowCompat.setDecorFitsSystemWindows(window, false)` + `WindowInsetsCompat` padding
- BroadcastReceivers registered in `onResume()`, unregistered in `onPause()`
- App launches use explicit `setClassName(packageName, activityName)` with `FLAG_ACTIVITY_NEW_TASK`
- Favorites serialized as `label::pkg::activity` separated by `||` in SharedPreferences

## Themes

Midnight (default, #000), Charcoal (#1A1A1A), Deep Blue (#0D1B2A), Dark Purple (#1A0A2E), Forest (#0A1F0A)

## Known Limitations

- `cmd statusbar expand-notifications` may not work without adb/root on some devices
- No coroutines — uses raw Threads
- `overridePendingTransition` deprecated (works, should migrate to `overrideActivityTransition` for API 34+)
- `startActivityForResult` deprecated (works, should migrate to Activity Result API)
- No ProGuard/R8 minification for release builds

## Linear Project

- Project URL: https://linear.app/tvetgreen-il/project/minlauncher-0dba6858de63
- Team: GreenSkills (key: TVE)
- Phases 1-6: Done (TVE-71 to TVE-103)
- Cross-phase: TVE-110 (Hide Apps) Done, TVE-115 (Font Size) Done
- Phases 7-11: Backlog (remaining TVE-104 to TVE-123)

## State File

See `STATE.md` at project root for detailed architecture reference, file tree, and dependency list.
