# Expense Tracker V2 — Delivery Roadmap

## Baseline Status

- **Architecture:** Multi-module Android Kotlin 2.3 (`-Xcontext-parameters`) + Jetpack Compose + Material 3 + Room + Hilt + OpenTelemetry + Kotest / MockK / Turbine.
- **Verification baseline:** `./gradlew test --offline` passes across existing unit test suites; CI workflows run `./gradlew test` and `./gradlew assembleDebug`.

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

## Deferred Stages (Out of Scope for Stage 1 — Start Only After Explicit Approval)

### Stage 2: Form Input Ergonomics
- Natural decimal price input (`.` and `,`, safe `CurrencyFormatter` handling), initial focus on Amount, `KeyboardActions` (`Next` / `Done`), double-submit guard (`isSaving`), optional collapsible Details section / optional title when category is selected.

### Stage 3: Smart UX Accelerators
- Smart Auto-fill of category/place from title history, 1-tap Quick Presets, and Save & Add Another action.
