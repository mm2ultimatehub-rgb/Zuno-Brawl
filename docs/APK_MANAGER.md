# ZUNO BRAWL MANAGER

ZUNO BRAWL MANAGER is an Android-first, local APK management and inspection workspace in the existing `mm2ultimatehub-rgb/Zuno-Brawl` repository.

## Manager 0.3.1 — implemented

- Native Android interface built with Kotlin and Jetpack Compose.
- APK selection through Android Storage Access Framework.
- Large APK import in buffered 256 KB chunks into private app storage; no APK upload to GitHub or a remote service.
- Atomic import: temporary file, SHA-256 calculated during copy, final rename only after a complete copy, and cleanup after failure.
- APK manifest metadata: app label, package name, version name/code, minimum SDK and target SDK.
- Native ABI discovery.
- Whole-file SHA-256 and signing-certificate SHA-256 fingerprints.
- On-device APK library with selection, metadata persistence and deletion.
- Export through Android's document picker.
- Read-only APK archive integrity report: manifest/DEX/native counts, uncompressed size, duplicate paths, unsafe paths and structural warnings.
- Read-only, searchable APK file tree, with path safety filtering and bounded listing (3,000 archive entries / 500 visible matches).
- Dark turquoise Zuno interface.

## Build and release

The GitHub Actions workflow runs unit tests, builds an installable debug APK and publishes it as the `Zuno-Brawl-debug` artifact. A signed Release APK is also built and published only when all four repository Actions secrets are configured:

- `KEYSTORE` — Base64-encoded keystore file
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

The keystore must never be committed to the repository. A successful debug build does not mean a signed release exists; check the workflow artifacts for the signed release artifact.

## Scope and safety

This Manager milestone handles APK import, local storage, metadata, read-only archive inspection, export and deletion. It does not rewrite or repackage third-party APKs, modify executable code, inject modules, or bypass app protections. A separate authorized build/signing workflow for user-owned apps can be added as a distinct milestone. The Patch Center remains a later phase, after this Manager foundation.

## Local build

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
gradle :app:assembleRelease
```
