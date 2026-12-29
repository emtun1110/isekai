# ISEKAI 0.3.43 Integrated Upgrade Plan

**Goal:** integrate the approved XP, random creature levels, tower/boss balance, and menu fixes on the exact current official v0.3.42.

**Architecture:** combine independently validated, narrowly scoped class overlays on the released binary; never regenerate unrelated classes or overwrite save data. Apply UI first, XP second, test the combined binary, and package the verified candidate using the existing BAT 8.1 release contract. Work on QA branches only until main publication is specifically approved.

**Constraints:** main/tag must start at 3c341c469441e48d2030d5f1b66a423f84c5e16a; baseline manifest SHA256 2f4cae125cd6fcc3418e4f635dd21ffbcaf1bb79a2cc5638b8b3b8ad68d37ac1. Preserve all existing world, items, currency, progress, HUD features, profession, cosmetics, dependencies, and updater. Approved XP multipliers normal 5, elite 7, miniboss/boss 10 relative to validated 81eb2ea, not cumulative. Boss group HP 1, 1.75, 2.5, 3.25, 4.5. Tower level equals floor; world level is stable, randomized, based on effective player progression with rare extreme spawns and no gameplay level ceiling. No release until regression and ten-file checks succeed.

- [ ] Verify latest main and exact baseline; establish isolated QA branch.
- [ ] Complete XP + world level tests on candidate, including contribution, anti-farm, persistence, monotonic per-level and exact boss HP.
- [ ] Complete UI tests and verify 15 pages, equipment fallback, guild passive no-spam; rebase source onto latest main.
- [ ] Integrate scoped changes and compare candidate class allowlists, checking for unrelated binary modifications and QA classes accidentally shipped.
- [ ] Build all ten packages, verify names and embedded jar, SHA256, BAT bytes, no world/config loss, client/server alignment.
- [ ] Run combined native server XP, full regression with old-world migration, native UI/client, Windows full/Smart update and actual BAT checks.
- [ ] Inspect UI screenshots and verified native markers; fix scoped failures, repeat; report exact branch/commit and actual user-client limitation before release.
