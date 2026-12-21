# Party Map Ping Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax.

**Goal:** Show and remove the latest team ping on both bundled Xaero maps.
**Architecture:** Reuse the existing command and server-to-client book channel. Track marker expiry on client ticks and bridge only to the optional Xaero waypoint interfaces.
**Tech Stack:** Java 17, Minecraft 1.20.1, Forge 47.4.28, Xaero Minimap 26.6.0 and World Map 1.47.0.
**Spec:** docs/superpowers/specs/2026-12-21-party-map-ping-design.md

## Global Constraints
No changes to official release, no persistent markers, no new dependencies or chat spam.

## Review Focus
Cross-dimension packet, repeat while held, missing/delayed map session, replacing an existing marker, cleanup on disconnect.

- [ ] Cover codec, timed gate, replacement, expiry, dimension and session cleanup with PingCheck.
- [ ] Add PactPing and optional PactPingXaero; reuse PactWire Book and PactKeys tick for one marker.
- [ ] Verify bundled Xaero methods, the full mod build and GUI regression checks before reporting.
