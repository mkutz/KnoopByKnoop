# Proposal

## Why

While navigating in portrait, the map keeps the rider in the middle of the whole map. When the rider drags the panel up to half the screen to see the coming knots, that middle is under the panel, so their own position is hidden right when they look at what comes next (the maintainer, 2026-12-04).

## What Changes

- **The rider stays above the panel:** while the map follows the rider, it keeps them in the middle of the part of the map the panel leaves free, between the controls at the top and the panel, at any panel height.
- **When the panel moves:** once the rider stops dragging, the map moves in one even move so they are in view again; it does not jump with every step of the drag.
- **What lies ahead too:** where the map shows more than the rider (the next knot close by, the way back to the route off route, a doubtful junction), it fits that into the same free part.

## Out of scope

- The map after the rider moved it by hand: it stays where they put it, as now, until they tap Recenter.
- Landscape, where the side panel does not cover the map.
- Planning: the map does not move when the panel is dragged while planning.
- How high the panel can be dragged.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `knot-navigation`: "Following the rider" keeps the rider and what lies ahead in the part of the map above the panel.

## Impact

- iOS: `NetworkMapView.swift` (following, the zoom rules' fits), `PlannerView.swift` (passing the settled sheet height while navigating).
- Android: `NetworkMap.kt` (following and fits), `PlannerScreen.kt` (the sheet's settled top).
- No core changes.
