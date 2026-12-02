# Scenarios checked otherwise

The scenarios of `openspec/specs` that no unit test checks, per capability, each with how it is checked instead, see `spec-checks`.
A scenario gets a test as soon as one can check it; its line goes then.

## app-languages

- Per-app language — on the devices
- Large text in German — on the devices at large text sizes
- Location prompt in French — on the devices
- Choosing German on an English phone — on the devices
- Back to the phone's language — on the devices
- Notices in the chosen language — on the devices
- Same as the system setting on Android — on Android
- Outside the app — on the iPhone
- Names of the languages — on the devices
- Switching without a pause — on Android
- Navigation on Android 12 — on an Android 12 emulator with the app in another language than the phone, a replayed ride
- Phone's language changed while navigating on Android 12 — on an Android 12 emulator, changing the phone's language during a replayed ride

## knot-navigation

- Same layout in every language — on the emulator and in the simulator: the header in English and German side by side, the same apart from the decimal comma
- Recentering near a knot — on the emulator and in the simulator: dragged away before a knot, then Recenter zooms in on it and the route after it
- No automatic zoom after looking around — on the emulator and in the simulator: dragged before a knot, no zoom at it, the recenter button stays
- Smooth zoom changes / Zooming in at a knot — screen recordings of a mocked ride on the emulator: one even move per change
- Labels while zoomed in — the same recordings: labels steady while following
- Courses on a slow phone — on the emulator, where the courses take about 20 s: Navigate pressed before they have loaded, a recorded ride replayed
- Question dismissed — on the devices: Navigate away from the start, the question closed without choosing
- Recent position — on the devices: Navigate right after "Show my position" asks or starts at once
- Position too old or too rough — on the devices: Navigate indoors after a while without a position, decided within about two seconds outdoors
- Waiting for the position — on the devices indoors: a spinner on Navigate at once, further taps ignored, read as "Finding your position" by TalkBack and VoiceOver
- Position unknown — on the devices: Navigate without a position within 10 s, e.g. indoors
- The plan after the ride — on the devices: started nearby, then Stop, the planner shows the plan from its own start (`navigation-only-route-changes` manual checks)
- Plan restored after stopping — on the emulator: started nearby and rode around a closed ferry, then Stop, the planner shows the plan over the ferry and `route.json` never changed
- Plan restored after arriving — on the devices: started nearby and rode to the end, the planner shows the plan from its own start
- App ended while navigating — on the emulator: started nearby and rode around, the app was force-stopped and opened again, the planner shows the plan as made
- Navigating the plan again — on the emulator: after Stop, Navigate asks again where to start and about the ferry
- Header of steady height on a guided way — on the devices, finding and losing a way with a long street name ahead
- Location access denied — on the devices
- Screen off — on the devices
- Music playing — on the devices
- Far from the next knot in German — on Android at large text sizes
- Lock screen — on the devices
- Dynamic Island — on the iPhone
- Dynamic Island with room for one number — on the iPhone
- Stop from the lock screen — on the devices
- Dynamic Island shared with another app — on the iPhone, with a podcast playing while navigating
- Off route in the Dynamic Island — in the simulator with the Live Activity views, and on the iPhone
- Stop next in the Dynamic Island — in the simulator with a route ending at the next knot, on the home screen, and on the iPhone for the minimal island (minimal island on the iPhone without the corner symbol, ride 2026-11-29)
- Corner symbols in the expanded island — on the simulator's lock screen, and on the iPhone by long-pressing the island (expanded island on the iPhone with the corner flags, ride 2026-11-29)
- Distance counting down in the Dynamic Island — in the simulator while the distance counts down, and on the iPhone on the next ride or walk (simulator checked; iPhone still open, the island stayed minimal next to Spotify on the ride 2026-11-29)
- Chip off route — on the emulator and the Pixel, on a guided way
- Text on the Android lock screen — on the emulator at a doubtful junction, and on the Pixel on a ride
- Picture with a screen reader — the accessibility trees on the emulator and in the simulator, and heard once with TalkBack or VoiceOver on a ride
- On the iPhone's lock screen — on the iPhone, locked at a doubtful junction on a ride
- Dynamic Island at a doubtful junction — on the iPhone, locked at a doubtful junction on a ride
- Back to text — on the iPhone, locked at a doubtful junction on a ride
- Turn on the lock screen — on the emulator and in the simulator, and on the phones on a ride
- Knot with several signposts — with the real data, a probe of every pair of Siegburg 02's neighbours, and on a ride at 02
- Live Update — on Android 16
- Progress bar in the Live Activity — on the iPhone
- Live Activity in light and dark mode — on the iPhone
- Live Update turned off — on Android 16 with Live Updates off
- Older Android — on an Android before 16
- Looking at the map — on the devices
- Off route on the map — on the devices
- Tapping a knot while navigating — on the devices
- Switching the network while navigating — on the devices
- Stopping in the app — on the devices
- No location use after navigation — on the devices
- Closing the app while navigating — on the iPhone
- One hour with the screen off — on a real ride on the reference devices
- Riding with the map following — on the devices
- Looking around — on the devices
- Recentering — on the devices
- No automatic return — on the devices
- Off route while following — on the devices
- Steady base map while following — on the devices
- Steady base map off route — on the devices
- Seeing the position at a glance — on the devices
- Navigation ends — on the devices
- Riding along the route — on the devices
- Navigating with the app open — on the devices
- Turning the display off — on the devices
- Leaving the app — on the devices
- Planning — on the devices
- Coming back to the app — on the devices
- Over the lock screen — on Android
- Ferry passed in the list — on the devices
- Offline — on the devices in airplane mode
- Stops close together — on the devices
- Distances that would overlap — on the devices
- No ferry list while navigating — on the devices
- Ferry popover — on the devices
- Popover of a passed ferry — on the devices
- Both in view — on the devices
- Line along the guided way — on the devices
- Back to the dashed line — on the devices
- Starting with the smallest panel — on the devices
- Starting with a high panel — on the devices
- Dragging the panel — on the devices
- Dragging the panel up — on the devices
- Ending navigation — on the devices
- Navigating in landscape — on the devices in landscape
- Largest text size — on the devices at large text sizes
- Labels that would overlap at a large text size — on the devices at large text sizes
- Default text size — on the devices
- Number to follow at the largest text size — on the devices at large text sizes
- Next knot at the largest text size — on the devices at large text sizes
- Number to follow at the default text size — on the devices
- Off route in German — on the devices in German
- Tapping a coming knot — on the devices
- Back to the rider — on the devices
- Waking the phone on the ride — on Android
- Audio playing — on Android
- The place search — on Android
- Before touching the stop button — on Android: in portrait the outlined rounded square in the floating button's place, in landscape round in the header
- A touch on the stop button — on Android
- Letting go early — on Android
- Without animations — on Android with animations off
- Holding the stop button — on Android: the ring fills along the rounded square's edge from the top, clockwise
- Stop with a screen reader — on Android with a screen reader
- Unlocking — on Android
- The notification — on Android
- The lock screen behind the navigation — on Android
- Another app on top — on Android
- Not navigating — on Android
- Keeping the ferry — on the emulator: "Keep the ferry" navigates over the ferry with the plan unchanged, and the spoken ferry warning follows
- Question in all languages — on the emulator in German; the strings in Dutch and French are reviewed in the string files
- Map while asking — on the emulator and in the simulator: the map shows the ferry and the dashed way around above the question
- Map after the answer — on the emulator and in the simulator: after the answer the dashed line is gone and the map shows the chosen route
- Map after the ride — on the emulator: after riding around and Stop, the map shows the planned route over the ferry again
- Question dismissed for one of several ferries — on the devices: on a route over two closed ferries, ride around the first, cancel the question about the second; nothing starts and the plan is as it was

