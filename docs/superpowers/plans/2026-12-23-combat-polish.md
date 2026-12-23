# Combat Polish Implementation Plan
**Goal:** Complete approved 0.3.9 boss and skill effects; integrate party guard.
**Architecture:** Separately improve focus/motion, client skill plans, boss scenes with exact source danger predicate and bounded client budget; keep server authoritative.
**Spec:** docs/superpowers/specs/2026-12-23-combat-polish-design.md
- [ ] Restore exact party checkpoint a8117fc -> ea4ede6601c89d3d600ae9ea45eaccc6420d9ddc; verify old/new team rules.
- [ ] Boss motion pure profile math and test, real focus integration.
- [ ] 160 career effects, pure distinctive geometry and shared budget; no gameplay changes.
- [ ] Boss warning pure scene/packet tests, use shared predicate including Titan, Pantheon and TowerProfiles; add staged visuals and cancellation, player-local warning ground placement with separate bounded quota.
- [ ] Assemble proven source; run full local pure, dedicated Forge, restart, visual geometry/FX budgets; report absence of authenticated client visual test.
- [ ] Version bump and release CI 7 jobs; verify tag/main exact commit, 10 assets and 3 Windows BATs.
