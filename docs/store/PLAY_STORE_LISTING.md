# Atlas Grid: World Expedition — Google Play Release Kit (v1.0.0)

Ready-to-paste Play Console metadata, assets checklist, Data Safety answers, and `.aab` signing instructions for **SanTech Games**.

---

## 1. App Identity
- **App Name:** `Atlas Grid: World Expedition`
- **Developer / Studio:** `SanTech Games`
- **Package ID (`applicationId`):** `com.santechgames.atlasgrid`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Category:** Games → Puzzle
- **Pricing:** Free (v1.0.0 — 100% free, no ads, no in-app purchases)
- **Supported Languages (8):** English, Français, Deutsch, Español, Türkçe, Русский, हिन्दी, 中文

---

## 2. Store Listing Copy (English)

### Short Description *(76 / 80 chars)*
`Place crystal blocks across 20 world cities, collect Relics & clear daily runs.`

### Full Description
```text
Embark on a radiant block-puzzle voyage across 20 iconic destinations in Atlas Grid: World Expedition!

Drag and rotate gleaming polyomino gem clusters onto an 8×8 architectural board, complete rows and columns for dazzling golden chain clears, and unlock powerful collectible Relics that reshape every strategy.

EXPLORE 20 WORLD DESTINATIONS
Travel from London, Paris, Berlin, Warsaw, and Istanbul to Baku, New Delhi, Beijing, Hanoi, Bali, Cairo, Abuja, Kinshasa, Cape Town, Madagascar, Antarctica, Sydney, Tokyo, Los Angeles, and New York. Every city brings:
• Hand-illustrated atmospheric backdrops and ambient weather particles
• Bespoke architectural board frames and embossed city block emblems (including adorable Antarctica penguin blocks!)
• A unique City Twist and procedural location-inspired soundtrack

COLLECT & COMBINE 20 RELICS
Clear a city to draft from 20 illustrated Relics—such as Big Ben Chime, Eiffel Spire, Flame Tower Beacon, Scarab Seal, Aurora Penguin Charm, and Liberty Crown. Stack up to 4 Relics for explosive score multipliers and board-clearing synergies.

DAILY SEED & EXPEDITION JOURNAL
• Play the exact same deterministic Daily Seed puzzle as players worldwide, build your daily streak, and share your jewel-grid mosaic with friends.
• Track your career stats and unlock 10 Expedition Journal achievements.
• Switch between 4 board themes (City Expedition, Nordic Birch, OLED Obsidian, Royal Emerald) and 8 languages anytime.

PURE, RESPECTFUL PLAY
• 100% playable offline—no account or internet required.
• No energy timers, no coins, no ads, and no clutter.
```

### Release Notes (`v1.0.0`)
```text
Welcome to Atlas Grid: World Expedition by SanTech Games!
• 20 handcrafted world destinations with unique city twists, block emblems & soundtracks
• 20 collectible Relics with synergy drafting
• Deterministic Daily Seed puzzles with shareable mosaic result cards
• Expedition Journal with career stats & 10 achievements
• 4 board themes & full 8-language localization
```

---

## 3. Graphics Assets (Ready in `docs/store/`)
- **App Icon (512×512 PNG):** `docs/store/ic_launcher_playstore_512.png`
- **Feature Graphic (1024×500 PNG):** `docs/store/feature_graphic_1024x500.png`
- **Screenshots to Capture on Your Phone (min 2, recommended 6):**
  1. Home Hub (`ATLAS GRID` + Daily Seed + World Passport)
  2. Interactive World Map (20-city globe + flight path)
  3. Gameplay in London (golden line-clear preview)
  4. Gameplay in Antarctica (Penguin blocks!) or Baku / Tokyo
  5. `CITY CLEARED` Relic Draft modal
  6. Expedition Journal (Stats & Achievements)

---

## 4. Enable Free Privacy Policy URL (GitHub Pages — 30 Seconds)
1. Open your GitHub repo **Settings → Pages**.
2. Under **Build and deployment → Source**, choose **Deploy from a branch**.
3. Select Branch **`main`** and Folder **`/docs`**, then click **Save**.
4. Your Privacy Policy will be live at:
   `https://galvanize7.github.io/relic/privacy-policy.html`
5. Paste that URL into **Play Console → Policy and programs → App content → Privacy policy**.

---

## 5. Play Console Policy Declarations (v1.0.0 Free Launch)
- **Data Safety:**
  - *Does your app collect or share any of the required user data types?* → **No**
- **Ads Declaration:**
  - *Does your app contain ads?* → **No** *(update to Yes when flipping `ENABLE_MONETIZATION = true` in v1.1)*
- **In-App Purchases:**
  - None active in v1.0.0.
- **Content Rating (IARC):**
  - Puzzle / board game, no violence, no chat, no user-generated content → **Everyone / PEGI 3**.
- **Target Audience:**
  - Recommended: **13+ / General audience** (simpler Families policy compliance unless specifically targeting under-13).

---

## 6. Build Your Signed Release `.aab` Bundle
1. Generate your upload keystore **once** (and back up `atlas-grid-upload.jks` + passwords in a password manager — losing it requires a Google Play key reset):
   ```powershell
   keytool -genkeypair -v -keystore atlas-grid-upload.jks -storetype PKCS12 -keyalg RSA -keysize 2048 -validity 10000 -alias atlas-grid-upload
   ```
2. Copy `signing.properties.example` to `signing.properties` (already gitignored) and fill in your keystore path, alias, and passwords.
3. Build the signed Android App Bundle:
   ```powershell
   .\gradlew :app:bundleRelease
   ```
4. Upload `app/build/outputs/bundle/release/app-release.aab` to **Play Console → Testing → Closed testing**.
5. Invite **12+ testers** via Google Group or email list and keep them opted in for **14 continuous days** to unlock Production release.

---

## 7. Enabling Monetization Later (v1.1)
All monetization interfaces (`BillingController`, `RewardedAdController`, `MonetizationConfig`) remain cleanly wired in `app/src/main/kotlin/com/relicgrid/game/monetization/` and are stripped from v1.0.0 by R8 because `BuildConfig.ENABLE_MONETIZATION = false`.
When ready for v1.1:
1. Add Google Play Billing Library & Google Mobile Ads SDK (with UMP consent) behind those two interfaces.
2. Set `ENABLE_MONETIZATION = true` in `app/build.gradle.kts` and update `docs/privacy-policy.html` + Play Console Ads & Data Safety declarations.
