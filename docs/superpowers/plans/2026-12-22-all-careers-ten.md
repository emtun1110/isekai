# 31 ten-tier career kits implementation plan

> **For agentic workers:** Use superpowers:executing-plans to implement task-by-task with verification.

**Goal:** Complete 155 non-shadow skills as career-distinct ten-tier PvE kits, retaining published Ảnh Bộ exactly.

**Architecture:** Existing PactJobSkills kit IDs map to a new authoritative ten-rank catalog and migration ledger. Server-owned cast/target/phase handlers and bounded client geometry implement distinct career combinations, with the existing shadow paths isolated.

**Tech Stack:** Minecraft Forge 1.20.1 (47.4.28), Java 17, Python packaging, GitHub Actions.

**Spec:** docs/superpowers/specs/2026-12-22-all-careers-ten-design.md

## Global constraints
Preserve data and 0.3.2 Ảnh Bộ; no XP, mob, boss or tower changes. Preserve ranks, payments, keybinds, old cooldowns. PvE only, room and LOS checks, no reward duplication. Player level gates and SP as approved. Ten-tier cooldown/mana and actual duration synchronized with HUD; no reset of progress.
## Task 1: Catalog + actual SP ledger
- [ ] Test 32 kits/160 moves/1,600 rows, each gate/cost, per-role resource/strength constraints, published Ảnh Bộ exact equality, legacy rank and actual payment migration/red.
- [ ] Introduce rank catalog for 31 kits, explicit slot-specific endpoints, immutable role and skill-specific stats, 10-level sequences. Make stats/card and buy validate same data.
- [ ] Store actual spent SP per skill/loadout, migrate legitimate old ranks at historic prices once, preserve learned ranks, reset refund true actual spend; guard client quote/replay and other-kit resets. Rank progression only.
- [ ] Validate and commit task.
## Task 2: Authoritative resource, recovery and HUD
- [ ] Tests mana 200/regen10, SP from displayed progress, old cooldown grandfathering, reduction once including ult and intrinsic refunds, role rank/next tooltip and physical slots.
- [ ] Generalize existing mana and tree recovery to all careers, preserve separate mana systems, check every cast path. Distinguish active time and cooldown; retain failure messages and compact HUD. Implement old cooldown deadline migration without bypass.
- [ ] Verify regression and commit.
## Task 3: Career-specific mechanics and effects
- [ ] Design all 31 roles and 155 moves explicitly; concrete target/area/shape, combo/condition/benefit, duration/refund, boundaries. Publish no incomplete subset.
- [ ] Failing tests for identity, damage/heal/ward bounds, no PvP, cast/debit/hold/cancel/release, role-specific combo under/overflow, range/LOS/room isolation, no DoT/reward exploit, logout/death cleanup and 5-player load.
- [ ] Implement server-owned career state and mechanics; client deterministic VFX with per-frame budget, separate sound/visual design for each role. Avoid world entities for cosmetic effects.
- [ ] Verify all 31 kits and HUD in Forge; no claim of authenticated visual test unless done. Commit.
## Task 4: Release-ready verification
- [ ] Verify no change to Ảnh Bộ, all 160 moves across 10 ranks, 400 tree nodes, full local Forge regression and world write/read. Verify dependencies and exact main freshness.
- [ ] Prepare full release with 10 assets and all three old Windows BAT tests. Do not promote or publish from an unreviewed/incomplete build. Check explicit user go-ahead for new all-career release.
