# Zuno Brawl — Product & Technical Blueprint

## Product definition

Build an Android client inspired by the experience and breadth of private Brawl-style projects: a cohesive lobby, selectable modes, player identity, character roster, cosmetic customization, and playable matches. Zuno Brawl must have its own identity and implementation.

This blueprint does not authorize use of Supercell intellectual property. Official-client modification, proprietary assets, and connections to official services remain blocked until written authorization and approved technical materials are available.

## Architecture

### Android client
- Kotlin + Jetpack Compose for navigation and UI.
- Presentation layer: Home, Play, Brawlers, Events, Club/Party, Profile, Shop (only licensed/original content), Settings and Mod Center.
- Domain layer: session, player profile, roster, loadout, matchmaking, room and match state.
- Data layer: repository interfaces and local persistence for preferences and cached profile data.
- Realtime transport isolated behind a MatchTransport interface so the backend protocol can evolve without coupling UI code.

### Independently operated backend
- Authentication/session service.
- Player profile and progression service.
- Inventory and cosmetic ownership service.
- Party/room and matchmaking service.
- Authoritative match simulation and event validation.
- Moderation, rate limiting, telemetry and abuse reporting.

The client must not decide authoritative online hits, damage, rewards, progression or match results. The server validates and broadcasts those outcomes.

### Match lifecycle
1. Sign in and load the player profile.
2. Select a mode and optionally create/join a party.
3. Request matchmaking or a private room.
4. Receive a room/session descriptor.
5. Connect through the transport adapter.
6. Exchange input intents; server simulates and broadcasts validated state.
7. Receive final result; backend persists progression and match history.

### Mod Center boundaries
Allowed initial options:
- HUD scale and placement.
- UI theme and color accents.
- Screen shake and visual-effect intensity.
- Audio and accessibility preferences.
- Offline practice controls such as bot difficulty and training invulnerability.
- Debug overlay for local development builds only.

Not included:
- Aimbot, auto-dodge, ESP, hitbox manipulation in online matches.
- Speed hacks, attack automation, packet tampering or matchmaking manipulation.
- Anti-cheat bypass, process injection or patching official binaries.

## Milestones

### M0 — Scope and repository audit
- Preserve the current offline prototype as a temporary practice scene.
- Document current app structure and build pipeline.
- Define licensing and authorization gate.

### M1 — Client shell
- Branded startup and navigation.
- Home lobby, profile, settings and placeholder mode cards.
- Responsive layouts and localization foundation.

### M2 — Game content model
- Original character definitions and ability data.
- Original maps and mode rules.
- Loadout and cosmetic data models.

### M3 — Private backend foundation
- Authentication and profile APIs.
- Room creation/joining and matchmaking queue.
- Server-authoritative state protocol.

### M4 — Multiplayer vertical slice
- One small mode, one original map and a limited roster.
- Reconnect handling, latency indicators and server validation.
- Automated integration tests.

### M5 — Expansion and release
- More modes, characters, maps, party/social features.
- Security, performance, accessibility and device testing.
- Signed release APK and release notes.

## Acceptance criteria

A milestone is not complete because a screen exists. Each feature must have working state, error/loading/empty states, tests where applicable, and a reproducible build. Multiplayer is not considered playable until two independent clients can join the same server-authoritative match and complete it reliably.


## Implementation snapshot — 2026-12-19

Completed in the current Android offline slice:
- Branded app navigation with Home, Battle, Mod Center, Character roster and Profile screens.
- Three original selectable characters with distinct stats and local special abilities.
- Battle Quick Menu that pauses the local simulation while settings are changed.
- Persistent active settings and named local profiles, including the selected character.
- Local match history with duplicate-result protection, best score, eliminations and total practice time.
- Live update-loop FPS and elapsed match timer.
- Unit tests covering the arena, character selection, abilities, cooldowns and pause behavior.

Still required before calling the full product complete:
- Original art, animation, multiple maps and a real mode selector.
- Account/session service and independent backend.
- Two-client server-authoritative multiplayer, matchmaking, party rooms and reconnect handling.
- Network/security/load tests and device-level gameplay QA.
- Release signing configuration in GitHub Actions secrets before production-signed APK output is available.


### Offline arena expansion — 2026-12-19
- Three original characters with separate health, movement, projectile and ability values.
- Three local modes with implemented rules: survival, 90-second time attack, and non-damaging target range.
- Three original arena layouts with map-specific obstacles affecting player movement, bot movement, projectiles and dash movement.
- Local settings and profiles persist character, mode and map selections.
- Practice match results are recorded locally with a match identifier to avoid duplicate writes.
- Automated tests cover mode completion, target range safety, character abilities, pause behavior and map selection.
