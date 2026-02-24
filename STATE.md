# MinLauncher — Current State

> Last updated: 2026-02-24 | Version: 1.1 | Build: assembleDebug passing

## Project Overview

MinLauncher is a minimalist Android home launcher inspired by the [Minimalist Phone](https://www.minimalistphone.com/) app. Text-based, icon-free interface focused on reducing screen time and promoting intentional phone use.

## Build Configuration

| Property | Value |
|----------|-------|
| Package | `com.minlauncher` |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 34 (Android 14) |
| Compile SDK | 34 |
| Kotlin | 2.0.21 |
| AGP | 8.7.3 |
| Gradle | 8.11.1 |
| Java | 17 |
| View Binding | Enabled |

## Dependencies

```
androidx.core:core-ktx:1.13.1
androidx.appcompat:appcompat:1.7.0
com.google.android.material:material:1.12.0
androidx.recyclerview:recyclerview:1.3.2
androidx.constraintlayout:constraintlayout:2.1.4
androidx.preference:preference-ktx:1.2.1
```

## Permissions

| Permission | Purpose |
|------------|---------|
| `QUERY_ALL_PACKAGES` | Enumerate all installed apps for drawer |
| `PACKAGE_USAGE_STATS` | Screen time tracking (requires manual grant) |

## Architecture

### Activities (4)

| Activity | Purpose | Launch Mode |
|----------|---------|-------------|
| `HomeActivity` | Home screen — clock, date, screen time, favorites | singleTask, exported (HOME launcher) |
| `AppDrawerActivity` | All apps list with search, A-Z scroller, gear icon | standard, adjustResize |
| `UsageStatsActivity` | Screen time breakdown (today/week, per-app) | standard |
| `SettingsActivity` | Font, font size, theme, screen time toggle, favorites, hidden apps, reset | standard |

### Adapters (3)

| Adapter | Purpose |
|---------|---------|
| `AppListAdapter` | App list items — used in both HomeActivity (favorites) and AppDrawerActivity (all apps). Has `filter()`, `moveItem()`, `getPositionForLetter()` |
| `UsageStatsAdapter` | Per-app usage rows with progress bars |
| `FontPreviewAdapter` | Font picker items rendered in their own typeface |

### Utils / Managers (6)

| Class | Purpose |
|-------|---------|
| `PrefsManager` | SharedPreferences singleton — font, theme, screen time toggle, font scale |
| `ThemeManager` | 5 themes + 5 fonts + 4 font scales, `applyTheme()` returns `ThemeConfig(colors, typeface, fontScale)` |
| `FavoritesManager` | SharedPreferences CRUD for favorites (max 20), serialized as `label::pkg::activity` separated by `\|\|` |
| `HiddenAppsManager` | SharedPreferences singleton for hidden apps, stores package names separated by `\|\|` |
| `AppLoader` | Queries PackageManager for MAIN/LAUNCHER apps, excludes self and hidden apps, sorts alphabetically |
| `UsageStatsHelper` | UsageStatsManager queries, permission checks, today/week aggregation, top 20 |

### Custom Views (1)

| View | Purpose |
|------|---------|
| `AlphabetScrollView` | Vertical A-Z + # strip for fast scrolling in app drawer |

### Models (1)

| Model | Fields |
|-------|--------|
| `AppInfo` | `label`, `packageName`, `activityName` — Comparable by label |

Note: `ThemeColors` data class is defined inside `ThemeManager.kt` — fields: `background`, `accent`, `text`
Note: `ThemeConfig` data class is defined inside `ThemeManager.kt` — fields: `colors`, `typeface`, `fontScale`
Note: `AppUsageInfo` is defined inside `UsageStatsHelper.kt`

## File Tree

```
app/src/main/
├── AndroidManifest.xml
├── java/com/minlauncher/
│   ├── HomeActivity.kt
│   ├── AppDrawerActivity.kt
│   ├── UsageStatsActivity.kt
│   ├── SettingsActivity.kt
│   ├── adapters/
│   │   ├── AppListAdapter.kt
│   │   ├── UsageStatsAdapter.kt
│   │   └── FontPreviewAdapter.kt
│   ├── models/
│   │   └── AppInfo.kt
│   ├── utils/
│   │   ├── PrefsManager.kt
│   │   ├── ThemeManager.kt
│   │   ├── FavoritesManager.kt
│   │   ├── HiddenAppsManager.kt
│   │   ├── AppLoader.kt
│   │   └── UsageStatsHelper.kt
│   └── views/
│       └── AlphabetScrollView.kt
└── res/
    ├── layout/
    │   ├── activity_home.xml          (ConstraintLayout)
    │   ├── activity_app_drawer.xml    (LinearLayout + FrameLayout)
    │   ├── activity_usage_stats.xml   (LinearLayout)
    │   ├── activity_settings.xml      (ScrollView > LinearLayout)
    │   ├── item_app.xml               (single TextView)
    │   ├── item_usage_stat.xml        (name + time + progress bar)
    │   ├── item_font_preview.xml      (per-font preview item)
    │   └── item_theme_preview.xml     (dot + label row)
    ├── drawable/
    │   ├── ic_settings.xml            (24dp gear vector)
    │   ├── usage_progress.xml
    │   ├── scrollbar_thumb.xml
    │   ├── ic_launcher_foreground.xml
    │   └── ic_launcher_background.xml
    ├── anim/
    │   ├── slide_up.xml
    │   ├── slide_down.xml
    │   └── stay.xml
    └── values/
        ├── strings.xml
        ├── themes.xml
        └── colors.xml
```

## Themes Available

| Theme | Background | Accent | Text |
|-------|-----------|--------|------|
| Midnight (default) | #000000 | #FFFFFF | #FFFFFF |
| Charcoal | #1A1A1A | #CCCCCC | #EEEEEE |
| Deep Blue | #0D1B2A | #5B9BD5 | #E0E8F0 |
| Dark Purple | #1A0A2E | #9B72CF | #E8DFF0 |
| Forest | #0A1F0A | #6BAF6B | #D0E8D0 |

## Fonts Available

sans-serif-light (default), sans-serif, sans-serif-medium, serif, monospace

## Font Scales Available

Small (0.8x), Normal (1.0x, default), Large (1.2x), Extra Large (1.5x)
Note: Clock text capped at 1.2x to prevent overflow on small screens.

## Gesture Map (HomeActivity)

| Gesture | Action |
|---------|--------|
| Swipe up | Open Google Search |
| Swipe down | Expand notification shade (`cmd statusbar expand-notifications`) |
| Swipe right | Open AppDrawerActivity |
| Tap clock | Open system Clock app (`AlarmClock.ACTION_SHOW_ALARMS`) |
| Long-press clock | Open SettingsActivity |
| Tap screen time | Open UsageStatsActivity (or request permission) |
| Long-press favorite | Remove from favorites |
| Drag favorite | Reorder favorites |
| Tap Phone (bottom) | Open phone dialer |
| Tap Camera (bottom) | Open camera |

## Storage

| SharedPreferences File | Keys |
|------------------------|------|
| `minlauncher_settings` | `selected_font`, `selected_theme`, `show_screen_time`, `font_scale` |
| `minlauncher_favorites` | `favorites_list` (serialized `label::pkg::activity` separated by `\|\|`) |
| `minlauncher_hidden` | `hidden_packages` (package names separated by `\|\|`) |

## Threading Model

- No coroutines — uses `Thread { ... }` + `runOnUiThread { }` for background work
- App loading and usage stats queries run off main thread
- BroadcastReceivers for `TIME_TICK`, `PACKAGE_ADDED/REMOVED/REPLACED`

## Key Design Decisions

1. **No icons anywhere** — pure text-based launcher, aligned with minimalist philosophy
2. **Fonts via code only** — all `android:fontFamily` removed from XMLs; `setTypeface()` in code ensures theme font applies everywhere
3. **Background via code only** — all `android:background="@android:color/black"` removed from root layouts; `binding.root.setBackgroundColor()` ensures non-midnight themes work
4. **ThemeManager.applyTheme() before super.onCreate()** — ensures window colors are set before layout inflation
5. **Max 20 favorites** — prevents cluttering the minimalist home screen
6. **Single adapter for both favorites and drawer** — `AppListAdapter` reused with different click handlers

## Completed Phases

| Phase | Description | Linear Issues |
|-------|-------------|---------------|
| Phase 1 | Core Launcher | TVE-71 to TVE-77 |
| Phase 2 | Favorites + Navigation | TVE-78 to TVE-82 |
| Phase 3 | Screen Time | TVE-83 to TVE-86 |
| Phase 4 | Settings + Theming | TVE-87 to TVE-91 |
| Phase 5 | Polish | TVE-92 to TVE-97 |
| Phase 6 | Bug Fixes & UX Improvements | TVE-98 to TVE-103 |
| Cross-phase | Hide Apps (TVE-110), Font Size (TVE-115) | TVE-110, TVE-115 |

## Upcoming Phases (in Linear backlog)

| Phase | Key Features | Linear Issues | Notes |
|-------|-------------|---------------|-------|
| Phase 7 | Digital Wellbeing — App Blocker, Timer, Focus Mode, Mindful Delay | TVE-104 to TVE-107 | |
| Phase 8 | App Organization — Categories, Rename, Sort | TVE-108, TVE-109, TVE-111 | TVE-110 (Hide) done |
| Phase 9 | Notification Management — Filter, Batching | TVE-112 to TVE-113 | |
| Phase 10 | Visual Enhancements — Grayscale, More Themes | TVE-114, TVE-116, TVE-117 | TVE-115 (Font Size) done |
| Phase 11 | Advanced — Goals, Reports, Lock, Gestures, Backup, Boot | TVE-118 to TVE-123 | |

## Known Limitations

- `cmd statusbar expand-notifications` may not work without adb/root on some devices
- No coroutines (uses raw Threads) — consider migrating if complexity grows
- `overridePendingTransition` deprecated — works but should migrate to `overrideActivityTransition` for API 34+
- `startActivityForResult` deprecated — works but should migrate to Activity Result API
- No ProGuard/R8 minification enabled for release builds yet
