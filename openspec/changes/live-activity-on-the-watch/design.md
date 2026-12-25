# Design

## Context

- `NavigationLiveActivity.swift` declares the lock screen card and the Dynamic Island. It has no supplemental families, so the watch currently builds its view from `compactLeading` and `compactTrailing`.
- The app supports iOS 17 (`project.yml`). `supplementalActivityFamilies(_:)` and the `activityFamily` environment value exist from iOS 18.
- The content state already carries everything the watch needs: `row.kind`, `next`, `follow`, `distance`, `remaining`, `turnDegrees`, `arrowDegrees` and `inverted`. `Navigator.swift` updates the activity with `activity.update(ActivityContent(state:staleDate:))`, without alerts, about every 100 m and on each change of state.
- The extension has its own building blocks: `SignKnot`, `SignPlateView`, `WarningTile`, `Minimal`, `CompactLeading`.

## Goals / Non-Goals

**Goals:**
- A watch layout made from the existing row, readable at a glance on a 40–49 mm watch.
- No change for iOS 17, the lock screen or the Dynamic Island.

**Non-Goals:**
- A watch app, alerts or haptics, Skip/Keep, Wear OS (see the proposal).

## Decisions

1. **Branch on `activityFamily` inside the lock screen closure.** With `.small` declared, the system renders the `ActivityConfiguration` content closure for the watch with `activityFamily == .small`. The closure switches: `.small` gives `WatchView`, anything else gives `LockScreenCard`. Alternative: a second widget in the bundle. Rejected, because a single `ActivityConfiguration` per attributes type is how ActivityKit chooses the views.
2. **iOS 18 gate.** `supplementalActivityFamilies` is applied through a small `WidgetConfiguration` extension with `if #available(iOS 18.0, *)`. If its `some WidgetConfiguration` return types don't line up, the fallback is two `NavigationLiveActivity` variants in the `WidgetBundle`, chosen with `if #available` (WidgetBundleBuilder supports it). The first implementation task checks this by building for iOS 17 and 18.
3. **`WatchView` layout.** It is dark, like the watch. The watch gives it 176 × 72.5 points (42 mm, watchOS 27.3), so instead of two full rows it has one large element on the left and two short lines beside it:
   - left: what to look for (`SignPlateView` with the turn's arrow close to a knot; the badge far from it; `WarningTile` off route or riding the wrong way);
   - right, on top: the distance, bold with digits of equal width (`remaining ?? distance`);
   - right, below: the next knot close to a knot, the number to follow far from it (after ›), and off route or riding the wrong way the next knot when the row has one.
   - Text scales down (`minimumScaleFactor`) instead of being cut off. Badges keep their corner symbols, as on the lock screen, because the watch has more room than the minimal island.
4. **No Stop button.** On the watch, a tap on the Live Activity opens its larger view or the app on the iPhone. Leaving out the button avoids ending a ride by mistake. Whether an `AppIntent` button would even run from the watch doesn't matter for this change.
5. **No alerts.** They would bring words onto the watch. Keep `update` as it is.
6. **CarPlay.** It also uses `.small`. The same dark view is acceptable there. Checking CarPlay is not required, but a look in the CarPlay simulator is worthwhile if it's cheap.

## Risks / Trade-offs

- **How the watch shows it is checked only by hand.** It needs a paired iPhone and watch simulator, or a real watch. Live Activities on a paired watch simulator need Xcode 16 or later. The simulators of Xcode 27.3 do relay them (2026-12-24), a few seconds late.
- **Smart Stack relevance.** The watch decides when to put the Live Activity at the top. We don't control it beyond the existing updates. In the simulator (2026-12-24, iPhone locked) the watch showed the Live Activity's icon above the clock but did not open the Smart Stack by itself. Our updates don't tap the wrist, as they carry no alert. Whether the notices' notifications do is open: none reached the simulated watch, which doesn't know the iPhone's app.
- **Stale views.** The watch shows what the iPhone last sent. Between 100 m updates the distance may lag, just as on the lock screen today.
- **More upkeep.** It's one more layout to keep in step when the header's row changes.
