# Design

## Context

Both apps follow the rider by centring the camera on their position (`setCenter` on iOS, `newLatLngZoom` on Android in `NetworkMapView.swift` and `NetworkMap.kt`), so the rider sits in the middle of the whole map. The fits of the zoom rules and the way back to the route use a fixed edge padding (`edgePadding`, bottom 260 pt in portrait on iOS), sized for the resting navigation panel. The apps already know where the panel rests: iOS passes `restingSheetHeight`, settled 120 ms after the sheet stops, as `bottomInset` (used today for the map's buttons); Android's `buttonsBottom` reads the bottom sheet's live top.

## Goals / Non-Goals

**Goals:**
- The rider is never hidden by the panel while the map follows them in portrait.
- One even camera move after the panel rests, not a map that jitters with the drag.

**Non-Goals:**
- Moving the map while the rider looks around by hand, or while planning.

## Decisions

**The centre shifted by the panel.** While navigating and following, the camera's centre is put south of the rider by half the difference between the panel at the bottom and the controls at the top, so the rider is in the middle of the free part; the fits of the zoom rules and the way back to the route take the panel's resting height as their bottom padding. This is what `center(_:on:padding:)` already does for fits on iOS.
- *Alternative: MapLibre's content inset or camera padding.* On iOS the map adjusts its content inset to the safe areas by itself (`automaticallyAdjustsContentInset`), and the inset also moves MapLibre's attribution button up over the map; a shifted centre touches nothing else.

**Only the resting height.** The padding follows the panel's resting height (iOS `restingSheetHeight`; Android the sheet's top once its drag and settle animation ended), so the map moves once per drag, in the zoom rules' even move of about 1 s.

**Nothing moves when not following.** After looking around, a resting panel does not move the map; Recenter centres the rider above the panel again.

**The edge padding stays for the sides and the top.** Its bottom part becomes the panel's resting height plus the room for a badge, so a high panel no longer hides the knot or the end of the way back.

## Risks / Trade-offs

- [With the panel near the top, little map is left] → The rider is still in the middle of that strip; the zoom stays as it is, the fits zoom out to fit. Accepted: the rider chose to look at the list.
- [A shift by latitude assumes a north-up map] → Rotating the map by hand stops following, and Recenter keeps the rotation; check Recenter on a rotated map.
