# Charter

Explore the places' three states, the dots at zoom 14, tap matching and the corner symbols in the iOS app on the simulator (iPhone 18 Pro, iOS 27.2), with the local Debug build of knots-stand-out-from-places, to find where they mislead or fail; especially whether MapLibre Native evaluates the `distance` filter at all. Part of run 2026-12-02-places-states (started 08:38, deadline 09:38), see S1-web.md.

# Session log

### Experiment E1
Question: does the iOS map show the three states at all (does the `distance` filter work in MapLibre Native iOS)? Install the build, launch, look at the map with the saved route at zoom 14–15.

### Observation O1 (E1, 08:42–08:43)
Runtime: `simctl launch` started the app (pid 73046), but the simulator showed the home screen 8 s later and the app was not running. Second launch with the console attached: the app terminates while the map finishes loading:
`*** Terminating app due to uncaught exception 'NSInvalidArgumentException', reason: 'Invalid filter value: filter value must be a non empty array'`, thrown from `NetworkMapView.Coordinator.updatePlaces(on:)` → `places(_:)` (setting the layer's predicate), called from `mapView(_:didFinishLoading:)`. Console log: scratchpad `ios-console.log`. Both launches crashed; no new .ips report was written (simulator).
Source evidence: `PlaceKind.filter` returns the bare JSON `false` for a close layer when there is no close line (no route yet, or before the route is handed to the map); `NSPredicate(mglJSONObject:)` in MapLibre iOS requires an array. The web (GL JS) and the Android build accepted `false` (Android not run yet).
Interpretation: every app start crashes as soon as the base map has loaded, at least while the map has no route line at that moment; the iOS charter is blocked until this is fixed, so whether the `distance` filter works on iOS stays unknown.

## Bug reports

### B2: iOS app crashes on start: "Invalid filter value: filter value must be a non empty array"
Steps: build the Debug app with knots-stand-out-from-places, install on the iPhone 18 Pro simulator (iOS 27.2), launch. Expected: the map with the places. Actual: the app terminates once the map has loaded, with the NSInvalidArgumentException above, every launch. Evidence: O1, `ios-console.log`.

## Findings summary
08:42–08:45. Work: installed and launched the Debug build twice. Finding: B2, the app crashes on every start once the map has loaded (MapLibre iOS rejects the close layers' bare `false` filter). Impact: the iOS app is unusable with this change; nothing else of the feature could be observed on iOS. Unresolved: whether the `distance` filter itself works in MapLibre Native iOS. Next: after a fix (e.g. a filter that is an array, such as `["==", 1, 0]`), relaunch and repeat E1, then dots at 14, colours following a route edit, tapping a dot.

### Fix between sessions
B2 fixed (see report.md, "After the run"); the app starts again.

### Experiment E2 (09:25)
Question: does the `distance` filter work in MapLibre Native iOS, light and dark? Throwaway UI test `PlacesExplorationTest` (scheme "KnoopByKnoop Screenshots") launches the app with `-appearance light|dark`, double-taps Siegburg on the saved 52 km route four times, saving a screenshot after each step to scratchpad `ios-explore/`.

### Observation O2 (09:30)
Runtime, zoom about 14 (step 4): places are small dots, coloured (pink food, purple shops, teal water) around the centre near the route, grey west of the railway (Zange, Wilhelmstraße), so the `distance` filter works on iOS. Same in dark mode: light tints near the route, grey further away. The route knots' corner symbols have their white edge on both maps. The dots are small (8 pt) but findable; light: `ios-explore/light-4.png`, dark: `small-dark-4.png`.

### Experiment E3 (09:31)
Question: outlined discs at zoom 15, and a tap about 8 pt beside a café. Same UI test, one more double-tap on the old town, then a tap right of the café at Ringstraße/Mahrstraße.

### Observation O3 (09:32)
Zoom 15, light (`ios-explore/z15-light.png`): outlined white discs with rings and icons in the kinds' colours (food, hotel, supermarket, water) around the old town, all close to the route; base-map icons (Rathaus, post, P) stay distinct. The tap beside the café opened the card "Kulturcafé Siegburg" (opening hours, website, phone, Add to route), and the café was drawn as a filled food disc, no flag (`small-tap.png`). As specified.
Potential problem: the railway station "Siegburg Bahnhof" close to the route has a ring and icon in the railway colour (#3D4A5C, slate grey). At this size it reads like the grey "away from the route" state; the close and the far railway look nearly alike. Product question, not a defect against the spec ("each kind in its colour"). Same applies on web and Android (same colour from core); not checked there.

## Findings summary (second part)
09:25–09:33 after the B2 fix: the three states work on iOS, light and dark: dots at zoom 14 coloured near the route and grey away from it, outlined discs at zoom 15, a tap 8 pt beside a café opens its card and fills the place. Potential problem: railway stations' slate colour reads like the grey state. Not covered on iOS: route edits, dark zoom 15, navigation, hiking. The throwaway UI test `PlacesExplorationTest` was removed afterwards; screenshots stay in the scratchpad `ios-explore/`.
