# Expense Tracker V2 — Delivery Roadmap

## Baseline Status

- **Architecture:** Multi-module Android Kotlin 2.4.21 + Gradle 9.9.4 + AGP 9.5.3 (built-in Kotlin) + Android SDK 37.2 + Jetpack Compose BOM `2026.12.00` (Material 3 `1.5.0`) + Room + Hilt `2.61` + Kotest `6.2.7` / MockK / Turbine / Robolectric (`androidx.compose.ui.test.junit4.v2`).
- **Verification baseline:** `./gradlew clean test --no-parallel --no-configuration-cache --offline` passes across all 27 JUnit XML suites (**189 tests passed**, 0 failed, 0 errors, 0 skipped; note AGP 9 runs Debug unit tests once per module instead of duplicating Debug+Release); `./gradlew assembleDebug --no-parallel --no-configuration-cache --offline` builds `app/build/outputs/apk/debug/app-debug.apk`.

---

## Stage 1: Performance & Stability for Add Expense and Main Screen (Completed)

- [x] **1.1 Dedicated SQL queries for titles/places + Room DB indices & Migration(1, 2)** (~1.5h)
  - Verify: `GetExpensesTitlesTest` (1/1), `GetExpensesPlacesTest` (1/1), `ExpenseDatabaseRepositoryTest` (2/2), `AppDatabaseMigrationsTest` (2/2), and Room KSP compilation (`AppDatabase_Impl` matches `MIGRATION_1_2`).
- [x] **1.2 Non-blocking Add form + parallel loading + thread-safe `BaseSpanProcessor`** (~1.5h)
  - Verify: `ExpenseFormViewModelImplTest` (30/30: immediate `isLoading = false` in Add mode, preserves user input during async load, concurrent fetch verification, Edit mode waits for `getExpense`), `BaseSpanProcessorTest` (4/4: atomic `getAndUpdate` depth & indentation).
- [x] **1.3 Fix coroutine leak on Main screen & eliminate redundant `filteredDailyExpenses` recomputation** (~1h)
  - Verify: `ExpenseListViewModelTest` (7/7: `Mutex`-guarded idempotent `OnInit`, blank search short-circuit, filtered totals, edit navigation) and `MutableStateFlowExtensionsTest` (1/1: atomic CAS `updateTransform`).
- [x] **1.4 Optimize `AutoCompleteOutlinedTextField` filtering, dropdown cap, and dismiss behavior** (~1h)
  - Verify: `AutoCompleteSuggestionsFilterTest` (8/8: empty when hidden/blank, case-insensitive non-exact filter, capped to max 6 preserving order).

### Stage 1 Final Verification
- **Full uncached test suite (`./gradlew test --rerun-tasks --offline`):** 24 JUnit XML suites, **130 tests passed**, 0 failed, 0 errors, 0 skipped (`common-kotlin`: 12, `common-ui`: 16 [Debug+Release], `database`: 8 [Debug+Release], `domain`: 8, `features:expense-form`: 60 [Debug+Release], `features:main`: 14 [Debug+Release], `telemetry`: 4, `useCases`: 8).
- **Build (`./gradlew assembleDebug --offline`):** `app/build/outputs/apk/debug/app-debug.apk` built cleanly.
- **Independent Verifiers:** `arch-reviewer` (`PASS`), `readability-reviewer` (`PASS`), `stage-qa-unit-tester` (`PASS`), `stage-qa-live-tester` (`PASS`).

---

## Stage 2: E2E Test Infrastructure & Core User Flows (Completed)

- [x] **2.1 In-memory Room `DatabaseHandle` factory + real SQLite DAO & `MIGRATION_1_2` integration tests** (~1.5h)
  - Verify: `ExpenseDaoSqliteIntegrationTest` (3/3 Debug + 3/3 Release: real SQLite v1->v2 migration + `PRAGMA index_list('expense')` verification, real `getDistinctTitles`/`getDistinctPlaces` frequency/recency SQL, isolated `DatabaseDI.createInMemory` handles).
- [x] **2.2 Shared `TestTags` contract & UI tagging across Main, Form, Categories, Statistics, and Common-UI** (~1h)
  - Verify: compiles across all feature modules, existing unit tests green.
- [x] **2.3 `:app` E2E test harness (Robolectric + Hilt `@TestInstallIn` + Compose UI Test + JUnit Vintage)** (~1h)
  - Verify: `MainActivity` launches under `HiltTestApplication` with isolated in-memory Room DB (`TestRepositoriesModule`) and `TestTelemetryInitializer`.