## map-planning

- Place on the route filled — on the devices and in the planner: a route with a café as a stop, the café filled with the stop's corner symbol at zoom 14 to 16, the cafés beside it dots or outlined
- Tapping a dot — on the devices and in the planner at zoom 14: a tap just beside a dot opens its card, and the place is filled while the card shows (planner checked 2026-12-02)
- Chosen place filled — on the devices and in the planner at zoom 15: the tapped place is filled without a flag, and outlined again after Close (planner checked 2026-12-02)
- Start on the dark map — on the devices and in the planner, dark: the corner symbols of the waypoint badges have a thin white edge
- Corner symbol on the light map — on the devices and in the planner, light: the same thin white edge
- Map buttons with VoiceOver — by `MapAccessibilityTest` (UI test, English and German), and with VoiceOver on the iPhone
- Map buttons with TalkBack — on the emulator: `uiautomator dump`, which lists what TalkBack reads, has "Search places", "My position", "Zoom in" and "Zoom out"
- Place in the waypoint list — on the emulator with the new data: "Start · Lohmar", "Stop · Siegburg" for 06 → 02 → 28
- Waypoint in the open — the same route: 28 shows "End" only
- Stop in every language — on the emulator and in the simulator: the same size in German, named "Beenden"
- Stop with a screen reader — TalkBack on the emulator, VoiceOver's label in the simulator's accessibility tree: "Stop", in German "Beenden"
- Riding without a connection — on the devices: airplane mode, the app restarted, the route's map shown along it, light and dark
- Cycling network of the Netherlands — on the devices
- Opening the map without a route — on the devices
- No network access — on the devices in airplane mode
- Attribution — on the devices
- Visible handle — on the devices
- Moving by the handle — on the devices
- Long press still moves — on the devices
- Visible remove button — on the devices
- Reordering with a screen reader — on the devices with a screen reader
- Zooming out — on the devices
- Knots not on the route — on the devices
- Off route on the map — on the devices
- Zoomed out — on the devices
- Tapping the route when zoomed out — on the devices
- Direction arrows — on the devices
- Compact waypoint list — on the devices
- Waypoint list while navigating — on the devices
- Planning in landscape — on the devices in landscape
- Rotating with a route — on the devices in landscape
- Map controls in landscape — on the devices in landscape
- Typing in the search in landscape — on Android in landscape
- Normal start — on the devices
- Planning before the courses are shown — on the devices
- Courses do not move the map — on the devices
- Normal start on the reference devices — on the reference devices
- First start without internet access on the reference devices — on the reference devices in airplane mode
- Editing waypoints of a long route — on the devices
- Short route — on the devices
- Offline — on the devices in airplane mode
- Expanding a ferry — on the devices
- Ferries while navigating — on the devices
- Offline status — on the devices in airplane mode
- Status bar on the light map — on the devices
- Status bar in dark mode — on the devices
- Tapping the top of the search field — on the devices
- Landscape with a display cutout — on the devices in landscape
- Compass below the status bar — on the devices
- Nothing planned — on the emulator and in the simulator: "Plan a ride", two empty slots, the hint, Search a place and Nearest knots
- Next slot without motion — on the devices with Remove animations (Android) and Reduce Motion (iOS): the next slot stands out without pulsing
- Search from the panel — on the devices: the place search opens
- Nearest knots from the panel — on the devices: the map shows the nearest knots
- Into the route — on the devices: after the end is tapped the slots give way to the route summary
- Slots with a screen reader — on the devices with TalkBack and VoiceOver: "Start, 48, De Rips", "End, not set yet"
- Empty panel at large text sizes — on the devices at the largest text size: nothing cut, buttons and labels wrap
- Groups on the map — on the emulator and in the simulator: search alone, position and nearest knots, zoom in and out
- Moving with the panel — on the emulator and in the simulator: the column follows the panel pulled up and down
- Above Navigate on Android — on the emulator: the column stands above the Navigate button, nothing covered
- Above Stop on Android — on the emulator while navigating: the column stands above the Stop button, nothing covered
- Panel pulled far up — on the emulator and in the simulator: the zoom group drops out first, then the position group
- Glass on iOS — in the simulator and on the iPhone, light and dark
- Note on the panel's edge — on the devices: after a tapped knot the note stands on the panel, the buttons above it
- Note on a small phone — on a small simulator and emulator: the note keeps its place, groups drop out
- Buttons with a screen reader — on the devices with TalkBack and VoiceOver: every button and group read by its name
- Landscape — on the emulator and in the simulator in landscape: the column at the map's bottom right, above the attribution
- Note and card in glass — on the devices: the tap note and the place card in the map's glass
- Navigate closes the note — on the emulator and the phones: tap a knot onto a route, choose Navigate while the note shows, the note goes at once
- Place card on Navigate — on the emulator and in the simulator: tap a café with a route planned, choose Navigate, the card goes and the route stays
- Spot being added on Navigate — on the emulator and in the simulator: "Add to route" on a far spot, Navigate at once, nothing is added and the spinner goes
- Search hit on Navigate — on the emulator and in the simulator: choose a search hit, choose Navigate, the marker goes
- Pending map move on Navigate — on the phones: "Nearest knots" or "Show my position" indoors, Navigate before the map moved, the map does not jump to it
- Courses are not an edit — on the emulator and in the simulator: start the app, tap 2 knots before the courses are drawn, wait for them, choose Undo, the start is left and the map keeps the courses; `RouteHistory` restores on the current graph (`RouteHistoryTest`)
- No undo while navigating — on the emulator and in the simulator: plan a route, choose Navigate, no Undo in the panel; it is back after Stop
- Network switch discards the edits — on the emulator and in the simulator: plan, switch to hiking and confirm, no Undo; switch back, still none
- Undo with a screen reader — TalkBack on the emulator, VoiceOver in the simulator: Undo in the action row and in the empty panel is read as "Undo", button
- Undo in the empty panel — on the emulator and in the simulator: plan 2 knots, Clear, "Plan a ride" shows Undo after its buttons, Undo brings the route back
- Undo a swiped-away waypoint — on the emulator and in the simulator: plan 3 waypoints, remove the middle one (swipe its row away on Android, minus control and Delete on iOS), Undo, it is back and stays; a second Undo takes back the edit before
- One look on Android — on the emulator: switch, gear, groups, note, card and loading notes look alike
- Readable on glass — on the devices, light and dark, over bright and dark map areas
- Back to start on a narrow phone — on the emulator at 360 dp (`wm size 1080x2400`, `wm density 480`) and on a 375 pt iPhone: a cycling route after an edit shows Back to start as an icon, the other actions and both symbols in one row; TalkBack and VoiceOver read "Back to start"
- Zoom buttons as one control — on the devices: one group, read as "Zoom in" and "Zoom out"
- Navigate in landscape — on the emulator and in the simulator: a round Navigate at the end of the side panel's header
- Navigate stands out — on the devices: on Android a rounded-square floating button
- Stop stands out — on the devices: on Android the red floating button in Navigate's place, no Stop in the header
- Stop in landscape on Android — on the emulator in landscape while navigating: the round red Stop at the end of the side panel's header
- Icon buttons with a screen reader — on the devices with a screen reader
- Name of an icon button on Android — on Android
- Readable actions — on the devices by measuring contrast
- Readable actions in dark mode — on the devices in dark mode by measuring contrast
- Dark mode — on the devices in dark appearance
- Light mode — on the devices
- Switching while the app is open — on the devices
- Returning to the app — on the devices
- Switching while navigating — on the devices
- Route on the dark map — on the devices in dark appearance
- Offline in dark mode — on the devices in airplane mode
- Lock screen in dark mode — on the devices
- Slow base map — on the devices
- Choosing light — on the devices
- Choosing dark — on the devices
- Back to the system — on the devices
- Choice kept — on the devices
- Off route in dark mode — on the devices in dark appearance
- Off route in light mode — on the devices
- Knots on the dark map — on the devices in dark appearance
- Choosing the appearance in the info sheet — on Android
- Centering on my position — on the devices
- First tap asks — on the devices
- Later starts — on the devices
- Access denied — on the devices
- No position found — on the devices
- No tracking while planning — on the devices
- Not while navigating — on the devices
- No export while navigating — on the devices
- Export while offline — on the devices in airplane mode
- Badge at the largest text size — on the devices at large text sizes
- Route summary at the largest text size — on the devices at large text sizes
- Route summary at the default text size — on the devices
- With waypoints set — on the devices
- From the rider's position — on the devices
- Clear of the controls — on the devices
- Without location access — on the devices
- Far from the network — on the devices
- Nearest knots with a screen reader — on the devices with a screen reader
- The icons — on the devices
- Note goes away — on the emulator: after 6 seconds, or with the next tap
- Note for a place — on the devices: "Add to route" on a café's card, the note names the café and previews its icon (`places-like-tapped-knots` manual checks)
- Note for a spot — in the simulator: "Add to route" for a spot beyond the end, "Added as the end" with the flag in the previews
- Note with a screen reader — on the devices with TalkBack and VoiceOver: announced, and stays until a choice is used
- In landscape — on the devices in landscape
- Larger text — on the devices at large text sizes
- Screen reader — on the devices with a screen reader
- Readable in both appearances — on the devices in light and dark appearance
- Selected network — on the devices
- Switching with a route — on the devices
- On a narrow phone — on the devices in all four languages
- Very large text — on the devices at large text sizes
- Next knot with two signposts — on the devices while navigating
- A stretch used twice — on the devices
- A stretch used once — on the devices
- Offer and dismiss — on the devices
- Nothing leaves the device — on the devices, watching the requests the app makes
- The line on the map — on the devices
- On the map — on the devices
- In the list — on the devices
- Places switched off — on the devices
- Screen reader in the list — on the devices with a screen reader
- Knot next to a café — on the devices
- Under the route — on the devices
- Places while navigating — on the devices while navigating
- Places on a hiking map — on the devices
- Without the base map — on the devices offline on first start
- Turning the places off — on the devices
- Choice kept for places — on the devices
- Switch by default — on the devices
- Route under a bridge — on the devices
- Dark map — on the devices in dark appearance
- Offline map — on the devices offline
- Under, then onto the same bridge — on the devices
- Edges on the dark map — on the devices in dark appearance
- Connection on a bridge — on the devices
- Knots and position stay on top — on the devices
- Tunnel — on the devices
- Place while navigating — on the devices while navigating
- Opening the website — on the devices: tap a place's website on its card
- Calling a hotel — on the devices: tap a place's phone number, the dialler opens without calling
- Details arriving after the tap — on the devices: tap a place whose square is not installed while planning online
- Contacts with a screen reader — on the devices with TalkBack and VoiceOver
- Closing while the card is shown — on the devices: keep a card open over a place's closing time
- Opening hours with a screen reader — on the devices with TalkBack and VoiceOver
- Closing the card — on the devices
- Opened route on the other network — on the devices: a hiking file opened while cycling is shown, then no Undo

