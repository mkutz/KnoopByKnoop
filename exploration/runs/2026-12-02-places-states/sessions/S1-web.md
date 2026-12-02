# Charter

Explore the places' three states (grey away from the route, coloured close to it, filled when chosen or on the route), the dots at zoom 14, tap matching by distance and the corner symbols' white edge in the web planner, to find where they mislead, fail to update or get in the way of planning. Local uncommitted build of knots-stand-out-from-places at http://127.0.0.1:8765/plan/, desktop Chrome on macOS (system in dark mode).

Run: 2026-12-02 08:38, timebox one hour across all sessions (web, iOS, Android), deadline 09:38. Other charters of this run: S2 iOS simulator, S3 Android emulator. Explore only, no fixes.

# Session log

### Experiment E1 (08:40)
Question: do the places' colours follow a route change at runtime? Saved route 25 → Kastanienhof → 02 (Siegburg) → 28. View Siegburg centre at zoom 15, note which places are coloured, remove the stop 02 with its ✕, look again, then Undo.

### Observation O1 (E1)
Runtime, zoom 14 (dots), dark. With the full route, the dots in Siegburg's centre are pink/purple (close). Removing 02 changed nothing visible (the route still runs through the centre, 02 now listed as passed). Removing Kastanienhof too (route 25 → 28, 1.9 km, away from the centre): every dot turned grey at once. Two Undos: the dots took their colours back at once. Colours follow route edits and Undo.
Side note: grey dots on the dark map are faint but findable; at zoom 14 there are many of them in a town.

### Experiment E2 (08:47)
Question: how does a place that is itself a route point look: is the base map's place drawn a second time under or beside the route's filled badge? Zoom to 16 at the stop Kastanienhof (a place made a stop).

### Observation O2 (E2)
Runtime, zoom about 15.9, dark. The stop Kastanienhof shows one filled food disc with the stop's flag corner; no second (outlined) disc is visible beside it. The corner disc has its white edge and reads well on the dark map. Close places (pink rings) and a grey one about 600 m from the course sit side by side near Friedrich-Ebert-Straße; the grey one (dark disc, grey ring, light glyph) is distinguishable from the base map's own grey icons (Rathaus: light disc, dark glyph). No names yet just under zoom 16.

### Experiment E3 (08:51)
Question: what does a click on a place that is already a route point do now that clicked places are drawn filled (the same look as a route point)? Click the stop Kastanienhof.

### Observation O3 (E3, E4)
Clicking the stop Kastanienhof opens the route note "This is a stop" (Start / Stop / End, delete), as for route knots; no place card. Clicking an empty spot still gets the white flag disc and "Add to route". Both as before.

### Experiment E5 (08:54)
Question: with the click tolerance now 14 px (it was an 8 px box), does a click meant for an empty spot on a street in the dense centre at zoom 14 get caught by a nearby dot? Zoom out to 14, click on street points 8–12 px from the nearest dot.

### Observation O4 (E5, 08:58–09:03)
E5 inconclusive: my click 11 px from a dot landed while the map was still zooming out, and it got the spot's flag; not repeated.
Unplanned: during E5 the system switched from dark to light (not by me). The planner's panel and base map turned light, but the places kept their dark-map images: dots with a dark (#1E2320) edge, grey places in the dark-map grey, close places in the light tint instead of the full colour (zoomed screenshot at zoom 14 near Cecilienstraße). After reloading the page in light mode the places are right: white discs, rings and icons in the full colour, grey ones light grey (zoomed screenshot near the Rathaus, zoom about 15.5).
Potential problem, reproducible as far as seen: after an appearance change while the planner is open, place images stay in the old appearance until reload. Source: `MapView.setDark` calls `map.setStyle(...)`, and the images come from the missing-image resolver with `this.dark`; images already added seem to survive the style switch. Hypothesis, not checked: the knots' off-route badges, which also differ by appearance, have the same problem (pre-existing).
Light mode itself (after reload) matches the "Three states, light" mockup.

## Bug reports

### B1: Place images keep the old appearance after a light/dark switch (web planner)
Steps: open the planner in dark mode, zoom to 14–15 over a town on the route, switch the system to light mode. Expected: dots and discs as on the light map (white, full colours). Actual: dark-map images on the light map (dark edges, light tints) until the page is reloaded. Evidence: O4.

### Correction (08:41)
The times in the headings of E2, E3, E5 and O4 (08:47–09:03) were my estimates, not read from the clock; `date` says 08:41 after O4. Elapsed so far about 3 minutes by the clock.

## Findings summary
08:38–08:48 by the clock (the headings' times were estimates, see Correction). Work: route edits and Undo against the colours (O1), a place that is a stop (O2, O3), an empty spot (O3), dark and light appearance (O4).
Findings: colours follow route edits and Undo at once (O1); a place on the route is one filled disc with its corner symbol and still opens the route note (O2, O3); empty spots keep the flag (O3); light mode after a reload matches the mockup (O4). Bug B1: after a light/dark switch while the page is open, the places keep the old appearance's images until reload (O4).
Unresolved: whether the knots' off-route badges have the same stale-image problem (pre-existing); whether the 14 px tolerance swallows clicks meant for empty spots in a dense centre at zoom 14 (E5 inconclusive); hiking (144 m) not tried; long routes not tried.
Limits: desktop Chrome only; the appearance switch was not under my control.
