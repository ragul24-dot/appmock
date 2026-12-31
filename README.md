# RainWater Calculator (`appmock`)

> **Platform:** Android & Web (Flutter)  
> **Package Name:** `rainwater_calculator`  
> **Application ID:** `com.example.rainwater_calculator`  
> **Version:** `1.0.0+1`  
> **Status:** Starter App Shell (Scaffolded — Feature Modules Planned)  
> **Repository:** https://github.com/ragul24-dot/appmock.git

---

## 1. Project Metadata

| Field | Value |
|---|---|
| **Project Name** | RainWater Calculator |
| **Repository** | `ragul24-dot/appmock` (`https://github.com/ragul24-dot/appmock.git`) |
| **Flutter Package** | `rainwater_calculator` (`publish_to: 'none'`) |
| **Android Namespace / App ID** | `com.example.rainwater_calculator` |
| **Version / Build** | `1.0.0+1` (`versionName`: `1.0.0`, `versionCode`: `1`) |
| **Target Platforms** | Android, Web (PWA-ready manifest) |
| **Primary Language / SDK** | Dart (`^3.14.3`) / Flutter |
| **Design System** | Material 3 (`material_ui: ^1.14.0`, light & dark themes) |
| **Local Persistence Dependency** | `shared_preferences: ^2.5.3` (declared; not yet wired into Dart code) |
| **Author / Git Identity** | `ragul24-dot` (`ragul.26j24@kprcas.ac.in`) |
| **Current Development State** | Initial documentation committed in `appmock`; Flutter source currently resides locally in `greatest/Source-Code` as a scaffolded app shell |
| **Last Updated** | 2026-12-31 |

---

## 2. Overview

**RainWater Calculator** is an offline-first Flutter application designed to help households estimate rooftop rainwater harvesting potential and plan appropriate water storage tank capacities.

The application uses a clean Material 3 interface with adaptive light and dark themes and a four-tab bottom navigation structure (**Home**, **Calculate**, **History**, and **Guide**). It is built to run fully offline on Android devices and modern web browsers without requiring user accounts, remote servers, or continuous internet connectivity.

> **Current repository note:** This repository (`appmock`) currently hosts the project documentation (`README.md`). The Flutter starter code documented below reflects the inspected local project (`Source-Code/`), which currently implements the navigation shell, theme, dashboard hero card, and placeholder screens ready for feature development.

---

## 3. Objectives

1. **Simplify rainwater estimation:** Enable homeowners and students to compute potential rooftop rainwater yield using straightforward inputs (roof area, rainfall depth, and runoff coefficient).
2. **Recommend practical storage:** Translate estimated collection volumes into actionable water storage tank sizing guidance.
3. **Track saved scenarios offline:** Persist past calculations locally on-device so users can revisit and compare roof/rainfall configurations without internet access.
4. **Educate on harvesting best practices:** Provide an accessible in-app guide covering rooftop filtration, first-flush diverters, tank maintenance, and conservation practices.
5. **Deliver a clean cross-platform build:** Maintain a modular, lint-clean Flutter codebase supporting Android APK/AAB release builds and quick Web previews.

---

## 4. End-Users and Capabilities

| End-User Persona | Primary Need | Capabilities (Current & Planned) |
|---|---|---|
| **Homeowners & Residents** | Estimate water savings from rooftop harvesting | Navigate dashboard CTA (**Current**); enter roof area/rainfall to compute harvestable liters & tank recommendations (**Planned**) |
| **Eco-Conscious Planners & Students** | Compare scenarios and learn harvesting fundamentals | Browse light/dark accessible Material 3 shell (**Current**); review saved calculation history & educational harvesting guide (**Planned**) |
| **Civil / Facility Technicians** | Quick field estimates with zero signal | Run completely offline with no login required (**Current design**); inspect stored local history without server sync (**Planned**) |

---

## 5. Implemented Features

To keep documentation strictly accurate, features are grouped by actual implementation status:

