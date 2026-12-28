# ISEKAI Private Offline Access Implementation Plan

**Goal:** Offer the 58 model private catalog to an authenticated personal offline-mode friend group while retaining old UUIDs.

**Architecture:** Separate private access configuration from existing public/online authorization. Forge login gate must deny unauthorized players before normal login; private updater may install only after explicit whitelist and secure private access enrollment. The actual network type must be checked and transport kept private. 
**Tech Stack:** Java 17, Forge 47.4.28, existing BAT launcher.
**Spec:** docs/superpowers/specs/2026-12-28-offline-private-access.md.

- [ ] Test and implement strict access config, unique per-player cryptographic keys, nonce MAC and replay resistance.
- [ ] Verify Forge pre-login protocol and fail-closed gate, test actual network positive, absent/invalid/replayed credential and spoofed name.
- [ ] Integrate host/client enrollment with private BAT, explicit whitelist and backup, preserve private archive integrity and world.
- [ ] Extend exact cosmetic authorization and existing runtime role restrictions, test owner/two players and restart.
- [ ] Build exact latest baseline, run full official packaging, Windows update and native regressions, verify all release files. Do not publish before all checks pass.

Internet path: use PrivateTunnel.java (pure Java TLS gateway/bridge, pin, challenge, socket identity). First test positive TLS stream, wrong key/pin, spoof name, direct local backend not mapped, close cleanup. Store invitation and credentials locally only; bind internal MC server to explicit 127.0.0.1 port; start/stop gateway from Forge server lifecycle. Client starts bridge from config on client startup, uses local endpoint. PlayerNegotiationEvent validates active backend peer, exact profile and whitelist before login; private cosmetic guard must also check identity on each action. Update BAT 7.7 enrollment opt-in/bind/backup, client invitation import, old data retained. Native network tests must prove unauthorized cannot join or receive YSM and authorized can buy/wear/reconnect. Existing private online branch unchanged.