## network-data

- Size budget — by a run of the network data workflow
- Failed rebuild keeps old data — by a run of the network data workflow
- Geometry size budget — by a run of the network data workflow
- Failed path build — by a run of the network data workflow
- Path data size budget — by a run of the network data workflow
- Place details size budget — by a run of the network data workflow

## network-sync

- Base map around the route / Starting before the download is done — on the devices: Navigate while the panel says the map is loading
- Requests name the app — on the emulator: an OkHttp interceptor logging each request's User-Agent in a debug run
- Requests at a time — on the emulator: the same log with the dispatcher's running calls, at most 4
- Map still loading — on the devices: the panel while a route's map downloads
- Map loaded — on the devices: the panel once it is in
- Map not available — on the devices: a route planned in airplane mode
- Map status in all languages — on the devices, in German, Dutch and French
- Status sentence on a tap — on the devices: tap the network symbol while it spins, "Saving paths and streets around the route…" shows above it
- Panel keeps its height — on the devices: plan a cycling route with the sheet at its smallest, the sheet does not grow as the symbols appear and turn to checkmarks
- No ways symbol on hiking — on the devices: a complete hiking route shows the map symbol only
- Status marks without motion — Android with animations removed, iPhone with Reduce Motion: the checkmark replaces the spinner without a fade
- A new route — on the devices: a new route in another area, then the info sheet's size, and the old area offline
- Restarting the app — on the emulator: the app restarted in airplane mode shows the route's map
- Opening the info sheet with a base map — on the devices
- No base map stored — on the devices
- Explaining the base map — on the devices, in all four languages
- Base map delete button with a screen reader — TalkBack and VoiceOver, or the accessibility tree
- Leaving the app during the download — on the devices
- Interrupted download — on the devices
- No network access on first start — on the devices
- Data published since the last start — on the devices
- Opening the info sheet — on the devices
- Info button — on the devices
- Info button with a screen reader — on the devices with a screen reader
- Readable info button — on the devices in light and dark appearance
- No info button while navigating — on the devices
- Appearance in the info sheet — on the devices
- Far off route — on the devices
- Starting before the download is done — on the devices
- Status with a screen reader — on the devices with a screen reader
- Opening the info sheet with path data — on the devices
- No path data installed — on the devices
- Explanation — on the devices in each language
- Delete button with a screen reader — on the devices with a screen reader
- Opening the info sheet with place details — on the devices
- No place details installed — on the devices
- Explaining place details — on the devices in English, German, Dutch and French
- Place details delete button with a screen reader — on the devices with TalkBack and VoiceOver