### Currently Implemented (in `Source-Code/`)
- **Material 3 App Shell (`lib/app.dart`, `lib/main.dart`):** `RainWaterApp` root widget with `IndexedStack` state preservation across four tabs and `debugShowCheckedModeBanner: false`.
- **Adaptive Light & Dark Theme (`lib/theme/app_theme.dart`):** `AppTheme.light` and `AppTheme.dark` seeded from teal `#177B86`, custom scaffold backgrounds (`#F5F9F8` light / `#101718` dark), and rounded `CardThemeData` (`borderRadius: 20`), respecting `ThemeMode.system`.
- **Bottom Navigation Bar:** Four `NavigationDestination` items (`Home`, `Calculate`, `History`, `Guide`) with outlined/filled Material icons.
- **Dashboard Hero Card (`lib/screens/dashboard_screen.dart`):** Header (`RainWater` / `Collection planner`), primary-to-tertiary gradient banner (`READY TO PLAN?` / `Estimate your rainwater potential`), and `Start calculation` `FilledButton.icon` that navigates directly to the **Calculate** tab.
- **Web App Manifest (`web/manifest.json`):** Standalone PWA metadata with portrait-primary orientation and 192/512 normal and maskable icons.
- **Smoke Widget Test (`test/widget_test.dart`):** Verifies the app shell renders `RainWater`, `Calculate`, `History`, and `Guide`.
- **Modular Folder Skeleton:** Pre-created `lib/core/`, `lib/models/`, `lib/providers/`, `lib/routes/`, `lib/services/`, `lib/utils/`, and `lib/widgets/` directories (currently `.gitkeep` placeholders).

### Scaffolded / Placeholder Screens (UI Stubs Only)
- **Calculator Screen (`lib/screens/calculator_screen.dart`):** Renders `AppBar` title `Rainwater calculator` and placeholder body `Calculator`.
- **History Screen (`lib/screens/history_screen.dart`):** Renders `AppBar` title `History` and placeholder body `No saved calculations`.
- **Guide Screen (`lib/screens/guide_screen.dart`):** Renders `AppBar` title `Water guide` and placeholder body `Harvesting tips`.

### Not Yet Implemented (Planned)
- Rainwater yield formula engine and roof-type runoff coefficient presets.
- Tank capacity recommendation logic and visual breakdown cards.
- Input validation, unit switching (metric/imperial), and save/delete flows.
- Local persistence wiring using `shared_preferences`.
- Curated offline harvesting guide articles and maintenance checklist.
- Manual theme mode toggle (light / dark / system).

---

## 6. Technical Stack

| Category | Technology / Package | Version / Detail | Source |
|---|---|---|---|
| **Framework** | Flutter | Stable channel | `Source-Code/pubspec.yaml` |
| **Language** | Dart | SDK `^3.14.3` | `Source-Code/pubspec.yaml` |
| **UI Library** | `material_ui` (Material 3) | `^1.14.0` | `Source-Code/pubspec.yaml` |
| **Local Storage** | `shared_preferences` | `^2.5.3` (declared, unused so far) | `Source-Code/pubspec.yaml` |
| **Testing** | `flutter_test` | Bundled with Flutter SDK | `Source-Code/pubspec.yaml` |
| **Static Analysis** | `flutter_lints` | `^6.0.0` | `analysis_options.yaml` |
| **App Icon Tool** | `flutter_launcher_icons` | `^0.14.3` (configured for `../assets/icon.png`) | `Source-Code/pubspec.yaml` |
| **Android Build** | Android Gradle Plugin / Kotlin | AGP `9.3.1`, Kotlin `2.4.20`, Java `17` | `android/settings.gradle.kts`, `app/build.gradle.kts` |
| **Web Target** | Flutter Web + PWA Manifest | `display: standalone` | `Source-Code/web/manifest.json` |
| **Version Control** | Git & GitHub | `https://github.com/ragul24-dot/appmock.git` | Remote `origin` |

---

## 7. Architecture & Workflow Diagram

### Application Architecture

```mermaid
flowchart TD
    Main["main.dart (Entry Point)"] --> App["RainWaterApp (StatefulWidget)"]
    App --> Theme["AppTheme (Material 3 Light and Dark)"]
    App --> Shell["Scaffold with IndexedStack and NavigationBar"]

    Shell --> Home["DashboardScreen (Implemented)"]
    Shell --> Calc["CalculatorScreen (Placeholder)"]
    Shell --> Hist["HistoryScreen (Placeholder)"]
    Shell --> Guide["GuideScreen (Placeholder)"]

    Home -->|"onCalculate callback"| Shell

    subgraph Planned["Planned Feature Layers (currently .gitkeep)"]
        Models["lib/models/ (CalculationRecord)"]
        Services["lib/services/ (Calculation & Storage Services)"]
        Providers["lib/providers/ (State Management)"]
        Prefs[("SharedPreferences (Local On-Device Storage)")]
    end

    Calc -.->|"planned"| Providers
    Hist -.->|"planned"| Providers
    Providers -.->|"planned"| Services
    Services -.->|"planned"| Models
    Services -.->|"planned"| Prefs
```

### Target End-to-End User Workflow

