# Charter

Explore the web planner's redesigned layout (redesign-planner-layout, 834cbf6) with a fresh visitor's eyes, using the local build at http://127.0.0.1:8765/plan/ in desktop Chrome, to discover UX issues: things that are hard to find, confusing, inconsistent with the apps, or that break flow while planning, editing, and handing off a route.

Run start: 2026-12-01T21:37+0100. Timebox: 1 hour for the run (deadline 22:37).
Authority: explore only, no code changes. Local build matches main (only openspec files changed since).

# Session log

### Experiment E1 (21:40)
First visit: new Chrome tab, localStorage and sessionStorage of 127.0.0.1:8765 cleared (had route.cycling, history.cycling, network), reload. Window 2504×1363 CSS px, macOS dark appearance. Observe the empty state.

### Observation O1 (E1)
- Runtime: the map opens on the whole Benelux at a zoom where no knots show; a pill at the top says "Zoom in or search a place to see the knots."
- The sidebar shows only "Open a route file ⌘O", "Or drop a .knoop file on the map." and "Click a knot on the map to start your route. Click beside the network to add any other place." Most of the sidebar (~95 % of its height) is empty.
- Potential problem (UX): the first and most prominent control is Open a route file, an action for returning visitors; the instruction for first-time planning is plain grey text below it. The hint pill mentions "search a place", but the search button is a small round icon at the far right edge of the map, ~1240 px away from the pill on this wide window.
- Question: does the pill or the empty sidebar offer a direct way into search?

### Experiment E2 (21:44)
Is the hint pill a way into search? Click the pill. Then ⌘F, type "Siegburg", choose the first hit.

### Observation O2 (E2)
- Clicking the pill does nothing (no search, no zoom). Potential problem: it names an action but is not actionable.
- ⌘F opens the search field at the top right, over the "?" and zoom buttons. Hits: Siegburg (town), "Siegburg — Defect detector, Siegburg" (a railway defect detector, a noise hit for cyclists), Siegburg/Bonn station, a street in Sankt Augustin, Siegburger Straße in Düsseldorf.
- The field has a "×" (clear) inside and a "✕" (close) right next to it: two near-identical crosses 30 px apart with different effects.
- Choosing the town flies to Siegburg at street level (about z15). A plain white dot marks the hit, without a name.
- At this zoom the map is dominated by place symbols (dozens of magenta restaurant icons, shops, hotels). The network's knots (02, 28, 29, 25, 01) are small grey badges at the edges of the view, and the green courses are thin lines. Potential problem: "places always shown" (from this change) makes the knots, the thing to click to plan, the least visible marks on the map at the zoom the search lands on.

### Experiment E3 (21:47)
Start a route: click knot 02 (south of the Sieg), then knot 28 (west).

### Observation O3 (E3)
- After the first click, the sidebar shows "Now click the knot where the route should go.", the start row (02, Siegburg), Undo ⌘Z (top right, no distance beside it) and Clear route. No note opened on the map.
- After 28: a 2.8 km route along the Sieg; sidebar now Save/Share ⌘S ▾ + Open a route file ⌘O, "Or drop a .knoop file on the map.", 2.8 km / about 10 min, Undo, list START 02 Siegburg 0 km · leg 2.8 km · END 28 2.8 km, Back to start, Clear route.
- Potential problems (UX):
  - The END row for 28 has no town, while 02 has "Siegburg"; the rows look uneven (source not yet checked whether 28 has no place in the data).
  - "0 km" on the start row carries no information.
  - "Or drop a .knoop file on the map." stays between the hand-off buttons and the route once a route exists, splitting the plan from its actions.
  - The search's white dot stays on the map after planning started.
- Two badges "02" ~40 px apart, both red with the start flag. Source: `MapFeatures.routeKnotsLayer` draws one marker per `knot.positions` entry, so a knot with two posts shows twice by design (the grey knots layer also showed two 02s before the click). Not a bug, but a first-time visitor may read it as two different knots; the route starts from only one of them.

### Experiment E4 (21:53)
Add a third knot (25, north-west), open a leg's passed knots, then drag the end to the top with a real mouse drag (left_click_drag on the handle).

### Observation O4 (E4)
- Clicking 25 adds it as the end; 28 becomes a stop. The note "25 added as the end" with Start / Stop / End opens beside 25 and goes away after ~6 s (as specified in web-planner, so not a problem).
- The list: START 02 Siegburg 0 km · 2.8 km · STOP 28 (no town) 2.8 km · "▸ 1.9 km · passes 29" · END 25 Troisdorf 4.6 km. The passed 29 opens to "29 Troisdorf 3.3 km". 28 is the only knot without a town; probably missing in the data rather than in the UI.
- The stop badge (28) is visibly smaller than the start and end badges, and the drag handles "⋮⋮" are very faint grey on the dark sidebar.
- My first drag started at the old position of the end row: opening the leg had pushed the rows down by ~20 px, so the drag began on the leg row and selected the list's text instead (highlighted "Siegburg", "0 km", "STOP", …). Potential problem (minor): text in the route list is selectable by dragging, so a drag that misses the handle paints a selection over the list.
- Second drag from the handle: 25 moved to the top. Route 25 Troisdorf → 02 Siegburg → 28, 7.4 km; the first leg "4.6 km · passes 29 28". The opened leg closed again after the reorder. The route now passes 28 on the way out and ends there.

