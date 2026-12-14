# CaloApp (ControlCal)

> [!NOTE]
> ### Active Development (Daily Driver)
> Core nutrition tracking, OCR, Macro Tetris, TDEE estimation, recipes, supplements, and encrypted backups are **complete and in daily use**. Next on the roadmap: optional on-device LLM recipe suggestions via LiteRT-LM.

---

## 📱 Overview

**CaloApp** (internal package name: `com.controlcal.app`) is a **local-first** Android nutrition and calorie tracking application built around **user privacy**, **fast daily workflows**, and **testable pure-Kotlin domain logic**.

Unlike most commercial nutrition apps, CaloApp requires no account and never sends personal user data (meals, weight, supplements, habits) to third-party servers, ad networks, or analytics platforms. All data lives locally in a **SQLCipher-encrypted Room database** whose key is wrapped by **Android Keystore (AES-GCM)**.

---

## ✨ Key Features

- **🛡️ Privacy by Design & Local Encryption:** Room database encrypted with **SQLCipher** (32-byte random key wrapped via **Android Keystore AES-GCM**), `android:allowBackup="false"`, HTTPS-only network security config restricted to Open Food Facts, and zero analytics or third-party tracking SDKs.
- **🔐 Encrypted Portable Backups:** Full database and settings export/import encrypted with **AES-256-GCM** and **PBKDF2-HMAC-SHA256** (600,000 iterations) using Android's Storage Access Framework (no storage permissions required) with atomic transactional restore.
- **📷 Offline Barcode Scanning:** **CameraX** + bundled **ML Kit Barcode Scanning** (EAN-13, EAN-8, UPC-A, UPC-E) with consecutive-frame confirmation to prevent false reads.
- **🔍 On-Device Nutrition Label OCR:** **CameraX** + bundled **ML Kit Text Recognition v2 (Latin)** paired with a custom pure-Kotlin geometric bounding-box parser and Atwater calorie-balance validator. Nothing is ever saved without explicit user confirmation.
- **🌐 Optional Open Food Facts Lookup:** Explicit, user-triggered barcode and name search over HTTPS with client-side rate limiting, resilient parsing, and seamless offline fallback.
- **🍽️ Fast Daily Logging, Custom Meals & Saved Meals:** User-configurable meal slots and schedules, smart frequency-based quick suggestions, tare mode ("subtract leftovers"), quick calories, automatic merging of repeated items, and reusable **Saved Meals** with portion multipliers.
- **🍲 Recipes with Automatic Per-100g Calculation:** Multi-ingredient recipes with optional cooked weight, automatic cascade recalculation when underlying ingredients change, and DFS cycle detection to prevent circular dependencies.
- **🧩 Macro Tetris Solver:** Bounded least-squares optimization algorithm implemented from scratch in pure Kotlin (no external math libraries) to match remaining daily macros using available pantry foods in under 10 ms.
- **📈 Weight Trend, TDEE & Energy Expenditure:** Exponential moving average (EMA) weight trend with a custom **Jetpack Compose `Canvas`** chart (7D, 15D, 1M, 6M, 1Y, All ranges + TalkBack exploration), cyclic training/rest macro targets, Mifflin-St Jeor BMR + activity breakdown, and explainable weekly TDEE adjustment proposals.
- **💊 Supplements & Private Reminders:** Flexible schedules (daily, specific weekdays, every N days), 30-day adherence tracking, and lockscreen-private notifications (`VISIBILITY_PRIVATE`) with inline **Taken** and **Snooze** actions.
- **❤️ Health Connect Integration:** Optional, read-only synchronization of daily step counts (`READ_STEPS`) from Android Health Connect.
- **🎨 Native Design System:** Single-activity **Jetpack Compose + Material 3** UI with custom Light and pure-black **OLED Dark** themes, bundled offline typography (Outfit & Figtree), and the Android SplashScreen API.

---

## 🏛️ Project Architecture

The project follows a clean two-module architecture with strict separation of concerns:

```
CaloApp/
├── :core                 # Pure Kotlin JVM module (Zero android.* / androidx.* imports)
│   ├── backup/           # AES-256-GCM / PBKDF2 backup codec and payload validator
│   ├── meal/             # Configurable meals, saved meals, portion & merge logic
│   ├── model/            # Immutable domain models (Product, MealEntry, DayTotals...)
│   ├── nutrition/        # Daily totals, conversions, and Atwater validations
│   ├── ocr/              # Bounding-box nutrition label parser and validator
│   ├── pantry/           # Pantry limits validation
│   ├── profile/          # User profile and Mifflin-St Jeor expenditure calculator
│   ├── recipe/           # Per-100g recipe calculator and DFS cycle detector
│   ├── repo/             # Pure repository interfaces
│   ├── search/           # Diacritic-insensitive local product search engine
│   ├── solver/           # Macro Tetris bounded least-squares solver
│   ├── suggest/          # Time-window quick-log ranker
│   ├── supplement/       # Supplement schedules, next-alarm & adherence logic
│   ├── tdee/             # EMA weight trend and 21-day TDEE estimator
│   └── weight/           # Weight chart range aggregation and period summary
│
└── :app                  # Android application module (UI, persistence, hardware)
    ├── camera/           # CameraX lifecycle bindings and bundled ML Kit analyzers
    ├── data/
    │   ├── backup/       # SAF encrypted backup manager
    │   ├── db/           # Room entities, DAOs, versioned migrations (v1 -> v6)
    │   ├── health/       # Health Connect READ_STEPS integration
    │   ├── off/          # HTTPS-only Open Food Facts client and rate limiter
    │   ├── repo/         # Repository implementations (Room + DataStore)
    │   └── security/     # SQLCipher driver and Android Keystore key wrapping
    ├── di/               # Dagger Hilt dependency injection modules
    ├── reminder/         # AlarmManager scheduler and BroadcastReceivers
    └── ui/               # Jetpack Compose screens, ViewModels, StateFlow, theme
```

- **Pure Domain Logic in `:core`:** Zero Android dependencies, keeping all algorithms portable and covered by fast JVM unit tests.
- **Unidirectional Data Flow (UDF):** Compose screens observe immutable `StateFlow<UiState>` streams and send events to Hilt-injected ViewModels.
- **Safe Schema Evolution:** Every Room schema change is a numbered migration (`v1` through `v6`) with exported JSON schemas and automated migration tests.

---

## 🛠️ Tech Stack

| Component | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.20` (JVM 11 target) |
| **UI Framework** | Jetpack Compose + Material 3 (Single Activity) | Compose BOM `2026.09.00` |
| **Architecture** | ViewModel + StateFlow + Coroutines + Flow | Lifecycle `2.11.0` |
| **Dependency Injection** | Dagger Hilt | `2.60.1` |
| **Local Database** | Room + SQLCipher (`sqlcipher-android`) | Room `2.8.5` / SQLCipher `4.19.1` |
| **Preferences & Key Store** | Jetpack DataStore Preferences + Android Keystore | `1.2.1` |
| **Camera, Barcode & OCR** | CameraX + ML Kit Barcode (`bundled`) + Text Recognition v2 (`bundled`) | CameraX `1.6.2` / Barcode `17.3.0` / OCR `16.0.1` |
| **Health Integration** | Android Health Connect (`connect-client`) | `1.1.0` |
| **Networking & Serialization** | OkHttp + kotlinx.serialization | OkHttp `4.12.0` / Serialization `1.11.0` |
| **Startup UI** | AndroidX Core SplashScreen | `1.2.0` |
| **Testing** | JUnit 4 + Robolectric + Coroutines Test + Room Migration Testing | JUnit `4.13.2` / Robolectric `4.17` |
| **Build & Tooling** | Gradle Wrapper + Android Gradle Plugin + Version Catalog | Gradle `9.8.0` / AGP `9.2.1` |
| **Android SDK** | `compileSdk: 37.2` · `minSdk: 28` · `targetSdk: 36` | Android 9.0+ |

---

## 📋 Prerequisites

To clone and build this project locally, ensure you have:

1. **Java Development Kit (JDK):** JDK 17 or JDK 21 installed and configured in your `JAVA_HOME`.
2. **Android SDK:**
   - Android SDK Platform `37.2` (API 37).
   - Compatible Android SDK Build-Tools.
3. **Android Studio:** Android Studio Meerkat / Ladybug (2024.2+) or later recommended.
4. **Test Device:** A physical device or emulator running Android 9.0 (API 28) or higher. *Note: Camera, barcode scanning, OCR, and Health Connect require a physical device for full functionality.*

---

## 🚀 Building & Running Locally

### 1. Clone the repository
```bash
git clone https://github.com/Sulfuracion/CaloApp.git
cd CaloApp
```

### 2. Configure local SDK path
Create a `local.properties` file in the project root pointing to your Android SDK location (Android Studio creates this automatically on open):
```properties
sdk.dir=C\:\\Users\\<your-username>\\AppData\\Local\\Android\\Sdk  # Windows
# sdk.dir=/Users/<your-username>/Library/Android/sdk              # macOS
# sdk.dir=/home/<your-username>/Android/Sdk                      # Linux
```

### 3. Run tests & lint
```bash
# Pure domain logic unit tests in :core
./gradlew :core:test

# Application unit, DAO, and Room migration tests (Robolectric)
./gradlew testDebugUnitTest

# Android Lint checks
./gradlew lintDebug
```

### 4. Build debug APK
```bash
./gradlew assembleDebug
```

The compiled APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

### 5. Install on a connected device
```bash
./gradlew installDebug
```

---

## 📜 Attributions & Licenses

- Nutritional data is optionally queried from [Open Food Facts](https://world.openfoodfacts.org/) under the [Open Database License (ODbL)](https://opendatacommons.org/licenses/odbl/1.0/).