```mermaid
flowchart LR
    Launch["Open App (Home Tab)"] --> CTA["Tap Start Calculation"]
    CTA --> Input["Enter Roof Area, Rainfall, Runoff Type"]
    Input --> Validate{"Inputs Valid?"}
    Validate -->|"No"| Error["Show Inline Validation"]
    Error --> Input
    Validate -->|"Yes"| Compute["Calculate Harvestable Liters and Tank Size"]
    Compute --> Save["Save Record Locally (Planned)"]
    Save --> Review["View or Delete in History Tab"]
    Launch --> ReadGuide["Read Tips in Guide Tab"]
```

---

## 8. Database and Storage Schemas

### Current State
- **No database, ORM, SQLite schema, or persistence code is currently implemented in `lib/`.**
- `shared_preferences: ^2.5.3` is declared in `Source-Code/pubspec.yaml`, so the project is prepared for lightweight offline key-value persistence.

### Proposed Local Schema (Planned — `SharedPreferences`)

| Preference Key | Type | Description | Example |
|---|---|---|---|
| `rw_calculations_v1` | `String` (JSON array) | Serialized list of saved rainwater calculations | `[ { ... }, { ... } ]` |
| `rw_preferred_units_v1` | `String` | Measurement system preference (`metric` or `imperial`) | `"metric"` |
| `rw_theme_mode_v1` | `String` | Theme selection (`system`, `light`, `dark`) | `"system"` |
| `rw_default_runoff_v1` | `double` | Last-used roof runoff coefficient (`0.1`–`1.0`) | `0.85` |

#### Planned `CalculationRecord` JSON Object

```json
{
  "id": "20261231-001",
  "createdAt": "2026-12-31T10:30:00Z",
  "label": "Main House Roof",
  "roofAreaSqM": 120.0,
  "rainfallMm": 850.0,
  "roofType": "concrete",
  "runoffCoefficient": 0.85,
  "annualYieldLiters": 86700.0,
  "recommendedTankLiters": 10000
}
```

#### Planned Estimation Formula

```text
Harvestable Water (L) = Roof Area (m^2) * Rainfall Depth (mm) * Runoff Coefficient
```

*(Where 1 mm of rain over 1 m² equals 1 liter of water before runoff losses.)*

---

## 9. Collection and Rules Summary

**There is no cloud backend, Firebase/Firestore project, Supabase database, or server-side security rules file in this repository.** All data is designed to stay strictly on the user's device.

| Collection / Key Space | Storage Scope | Access Rule | Validation / Integrity Rule (Planned) |
|---|---|---|---|
| `rw_calculations_v1` | Local device app sandbox (`SharedPreferences`) | Read/Write only by the installed app; never transmitted externally | Positive finite `roofAreaSqM` and `rainfallMm`; `runoffCoefficient` bounded to `(0, 1]`; safe JSON parse fallback on corrupt entries |
| `rw_preferred_units_v1` | Local device app sandbox | App-local only | Enum check against `{"metric", "imperial"}`, default `"metric"` |
| `rw_theme_mode_v1` | Local device app sandbox | App-local only | Enum check against `{"system", "light", "dark"}`, default `"system"` |
| Static guide content | Bundled in app binary (planned) | Read-only | No runtime writes or remote fetches |

> If cloud sync or multi-user authentication is added in a future release, explicit server-side authorization rules (e.g., per-user `auth.uid` isolation in Firestore or RLS policies in Postgres) must be defined and tested before launch.

---

## 10. Installation & Steps

### Prerequisites
- **Flutter SDK** (stable release matching Dart `^3.14.3`)
- **Android Studio / Android SDK & JDK 17** (for Android builds & emulator)
- **Google Chrome** (for quick web previews)
- **Git**

### Setup & Run Locally

```bash
# 1. Clone the repository
git clone https://github.com/ragul24-dot/appmock.git
cd appmock

# 2. Navigate to the Flutter project directory (when Source-Code/ is present)
cd Source-Code

# 3. Install dependencies
flutter pub get

# 4. Run static analysis and tests
flutter analyze
flutter test

# 5. Run on Chrome (web preview)
flutter run -d chrome --web-port=8080

# 6. Run on a connected Android device or emulator
flutter run
```

### Optional: Custom App Launcher Icon

1. Place a `1024x1024` square PNG at `assets/icon.png` (relative to the project root, matching `image_path: "../assets/icon.png"` in `pubspec.yaml`).
2. Inside `Source-Code/`, run:

```bash
flutter pub get
dart run flutter_launcher_icons
```

---

## 11. Building and Installing the APK

### Build Release APK & App Bundle

```bash
cd Source-Code

# Build release APK
flutter build apk --release

# Optional: Build Google Play App Bundle (AAB)
flutter build appbundle --release
```

