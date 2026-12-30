# Distinct weapon kits and independent energy Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to execute task by task; write and verify red tests before production changes.

**Goal:** 30 mechanically distinct combat weapon families and two independent resources, plus separately implemented 160 profession icons.
**Architecture:** Existing PactGearCatalog and server-authoritative PactGearCombat/PactStaffMagic are reused. Keep persistent profession pool as-is; consume native player magic via MagicData and existing sync. Shared data tables are server/client sources of truth.
**Tech Stack:** Minecraft Forge 1.20.1 47.4.28, Java 17, ECJ, existing Iron's Spellbooks, existing actual Forge and Windows QA.
**Spec:** docs/superpowers/specs/2026-12-30-weapon-identity-mp-design.md

## Global constraints
- v0.3.44 base 07de8ae2a06c1c6b48af8b22d2d52bdccbe1b4a9; branch qa/weapon-mp-045; preserve all game data and unrelated features.
- All G zero Mana/MP; B5 gate preserved; per-physical-item cooldown. Five staff G different names, timings, effects, target selection and power; ordinary spell mana costs vary.
- Native character mana and profession MP independent, no sharing or double charging. Keep existing profession cap, regen, and gear affix bonuses. No resetting existing values.
- No forced native interaction changes for nonmagical vanilla actions; server verifies caster, item, target, phase, positions and cooldown.
- Release only QA, no main promotion. Actual Forge native, Windows BAT and exact package SHA before final. If latest main moves, reconcile scoped changes and retest.

## Task 1: Energy
- Red native test: empty profession MP/full character Mana, cast staff LMB/RMB and verify profession MP unchanged; inverse must reject ordinary magic. G works with both zero and never spends either. Profession cast and ally transfer touch MP only. Verify native spell mana sync and persistence.
- Inspect installed Iron's API via JDK javap; use MagicData float current/max, subtract native and sync via official method. For no-mod fallback use independent 'weaponMana045' with explicit initialization and regen, no save reset. Remove all staff G mana gates and charges. Keep existing profession 'mana' and regeneration in Pact.java; adapt only legacy no-job fallback as appropriate.
- Wire both values with backwards-tolerant field format (avoid shifting party/tower indices), separate in PactOverlay and actual active HUD/menu sources; existing precise profile fields, legacy frames compatible. Verify constrained screen and stale data.
- Run pure/source checks and native Forge resource test; log pass or fix before proceeding.

## Task 2: Weapon identity
- Red catalog test: all 30 existing weapon families have unique mechanically meaningful G profile, actual existing family IDs untouched; B1–4 no G, noncombat excluded, all G mana 0. Staff distinct primary/secondary costs, windups/cooldowns/roles and unique G. Assert distinct effective power/shape/timing/target/status and bounded throughput.
- Expand 13 previously missing G families with curated family-specific geometry/effect, preserve existing 17 active powers. Use appropriate normal passive behavior already implemented; avoid breaking vanilla interaction.
- Extend PactStaffSpell with data-driven five element profiles for each action. Staff LMB and RMB independently balanced, each has specific tempo, costs, damage and effects, G uses per-family cooldown and aim criteria/ground zone as appropriate, no energy.
- Extend PactStaffMagic damage and target selection for each G: frost control, blood drain single, astral pierce narrow, fire AoE, lightning bounce; maintain all hit validations (wall/hostile/room/current item) and bounded effect/damage. Sync display/tooltip/preview to authoritative profiles; no fake distinction. Expand per-family graphics/icon/animations using existing renderer and data as appropriate.
- Native tests for distinct effects, free G, cooldown lockout, target geometry/no friend hits, switch/death/reconnect/phase, old equipment load, actual client UI and effects.

## Task 3: Profession icon integration
- Independent UI worker qa/profession-icons-045; require 160 unique, recognizable skill-related designs, synchronized HUD/menu and no mechanic change. Merge scoped files into candidate and resolve shared HUD changes carefully, verify screenshots.

## Task 4: Integrated QA
- Exact base official package v0.3.44, SHA check downloaded; patch compiled overlay only changed classes from baseline. Adapt existing combined043 and gallery044 packaging and tests to candidate version 0.3.45 (repair/version contract 10 assets), preserve prior functionality.
- Run full native regression, new dedicated Mana/weapon identity tests, actual HUD/menu screenshots, solo, delay/reconnect, XP, tower and boss party, cosmetics regression where impacted, Windows BAT 3 entrypoints and upgrade 0.3.44→0.3.45 with test saves. Verify full client/server jar equal, 10 assets SHA, no QA classes in shipped JAR. Push candidate branch via authorized connector, no main/publish. Report evidence and remaining limits in Vietnamese chat only when complete.

## Execution checkpoint
- Root red tests observed: first missing G family 3 at grade 5; old secondary mana same across all staves. Both new pure suites PASS. Existing gear catalog, skill distinct, 30 cinematic profiles, 60 staff family/grade cases, 207360 bounded visual frames, and actual nominal G power/cooldown spread max 1.469 PASS. Source changes pending integrated native compile. G cooldowns: ice 44s, blood 42s, astral 38s, fire 58s, lightning 50s. Root test updates preserve prior constraints. Generic 10/11/18/19 currently only have grade 1 native items, thus catalog profiles are defined but cannot naturally use B5 G until eligible item exists; all 26 named families tested where real B5 items exist. No rarity progression changes.
- User clarified unrelated hotfix may be 0.3.45: continue QA pinned to v0.3.44; no main rebase until separately requesting official publication. Candidate package will be QA-only, version number placeholder; eventual release version determined on explicit publication.
- Energy agent branch qa/energy-045 first commit 3bd40ff69dad7768af438fd8551f8c9c5ed425cb, awaiting CI and generic Hầm Sao heal classification. Icon agent qa/profession-icons-045 designing 160 art + 13 new G shapes and updated 5 staff identifiers.
- Next: complete overlay build + QA packages/native jobs, reconcile old tests' changed intentional expectations, integrate exact agent branches. Use actual v0.3.44 SHA256 manifest a0905feb415fbc6e1bfd81cea0842b2831bfa8c39fd4cdf5aa0a104bd0bf5; server inner jar 4a548f037483b48da89253472fae0ea9a13583d5d935fe91fdcf3ed9080646c4. Existing downloaded server in work/base. Do not publish.
