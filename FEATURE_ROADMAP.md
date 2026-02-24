# MinLauncher Feature Roadmap

> Cloning the Minimalist Phone experience — digital wellbeing, intentional phone use, and clean design.

## Completed Phases (1-5)

- **Phase 1**: Core Launcher — clock, date, app drawer, search
- **Phase 2**: Favorites + Navigation — favorites CRUD, gestures, animations
- **Phase 3**: Screen Time — usage stats, today/week toggle, per-app breakdown
- **Phase 4**: Settings + Theming — 5 fonts, 5 themes, live application
- **Phase 5**: Polish — drag reorder, broadcast receivers, edge-to-edge, error handling

## Phase 6: Bug Fixes & UX Improvements (DONE)

- [x] Fix swipe up → expand notifications (was opening drawer)
- [x] Fix swipe right → open app drawer (was opening usage stats)
- [x] Clock tap opens system Clock app
- [x] Background color applied to root layouts (not just status/nav bars)
- [x] Remove hardcoded fontFamily from all XMLs (code-only typeface)
- [x] Settings gear icon next to search in app drawer (replaces bottom text link)
- [x] Alphabetic A-Z side letter bar in app drawer for fast scrolling

## Phase 7: Digital Wellbeing

Core features that make Minimalist Phone powerful for reducing screen time.

### App Blocker
- Block specific apps for a configurable duration (30min, 1h, 2h, 4h, until tomorrow)
- Blocked apps show a "blocked" overlay when launched instead of opening
- Quick-block from app drawer long-press menu
- Blocked apps list in Settings

### App Timer / Daily Limits
- Set daily time limits per app (e.g., Instagram: 30min/day)
- In-app time reminder: toast/overlay warning when approaching limit
- Auto-block when daily limit exceeded
- Reset at midnight
- Configurable reminder thresholds (50%, 75%, 90% of limit)

### Focus Mode / Blocking Schedules
- Create named schedules (e.g., "Work Hours", "Sleep", "Study")
- Define allowed apps per schedule (whitelist approach)
- Time-based activation (e.g., Mon-Fri 9am-5pm)
- Quick-toggle from home screen (long-press date)
- Emergency bypass with cooldown timer

### Mindful Launch Delay
- Configurable delay (3s, 5s, 10s) before opening selected "distracting" apps
- Shows breathing animation / "Do you really need this?" prompt
- User can cancel during delay to go back
- Per-app configuration in Settings

## Phase 8: App Organization & Customization

Features for better app management and personalization.

### App Categories / Folders
- Auto-categorize apps (Social, Work, Productivity, Entertainment, Utilities, Games, Health)
- Manual category assignment from long-press menu
- Drawer view toggle: alphabetical list vs. category view
- Category headers in list mode
- Tap category header to collapse/expand

### Rename Apps
- Custom display names for any app (e.g., "Chrome" → "Browser")
- Edit from long-press menu in app drawer
- Reset to original name option
- Persisted in SharedPreferences

### Hide Apps
- Hide apps from drawer (still installed, just not visible)
- Toggle visibility from long-press menu
- Hidden apps accessible from Settings > Hidden Apps
- Prevents accidental access to distracting apps

### App Sorting Options
- Sort by: Alphabetical (default), Most Used, Recently Installed, Recently Used
- Sort preference persisted in Settings
- Quick-toggle sort from app drawer header

## Phase 9: Notification Management

Control the notification noise.

### Notification Filter
- Per-app notification blocking (suppress without system DND)
- NotificationListenerService to intercept and filter
- Whitelist mode: only allow notifications from selected apps
- Blacklist mode: block notifications from selected apps
- Quick-toggle from app long-press menu

### Notification Batching
- Batch non-urgent notifications and deliver at set intervals (every 30min, 1h, 2h)
- Immediate delivery for selected priority apps (Phone, Messages)
- Notification summary view with batched count
- Schedule quiet hours (no batched delivery either)

## Phase 10: Visual & UX Enhancements

Polish the visual experience to match Minimalist Phone's aesthetic.

### Grayscale / Monochrome Mode
- Toggle full-screen grayscale via accessibility service
- Per-app grayscale (social media in B&W, productivity in color)
- Schedule grayscale (e.g., after 9pm)
- Quick-toggle from Settings or home gesture

### Custom Font Size
- Font size slider in Settings (Small, Medium, Large, Extra Large)
- Scales all text proportionally across all screens
- Accessibility-friendly sizing

### More Themes
- Light themes (Pure White, Soft Gray, Cream)
- Warm themes (Amber, Sunset, Terracotta)
- Custom color picker for background, accent, text
- AMOLED optimization indicator for dark themes

### Home Screen Customization
- Configurable clock format (12h/24h)
- Clock position (top/center/bottom)
- Show/hide date
- Show/hide battery percentage
- Minimal weather widget (temperature + icon)

## Phase 11: Advanced Features

Power-user features for the full digital wellbeing experience.

### Daily Screen Time Goals
- Set daily screen time target (e.g., < 2 hours)
- Progress indicator on home screen
- Daily achievement notification
- Streak tracking (consecutive days meeting goal)

### Weekly Reports
- Screen time trends graph (7-day bar chart)
- Most used apps ranking with change indicators
- Average daily screen time
- Pickups count (how many times phone unlocked)
- Improvement suggestions based on patterns

### Double-Tap to Lock
- Double-tap empty area on home screen to lock device
- Uses DeviceAdminReceiver for screen lock
- Toggle in Settings

### Swipe Gestures Expansion
- Swipe left on home → quick notes or calendar
- Swipe down on home → expand notifications (already done)
- Customizable gesture actions in Settings

### Backup & Restore
- Export all settings, favorites, categories, schedules to JSON file
- Import from backup file
- Auto-backup option (daily to local storage)

### Boot Auto-Start
- BroadcastReceiver for BOOT_COMPLETED
- Auto-set as default launcher option
- Persist launcher preference across reboots

## Priority Order

| Priority | Phase | Effort | Impact |
|----------|-------|--------|--------|
| 1 | Phase 7: Digital Wellbeing | High | Very High |
| 2 | Phase 8: App Organization | Medium | High |
| 3 | Phase 10: Visual Enhancements | Medium | High |
| 4 | Phase 9: Notification Mgmt | High | Medium |
| 5 | Phase 11: Advanced Features | Medium | Medium |

## Technical Notes

- **App Blocker/Timer**: Use `UsageStatsManager` + `AccessibilityService` or overlay window
- **Notification Filter**: Requires `NotificationListenerService` (runtime permission)
- **Grayscale**: Uses `AccessibilityService` to apply color matrix
- **Screen Lock**: Requires `DeviceAdminReceiver`
- **Boot Start**: Requires `RECEIVE_BOOT_COMPLETED` permission
- **Overlays**: Requires `SYSTEM_ALERT_WINDOW` permission for block screens
