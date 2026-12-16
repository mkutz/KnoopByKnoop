# Design

## Context

- iOS, `PlannerView.body`: `landscape = width > height + bottom safe area`. The side panel is `min(380, 40% of the width)` wide, and the sheet is presented when `!landscape`. The map stays the first view of the `HStack`, so switching layouts keeps it.
- Android, `PlannerScreen.kt`: `landscape = LocalConfiguration.current.orientation == ORIENTATION_LANDSCAPE`.
- Other specs say "in landscape" for the side-panel layout (Navigate's place, the network switch, the search, cutouts). The modified requirement makes wide portrait screens count as landscape, so those specs need no edits.
- What the Duo exploration saw:
  - after a fold, the map keeps its center and zoom, so on the narrower screen the route's ends are cut off;
  - after unfolding, the whole route showed (wider screen, same zoom);
  - in the side panel, the list's edit controls and the ferry rows sit at about 4 pt from the panel's edge, while the summary has 16 pt.

## Goals / Non-Goals

**Goals:**
- One rule on both apps: side panel when landscape, or when the screen is at least 600 wide.
- Keep what was in view when the map's size changes while planning.
- Even margins in the side panel.

**Non-Goals:**
- Posture-aware layouts (half-open), a new panel width, iPad (see the proposal).

## Decisions

1. **600 pt/dp as the threshold, not the size class.** 600 is Material's medium window width and a clear number for both apps. Phones in portrait are at most 440 pt (iPhone 18 Pro Max) and about 412–480 dp. The Duo's inner screen is 669 pt, and Android foldables' inner screens are about 600–700 dp. iOS's `horizontalSizeClass` would also be regular on large iPhones in landscape, where we're already landscape, but it's unclear on the Duo, and a number is easier to test. On iOS, the width is measured without the keyboard's safe area, as now, so the keyboard never switches the layout.
   - iOS: `let sidePanel = landscape || geometry.size.width >= 600`, which replaces `landscape` wherever the layout is chosen. `landscape` stays a name only where something really depends on the orientation, which is nowhere today.
   - Android: `val sidePanel = landscape || LocalConfiguration.current.screenWidthDp >= 600`. Alternative: the `WindowSizeClass` dependency. Rejected, as one more library for a single comparison.
2. **Keeping the view when the size changes.** Before the map's view changes size while planning, the app remembers the visible bounds. Afterwards, it fits the camera to those bounds with no padding beyond the existing insets for the panel and the buttons. The fitted zoom never exceeds the zoom before, so unfolding doesn't zoom in. This applies only while planning (`navigator.state == nil` on iOS, and the same on Android): while navigating, the camera follows the rider.
   - iOS: in `NetworkMapView`'s coordinator, on a bounds change of the `MLNMapView` (`layoutSubviews`, or the representable's update with a new size), use `visibleCoordinateBounds` from before the change and `setVisibleCoordinateBounds(_:edgePadding:animated: false)`.
   - Android: in the map's size-change callback, use the projection's visible region from before and `CameraUpdateFactory.newLatLngBounds`.
   - Rotating also goes through this path. "Rotating with a route" still holds: the map's position, i.e. what is in view, stays.
3. **Margins.** In the side panel, the `List` gets a leading content margin so the edit controls start at 16 pt (`.contentMargins(.leading, 12, for: .scrollContent)` or padding on the list, whichever lines up with the summary's 16 pt). In the sheet the margin is already right because of the sheet's own inset, so the margin is applied only in the side panel. Android gets checked for the same issue and fixed only if it has it.

4. **Wrapping in a narrow side panel.** This was added while applying. Beside the map, the ferry's state, the waypoint's name and the coming knot's place get `lineLimit(2)` instead of 1. The sheet keeps one line, as it has room. The panel's width stays, so the map keeps its width. Alternative: a panel at least 320–340 pt wide. Rejected by the maintainer, as it shrinks the map on the Duo to about 330 pt.
5. **Keeping the view, refined while applying.** The map remembers the part in view and not covered by the panel after every move by the user or the app. That excludes its own fits after a size change, MapLibre's own moves (no reason on iOS), and any move in the 1.5 s after a size change unless the user moves the map. On a size change it fits that part right away and again 0.3 s later, and again if the panel comes to rest within the 1.5 s, because the panel's height for the new layout can arrive before or after the map's new size. That replaces "never zooming in" in decision 2, and it drops the "skip while the camera moves" guard from the risks: on the Duo simulator that guard got stuck and let the map drift further out with every rotation. Measured on the Duo: rotating there and back twice gives the same view each time (zoom 11.04 in portrait, 10.94 in landscape).

## Risks / Trade-offs

- **A narrow map.** On the Duo's inner screen in portrait, the map is about 400 pt wide next to a 268 pt panel, about the same as a small phone in landscape. That's acceptable, and better than the stretched sheet.
- **The camera fit during a resize could fight the map's own handling, or a fit in progress**, e.g. right after opening a route. Folding exactly while a route is being fitted interrupts that fit, which is rare and acceptable. The map's own moves are left out by the rules in decision 5.
- **Checks are only by hand.** The Duo simulator needs the maintainer to click the posture buttons. On Android, a foldable emulator (e.g. a "Pixel Fold" AVD) may need creating.
