# MinLauncher — Product Requirements Document

*A Minimalist Android Home Launcher*

|         |                             |
|---------|-----------------------------|
| Version | **1.1**                     |
| Date    | **February 21, 2026**       |
| Status  | **Draft**                   |
| Device  | **Google Pixel (personal)** |

# 1. Overview

MinLauncher is a minimalist Android home screen launcher built for personal use on a Google Pixel device. It replaces the default Pixel Launcher with a distraction-free, text-only interface that prioritizes speed, simplicity, and intentional phone usage.

The project is inspired by the Minimalist Phone app but scoped to core features that provide the most value: a clean home screen with customizable appearance, text-only app navigation, favorite app shortcuts, screen time awareness, and a settings page for personalization.

# 2. Problem Statement

Modern phone launchers are designed to maximize engagement: colorful icons, widget suggestions, news feeds, and notification badges all compete for attention. This creates a friction-free path to distraction. Every unlock becomes an opportunity for the phone to hijack focus.

For a developer who already spends significant screen time on productive work, the phone should be a tool, not an attention trap. The default Pixel Launcher, while cleaner than most OEM launchers, still presents apps as a visual grid that invites browsing rather than intentional use.

# 3. Goals and Non-Goals

## 3.1 Goals
- Reduce unconscious phone usage by removing visual triggers (app icons, colors, widgets)
- Provide fast, frictionless access to apps when intentionally needed
- Surface daily screen time as passive awareness, not gamification
- Allow visual personalization through font selection and dark color themes
- Launch instantly with zero perceptible delay when pressing the Home button
- Run with minimal resource footprint (targeting under 30MB RAM)

## 3.2 Non-Goals
- Play Store distribution or multi-device support
- Light themes or bright color options
- Widget support or notification management
- Social features, cloud sync, or analytics
- Replacing the default notification shade or status bar

# 4. Target Device and User

**Device:** Google Pixel running stock Android. This simplifies development significantly — no OEM launcher hijacking, no aggressive battery optimization killing the process, no proprietary permission quirks. UsageStatsManager behaves consistently on Pixel.

**User:** A software developer comfortable with sideloading APKs, granting permissions, and editing source code for customization.

# 5. Design Principles

|                          |                                                                                                                                                                |
|--------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Principle**            | **What It Means**                                                                                                                                              |
| **Text over icons**      | All app representation is text-only. No icons anywhere. This removes the visual dopamine hit of colorful app grids and forces intentional selection.           |
| **Dark canvas**          | Background is always a dark shade — black by default, with options for dark gray, dark blue, dark purple, and dark green. AMOLED-efficient and visually quiet. |
| **Speed is a feature**   | Home screen renders in under 100ms. App drawer opens instantly. Search filters as you type with no debounce. A slow launcher is worse than a busy one.         |
| **Awareness, not guilt** | Screen time is shown as a small label, not a dashboard. The goal is passive awareness. No streaks, no scores, no shame notifications.                          |
| **Yours to own**         | Fonts, background color, and favorites are all configurable from a settings page. The launcher should feel personal, not prescribed.                           |

# 6. Feature Specification

## 6.1 Home Screen

The home screen is the primary interface. It displays the current time, date, total daily screen time, and a list of favorite apps. The background uses the selected theme color.

### 6.1.1 Clock and Date
- Large time display in HH:mm format (24h), using the selected font, 64sp
- Date in "EEEE, MMMM d" format (e.g., "Saturday, February 21") in muted color matching theme
- Updates every minute via ACTION_TIME_TICK broadcast receiver

### 6.1.2 Screen Time Label
- Small text showing "Screen time: Xh Ym" updated on each resume
- Tapping opens the Usage Stats screen
- If permission not granted, shows "Tap to enable screen time" which opens system settings

### 6.1.3 Favorites List
- Positioned at the bottom of the home screen (gravity: bottom)
- **Maximum 20 apps**, displayed as scrollable text-only list using the selected font at 20sp
- Tap to launch, long-press to remove with confirmation toast
- Order persisted in SharedPreferences; drag-to-reorder supported
- List scrolls vertically if favorites exceed visible area; subtle scroll indicator

