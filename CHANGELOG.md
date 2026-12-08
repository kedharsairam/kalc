# Changelog

All notable changes to Kalc are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Kalc follows [Semantic Versioning](https://semver.org/spec/v2.0.0/).

## [2.7.1] - 2026-12-08

### Fixed
- Update dialog actions now use a full-width Download APK button with the secondary actions spaced below it.
- Release notes in the dialog are rendered as plain text without raw Markdown headings or backticks.
- Digit grouping subtitle no longer says "Thousands separators", which was wrong for Indian grouping.

## [2.7.0] - 2026-12-07

### Added
- Indian number grouping in Calculator settings. Results display as 1,23,456.78 or 12,34,56,789 when selected.
- Separator previews now update live as the decimal and grouping choices change.

### Changed
- Each segmented control now has its own width, so the labels fit without clipping the row title.
- Segmented controls sit at the 44dp touch target instead of 34dp.

### Removed
- The AMOLED theme. Only System, Light and Dark remain. Persisted AMOLED values fall back to System on upgrade.

### Fixed
- An automated device test now checks that every control carrying a role also carries a name for screen readers.
- GitHub Actions are pinned to SHA commits at current versions, clearing the Node 20 and mutable tag warnings.

## [2.6.1] - 2026-12-07

### Fixed
- README no longer describes a Tools screen, an overflow menu, rounded-square Basic keys or white operator glyphs. It now matches the shipped UI.
- Privacy text in the app and in PRIVACY.md now names both network requests and all three on-device DataStores, including the excluded app-state file.
- The 2.5.0 entry now records the removal of the Tools screen with its EMI and GST calculators.

### Removed
- Dead `FinanceCalculators` domain code and its EMI test. The app had no UI caller for either.

## [2.6.0] - 2026-12-07

### Added
- Manual Check for updates in Settings. It reads the public GitHub Releases API only when tapped, matches the versioned release APK, and shows the published SHA-256 checksum.
- Optional local file verification against that checksum, handled entirely on device before the browser handoff.
- Distinct states for up to date, update available, release without an APK, offline, rate limited, server error and malformed data.
- ETag-cached update responses in a dedicated on-device store, so a repeat check avoids a full download.

## [2.5.0] - 2026-12-07

### Changed
- Settings restructured into grouped sub-screens for Calculator, Unit converter, General and History, with proper pills, switches, dialogs and a shared Support and About treatment.
- App state restores before first paint, so the selected mode and starting screen never flash Basic or the calculator on cold start.
- System back in Settings now returns to the Settings root from a sub-screen, matching the top-bar arrow.
- Currency conversion fails closed when a rate is missing instead of showing the input as a valid 1:1 result.
- Input transcription, live validation and fix suggestions moved to a pure domain helper, testable on the JVM.
- Keypad labels stay intact at 2x system font scale.
- Contrast on orange keys and selected controls raised from 2.2:1 to 9.55:1, with proper toggle, checkbox and button roles for screen readers.
- Instrumented tests now run in CI on an emulator, and test state is reset between cases.

### Fixed
- Fuel consumption conversions were wrong by a factor of 100 or more in both directions; all 24 categories now pass a 51,449-pair round-trip sweep and 13 physical reference checks.
- `asin(1.000)` and `acos(1.000)` returned a division error or a tiny non-zero value; `0^−0.5` silently returned zero. All three now behave correctly.
- NaN and Infinity no longer pass through unit conversion as valid results.
- `kalc_app_state.preferences_pb` was leaking into Android backups; it is now excluded.
- Dynamic colours selected the light Material scheme on dark devices.
- Release checksums were generated against a file name that no longer existed after rename, so verification always failed.
- The release workflow hardcoded an apksigner build-tools version that may not exist on the runner.

### Removed
- The home-screen widget. All Glance code, resources, strings and the provider registration were removed.
- The Tools screen with its EMI and GST calculators. Unit conversion now opens directly from the top bar.

## [2.4.0] - 2026-12-04

- Unlimited arithmetic. The engine moved from `Double` to `BigDecimal` at 100-digit precision, so integer results print every digit instead of switching to scientific notation.
- Zero-jump mode switching. Display and keypad geometry are identical in both modes, and Reduce Motion collapses the transition to fades.
- Direct top bar. Tools, History, and Settings are one-tap buttons. Shape follows mode: circular with a pill control in Basic, sharp rectangles in Scientific.
- Tools rebuilt. A grouped picker opens dedicated Unit, EMI, and GST screens. Input fields show a caret and underline, and the From/To picker uses a bottom sheet to avoid nested-scroll crashes.
- Gesture-nav inset. Keys sit above the system gesture line.
- Fixed silent plaintext history fallback. The Keystore now owns the IV, writes fail closed, and legacy rows are re-encrypted on launch.
- Release signing moved from a public debug key to a private keystore. Release assets include SHA-256 checksums.
- Corrected arithmetic defects: unary minus, percent, tangent singularities, hyperbolic stability, EMI extremes, the US cup definition, and small-value formatting.

## [2.2.0] - 2026-09-21

### Added
- AES-256-GCM encrypted calculation history (AndroidKeyStore)
- Room database for history persistence
- DataStore for app settings
- Unit converter with 9 categories
- Loan EMI calculator with India GST (CGST, SGST, IGST)
- DMS input and decimal-to-DMS conversion
- Decimal-to-fraction conversion
- Engineering notation mode
- Variable assignment (`name = expression`) with session persistence
- Memory functions (MC, MR, M+, M-)

### Changed
- Calculator screen reads the active theme from settings
- CI runs unit tests alongside assemble and lint

### Fixed
- History size now comes from settings instead of a hardcoded value
- Room history migration race condition
- Keyboard overlap in converter
- Badge text contrast

## [2.1.0] - 2026-03-15

### Added
- Glance widget
- Material 3 theme integration

### Changed
- Room history database migration
- Swipe-delete replaced with a visible delete button
- History entries left-aligned for scannability
- History panel: single header, count badge, timestamps, monospace results

## [2.0.0] - 2025-06-01

### Added
- Room history and DataStore settings
- Glance widget
- Unit converter
- EMI and GST finance calculators
- Settings screen with vibration toggle

### Changed
- Backup rules exclude history and settings from cloud backup

## [1.0.1] - 2025-01-15

### Fixed
- Build configuration

## [1.0.0] - 2024-06-01

### Added
- Initial release
- Basic and scientific calculator modes
- Trigonometry (DEG/RAD/GRAD)
- Logarithms, exponentials, powers, roots
- Factorial, nCr, nPr
- Constants (π, e, τ)
- DMS input
- History with SharedPreferences storage