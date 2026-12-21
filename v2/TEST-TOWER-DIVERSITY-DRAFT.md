# Tháp Vọng Tinh, bản thử 2

This is a draft overlay for official ISEKAI 0.1.13: Forge 47.4.28, Minecraft 1.20.1, source baseline `da26d8ff314568e4b3b57fb4a34062568d922706`. It does not change the release version/protocol or require any texture assets, and is not an updater or a published release.

- 18 common profiles unlock in batches at 35/70/110, applied at slot 1 of selected non-boss waves. 8 elite profiles unlock at 80/150 and augment the existing elite in wave 1 only. At most one new profile can cast in a non-boss wave. The baseline may still have its own elite in slot 0, including on wave 2.
- 8 boss profiles rotate from 105 on alternating eligible boss floors. Multiples of 25 (including 500) are excluded. Bosses include Lõi Sấm Tứ Hướng (marked cross-axis strike) and Gác Gương Tinh Đồ (mirror decoys, four cyan rune pockets and a three-second team opening after a successful dodge). The other types use radius bands, marked halves, a checkerboard, rotating safe lanes, an aimed beam, or rotating blades.
- The existing creature and model are kept. Profiles layer on a name, timed movement reads, a hit effect, sound and server-pushed particles, not new registry entities or retextured models. The existing summon command, number of enemies, HP scaling, base loot/death handling, ward/riposte, Rift checks, milestones and checkpoints stay intact. New mechanics cancel with the marked source or wave. No extra item grant or change to any reward odds.
- Warnings do not need chat: the action bar names the move, seconds and response, and colored floor marks show the area. The new cast has no duplicate legacy numeric-cast hint. Only living, active, in-room party members who are not downed/spectating can be hit by the added casts. The grid has at most 81 marks (plus eight mirror markers), sent privately to at most five party members; no spawned hazard entities or global entity scans.

## Reproduce locally

Use the same verified inputs as `.github/workflows/frontier-0113.yml`. Install Forge 47.4.28 into a **private copy** of the baseline server, with Java 17 for release parity, and use the checksum-verified ECJ at `work/ecj.jar`. Compile from the repository root. The first command uses the clean, unpacked **0.1.1** mod to reconstruct the official 0.1.13 jar. The second accepts a built **0.1.13** jar (including an otherwise combined draft) and atomically writes a new destination. Never pass the same source and destination.

```sh
python3 v2/build_harbor.py /path/to/Isekai-0.1.1.jar /path/to/Server
python3 v2/build_tower_draft.py output/V2/Isekai-0.1.13.jar /path/to/Server output/Isekai-0.1.13-TowerDraft.jar
python3 v2/build_tower_draft.py output/V2/Isekai-0.1.13.jar /path/to/Server output/TowerProbe.jar --probe
```

The build runs `TowerDiversityCheck` automatically; require `TOWER DIVERSITY LOGIC PASS` and `TOWER DIVERSITY PATCH PASS`. Only `--probe` adds the Forge startup fixture. For an isolated fresh test world, configure `server-ip=127.0.0.1`, `server-port=25819`, `level-name=qa-b2-tower`, and keep `online-mode=true`. Remove the original ISEKAI jar only from that fixture's `mods` folder before starting; the runner installs/removes the probe jar and never deletes a world:

```sh
bash v2/tests/tower/run-forge.sh /path/to/Server output/TowerProbe.jar output/tower-forge.log
```

Require `TOWER DIVERSITY FORGE PASS`. The fixture uses the real arena preparation and `Isekai.wave` summon, then calls the patched one-second combat path with simulated player objects. It exercises actual entities for all eight bosses, 1/5-person scaling, scope and ordinary/elite behavior. An authenticated Minecraft client, full manual combat balance playtest, and live 5-person multiplayer are separate checks.
