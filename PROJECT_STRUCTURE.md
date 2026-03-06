# Smart Notification Center - Android Project Structure

## Project Overview
A complete Kotlin Android application with Jetpack Compose featuring 6 screens for comprehensive notification management.

## Architecture
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture Pattern**: MVVM (Model-View-ViewModel)
- **State Management**: StateFlow
- **Design System**: Material Design 3
- **Theme**: Dark theme with Red accent (#FF0000)

## Directory Structure

```
SmartNotification/
├── app/
│   ├── build.gradle.kts              # App-level build configuration
│   └── src/main/
│       ├── AndroidManifest.xml       # App manifest
│       ├── java/com/smartnotification/
│       │   ├── MainActivity.kt       # Main entry with navigation
│       │   ├── data/
│       │   │   ├── model/
│       │   │   │   └── Notification.kt           # Data models
│       │   │   └── repository/
│       │   │       └── NotificationRepository.kt # Data repository
│       │   ├── ui/
│       │   │   ├── components/
│       │   │   │   ├── CommonComponents.kt       # Shared UI components
│       │   │   │   └── FlowRow.kt                # Custom layout
│       │   │   ├── screens/
│       │   │   │   ├── DashboardScreen.kt        # Screen 1: Dashboard
│       │   │   │   ├── CreateNotificationScreen.kt # Screen 2: Create
│       │   │   │   ├── ScheduleScreen.kt         # Screen 3: Schedule
│       │   │   │   ├── HistoryScreen.kt          # Screen 4: History
│       │   │   │   ├── PrioritySettingsScreen.kt # Screen 5: Priority
│       │   │   │   └── SettingsScreen.kt         # Screen 6: Settings
│       │   │   └── theme/
│       │   │       ├── Color.kt      # Theme colors
│       │   │       ├── Theme.kt      # App theme
│       │   │       └── Type.kt       # Typography
│       │   └── viewmodel/
│       │       ├── DashboardViewModel.kt
│       │       ├── CreateNotificationViewModel.kt
│       │       ├── ScheduleViewModel.kt
│       │       ├── HistoryViewModel.kt
│       │       ├── PrioritySettingsViewModel.kt
│       │       └── SettingsViewModel.kt
│       └── res/
│           ├── anim/                 # Animation resources
│           │   ├── fade_in.xml
│           │   ├── fade_out.xml
│           │   ├── slide_in_left.xml
│           │   ├── slide_in_right.xml
│           │   ├── slide_out_left.xml
│           │   └── slide_out_right.xml
│           ├── drawable/             # Drawable resources
│           │   ├── bg_*.xml          # Background shapes (35 files)
│           │   └── ic_launcher_*.xml # Launcher icons
│           ├── mipmap-anydpi-v26/    # Adaptive icons
│           │   ├── ic_launcher.xml
│           │   └── ic_launcher_round.xml
│           ├── values/               # Value resources
│           │   ├── colors.xml        # Color definitions
│           │   ├── dimens.xml        # Dimension values
│           │   ├── strings.xml       # String resources
│           │   ├── styles.xml        # Style definitions
│           │   └── themes.xml        # Theme definitions
│           ├── values-night/         # Night mode resources
│           │   ├── colors.xml
│           │   └── themes.xml
│           └── xml/                  # XML configurations
│               ├── backup_rules.xml
│               └── data_extraction_rules.xml
├── gradle/
│   └── libs.versions.toml           # Version catalog
├── build.gradle.kts                 # Project-level build
└── settings.gradle.kts              # Project settings
```

## Screens (6 Total)

### 1. Notification Dashboard
- Stats cards (Total, Unread, Scheduled, Priority)
- Filter chips (All, Unread, Scheduled, Priority)
- Notification list with priority indicators
- Quick actions (Mark read, Dismiss)

### 2. Create Notification
- 4-step wizard (Content → Scheduling → Priority → Review)
- Step indicator with progress
- Form validation
- Preview before submission

### 3. Schedule Manager
- Three view modes: Calendar, List, Timeline
- Month navigation
- Day selection with notification count
- Visual timeline with connected events

### 4. Notification History
- Search functionality
- Date range filter
- App filter with multi-select
- Bulk actions (Delete, Export)
- Grouped by date

### 5. Priority Settings
- Priority pyramid visualization
- 4 levels: Critical, High, Medium, Low
- Sound selection per priority
- LED color configuration
- Vibration patterns
- Override DND settings

### 6. App Settings
- 5 sections: General, Notifications, Appearance, Account, Privacy
- Smart Grouping toggle
- Quiet Hours configuration
- Theme selection (Dark/Light/System)
- Accent color picker
- Account management
- Privacy controls

## XML Resources Created (50+ files)

### Drawable Backgrounds (35 files)
- `bg_button_primary.xml` / `bg_button_secondary.xml`
- `bg_input_field.xml` / `bg_rounded_card.xml`
- `bg_gradient_card.xml` / `bg_danger_zone.xml`
- `bg_notification_read.xml` / `bg_notification_unread.xml`
- `bg_filter_chip_selected.xml` / `bg_filter_chip_unselected.xml`
- `bg_sidebar_item_selected.xml`
- `bg_step_indicator.xml` / `bg_step_completed.xml`
- `bg_stat_card_*.xml` (4 files: total, unread, scheduled, priority)
- `bg_priority_*.xml` (4 files: critical, high, medium, low)
- `bg_priority_indicator.xml`
- `bg_calendar_day.xml` / `bg_calendar_day_selected.xml` / `bg_calendar_day_today.xml`
- `bg_timeline_dot.xml` / `bg_timeline_line.xml`
- `bg_badge_red.xml` / `bg_circle_red.xml`
- `bg_accent_color_selected.xml`
- Launcher icons: `ic_launcher_background.xml` / `ic_launcher_foreground.xml`

### Animation Resources (6 files)
- `fade_in.xml` / `fade_out.xml`
- `slide_in_left.xml` / `slide_in_right.xml`
- `slide_out_left.xml` / `slide_out_right.xml`

### Value Resources
- `colors.xml` - 25+ color definitions
- `dimens.xml` - 50+ dimension values
- `strings.xml` - 100+ string resources
- `styles.xml` - 15+ style definitions
- `themes.xml` - Day/night themes

## Key Features
- Dark theme with Red (#FF0000) accent
- Material Design 3 components
- Responsive sidebar navigation
- Smooth animated transitions
- Priority-based visual indicators
- Comprehensive settings management

## Build Requirements
- Android Studio Hedgehog or later
- Kotlin 1.9+
- Compose BOM 2024.02.00+
- minSdk: 24
- targetSdk: 34

## How to Run
1. Open project in Android Studio
2. Sync Gradle files
3. Run on emulator or device (API 24+)
