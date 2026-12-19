# Atlas Grid: World Expedition — Visual Source of Truth

> **Mandatory Visual Bar:** These 8 regenerated mockups are the **authoritative visual target** for every Android screen in *Relic Grid: World Expedition*. Do **not** fall back to flat minimalist wireframes, plain `drawRect` silhouettes, or thin outline icons. Match this rich, tactile, painterly hybrid-casual craft (*Royal Match* / *Hearthstone* / luxury travel-adventure aesthetic) using real illustrated `.webp` assets combined with real-time Jetpack Compose `Canvas` bevel lighting and `BlendMode.Plus` glow effects.

---

## 1. Approved Reference Screens

| Screen | Reference Image | Key Visual Anchors |
| :--- | :--- | :--- |
| **Home Hub** | ![Home Hub](./mockups/01_home_hub.jpg) | 3D gold `RELIC GRID` title, starry compass sky, frosted gold `DAILY SEED` card (`7 DAY STREAK`), `NEW EXPEDITION`, `NO ADS`, `WORLD PASSPORT` (`4 / 14 STAMPS`: London, Paris, Istanbul, Baku), `HOME/MAP/RELICS/THEMES` |
| **World Map** | ![World Map](./mockups/02_world_map.jpg) | Winged gold `WORLD EXPEDITION`, metallic tier pills, dark-navy & gold cartographic globe, glowing flight route, `BAKU, AZERBAIJAN` · `ASIA · MEDIUM` · `TARGET SCORE: 1,950` · `FLY TO BAKU` |
| **London** *(Start · Europe Easy)* | ![London Gameplay](./mockups/03_gameplay_london.jpg) | Painterly Big Ben & Tower Bridge dusk reflection, ornate antique-brass header (`LONDON` / `EUROPE · EASY`), clean 4-slot brass Relic bar, mahogany & brass frame, 3D gem blocks, golden column beam |
| **Baku** *(Asia Medium)* | ![Baku Gameplay](./mockups/04_gameplay_baku.jpg) | Caspian dusk Flame Towers & Maiden Tower, fiery `×3 STREAK`, 3 glowing medallions (no captions), limestone & copper carpet-trim frame, engraved geometric cell reliefs, glowing ember runes |
| **Egypt** *(Africa Medium)* | ![Egypt Gameplay](./mockups/05_gameplay_egypt.jpg) | Desert sunset Pyramids & Sphinx, carved sandstone plaques (`EGYPT` / `AFRICA · MEDIUM`, `3,120 / 4,750`), clean recessed stone Relic sockets, sandstone 3-piece tray & buttons |
| **Tokyo** *(Asia Medium)* | ![Tokyo Gameplay](./mockups/06_gameplay_tokyo.jpg) | Neon-sakura Mt. Fuji & Tokyo Tower, falling petals, `×4 STREAK`, 4 glowing Relic medallions, cedar & rose-gold frame, 3D pedestal tray |
| **New York** *(Finish · America Hard)* | ![New York Gameplay](./mockups/07_gameplay_new_york.jpg) | Statue of Liberty, Empire State & fireworks, Art Deco brass & granite frame (`NEW YORK` / `HARD · AMERICA`), unobstructed glowing golden row shimmer |
| **Relic Draft** *(Next: Paris)* | ![Relic Draft](./mockups/08_relic_draft_paris.jpg) | Paris Eiffel Tower twilight backdrop, `CITY CLEARED` postage stamp, `NEXT: PARIS`, 3 painted ornate cards (`EIFFEL SPIRE` Rare, `FLAME BEACON` Epic, `TIDAL TOTEM` Common), embossed `REROLL` / `SKIP` |

---

## 2. Mandatory Compose & Asset Architecture

To reproduce this exact tactile, rich quality while keeping the Android APK/AAB compact (~15–20 MB), every destination screen uses layered rendering:

1. **Layers 1 & 2 — Painterly Illustrated City Backdrops (`res/drawable-nodpi/*.webp`):**
   - Each of the 14 cities ships a high-detail atmospheric WebP skyline illustration (sky, horizon glow, landmark architecture, water/dune reflection) scaled full-bleed behind the HUD.
   - Animated ambient light/weather overlays (mist motes, golden sand, rising Baku embers, sakura petals, fireworks) run on top via a lightweight 60fps `Canvas` particle emitter.
2. **Layer 3 — Ornate Architectural Board Frames & Engraved Empty Cells:**
   - Every city pairs a textured architectural frame (9-patch / bordered `.webp` or layered metallic shader stroke + corner ornaments: mahogany & brass for London, warm limestone & Azerbaijani copper carpet-trim for Baku, carved sandstone for Egypt, dark cedar & rose-gold for Tokyo, Art Deco brass & granite for New York).
   - Empty 8×8 grid slots render subtle recessed bevels plus optional engraved city motifs (e.g., Baku 8-point geometric star relief) at low contrast so placed blocks pop effortlessly.
3. **Layer 4 — 3D Glossy Beveled Gem Blocks & Additive Clear Beams (`Canvas`):**
   - Blocks render as **4-facet chamfered 3D gems**: soft ambient drop shadow, bright top/left bevel facets, deep bottom/right bevel facets, saturated jewel face with radial inner glow, and crisp top-left specular gleam.
   - Live **Golden Clear Preview** renders shimmering beams and spark motes using `BlendMode.Plus` additive lighting — never opaque flat rectangles.
   - Special board tiles (*Starlight*, *Ember*, *Diya Lamps*, *Pharaoh Stones*) draw animated glowing runes clearly visible inside unoccupied cells.
4. **Layer 5 — Ornate Metallic Relic Sockets & Painted Relic Cards:**
   - Equipped Relic medallions and Draft cards use richly illustrated `.webp` emblems inside ornate metallic/gem-set rarity frames (`Common` bronze, `Rare` sapphire, `Epic` gold filigree, `Legendary` radiant crown).
   - When a Relic triggers, its medallion pulses sequentially with scale bounce and additive light ring sweep matching `RelicTriggerEvent` order.

---

## 3. Non-Negotiable UI Cleanliness Invariants

- **Zero stage numbers anywhere in UI:** Never display `Stage 1`, `Stage 6`, `Stage 14`, `Final Stage`, or `Stage Cleared`. Use city names (`LONDON`, `BAKU`, `EGYPT`, `TOKYO`, `NEW YORK`), continent/difficulty capsules (`EUROPE · EASY`, `ASIA · MEDIUM`, `AFRICA · MEDIUM`, `AMERICA · HARD`), and `CITY CLEARED` on the Relic Draft stamp.
- **Zero fake F2P clutter:** No coins, dollar counters, energy/ticket pills, or player XP/level bars on any screen.
- **Clean Relic bar & sockets:** No slot numbers (`1..4`), no padlocks inside empty sockets, and no crowded text captions underneath gameplay medallions.
- **Unobstructed 8×8 board:** Never draw text banners (like `BROADWAY BONUS`) over playable grid cells — use pure golden glow/shimmer frames so every cell stays 100% readable.
- **Mock-data implementation note:** In code, the World Map connects the true 14-city progression order (`London → Paris → Berlin → Warsaw → Istanbul → Baku → New Delhi → Beijing → Hanoi → Bali → Egypt → Tokyo → Los Angeles → New York`), and Home Hub surfaces `CONTINUE · <CITY>` when an active run exists. The app title in code is **Atlas Grid** (replacing the early `RELIC GRID` mockup header), and city target scores follow the rebalanced progression curve in [GAME_DESIGN.md](./GAME_DESIGN.md) (`London 5,000 → … → New York 78,000`).