### 6.1.4 Gestures
- Swipe up: Opens app drawer with slide-up animation (250ms decelerate)
- Swipe right: Opens screen time view
- Back button: No-op (home screen is the root)

## 6.2 App Drawer

A full-screen alphabetical list of all installed apps, accessed by swiping up from the home screen.

### 6.2.1 App List
- Queries all apps with MAIN/LAUNCHER intent via PackageManager
- Self-excluded from the list (MinLauncher itself does not appear)
- Sorted alphabetically, case-insensitive
- Text-only rendering using the selected font, 20sp, white/light text on dark background
- Touch feedback via selectableItemBackground ripple

### 6.2.2 Search
- EditText at the top, auto-focused with keyboard on open
- Filters list in real-time as user types (case-insensitive substring match)
- No debounce — instant filtering on every keystroke
- Hint text "Search apps..." in muted color

### 6.2.3 App Actions (Long Press)
- Shows dialog with: "Add to favorites" / "Remove from favorites" (contextual) and "App info" (opens system app details)
- Dialog uses dark theme matching the launcher aesthetic

### 6.2.4 App Install/Uninstall Handling
- Registers BroadcastReceiver for PACKAGE_ADDED and PACKAGE_REMOVED
- Automatically refreshes app list without requiring manual reload
- Removed apps are also cleaned from favorites if present

## 6.3 Screen Time

Displays per-app usage statistics sourced from Android’s UsageStatsManager API.

### 6.3.1 Data Display
- Total screen time in large text (48sp, selected font)
- Per-app breakdown: app name, time ("Xh Ym"), and horizontal progress bar
- Top 20 apps shown, sorted by usage descending
- Progress bar color matches the selected theme accent

### 6.3.2 Time Period Toggle
- Tapping the period label toggles between "Today" and "This Week"
- "Today" queries from midnight to now; "This Week" queries last 7 days

### 6.3.3 Permission Flow
- Checks PACKAGE_USAGE_STATS via AppOpsManager on every resume
- If denied, shows a tap-to-enable message that opens system Usage Access settings
- No persistent nagging — feature is simply unavailable without permission

## 6.4 Settings

A dedicated settings screen accessible via long-press on the clock or a small gear icon. Provides all launcher customization options in a clean, grouped layout.

### 6.4.1 Appearance — Font Selection

Five font options, each with a distinct character. The selected font applies globally to the clock, date, app names, and all labels throughout the launcher.

|        |                   |                      |                                                                         |
|--------|-------------------|----------------------|-------------------------------------------------------------------------|
| **\#** | **Font Name**     | **Android Resource** | **Character**                                                           |
| 1      | Sans Serif Light  | sans-serif-light     | Clean and airy. Default choice. Matches Minimalist Phone aesthetic.     |
| 2      | Sans Serif        | sans-serif           | Slightly heavier. Better readability in bright environments.            |
| 3      | Sans Serif Medium | sans-serif-medium    | Bold personality. Makes the text feel more deliberate and present.      |
| 4      | Serif             | serif                | Classic, literary feel. Good contrast to the modern minimalist layout.  |
| 5      | Monospace         | monospace            | Developer-friendly. Uniform character width gives a terminal aesthetic. |

Font preview: Each option in settings shows its name rendered in that font so the user can compare visually before selecting.

### 6.4.2 Appearance — Background Theme

Five dark background colors. Each theme also defines a complementary muted accent color used for the screen time progress bars, search cursor, and subtle UI highlights.

