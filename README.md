# Machinist Calculator

A comprehensive Android calculator app tailored for machinists and machine shop professionals. Built with Native Kotlin and Jetpack Compose using Material Design 3.

## Features

### 1. Standard & Scientific Calculator
- Basic arithmetic (+, −, ×, ÷, %)
- Scientific functions: sin, cos, tan, asin, acos, atan, log, ln, sqrt
- Exponents (^) and constants (π, e)
- DEG/RAD angle mode toggle
- Calculation history tape
- Memory operations (MR, M+)

### 2. Feeds & Speeds
- Calculate RPM from cutting speed and tool diameter
- Feed rate calculation for milling, turning, and drilling
- Chip load per tooth calculation
- Metal removal rate estimation
- Imperial (SFM/IPM/IPT) and metric (m/min, mm/min, mm/tooth) support
- Built-in material database with recommended cutting speeds for HSS and carbide tooling

### 3. Thread Calculations
- Comprehensive thread chart: UNC, UNF, Metric Coarse/Fine/Extra-Fine
- Tap drill size lookup with fractional, wire gauge, and letter drill cross-reference
- Thread pitch diameter and minor diameter calculation
- Thread engagement percentage calculator
- TPI ↔ metric pitch converter

### 4. Bolt Circle & Triangle Solver
- Bolt circle coordinate calculation with visual preview
- Adjustable hole count, radius, and start angle
- Chord length calculation between adjacent holes
- Right triangle solver (two sides or side + angle)
- Hypotenuse and leg calculations

### 5. Tolerances & Fits
- Hole/shaft fit calculator (clearance, transition, interference)
- Worst-case tolerance stack-up analysis
- RSS (statistical) stack-up calculation
- ISO fit class quick reference (H7/g6, H7/p6, H7/s6, etc.)
- ISO tolerance grade (IT) calculator

### 6. Material Reference
- Searchable database of cutting speeds for common materials
- Separate HSS and carbide SFM ranges
- Category filtering (aluminum, steel, stainless, plastics, etc.)

## Tech Stack

- **Language**: Kotlin 2.0+
- **UI**: Jetpack Compose with Material Design 3
- **Minimum SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 34 (Android 14)
- **Architecture**: Clean separation of calculation logic (pure Kotlin) from UI (Compose)
- **Testing**: JUnit 4 unit tests for all calculation engines

## Project Structure

```
app/src/main/java/com/machinist/calculator/
├── MainActivity.kt              # App entry point
├── calculations/                # Pure Kotlin calculation engines (no Android deps)
│   ├── CalculatorEngine.kt      # Expression evaluator (shunting-yard)
│   ├── FeedsSpeeds.kt           # RPM, feed rate, chip load, MRR
│   ├── ThreadCalculations.kt    # Thread geometry, tap drills
│   ├── BoltCircle.kt            # Bolt circle + triangle solver
│   └── ToleranceFits.kt         # Fits, stack-up, ISO tolerances
├── data/                        # Reference data tables
│   ├── ThreadData.kt            # UNC/UNF/Metric thread charts
│   └── MaterialData.kt          # Material cutting speeds
└── ui/                          # Jetpack Compose UI layer
    ├── MachinistCalculatorApp.kt # Navigation host
    ├── components/              # Shared UI components
    ├── screens/                 # Feature screens
    └── theme/                   # Colors, typography, theme
```

## Building

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### Build from Android Studio
1. Open the project root in Android Studio
2. Wait for Gradle sync to complete
3. Select a device/emulator (API 26+)
4. Click Run (▶)

### Build from command line
```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run unit tests
./gradlew testDebugUnitTest

# Install debug build on connected device
./gradlew installDebug
```

### Run tests
```bash
./gradlew test
```

All calculation logic is covered by unit tests. Tests are in `app/src/test/java/com/machinist/calculator/`.

## Usage Notes

### Feeds & Speeds
1. Select the operation type (milling, turning, drilling)
2. Choose imperial or metric units
3. Optionally pick a material from the database to auto-fill cutting speed
4. Enter tool diameter and chip load (milling) or feed per rev (turning/drilling)
5. Tap Calculate

### Thread Chart
1. Search for a thread designation (e.g., "1/4-20" or "M10")
2. Tap a thread to see full dimensions and tap drill size

### Bolt Circle
1. Enter hole count, radius, and optional start angle
2. Tap Calculate to see coordinates and a visual preview

## Assumptions & Limitations

- Tap drill sizes in the thread chart assume ~75% thread engagement in steel
- Material cutting speeds are starting recommendations — always adjust for your specific setup, tooling, and machine rigidity
- ISO tolerance deviation values are simplified approximations for common grades
- Metal removal rate is a rough estimate assuming 50% radial depth of cut
- Fit class deviations use simplified values; consult machinery's handbook for critical applications

## License

This project is provided as-is for educational and practical use in the machine shop.
