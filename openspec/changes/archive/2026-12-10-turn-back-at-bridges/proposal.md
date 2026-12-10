# Proposal

## Why

On the way from 27 to 83 (ride of 2026-11-29, `bridge-at-83`), the route crosses the Sieg on the L 269 bridge. It passes 83, which lies below the bridge, about 20 m to the side, then turns back down a ramp to it. On the map this reads as "ride past 83, turn around, turn around again". Nothing is said about turning back, and the header counts down to 83 while the arrow is already on top of it, on the bridge.

The map side, a close zoom at the turn-back, is part of `zoom-for-tricky-turns`. That change also defines turn-backs on the route. This change adds what the rider hears.

## What Changes

- **Spoken notice:** about 100 m before a turn-back on the route, the app says once "In 100 m, turn back".
- **After a bridge:** when the course turns back right after a bridge, it says "After the bridge, turn back" instead.
- **Close after a knot:** when a leg starts closer than that to the turn-back, the app says "Turn back now" after the knot's notice.
- **Off route:** no notice.

Out of scope:
- **The zoom at a turn-back and the definition of turn-backs:** both are in `zoom-for-tricky-turns`, which must be applied first.
- **When a knot under a bridge counts as passed:** "On the bridge above the knot" already covers it.
- **The arrow on top of 83** while the rider is on the bridge above it, and the header's distance there.
- **Showing the turn-back in the header.**
- **Turn-backs on the guided way:** they already have their own notices ("Turn notices on the guided way").
- **The off-route notice problems** from the exploration of 2026-12-07: "Turn back now" followed at once by the next turn, and repeated "Turn back now". They get their own change.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: new requirement "Turn-back notice on the route".

## Impact

- **Core (`modules/core`):**
  - `Navigation` gives the turn-back notice, using the turn-backs from `zoom-for-tricky-turns`.
  - `Texts` gets "After the bridge, turn back" in English, German, Dutch and French.
- **Apps:** none expected. Both already speak the core's notices.
- **Tests:**
  - core unit tests;
  - `RealRideTest` `bridge-at-83` is recorded again, with the notice;
  - navigation replays whose courses turn back are recorded again.