|             |                |            |                                                                      |
|-------------|----------------|------------|----------------------------------------------------------------------|
| **Theme**   | **Background** | **Accent** | **Notes**                                                            |
| Midnight    | \#000000       | \#FFFFFF   | Pure black. Maximum AMOLED savings. Default.                         |
| Charcoal    | \#1A1A1A       | \#CCCCCC   | Dark gray. Softer than pure black, reduces eye strain in dark rooms. |
| Deep Blue   | \#0D1B2A       | \#5B9BD5   | Navy-tinted. Calming night-mode feel.                                |
| Dark Purple | \#1A0A2E       | \#9B72CF   | Deep violet. Distinct personality without being distracting.         |
| Forest      | \#0A1F0A       | \#6BAF6B   | Dark green. Organic, easy on the eyes.                               |

Theme applies to: home screen background, app drawer background, usage stats background, settings background, and dialog backgrounds. Text color adjusts automatically (white for black/charcoal, slightly warm white for colored themes).

### 6.4.3 Favorites Management
- View and reorder all current favorites via drag-and-drop
- Remove favorites from the settings list (alternative to long-press on home screen)
- Shows current count out of maximum: "X / 20 favorites"

### 6.4.4 Screen Time Settings
- Toggle screen time label visibility on home screen (default: on)
- Quick link to grant/revoke Usage Access permission

### 6.4.5 About and Reset
- Version number and build info
- "Reset to defaults" option that restores default font, theme, and clears favorites (with confirmation dialog)
- "Switch launcher" shortcut that opens system Home App settings

### 6.4.6 Settings Data Storage
- All settings stored in SharedPreferences (minlauncher_settings.xml)
- Keys: selected_font (String), selected_theme (String), show_screen_time (Boolean)
- Changes apply immediately without requiring restart

# 7. Technical Architecture

## 7.1 Platform and Requirements

|                    |                                                               |
|--------------------|---------------------------------------------------------------|
| **Attribute**      | **Value**                                                     |
| Language           | Kotlin                                                        |
| Target Device      | Google Pixel (stock Android)                                  |
| Min SDK            | 26 (Android 8.0 Oreo)                                         |
| Target SDK         | 34 (Android 14)                                               |
| Build System       | Gradle 8.2+ with Kotlin DSL                                   |
| UI Framework       | Android Views with ViewBinding (no Compose)                   |
| Dependencies       | AndroidX Core, AppCompat, Material, RecyclerView, Preferences |
| External Libraries | None (zero third-party dependencies)                          |

## 7.2 Project Structure

**Activities:** HomeActivity (main launcher, singleTask), AppDrawerActivity (all apps), UsageStatsActivity (screen time), SettingsActivity (preferences).

**Utilities:** AppLoader (PackageManager queries), FavoritesManager (SharedPreferences CRUD, max 20), UsageStatsHelper (UsageStatsManager wrapper), ThemeManager (font and color management), PrefsManager (settings wrapper).

**Adapters:** AppListAdapter (text-only RecyclerView with filtering), UsageStatsAdapter (usage list with themed progress bars), FontPreviewAdapter (settings font picker).

## 7.3 Key Android Integrations
- **Launcher registration:** AndroidManifest declares HOME and DEFAULT categories on HomeActivity. The singleTask launch mode prevents duplicate instances.
- **App querying:** Uses QUERY_ALL_PACKAGES permission (required on Android 11+) to discover all installed launcher activities.
- **Usage stats:** PACKAGE_USAGE_STATS is a special permission granted through system settings, not a runtime permission dialog.
- **Font management:** Uses Android system fonts via Typeface.create() with font family strings. No bundled font files needed — all five options are available on stock Android.

## 7.4 Pixel-Specific Advantages

Targeting Pixel specifically eliminates several categories of problems common in launcher development.
- No OEM launcher hijacking — Pixel respects the user’s default Home app selection persistently
- No aggressive battery optimization killing the launcher process in the background
- UsageStatsManager returns consistent, accurate data on stock Android
- QUERY_ALL_PACKAGES works as documented without OEM-specific quirks
- System font families (sans-serif, serif, monospace) render identically across all Pixel models
- Predictable Android update schedule — can test against beta releases early

# 8. Data and Storage

