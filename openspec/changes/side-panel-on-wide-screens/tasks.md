## 1. iOS

- [x] 1.1 In `PlannerView`, choose the side panel when landscape or the width is at least 600 pt, and use it everywhere `landscape` chooses the layout (sheet, `MessageAlert`, detents, insets, search overlay)
- [x] 1.2 In `NetworkMapView`, keep the visible bounds when the map's size changes while planning: fit to the bounds from before, never zooming in, not while navigating and not during an animation the app started
- [x] 1.3 Give the waypoint list in the side panel the summary's leading margin for the remove controls, the ferries and the coming knots
- [x] 1.5 Beside the map, let a ferry's state, a waypoint's name and a coming knot's place take two lines
- [x] 1.4 Build for the Duo simulator and the iPhone 18 Pro simulator

## 2. Android

- [x] 2.1 In `PlannerScreen.kt`, choose the side panel when landscape or `screenWidthDp >= 600`, wherever `landscape` chooses the layout
- [x] 2.2 Keep the visible region when the map's size changes while planning, as on iOS
- [x] 2.3 Check the side panel's margins in landscape on the emulator, and align them with the summary if they're off
- [x] 2.4 `./gradlew :apps:android:assembleDebug`

## 3. Checks

- [x] 3.1 Add to `openspec/checked-by-hand.md` under `map-planning`:
  - "Unfolded in portrait": iPhone Duo simulator in DeviceHub, fully open, rotated to portrait; Android foldable or resizable emulator unfolded;
  - "Phone in portrait": iPhone 18 Pro simulator and the Android emulator in portrait;
  - "Folding with a route": Duo simulator, demo route, fully open then folded; Android foldable emulator if available;
  - "Margins in the side panel": iPhone 18 Pro simulator and the Android emulator in landscape with the demo route;
  - "Narrow side panel": Duo simulator, fully open in portrait, with the demo route; Android emulator with `wm size` at about 700 dp wide.
- [x] 3.2 Check these on iOS with a throwaway UI test that opens the demo route, while the maintainer clicks the Duo's posture buttons. Recheck "Rotating with a route" and "Planning in landscape" on the iPhone 18 Pro. Record the results in the lines.
- [x] 3.3 Check these on Android on the emulator, if a foldable or resizable AVD exists or can be created, and record the results.
- [x] 3.4 Add a CHANGELOG entry under Unreleased in CHANGELOG.md, .de, .nl and .fr
- [x] 3.5 Run `./gradlew check` and `./gradlew checkScenarios -Pchange=side-panel-on-wide-screens`
