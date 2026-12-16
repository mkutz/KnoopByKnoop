# Charter

Explore the iOS app on the iPhone Duo simulator, folded (outer screen) and unfolded (inner screen), and switching between the two while planning and navigating, to discover what breaks, gets lost or looks wrong, and what a layout for the inner screen would need.

- Run start: 2026-12-16 08:13 UTC, deadline 09:13 UTC (default one hour).
- Authority: build and run the Debug app on the simulator; a throwaway XCUITest in the Screenshots target, removed afterwards; no production-code changes.
- Screenshots in `evidence/` are scaled down to at most 900 px.
- Interface: iPhone Duo simulator (Xcode 27.3, iOS 27.x runtime). Folding is simulated by turning screens on and off with `simctl io screenConfig power`; the Simulator app is not installed on this machine, so there's no fold control and no taps by hand. Fidelity gap: whether turning a screen on and off matches a real fold, including the hinge and the system's own transition, is unknown.

# Session log

## Setup (08:13–08:25)

- XCTest has no fold or posture API. The Duo profile has two displays: `primary` (1398 × 2034 px @3x, the outer screen) and a second one, and the capability `display.resizableScene`. `simctl io screenConfig power on|off` and `geometry` are the only controls.

## E1: launch folded (08:15)

The Debug app was installed and launched with location granted, at a position in Siegburg. Both integrated screens report power on.
- Outer screen (`primary`, 1398 × 2034 px): the planner as on other iPhones, with "Plan a ride", the sheet and the map controls. Evidence: `evidence/e1-both-on-outer.png`.
- Inner screen (`primary-1`, 2007 × 2853 px = 669 × 951 pt): black. Evidence: `evidence/e1-both-on-inner.png`.

## E2: "unfold" by turning the outer screen off (08:16)

`simctl io screenConfig --display=1 power off`, then `--display=3 power on`.
- The inner screen stayed black (`evidence/e2-unfolded-inner.png`), and the outer screen gave "Timeout waiting for screen surfaces".
- **The simulator's SpringBoard went into a crash loop**, one SIGABRT about every 5 s from 09:16:24 to 09:17:25 local time: `-[SBMainDisplayConfigurationTransformer transformDisplayConfiguration:]` throws on startup with the main display powered off. The Mac collected a crash report for each (`~/Library/Logs/DiagnosticReports/SpringBoard-2026-12-16-0916*.ips`), and the maintainer noticed them. I shut the simulator down at 08:17:40 UTC, and no crash reports came after that.
- Interpretation: turning screens off isn't a way to fold the Duo simulator. It breaks the simulated system, not the app. The fold control is presumably in the Simulator app, which this machine doesn't have.

## Paused (08:18 UTC)

Paused after about 5 minutes of experiments. Reason: there's no safe way here to switch between the two screens. Unexplored: everything on the inner screen, switching during planning and navigation, and the Live Activity. Next: fold with the Simulator app's control (needs the Simulator app), or on a real Duo.

## Resumed (10:19 local, 09:19 UTC): fold control found

Xcode 27.3 has no Simulator app. DeviceHub (`Xcode.app/Contents/Applications/DeviceHub.app`) replaces it, and its bottom toolbar has buttons for the postures: folded, half-open and fully open. The maintainer clicks them, since computer use is off. A fresh Duo simulator (iOS 27.3, 40C85349) is used; the crashed one stays shut down. The throwaway test `apps/ios/KnoopByKnoopScreenshots/DuoExplore.swift` opens the demo route and waits for a signal file before navigating.

### O3: the route link opens Safari

`simctl openurl` with a route link opened the web planner in Safari on the inner screen (`evidence/e4-display3.png`): universal links need the release signing, the same gap as in run 2026-11-27. The test opens the `.knoop` file instead.

### O4: planning, fully open, landscape (10:21)

The inner screen is 2853 × 2007 px, landscape. The app already lays itself out as a column: the map on the left, about 55%, and the panel as a full-height column on the right, with the length, the knot strip, the actions, the ferries and the waypoint list. Navigate is the round button at the bottom right of the map. Nothing is cut off. Evidence: `evidence/e5-planning-d3.png`. This is the existing landscape layout, not something made for the Duo. The status bar's clock and Wi-Fi sit at the right edge, over the panel's corner. The outer screen is off (black). The demo route's ferry 61 → 03 is "Closed until 12:00" at this time.

### O5: fold while planning (10:26)