All data is stored locally on-device. There is no network communication, no analytics, no telemetry.
- **Favorites:** SharedPreferences file (minlauncher_favorites.xml). Serialized as delimited string: label::package::activity, separated by \|\|. Maximum 20 entries.
- **Settings:** SharedPreferences file (minlauncher_settings.xml). Stores selected_font, selected_theme, show_screen_time as primitive types.
- **Screen time:** Read-only from Android system UsageStatsManager. No local caching — queried fresh on each view.

# 9. Implementation Phases

|           |                                                                                                                                                                           |            |                                                                                      |
|-----------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------|--------------------------------------------------------------------------------------|
| **Phase** | **Scope**                                                                                                                                                                 | **Effort** | **Done When**                                                                        |
| Phase 1   | Project builds, installs on Pixel, and registers as home launcher. Home screen shows clock/date. App drawer lists all apps and launches them.                             | 1–2 hours  | Can press Home and see MinLauncher. Can open any app from the drawer.                |
| Phase 2   | Favorites management: add/remove/persist up to 20. Search filtering in app drawer. Gesture navigation (swipe up/right).                                                   | 2–3 hours  | Can pin 20 favorites, search apps, navigate by gesture.                              |
| Phase 3   | Screen time integration. Permission flow. Today/week toggle. Per-app breakdown with progress bars.                                                                        | 2–3 hours  | Screen time label on home screen is accurate. Detail view shows per-app stats.       |
| Phase 4   | Settings page: font picker (5 fonts with preview), theme picker (5 dark themes with preview), favorites management, about/reset. ThemeManager and PrefsManager utilities. | 3–4 hours  | Can change font and theme from settings. Changes apply instantly across all screens. |
| Phase 5   | Polish: BroadcastReceiver for install/uninstall, drag-to-reorder favorites, touch conflict resolution, keyboard handling, edge-to-edge display, animation tuning.         | 3–5 hours  | Can use as daily driver for 7 days without switching back to Pixel Launcher.         |

**Total estimated effort: 11–17 hours** of focused Claude Code sessions.

# 10. Success Criteria

Since this is a personal tool, success is measured by daily usability rather than metrics.
- **Daily driver test:** Use MinLauncher as the default home app for 7 consecutive days without switching back to Pixel Launcher.
- **Launch speed:** Home screen renders within 100ms of pressing the home button (perceptually instant).
- **Resource usage:** Under 30MB RAM in steady state. No background services. Zero network traffic.
- **Stability:** Zero crashes in 7-day daily use. Graceful handling of edge cases (uninstalled favorite apps, revoked permissions).
- **Personalization:** Can change font and theme within 3 taps from home screen. Changes are immediate and persist across reboots.

# 11. Risks and Mitigations

|                                                                       |                |                                                                                                                       |
|-----------------------------------------------------------------------|----------------|-----------------------------------------------------------------------------------------------------------------------|
| **Risk**                                                              | **Likelihood** | **Mitigation**                                                                                                        |
| Gesture detection conflicts with favorites list scroll on home screen | High           | Separate touch overlay layer; tune fling velocity thresholds on device; test with 20 favorites                        |
| 20 favorites overflows visible home screen area                       | High           | Make favorites list scrollable within a fixed-height container; show subtle scroll indicator                          |
| Theme changes cause jarring flash during activity transitions         | Medium         | Apply theme in onCreate before setContentView; use recreate() only when necessary; fade transitions                   |
| Font changes break layout spacing in clock/date area                  | Medium         | Test all 5 fonts on Pixel; use wrap_content and test with longest expected time string (e.g., 23:59)                  |
| Locked out of phone if launcher crashes on startup                    | Low            | Keep Pixel Launcher installed; ADB command to reset default launcher documented in README; wrap onCreate in try-catch |

# 12. Future Features Roadmap

These features are explicitly out of scope for the initial build. They are documented here as a prioritized roadmap for post-launch iteration, ordered by impact and feasibility.

## 12.1 App Blocking

**Priority: High** \| Effort: Medium (5–8 hours)

