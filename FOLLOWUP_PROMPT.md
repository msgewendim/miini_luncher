# Follow-Up Prompt for Next Claude Code Session

Copy and paste this into a new Claude Code session to continue development:

---

I'm building MinLauncher, a minimalist Android home launcher (text-based, no icons) inspired by the Minimalist Phone app. The project is at `/home/misganaw/Documents/mini_luancher`.

## Context Files to Read First

1. **`STATE.md`** — Complete current state: architecture, file tree, all classes, themes, gestures, storage, design decisions, known limitations
2. **`FEATURE_ROADMAP.md`** — Full roadmap with Phases 7-11 feature specs
3. **Linear project "MinLauncher"** on team "GreenSkills" — all issues TVE-71 to TVE-123

## What's Done (Phases 1-6 + cross-phase)

- Core launcher: clock, date, app drawer with search + A-Z scroller
- Favorites: CRUD (max 20), drag reorder, long-press remove
- Screen time: UsageStatsManager, today/week toggle, per-app breakdown
- Settings: 5 fonts, 5 dark themes, live theme application
- Polish: broadcast receivers, edge-to-edge, error handling
- UX fixes: swipe up=search, swipe down=notifications, swipe right=drawer, clock tap=Clock app, gear icon in drawer, fonts/backgrounds applied via code only
- **Hide Apps (TVE-110)** — long-press to hide from drawer, manage in Settings, HiddenAppsManager singleton
- **Font Size (TVE-115)** — 4 font scales (0.8x/1.0x/1.2x/1.5x), ThemeConfig data class, scales all text
- Security hardening: allowBackup=false, exported=false, fd leak fix, input validation

## What's Next

Fetch fresh issues from Linear (team "GreenSkills", project "MinLauncher") and pick the next features to implement. Remaining backlog:

- **Phase 7: Digital Wellbeing** (TVE-104 to TVE-107) — App Blocker, App Timer, Focus Mode, Mindful Delay
- **Phase 8: App Organization** (TVE-108, TVE-109, TVE-111) — Categories, Rename Apps, Sort Options (TVE-110 Hide done)
- **Phase 9: Notification Management** (TVE-112 to TVE-113) — Filter, Batching
- **Phase 10: Visual Enhancements** (TVE-114, TVE-116, TVE-117) — Grayscale Mode, More Themes, Custom Colors (TVE-115 Font Size done)
- **Phase 11: Advanced** (TVE-118 to TVE-123) — Goals, Reports, Lock, Gestures, Backup, Boot

## Technical Stack

- Kotlin, View Binding, no coroutines (raw Threads), SharedPreferences
- Min SDK 26, Target SDK 34, Gradle 8.11.1, AGP 8.7.3
- Package: `com.minlauncher`

## Key Patterns to Follow

- `ThemeManager.applyTheme(this)` returns `ThemeConfig(colors, typeface, fontScale)` — destructure before `super.onCreate()`
- All activities init: `PrefsManager.init(this)`, `FavoritesManager.init(this)`, `HiddenAppsManager.init(this)`
- `binding.root.setBackgroundColor(colors.background)` in every Activity
- Fonts applied via `setTypeface()` in code only (no XML fontFamily)
- Font scale applied via `textSize = baseSize * fontScale` (clock capped at 1.2x)
- New managers go in `utils/` as `object` singletons with `init(context)` pattern
- New Activities registered in AndroidManifest.xml with `android:exported="false"`
- AlertDialogs use `ThemeOverlay_MaterialComponents_Dialog` style + `dialog.window?.decorView?.setBackgroundColor(colors.background)`
- Update Linear issues to "Done" when each feature is implemented

## GitHub

Repo needs to be created under personal account `mesgewendim` and code pushed. Run:
```bash
gh auth switch  # switch to personal account if needed
gh repo create mini-launcher --private --source=. --push --remote origin
```

## Start Command

1. Fetch issues from Linear: list all issues for project "MinLauncher" on team "GreenSkills" that are not Done
2. Pick 2-3 self-contained features that minimize merge conflicts
3. Implement using the agent team pattern (feature agents + product review + QA)
4. Build with `./gradlew assembleDebug` and install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`
