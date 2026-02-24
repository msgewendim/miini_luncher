# MinLauncher — Claude Code Implementation Prompt

## Project Overview

Build a minimalist Android home launcher app called **MinLauncher** in Kotlin. This is a personal-use launcher for a Google Pixel device that replaces the default home screen with a distraction-free, text-only interface.

**The full PRD is attached as `MinLauncher_PRD.docx`.** Read it completely before writing any code. Below is a condensed implementation specification.

---

## Tech Stack

- **Language:** Kotlin
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)
- **UI:** Android Views with ViewBinding (NOT Jetpack Compose)
- **Build:** Gradle with Kotlin DSL
- **Dependencies:** AndroidX only (Core, AppCompat, Material, RecyclerView, Preferences, ConstraintLayout). Zero third-party libraries.
- **Architecture:** Simple Activity-based. No ViewModel, no MVVM, no DI framework. This app is intentionally small.

---

## Project Structure

```
com.minlauncher/
├── HomeActivity.kt              # Main launcher (singleTask, HOME intent)
├── AppDrawerActivity.kt         # All apps list with search
├── UsageStatsActivity.kt        # Screen time display
├── SettingsActivity.kt          # Font, theme, favorites management
├── adapters/
│   ├── AppListAdapter.kt        # Text-only RecyclerView adapter with filtering
│   ├── UsageStatsAdapter.kt     # Usage list with themed progress bars
│   └── FontPreviewAdapter.kt    # Font picker with live preview
├── models/
│   └── AppInfo.kt               # Data class: label, packageName, activityName
└── utils/
    ├── AppLoader.kt             # Queries installed apps via PackageManager
    ├── FavoritesManager.kt      # SharedPreferences CRUD (max 20 favorites)
    ├── UsageStatsHelper.kt      # UsageStatsManager wrapper
    ├── ThemeManager.kt          # Font + color theme management
    └── PrefsManager.kt          # Centralized settings access
```

---

## Implementation Phases

Implement in this order. Each phase should compile and run before moving to the next.

### Phase 1: Core Launcher (compile + run first)

1. **AndroidManifest.xml** — Register HomeActivity with HOME + DEFAULT categories, singleTask launch mode. Add QUERY_ALL_PACKAGES and PACKAGE_USAGE_STATS permissions.
2. **AppInfo.kt** — Data class with label, packageName, activityName, Comparable by label.
3. **AppLoader.kt** — Query PackageManager for all MAIN/LAUNCHER activities. Exclude self. Return sorted list.
4. **AppListAdapter.kt** — RecyclerView.Adapter rendering text-only items. Include `filter(query: String)` method for search. Support click and long-click callbacks.
5. **HomeActivity.kt** — Show clock (HH:mm, 64sp), date (EEEE, MMMM d), register ACTION_TIME_TICK receiver. Black background, white text, sans-serif-light font.
6. **AppDrawerActivity.kt** — RecyclerView with all apps. EditText search bar at top with real-time filtering. Launch apps on tap via Intent.
7. **Layouts** — activity_home.xml, activity_app_drawer.xml, item_app.xml. Pure black backgrounds, white text, minimal padding.

**Verify:** Install on Pixel. Press Home → see MinLauncher. Swipe up → see all apps. Tap app → it launches.

### Phase 2: Favorites + Navigation

1. **FavoritesManager.kt** — SharedPreferences storage. Max 20 favorites. Methods: getFavorites(), addFavorite(), removeFavorite(), isFavorite(), moveFavorite(). Serialize as `label::package::activity` separated by `||`.
2. **Update HomeActivity** — Show favorites list at bottom of screen using AppListAdapter. Long-press to remove. Tapping launches app.
3. **Update AppDrawerActivity** — Long-press shows AlertDialog: "Add to favorites" / "Remove from favorites" (contextual) + "App info" (opens system settings for that app).
4. **Gesture navigation** — GestureDetector on HomeActivity touch overlay. Swipe up = open AppDrawerActivity. Swipe right = open UsageStatsActivity. Tune fling threshold: dy > 100px and abs(dy) > abs(dx).
5. **Animations** — slide_up.xml (250ms decelerate), slide_down.xml (200ms accelerate), stay.xml. Apply via overridePendingTransition.

**Verify:** Can add/remove favorites. Favorites persist after reboot. Gestures work without conflicting with favorites scroll.

### Phase 3: Screen Time

