# Ultimate QA • 2026-12-30 • In progress

Continue from the latest commit of qa/ultimate-major-0.3.49 only. Do not recreate the branch. No promotion, main writes, tags, releases, private assets, live installs or deployment. Re-read the approved proposal before resuming. Check branch head and active jobs before starting. This is a partial test overlay, not a complete build.

## Verified inputs and evidence

* Original base v0.3.49 = main = c05494b55482991d93bfad870bfc3fe88602a908. Compared with v0.3.48 (15 paths), CI 52749715816, 10 assets. Nine GitHub asset digests reproduce manifest SHA-256 8c92fe9a16402026299b011be96c0a9787092a48ac02e1acf160bdd56e698a2f. Native CI also checks downloaded server + client against the pinned manifest.
* QA 6f392e3e1dbe48a4381a2e4aab828b73cd4336f4, [Forge run 52763311378](https://github.com/emtun1110/isekai/actions/runs/52763311378). Delta jar SHA-256 df447c2935960146ba949f132ad097ef69eb506b79f336c132b4d0befb901568. Linux hosted Forge 47.4.28 with scripted input and software rendering. Solo menu and energy-client passed (13 synthetic render cases). Solo short sample 16.71 FPS, 1% low 7.86, frame p95/p99 88.66/110.05 ms. No matched benchmark or performance claim.
* Two clients on dedicated server passed delay, disconnect, corrupt-cache repair, rejoin, inventory, 58 synthetic previews, selected 16-frame clip, no unselected clip. Session observer reported 20.004 TPS and tick p95/p99 23.118/30.414 ms. No live YSM or boss claim.
* Reproduction via python qa/ultimate/check.py uses Java harnesses, not network telemetry. Synchronized five-player stream peak 1280 KiB/tick before, 448 after with unchanged payload. Dim FX over-consumed the budget before, synthetic draw now spends on visible rows. Upstream 0.3.49 already changed hit trajectories. Still verify server-confirmed hit vs miss/cancel and boss warnings.
* 852804ab5e0dde4e6ac59d47ee7a637d5c1ceeef, bash qa/ultimate/updater.sh on Linux, isolated Java fixtures. Matching versions formerly accepted a busy client. BOTH now rejects simulated client/server activity before writing, rechecks under locks and before commit. World archive verifies contents, refuses locked worlds and unsafe links, retains prior copies, does not restore a world automatically. Budget disk space for retained world archives. No real player's files used.

## Open gates by proposal chapter

1. Integrated island-to-tower session and continuity.
2. Finish rollback and latest HUD/FX snapshot tests, legacy BAT 8.1/8.2 and Prism, Windows OneDrive, locking, disk exhaustion, interruption, migration and restore drills.
3. Measure global BUSY and save timing on 2/5 clients before changing purchase flow. Add fair queuing, durable idempotent ownership/coin/grant reconciliation. All 58 purchases, role reversal, real Windows YSM visibility/denial. Measure transfer bytes, priority and combat contention.
4. Profile boss AI including legitimate stops, trajectory, warning visibility, FX and FPS with matched A/B.
5. Stable N/menu/HUD state, stale packets, screen capture, hitboxes at GUI 1–4 and Auto.
6. RPG transaction previews, receipts and journal, all 32 careers / 160 abilities.
7–8. Co-op island activities, old island safety, visible changes and collection persistence.
9. Tower side rooms, party, fairness and reconnect.
10. Survival without teleports, dimension, respawn, 50/150/300 ms, long soak 4h, five-client boss MSPT, raw matched performance and sanitized captures. Test final integrated commit independently. Block release pending all gates and explicit owner decision.

## Integrated upstream 0.3.50

Upstream advanced during the first test pass. Official tag, main and 12/12 successful jobs of run 52758334996 agree at ffa9ad6ebbb19568ac0f5258ba35d986a420fdb2. Ten assets; nine GitHub digests reconstruct manifest cb226d05ad501da7835618b734705860dc1da234dfab37e5224faffc8a89b4db. Diff 16 paths, only overlapping QA production path v2/Update.java. Used upstream tree plus reviewed QA files. Kept BAT 8.3 config preservation, RPG rules and FX changes. Rechecked triggers. Only the serial read-only QA workflow matches this branch.

* Reproduced interrupted deferred client apply leaving newly added config defaults on upstream. Stage missing presets and YSM defaults, journal absence and on rollback remove only unchanged stock defaults. Linux Java interrupted transaction with dummy YSM jar now preserves existing HUD, both generations of HUD/FX and post-install edits. Full paired YSM failure and physical Windows environment still need verification.
* Valid motion request now prioritizes the pending matching portrait. Local Java harness checks switching, cache and 58 slots, pacing and FX. Still test the composite under Forge. Re-run on updated base, do not transfer 0.3.49 numbers to 0.3.50.
* CI uses pinned fresh official inputs, a delta jar, Windows BAT build and isolated copies. Check run by head SHA. Keep telemetry separate from real private model or human gameplay tests. No automatic promotion.