- [x] **2.4 Core End-to-End user flow tests (`ExpenseLifecycleE2ETest` & `CategoriesAndStatisticsE2ETest`)** (~2h)
  - Verify: `ExpenseLifecycleE2ETest` (5/5 Debug + 5/5 Release) & `CategoriesAndStatisticsE2ETest` (1/1 Debug + 1/1 Release) covering add/edit/delete expense + wallet balance, validation error, search filtering, real SQLite autocomplete ranking, and create category -> assign to expense -> verify on Main & Statistics.
- [x] **2.5 Bugfix surfaced by E2E: `ExpenseSummary.total` (`totalIncome - totalOutgo`)**
  - Verify: `ExpenseSummaryTest` (9/9: added `expenseSummary.total` assertion verifying outgo subtraction).

### Stage 2 Final Verification
- **Full uncached test suite (`./gradlew test --rerun-tasks --offline`):** 30 JUnit XML suites, **149 tests passed**, 0 failed, 0 errors, 0 skipped:
  - Unit tests: `common-kotlin` (12), `common-ui` (16 [Debug+Release]), `database` Kotest (8 [Debug+Release]), `domain` (9), `features:expense-form` (60 [Debug+Release]), `features:main` (14 [Debug+Release]), `telemetry` (4), `useCases` (8) = **131**
  - Real SQLite integration tests (`database` Robolectric): `ExpenseDaoSqliteIntegrationTest` (6 [Debug+Release]) = **6**
  - E2E Compose + Hilt + Room tests (`app` Robolectric): `ExpenseLifecycleE2ETest` (10 [Debug+Release]) + `CategoriesAndStatisticsE2ETest` (2 [Debug+Release]) = **12**
- **Build (`./gradlew assembleDebug --offline`):** `app/build/outputs/apk/debug/app-debug.apk` built cleanly (zero test dependencies/classes in `src/main` or APK).
- **Independent Verifiers:** `arch-reviewer` (`PASS`), `readability-reviewer` (`PASS`), `stage-qa-unit-tester` (`PASS`), `stage-qa-live-tester` (`PASS`).

---

## Stage 3: E2E Test Refactoring — Robot Pattern (Completed)

- [x] **3.1 Screen-specific UI Test Robots** (~1.5h)
  - Extract dedicated Robot classes (`MainScreenRobot`, `ExpenseFormRobot`, `CategorySettingsRobot`, `StatisticsRobot`) plus shared `@RobotDsl` base `ComposeRobot` under `app/src/test/java/com/example/expensetrackerv2/e2e/robots/` encapsulating all Compose UI interactions (clicks, text entry, drawer navigation, waits) and screen-level assertions, keeping `TestTags` encapsulated per screen inside the Robots.
  - Verify: `ComposeRobot`, `MainScreenRobot`, `ExpenseFormRobot`, `CategorySettingsRobot`, and `StatisticsRobot` compile cleanly and keep screen-specific `TestTags` encapsulated per Robot (`MainScreenRobot.addExpense` delegates form entry to `ExpenseFormRobot`).
- [x] **3.2 Refactor E2E suites to human-readable Robot DSL** (~1h)
  - Rewrite `ExpenseLifecycleE2ETest` and `CategoriesAndStatisticsE2ETest` using fluent Robot DSL calls (`mainScreen`, `expenseForm`, `categorySettings`, `statistics`) so each test reads cleanly as a concise user journey without raw Compose `onNodeWithTag` / `performClick` / `waitUntil` boilerplate or `TestTags` imports, and trim `E2ETestHarness.kt` to lifecycle rules only (`TestTelemetryInitializer`, `TestDatabaseRule`).
  - Verify: `ExpenseLifecycleE2ETest` (5/5 Debug + 5/5 Release) & `CategoriesAndStatisticsE2ETest` (1/1 Debug + 1/1 Release) pass with 0 `TestTags` references and 0 raw Compose node/action calls in the E2E test classes.

### Stage 3 Final Verification
- **Full uncached test suite (`./gradlew test --rerun-tasks --offline`):** 30 JUnit XML suites, **149 tests passed**, 0 failed, 0 errors, 0 skipped:
  - Unit tests: `common-kotlin` (12), `common-ui` (16 [Debug+Release]), `database` Kotest (8 [Debug+Release]), `domain` (9), `features:expense-form` (60 [Debug+Release]), `features:main` (14 [Debug+Release]), `telemetry` (4), `useCases` (8) = **131**
  - Real SQLite integration tests (`database` Robolectric): `ExpenseDaoSqliteIntegrationTest` (6 [Debug+Release]) = **6**
  - E2E Compose + Hilt + Room tests (`app` Robolectric): `ExpenseLifecycleE2ETest` (10 [Debug+Release]) + `CategoriesAndStatisticsE2ETest` (2 [Debug+Release]) = **12**