1. **UsageStatsHelper.kt** — Wrap UsageStatsManager. Methods: hasPermission() (check via AppOpsManager), requestPermission() (open system settings), getTodayUsage(), getWeekUsage(), getTotalScreenTimeToday(). Aggregate by package name. Return sorted by totalTimeMinutes descending.
2. **UsageStatsAdapter.kt** — Show app name, formatted time (Xh Ym), horizontal ProgressBar. Progress is proportional to the most-used app.
3. **UsageStatsActivity.kt** — Large total time (48sp), period label ("Today" / "This Week" toggle on tap), RecyclerView with top 20 apps. Show permission prompt if not granted.
4. **Update HomeActivity** — Show screen time label: "Screen time: Xh Ym". Tap opens UsageStatsActivity. If no permission: "Tap to enable screen time" → opens settings.

**Verify:** Grant permission via `adb shell appops set com.minlauncher GET_USAGE_STATS allow`. Screen time numbers appear and are plausible.

### Phase 4: Settings + Theming

1. **PrefsManager.kt** — Centralized SharedPreferences wrapper. Keys: `selected_font` (String, default "sans-serif-light"), `selected_theme` (String, default "midnight"), `show_screen_time` (Boolean, default true). Singleton or object.
2. **ThemeManager.kt** — Maps theme names to colors and font names to Typeface instances.

   **Themes** (name → background hex, accent hex, text hex):
   ```
   midnight  → #000000, #FFFFFF, #FFFFFF
   charcoal  → #1A1A1A, #CCCCCC, #EEEEEE
   deep_blue → #0D1B2A, #5B9BD5, #E0E8F0
   dark_purple → #1A0A2E, #9B72CF, #E8DFF0
   forest    → #0A1F0A, #6BAF6B, #D0E8D0
   ```

   **Fonts** (name → Android font family):
   ```
   Sans Serif Light  → sans-serif-light
   Sans Serif        → sans-serif
   Sans Serif Medium → sans-serif-medium
   Serif             → serif
   Monospace         → monospace
   ```

3. **SettingsActivity.kt** — Grouped settings layout:
   - **Appearance** section: Font picker (show each font name rendered in that font), Theme picker (show theme name with colored dot preview)
   - **Home Screen** section: Toggle screen time visibility
   - **Favorites** section: List current favorites with count (X/20), option to clear all
   - **About** section: Version info, "Switch launcher" (opens system Home settings), "Reset to defaults" with confirmation dialog

4. **Apply theming** — Every Activity reads theme from PrefsManager in `onCreate()` BEFORE `setContentView()`. Set window background color, create Typeface, pass to adapters/views. Use `recreate()` when theme changes.

5. **Access settings** — Long-press the clock on HomeActivity opens SettingsActivity. Also add a small "⚙" or "Settings" text at the very bottom of the app drawer.

**Verify:** Change font to Monospace → all text changes everywhere. Change theme to Deep Blue → all backgrounds change. Reboot → settings persist.

### Phase 5: Polish

1. **BroadcastReceiver for app changes** — Register for PACKAGE_ADDED, PACKAGE_REMOVED, PACKAGE_REPLACED. Refresh app list in drawer. Clean removed apps from favorites.
2. **Drag-to-reorder favorites** — ItemTouchHelper on home screen favorites RecyclerView. Persist new order on drop.
3. **Touch conflict resolution** — The favorites RecyclerView scroll and the swipe-up gesture will conflict. Solution: Put the gesture detector on a transparent overlay BEHIND the RecyclerView. Only intercept flings that start OUTSIDE the RecyclerView bounds, or use velocity threshold (fling must be fast, not a slow scroll).
4. **Keyboard handling** — App drawer: show keyboard on open, dismiss on app launch or back press. Don't let the keyboard push the layout.
5. **Edge-to-edge display** — Handle system bars properly. Use WindowInsetsCompat for padding. Transparent status bar, dark navigation bar matching theme.
6. **Error handling** — Wrap all app launches in try-catch. Handle the case where a favorited app was uninstalled. Handle UsageStatsManager returning null/empty on fresh installs.

**Verify:** Use as daily driver for 24 hours. Note any friction points.

---

## Critical Implementation Notes

### Launcher Registration
The manifest MUST include this exact intent filter on HomeActivity:
```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.HOME" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.LAUNCHER" />
</intent-filter>
```
HomeActivity MUST have `android:launchMode="singleTask"` and `android:stateNotNeeded="true"`.