## path-routing

- Not enough memory — on Android

## place-search

- Typing fast — on the emulator: "Blue Lotus Nieuw-Lekkerland" typed in one `adb shell input text`, in English and German; the field holds the whole text
- Field above the sheet on iOS — on the iPhone
- Sheet pulled up on iOS — on the iPhone
- Typing on iOS — on the iPhone
- One surface on iOS — on the iPhone
- Searching with a hardware keyboard on iOS — on the iPhone with a hardware keyboard
- Back above the sheet on iOS — on the iPhone
- Searching in landscape on iOS — on the iPhone in landscape
- Typing in landscape on iOS — on the iPhone in landscape
- Done typing in landscape on iOS — on the iPhone in landscape
- Button on the map on Android — on Android
- Typing on Android — on Android
- Back on Android — on Android
- Typing in landscape on Android — on Android in landscape
- No search while navigating — on the devices
- Tapping a hit — on the devices
- Removing the marker — on the devices
- Showing a far place on iOS — on the iPhone
- Internet access is back — on the devices, airplane mode off and on
- Search service unavailable — on the devices with the search service blocked
- Typing a place's name — on the iPhone with the timing log
- The map while typing — on the iPhone with the timing log
- App language differs from the phone's — on the devices
- Opening at the largest text size on iOS — on the iPhone at large text sizes
- Closing at the largest text size on iOS — on the iPhone at large text sizes
- Opening at the largest text size on Android — on Android at large text sizes