### Experiment E5 (21:57)
Hand-off: click Save/Share, Escape, ⌘S, ↓↓↓ ↵ (QR code), Escape.

### Observation O5 (E5)
- Clicked, the menu drops over the route list and hides it entirely, Undo included; the caret turns ▴. Items: Copy link, Route file (.knoop), "GPX for other apps" — "For other apps and bike computers", QR code. Potential problem (wording): the GPX title and its subline both say "for other apps".
- ⌘S: a dialog centred over the map, Copy link focused, header "7.4 km · 25 → 28", hint line "↑↓ choose · ↵ take · esc close". Only the map is dimmed; the sidebar stays bright and clickable beside a dialog that announces itself as modal (not yet tried clicking the sidebar).
- QR view: a clear QR on white, "Scan with your phone's camera to open the route in Knoop by Knoop.", only a close ✕. There is no way back to the four choices; Escape closes the whole dialog. Potential problem (minor): after a look at the QR, someone wanting the link instead must press ⌘S again.

### Experiment E6 (22:00)
Place card: click a restaurant symbol north-east of the centre; then Add to route.

### Observation O6 (E6)
- The card opens beside the place: "Kastanienhof", "Food and drink", "Closed", "Tu off", website, phone, Add to route, Close. Today is a Tuesday. Potential problem (wording): "Closed" followed by the raw-looking "Tu off" says the same thing twice in two styles and doesn't say when it opens next; "Food and drink" is vaguer than the restaurant icon.
- Add to route puts it where it fits: 25 Troisdorf → Kastanienhof → 02 Siegburg → 28, 12 km. The first leg (6.8 km) "passes 29 28 02": the route goes past 02 to the café and then back to 02. The note says "Added as a stop" with Start / Stop / End, without the place's name (the knot note said "25 added as the end").
- Observation for the maintainer, not a verdict: a leg that "passes" the very next waypoint (02) reads oddly in the list; it is the case they already called confusing for 28 in the apps.

### Experiment E7 (22:04)
Click "?" on the map and compare with the ⌘S dialog.

### Observation O7 (E7)
- "Keyboard shortcuts" opens a modal that dims the whole page, header and sidebar included, and sits centred on the page (x ≈ 745 of 1492), partly towards the sidebar. The ⌘S Save/Share dialog dims only the map and is centred on the map (x ≈ 860). Potential problem (consistency): two dialogs, two backdrops, two centres.
- The list has ⌘F, ⌘Z, ⇧⌘Z, ⌘S, ⌘O, Esc, ?. It doesn't mention the ↑/↓ keys on a waypoint's handle (reorder) or ↑↓/↵ in Save/Share; the handle's keys are discoverable only by tabbing onto a handle.
- The tap note "Added as a stop" was still showing when the dialog opened (the pointer had rested on it), then went away on its timer behind the dialog.

### Experiment E8 (22:07)
Narrow window. resize_window had no effect (window stayed 2504 px wide), so I loaded /plan/ in a 390×780 iframe on the same origin (fidelity gap: still a mouse device, so key hints show; not a real phone; route shared through localStorage).

### Observation O8 (E8)
- Layout stacks: header 194 px (logo, nav and languages on three rows), map 466 px, then the panel; the page is 1559 px tall in a 776 px viewport.
- Right under the map comes Save/Share + Open a route file + "Or drop a .knoop file on the map.", then the distance, Undo and the route list, all below the fold. Potential problem: on a phone-width screen the plan's summary and Undo sit a page-scroll away from the map where the knots get tapped, while the hand-off buttons, needed once at the end, take the first spot. "Drop a .knoop file on the map" also makes little sense on a phone.
- The map controls fit: Cycling/Hiking top left, search, "?", zoom top right. The attribution bar is wide and covers the bottom of the map.
- Under the panel: Help, Privacy policy, Terms of use, Legal notice, Source on GitHub, data licence. It is the same page, so scrolling down to the route also scrolls the map off.

### Experiment E9 (22:12)
Keyboard: Tab from the top of the panel to the handle of 25, press ↓, then ⌘Z. Watch focus, the list and the opened legs.

