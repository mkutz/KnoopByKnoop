# Design

## Context

Both apps build their map from the same layers, in this order from bottom to top (`NetworkMap.kt` `addLayers`, `NetworkMapView.swift` layer setup):
1. place layers below the `marker`;
2. `connections`, `route`, `route-direction`;
3. `route-ahead` and `route-ahead-direction`;
4. `ridden-track` (blue, half the route's width, the same offset);
5. `knots`, the ways to the route;
6. `next-knot`, `route-knots`, `offer`;
7. `my-position`, `position`, `position-arrow`.

While navigating:
- **Route:** the `route` layer is drawn thin.
- **Leg ahead:** `route-ahead` draws `Navigation.courseAhead` thick with arrows. That is the whole drawn course from the knot just passed to the next one, behind the rider too.
- **Ridden track:** `ridden-track` lies on top of both. So behind the rider, the thick orange shows at both edges of the blue: the stripes seen on 2026-12-07.

`Navigation` already knows how far the rider got on the current leg:
- `DirectionWatch.furthestPlace` is in metres along `courses[nextIndex - 1]` (the routing course).
- The map draws `drawnCourses` instead, which go through the fitting signposts.

Places come from `PlaceKind.layers`, which are shared by the apps and the web planner:
- Three zoom ranges: dots 14–15, icons 15–16, named 16+.
- Each range has a grey layer (away) and a coloured layer (close), with a filter that splits on the distance to the route's close line. Without a route, everything goes to the grey layers.

## Goals / Non-Goals

**Goals:**
- Behind the rider, the route is drawn thin and grey under the blue track; ahead, it is orange.
- The route's knot badges and the next-knot ring lie above the rider's arrow and dot.
- Places away from the route start one zoom later; close places keep their zooms.
- The same on Android and iOS, light and dark, offline.

**Non-Goals:**
- No change to how the ridden track is recorded, filtered or drawn.
- No change to the network's knots (not on the route) or their order.
- No new place kinds or collision rules; the web planner only follows the shared layers.
- None of the other exploration findings (C, E, F, G).

## Decisions

### 1. The ridden route is a line from the core

**Approach:** the core gives the map a third line, besides the course ahead and the route: the route ridden so far.
- It is the drawn courses of all passed legs, plus the current leg's drawn course up to the furthest place reached.
- `Navigation` gets `riddenRoute: List<List<GeoPoint>>`, and `MapFeatures` gets `riddenRoute(...)` as GeoJSON.
- `courseAhead` starts at that same cut.

**Why the core:** the furthest place lives there. Cutting at it keeps both apps the same, and it can be unit tested.

**Alternative:** cut the route at the rider's current position in the apps. Rejected:
- the furthest place is what "Turned back on a leg" asks for;
- the apps would need their own nearest-point logic.

### 2. Following the furthest place on the drawn course

`furthestPlace` is measured along the routing course, but the map draws the drawn course, which can differ near knots with several signposts. So the furthest place on the drawn course is followed on its own, as the leg's courses are followed for passing a knot.

**Approach:** `RideState.riddenMeters` holds the furthest metres along the current leg's drawn course.
- Each precise fix on the route looks near the last place, within the reach the fix could have moved, so the cut cannot jump where the course passes near itself, as over a bridge and down to below it.
- Only if the rider is off that window but on the course elsewhere, as after a short cut, does it take the nearest place.
- The cut only moves forward.
- It is 0 after passing a knot, unchanged while off route, and `null` before the first knot. When starting on the route nearby, it starts at the nearest place.

### 3. The ridden route is drawn below the route ahead and the rest

**Approach:**
- **New layer `ridden-route`:** a thin line, the width of the thin route, with the same offset. It is grey: the knots-off-the-route grey on the light map, and a mid grey on the dark map.
- **Placement:** directly above `route` and below `route-ahead`, so:
  - a stretch ridden again in the other direction keeps its orange (it has its own offset side anyway);
  - the blue track stays on top.
- **Covering the orange beneath:** the `route` layer still draws the whole route thin in orange under it. The grey line is as wide as the thin route, so the orange beneath is covered.
- **Arrows:** where the ridden route lies, the thin route's direction arrows are hidden already (no arrows while navigating), so no filter is needed there.

**Alternative:** split the `route` source into ridden and not-ridden features. Rejected: it mixes navigation state into the planning source that Undo, files and the web share.

### 4. Knots above the position: move two layers

**Approach:**
- Add `next-knot` and `route-knots` after the position layers (`my-position`, `position`, `position-arrow`) on both apps. `offer` stays on top.
- The network's `knots` layer stays below.

**Why it still reads:**
- The arrow is 44 pt and a route badge about 26 pt, so the tip and tail show.
- The dot is 30 pt with its white outline, so a ring of blue stays.

### 5. Place zooms per close/away layer

**Approach:**
- `PlaceLayer`'s zoom range comes from its `close` flag:
  - close: dots 14–15, icons 15–16, named 16+ (unchanged);
  - away: dots 15–16, icons 16–17, named 17+.
- `PlaceKind` gets `AWAY_ZOOM_SHIFT = 1.0`, and `layers` builds both sets.
- Because the apps and the web planner already take `minZoom`/`maxZoom` from `PlaceKind.layers`, no app code changes beyond that.

**Hit-testing:**
- A tap queries `PlaceKind.layerIds` and needs no change.
- The filled state of a chosen place ("place whose card is open") is drawn by its own layer at any zoom and does not change.

### 6. The leg ahead's arrows stay on the route

Found on the replay video of 2026-12-09: since the leg ahead starts at the cut (decision 1), its arrows moved with the rider. The map spaces arrows placed along a line by a number of pixels from the line's start, so all of them slid forward whenever the start did, as if the rider pushed them.

**Approach:** the core places the arrows, as points, instead of the map placing them along the line.
- `LegArrows.along(line, from)` puts an arrow every `ARROW_METERS` (20 m) along the leg's drawn course, counted from the knot just passed, and keeps those beyond the cut. Each has the course's bearing there and a `level`: how often its number is divisible by two, up to `MAX_LEVEL`.
- `Navigation.arrowsAhead` gives them for the current leg; `MapFeatures.legArrows(...)` as GeoJSON points with `rotate` (the bearing less 90°, as the arrow image points east) and `level`.
- The apps draw them in `route-ahead-direction` on a source of their own, rotated with the map and offset to the route's side as before. `LegArrows.OPACITY` hides every other arrow per zoom step out from 17: an arrow shows from zoom 17 − `level`. So they stay about 50 px apart, as the 48 px spacing before, and the ones that stay keep their places when zooming out.

**Why the core:** the arrows' places come from the leg and the cut, which live there, and both apps then draw the same.

**Alternatives:**
- Arrows on the whole leg, hidden behind the rider by a layer above them: whatever covers them there also covers the ridden track or shows as a band. Rejected.
- Starting the arrows' line at a fixed step behind the rider: the arrows' pixel spacing is a different number of metres at every zoom, so they would still jump at each step. Rejected.
- A zoom filter instead of the opacity: filters are evaluated at whole tile zooms, a level late with 512-pixel tiles. Rejected.

The arrows on the rest of the route (`route-direction`, while planning) and in the web planner are not changed.

## Risks / Trade-offs

- **Badge over the arrow at a knot:** the rider's direction is less visible for the second they pass a knot. That is accepted, because the header and voice carry the direction there. To be judged on a ride.
- **Grey ridden route on the dark map:** it must stay visible under the blue track but not compete with the orange. The colour is tuned with screenshots, as for quiet-major-roads.
- **Cut lags the rider:** the furthest place only moves with fixes on the course, so the thick part starts slightly behind the arrow at times. That is acceptable, and better than ahead of it.
- **Fewer places when browsing a town without a route:** someone looking for a café must zoom in one step more. The close places along a route, the main use, are unchanged.
- **Web planner:** it changes with the shared layers. Its spec has no place zooms of its own, so it is checked by hand once.
