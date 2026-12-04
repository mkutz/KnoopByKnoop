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

**Camera padding from the resting panel.** While navigating and following in portrait, the map gets a camera padding: the top controls on top, the resting panel's height plus the attribution at the bottom. MapLibre then centres `setCenter`/`newLatLngZoom` in the free area, and the existing fits count it in (iOS already subtracts `contentInset` in its fits). iOS: `mapView.contentInset`; Android: the camera's padding (`CameraUpdateFactory.paddingTo`) in the same move as the next camera update.
- *Alternative: shift the centre coordinate by hand on each update.* Every fit and zoom rule would need it; the padding covers them all.

**Only the resting height.** The padding follows the panel's resting height (iOS `restingSheetHeight`; Android the sheet's top once its drag and settle animation ended), so the map moves once per drag, in the zoom rules' even move of about 1 s.

**Padding off when not following.** Without following (looked around, planning) the padding is cleared without moving the camera, so the map stays where the user put it; Recenter brings it back with the padding.

**The edge padding stays for the sides and the top.** Its bottom part becomes the panel's resting height plus the room for a badge, so a high panel no longer hides the knot or the end of the way back.

## Risks / Trade-offs

- [With the panel near the top, little map is left] → The rider is still in the middle of that strip; the zoom stays as it is, the fits zoom out to fit. Accepted: the rider chose to look at the list.
- [MapLibre's padding also moves the compass and the attribution on some versions] → Check both after the change; the attribution must stay visible.
