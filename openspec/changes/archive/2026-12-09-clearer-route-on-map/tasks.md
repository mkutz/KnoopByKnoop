# Tasks

## 1. Core: ridden route and leg ahead

- [x] 1.1 `Navigation`: the cut on the current leg's drawn course at the furthest place reached, searching forward from the last cut, kept while off route; `courseAhead` starts there; `riddenRoute` holds the passed legs' drawn courses plus the current leg up to the cut (design 1, 2)
- [x] 1.2 `MapFeatures.riddenRoute(...)` as GeoJSON lines
- [x] 1.3 Tests in the core: `Halfway along a leg`, `Turned back on a leg`, `Way back on the same road` (round trip out and back on one road: the way out ridden, the way back not), and that a passed knot moves the cut to the start of the new leg; `Riding along the route` as a unit test too

## 2. Core: places one zoom later away from the route

- [x] 2.1 `PlaceKind.layers`: zoom ranges from the `close` flag, away layers one zoom later (dots 15–16, icons 16–17, names 17+) (design 5)
- [x] 2.2 Update `PlaceKindTest` for `Places in a town`, `Names close up`, `Dots at zoom 14`; new tests `Town centre without a route` and `Town centre with a route` on the layers' zooms and filters

## 3. Apps

- [x] 3.1 Android `NetworkMap.kt`: source and layer `ridden-route` (thin, grey per light/dark) above `route` and `route-bridge`, below `route-ahead`; fed while navigating, emptied when navigation ends
- [x] 3.2 Android: add `next-knot` and `route-knots` after the position layers, `offer` still on top
- [x] 3.3 iOS `NetworkMapView.swift`: the same `ridden-route` layer and feeding
- [x] 3.4 iOS: `next-knot` and `route-knots` above the position layers
- [x] 3.5 Check that both apps' place layers take their zooms from `PlaceKind.layers` only (no hard-coded 14/15/16 left)
- [x] 3.6 Core: `LegArrows` (arrows every 20 m along the leg from the knot passed, beyond the cut, with bearing and level; `OPACITY` per zoom), `Navigation.arrowsAhead`, `MapFeatures.legArrows(...)`; tests for `Arrows stay on the course` and the levels (design 6)
- [x] 3.7 Android and iOS: `route-ahead-direction` draws `arrowsAhead` as rotated points on a source of its own, with `LegArrows.OPACITY`; emptied when navigation ends
- [x] 3.8 Replay bridge-at-83 on both platforms: the arrows ahead stay put while the rider moves, about as far apart as before at zoom 15 to 17; record the video again
  2026-12-09: replayed on both platforms; the arrows sit on the leg ahead pointing the riding way, evenly spaced, and no longer move with the rider.

## 4. Checks

- [x] 4.1 Mocked rides on the emulator and simulator (bridge-at-83, and the Siegburg ride started on the route): screenshots of the grey ridden part, the leg ahead from the rider, 83's badge above the arrow, light and dark; tune the grey with the maintainer
  2026-12-09: replayed light and dark on both platforms. 83's badge sits above the arrow on both, the leg ahead starts at the rider. The grey shows only where the track leaves the route (the loop at Fährhaus by 83); on the Siegburg ride the blue track covers it entirely. In dark it is a mid grey close to the grey of paths and minor roads.
- [x] 4.2 Utrecht centre at zoom 14, 15, 16 without and with a route, both apps and the web planner; tap a grey dot at zoom 15 and a close dot at zoom 14
  2026-12-09, route 31 to 86: without a route no places at 14, grey dots at 15, grey icons at 16; with it dots near the route at 14, coloured icons near it and grey dots further away at 15, names at 16. Both taps open the card on all three. The web planner shows the names of close places only from zoom 17, one zoom late; the live planner (before this change) also has no names at 16, so this predates the change.
- [x] 4.3 `openspec/checked-by-hand.md`: `Muted part after navigation`, `At a knot`, `Standing at the start`, `Name of a café`; update the zooms in the entries `Tapping a dot` and `Chosen place filled`
- [x] 4.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr`
- [x] 4.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=clearer-route-on-map`
