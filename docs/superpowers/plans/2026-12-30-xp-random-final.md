# Final XP and overworld encounter implementation

- Add regression assertions for QA pool x5 normal/x7 elite/x10 boss; maintain allocation, level bonus, retry discount, no duplicate, finite bounds. Run against prior implementation first.
- Replace PactWildBalance level algorithm with deterministic UUID-roll distribution (98% ordinary within ±500, 2% rare above 1000 for early progression outside safe spawn, stable persisted assignment, post-500 effective progress). Test distribution and native saved/rejoined mob.
- Use effective Lv in reference/reward. Preserve original assigned levels, protections, loot, no-scale and Tower floor; support random level for eligible natural mobs without inventing new elite rewards. Keep baseline build API; compile scoped classes, local model suite and native Forge CI; no main/release.