## project-website

- No cookies — on the published site, in the browser's developer tools (Application › Cookies and Network): no page sets a cookie
- Push changes the help — by a push to main changing a help page: the Website workflow runs and the published page shows the change within minutes
- Failing check — by a test push to main that removes a page in one language: the Website workflow fails before Publish and the site stays as it was (then revert the push)

## web-planner

- Cycling network around Siegburg — in a browser on the published planner: search "Bahnhof Siegburg", and the cycling knots with their numbers (02, 28, 01 …) show joined by their courses
- Dark setting — with the system set to dark, the planner shows the dark base map and a dark panel; switching back to light while it is open switches it without moving the map or losing the route
- First visit — in Chrome's developer tools with the cache disabled and the network throttled to 50 Mbit/s: the knots show within five seconds of opening the planner
- Scan to the phone — plan a route on a computer, choose QR code in Save/Share and scan it with an iPhone and an Android phone that have the app: the app opens with the route
- Hint to zoom in — on the published planner without a kept route: the map says to zoom in or search a place, and the hint goes once the knots show
- Moving a stop with the keyboard — with Tab and the arrow keys only, on a route with three stops: the down arrow on a stop's handle moves it and keeps the focus on its handle; typing in the search field while the route's data loads keeps the text and the cursor; an opened ferry list or leg stays open
- Undo a cleared route — in Chrome on a local build: clear a route of three stops, Undo shows below the empty-route hint and brings the route back
- Kept route in view — in Chrome on a local build: keep a route whose course bends away from its knots (99 → 75 near Zutphen), reload, and the whole route line is in view once the courses are in; zoom or pan while the courses load, and the map stays where it was put
- New publication — by the next run of Update Network Data: the Website workflow runs after it, and https://knoopbyknoop.com/data/index.json names the new publication's folder within two hours
- Note stays while used — in Chrome: keep the keyboard focus on the note's end button for more than 6 s, then Tab away; the note stays while focused and goes 6 s later; the same with the pointer over it (checked on a local build 2026-11-30)
- No key hints on touch — in Chrome's device toolbar as a phone (touch): Save/Share, Open, Undo and Redo show no keys, the search button's tooltip names no key, and there is no "?" button; on the Mac the keys show
- Controls on the map — in Chrome on a local build: the network switch, the search and "?" buttons and the zoom show over the map; the panel has Save/Share and Open at the top, then the route, and no search field, switch or places checkbox; the place card opens at the clicked place (checked on a local build 2026-12-01 on the Mac); in light and dark against the mockups https://claude.ai/artifact/SkS9Y8eZFytSXoh2XCdosz: badges as on the map, leg lines under the badges, the Save/Share menu over the route and its dialog in the middle of the map, popups within a narrow window; dragging a stop by its handle lifts it, the others slide into its place, the legs fade, and the dropped route's changed totals light up, and with reduced motion set nothing slides or lights up (sliding checked on a local build 2026-12-01)

