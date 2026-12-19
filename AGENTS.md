---
description: Always-on project rules for Atlas Grid: World Expedition (Android, Kotlin + Jetpack Compose).
---

# Atlas Grid: World Expedition — Workspace Rules

Before designing, generating, or editing **any** UI screen, theme, board component, Relic card, or drawable asset in this repository, read `docs/VISUAL_SOURCE_OF_TRUTH.md` and inspect the matching reference mockups in `docs/mockups/*.jpg`.

## Mandatory Visual Quality Bar
1. **Rich, ornate, tactile hybrid-casual craft only.** Match `docs/mockups/01_home_hub.jpg` through `08_relic_draft_paris.jpg` — painterly illustrated `.webp` city skylines (`res/drawable-nodpi/`), textured architectural board frames (mahogany & brass, limestone & copper, carved sandstone, cedar & rose-gold, Art Deco brass & granite), subtle engraved reliefs inside empty cells, 3D 4-facet beveled gem blocks with specular gloss highlights, `BlendMode.Plus` additive golden clear beams/particles, and richly illustrated Relic medallions/cards.
2. **Never ship flat wireframe UI.** Do not substitute plain `drawRect` city silhouettes, flat solid-color squares, or thin outline-only Relic icons for the approved rich aesthetic.

## Strict UI Cleanliness Rules
- **No stage numbers anywhere in UI.** Never render `Stage 1`, `Stage 6`, `Stage 14`, `Final Stage`, or `Stage Cleared`. Always display the city name (`LONDON`, `BAKU`, `EGYPT`, `TOKYO`, `NEW YORK`) + continent/difficulty pill (`EUROPE · EASY`, `ASIA · MEDIUM`, `AFRICA · MEDIUM`, `AMERICA · HARD`), and use `CITY CLEARED` on the Relic Draft stamp.
- **Zero fake F2P clutter.** Never add coins, dollars, energy/ticket counters, or player XP/level bars.
- **Clean Relic sockets.** Keep empty Relic sockets clean and recessed — no slot numbers (`1..4`), no padlocks, and no caption text underneath gameplay medallions.
- **Unobstructed 8×8 grid.** Never render text banners across playable board cells; communicate bonus rows/clears purely through shimmering golden glows and particles.

## Architecture Reminder
- `:core-engine` must remain pure Kotlin JVM with zero Android dependencies so JUnit 5 tests and Monte Carlo balance simulations run without an emulator.
- Follow the 14-city progression defined in `docs/GAME_DESIGN.md` (`London → Paris → Berlin → Warsaw → Istanbul → Baku → New Delhi → Beijing → Hanoi → Bali → Egypt → Tokyo → Los Angeles → New York`).

## Project Skills
- **`city-pack-pipeline`** (`.agents/skills/city-pack-pipeline/SKILL.md`) — Use when adding or updating any of the 14 destinations (painterly `.webp` asset conversion via `convert_to_webp.py`, `DestinationSpec`, twist, Relic, tests, and Compose wiring).
- **`android-verify`** (`.agents/skills/android-verify/SKILL.md`) — Use before commits/PRs to run `verify_build.sh` (`:core-engine` isolation, forbidden UI text scan, Gradle tests/build, and 20 MB APK budget check).
- **`relic-balance-check`** (`.agents/skills/relic-balance-check/SKILL.md`) — Use after changing piece weights, Fair Tray Generator logic, target scores, board twists, or Relic multipliers to verify balance curves and scoring invariants.
