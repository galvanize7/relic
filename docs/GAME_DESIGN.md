# Atlas Grid: World Expedition — Game & Technical Design Document

**Platform:** Android (minSdk 26 / Android 8.0+, targetSdk 35)  
**Stack:** Kotlin, Jetpack Compose (`Canvas` + optional AGSL `RuntimeShader` on API 33+), Coroutines/Flow, DataStore, JUnit 5  
**Mode:** Portrait one-thumb, offline-first, deterministic Daily Seed

---

## 1. Core Concept & Player Loop

*Atlas Grid: World Expedition* combines the instant 3-second readability of an **8×8 block placement puzzle** (*Block Blast!*) with the build-crafting dopamine of **4-slot Relic synergies** (*Balatro Lite*) and a **World Expedition Passport** where every cleared stage flies the player to an iconic world landmark.

```mermaid
flowchart LR
    A["Home & Daily Seed Hub"] --> B["Stage Play (8x8 Board)"]
    B --> C{"Target Score Reached?"}
    C -- "No (Moves Left)" --> B
    C -- "No (Stuck)" --> D["Out-of-Moves Revive (4x4 Blast) or Run Summary"]
    C -- "Yes" --> E["Stamp Passport & Relic Draft (Pick 1 of 3)"]
    E --> F["Fly to Next World Destination"]
    F --> B
```

### Core Board Rules & "Juice"
- **8×8 portrait grid** with a **3-piece bottom tray**.
- **Thumb-lift drag-and-drop:** Lifting a tray piece offsets it upward (`~64dp`) so the thumb never obscures placement; includes **tap-piece → tap-cell** accessibility fallback.
- **Magnetic snap + Live Golden Clear Preview:** Hovering a valid placement highlights every row and column that will clear in shimmering gold *before* release.
- **Fair Tray Generator:** Deterministic PRNG guaranteeing at least 1 of the 3 spawned pieces fits the current board state (with gentle anti-frustration weighting when board occupancy > 65%).
- **Per-Stage Utilities:** `Undo` (1 free), `Swap Tray` (1 free), and `4×4 Center Blast Revive` (1 per run) — each cleanly doubles as an optional rewarded-ad hook once free charges are spent.

### UI Chrome & Cleanliness Rules
- **Authoritative Visual Bar:** Match the rich, ornate, painterly style in [VISUAL_SOURCE_OF_TRUTH.md](./VISUAL_SOURCE_OF_TRUTH.md) — real illustrated `.webp` skylines/cards, textured architectural board frames, engraved empty-cell motifs, 3D beveled gem blocks, and `BlendMode.Plus` glow effects. Never fall back to flat minimalist wireframes.
- **No stage numbers anywhere in UI:** Never display `Stage 1`, `Stage 14`, `Final Stage`, or `Stage Cleared`. Show only the destination name (`LONDON`, `BAKU`, `EGYPT`, `TOKYO`, `NEW YORK`) and continent/difficulty pill (`EUROPE · EASY`, `ASIA · MEDIUM`, `AFRICA · MEDIUM`, `AMERICA · HARD`). Use `CITY CLEARED` on the Relic Draft stamp.
- **Zero fake F2P clutter:** No coins, energy/tickets, or player XP/level bars anywhere in the HUD or map.
- **Consistent HUD & board chrome:** Every city keeps clean ornate Relic sockets (no slot numbers, padlocks, or caption labels crowding the bar), an unobstructed 8×8 grid (never overlay text banners across board cells), and a sculpted 3-piece tray with embossed `UNDO` and `SWAP` buttons.

---

## 2. World Expedition Map & 14-City Global Route

Players progress along an **interactive World Expedition Map** that traces their flight path across the globe from **London (Start)** to **New York (Finish)**, grouped by **Continent Difficulty Tiers**:

- **Europe — Easy (Stages 1–5):** Gentle score targets, clean onboarding, light helpful board twists.
- **Asia & Africa — Medium (Stages 6–12):** Escalating score curves, richer location tile twists, strategic Relic synergies.
- **America — Hard (Stages 13–14):** High-stakes finale stages with tighter piece-generation pressure, dual-twist boards, and high Relic combo ceilings.

