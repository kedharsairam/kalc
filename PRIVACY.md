# Kalc Privacy Policy

**Last updated:** December 2026

## Overview

Kalc is a private calculator for Android. This document explains what data Kalc handles, how it is stored, and where it goes.

## Data We Collect

**We do not collect any data.**

Kalc does not collect, transmit, or share any user data. There are no analytics, no telemetry, no crash reports, no tracking pixels, and no advertising SDKs.

## Data We Store

Kalc stores the following data locally on your device:

### Calculation History
- Every calculation you perform is saved locally in a Room database (`kalc_history.db`).
- History entries are encrypted at rest using AES-256-GCM. The encryption key is stored in the Android KeyStore (`kalc_history_key_v2`), which uses hardware-backed storage when available.
- Each entry includes the expression, the result, and a timestamp.
- History is limited to a configurable maximum size (default 50 entries, configurable up to 500).
- You can clear history at any time from the History panel.

### Settings
- Your preferences (vibration toggle, decimal precision, history size) are stored locally using Android DataStore (`kalc_settings`).
- The expression, result and converter input are stored locally in a second DataStore (`kalc_app_state`) so they survive a restart. It is excluded from backup and device transfer.
- The last update check is cached locally in a third DataStore (`kalc_update`). It holds the release tag, download URL, notes, ETag and checksum. It is public release metadata, not personal data.
- Appearance follows the Android system light/dark setting; Kalc has no in-app theme picker. A theme value left over from an older build is ignored.
- DataStore files are plaintext protobuf files under `files/datastore/`; the settings and app-state files are excluded from backup and device transfer. None is used for secrets.

### Legacy Data
- If you used an earlier version of Kalc that stored history in SharedPreferences, your history is migrated to the encrypted Room database on first launch of v2.0.0+. The legacy SharedPreferences are cleared after migration.

## Data Sharing

**Kalc does not share any data with any third party.**

- `INTERNET` is used for two user-initiated requests: public currency rates from jsDelivr, and the latest release from the GitHub Releases API when you tap Check for updates. No personal data is sent. Rates are cached in memory for the session; the update response is cached on device with its ETag.
- No analytics or crash reporting SDKs are included.
- No advertising SDKs are included.
- No unique device identifiers are collected or stored.

## Backup and Transfer

- Calculation history, settings and app state are excluded from Android backup and device transfer. This prevents your calculation data from being copied to cloud backups or transferred to another device without your explicit action.
- Exclusion is configured in `backup_rules.xml` and `data_extraction_rules.xml`.

## Permissions

Kalc requests no permissions beyond what is required to function as a calculator:

- **One internet permission**, used only for currency rates and the manual update check.
- **No storage permission**, history and settings are stored in app-private storage.
- **No camera, location, contacts, or microphone permissions.**

## Security

- History encryption uses AES-256-GCM with a random 12-byte initialization vector per entry.
- The encryption key is generated and stored in the Android KeyStore, which provides hardware-backed security on supported devices.
- Encryption failures are propagated and no history row is written. Legacy `plain:` rows from older builds are re-encrypted on the next launch; plaintext is never written by this version.

## Updates

Kalc updates are distributed via GitHub Releases. Check for updates is manual: Kalc asks GitHub only when you tap it, then hands the download to your browser. There is no background check and no in-app installer. You can verify the downloaded APK against the published SHA-256 checksum from the update dialog.

## Contact

For questions about this policy, see the source code at [github.com/kedharsairam/kalc](https://github.com/kedharsairam/kalc).