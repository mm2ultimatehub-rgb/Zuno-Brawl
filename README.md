# ZUNO BRAWL

ZUNO BRAWL is an original, standalone Android arena brawler prototype. It takes broad inspiration from mobile arena games while using its own code, visuals, gameplay loop and identity. It does not patch, hook, inject into, or modify Brawl Stars or any third-party game.

## First playable milestone

- Native Android app built with Kotlin and Jetpack Compose.
- Portrait top-down arena with a local player and four practice bots.
- Touch joystick movement and hold-to-fire controls.
- Bot movement and projectile attacks.
- Player health, bot health bars, scoring, eliminations and restart flow.
- Mod Center options that change this game only: practice auto-aim, training invulnerability, hitbox visualization, alternate player color, FPS label and bot difficulty.
- Dark turquoise Zuno theme.
- GitHub Actions workflow runs unit tests, builds an installable debug APK and stores it as a workflow artifact named **Zuno-Brawl-APK**.

## Build locally

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`. The CI workflow copies it to `Zuno-Brawl.apk`.

## Download the APK

Open the repository's **Actions** tab, select the latest successful **Android APK** run, and download the **Zuno-Brawl-APK** artifact. This first artifact is a debug-signed test build, not a production release.

## Planned milestones

1. Playable offline arena (current).
2. Character roster, individual abilities and selectable skins.
3. Map editor and saved custom game rules.
4. Local player progression and match history.
5. Independent online services and multiplayer after the offline game is stable.
6. Release signing and a tagged GitHub Release.

Online multiplayer and production signing are not included in the first milestone.

## Project structure

- `app/src/main/java/com/zuno/brawl/GameEngine.kt`: simulation, bot AI, projectiles and match state.
- `app/src/main/java/com/zuno/brawl/MainActivity.kt`: app navigation, game renderer, controls and Mod Center.
- `.github/workflows/android.yml`: tests and APK build pipeline.
