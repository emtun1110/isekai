# Tháp và cửa hàng bản 2 Implementation Plan

> **For agentic workers:** Implement in isolated branches. Use test-driven development per track; verify merged work through the Forge entry points before reporting.

**Goal:** Ship a verified, private test draft adding varied tower encounters and useful shop stock.
**Architecture:** Use the existing tower encounter lifecycle, isolate new dungeon behaviors by room, and extend the shop's existing append-only IDs and mail pipeline.
**Tech Stack:** Minecraft 1.20.1, Forge 47.4.28, Java 17/ECJ, Python data generation.
**Spec:** docs/superpowers/specs/2026-12-21-thap-cua-hang-ban-2.md

## Global Constraints
- Exact base da26d8ff314568e4b3b57fb4a34062568d922706 (0.1.13); no GitHub push; no changes to bản 1.
- No changes to raids/hạ ngục/world mobs, current checkpoint and reward rules, or Wheels.
- Build and test against isolated fresh worlds and loopback-only Forge; avoid mutable shared fixtures.

## Review focus
- Cross-room effects/spawns, stale mobs, phase cleanup, solo versus five players and fair telegraph.
- Old item IDs and queued mail, quantity/cap bounds, same-midnight quota, and all applicable buy/sell tiers.

### Tower track
- [ ] Verify stock sources and timer/phase lifecycle before editing.
- [ ] Add/test explicit archetypes, fair deterministic selection, phase management and bounded visuals.
- [ ] Run model tests plus Forge encounter tests and retain old tower smoke tests.

### Shop track
- [ ] Pin legacy IDs and unit prices/quantities.
- [ ] Append catalog, amounts, prices and bounds; extend generated mail and menu read views.
- [ ] Verify catalog UI and purchases/fulfillment on Forge, including old mail and checking sale prices for every available fixed buyback route.

### Integration
- [ ] Build clean exact base to establish baseline.
- [ ] Verify changes only cover approved scope; combine branches with no accidental release workflow changes.
- [ ] Run make/build, project UI suite, data parser, Forge smoke and targeted gates; preserve logs.
- [ ] Save validated diff and report what still requires a real authenticated client. No packaging/public flag.
