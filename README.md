# Expense Tracker V2

Simple Expense Tracker Android application for managing your expenses and incomes.

## Technologies / Libraries

* Kotlin 2.4.21
* Jetpack Compose (Material Design 3 + Compose BOM 2026.12.00)
* Coroutines & Flow
* Room Database
* Hilt
* Timber
* Kotest
* MockK & Turbine
* Robolectric & Compose UI Test (`junit4.v2`)

## Architecture
- Clean Architecture
  - Domain (Entities, Value Objects)
  - Use Cases
  - Repository
  - Presentation (ViewModels, UI)
- Feature Modules
  - Main
  - Add/Edit Expense
  - Statistics
  - Settings
  - Category Settings
- MVVM architecture
- Single Activity (`enableEdgeToEdge`)
- Multi-module
- Inversion of Control (IoC)

## Installation

Download:

```
$ git clone https://github.com/pploszczyca/Expense_Tracker_V2.git
```

And open the project in Android Studio (AGP 9.5.3 / Gradle 9.9.4 / Android SDK 37.2).

## Workflows
The project uses GitHub Actions to automate the CI/CD process. The workflows are defined in the `.github/workflows` directory.
For now, the project has the following workflows:
- `build_debug_applications.yml` - builds the debug version of the application.
- `build_release_applications.yml` - builds the release version of the application.
- `run_tests.yml` - runs the tests.

## Features

- [X] Saving expenses/incomes with streamlined quick-entry form,
- [X] Editing/Deleting expenses/incomes,
- [X] Wallet balance header with income/expense summary and daily-grouped transaction list,
- [X] Statistics with date range presets (`This Month`, `Last 7 Days`, `This Year`, `All Time`, `Custom`) and category breakdown,
- [X] Search specific expense,
- [X] Customizable appearance in Settings (`Warm Paper`, `Fintech Slate`, `Material You` palettes + `System` / `Light` / `Dark` theme mode),
- [X] Managing categories for expenses/incomes (accessible from Settings).
