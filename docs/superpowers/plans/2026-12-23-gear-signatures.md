# Gear Signature Implementation Plan

> Execute test-first against the existing ISEKAI 0.3.10 baseline.

**Goal:** Distinct stronger high-tier gear, genuine passive profiles, optional mainhand G, and held/strike cosmetics.

**Architecture:** Pure catalog rules derive from family and grade; existing server events consume those rules and enforce cooldown/hostility. Client renders bounded, shared-budget geometry independently from damage.

**Tech Stack:** Java 17 / Minecraft Forge 1.20.1 / existing particle and tooltip hooks

**Spec:** docs/superpowers/specs/2026-12-23-gear-signatures.md

## Global Constraints
- No item ID, affix seed, roll, player progression, rarity rate, price, upgrade, enchant or gem changes.
- No offhand/shield active G. Existing tooltip styles remain.
- No recursive damage or career/G amplification. Keep server authoritative and shared caps/budgets.

## Tasks
- [ ] Add red pure-catalog regression for active gate, tiers, passive role and FX geometry.
- [ ] Introduce derived profile/passive computations; run pure regression on 34×12 families.
- [ ] Change real server damage/defense, G selection, and tooltip contract; update actual Forge fixtures for eligible and rejected cases, real stat effects, NBT and exploit checks.
- [ ] Add held/proc visuals through existing API and rate/scope constraints; prove deterministic bounded geometry.
- [ ] Run catalog/appraisal/visual checks and attempt actual Forge suite, report unavailable infrastructure.

## 0.3.12
- Test-first: catalog no-mana all grades, resonance independent of set, awakened gate, marks/heat threshold; Forge tests cast while zero mana, shield-only/offhand blocked, main weapon + shield permitted, cooldown after save, NBT round-trip.
- Implement derived resonance/awakening, source-correct combo restricted by item seed, marked/heat G target selection and bounded proc effects; remove G MP in catalog, combat, details and wire/status only. Retain Pact.pulse work for separate mana task.
- Compile actual Forge sources/checks, run catalog and fixture suite. Integrate only after parent review.
