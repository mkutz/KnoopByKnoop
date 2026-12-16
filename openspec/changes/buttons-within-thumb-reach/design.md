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
   - On iOS, the map can't place a view over the side panel, which is outside its bounds. So beside the side panel, `PlannerView` passes no main action to the map and shows its own `MainActionButton` (SwiftUI, the same 56 pt filled circle, symbol, spinner, accessibility label and identifier) over the panel's bottom right corner. It's not shown over the search, the info or the ferry question. In portrait the map's button at the foot of the column stays.
   - On Android, the header's Navigate button and Stop go away (`NavigateButton`, `StopIconAction`, `navigateInHeader`). In the side-panel layout the floating action button is placed in a `Box` over the side panel's bottom end, with the navigation bar's and cutout's insets.
   - The waypoint list in the side panel gets bottom content padding of 56 + 2 × 16, so its last row can scroll clear of the button.
2. **Same rule while navigating.** Zoom and recenter stay in the column, so they go to the bottom left, and Stop takes Navigate's place. The Android lock screen's hold-to-stop button takes Stop's place (`knot-navigation`), so it moves with it.
3. **Camera at the side, only where it is.** iOS 27.2's bar region on one edge (`UIView.edgeInsets(for: .bar(onEdge:))`) tells where a bar along that edge can start and how far in. Measured on the Duo's outer screen while applying:
   - in portrait, safe right inset 84 pt for the whole height, but a right-edge bar starts at y ≈ 216 pt with 24 pt;
   - in landscape, safe left inset 84 pt, but a left-edge bar starts at y = 82 pt with 26 pt.

   So for the edge the column stands on (right in portrait, left beside the side panel): if the safe inset on that side is larger than the top inset, and the bar region needs less than the safe inset, the column stands at the screen's edge + 12. Buttons whose top is above the bar's start are moved in by the safe inset, clear of the camera. A Dynamic Island in the middle of a regular iPhone's edge in landscape makes the bar need the full safe inset, so nothing changes there. Before iOS 27.2 the column keeps the safe area, as today; no side-camera iPhone runs those versions. The button column takes touches on buttons moved out of its bounds (`MapButtonColumn.point(inside:)`).
   - Android needs nothing here for now; `WindowInsets.displayCutout` has the cutout's exact rects if a side-camera phone in portrait turns up.
   - The column's buttons are in a stack, so the buttons moved in leave a step in the column on the Duo's outer screen in portrait. That is the price of keeping the lower buttons at the edge.

4. **No new spec requirement.** The placement changes two existing requirements. "Landscape layout" already says what applies in landscape applies to wide portrait screens, so no other spec needs edits.

## Risks / Trade-offs

- **The bottom-left corner holds the MapLibre logo and info button** on both apps. The column stands above them, which costs about 30 pt of the column's room. On a phone in landscape (about 400 pt tall), the existing rule leaves out the zoom group first when it doesn't fit.
- **Navigate over the side panel** covers the list's corner. The bottom padding keeps the last row reachable. A ferry row or a long waypoint name under it scrolls away.
- **Right-handed bias:** Navigate is on the right. That fits a two-handed hold, and one-handed use in landscape is rare. A left-handed option is out of scope.
- **Layout regions on the Duo may behave differently on a real device than in the simulator.** The fallback keeps today's inset wherever the camera's height is unknown, so the worst case is today's layout.
- **Muscle memory:** riders who know the right-hand column in landscape find it on the left. The CHANGELOG says so.

## Open Questions

- Answered while applying: yes, iOS 27.2's bar regions report where the side camera ends (decision 3).
