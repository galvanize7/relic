---
name: android-verify
description: >-
  Use before committing, pushing, or opening a PR to verify Gradle tests,
  Android debug APK build, APK size budget, pure-JVM :core-engine isolation,
  and UI cleanliness invariants.
---

# Android Verify

Run this verification suite before every commit or PR to catch architecture
leaks, forbidden UI labels, broken tests, and APK bloat early.

## Run Verification

```bash
.agents/skills/android-verify/scripts/verify_build.sh
```

## What It Checks

1. **`:core-engine` pure-JVM isolation** (when `core-engine/src` exists)
   - Fails if any Kotlin/Java file imports `android.*` or `androidx.*`.
   - Fix: move Android/Compose/DataStore code into `:app`, `:core-data`, or `:core-feedback`.

2. **UI cleanliness invariants** (when `app/src/main` exists)
   - Scans source/resource files for forbidden labels: `STAGE 1`..`STAGE 14`,
     `STAGE CLEARED`, `FINAL STAGE`, `BROADWAY BONUS` (case-insensitive).
   - Fix: replace with City Name + Continent/Difficulty badge (`EUROPE · EASY`,
     `ASIA · MEDIUM`, `AFRICA · MEDIUM`, `AMERICA · HARD`) or `CITY CLEARED`.

3. **Gradle unit tests & debug APK assembly** (when `./gradlew` exists)
   - Runs `./gradlew :core-engine:test :app:assembleDebug`.
   - Before M1 scaffolding completes, prints a clear skip notice and exits `0`.

4. **Debug APK size budget**
   - Checks `app/build/outputs/apk/debug/*.apk` against the **20 MB** soft budget
     and prints exact APK size in MB (compress new backdrops/cards with the
     `city-pack-pipeline` WebP converter if over budget).
