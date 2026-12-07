# Kalc

A private calculator for Android. Scientific functions, variables, 24 categories of unit conversion including live currency rates, and on-device encrypted history.

**One permission.** `INTERNET` fetches public currency rates from jsDelivr and checks GitHub for a newer release when you ask. No analytics, tracking, or personal data leaves the device.

<p align="center">
  <a href="https://github.com/kedharsairam/kalc/releases/latest"><img src="https://img.shields.io/github/v/release/kedharsairam/kalc?style=for-the-badge&label=Download" alt="Download APK"></a>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="MIT License">
  <img src="https://img.shields.io/badge/Permissions-INTERNET%20only-blue?style=for-the-badge" alt="Internet only">
</p>

---

## What it does

**Basic and scientific.** A hand-written Shunting-Yard parser with operator precedence, parentheses, and a live preview. Both keypads share the same geometry so the layout never jumps when you switch.

**Functions you reach for.** Trigonometry and inverses, hyperbolic functions, DEG/RAD/GRAD, logarithms, exponentials, roots, powers, factorials, nCr/nPr, π/e/τ, DMS degrees, fractions, and engineering notation.

**Variables.** Type `rent = 1200`, then use `rent/3` later in the session. Values persist until you close the app.

**24 unit categories.** Length, area, volume, mass, temperature, time, speed, pressure, energy, data, currency, and more. Live conversion with a swap button.

**Currency rates.** Fetched on demand from jsDelivr, cached in memory for the session. Nothing personal is sent.

**Check for updates.** A manual GitHub Releases check with a published SHA-256 checksum and optional local file verification. No background polling and no in-app installer.

## Privacy

No accounts. No analytics. No trackers. Two user-initiated network requests exist: public currency rates and a manual update check.

History is stored on-device, excluded from backup, and encrypted at rest. Every field is sealed with AES-256-GCM under a dedicated Android Keystore key, hardware-backed where the device supports it, with a unique 12-byte IV per field. Tapping a history row to reuse it decrypts on the spot; the plaintext is never written to disk.

Full detail in [PRIVACY.md](PRIVACY.md).

---

## Tech

| Layer | Technology |
|-------|------------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Database | Room, with field-level encryption |
| Preferences | DataStore |
| Parser | Hand-written Shunting-Yard |
| Tests | JUnit (engine and regression tests) |

<details>
<summary><strong>Build from source</strong></summary>

```bash
./gradlew assembleDebug      # debug APK
./gradlew assembleRelease    # release APK (signed only when keystore secrets are present)
./gradlew test               # unit tests
./gradlew lintDebug          # lint
```

Requires JDK 21, Android SDK 37 (`minSdk 26`).

</details>

## Design

Kalc follows system appearance. Android chooses light or dark and the app follows. No in-app theme picker, no app-local palette to maintain.

The visual language is quiet: monochrome surfaces and keys, a single orange accent for the primary action, circular keys in Basic mode and rounded-rectangle keys in Scientific mode, rounded panels, no gradients or decorative colour.

Keys use three tiers: graphite digits, light-gray utilities with dark ink, and orange operators with dark ink for contrast. The typeface is bundled Inter, an open stand-in for SF Pro, so it never falls back to Roboto.

The presentation layer is built against `KalcDesign`, one contract for shapes, press springs, and screen transitions. Calculator, History, Settings, and the unit converter all share it: keys dip on press with a haptic tick, results animate in, Settings pushes and pops like a navigation stack, and sheets use modal presentation. Reduce Motion collapses every animation.

Spacing, radius, type, and touch targets come from kraft-foundation, following Kraft standard 1.0.0. The calculator's own display scales stay local because a readout and keypad digits are content typography, not chrome.

The layout is deliberately spare: no app bar. A quiet top row holds the Basic/Sci control and direct buttons for Units, History, and Settings. The readout occupies only the space it needs and the keypad takes the rest.

The adaptive app icon follows the same language: an orange squircle with a subtle key-disc and a white equals glyph.

## Support

If you enjoy Kalc, buy me a coffee:

<p align="center">
  <a href="https://buymeacoffee.com/kedhartech"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" width="182"></a>
</p>

## License

[MIT](LICENSE)