- **Build (`./gradlew assembleDebug --offline`):** `app/build/outputs/apk/debug/app-debug.apk` built cleanly (zero test/robot/JUnit/Robolectric classes in APK DEX; zero `src/main` modifications).
- **Independent Verifiers:** `stage-arch-reviewer` (`PASS`), `stage-readability-reviewer` (`PASS`), `stage-qa-unit-tester` (`PASS`), `stage-qa-live-tester` (`PASS`).

---

## Stage 4: Form Input Ergonomics (Completed)

- [x] **4.1 Natural decimal `CurrencyFormatter` (`.` / `,`, safe parsing, digit caps)** (~1.5h)
  - Added `sanitizeInput`, `parseOrNull`, and exception-safe `format` in `CurrencyFormatter`, supporting both `.` and `,` separators, leading dot/zero normalization, and 9-integer / 2-fractional digit caps.
  - Verify: `CurrencyFormatterTest` (41/41 passed: valid decimals, invalid/empty fallbacks, sanitization, `parseOrNull` edge cases).
- [x] **4.2 `ExpenseFormViewModel` ergonomics, optional category title, double-submit guard & safe error recovery** (~1.5h)
  - Added `priceInput`, `isSaving`, `onToggleType()`, `AtomicBoolean` double-submit guard, optional blank title fallback to selected category name with whitespace trimming, and `RouteAction.ShowSaveError` recovery on non-cancellation save errors.
  - Verify: `ExpenseFormViewModelImplTest` (49/49 Debug + 49/49 Release passed).
- [x] **4.3 Streamlined `ExpenseForm` UI (`Amount -> Title`, compact type toggle, collapsible `More details`)** (~1.5h)
  - Extended `ExpenseFormTextField` and `AutoCompleteOutlinedTextField` with `placeholder`, `keyboardActions`, and `focusRequester`; moved `Amount` first with initial focus and `ImeAction.Next` -> `Title` (`ImeAction.Done` submits), replaced wide `Switcher` with single-tap `FORM_TYPE_TOGGLE` chip (`Outgo` default), collapsed `CalendarDialogField` + `Place` + `Description` behind `FORM_DETAILS_TOGGLE` while keeping `Today`/`Yesterday` chips visible (auto-expanded in Edit mode when details exist), and added `isSaving` button progress indicator.
  - Verify: `ExpenseFormRobot`, `ExpenseLifecycleE2ETest` (7/7 Debug + 7/7 Release), `CategoriesAndStatisticsE2ETest` (2/2 Debug + 2/2 Release).
- [x] **4.4 Stage 4 E2E journeys for fast entry, toggles, details persistence, and category-as-title** (~1h)
  - Verify: `quickAddWithCommaDecimalAndKeyboardActions_savesExpenseWithoutTappingSubmit`, `togglingTransactionTypeAndExpandingDetails_persistsIncomeAndPlace` (including clearing Place in Edit mode without collapsing Details), and `selectingCategoryWithBlankTitle_usesCategoryNameAsExpenseTitle` (verified independently via Statistics breakdown).

### Stage 4 Final Verification
- **Full uncached test suite (`./gradlew test --rerun-tasks --no-parallel --no-configuration-cache --offline`):** 30 JUnit XML suites, **228 tests passed**, 0 failed, 0 errors, 0 skipped:
  - Unit tests: `common-kotlin` (47), `common-ui` (16 [Debug+Release]), `database` Kotest (8 [Debug+Release]), `domain` (9), `features:expense-form` (98 [Debug+Release]), `features:main` (14 [Debug+Release]), `telemetry` (4), `useCases` (8) = **204**
  - Real SQLite integration tests (`database` Robolectric): `ExpenseDaoSqliteIntegrationTest` (6 [Debug+Release]) = **6**
  - E2E Compose + Hilt + Room tests (`app` Robolectric): `ExpenseLifecycleE2ETest` (14 [Debug+Release]) + `CategoriesAndStatisticsE2ETest` (4 [Debug+Release]) = **18**
- **Build (`./gradlew assembleDebug --no-configuration-cache --offline`):** `app/build/outputs/apk/debug/app-debug.apk` built cleanly (verified Stage 4 classes/symbols in DEX and zero test/robot/JUnit/Robolectric classes packaged).
- **Independent Verifiers:** `stage-arch-reviewer` (`PASS`), `stage-readability-reviewer` (`PASS`), `stage-qa-unit-tester` (`PASS`), `stage-qa-live-tester` (`PASS`).

---

