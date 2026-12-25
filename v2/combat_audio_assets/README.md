# ISEKAI combat sound overhaul

Original procedural, non-musical, mono 48-kHz Vorbis cues. Three subtle variants of each of the 12 registered gear sounds: sword slash, crossed double cut, weighted greatsword, spear thrust, scythe hook, shield clang, magic arrow, crossbow bolt, arcane vortex, fire blast, ice fracture, lightning crack. Dedicated native bow-release assets remain separate. No samples, music, third-party sound recordings, or ambience changes.

The short multi-band envelopes and damped inharmonic resonances provide punch rather than simply more loudness. Event IDs, FX preference toggle, hit/activation routing, per-event pitch, distance falloff and six-voice client mix remain as before; all former OGG bytes are retained. Native Minecraft and other mod cues are unaffected. Audio aesthetic still needs listening in a real client.

Run python generate.py to regenerate with NumPy/SciPy and FFmpeg. Module v2/combat_audio.py merges this overlay after bow_release_audio.append. Run python v2/tests/combat-audio.py <official-v0.3.30.jar> [final-combined.jar] to validate both manifests, mappings, all 51 clips and original assets if final JAR supplied.

Career/shadow caster feedback also uses these original event IDs, at lower gain and with the existing self-only command scope/lifecycle. The MUSIC career theme's native chime and the silent vanish action remain unchanged, as do boss warning and ambient cues. PlayerCombatAudio0331Check checks every theme/kind resolves to an existing registration.

Validated all 36 combat samples: decoded duration 0.240–0.447 seconds, peak 0.742–0.924, integrated RMS -18.3 to -13.1 dBFS; all 15 dedicated release variants also decode within their established bounds. Combined test checks JAR CRC, resource mappings, distinct hashes and exact old audio assets. The decoded waveform and resource-level checks are not a real client listening test.