```mermaid
flowchart LR
    subgraph EU["Europe · Easy"]
        L1["1. London (Start)"] --> L2["2. Paris"] --> L3["3. Berlin"] --> L4["4. Warsaw"] --> L5["5. Istanbul"]
    end
    subgraph AA["Asia & Africa · Medium"]
        L5 --> L6["6. Baku"] --> L7["7. New Delhi"] --> L8["8. Beijing"] --> L9["9. Hanoi"] --> L10["10. Bali"] --> L11["11. Egypt (Pyramids)"] --> L12["12. Tokyo"]
    end
    subgraph AM["America · Hard"]
        L12 --> L13["13. Los Angeles"] --> L14["14. New York (Finish)"]
    end
```

### World Map Screen Behavior
- **Visual Route:** Stylized vintage-modern dark navy & gold globe map with glowing flight arcs connecting each city pin.
- **Pin States:** Completed cities show a stamped gold pin + best score; the active city pulses with its landmark icon and a **FLY TO \<CITY\>** CTA card at the bottom; locked cities display a muted pin along the upcoming route.
- **Continent Chapters:** Top pill bar (`Europe · Easy`, `Asia & Africa · Medium`, `America · Hard`) lets players pan between chapters and track Passport Stamp completion (`X / 14`).

> [!TIP]
> **Visual Hierarchy Rule:** Scenic landmark backdrops sit in a muted, atmospheric upper sky zone, while the 8×8 board uses crisp high-contrast framing and beveled blocks so 3-second gameplay readability is always 100%.

### Complete 14-Destination Roster (v1.0)
*(Note: `Order` is internal route progression only — never displayed as a stage number in UI.)*