## Dependency & Toolchain Modernization (`8b81e38`, `85ff0b8`, `de40df8`, `6761857`) (Completed)

- [x] **Stage A–D Upgrades:** Upgraded to Compose BOM `2026.12.00` (Material3 `1.5.0`), Kotest `6.2.7`, Gradle `9.9.4`, AGP `9.5.3` (built-in Kotlin + non-transitive `R` + `junit-platform-launcher`), Hilt `2.61`, Kotlin `2.4.21`, Android SDK `37.2`, AndroidX Core `1.19.1`, Lifecycle `2.11.1`, Navigation `2.10.2`, Hilt Compose `1.4.0`, and migrated E2E suites to `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule` (`StandardTestDispatcher`).

---

## Stage 5: UX Refresh & Independent TDD Hardening (Commits `42a8e64`, `7f795c0`, `f890d92` + Review Fixes)

- [x] **5.1 Theme System, Settings Screen & Drawer-Free Navigation (`42a8e64`)**
  - Implemented `Warm Paper`, `Fintech Slate`, and `Material You (Dynamic)` color schemes with high-contrast semantic `income`/`expense` tokens (`ExpenseTrackerTheme.colors`), `AppTypography` with tabular figures (`tnum`), `enableEdgeToEdge()`, synchronous `SharedPreferencesThemeRepository`, `:features:settings` module, and simplified bottom bar (`Search`, `Statistics`, `Settings` + `+`).
- [x] **5.2 Main Balance Header & Daily-Grouped Transaction List (`7f795c0`)**
  - Added clickable wallet balance header with income/expense breakdown, relative date formatting (`Today`, `Yesterday`, `EEE, d MMM`, `d MMM yyyy`), hidden zero daily totals, and daily-grouped `Surface` transaction cards.
- [x] **5.3 Statistics, Categories & Expense Form Polish (`f890d92`)**
  - Collapsed `From`/`To` fields behind `Custom` preset chip with clickable date-range caption and semantic net balance color; added empty state, redesigned `CategoryCard`, and dynamic `New category` / `Edit category` (`Save`) dialog; unified `ExpenseForm` surface borders and currency-neutral `Icons.Default.Payments`.
- [x] **5.4 TDD Hardening Pass (Review Findings Fixed)**
  - Typed `DailyExpense` totals as `Price` (eliminating string parsing), keyed `stickyHeader`, fixed `DYNAMIC` preview swatches to resolve system dynamic colors, added `CategoryDialogForm` blank-name validation UI error + `CategorySettingsViewModel` main-thread `MutableState` & double-submit/delete `AtomicBoolean` guards, clamped inverted Statistics custom date ranges with injectable `todayProvider`, removed unused resources/imports, and added unit + E2E tests (`SharedPreferencesThemeRepositoryTest`, `MainViewModelTest`, expanded `SettingsViewModelTest`, `ExpenseListViewModelTest`, `ExpenseListViewStateMapperTest`, `ExpensesStatisticsViewModelTest`, `CategorySettingsViewModelTest`, `CategoriesAndStatisticsE2ETest`).

### Stage 5 Verification
- **Full uncached test suite (`./gradlew clean test --no-parallel --no-configuration-cache --offline`):** 27 JUnit XML suites, **189 tests passed**, 0 failed, 0 errors, 0 skipped:
  - Unit tests: `common-kotlin` (47), `common-ui` (8), `database` Kotest (4), `domain` (9), `features:category-settings` (11), `features:expense-form` (49), `features:expense-statistics` (10), `features:main` (20), `features:settings` (6), `useCases` (8) = **172**
  - Real SQLite integration tests (`database` Robolectric): `ExpenseDaoSqliteIntegrationTest` = **3**
  - Robolectric unit & E2E Compose + Hilt + Room tests (`app`): `SharedPreferencesThemeRepositoryTest` (3) + `ExpenseLifecycleE2ETest` (7) + `CategoriesAndStatisticsE2ETest` (4) = **14**
- **Build (`./gradlew assembleDebug --no-parallel --no-configuration-cache --offline`):** `app/build/outputs/apk/debug/app-debug.apk` built cleanly (`22M`; binary manifest + 31,690 DEX `class_defs` verified).
- **Independent Verifiers:** `arch-reviewer` (`PASS`), `readability-reviewer` (`PASS`), `qa-unit-verifier` (`PASS`), `qa-live-verifier` (`PASS`).

---

## Deferred Stages (Out of Scope — Start Only After Explicit Approval)

### Stage 6: Smart UX Accelerators
- Smart Auto-fill of category/place from title history, 1-tap Quick Presets, and Save & Add Another action.
