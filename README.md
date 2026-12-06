# Expense Tracker (Android)

A **100% offline, private, and ad-free** personal expense tracker built for Android using **Kotlin, Jetpack Compose, Material 3, Room, and DataStore**. Designed with a clean MVVM architecture, exact integer money arithmetic (stored in paise), Indian Rupee (`₹`) digit grouping, smooth Compose Canvas charts, and zero network permissions.

## Features

- **100% Offline & Private**: No `INTERNET` permission, no accounts, no ads, and no telemetry. All data stays on your device.
- **Home Dashboard & Smart Budget Tracking**:
  - Indigo-to-violet gradient summary card with animated monthly count-up and slim budget progress bar (Green < 80%, Amber at 80%+, Red when exceeded).
  - One-time monthly local notification when spending crosses your monthly budget (Android 13+ runtime permission supported).
  - Expenses grouped by day (`Today`, `Yesterday`, formatted date) with sticky day headers and daily totals.
  - Swipe left to delete with growing trash indicator, haptic feedback, and an **Undo** snackbar.
  - Search by note or category, plus quick filters (`All`, `Today`, `This week`, `This month`, Category, and custom Date Range).
- **Fast Add / Edit Expense Flow**:
  - Custom rounded on-screen numeric keypad with haptic feedback (no system keyboard popup for amounts).
  - 8 seeded default categories (`Food`, `Travel`, `Bills`, `Shopping`, `Health`, `Entertainment`, `Education`, `Other`) with consistent Material Rounded icons & colors, plus unlimited custom categories.
  - Quick date chips (`Today`, `Yesterday`, `Pick date`) and animated save checkmark confirmation.
- **Interactive Spending Insights (Stats)**:
  - Month selector with smooth crossfade transitions.
  - Interactive Compose Canvas **Donut Chart** with sweep animation and tap-to-inspect slices.
  - **Top 3 Categories** highlights and category legend with animated percentage bars.
  - **Daily Spending Bar Chart** with tap-to-inspect daily totals.
- **Settings & Data Portability**:
  - Configurable monthly budget and currency symbol (defaults to `₹` with Indian digit grouping `₹1,23,456.00`).
  - Theme selector (`System`, `Light`, true dark `Dark`) plus Android 12+ **Dynamic Color** opt-in.
  - Export all expenses to **CSV** via the Android Storage Access Framework (no storage permissions required) and share immediately via the Android Share Sheet.
  - Confirmed **Delete All Data** option.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material Design 3, Edge-to-Edge, Bundled Local Fonts (`Inter` & `Poppins`)
- **Navigation**: Navigation Compose (type-safe `@Serializable` routes) + Android 12+ SplashScreen API
- **Architecture**: MVVM + Repository Pattern + Clean Manual DI (`AppContainer`)
- **Local Storage**: Room (KSP) + Preferences DataStore
- **Dates**: `java.time` with Core Library Desugaring (`minSdk 24`)
- **Charts**: Custom Compose `Canvas` (zero third-party chart bloat)
- **Testing**: JUnit 4, Kotlin Coroutines Test, Robolectric (in-memory Room DAO tests)
## Screenshots
| Home | Add Expense | Stats |
|------|-------------|-------|
| ![Home](screenshots/home.png) | ![Add](screenshots/add.png) | ![Stats](screenshots/stats.png) |

## How to Run

1. Clone this repository and open it in **Android Studio** (Ladybug or newer).
2. Let Gradle sync (JDK 11+ recommended).
3. Run the app on an emulator or Android device (`minSdk 24+`).
4. **Performance Tip**: Always test the **`release` build variant** on a physical device to experience true 60 fps Compose performance, as debug builds include Compose live-inspection overhead.
5. Run unit and Room DAO tests from the terminal:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

## Roadmap

- [ ] Recurring expenses & monthly subscription reminders
- [ ] Category-specific monthly sub-budgets
- [ ] CSV import / encrypted local JSON backup restore
- [ ] Home screen quick-add Glance widget
- [ ] Multi-currency expense conversion history
