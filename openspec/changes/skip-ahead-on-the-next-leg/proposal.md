# Proposal

## Why

On the maintainer's iPhone ride of 2026-12-11 (Siegburg → Bonn, screen recording 18:46), the app left the rider without guidance for about a minute after they missed a knot:
- **The miss:** after 81 they went straight on instead of turning west, were guided back towards the route, and came down a parallel street onto the Kennedybrücke east of 80. That put them on the course of the leg after 80, towards 79, without coming near 80, which lies below the bridge by the river.
- **What the app did:** the next leg's course counts as on route, so there was no off-route notice and no guidance. The header showed 80 at "0 m" while they waited at the lights and rode onto the bridge.
- **The recovery:** it only came when they rode over 80 on the bridge. On another way, the app would have kept showing "80, 0 m" for the 950 m to 79, until "Skipping ahead" at 79.

The maintainer: the app should not leave the rider alone when they didn't pass a planned knot. A knot only passed through can simply be skipped. A stop the rider chose is skipped too, but with a notice.

## What Changes

- **Joining the next leg skips the next knot:** a rider who rides at least 50 m along the course of the leg after the next knot, in the route's direction, without passing the next knot, continues from that leg as if the next knot was passed. The notice is the usual one for the knot after it, e.g. "Next 79, then 01".
- **Skipped stops are told:** when a knot or route point skipped this way, or by "Skipping ahead" at a later knot, is a stop of the route, the notice starts with it, e.g. "Stop 80 skipped. Next 79, then 01", or "Stop skipped. Next 79, then 01" for a route point. The same holds in German, Dutch and French.
- **Off route too:** coming back within 30 m of the next leg's course and riding 50 m along it skips the next knot in the same way. Today that gives "Back on route, next 80" instead.

Out of scope:
- **The start and the end:** before the start, nothing is skipped, as in "Skipping ahead". The end has no leg after it.
- **Legs further ahead than the one after the next knot:** off route, the guided way leads back to the route, and passing a later knot skips ahead, as now.
- **The guided way back:** it still leads to the route before the next knot, not after it.
- **"Back on route" on a parallel street within 100 m of the course:** the off-route threshold is unchanged.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: two new requirements, "Skipping ahead on the next leg" and "Skipped stops told"; "Skipping ahead" itself stays as it is.

## Impact

- **Core:**
  - `Navigation`: a check after the course is followed, next to `passedRouteIndex`, that skips to the leg after the next knot;
  - the notice for skipped stops (`nextNotice`/`passKnot`);
  - `Texts` in four languages.
- **Tests:**
  - unit tests in `NavigationTest` for the scenarios;
  - the navigation replays and real rides should not change, since none of them joins the next leg without passing a knot.
- **Apps:** no changes; the notices and the header come from the core.
