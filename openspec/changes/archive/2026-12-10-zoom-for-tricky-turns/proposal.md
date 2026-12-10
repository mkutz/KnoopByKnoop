# Proposal

## Why

The maintainer's impression from rides was that the zoom while navigating isn't working as expected. The exploration of 2026-12-07 confirmed it on all 14 recorded rides, the emulator and the simulator:
- **The knot zoom hardly zooms in.** It is sized once, at the reminder about 200 m before the knot, to fit the rider, the knot and 100 m after it. That makes 380–590 m across, about the navigation zoom (about 600 m). At 02 in Siegburg the map even got wider.
- **Big zoom-out after every knot:** up to 3 km for 6–12 s, then back. That is two large moves at every knot, with little use.
- **Tricky spots stay wide.** Their zoom is also sized once, at 150 m before, so at the 83 hairpin it stayed at about 480 m.
- **Off route the map pumps.** The off-route view has no limit. On the way from Dreesch to 06 (4.4 km) it showed 5–9 km, switching to about 300 m at every doubtful junction and back, four times in 3 minutes. At the wide zoom, the next turn can't be seen on the map.

The maintainer's intent: the zoom is there to help with tricky turns, on and off route, at knots and between them. Showing how far the next knot is after a knot isn't worth it. Keeping the route in view off route is useful, but secondary to a tricky turn.

## What Changes

- **Zoom only for tricky turns:** the map zooms in close only before a tricky spot; otherwise it stays at the navigation zoom. Tricky spots are:
  - two or more sharp turns close together, as today;
  - a turn-back on a leg's course, new: a turn of 150° or more away from the knots;
  - a knot of the route where the route turns by 60° or more, new: the turns the sign plate shows as left, right, sharp or back;
  - on a guided way, a doubtful junction, as today.
- **Closer as the rider comes closer:** from 150 m before the spot, the view keeps the rider, the spot and 30 m after it in view. As the rider comes closer, it tightens one zoom step at a time, down to about 150 m across, instead of being sized once.
- **Spots close together:** a second tricky spot within 100 m after the first continues the close zoom, without going back to the navigation zoom in between.
- **Removed:** the zoom from the reminder before every knot ("Zoom at a knot") and the zoom-out after passing a knot ("Zoom out after passing a knot"). A knot where the route goes straight on, or only bends slightly, keeps the navigation zoom.
- **Off route, capped:** while no tricky spot is close ahead, the map still keeps the rider and the end of the way back in view, but no more than about 1.5 km across. When that doesn't fit, it shows about 1.5 km around the rider, with the next turn of the guided way in view.

Out of scope:
- **Turn notices** and their problems off route ("Turn back now" followed at once by the next turn, repeated "Turn back now"). They get their own change.
- **The spoken turn-back notice.** It stays in `turn-back-at-bridges`, which is trimmed to it and builds on this change.
- **Single sharp turns between knots on the route.** The network's courses don't tell a bend from a turn at a junction, so they don't count. The guided way's doubtful junctions do.
- **The start question skipped** when Navigate is pressed before a position arrives (Android).
- **The header and the junction picture disagreeing** off route.
- **Map rotation** (heading up).

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`:
  - "Zoom while following", "Tricky spots on the route", "Zoom at a tricky spot", "Smooth zoom changes" and "Following the rider" change;
  - "Zoom at a knot" and "Zoom out after passing a knot" are removed;
  - "Turn-backs on the route" and "Off-route view at most 1.5 km" are added.

## Impact

- **Core (`modules/core`):**
  - `TrickyStretches.kt` finds turn-backs, and single-turn stretches for them.
  - `Navigation.mapFocus` places tricky spots at turning knots, drops the knot and after-knot foci, continues across close spots, and caps the off-route view.
  - `MapFocus` gives the view for the rider's place, so the apps can tighten it.
- **Apps:**
  - Android (`NetworkMap.kt`) and iOS (`NetworkMapView.swift`) re-zoom in steps while one focus lasts, instead of only when it changes.
  - Android's off-route `fitWayBack` gets the cap.
- **Tests:**
  - core unit tests for the focus;
  - the navigation replays record the focus kind, so they are recorded again (only the focus changes); the real-ride recordings don't record it;
  - a scratch focus trace over the real rides (as in the exploration) checks the result.
- **`turn-back-at-bridges`:** loses its zoom part and its turn-back definition to this change, and is applied after it.