After the maintainer clicked folded, the outer screen (portrait) shows the same route and state. The panel is a bottom sheet again at medium height, with the length, the knot strip, the actions and the closed ferry. The map shows the route with the column gone, but its west end is at the screen edge: 14 and 61 are cut off on the left, so the route isn't fully in view after the fold. The inner screen is black. No crash, no reload of the route. Evidence: `evidence/e6-folded-d1.png`.

### O6: half-open (10:27)

Half-open looks exactly like fully open: the inner screen in landscape, with the map column on the left and the panel column on the right (`evidence/e7-half-d3.png`). After unfolding, the map fits the whole route again (14 and 61 are visible), unlike after folding (O5). Assumption, not checked: the inner screen's native orientation is portrait (2007 × 2853), so in landscape the hinge would run across the middle, as with a laptop. In that case both columns straddle the fold: the waypoint list and the map's buttons sit across it. A layout for half-open would put the map above the fold and the panel below.

### O7: navigating, half-open (10:28)

Navigation started with "start nearby" (no closed-ferry question appeared). The inner screen in landscape shows the existing landscape navigation layout: the map column with zoom and Stop, and the panel column with the header (1.5 km to 21, ≈ 6 min), the progress strip (3.4 km 10:40, 9.5 km 11:05) and the list of knots ahead with arrival times. Nothing is cut off. Evidence: `evidence/e8-nav-half-d3.png`. Surprise: I can't see the rider's dot on the map. The map shows the Lekdijk with a flag mark and the route, so the rider may be just off the visible part. To recheck after folding.

### O8: fold while navigating (10:28)

After the maintainer clicked folded, navigation went on on the outer screen: the header (1.5 km to 21) and the strip in the bottom sheet, with zoom and Stop over the map. There was no crash and no restart, and the test's phase stays "navigating". The rider's dot is still not visible; the same map part as before, with the flag on the Lekdijk. Evidence: `evidence/e9-nav-folded-d1.png`. Whether the missing dot is specific to the Duo is unchecked (no comparison with the iPhone 18 Pro yet).

### O9: unfold while navigating (10:29)

Fully open again: navigation goes on in the landscape layout, the same as in O7 (`evidence/e10-nav-open-d3.png`). The missing dot (O7/O8): the rider's fixes are at the green flag with ▶ on the Lekdijk, the point where navigation joined the route ("start nearby"). So the dot is probably hidden under that mark, not missing. Not a Duo issue.

### O10: navigating, fully open, portrait (10:30)

The inner screen in portrait (2007 × 2853 px, 669 × 951 pt) uses the phone layout: the bottom sheet runs the whole width with the header (1.5 km to 21) and the strip, and the map is above it. With the wider screen, the strip now also shows the ferry and 4.8 km 10:45, which the narrow screens left out. The map's zoom and Stop are at the right edge, small for the screen. Nothing is cut off, but it's a phone layout stretched to iPad mini width: lots of space in the sheet and little map beside it. Evidence: `evidence/e11-nav-portrait-d3.png`. So the column layout depends on landscape, not on the width.

## Closing (10:32 local, 09:32 UTC)

Stopping reason: the charter's questions are answered for planning and navigating in every posture. About 35 minutes of experiments in total, not counting the pause for reinstalling Xcode.

### Findings

- F1 (good): planning and navigating survive folding, half-opening, unfolding and rotating, with no crash, no restart and no reloaded route or style (O5, O8, O9, O10).
- F2 (good): in landscape, the inner screen already gets the column layout, map left and panel right, for planning and navigating, with nothing cut off (O4, O6, O7).
- F3 (improvement): in portrait, the inner screen gets the phone layout stretched to 669 pt: a wide bottom sheet, a small map and small map buttons at the edge (O10). The column layout follows landscape, not the width.
- F4 (minor): after folding while planning, the map doesn't fit the route again; its west end is cut off at the left edge (O5). Unfolding fitted it (O6).
- F5 (assumption): half-open looks like fully open. If the hinge runs across the middle of the landscape screen, both columns straddle the fold (O6).
- F6 (process): a `simctl io screenConfig power off` on the main screen sends the Duo simulator's SpringBoard into a crash loop (E2). Use DeviceHub's posture buttons instead.

### Not explored

The Live Activity and the Dynamic Island on the Duo, dark mode, the keyboard (search) on the inner screen, Android foldables, and a real device.

### Temporary artifacts

`apps/ios/KnoopByKnoopScreenshots/DuoExplore.swift` was removed and the project regenerated. The crashed Duo simulator (A4E1876C) is shut down. The 13 SpringBoard crash reports in `~/Library/Logs/DiagnosticReports` are left for the maintainer.
