# Tale Stars Research Notes for Zuno Brawl

Research snapshot: 2026-12-19

## What Tale Stars appears to be

Tale Stars' own public feature pages and announcement channel describe it as a modification/cheat layer for the Brawl Stars client, not as a separately documented, independently operated private-server game. Its public material describes client-side feature categories, configuration updates, compatibility work after Brawl Stars client updates, and platform-specific installation/update behavior.

The exact internal implementation is not publicly documented. This repository must not treat guesses about injection, patching, memory access, protocol handling, or server communication as verified facts.

## Publicly described feature families

- General/information: FPS and ping indicators, player/profile information, event information and convenience overlays.
- Visual/personalization: interface appearance, themes, cosmetic presentation and visual effects.
- Battle overlays: informational indicators related to battle state, timing, hitboxes and projectile/tracer visualization.
- Configuration: individual option settings, saved configurations and configuration sharing.
- Advanced gameplay manipulation: public material also advertises automation and competitive-advantage features. These are intentionally excluded from Zuno Brawl's online feature scope.

Feature names and availability can change between Tale Stars releases. Do not assume every advertised feature works on every game version or platform.

## Zuno Brawl implementation mapping

| Research area | Zuno implementation direction | Scope |
|---|---|---|
| Quick menu | Floating, movable local overlay with category tabs | Zuno's own app only |
| General panel | FPS/frame-time, connection status when a real backend exists | Informational |
| Visual settings | Theme, HUD scale, effects, accessibility | Local presentation |
| Battle information | Timers and state indicators derived from Zuno's own match model | Own game only |
| Configurations | Save/load named profiles, import/export validated settings | Local profiles first |
| Practice tools | Bot difficulty and training-only assistance | Offline practice only |
| Online matches | Server-authoritative match simulation | Independent/authorized backend |

## Explicit exclusions

- Do not inject into, patch, hook, or redistribute a modified official Brawl Stars binary without written authorization and approved technical documentation.
- Do not implement anti-cheat evasion, packet manipulation, matchmaking manipulation, ESP, aimbot, automated dodging, speed hacks, or attack automation for official online matches.
- Do not copy proprietary source code, assets, UI art, names, or branding without a license.
- Do not claim compatibility with Tale Stars or Brawl Stars based on an offline prototype.

## Authorization checklist

Before an official-client integration is considered, obtain written permission that explicitly covers:

1. Modification and redistribution of the official client, if requested.
2. Use of Brawl Stars names, trademarks, characters, maps, audio, art and other assets.
3. Access to any official SDK, API, test environment or multiplayer protocol.
4. Whether online play, private testing, overlays, and feature toggles are permitted.
5. Distribution channels, signing requirements, security review and support obligations.

A general statement of permission to make a fan project is not automatically permission to modify or redistribute the official game client.

## Current implementation status

The repository currently contains a more complete offline Android vertical slice: three original selectable characters with distinct stats and special abilities, three modes, three obstacle-based arenas, an in-battle Quick Menu, pause/resume, named local configuration profiles, persistent practice settings, local match history, and live match HUD instrumentation. This is still not a Tale Stars-compatible client, not a Brawl Stars patch, and not online multiplayer.
