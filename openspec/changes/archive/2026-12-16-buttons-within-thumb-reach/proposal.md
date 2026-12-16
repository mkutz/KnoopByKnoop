# Proposal

## Why

`side-panel-on-wide-screens` gave the unfolded iPhone Duo the map and the side panel side by side, but the buttons stayed where they are on a phone. Wherever the side panel shows, the map's button column and Navigate sit on the map's right edge, next to the panel. On the unfolded inner screen (669 pt wide) that is the middle of the device, out of reach of both thumbs when it is held with two hands. A phone in landscape has the same layout and the same problem. The maintainer noticed it on the Duo on 2026-12-16.

On the Duo's outer screen in portrait, the camera sits at the right edge, not at the top as on other iPhones. The system's safe area is a strip down the whole right side, so the button column and the gear move about 20 pt inward for the whole height of the screen. Only the camera's height needs that, and the strip below it stays empty (`exploration/runs/2026-12-16-iphone-duo/evidence/apply-duo-folded-before.png`).

## What Changes

- **Split by thumb wherever the side panel shows** (wide screens, unfolded phones, phones in landscape, while planning and while navigating):
  - The map's button column (search, position with nearest knots, zoom, and recenter while navigating) moves to the map's left edge, at the bottom, for the left thumb.
  - Navigate, and Stop while navigating, moves to the bottom right corner of the side panel, for the right thumb. On iOS it's the round 56 pt button, on Android the floating action button, which replaces Android's round icon button in the side panel's header.
  - The side panel's actions (Share, Clear, Undo, Back to start, the download symbols) stay where they are. The maintainer chose this over moving them down too.
- **Camera beside the screen:** in portrait, where the camera sits at a side edge, as on the Duo's outer screen, the button column stands as far from the screen's edge as on a phone with the camera at the top. Only controls level with the camera keep clear of it.
- Phones in portrait without a side panel keep today's layout: the column on the sheet's edge at the right, Navigate at its foot.

## Out of scope

- Moving the side panel's actions (Share, Clear, Undo, Back to start) into thumb reach. Considered and not chosen.
- Swapping the map and the side panel, or a left-handed layout.
- A layout for half-open that puts the map above the fold. Still open from `side-panel-on-wide-screens`.
- The network switch and the gear at the top of the map, which keep their places, except for keeping clear of the camera.
- iPad support, and store screenshots of the new placement.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `map-planning`:
  - "Map buttons in groups": the column stands at the map's bottom left wherever the side panel shows, and at the screen's edge below a camera that sits at the side.
  - "Clear actions in the planner panel": Navigate and Stop stand at the bottom right corner of the side panel, on both apps.

## Impact

- iOS: `apps/ios/KnoopByKnoop/NetworkMapView.swift`, where the button column and Navigate are laid out (`addZoomButtons`), and `PlannerView.swift` for the side panel's bottom, which Navigate must not hide (the last waypoint stays reachable). The camera at the side needs the safe area's shape. UIKit's `UIViewLayoutRegion` (iOS 26, bar regions from 27.1) may give it. The app supports iOS 17, so a fallback is needed.
- Android: `apps/android/.../PlannerScreen.kt` (Navigate's place in the side panel, `NavigateInHeader`) and `NetworkMap.kt` (the column's side).
- The Android lock screen's hold-to-stop button takes the usual Stop button's place (`knot-navigation`), so it follows without a spec change.
- `openspec/checked-by-hand.md` for the new and changed scenarios, checked on the Duo simulator, an iPhone in landscape and the Android emulator.
