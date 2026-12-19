# Android Build and Release Signing

## Debug artifact

Every successful Android Actions run uploads an installable debug APK named `Zuno-Brawl-debug`. The debug variant uses the application ID suffix `.debug`, so it can coexist with a separately installed release variant.

## Optional signed Release APK

The workflow builds and uploads `Zuno-Brawl-release-signed` only when all four repository Actions secrets are present:

| Secret | Expected value |
|---|---|
| `KEYSTORE` | Base64-encoded JKS or PKCS12 keystore bytes |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing key alias |
| `KEY_PASSWORD` | Signing key password |

Create these under the repository's **Settings → Secrets and variables → Actions**. Do not commit the keystore or write passwords into source files.

The workflow decodes the keystore into the runner's temporary directory, injects the values into the Gradle release signing configuration, builds `assembleRelease`, and uploads the signed APK as a separate artifact. When any secret is missing, the signing steps are skipped; CI still builds and uploads the debug APK.

The `KEYSTORE` secret must be a base64 string, not a local file path. For example, create the value locally with:

    base64 -w 0 release.keystore

Copy that output directly into the `KEYSTORE` secret field. Never paste the keystore bytes or passwords into chat, issues, or commits.

## Versioning

The current app version is `0.2.0` with Android version code `2`. Increase both the version name and the integer version code when preparing a later distributable build. Android requires each published update to have a higher version code.
