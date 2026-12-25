# Dedicated original release audio
Fifteen mono 48 kHz Ogg/Vorbis release SFX, three equally selected takes per existing event. The sharp attack, damped mid/low string and limb character, and short air tail avoid the previous pitched sweep effect. Frost, storm, shade and crossbow have different accents without replacing shared skill cues. All clips are original deterministic synthesis, not sampled recordings. No combat mechanics, event IDs, audience routing, volume settings, or fallback policies change.

Regenerate with `python v2/bow_release_assets/generate.py` (Python and FFmpeg). Normal builds do not require FFmpeg: `bow_release_audio.append(overlay, base_zip)` loads and verifies the checked-in resources and merges the existing sound dictionary.