Set daily time limits per app. When the limit is reached, the app is blocked with a full-screen overlay explaining why and showing a "Use anyway" bypass with a configurable cooldown delay (e.g., 30 seconds of waiting before the bypass button appears).
- **Implementation:** Foreground service polling UsageStatsManager every 60 seconds. When a monitored app exceeds its limit, launch an overlay Activity with SYSTEM_ALERT_WINDOW permission. Store limits in SharedPreferences.
- **Complexity:** Requires SYSTEM_ALERT_WINDOW and optionally AccessibilityService for more reliable detection. The foreground service needs a persistent notification (Android requirement).
- **Settings integration:** New settings section: "App Limits" with per-app time picker (15m / 30m / 1h / 2h / Custom) and bypass cooldown duration.

## 12.2 Time Blocking / Focus Mode

**Priority: High** \| Effort: Medium–High (8–12 hours)

Schedule blocks of time where only whitelisted apps are accessible. All other apps are hidden from the drawer and blocked if launched via other means (e.g., notifications). Designed for deep work sessions and digital detox periods.
- **Core concept:** Define named profiles ("Work", "Sleep", "Weekend") each with an allowed app whitelist and a schedule (e.g., Work: Mon–Fri 9:00–17:00).
- **Manual activation:** Quick-start a focus session from the home screen (long-press date) with a duration picker. Apps outside the whitelist are hidden immediately.
- **Bypass:** Emergency bypass requires typing a randomized 6-digit code displayed on the block screen. This adds enough friction to prevent impulsive overrides while allowing genuine emergencies.
- **Implementation:** AlarmManager for scheduled triggers. AppDrawerActivity filters the app list based on active profile. Block overlay for non-whitelisted apps launched via notifications.

## 12.3 Hidden Apps

**Priority: Medium** \| Effort: Low (1–2 hours)

Permanently hide specific apps from the app drawer. Useful for pre-installed bloatware, system apps, or apps that should only be accessible via direct intent (e.g., settings sub-apps).
- Long-press option in app drawer: "Hide this app"
- Settings page lists hidden apps with an "unhide" toggle
- Hidden apps are still launchable via other apps (e.g., a browser opening Maps) — they are only hidden from the drawer listing

## 12.4 Notification Badges

**Priority: Medium** \| Effort: Medium (4–6 hours)

Show unread notification counts next to app names in the favorites list. Implemented as a small number or dot to the right of the app label, using the theme accent color.
- **Implementation:** Requires NotificationListenerService, which needs explicit user permission in system settings. The service runs in the background and maintains a count per package name.
- **Trade-off:** Notification badges reintroduce a visual trigger that can create anxiety and phone-checking habits. Consider making this opt-in with a strong default of OFF, or limiting to selected apps only.

## 12.5 Daily Usage Report

**Priority: Low** \| Effort: Medium (3–5 hours)

A daily summary notification at a configured time (default: 9 PM) showing total screen time, most-used app, and comparison to the 7-day average. Simple text notification, not a dashboard.
- Optional: Weekly summary with trend (up/down arrow and percentage change)
- No gamification — no streaks, no achievements, no social comparison

## 12.6 A–Z Fast Scroller

**Priority: Low** \| Effort: Low (2–3 hours)

A vertical letter index on the right edge of the app drawer. Touching or dragging along the index scrolls the app list to the corresponding letter section. Letters without apps are dimmed or hidden.

## 12.7 Grayscale App Icons Mode

**Priority: Low** \| Effort: Low (2–3 hours)

An optional mode that shows tiny grayscale app icons next to app names in the drawer. For users who find pure text-only too hard to scan quickly. Icons are desaturated and sized at 16dp to remain subordinate to the text.

## 12.8 Screen Time Widget

**Priority: Low** \| Effort: High (6–10 hours)

While MinLauncher doesn’t support widgets from other apps, it could offer its own minimal widget for users who want screen time visible on other launchers or on the lock screen. A 1x1 or 2x1 widget showing today’s total screen time.
