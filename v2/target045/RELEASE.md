# ISEKAI 0.3.45
- Fix Piglin Brute and other Brain-based mobs crashing on a denied attack target: cancel behavior target acquisition instead of passing null to Forge StartAttacking.
- Preserve existing room targeting, shadow veil, normal Mob target clearing and AI. No entity deletion, world changes, gameplay balance changes or gallery changes.
- Use the existing client/server updater together. Private gallery files already imported are retained.
