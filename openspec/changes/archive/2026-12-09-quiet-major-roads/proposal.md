# Proposal

## Why

The route is an orange line, and the base map (OpenFreeMap's liberty and our dark variant of it) draws motorways in orange and trunk, primary, secondary and tertiary roads in yellow. Near the bigger roads in Germany the route reads as one more road, and it is hard to tell where it runs (the maintainer, 2026-12-05).

## What Changes

- **Quiet big roads:** the base map draws motorways, trunk, primary, secondary and tertiary roads, with their links, bridges and tunnels, in neutral colours: light grey and white with a grey edge on the light map, greys on the dark map. They keep their widths, so the road hierarchy stays readable, and their names and number shields.
- **The route stands alone in orange:** no other line on the map is orange or yellow, on the light and the dark map, online and with the base map stored for offline use.
- **Bridges over the route** (see "Route and bridges") are copies of the base map's bridge layers and take the quiet colours too.

## Out of scope

- An outline around the route line, and another colour for the route: alternatives to revisit only if the route still gets lost after this.
- Minor roads, paths, cycleways and railways, which are white, grey or dashed already.
- The web planner on the project website.
- The colours of the knot network, the ridden track and the rider.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: a new requirement "Quiet roads on the base map".

## Impact

- Core: the road layers and their quiet colours for light and dark, shared by both apps (next to `MapFeatures.kt`).
- iOS: `NetworkMapView.swift`, when the style has loaded, before the bridge copies.
- Android: `NetworkMap.kt`, the same.
- No change to the style files or to `:pipeline:darkStyle`.
