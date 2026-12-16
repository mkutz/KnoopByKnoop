# Proposal

## Why

The exploration of the iPhone Duo on 2026-12-16 (`exploration/runs/2026-12-16-iphone-duo`) found that the app survives every posture, and that in landscape the inner screen already gets the map and the panel side by side. In portrait, though, the unfolded inner screen (669 × 951 pt) gets the phone layout stretched to iPad mini width: a bottom sheet running the whole width, a smaller map, and the map's buttons small at the edge. The reason is that both apps choose the side panel by orientation alone.
Two smaller flaws turned up as well:
- After folding while planning, the map no longer shows the whole route: the map keeps its center and zoom on the narrower screen, so the ends of the route are cut off.
- In the side panel, the waypoints' remove controls and the ferry rows touch the panel's left edge, while the summary above them has a margin. The maintainer noticed it on the Duo, and it's the same side panel as on every phone in landscape.

A modest effort for the new form factor, which also helps Android foldables.

## What Changes

- **Side panel on wide screens:** a screen at least 600 pt (iOS) or 600 dp (Android) wide is laid out as in landscape, also in portrait: the map and the side panel side by side. Phones in portrait stay below that width and keep the sheet.
- **What was in view stays in view:** when the map's size changes while planning (folding, unfolding, rotating, the side panel appearing or disappearing), the map shows at least the part that was in view before, zooming out if needed, instead of keeping only its center and zoom. While navigating, the map keeps following the rider as before.
- **Margins in the side panel:** the waypoints' remove controls, the ferry rows and the coming knots get the same margin from the panel's edge as the summary above them.
- **Text in a narrow side panel:** a ferry's state, a waypoint's name and a coming knot's place wrap to a second line instead of being cut off. Found while applying: at 268 pt, the side panel on the Duo (and on any screen under about 800 pt wide in landscape) showed "Closed until 1…". The maintainer chose wrapping over a wider panel.

## Out of scope

- A layout for half-open that puts the map above the fold and the panel below it. The hinge's position in landscape is unverified, and it needs the posture APIs.
- A wider side panel, or a different panel width on wide screens. The existing rule, at most 380 points or 40% of the width, stays.
- iPad support. The app stays iPhone-only (`store-listing`).
- Dark mode, the keyboard on the inner screen, and the Live Activity on the Duo, none of which the exploration reached.
- Store screenshots for the Duo.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `map-planning`: "Landscape layout" also covers wide screens in portrait, keeps what was in view when the map's size changes, and gives the side panel's rows a margin.

## Impact

- iOS: `apps/ios/KnoopByKnoop/PlannerView.swift`, where `landscape` is computed and the waypoint list's insets live in the side panel, and `NetworkMapView.swift`, for the camera when its size changes.
- Android: `apps/android/.../PlannerScreen.kt`, where `landscape` comes from the orientation; the map's camera when its size changes; the side panel's row padding, if Android has the same margin issue.
- No change in the core.
- Checks by hand: the Duo simulator in DeviceHub for iOS, and a foldable or resizable Android emulator, if one is available.
