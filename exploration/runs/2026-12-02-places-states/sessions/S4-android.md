# Charter

Explore the places' three states, the dots at zoom 14, tap matching and the corner symbols in the Android app on the emulator (Medium_Phone_API_37.0, wiped at the maintainer's request), with the debug build of knots-stand-out-from-places including the B2 fix; especially whether MapLibre Android evaluates the `distance` filter. Continues S3 after the wipe; part of run 2026-12-02-places-states (a second timebox, started 09:40).

# Session log

### Setup (09:40)
Emulator wiped (`-wipe-data`), booted in about 45 s. Debug APK (built 09:07, after the B2 fix) installed; location granted by `adb shell pm grant`; the app downloads the cycling network on first start.

### Experiment E1
Question: does the Android map show the three states? Open the planner's share link for 25 → Kastanienhof → 02 → 28 in the app, zoom to Siegburg at 14 and 15, light (the emulator's default).

### Observation O1 (09:42–09:47)
- The share link from the web planner opened the route in the app; the courses took about two minutes to download after the wipe ("No route for 25 → the stop…" with straight lines until then), then the route was complete (12 km). Kastanienhof arrives from the link as a flag route point, not as a food place (the link carries the name only); not part of this change.
- Base map tiles at zoom 14–15 came only after about a minute (`Mbgl-HttpRequest` timeouts in logcat); until then no places showed, a network matter of the emulator, not the feature.
- Just under zoom 15: dots, coloured near the route (food pink, shops purple, water teal), so MapLibre Android evaluates the `distance` filter. At about 15.5: outlined discs in the kinds' colours. North of the centre, away from the route (Weierstraße): grey outlined discs. Railway station again a slate ring (see S2 O3).
- A tap about 6 dp right of the café "Asiahung" opened its card (name, Add to route) and drew the café filled, without a flag.
Screenshots: scratchpad `small-and-z15b.png`, `small-and-z16.png`, `small-and-tap.png`, `small-and-north.png`.

## Findings summary
09:40–09:48. The three states, the dots and tap matching by distance work on Android as on iOS and the web. Not covered: dark mode, route edits, navigation, hiking. The emulator was left running with the app and its downloaded network.

### Experiment E2 (10:01, task 3.2)
Dark mode (`cmd uimode night yes`) and a long route: link with route points Kastanienhof → Venlo.

### Observation O2 (10:02–10:07)
- The route: 131 km, about 8 h 10 min. The map turned dark a few seconds after the panel (the known appearance lag).
- Zoom 14 in Cologne along the Rhine: dots in the light tints near the route; west of the old town (Cäcilienviertel, Rothgerberbach) grey dots on the dark map.
- A swipe started near the right screen edge sent the app to the background (Android's back gesture); not an app problem, the app came back with its route.
- Six pans with the 131 km route: 11 UI frames, median 31 ms, 95th percentile 65 ms. The same pans after Undo to the 12 km route: median 32 ms, 95th 65 ms. No measurable cost of the long route's distance filter on the emulator; the emulator is slow in both cases, and gfxinfo counts the app's UI frames, not MapLibre's own surface, so this rules out only a gross slowdown.
