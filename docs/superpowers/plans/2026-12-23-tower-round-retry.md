# Tower round retry implementation
Goal: no false ejection and no durable boss partial HP; improve movement/VFX without combat balance changes.
- [ ] Red Forge regression for old partial phase and HP, exact completed round. Audit original bytecode gate.
- [ ] Add room-boundary helper and exact ASM hook at old 625.0 comparison; report reason, guard legitimate player in large room. Keep adjacent-room isolation.
- [ ] Save each completed credited wave. Ignore and clear legacy phase/HP/timer on newly created room. Preserve live seat/party rescue. Deterministic elite selection by stable floor+round seed. Update obsolete checkpoint tests and add tests across floors and stages.
- [ ] Boss chase/range and movement transition recovery with cast/stun respected, bounded visual cues.
- [ ] Compile and run Forge disposable localhost test on exact official package. No main push until accepted.
