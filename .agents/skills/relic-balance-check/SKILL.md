---
name: relic-balance-check
description: >-
  Use after changing polyomino piece weights, Fair Tray Generator logic,
  destination target scores, board twists, or Relic multipliers to run JVM
  balance simulations and validate progression curves.
---

# Relic Balance Check

Run this check whenever changing scoring math, piece spawning, target scores,
city board twists, or Relic effects.

## Steps

1. **Run the pure-JVM simulation and engine tests**
   ```bash
   ./gradlew :core-engine:test --tests "*BalanceSimulatorTest*"
   ./gradlew :core-engine:test
   ```
   *(If `BalanceSimulatorTest` has not been created yet — scheduled in M3 `#12` — run `./gradlew :core-engine:test` and document any manual balance math checked.)*

2. **Verify core balance invariants**
   - **Fair Tray Generator guarantee:** Whenever at least one legal move exists on the 8×8 board, at least 1 of the 3 spawned tray pieces must fit.
   - **Loop safety:** Secondary board blasts inside `OnPostClearEffects` must terminate cleanly (no infinite re-trigger loops).
   - **Deterministic scoring order:** `OnPiecePlaced` → `OnLinesCleared` → `OnScoreCompute` (additive bonuses **before** multiplicative Relic multipliers, then streak multiplier) → `OnPostClearEffects` → `OnDestinationCheck`.
   - **Overflow safety:** Confirm extreme 4-Relic stacked runs stay well within numeric bounds.

3. **Check continent difficulty curve**
   - **Europe · Easy** (`London → Paris → Berlin → Warsaw → Istanbul`): high, welcoming clear rate for new players.
   - **Asia & Africa · Medium** (`Baku → New Delhi → Beijing → Hanoi → Bali → Egypt → Tokyo`): rewards building 2–4 Relic synergies.
   - **America · Hard** (`Los Angeles → New York`): tense finale that remains reliably winnable with drafted Relics.

4. **Report metrics in PRs**
   - Include simulated clear rates and median turns per destination (especially for modified cities or Relics) in your PR description.