Generated artifacts are written to:
- APK: `Source-Code/build/app/outputs/flutter-apk/app-release.apk`
- AAB: `Source-Code/build/app/outputs/bundle/release/app-release.aab`

To store a copy for release distribution (avoid committing large 50 MB+ binaries to Git):

```powershell
# PowerShell (Windows)
Copy-Item Source-Code\build\app\outputs\flutter-apk\app-release.apk apk\rainwater_calculator-1.0.0.apk
```

### Install APK on an Android Device

```bash
# Option A: Using ADB (replaces existing install and preserves data)
adb devices
adb install -r apk/rainwater_calculator-1.0.0.apk

# Option B: Directly via Flutter from Source-Code/
cd Source-Code
flutter install
```

> **Signing note:** `Source-Code/android/app/build.gradle.kts` currently configures the `release` build type with `signingConfigs.getByName("debug")`. Create a dedicated release keystore and configure `key.properties` (already ignored by `.gitignore`) before distributing publicly or uploading to Google Play.

---

## 12. Security Practices Implemented

| Practice | Status | Details |
|---|---|---|
| **Offline-first, zero network permissions** | Implemented | `AndroidManifest.xml` declares no `INTERNET`, location, camera, or storage permissions. |
| **No hardcoded secrets or API keys** | Implemented | No backend credentials, tokens, or private keys exist in the codebase. |
| **Secret & artifact `.gitignore` rules** | Implemented | `Source-Code/android/.gitignore` excludes `local.properties`, `key.properties`, `**/*.keystore`, and `**/*.jks`. `Source-Code/.gitignore` excludes build outputs, symbol files, and obfuscation maps. |
| **Static code analysis** | Implemented | `analysis_options.yaml` enables `package:flutter_lints/flutter.yaml`. |
| **Private package guard** | Implemented | `publish_to: 'none'` in `pubspec.yaml` prevents accidental publishing to `pub.dev`. |
| **Single exported launcher activity** | Implemented | Only `.MainActivity` is marked `android:exported="true"` with the `MAIN`/`LAUNCHER` intent filter. |
| **Production release keystore signing** | Pending | Currently uses debug signing config in `build.gradle.kts`; must be replaced prior to store release. |
| **Strict form validation & safe JSON decoding** | Pending | Required once calculator inputs and `SharedPreferences` persistence are implemented. |
| **Dependency auditing & release obfuscation** | Pending | Run `flutter pub outdated` and build with `--obfuscate --split-debug-info=...` for production releases. |

---

## 13. Future Enhancements

- **Full Rainwater Calculator:** Interactive inputs for roof length/width or total area, roof material selector (concrete, metal, tile, thatched), custom rainfall depth, and seasonal/monthly yield estimates.
- **Tank Sizing Recommender:** Recommend practical cylindrical/rectangular tank capacities based on household demand and dry-season buffer days.
- **Saved History & Comparison:** Persist records via `SharedPreferences` (or migrate to SQLite/`sqflite` for larger histories) with search, rename, delete, and side-by-side comparison.
- **Rich Offline Harvesting Guide:** Illustrated sections covering guttering, first-flush diverters, filtration layers, recharge pits, and seasonal maintenance checklists.
- **Charts & Export:** Visual monthly rainfall/yield charts and shareable PDF/CSV summary exports.
- **User Preferences:** In-app light/dark/system theme switch and metric/imperial unit conversion (m²/L vs. ft²/gal).
- **Optional Cloud Sync & Regional Data:** Opt-in backup and preloaded regional average rainfall presets with secure backend rules.
- **Automated Quality Gates:** Expanded unit tests for calculation formulas, widget tests for every screen, and GitHub Actions CI for `flutter analyze` and `flutter test`.

---

## 14. Contributions

Contributions are welcome! Please follow this workflow:

1. **Fork & Clone** the repository:
   ```bash
   git clone https://github.com/ragul24-dot/appmock.git
   ```
2. **Create a feature branch:**
   ```bash
   git checkout -b feat/short-description
   ```
3. **Follow repository standards:**
   - Keep changes focused and modular inside `Source-Code/lib/`.
   - Use Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`).
   - Run `flutter analyze` and `flutter test` before committing.
   - Never commit `android/local.properties`, keystores, secrets, or large `.apk`/`.aab` binaries unless explicitly requested.
   - Do not fabricate test results, screenshots, or empty padding commits — every commit should represent a real, meaningful change.
4. **Push & Open a Pull Request** describing what changed, why, and verification output (`flutter analyze` / `flutter test` results).

---

*Documentation grounded strictly in the current project source and configuration files.*