| Order | City | Continent | Difficulty | Target Score | Visual Motif & Board Frame | Ambient Particles | Signature Location Twist | Signature Local Relic |
| :-: | :--- | :--- | :---: | :---: | :--- | :--- | :--- | :--- |
| **1** | **London** *(Start)* | Europe | Easy | 5,000 | Twilight indigo-amber sky, Big Ben & Tower Bridge; dark mahogany & brass frame; crimson / navy / brass / emerald blocks | Soft mist & warm lantern motes | **Classic Onboarding** (clean 8×8 board to learn controls & golden clear preview) | **Big Ben Chime** *(Common)*: Every 4th placement grants +80 pts & clears 1 block |
| **2** | **Paris** | Europe | Easy | 7,000 | Rose-twilight sky, Eiffel Tower & Seine reflection; wrought-iron & limestone frame; champagne / burgundy / cobalt / mint blocks | Floating golden sparkles | **Starlight Cells** (2 glowing Eiffel star tiles; clearing through one gives ×1.5 flare) | **Eiffel Spire** *(Rare)*: Vertical column clears score ×2 |
| **3** | **Berlin** | Europe | Easy | 9,500 | Crisp dusk skyline, Brandenburg Gate & TV Tower; brushed steel & Bauhaus warm concrete frame; amber / cobalt / crimson / slate blocks | Subtle glowing skyline sparks | **Archway Bonus** (clearing the top or bottom row grants +120 Bauhaus bonus) | **Brandenburg Keystone** *(Common)*: Outer-row clears give +150 pts |
| **4** | **Warsaw** | Europe | Easy | 12,500 | Golden-hour Vistula sky, Old Town Castle & Palace of Culture; warm brick & amber-gold frame; Baltic amber / royal red / teal / cream blocks | Drifting golden autumn leaves | **Mermaid Shield** (1 free extra Undo charge + +25% bonus on 2+ line clears) | **Warsaw Amber** *(Rare)*: Multi-line clears gain +100 pts per cleared line |
| **5** | **Istanbul** | Europe *(Gateway)* | Easy | 16,000 | Bosphorus sunset domes & Galata Tower; Iznik cobalt-ceramic & gold tile frame; turquoise / sapphire / crimson / saffron blocks | Warm sunset embers & gulls | **Two-Continents Cross** (clearing a row AND column together grants ×2 bridge bonus) | **Bosphorus Compass** *(Epic)*: Cross-clears (row + col) score ×2.5 |
| **6** | **Baku** | Asia | Medium | 20,000 | Caspian dusk violet-teal sky, Flame Towers & Maiden Tower; limestone & Azerbaijani copper carpet-trim frame; flame-amber / caspian-teal / pomegranate / gold blocks | Rising warm embers & water shimmer | **Land of Fire Embers** (2 Ember tiles; clearing through one scorches 1 adjacent block for bonus pts) | **Flame Tower Beacon** *(Epic)*: Multi-line clears blast 2 extra cells + ×2 bonus |
| **7** | **New Delhi** | Asia | Medium | 24,500 | Warm saffron-rose twilight, India Gate & Lotus Temple; carved red sandstone & brass frame; marigold / lotus-pink / peacock-teal / gold blocks | Floating festival lantern sparks | **Festival Lamps** (3 Diya lamp tiles; lighting all 3 via clears triggers +350 Diwali burst) | **Lotus Medallion** *(Rare)*: Every 3rd line clear triggers a +200 bloom bonus |
| **8** | **Beijing** | Asia | Medium | 29,500 | Imperial dusk crimson-gold sky, Temple of Heaven & Great Wall ridge; lacquered vermilion & jade frame; imperial-red / jade / gold / obsidian blocks | Drifting red-gold lantern embers | **Dragon Line** (every 5th turn highlights 1 golden dragon row/column for ×2 score) | **Jade Dragon Seal** *(Epic)*: 4+ tile shapes score double + +40 pts per clear |
| **9** | **Hanoi** | Asia | Medium | 35,000 | Misty emerald dawn, Hoan Kiem Turtle Tower & Old Quarter lanterns; dark bamboo & warm lacquer frame; emerald / lotus-gold / vermilion / jade blocks | Soft lantern glow & rising mist | **Lantern Chain** (consecutive-turn clears add +20% extra streak ramp) | **Hoan Kiem Lantern** *(Rare)*: Consecutive clear streaks scale 1.5× faster |
| **10** | **Bali** | Asia | Medium | 41,000 | Tropical sunset, Tanah Lot sea temple & palm silhouettes; carved volcanic stone & teak frame; coral / lagoon-teal / hibiscus / sun-gold blocks | Drifting frangipani petals & fireflies | **Tidal Wave** (clearing 3+ lines at once washes away 3 random crowded blocks) | **Tidal Totem** *(Rare)*: Every block placed gives +15 pts; 3+ line clears +300 |
| **11** | **Egypt (Pyramids)** | Africa | Medium | 48,000 | Sunset desert sky, Great Pyramids & Sphinx; carved sandstone & gold frame; gold / terracotta / lapis / turquoise blocks | Drifting golden sand motes | **Pharaoh Stones** (4 ancient sandstone blocks pre-placed; clearing them awards +150 each) | **Scarab Seal** *(Epic)*: Edge/corner line clears score ×2.5 |
| **12** | **Tokyo** | Asia | Medium | 56,000 | Neon-sakura twilight, Mt. Fuji & Tokyo Tower; sleek cedar-obsidian & neon-rose trim frame; sakura-pink / cyber-cyan / indigo / gold blocks | Falling sakura petals & soft neon bokeh | **Neon Overdrive** (placing all 3 tray pieces without missing a clear triggers ×2 overdrive) | **Sakura Katana** *(Epic)*: Full-tray clears slice 1 extra row or column at 50% fill |
| **13** | **Los Angeles** | America | Hard | 66,000 | Synth-sunset palm skyline, Griffith Observatory & Hollywood hills; Art Deco gold & midnight velvet frame; sunset-magenta / palm-teal / gold / violet blocks | Golden spotlight beams & dusk dust | **Spotlight Pressure** (5 pre-placed obstacles + 2 high-value Spotlight tiles worth ×2.5) | **Golden Reel** *(Epic)*: Each unique Relic triggered in a turn adds +0.5× multiplier |
| **14** | **New York** *(Finish)* | America | Hard | 78,000 | Electric night skyline, Statue of Liberty & Empire State; Art Deco brass & granite frame; liberty-mint / skyline-gold / ruby / midnight-blue blocks | City lights shimmer & fireworks on clear | **Grand Finale Rush** (6 pre-placed obstacles + rotating golden Broadway line + high-combo ceiling) | **Liberty Crown** *(Legendary)*: All Relic multipliers gain +0.5× & final clear triggers fireworks |

> [!NOTE]
> **Optional Cozy / Pure Themes:** Players can also unlock & equip standalone board themes (e.g., *Scandinavian Wood & Ceramic* light mode or *OLED Obsidian*) from the **Themes** tab while keeping Expedition progression.

---

## 3. Data-Driven Destination & Art System (Kotlin + Compose)

