---
name: city-pack-pipeline
description: >-
  Use when adding, updating, or polishing any of the 14 world destinations
  (skyline backdrops, board frames, palettes, ambient particles, board twists,
  or signature Relics) in Relic Grid: World Expedition.
---

# City Pack Pipeline

Follow this runbook whenever adding or updating a destination city on the
14-city route (`London → Paris → Berlin → Warsaw → Istanbul → Baku →
New Delhi → Beijing → Hanoi → Bali → Egypt → Tokyo → Los Angeles → New York`).

## Steps

1. **Read authoritative specs first**
   - Check the destination row in `docs/GAME_DESIGN.md` (Section 2 roster:
     continent, difficulty tier, internal `routeOrder`, target score, board
     twist, ambient particles, signature Relic).
   - Read `docs/VISUAL_SOURCE_OF_TRUTH.md` and inspect the closest approved
     reference mockup in `docs/mockups/*.jpg`.

2. **Generate & optimize painterly assets (`.webp`)**
   - Produce rich, illustrated, atmospheric artwork matching the mockups (never
     flat wireframes or plain `drawRect` silhouettes) for:
     - Full-bleed city skyline backdrop (`app/src/main/res/drawable-nodpi/bg_<city_id>.webp`)
     - Signature Relic medallion/card illustration (`app/src/main/res/drawable-nodpi/relic_<relic_id>.webp`)
     - Optional textured architectural board frame overlay if unique to the city
   - Convert PNG/JPG source art into optimized Android WebP using
     [convert_to_webp.py](./scripts/convert_to_webp.py):
     ```bash
     python3 .agents/skills/city-pack-pipeline/scripts/convert_to_webp.py \
       <input.png> app/src/main/res/drawable-nodpi/bg_<city_id>.webp \
       --max-width 1080 --quality 82
     ```
     For Relic emblems/medallions, use `--max-width 512 --quality 85`.

3. **Register `DestinationSpec`**
   - Add or update the city entry with: `id`, `displayName`, `country`,
     `continent`, `difficulty`, internal `routeOrder` (hidden in UI),
     `mapPosition`, `targetScore`, `palette`, `landmarkStyle`, `particleStyle`,
     `boardModifier`, and `signatureRelicId`.

4. **Implement pure Kotlin logic in `:core-engine`**
   - Implement the city's `StageModifier` twist and signature Relic hook inside
     `:core-engine` with **zero** `android.*` or `androidx.*` imports.
   - Add JUnit 5 unit tests covering normal line clears, simultaneous row +
     column clears, twist edge cases, and stacking with other Relics.

5. **Wire Compose rendering in `:app`**
   - Bind the WebP backdrop, textured architectural board frame, optional
     low-contrast engraved empty-cell motif, 4-facet 3D beveled gem blocks,
     `BlendMode.Plus` golden clear-preview beams, ambient particle emitter, and
     clean Relic sockets.
   - Confirm strict UI cleanliness invariants:
     - **Zero** stage numbers (`Stage 1`, `Stage 14`, `Final Stage`, `Stage Cleared`)
     - **Zero** fake F2P clutter (coins, dollars, energy/tickets, XP/level bars)
     - **Zero** text banners overlaid on playable 8×8 grid cells
     - **Zero** slot numbers, padlocks, or captions crowding the Relic bar

6. **Verify**
   - Run the `android-verify` skill (`.agents/skills/android-verify/scripts/verify_build.sh`).
   - If target score, twist mechanics, or Relic multipliers changed, also run
     the `relic-balance-check` skill.
