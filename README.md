# PocketWise

A clean, offline-first personal daily expense & monthly budget tracker for Android, built with Kotlin and Jetpack Compose in natural Arabic with full RTL layout support.

---

## نبذة سريعة (العربية)

**PocketWise** هو تطبيق أندرويد شخصي لتتبع المصروفات اليومية وإدارة الميزانية الشهرية يعمل **بدون إنترنت بالكامل** . يتيح لك تسجيل وتعديل المصروفات بالجنيه المصري (`ج.م`) مع التحقق الفوري من المدخلات، البحث والتصفية حسب الفئة، استعراض تحليلات الإنفاق عبر مخطط دائري تفاعلي، ومشاركة ملخصك الشهري بضغطة زر — مع حفظ جميع البيانات محليًا على جهازك باستخدام **Preferences DataStore**.

---

## Features

- **Home Dashboard (`الرئيسية`)** — Time-of-day greeting, monthly budget summary card with animated progress bar and 85%+ / over-budget warning banner, top spending categories highlight, recent 5 expenses, and quick `+` FAB.
- **Add & Edit Expenses (`إضافة / تعديل مصروف`)** — Amount input in EGP (`ج.م`) with LTR-safe Western digits (`0-9`), title, 7 color-coded categories (`طعام`, `مواصلات`, `فواتير`, `دراسة`, `تسوق`, `ترفيه`, `أخرى`), quick date chips (`اليوم`, `أمس`, `اختر تاريخًا` via `DatePickerDialog`), optional note, and inline form validation.
- **Expense History (`السجل`)** — Full `LazyColumn` list with live search (title, note, or category), horizontal category filter chips, tap-to-edit, delete confirmation `AlertDialog`, and empty state view.
- **Spending Analytics (`التحليلات`)** — Total spent, transaction count & average, highest spending category card, animated custom Jetpack Compose `Canvas` donut chart with wrapping RTL legend, category breakdown with percentages and progress bars, and **Share Monthly Summary** via Android `Intent.ACTION_SEND`.
- **Settings (`الإعدادات`)** — Persisted Light & Dark Mode switch, validated monthly budget editor dialog, reset demo data (7 realistic Arabic EGP sample expenses seeded only on first launch), clear all expenses with confirmation dialog, and app info card.

---

## Screenshots

| Home (`الرئيسية`) | History (`السجل`) | Analytics (`التحليلات`) |
| :---: | :---: | :---: |
| ![Home](docs/screenshots/home.png) | ![History](docs/screenshots/History.png) | ![Analytics](docs/screenshots/analytics.png) |

| Add & Validation | Delete Confirmation | Settings (Dark Mode) |
| :---: | :---: | :---: |
| ![Add Expense Validation](docs/screenshots/add-validation.png) | ![Delete Dialog](docs/screenshots/delete-dialog.png) | ![Settings Dark](docs/screenshots/settings-dark.png) |

---

## Tech Stack

- **Language:** Kotlin
- **UI & Theme:** Jetpack Compose, Material 3 (Light & Dark fintech theme), Full RTL Arabic UI (`LayoutDirection.Rtl` + LTR-safe numeric & currency formatting)
- **Architecture:** MVVM with `PocketWiseViewModel` & `StateFlow<AppUiState>`
- **Navigation:** Jetpack Navigation Compose (4-tab bottom navigation bar + Add/Edit routes)
- **Persistence:** Offline-first Jetpack Preferences DataStore + `org.json` serialization (zero annotation processors or external DB plugins)
- **Async:** Kotlin Coroutines & Flow
- **Graphics & Platform:** Custom Compose `Canvas` Donut Chart, Material 3 Dialogs, Android `DatePickerDialog`, and `Intent.ACTION_SEND` share sheet

---

## Project Structure

```text
app/src/main/java/com/example/pocketwise/
├── MainActivity.kt
├── model/          # Expense, ExpenseCategory, AppUiState, FormatUtils
├── data/           # ExpenseDataStore (Preferences DataStore + org.json)
├── viewmodel/      # PocketWiseViewModel (StateFlow + summary builder)
├── navigation/     # AppNavigation (NavHost, 4-tab NavigationBar, FAB, Snackbar)
└── ui/
    ├── theme/      # Color, Type, Theme (Light & Dark Material 3)
    ├── components/ # BudgetSummaryCard, ExpenseItemCard, CategoryChip, Dialogs, EmptyStateView
    └── screens/    # HomeScreen, AddEditExpenseScreen, HistoryScreen, AnalyticsScreen, SettingsScreen
```

---

## How to Open & Run

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   ```
2. Open the root folder in **Android Studio** (allow Gradle to sync automatically).
3. Select an Android emulator or physical device (**Android 7.0 / API 24+**).
4. Click **Run** (`Shift + F10`) or build a debug APK from the terminal:
   ```bash
   # Windows
   .\gradlew.bat assembleDebug

   # macOS / Linux
   ./gradlew assembleDebug
   ```
