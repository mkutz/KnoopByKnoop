# Design

## Context

- iOS, `NetworkMapView.addZoomButtons`: one `UIStackView` column (search, position with nearest knots, zoom, recenter, then Navigate/Stop as `main`). It is trailing-aligned and pinned to the safe area's trailing edge −12, with its bottom on the sheet's top edge (`aboveSheet`) and its top at least `topControls` below the safe area. In landscape the map is the left part of an `HStack` with the side panel, so "trailing" is the edge next to the panel.
- Android: in portrait the column stands above the Navigate floating action button at the sheet's edge. In the side-panel layout, Navigate is a round icon button at the end of the side panel's header (`NavigateInHeader`, `PlannerScreen.kt`), and the column is at the map's bottom right.
- The Duo's outer screen in portrait has the camera at the right edge, at roughly the top quarter. The status icons (clock, Wi-Fi) stand stacked beside it, and the safe area's right inset covers the whole height. The top inset is small, so the network switch sits near the top edge.
- The side panel is `min(380, 40% of the width)` wide: 268 pt on the Duo's inner screen in portrait.

## Goals / Non-Goals

Goals: in every side-panel layout, the map's buttons and Navigate/Stop within reach of the thumbs of a phone held with both hands. Below a camera at the side, the column at the usual distance from the edge.

Non-goals: moving the panel's actions, a left-handed layout, half-open, iPad.

## Decisions

1. **Split by thumb** (chosen by the maintainer from three mockups, the others being "all on the left edge" and "panel actions low too"). The column goes to the map's bottom left, leading-aligned, pinned to the safe area's leading edge +12 and to the map's bottom above the home indicator. Navigate/Stop leaves the column and goes to the side panel's bottom right corner.
   - On iOS, `main` becomes its own view, laid out by `PlannerView` over the side panel's bottom right corner, not by the map. In portrait it stays at the foot of the column, so the column keeps a slot for it there. That is simplest if `NetworkMapView` keeps building the button and `PlannerView` only tells it where to stand: `besidePanel` already reaches the map, and the map can pin `main` to the window's trailing safe edge and bottom, which in the side-panel layout is the side panel's corner.
   - On Android, `NavigateInHeader` goes away. In the side-panel layout the floating action button is placed in a `Box` over the side panel's bottom end, with the navigation bar's and cutout's insets.
   - The waypoint list in the side panel gets bottom content padding of 56 + 2 × 16, so its last row can scroll clear of the button.
2. **Same rule while navigating.** Zoom and recenter stay in the column, so they go to the bottom left, and Stop takes Navigate's place. The Android lock screen's hold-to-stop button takes Stop's place (`knot-navigation`), so it moves with it.
3. **Camera at the side, only where it is.** In portrait, if the leading or trailing safe inset is larger than the top inset, the camera is beside the screen.
   - First choice: UIKit's layout regions (`UIView.edgeInsets(for:)` with `UIViewLayoutRegion`, iOS 26; bar regions on one edge from iOS 27.1). They may report the camera's real extent, for example a bar region on the right edge with the column's width. Probe them on the Duo simulator first, and use them where they give a smaller inset below the camera.
   - Fallback, also for iOS 17–25 (which have no side-camera phones): treat the top part, down to the bottom of the status icons beside the camera, as the camera's height, read from `window.windowScene.statusBarManager.statusBarFrame` when that is a side frame, or else a fixed 30% of the height. Controls below it use the screen edge + 12; the gear, if level with it, keeps the safe inset.
   - Android has no side-camera phones in portrait among the tested ones. `WindowInsets.displayCutout` gives the cutout's exact rects, so the same rule can use `boundingRects` if it ever applies. Not part of the checks.
4. **No new spec requirement.** The placement changes two existing requirements. "Landscape layout" already says what applies in landscape applies to wide portrait screens, so no other spec needs edits.

## Risks / Trade-offs

- **The bottom-left corner holds the MapLibre logo and info button** on both apps. The column stands above them, which costs about 30 pt of the column's room. On a phone in landscape (about 400 pt tall), the existing rule leaves out the zoom group first when it doesn't fit.
- **Navigate over the side panel** covers the list's corner. The bottom padding keeps the last row reachable. A ferry row or a long waypoint name under it scrolls away.
- **Right-handed bias:** Navigate is on the right. That fits a two-handed hold, and one-handed use in landscape is rare. A left-handed option is out of scope.
- **Layout regions on the Duo may behave differently on a real device than in the simulator.** The fallback keeps today's inset wherever the camera's height is unknown, so the worst case is today's layout.
- **Muscle memory:** riders who know the right-hand column in landscape find it on the left. The CHANGELOG says so.

## Open Questions

- Do the iOS 27 layout regions report the side camera's extent on the Duo? Answered by the first apply task.
