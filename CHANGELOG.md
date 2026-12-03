# Changelog

## Unreleased

- The readout is now a calculation tape: status, up to three recent calculations, the live
  expression and the fitted result are stacked as one composition, so the display zone carries
  information instead of two short lines in a tall empty area.
- Scientific-notation results use a smaller size tier, keeping long values readable and
  right-aligned rather than spanning the full width.


- The display zone now carries information across its full height: mode/angle/memory state on the
  left, and the live expression or last saved calculation on the right, above a height-fitted hero
  readout. Idle shows a quiet Ready state instead of an empty band.


- Scientific mode now uses rounded-rectangle keys: nine rows of dense function labels (S⇔D,
  a b/c, ×10ˣ) are legible instead of being squeezed into circles. Basic mode keeps circular keys.


- Removed the header surface entirely. Mode switching is now a compact inline segmented control in
  the readout's top-left corner with a spring-sliding thumb, haptics and Reduce Motion support; the
  menu sits as quiet typography in the top-right. The calculator is just display and keypad.


- Redesigned the calculator header as one cohesive surface: an app mark and name on the left, the
  Basic/Sci control and overflow menu grouped on the right, and a hairline separator against the
  readout. The menu button now has spring press feedback and haptics.


- Tools is now a full screen pushed onto the navigation stack, not a bottom sheet. Settings pushes
  and pops on the same stack; only History remains a transient sheet.
- Settings rebuilt with an app identity card, uppercase grouped sections, icon badges, disclosure
  chevrons, a neutral switch, and dot-free value-pill sliders.
- History gained Apple-style date grouping (Today / Yesterday / date) with section headers.
- Tools rebuilt as a full screen with a large title and a neutral segmented control.


- Full presentation-layer rewrite from scratch. Every screen was rebuilt against one shared design
  contract (`KalcDesign`): circular calculator keys with spring press feedback and haptics, a large
  readout with animated value changes, and iOS-style push/pop transitions into Settings.
- History rebuilt as an Apple-style sheet: grouped inset cards, animated add/delete, swipe-to-delete,
  long-press copy and a proper destructive confirmation.
- Settings rebuilt with a large title, grouped cards, neutral switch/slider rows and press feedback.
- Tools rebuilt with a neutral segmented control, grouped inset input cards and tabular readouts;
  unit conversion, EMI and GST logic is unchanged.
- Expression now sits at the top of the readout area and the result at the bottom, so the tall
  portrait display is used rather than leaving one empty band.

- Earlier in this cycle: corrected the key hierarchy to Apple's three tiers — graphite number keys
  with white digits, light-gray utility keys with dark ink, orange operators with white glyphs — and
  bundled Inter offline as the typeface. Key shape was later unlocked and is now circular.

- Corrected the key hierarchy to Apple's three tiers: graphite number keys with white digits,
  light-gray utility keys with dark ink, and orange operators/equals with **white** glyphs. This
  replaces the earlier dark-ink-on-orange and uniform-gray choices, which were not first-party.
- Bundled Inter as the app typeface (offline, no runtime download) and applied it across Material
  typography, keypad, display and secondary readouts. The result now uses tabular figures instead
  of a monospace face. Key shape is still unchanged.

- Structural redesign of the calculator surface: removed the TopAppBar and its three-icon row;
  Tools, History and Settings now live behind one overflow menu. The display zone was cut to the
  readout it needs and the hero number grew to 72sp, while the keypad absorbs the rest of the
  screen with tighter gaps and edge-to-edge keys. Key shape is unchanged.
- Fixed light mode: number and secondary keys used the grouped background as their fill and were
  invisible. They now use a dedicated neutral key surface distinct from the background in every
  appearance.

- Tools (unit converter, EMI, GST) now opens as a bottom sheet over the calculator instead of replacing the screen.

- Apple-style pass: the app is now system-appearance driven with monochrome keys, one orange
  primary accent and rounded-square keys. The in-app theme picker and custom palettes are gone.