## release-delivery

- Successful release — by a release run
- Build numbers increase — by a release run
- Failing checks — by a release run
- No App Store Connect credentials — by a release run
- Credentials set — by a release run
- Release revokes its development certificate — by the next release run: the step "Revoke the run's development certificate" logs "Revoked development certificate <serial>", and the developer portal's certificate list has no new "Created via API" development certificate
- Failed release revokes its development certificate — by reading release-ios.yml (the step has `if: always()` and only needs the list noted before the archive), or by a release that fails after the archive
- Revoking fails — by reading release-ios.yml: errors become a `::warning::` with the serial, and the step has `continue-on-error: true`

## route-sharing

- Opened before the courses — on the emulator (link opened after `am force-stop`) and in the simulator (link opened after `simctl terminate`) with the maintainer's route of 29 November, flags at home at both ends: the whole route shows, without the message; on the iPhone or the iOS app on the Mac by opening such a file while the app is closed
- Share while offline — on the emulator and in the simulator in flight mode: the share sheet with the file
- Open a shared route — on the emulator a file opened through the documents provider, as from Files, and in the simulator with `simctl openurl`; between the phones through a messenger
- Opened on the other network — on the devices: a hiking file opened while cycling is shown
- Link for the other network while the app is closed — on the emulator (`am start` of the link with the package) and in the simulator (`simctl terminate`, then `simctl openurl`): with hiking shown last, a cycling link opens on cycling with its route, and the other way round
- Link without a route — on the emulator and in the simulator: `https://knoopbyknoop.com/route/` says the link holds no route the app can open
- Opened while navigating — on the devices
- Undo an opened route — on the emulator and in the simulator
- Link opened on Android — with a release build from Play once https://knoopbyknoop.com/.well-known/assetlinks.json is published: `adb shell pm get-app-links com.knoopbyknoop` shows knoopbyknoop.com verified, and a route link tapped in a messenger opens the route in the app
- Link opened on iOS — with a release build on the iPhone: a route link's QR code scanned with the camera opens the route in the app (Apple's CDN fetches apple-app-site-association, which can take a day after it is published)
- Link opened while navigating — on both phones: a route link opened while navigating says to stop navigating first, and navigation goes on

## store-listing

- Installed on an iPad — on an iPad simulator: the app opens in an iPhone-sized window with the iPhone layout
- Screenshots show the current apps — by looking at the screenshots before starting Release store listing
- Listing update — by a run of Release store listing: both consoles show the texts and screenshots, no build or release changed
- No App Store Connect credentials for the listing — by a run of Release store listing without the App Store Connect secrets
- Update ready for review — by the next run of Release store listing after a release: the App Store version shows "What's new in this version" in all four languages, and "Add for Review" asks for none of them

## store-screenshots

- Screenshots for review — by a run of Store screenshots: one artifact with 40 screenshots in the fastlane folders and the contact sheet
- Screenshot in the wrong language — on the contact sheet of a run: each row's texts are in its language
- Closed ferry — by running `.github/scripts/android-screenshots.sh` on an emulator with the clock on a Sunday at 12:00: it fails naming the Lekkerkerk ferry

## spec-checks

- Commit changing only a spec — by a pull request on GitHub changing only a spec
- Valid specs — by the Specs workflow on GitHub
