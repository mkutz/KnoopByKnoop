# Proposal

## Why

On the map, highlighted places are louder than the knots: a place is a solid, saturated disc the size of a knot badge, while a knot off the route is a thin grey ring. In a town at zoom 14–15 the knots, which are what you plan with, drown among cafés and shops, and a place hardly changes once it is on the route. The planner exploration of 2026-12-01 found this on the web, and the apps draw places the same way. What matters on a ride is whether a place is worth a short detour from the route, not every café in town. Mockups: https://claude.ai/artifact/SqLk4QrygksZJbGWuk6oWm (boards "Three states, light" and "Three states, dark"; the dots from board "D").

## What Changes

- Places get the knots' three states:
  - **Away from the route, or no route:** grey, like a knot off the route.
  - **Close to the route:** in the kind's colour, like a knot the route passes. Close means a detour there and back of about five minutes: about 500 m cycling, 150 m hiking. So places worth a short detour stick out while planning and while riding.
  - **In the plan or chosen:** a place whose card is open, and a place that is a route point, is filled in its kind's colour with a white edge, as a place on the route is drawn today.
- **Zoom 14:** a place is a small dot without icon, grey or coloured as above. Knots are the only badges.
- **From zoom 15:** a place is an outlined disc a size smaller than a knot badge, white (dark on the dark map), with ring and icon grey or coloured as above. Names from zoom 16, as today.
- **Dark map:** coloured dots, rings and icons use a lighter tint of each kind's colour; the filled discs keep the same colours on both maps.
- **Corner symbols:** the small dark corner symbols on waypoint badges (start, stop, end, round trip) get a thin white edge in the web planner, as the apps already draw them, so they don't vanish on the dark map.
- Tapping a dot works like tapping a disc: the card opens at the place. Taps are matched by distance, not by icon size.
- All three frontends: web planner, Android, iOS.

## Out of scope

- The knots' own look off and on the route (apart from the web planner's corner symbols).
- Which places are highlighted, the kinds and their colours on the light map.
- The search's zoom: all frontends already show a hit at zoom 14, where the knots now lead.
- The apps' switch for places, the place card and its contents.
- The route list's and the panel's place badges, which show places on the route and stay as they are.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: "Places useful on a ride" draws places in three states (grey, coloured close to the route, filled in the plan), as dots at zoom 14 and outlined discs from zoom 15, with tints on the dark map; "Tapping a place on the map" covers dots and fills the chosen place; a new requirement gives the corner symbols a white edge, as the apps have it.

## Impact

- `modules/core`: `PlaceKind` gets the dark tints, the zoom from which outlined discs replace dots, and the "close to the route" distance per network type; a simplified course line of the route for the map to measure against.
- `web`: `Badges.kt` (dot, outlined and chosen place images, corner edge), `MapView.kt` (dot layer, chosen place, tap query).
- `apps/android`: `PlaceIcons.kt`, `KnotBadges.kt`, `NetworkMap.kt`.
- `apps/ios`: `PlaceIcons.swift`, `KnotBadges.swift`, `NetworkMapView.swift`.
- Store screenshots that show places may need to be taken again.