To match the rich, tactile visual bar in [VISUAL_SOURCE_OF_TRUTH.md](./VISUAL_SOURCE_OF_TRUTH.md) while keeping the APK compact (~15–20 MB), every destination combines **real illustrated WebP assets** with **real-time Jetpack Compose `Canvas` 3D bevel lighting and `BlendMode.Plus` glow effects** across **5 clean Compose layers**:

```mermaid
flowchart TD
    L1["Layer 1 & 2: Painterly Illustrated City Backdrop (.webp in res/drawable-nodpi/)"]
    L2["Layer 3: Ambient Weather & Light Particles (60fps Canvas Loop + BlendMode.Plus)"]
    L3["Layer 4: Ornate Textured Board Frame (.webp / Nine-Patch) + Engraved Empty Cells + 3D Beveled Gem Blocks"]
    L4["Layer 5: Ornate Metallic HUD, 4-Slot Illustrated Relic Medallions, Sculpted 3-Piece Tray & Popups"]
    L1 --> L2 --> L3 --> L4
```

```kotlin
enum class Continent { EUROPE, ASIA, AFRICA, AMERICA }
enum class DifficultyTier { EASY, MEDIUM, HARD }

data class MapPoint(val xFraction: Float, val yFraction: Float)

data class DestinationSpec(
    val id: String,                     // e.g. "london", "paris", "baku", "new_york"
    val displayName: String,            // "Baku" (never prefixed with a stage number in UI)
    val country: String,                // "Azerbaijan"
    val continent: Continent,           // EUROPE, ASIA, AFRICA, AMERICA
    val difficulty: DifficultyTier,     // EASY, MEDIUM, HARD
    val routeOrder: Int,                // Internal progression only (1..14, hidden in UI)
    val mapPosition: MapPoint,          // Normalized pin coordinate on the World Map
    val targetScore: Int,
    val palette: DestinationPalette,    // frameOuter, frameAccent, emptyCellTint, blockColors[4]
    val landmarkStyle: LandmarkId,      // Painterly illustrated city skyline WebP + animated glow accent
    val particleStyle: ParticleStyle,   // MIST, SPARKLES, LEAVES, EMBERS, LANTERNS, PETALS, SAND, FIREWORKS
    val boardModifier: StageModifier,   // NONE, STARLIGHT_CELLS, ARCHWAY_BONUS, MERMAID_SHIELD, CROSS_BRIDGE, EMBER_CELLS, DIYA_LAMPS, DRAGON_LINE, LANTERN_CHAIN, TIDAL_WAVE, PHARAOH_STONES, NEON_OVERDRIVE, SPOTLIGHT_PRESSURE, FINALE_RUSH
    val signatureRelicId: String
)
```

- **3D Gem Block Renderer & Lighting:** Every block renders drop shadow, 4 chamfered bevel facets (bright top/left, deep bottom/right), radial inner jewel face, and crisp top-left specular gleam; live Golden Clear Preview beams use `BlendMode.Plus` additive glow.
- **AGSL Shaders (API 33+):** Used selectively for subtle Caspian water shimmer, twilight sky glow, and golden clear sweep, with automatic zero-crash `Canvas` gradient fallbacks on Android 8–12 (API 26–32).

---

## 4. Relic Engine & Deterministic Scoring Pipeline

To prevent runaway exploits or confusing interactions when 4 Relics trigger together, scoring runs through a strict, deterministic **event pipeline** in `:core-engine`:

1. **`OnPiecePlaced`** — Base placement points (`tiles × 10`), flat per-tile Relic bonuses (e.g., *Tidal Totem*), and turn-counter triggers (e.g., *Big Ben Chime* every 4th turn).
2. **`OnLinesCleared`** — Detect all full rows & columns simultaneously, trigger location tile twists (*Starlight*, *Ember*, *Diya Lamps*, *Pharaoh Stones*), and collect triggered Relic effects (e.g., *Scarab Seal*, *Bosphorus Compass*).
3. **`OnScoreCompute`** — Apply **additive bonuses first**, then **multiplicative Relic multipliers** (with clear per-trigger animated medallion pulses and floating breakdown callouts like `×2.5 SCARAB!`), then **streak multiplier**.
4. **`OnPostClearEffects`** — Secondary board blasts (e.g., *Flame Tower Beacon* / *Sakura Katana*), checking if secondary clears complete additional lines.
5. **`OnDestinationCheck`** — Check destination target score reached → emit `DestinationClearedEvent` (triggering Passport Stamp + Relic Draft reading `CITY CLEARED`).

