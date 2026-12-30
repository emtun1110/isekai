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

## Continuation checkpoint

* Run 52763311378 five-client Linux job 163309316393: first four clients passed menu open/hold/close. 323700 KiB MemAvailable before fifth, then runner shutdown with exit 143. Memory pressure suspected, cause unproven. No five-player pass. Two-client initial final counters RX/TX (bytes) 2230310/8228 after 182s and 1817758/5413 after 109s; reconnect 101798/1647 after 16s. Whole connection counters, staggered entry, synthetic solid-color previews; not a bandwidth improvement claim.
* QA ba8f0ed6feb24ad819e2a17926ba810988b20c40 contains the two-parent integration. Verified diff 15 QA paths only above v0.3.50, no missing upstream commits. [Run 52765303269](https://github.com/emtun1110/isekai/actions/runs/52765303269) serialized behind first run. Inspect results before any retry.
* bash qa/ultimate/purchase/test.sh passed in-memory authority tests with 2 and 5 wallets, 58 prices, insufficient funds, unavailable, simulated failure, 20 repeats per purchase. No models, real YSM grant or persistent wallet exercised. python qa/ultimate/purchase/baseline.py validates original source gate then simulates it; 1/2 and 4/5 BUSY per simultaneous wave. Simulated clock cannot establish real save time.
* Next targeted run: add python qa/ultimate/purchase/baseline.py --prepare-forge before invoking qaGallery045/test.py in the isolated gallery and five jobs only. Source rewrite tested on scratch copies. This instruments the disposable observer to time 3 actual player-list saves on Forge with synthetic eligible requests; no purchase or grant commands. Prints SAVE_BASELINE and over50, bounds test heap at 1728 MiB per client on five to address runner pressure, records group survival. Not an FPS test. Keep same concurrency group, do not supersede a pending integration run. Measure before changing the purchase gate. Re-read current QA head and outstanding gates above.

## Paired rollback safety and next native measurement

* On the 0.3.50 integration, reproduced another partial rollback: a client and server both have interrupted-update journals; an active server prevents its own recovery but the former order restored the client first. This is a disposable filesystem test, not an actual user's loss.
* Recover all pending sides together: preflight idle state on every pending root, hold all root updater locks, recheck idle before restoring, then reuse the existing journal restoration. BOTH startup/failure and single-side startup use the shared function. No change to world data, installed game or public release. Linux Java test `PairRecovery` failed before the fix, passed with simulated busy-server, busy-client, locked peer and stopped pair; all existing updater fixtures passed. Windows and actual interruption with YSM remain open. This does not claim atomicity against arbitrary power loss or a game launched in the middle of recovery.
* Prepared gallery/five jobs to call the existing isolated purchase baseline instrumentation, capture real player-list save timing with synthetic requests, count >50 ms ticks, and fit the fifth graphical client with constrained test memory. Preserve screenshots and filtered observations from disposables only. The harness source rewrite and Java flags were checked locally; native execution is still required. This test is not a real sale and not an FPS benchmark.
* Local Java geometry, pacing and 58-entry authority fixture regressions passed on this base. Do not transfer these results to a future changed candidate without checking relevant regressions.

## Menu refresh safety (partial chapter 5)

* Reproduced a stale keyboard row index: asynchronous insertion/reordering changes the target of Enter. Detached test of the old update path (direct filter) failed on insertion; new refresh preserves an exact unique Entry, follows it to the proper page, retains the page anchor when possible and blocks Enter until a deliberate keyboard/mouse selection if the old target is missing, ambiguous, or changed. An open confirmation whose displayed row changes is discarded rather than sending the old pending selection. Ten detached tests of the actual refresh method pass. Existing server quote/authority checks remain intact.
* Added the current PactAtlas source to the verified delta compile. Added a disposable Forge observer test of insertion/change, confirmation invalidation, blocked Enter and deliberate re-selection. Source preparation validated locally; real Forge execution pending. This does not yet satisfy all N/HUD requirements (session navigation, stale network data, every GUI scale and screen, shop/RPG confirmations).

## Boss recovery sampling (partial chapter 4)

* Reproduced stale stall bookkeeping in a detached fixture: previous pursuit samples survive a legitimate cast, stun or phase change. Reset stall tracking and cancel a stale escape warning on those holds/phase transitions; retain existing cooldown, navigation cadence and damage. Do not accumulate samples during scripted casts. Four detached bookkeeping tests and the existing pure bounded-recovery/damage regression passed. No measured performance improvement or five-player claim.
* Added isolated native boss job: adapt the existing real arena synthetic-actor recovery fixture to accumulate samples, cast, then require fresh samples and the original warning/landing/cooldown assertions. Java compile and actual Forge run pending. This is not ordinary multiplayer gameplay or the required five-player boss load benchmark.

## Owner scope adjustment — 22:01 VN

* Owner: “4 client la dc”. Acceptance for simultaneous graphical clients is now four (plus solo/two), including boss load, gallery, latency, four-hour soak and TPS/MSPT target. Preserve full existing gameplay support for five; no reduction to feature scope, 58 models, 32 careers/160 skills, data safety, or GUI/Windows tests.
* v0.3.50 integration run 52765303269: four jobs passed; five-client job again reached four connected clients and was interrupted with runner shutdown near fifth startup (430556 KiB MemAvailable before launch, resource pressure suspected). Do not report five passed. Prior run 52773312347 is already in progress with reduced test heap; retain its results. Next integrated candidate uses the four-client test mode and checks all four remain online, all 58 thumbnails, selected motion and persistence. Real boss load is still a separate gate.

## 22:15 VN — native result and heap correction

* Run 52776173293 (a6b16c5): five of six jobs pass, including native boss pause/original recovery and solo native menu-refresh probe, Windows updater, energy-client, and two-client gallery/rejoin. The four-client test failed during FIRST client resource loading with Java heap OOM at 1728 MiB. This is a tested runner heap limit, not proof of a release crash. Restore original 2304 MiB for four, keep all four alive and all gallery/transfer checks.
* Exact two-client gallery candidate bf194be681c32cea0d1eccef634dc3f920901cfe29b568a589178d130c5793dd: all 58 static and selected 16-frame motion for both, cache repair and reconnect pass. Synthetic eligible request gate with real player-list saves measured 6.474, 19.335, 12.269 ms; each wave 1 accepted / 1 BUSY. Short gallery-session 20.004 TPS, p95 24.396 ms, p99 31.215 ms, 3 ticks >50 ms. Not real transaction or boss benchmark; four-player baseline still open.

## Purchase queue (partial chapter 3, durable reconciliation remains open)

* Replaced UI-path immediate global BUSY with a bounded server-thread FIFO: one pending request per authenticated UUID, validate existing quote, nonce-bound replay and current connection; revalidate model, permission, balance and price at execution. Accepting/enqueuing does not debit or grant. Keep existing two-second global save barrier until the per-player durable save regression is implemented and measured. Logout before execution removes the pending ticket; expired tickets cannot execute. A bounded in-memory receipt cache prevents re-execution and exposes only the authenticated player's own result. Reopen UI shows pending/latest outcome; ESC can close while waiting without canceling a confirmed request.
* Pure FIFO fixtures for 2/4/5, duplicates, conflicting nonce/model, capacity, expiry, cancellation and result isolation pass; original 58-entry wallet/price/repeat invariants and unaffected geometry/refresh/boss detached tests pass. Integrated source compile, real YSM fixture and real GUI state require CI. Added native dedicated-server test (four synthetic buyers and one canceled, official bundled YSM fixture only, verify exact saved player.dat coin/ownership and unowned denied). It is not real private avatar visibility or a real four graphical client purchase session.
* IMPORTANT: this is not complete durable transaction recovery. Existing purchase wallet save/rollback remains in place, RAM receipts are lost on server restart, and authorization reconciliation still needs durable receipt in the same atomic player data plus verified flush/recovery and fail-closed tests. Do not mark chapter 3 complete or infer real private user data correctness.
