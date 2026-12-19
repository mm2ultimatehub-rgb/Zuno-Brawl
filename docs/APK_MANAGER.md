# ZUNO BRAWL MANAGER

ZUNO BRAWL MANAGER is an Android-first local APK workspace. It is being developed in the existing `mm2ultimatehub-rgb/Zuno-Brawl` repository.

## Current implementation (0.3.0)

- Native Android app built with Kotlin and Jetpack Compose.
- APK picker using Android's Storage Access Framework.
- Large APK files are copied in buffered chunks into the app's private storage; the APK itself is not uploaded to GitHub or a remote service.
- APK manifest analysis: app label, package name, version name/code, minimum SDK and target SDK.
- Native library ABI discovery from APK contents.
- SHA-256 checksum for the complete APK and SHA-256 fingerprints for signing certificates.
- Local APK library metadata persistence.
- Export of an imported APK through Android's document picker.
- Dark turquoise Zuno interface.

## Manager development sequence

1. **APK workspace** — import, local storage, analysis, library, export. (Initial implementation committed; CI verification pending.)
2. **APK inspection** — expanded manifest, file tree, resource and native-library inspection, integrity checks.
3. **Signing workspace** — signing-key management with private-key protection, signature verification and output validation.
4. **Build workspace** — reproducible build jobs, logs, cancellation, output validation and build history.
5. **Compatibility and module framework** — declarative module manifests, target/version/hash constraints, dependency checks and safe capability boundaries.
6. **Patch Center** — added after the Manager foundation is complete, as requested.

## Important implementation boundary

The Manager can analyze, archive, sign and package APKs that the user owns or is authorized to modify. The project does not implement anti-cheat evasion, unauthorized injection, or competitive cheats for a third-party live game. Any third-party integration must stay within documented authorization and supported interfaces.

## Build

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
gradle :app:assembleRelease
```

The GitHub Actions workflow uploads a debug APK. It uploads a signed release APK when the repository has all four signing secrets configured: `KEYSTORE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. The keystore must never be committed to the repository.