Each Relic emits structured `RelicTriggerEvent` items so the Compose UI animates each equipped Relic medallion pulsing in exact sequence as the score climbs.

---

## 5. Clean Modular Android Architecture

```text
relic-grid/
├── core-engine/                  # Pure Kotlin JVM module (NO Android dependencies!)
│   ├── model/                    # BoardState, Cell, Piece, Relic, DestinationSpec, RunState
│   ├── engine/                   # GameEngine, FairTrayGenerator, RelicPipeline, StageModifierLogic
│   ├── seed/                     # Deterministic PRNG + DailySeed (YYYYMMDD)
│   └── test/                     # JUnit 5 rule tests + Monte Carlo BalanceSimulatorTest
├── core-data/                    # Persistence & settings
│   ├── storage/                  # Proto/JSON DataStore for auto-save/resume, Passport, Daily Streak
│   └── repository/               # RunRepository, ProgressionRepository, SettingsRepository
├── core-feedback/                # Tactile polish
│   ├── haptics/                  # VibrationEffect wrappers (snap, clear, combo, relic pulse)
│   └── audio/                    # SoundPool + procedural pitch-climbing combo synth
└── app/                          # Jetpack Compose Android app
    ├── ui/theme/                 # Destination palettes + Cozy/OLED themes
    ├── ui/components/            # CanvasBoard, PieceTray, DestinationBackdrop, ParticleLayer, RelicBar
    ├── ui/screens/               # HomeHubScreen, WorldMapScreen, GameScreen, RelicDraftModal, CodexScreen
    ├── monetization/             # AdsController, BillingController, PlayGamesController (with Test/NoOp impls)
    └── MainActivity.kt           # Edge-to-edge portrait host + lifecycle auto-save
```

### Why This Architecture Pays Off
- **Millisecond testing:** `:core-engine` runs pure JVM tests without an emulator—we can simulate 1,000+ runs across the full 14-city route (`London → Paris → … → Baku → … → Egypt → Tokyo → LA → New York`) in under 2 seconds to tune difficulty curves per continent tier.
- **Instant save/resume:** Because `RunState` is an immutable serializable snapshot, backgrounding the app saves automatically and resumes mid-turn with zero data loss.
- **Clean Play Store integration:** AdMob, Google Play Billing, and Play Games Services live behind interfaces so the app builds and runs offline immediately, then switches cleanly to production IDs when you're ready for Play Closed Testing.

---

## 6. Build Milestones

1. **M1 — Foundation, Core Engine & Playable London:** Multi-module Gradle setup, pure `:core-engine` (8×8 board, Fair Tray Generator, Golden Clear Preview, Undo/Swap, unit tests), unified stage-free Compose HUD + drag-and-drop board with thumb-lift offset, and playable **London** (`EUROPE · EASY`) → compiles to an installable debug `.apk`.
2. **M2 — World Expedition Map, Relic Pipeline & Europe (Easy):** Deterministic Relic hook pipeline, **World Expedition Map** (14 pins + flight path + continent filter pills + city preview card), `CITY CLEARED` Relic Draft modal, and all 5 **Europe · Easy** cities (**London, Paris, Berlin, Warsaw, Istanbul**) with custom landmarks, twists, and signature Relics.
3. **M3 — Asia/Africa (Medium), America (Hard) & Balance Simulator:** All 7 **Asia & Africa · Medium** cities (**Baku, New Delhi, Beijing, Hanoi, Bali, Egypt Pyramids, Tokyo**), both **America · Hard** finale cities (**Los Angeles, New York**), and JVM Monte Carlo balance simulator tuning curves across all 3 continent tiers.
4. **M4 — Tactile Juice, Audio, Daily Seed & Persistence:** Ambient/clear particles, hit-shake, floating score callouts, `VibrationEffect` haptics, procedural + sample SFX, **Home & Daily Seed Hub** (no coins/tickets/XP clutter), standalone themes (*Scandinavian Wood*, *OLED Obsidian*), and DataStore auto-save/resume.
5. **M5 — Ethical Monetization, Play Services & Store Launch:** AdMob rewarded ad hooks (official Google test IDs), Google Play Billing ("Remove Ads / World Pass" one-time IAP), Play Games leaderboards/achievements behind clean interfaces, signed release `.aab` + R8 shrinking, store listing graphics, privacy policy, and 12+ tester / 14-day Play Closed Testing gate.