### Observation O9 (E9)
- Tab order: Save/Share, Open a route file, Undo, handle 25, ✕ 25, … The handle shows a clear green focus ring.
- ↓ on the handle of 25: the route becomes Kastanienhof → 25 → 02 → 28 (14 km); focus stays on the handle of 25 in its new place (as specified).
- Surprise: the second leg (25 → 02) showed OPEN ("▾ 4.6 km", rows 29 Troisdorf 8.2 km and 28 with no name 8.7 km), though I never opened that leg. Back in E4 I had opened the second leg of that route (28 → 25).
- Source: `PlannerPage.openLegs` is a `mutableSetOf<Int>()` keyed by the leg's index (PlannerPage.kt:334, 1031-1034). An opened leg stays "open" for whatever leg later sits at that index; it seemed to close in E4 only because the leg at index 1 then had no passed knots.
- ⌘Z restores the route; the focus stays on the handle of 25; Redo ⇧⌘Z appears beside Undo, and the open leg at index 1 shows closed again (it has no passed knots).
- Passed 28 shows no name in the opened rows either (as in O4): 28 seems to have no place in the data.

### Experiment E10 (22:15)
German: click DE in the header with the route planned, open Speichern/Teilen, then click empty map to close the menu.

### Observation O10 (E10)
- The route survives the switch to /de/plan/; the map view does not: it opened at a different centre and zoom than the English page had.
- "Speichern/Teilen ⌘S ▾" is wide enough that "Routendatei öffnen ⌘O" wraps onto its own line; the opened menu then covers that button. Labels in the list fit ("ZWISCHENSTOPP", "Zurück zum Start", "Route löschen").
- Clicking the map to dismiss the menu closed it and, with the same click, opened a spot card at that point (no title, only "Zur Route hinzufügen" and "Schließen", stacked one above the other). Potential problem: a dismissing click also acts on the map. Nothing was added, but the stray card is a surprise.

# Findings summary

Stopping reason: the timebox was nearly used up (run 21:37–22:20, about 43 min including setup). One session, one charter; no code changed.

Confirmed (runtime + source):
1. **Opened legs are tracked by index, not by leg** ([O9](#observation-o9-e9)): after a reorder, a leg the visitor never opened shows open, and one they opened closes. `PlannerPage.openLegs: MutableSet<Int>`.

Potential UX problems (judgments for the maintainer):
2. **Empty state leads with Open a route file** ([O1](#observation-o1-e1)): the first-time "click a knot" instruction is grey text below it. The "Zoom in or search a place" pill can't be clicked ([O2](#observation-o2-e2)).
3. **Places drown the knots at street zoom** ([O2](#observation-o2-e2)): search lands at about z15, where dozens of place symbols outshine the small grey knot badges.
4. **Hand-off clutter above the plan**: "Or drop a .knoop file on the map." stays once there's a route ([O3](#observation-o3-e3)). In German, Open wraps to a second line ([O10](#observation-o10-e10)). At phone width, Save/Share comes right under the map and the distance, Undo and the route list are a scroll away ([O8](#observation-o8-e8)).
5. **Two dialog styles** ([O7](#observation-o7-e7)): "?" dims the whole page and is centred on the page; ⌘S dims only the map and is centred on the map. The shortcut list leaves out the handle's ↑/↓.
6. **Dismissing clicks also act** ([O10](#observation-o10-e10)): clicking the map to close the Save/Share menu also opens a spot card.
7. **Small wording and consistency points**:
   - "0 km" on the start row ([O3](#observation-o3-e3)).
   - GPX's title and subline both say "for other apps" ([O5](#observation-o5-e5)).
   - The place card says "Closed" and then "Tu off" ([O6](#observation-o6-e6)).
   - The search shows two crosses side by side, and a "Defect detector" hit ([O2](#observation-o2-e2)).
   - The QR view has no way back to the other choices ([O5](#observation-o5-e5)).
   - The language switch loses the map view ([O10](#observation-o10-e10)).
   - The search's white dot stays on the map ([O3](#observation-o3-e3)).
8. **Readability**: handles are faint, and stop badges are smaller than start and end ([O4](#observation-o4-e4)). A knot with two posts shows two badges ([O3](#observation-o3-e3)). A leg can "pass" the very next waypoint ([O6](#observation-o6-e6)).

Unconfirmed / data: 28 has no town in the list (likely missing in the data, not checked).

Worked as intended:
- the mouse drag reorders, and the keyboard reorder keeps the focus;
- Undo and Redo;
- the tap note's 6 s timeout;
- the Save/Share menu, the ⌘S dialog with its keys, and the QR view;
- adding a place where it fits.

Limits: desktop Chrome only, macOS dark appearance. The narrow check was an iframe, not a touch device. No light mode, hiking, ferries, file open/drop, or screen reader.

Next experiments:
- light mode;
- a real phone (touch, no key hints);
- the hiking network;
- opening and dropping a .knoop file;
- clicking the sidebar while the ⌘S dialog is open;
- a long route (does the list scroll, and do the Save/Share menu and dialog fit?).

Temporary artifacts: the iframe from E8 was removed. The local route is now 25 → Kastanienhof → 02 → 28 in localStorage on 127.0.0.1:8765, and the tab is on /de/plan/.