- Restyled the Glance launcher widget to match: system surface, hairline separator, large idle
  readout and one orange Open action. Copy is honest — it opens the app, it does not calculate
  on the home screen — and the layout is bounded for 180x110dp and 2x text.
- Measured fit-to-width display ladder for value, expression and result; no raw sp in the ladder.
- Screen-reader descriptions for display, ticker and status badges; Compose UI suite added for
  calculation, Back navigation, destructive confirmation and long input.

- Fixed silent plaintext history fallback: Keystore-owned IVs, fail-closed writes and legacy
  re-encryption; added instrumented crypto tests and backup-rule tests.
- Replaced public debug-key release signing with a private keystore and CI secrets; release assets
  now include SHA-256 checksums.
- Corrected arithmetic defects (unary minus, percent, tan singularities, hyperbolic stability, EMI,
  US cup, small-value formatting) with regression tests.
- Made kraft-lint CI rules enforced and pinned the composite-build checkout.
All notable changes to Kalc are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Kalc follows [Semantic Versioning](https://semver.org/spec/v2.0.0/).

## [2.2.0] — 2026-09-21

### Added
- AES-256-GCM encrypted calculation history (AndroidKeyStore)
- Room database for history persistence
- DataStore for app settings (theme, precision, history size, vibration)
- 9-category unit converter (length, mass, temperature, speed, volume, area, time, digital storage, fuel consumption)
- Loan EMI calculator with India GST (CGST/SGST/IGST split)
- DMS input and decimal-to-DMS conversion
- Decimal-to-fraction conversion
- Engineering notation mode
- Variable assignment (`name = expression`) with session-persistent storage
- Memory functions (MC, MR, M+, M−)
- AMOLED dark theme variant
- Apple-inspired theme system (light/dark/system/amoled) with KraftTokens
- PRIVACY.md

### Changed
- Theme picker wired to settings (was hardcoded dark)
- CalculatorScreen now reads active theme from AppTheme settings
- Settings screen now shows theme selector (System/Dark/Light/Amoled)
- CI now runs `testDebugUnitTest` alongside assemble + lint
- proguard-rules.pro cleared of leftover Flutter rules
- File renames: HistoryRepository2.kt → RoomHistoryRepository.kt, HistoryRepository.kt → LegacyHistoryRepository.kt
- Duplicate LaunchedEffect import removed from CalculatorDisplay

### Fixed
- SaveHistory now uses configured history size from settings (was hardcoded 100)
- RoomHistoryRepository.migrateIfNeeded race condition fixed (migrated flag set inside synchronized block)
- Duplicate LaunchedEffect import in CalculatorDisplay.kt removed
- CI: removed flaky setup-android, JDK 17→21
- Keyboard overlap in converter: imePadding on scroll columns
- Badge text contrast: black on green/yellow/orange (WCAG)

### Removed
- Dead file: HistoryRepository2.kt (renamed to RoomHistoryRepository.kt)

## [2.1.0] — 2026-03-15

### Added
- Glance widget
- Material 3 theme integration

### Changed
- Room history database migration
- Swipe-delete replaced with visible delete button (no stuck states)
- History entries left-aligned for scannability
- History panel: single header, count badge, timestamps, monospace results
- BuildConfig generation enabled (AGP 8+)

## [2.0.0] — 2025-06-01

### Added
- Room history + DataStore settings infrastructure
- Glance widget
- Unit converter (9 categories, Fossify pattern)
- EMI + GST finance calculators
- Settings screen with vibration toggle

### Changed
- Backup rules added (history + settings excluded from cloud backup)
- Dependency updates, AGP 8.9.1

## [1.0.1] — 2025-01-15

### Fixed
- Build configuration

## [1.0.0] — 2024-06-01

### Added
- Initial release
- Basic + Scientific calculator modes
- Trigonometry (DEG/RAD/GRAD)
- Logarithms, exponentials, powers, roots
- Factorial, nCr, nPr
- Constants (π, e, τ)
- DMS input
- History with SharedPreferences storage
