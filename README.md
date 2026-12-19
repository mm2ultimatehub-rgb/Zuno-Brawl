# ZUNO BRAWL MANAGER

ZUNO BRAWL MANAGER is an Android-first, local APK management and inspection workspace in the existing `mm2ultimatehub-rgb/Zuno-Brawl` repository.

## Current version: 0.4.0

- Import APK and XAPK files with Android's document picker into app-private storage.
- Extract the XAPK base APK and preserve split APK / Android OBB payloads in a local bundle, with path traversal and expanded-size safeguards.
- Report split and OBB counts; split-set installation and OBB deployment are not yet enabled.
- Stream large APK copies in 256 KB chunks and calculate SHA-256 without loading the whole file into memory.
- Atomic import with temporary-file cleanup after failure.
- Read manifest metadata: app label, package, version, minimum/target SDK and native ABI directories.
- Show whole-file SHA-256 and signing-certificate SHA-256 fingerprints.
- Keep a local APK library with search, selection and deletion.
- Inspect APK archive structure and warnings without extracting or executing content.
- Browse a bounded, searchable, read-only APK file tree.
- Re-check the APK SHA-256 before installation to detect changed files.
- Hand installation to Android's package installer using a scoped FileProvider URI; Android's unknown-apps permission and confirmation remain under system control.
- Export APKs through Android's document picker.
- Dark turquoise Zuno interface.

## How to use

1. Open **APK / XAPK DOSYASI SEÇ** and choose an APK or XAPK.
2. For XAPK, the manager analyzes the base APK and keeps split APK / OBB payloads in its private local bundle. It does not yet install a split set or deploy OBB data automatically.
3. Wait for import and metadata analysis to finish.
4. Select the APK in the local library to view its report.
5. Use **APK DOSYA AĞACINI GÖR** to search archive paths.
6. Use **APK'YI KUR** to hand the verified APK to Android's installer. If Android asks for permission, enable installs for ZUNO BRAWL MANAGER in system settings, return and tap install again.
6. Use **APK'YI DIŞA AKTAR** to save a copy, or delete it from the local library.

APK files remain in app-private storage and are not uploaded to GitHub or a remote service.

## Build and release

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
gradle :app:assembleRelease
```

Every successful GitHub Actions run uploads an installable debug APK as `Zuno-Brawl-debug`. A signed Release APK is published only if the repository has all four Actions secrets: `KEYSTORE` (base64 JKS/PKCS12), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. Never commit the keystore. Debug APK and signed Release APK are distinct artifacts.

## Scope

This Manager milestone covers local APK import, library management, metadata, read-only archive inspection, integrity fingerprint checks, installation handoff and export. It does not modify third-party app code, inject modules, or bypass app protections. A separate build/signing workspace for apps the user owns or is authorized to modify is a later feature; Patch Center follows only after the Manager foundation is stable.
