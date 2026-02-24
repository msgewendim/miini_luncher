# Follow-Up Prompt for Next Claude Code Session

Copy and paste this into a new Claude Code session to continue development:

---

I'm building MinLauncher, a minimalist Android home launcher (text-based, no icons) inspired by the Minimalist Phone app. The project is at `/home/misganaw/Documents/mini_luancher`.

## Context Files to Read First

1. **`STATE.md`** — Complete current state: architecture, file tree, all classes, themes, gestures, storage, design decisions, known limitations
2. **`FEATURE_ROADMAP.md`** — Full roadmap with Phases 7-11 feature specs
3. **Linear project "MinLauncher"** on team "GreenSkills" — all issues TVE-71 to TVE-123

## What's Done (Phases 1-6)

- Core launcher: clock, date, app drawer with search + A-Z scroller
- Favorites: CRUD (max 20), drag reorder, long-press remove
- Screen time: UsageStatsManager, today/week toggle, per-app breakdown
- Settings: 5 fonts, 5 dark themes, live theme application
- Polish: broadcast receivers, edge-to-edge, error handling
- UX fixes: swipe up=notifications, swipe right=drawer, clock tap=Clock app, gear icon in drawer, fonts/backgrounds applied via code only

## What's Next

**Phase 7: Digital Wellbeing** (TVE-104 to TVE-107) — highest priority:

1. **App Blocker** (TVE-104) — Block specific apps for set durations (30min-24h). Blocked apps show overlay instead of opening. Quick-block from drawer long-press menu. Needs: `AccessibilityService` or `SYSTEM_ALERT_WINDOW` overlay, `AppBlockerManager` with SharedPreferences for blocked apps + expiry timestamps.

2. **App Timer / Daily Limits** (TVE-105) — Set per-app daily time limits. Toast warning at 50%/75%/90%. Auto-block when exceeded. Reset at midnight. Needs: `UsageStatsManager` polling, `AppTimerManager`, midnight `AlarmManager` reset.

3. **Focus Mode / Blocking Schedules** (TVE-106) — Named schedules ("Work", "Sleep", "Study") with app whitelists and time rules (Mon-Fri 9-5). Long-press date to toggle. Emergency bypass with cooldown. Needs: `FocusScheduleManager`, `AlarmManager` for schedule activation.

4. **Mindful Launch Delay** (TVE-107) — 3/5/10s delay before opening distracting apps with breathing animation + "Do you really need this?" Cancel returns home. Needs: intermediate `MindfulDelayActivity` with countdown.

## Technical Stack

- Kotlin, View Binding, no coroutines (raw Threads), SharedPreferences
- Min SDK 26, Target SDK 34, Gradle 8.11.1, AGP 8.7.3
- Package: `com.minlauncher`

## Key Patterns to Follow

- `ThemeManager.applyTheme(this)` before `super.onCreate()` in every Activity
- `binding.root.setBackgroundColor(colors.background)` in every Activity
- Fonts applied via `setTypeface()` in code only (no XML fontFamily)
- New managers go in `utils/` as `object` singletons with `init(context)` pattern (see `PrefsManager`, `FavoritesManager`)
- New Activities registered in `AndroidManifest.xml`
- Update Linear issues to "Done" when each feature is implemented

## Start Command

Read `STATE.md` and `FEATURE_ROADMAP.md`, then implement Phase 7: Digital Wellbeing starting with TVE-104 (App Blocker). Build with `./gradlew assembleDebug` and install with `adb install -r app/build/outputs/apk/debug/app-debug.apk` after each feature.
