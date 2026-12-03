# Kalc

A calculator that keeps its own business. Scientific functions, variables, nine categories of unit conversion, EMI and GST — with a history that is encrypted on the device and never leaves it.

**Zero permissions.** Not "no tracking" — the manifest declares none at all, so there is no network access, no storage access, and nothing to revoke later.

<p align="center">
  <a href="https://github.com/kedharsairam/kalc/releases/latest"><img src="https://img.shields.io/github/v/release/kedharsairam/kalc?style=for-the-badge&label=Download" alt="Download APK"></a>
  <img src="https://img.shields.io/badge/License-MIT-green?style=for-the-badge" alt="MIT License">
  <img src="https://img.shields.io/badge/Permissions-none-blue?style=for-the-badge" alt="No permissions">
</p>

---

## What it does

**Basic and scientific** — A hand-written Shunting-Yard parser with operator precedence, parentheses and a live preview. Basic and scientific keypads, so the layout does not jump when you switch.

**The functions you actually reach for** — Trigonometry and its inverses, hyperbolic functions, DEG/RAD/GRAD, logarithms, exponentials, roots, powers, factorials, nCr and nPr, π/e/τ, DMS degrees, fractions and engineering notation.

**Variables** — Type `rent = 1200`, then use `rent/3` later in the session. Math Notes style, and the values survive until you close the app.

**Nine categories of unit** — Length, area, volume, mass, temperature, time, speed, pressure and energy. Live conversion, with a swap.

**Tools** — unit converter, EMI and GST live in a full screen pushed from the calculator, so the calculator surface stays calm.

**EMI and GST** — Loan EMI with an amortisation breakdown, and an Indian GST calculator that splits CGST/SGST.

**A home-screen shortcut** — A Glance widget that opens Kalc in one tap. It is a launcher, not a second calculator: its readout is idle and every calculation runs in the app.

## Privacy

No accounts. No network access. No analytics. No trackers.

History is stored on-device with backup excluded, and it is **encrypted at rest**: every field is sealed with AES-256-GCM under a dedicated AndroidKeystore key — hardware-backed where the device has it — with a Keystore-generated 12-byte IV per field. Tapping a history row to reuse it decrypts on the spot; the plaintext is never written to disk.

Full detail in [PRIVACY.md](PRIVACY.md).

---

<details>
<summary><strong>Tech</strong></summary>

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Widget | Glance |
| Database | Room, with field-level encryption |
| Preferences | DataStore |
| Parser | Hand-written Shunting-Yard |
| Tests | JUnit — 75 unit tests (67 engine + 8 regression) |

</details>

<details>
<summary><strong>Build from source</strong></summary>

```bash
./gradlew assembleDebug      # debug APK
./gradlew assembleRelease    # release APK (signed only when keystore secrets are present)
./gradlew test               # 75 unit tests
./gradlew lintDebug          # lint
```

Requires JDK 21, Android SDK 37 (`minSdk 26`).

</details>

## Design

Kalc is now **system-appearance driven**: Android chooses light or dark, and the app follows.
There is no in-app theme picker and no app-local palette to maintain. The visual language is
first-party and quiet — monochrome surfaces and keys, a single orange accent for the primary
action, circular keys in Basic mode and rounded-rectangle keys in Scientific mode, with rounded panels, no gradients or decorative colour. It reads as a
stock piece of the system rather than a themed calculator. The keys use Apple Calculator's three
tiers — graphite digits, light-gray utilities with dark ink, orange operators with white glyphs —
and the typeface is bundled Inter, an open stand-in for SF Pro, so it never falls back to Roboto.

The whole presentation layer was rebuilt from scratch against `KalcDesign`, one contract for shapes,
press springs and screen transitions. Calculator, History, Settings and Tools all share it: keys dip
on press with a haptic tick, results animate in, Settings pushes and pops like a navigation stack,
and sheets use Apple-style modal presentation. Reduce Motion collapses every one of those animations.

Spacing, radius, type and touch targets come from
[kraft-foundation](https://github.com/kedharsairam/kraft-foundation), which is also where the
standard this app is built to is written down. It targets **standard 1.0.0**, and
`kraft-lint` in that repository is what checks it. The calculator's own display scales
(`DisplayFontSizes`, `CalculatorFontSizes`) stay local because a readout and keypad digits are
content typography, not chrome; where they match a shared step, they take their sizes from
`KraftTypeScale`.

The layout is deliberately spare: there is no app bar. A quiet top row holds the Basic/Sci
control and one overflow menu for Tools, History and Settings; the readout occupies only the space
it needs and the keypad takes the rest. Key shape is unchanged — rounded squares at
`KraftRadius.Standard`, never circles.

The adaptive app icon follows the same language: an orange squircle with a subtle key-disc and a
white equals glyph.

The widget uses the same language: system surface, hairline separator, a large idle readout
and one orange **Open** action. It opens Kalc; it does not calculate on the home screen.

Kalc is the fourth of nine apps to move. Its toolchain moved with it: Gradle 8.11.1 →
9.7.1, AGP 8.9.1 → 9.3.1, Kotlin 2.1.0 → 2.2.10, SDK 36 → 37, matching the rest of the
portfolio.

## Support

If you enjoy Kalc, buy me a coffee:

<p align="center">
  <a href="https://buymeacoffee.com/kedhartech"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" width="182"></a>
</p>

## License

[MIT](LICENSE)
