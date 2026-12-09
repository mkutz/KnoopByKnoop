# Proposal

## Why

The map exploration of 2026-12-07 found three places where the map hides what the rider plans and rides with:
- **Striped route behind the rider:** during navigation, the ridden part of the route shows the blue track on top of the orange route. That band reads like the route still ahead.
- **Knot hidden under the position:** the rider's arrow or dot covers the badge of the knot they are at, on both apps.
- **Places drown the network:** in city centres, places away from the route (hundreds of dots at zoom 14, dozens of café icons at zoom 15) bury the network lines and the knots.

## What Changes

- **Ridden part muted:** while navigating, the route stretch the rider has already ridden is drawn muted (thin, grey) under the blue ridden track.
  - Thick orange with arrows starts where the rider is, instead of covering the whole leg to the next knot.
  - The rest of the route stays thin orange. Where it rides a stretch again later, that stretch stays orange.
  - The ridden track's look itself is unchanged: blue, and a detour still shows beside the route.
- **Route knots above the position:** the badges of the route's knots, and the next knot's ring, are drawn above the rider's arrow and dot. The arrow, larger than a badge, still shows around it.
- **Places away from the route one zoom later:** places away from the route, and all places without a route, show as dots from zoom 15, with icons from zoom 16 and names from zoom 17.
  - Places close to the route keep today's zooms: dots from 14, icons from 15, names from 16.
  - Route points at places and the place whose card is open are unchanged.

Out of scope, each its own change if wanted:
- the network's and knots' contrast at village zoom, and dark-mode buildings (exploration finding E);
- a control to show the whole route again (finding F);
- the bridge at 83 looking like the rider is at the knot (finding C);
- the search marker covering knots (finding G);
- the off-route line, which the exploration did not reach;
- the web planner's own look, beyond what it shares with the apps through the core's place layers.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: "Ridden track" and "Leg ahead on the map" change, so the ridden part no longer shows orange and the leg ahead stands out only from the rider onwards; new requirements "Ridden part of the route muted" and "Route knots above the position".
- `map-planning`: "Places useful on a ride" and "Tapping a place on the map" — places away from the route, and all places without a route, start one zoom later.

## Impact

- **Core (`modules/core`):**
  - `Navigation` gives the course ahead from the furthest place reached on the leg, plus the route ridden so far.
  - `MapFeatures` gets a line for the ridden route.
  - `PlaceKind.layers` gets separate zoom ranges for close and away places.
- **Android (`NetworkMap.kt`) and iOS (`NetworkMapView.swift`):**
  - a new muted layer for the ridden route;
  - the route-knots and next-knot layers move above the position layers;
  - the place layers take their zooms from the core.
- **Web planner:** it shares `PlaceKind.layers`, so away places start one zoom later there too.
- **Tests:** core unit tests; replay tests are not affected (they record notices, not map lines).