### Performance
- Do NOT load app list on the UI thread. Use a coroutine or simple Thread + runOnUiThread.
- Home screen must render in under 100ms. Don't do heavy work in HomeActivity.onCreate().
- RecyclerView items must be simple (one TextView per item). No complex layouts.

### Favorites Limit
- Hard cap at 20. addFavorite() returns false if at capacity.
- The favorites list on the home screen MUST scroll if it exceeds the visible area.
- Test with 20 favorites to ensure the swipe-up gesture still works.

### Theme Application
- Apply theme colors in onCreate() BEFORE setContentView().
- Set window.decorView.setBackgroundColor() and window.statusBarColor.
- Pass the Typeface to adapters — don't set it globally (there's no reliable way to do that with Views).
- When the user changes theme in settings, call recreate() on the settings activity and set a result so HomeActivity also recreates.

### Back Button on Home
- HomeActivity must swallow the back button. Override onBackPressed() to do nothing.
- AppDrawerActivity back button = finish() with slide-down animation.

### Screen Time Accuracy
- UsageStatsManager.INTERVAL_DAILY returns pre-aggregated daily stats. For "today", query from midnight to now.
- Aggregate stats by packageName because the API may return multiple entries per app per day.
- Filter out apps with 0 foreground time.

---

## Files to Create (in order)

1. `build.gradle.kts` (project-level)
2. `settings.gradle.kts`
3. `gradle.properties`
4. `app/build.gradle.kts`
5. `app/src/main/AndroidManifest.xml`
6. `app/src/main/res/values/themes.xml`
7. `app/src/main/res/values/strings.xml`
8. `app/src/main/res/values/colors.xml` (theme colors)
9. `app/src/main/res/drawable/` (usage_progress.xml, scrollbar_thumb.xml, ic_launcher.xml)
10. `app/src/main/res/anim/` (slide_up.xml, slide_down.xml, stay.xml)
11. `app/src/main/res/layout/` (all 6 layouts)
12. `app/src/main/java/com/minlauncher/models/AppInfo.kt`
13. `app/src/main/java/com/minlauncher/utils/PrefsManager.kt`
14. `app/src/main/java/com/minlauncher/utils/ThemeManager.kt`
15. `app/src/main/java/com/minlauncher/utils/AppLoader.kt`
16. `app/src/main/java/com/minlauncher/utils/FavoritesManager.kt`
17. `app/src/main/java/com/minlauncher/utils/UsageStatsHelper.kt`
18. `app/src/main/java/com/minlauncher/adapters/AppListAdapter.kt`
19. `app/src/main/java/com/minlauncher/adapters/UsageStatsAdapter.kt`
20. `app/src/main/java/com/minlauncher/adapters/FontPreviewAdapter.kt`
21. `app/src/main/java/com/minlauncher/HomeActivity.kt`
22. `app/src/main/java/com/minlauncher/AppDrawerActivity.kt`
23. `app/src/main/java/com/minlauncher/UsageStatsActivity.kt`
24. `app/src/main/java/com/minlauncher/SettingsActivity.kt`
25. `app/proguard-rules.pro`
26. `README.md`

---

## Build & Test Commands

```bash
# Build
./gradlew assembleDebug

# Install on connected Pixel
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Set as default launcher
adb shell cmd package set-home-activity com.minlauncher/.HomeActivity

# Grant usage stats permission
adb shell appops set com.minlauncher GET_USAGE_STATS allow

# View logs
adb logcat -s "MinLauncher" --pid=$(adb shell pidof com.minlauncher)

# Reset to Pixel Launcher (recovery)
adb shell cmd package set-home-activity com.google.android.apps.nexuslauncher/.NexusLauncherActivity
```

---

## What NOT to Do

- Do NOT use Jetpack Compose. Use XML layouts + ViewBinding.
- Do NOT add any networking, analytics, or third-party libraries.
- Do NOT create a database. SharedPreferences is sufficient for all data.
- Do NOT use ViewModel or LiveData. Direct Activity logic is fine for this scope.
- Do NOT create unit tests. This is a personal project tested manually on-device.
- Do NOT add widget support. Intentionally excluded.
- Do NOT create app icons. Text-only everywhere.
- Do NOT use hardcoded strings in layouts. Use @string resources.
