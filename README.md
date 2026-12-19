# ZUNO BRAWL

Zuno Brawl is being developed toward a Tale Stars-style **authorized private client experience**. The long-term target is a polished Android client with a game lobby, character selection, modes, social features, a configurable Mod Center, and real matches hosted by an independently operated server or an officially authorized service.

This repository is **not** a patcher for the official Brawl Stars app. It will not inject into the official game, bypass anti-cheat, manipulate official matchmaking, or provide competitive cheats. Any integration with Supercell services, game assets, trademarks, or original client code is gated on written authorization and approved technical documentation.

## Current repository state

- Native Android app using Kotlin and Jetpack Compose.
- Existing offline arena prototype and practice bots.
- Dark turquoise Zuno visual identity.
- GitHub Actions Android build workflow.

The current offline arena is a prototype foundation, **not yet** the Tale Stars-style client requested for the final product.

## Target product

1. **Client shell:** branded startup, account/session flow, home lobby, profile, settings and navigation.
2. **Game hub:** mode browser, party/lobby flow, map and event cards.
3. **Character system:** roster, character details, loadouts and cosmetic skins using original or licensed assets.
4. **Mod Center:** safe client-side options such as UI themes, HUD layout, visual effects, accessibility and offline-practice settings. No unfair online advantages.
5. **Private backend:** authentication, player profiles, inventory, matchmaking, rooms, authoritative match state, progression and moderation.
6. **Live gameplay:** synchronized multiplayer only after the server protocol and gameplay simulation are implemented and tested.
7. **Release:** automated tests, signed release APK and versioned GitHub Releases.

## Authorization gate

Before any work that modifies or redistributes the official Brawl Stars client, uses proprietary assets, or connects to Supercell-operated services, obtain written permission and the relevant approved SDK/API/protocol documentation. Until then, development stays within original code, original/licensed assets, offline practice, and an independently controlled backend.

## Build locally

Requirements: JDK 17, Android SDK 35 and the Gradle wrapper supplied by the project.

    ./gradlew :app:testDebugUnitTest
    ./gradlew :app:assembleDebug

The CI workflow builds a debug APK for testing. A debug artifact is not a production-signed release.

## Development rules

- Do not copy proprietary client code or assets without a license.
- Do not add Frida hooks, anti-cheat evasion, aimbots, ESP, speed hacks, or other competitive cheats.
- Keep gameplay rules and match outcomes server-authoritative for online play.
- Keep offline practice clearly separated from online matchmaking.
- Do not publish a release APK until install, launch, gameplay and network tests pass.
