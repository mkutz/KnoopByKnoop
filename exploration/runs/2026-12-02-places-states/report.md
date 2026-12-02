# Run report: places' three states on each platform (2026-12-02)

Mission: explore knots-stand-out-from-places (uncommitted, local) on the web planner, iOS and Android. Run 08:38–08:48 by the clock, ended early: both app sessions are blocked.

- **Web** ([S1](sessions/S1-web.md)): the three states work and follow route edits and Undo. Bug **B1**: after a light/dark switch with the page open, the places keep the old appearance's images until reload.
- **iOS** ([S2](sessions/S2-ios.md)): bug **B2**, the app crashes on every start once the map has loaded: MapLibre iOS rejects the close layers' bare `false` filter ("Invalid filter value: filter value must be a non empty array"). Nothing else could be observed.
- **Android** ([S3](sessions/S3-android.md)): not run; the emulator does not start, the Mac's data volume is full (1.9 GiB free).

Open charters, by priority: iOS after B2 is fixed (start-up, then the `distance` filter); Android once there is disk space or on the phone (start-up first, same `false` filter); web: clicks near dots in a dense centre at zoom 14, hiking, knots' badges after an appearance switch, a long route.
Temporary artifacts: none left (the spike page was removed earlier); the iOS Debug build stays installed in the simulator; the console log is in the scratchpad.

## After the run (fixes, 2026-12-02)

- B2 fixed: `PlaceKind.filter` gives close layers `["has", "knoop-none"]` without a route instead of `false`. `["==", 1, 0]` was tried first and also crashed ("filter property must be a string"). A core test checks that every place filter is an array. The iOS app now starts in the simulator and shows the saved route; the places themselves are not explored yet.
- B1 fixed in source: `MapView.setDark` removes the planner's own images (`place-`, `knot-`, `route-`, `offer-flag`) before switching the style, so they are drawn again for the new appearance. Confirmed: a page loaded in dark mode at zoom 14 showed light-map dots (full colours, light edges) right after the maintainer switched the system to light, without a reload.

## Second round (09:22–09:38)
- iOS ([S2](sessions/S2-ios.md)): after the B2 fix the three states work: the `distance` filter works in MapLibre iOS, light and dark; tapping beside a place opens its card and fills it. Potential problem: railway stations' slate colour (#3D4A5C) is hard to tell from the grey state.
- Android ([S3](sessions/S3-android.md)): the cold boot failed too (zygote aborts: empty BOOTCLASSPATH); the emulator needs a wipe.
Stopped at the one-hour timebox. Open: Android (after a wipe or on the phone), iOS route edits and navigation, the railway colour question.

## Android after the wipe (09:40–09:48)
[S4](sessions/S4-android.md): the three states work on Android too: coloured dots and discs near the route, grey ones away from it, a tap beside a café opens its card and fills it. The railway colour question applies here as well. Not covered on Android: dark mode, route edits, navigation.
