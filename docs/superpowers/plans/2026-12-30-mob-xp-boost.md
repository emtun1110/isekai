# Mob XP balance
Goal: fix Warden Lv90 vs Zombie and make level, species, elite, difficulty and relative level affect kill XP. Keep existing XP-to-level, SP, stored data, floor completion rewards, and UI untouched.
- Pure model: explicit high-threat species coefficients, bounded generic fallback, level-relative multiplier, existing star/anti-farm rates.
- Native: one reward owner for leveled hostile non-scripted mobs (including unmanaged Warden); preserve existing contribution ledger, radius, and reward-once marker. At RPG cap route awarded amount to existing progression; do not pay a second flat legacy kill bonus.
- Exclude allies, pets, NPCs, scripted rooms, no-scale mobs and non-hostiles; leave preexisting other rewards and Tower completion intact. Preserve unmanaged loot and normal-managed elite drops.
- Verify actual reward deltas on same-level Zombie/Warden, weaker and stronger mobs, elite, contribution/AFK, cap, no duplicate, protected actors; hash exact release and compare candidate JAR entries. Only QA branch.

- Approved revised targets: +50% common pool, Lv100 vs Lv500 Zombie 2,826 XP, Lv1 defeating Lv100 Zombie roughly 2,800 XP and reaches Lv10. Smooth power bonus across level ratio; no hard reward cap except integer integrity.
- 90% base pool proportional contribution (damage + existing valid healer credit); up to 10% final-hit bonus scaled to finisher's actual participation, no floor for token hits, no AFK. Apply individual relative-level bonus afterwards; bonus beyond standard reward scales with effort.
- Base 0.3.42 tag/main 3c341c4; preserve earlier 0.3.41 QA separately.

- Revised 00:38: additional +50% common, +45% star/Champion elite, +40% mini-boss/boss over prior QA; native species before champion factor decides boss category, no duplicate bonus. Preserve contribution/finish/anti-leech, unchanged progression table.

- Tower expansion approved 01:13: retain existing world QA and floor-clear XP bytecode. Use actual Tower actor + active room and eligible party, floor as mob Lv, effective progression Lv including existing post-500 rank, species/role difficulty, 90/10 allocation, risk premium. Dampen floors with many waves. Persist bounded per-frontier/wave retry and global old-floor replay counters; first attempt full, retries half and quarter with floor, old floors quarter then reduce, training no XP. No new money, items, floor progress, boss mechanics, or UI changes. Verify actual Tower native death and model; compare candidate JAR only monster XP classes.

- Boss party HP revision, approved 01:52 VN: authoritative table ×1, ×1.75, ×2.5, ×3.25, ×4.5 (quarter units 4/7/10/13/18). Actual 0.3.42 QA JAR red test proved old table at floor100: 30000/45000/90000/135000/165000. Source solo floor table, difficulty and combat mechanics unchanged. Centralize both primary and fallback Titan pool in PactBossScale; patch only Titan.pool on the exact released class, preserve other methods and Life bytecode. Pure test for every count/difficulty + native Life pool verification incl fallback, XP checks remain.

- 01:55: same species/difficulty/contribution must never lose XP as mob Lv rises. Replace stepped wave-count discount with continuous floor budget .35+.65*83.8/(floor+83.8) on per-level XP component; floor100 default payout remains 378/983/2817. Keep boss, elite, risk, retries, progression and contribution rules. Regression checks every floor 1–10000 over 4 species coefficients/3 roles/3 difficulties and varying wave counts, as well as world reward progression for 5 player levels.
