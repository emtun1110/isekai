# Equipment Affixes and Consignment Implementation Plan
> **For agentic workers:** Use superpowers:executing-plans or subagent-driven-development; use TDD and no push until explicit approval.
**Goal:** Upgrade all eligible equipment with persisted distinct randomized stats, unique G and trader appraisal.
**Architecture:** Pure bounded family and affix catalog; Minecraft item NBT migration and server combat/attribute integration; client tooltip/cast FX; server validated inventory sell quote separate from gear engine.
**Tech Stack:** Java 17, Forge 1.20.1 47.4.28, existing PactWire/PactStatus/TowerKit integration.
**Spec:** docs/superpowers/specs/2026-12-23-equipment-affixes-design-draft.md
## Global constraints
Preserve v0.3.7 progress, rarity, exact items and materials, upgrades, gem data; no rebirth, no PvP, no new Main commit or release until user approves. Distinct raw stats and real effects, no double counting, bounded total stats and effects. Client cannot set values, targets, prices or cooldowns.
## Review focus
NBT migration old item and reload same stats; duplicate slot and forged NBT; stack swapping/cast cooldown; sell quote replay and gem return; equitable economy and all skills regressions.
## Tasks
1. Pure catalog + tests: PactGearCatalog.java, GearCatalogCheck.java. Real distinct family profiles, rarity 1–12, roll(seed,type,grade), capped stats and upgrade math; verify all families/tiers and palettes, no repeats, variation, bounded enhancement; missing class failure then pure javac/java pass.
2. PactGearAffixes.java + Forge probe: validated item categories, lazy server migration, NBT persisted seed and exact affix values, lore/tooltip read, saleValue(ItemStack), no reroll after upgrade or load; real outgoing/incoming damage, HP/movement/speed/mana attributes, no PVP/proc recursion. Remove only old weapon contribution to avoid double count.
3. PactGearCombat.java integration: 9 unique family skills plus shield, G key replaces guild binding, PactWire server-request packet no data; cooldown shared, mana validation, bounded targets, PvE targeting, on-hit effects, visual signature.
4. PactGearClient.java tooltip and rarity palettes/loot presentation, PactStatus equipment readout, test max tier and safety.
5. Independent Pact appraisal shop: quote, validate inventory, batch confirm, currency/gem return via existing economy, independent tests; integrate M and network.
6. Forge build/test from official 0.3.7 with tests, overlay patched baseline and full build if possible, check source diff. No public release or main write, report exact verified results and remaining limitations.
