# ZUNO BRAWL MANAGER

ZUNO BRAWL MANAGER is an Android-first local APK workspace. Development continues in this repository.

## Current implementation (0.3.0)

- Native Android app built with Kotlin and Jetpack Compose.
- APK picker through Android's Storage Access Framework.
- Large APK files copied in buffered chunks into app-private storage; source APKs are not uploaded to GitHub or a remote service.
- APK manifest analysis: app label, package name, version name/code, minimum SDK and target SDK.
- Native library ABI discovery.
- SHA-256 checksum for the complete APK and SHA-256 signing-certificate fingerprints.
- Local APK library metadata persistence.
- APK export through Android's document picker.
- Dark turquoise Zuno interface.

## Development sequence

1. APK workspace: import, local storage, analysis, library and export.
2. APK inspection: expanded manifest, file tree, resources, native libraries and integrity checks.
3. Signing workspace: signing-key management, signature verification and output validation.
4. Build workspace: reproducible jobs, logs, cancellation and build history.
5. Compatibility and declarative module framework.
6. Patch Center, after the Manager foundation is complete.

## Scope

The Manager is designed to analyze, archive, sign and package APKs that the user owns or is authorized to modify. It does not implement anti-cheat evasion, unauthorized injection, or competitive cheats for a third-party live game. Third-party integrations must use documented authorization and supported interfaces.

## Build

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
gradle :app:assembleRelease
```

GitHub Actions uploads a debug APK. A signed release APK is uploaded when all four repository secrets are configured: `KEYSTORE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. Never commit the keystore.
