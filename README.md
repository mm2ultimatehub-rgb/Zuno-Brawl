# ZUNO BRAWL

Zuno Brawl is being developed toward a Tale Stars-style **authorized private client experience**. The long-term target is a polished Android client with a game lobby, character selection, modes, social features, a configurable Mod Center, and real matches hosted by an independently operated server or an officially authorized service.

This repository is **not** a patcher for the official Brawl Stars app. It will not inject into the official game, bypass anti-cheat, manipulate official matchmaking, or provide competitive cheats. Any integration with Supercell services, game assets, trademarks, or original client code is gated on written authorization and approved technical documentation.

## Current repository state

- Native Android app using Kotlin and Jetpack Compose.
- Original offline arena with bot opponents, three selectable Zuno characters (NOVA, BRONT and PULSE), three game modes (Survival, Time Attack and Target Range) and three obstacle-based maps (Turquoise Yard, Rusty Foundry and Crystal Rift).
- Character-specific health, movement, attack values and special abilities.
- In-match Quick Menu with pause/resume, local practice controls and saved profiles.
- Persistent local practice settings, named configuration profiles and match statistics.
- Live update-loop FPS, match timer, score and elimination HUD.
- Map-aware movement and projectile collision, plus obstacle-aware bot movement and character dash.
- Dark turquoise Zuno visual identity.

The app is now a more complete **offline vertical slice**, but it is still not a Tale Stars-compatible client, official Brawl Stars patch, or online multiplayer product.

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

Requirements: JDK 17, Android SDK 35 and Gradle 8.9.

    gradle :app:testDebugUnitTest
    gradle :app:assembleDebug
    gradle :app:assembleRelease

The CI workflow always uploads an installable debug APK. It also uploads a production-signed Release APK when all four repository Actions secrets are configured: `KEYSTORE` (base64-encoded JKS/PKCS12 file), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`. The keystore must never be committed to the repository. See [docs/BUILD_AND_SIGNING.md](docs/BUILD_AND_SIGNING.md).

## Development rules

- Do not copy proprietary client code or assets without a license.
- Do not add Frida hooks, anti-cheat evasion, aimbots, ESP, speed hacks, or other competitive cheats.
- Keep gameplay rules and match outcomes server-authoritative for online play.
- Keep offline practice clearly separated from online matchmaking.
- Do not publish a release APK until install, launch, gameplay and network tests pass.
