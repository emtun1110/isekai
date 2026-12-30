# R12 – Phoenix fidelity and crowd rendering
Use the exact independently hashed R11 pair on official 0.3.47. Keep all other visuals and gameplay, HUD, models, dependencies, and shader-free design unchanged.
1. Reproduce mixed-cast flame allocation in the R11 draw path; preserve 36-flame/shared frame limits and allocate only among eligible phoenixes. Retest both orderings and 12 casts.
2. Raise body continuity and shape realism within the original 64/32 total budget; retain R9 wing/tail motion, cleanly anchor stronger soft flame along feather edges rather than only the tips. Validate finite geometry, confirmed hit only, other 154 skills exact, performance and artifact parity. Compare actual mesh/atlas to R10 in the offline preview, explicitly not Minecraft footage.
3. Package matched private test client/server only after rerunning existing tests. Check official latest again. Do not push or overwrite live saves.
