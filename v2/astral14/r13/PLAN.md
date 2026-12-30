# Astral R13: sculpted visual signatures for remaining skill slots
- Keep the three reference skills R12 byte-for-byte in rendered output.
- Give the other 152 authored cues with silhouette-specific curved mesh accents, caster/confirmed-target anchoring, staggered expansion and a bright-to-transparent two-layer edge. Carry existing gameplay visual base, do not modify packets, stats, mana, cooldowns or HUD.
- Distance/quality fallback exact; hard cap per frame 144 including decals, no new persistent state, original global budget. No shader. Respect support vs actual confirmed impact; no new fabricated hit markers.
- Check each of 155 slots, 4 presets, invalid inputs, varied phases/cameras/targets, identity, texture and actual native QA separately. Only publish after artistic and runtime gates; clean-checkout reproducibility.
