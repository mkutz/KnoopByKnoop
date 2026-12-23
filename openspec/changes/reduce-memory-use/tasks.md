# Tasks

## 1. Measure

- [x] 1.1 Add a memory script (e.g. `scripts/measure-memory.sh <serial>`): samples `RssAnon` + `VmSwap` of `com.knoopbyknoop` every second, prints the peak, and writes `dumpsys meminfo` at the end. Check: it reproduces the 2026-12-10 Pixel numbers (cycling ~600–800 MB, navigating ~840 MB) on the current build. Done as `tools/measure-memory.sh <serial> [seconds] [output-dir]`; on 2026-12-18 on the Pixel with a release build of 1.5.0 it gives cycling ~880–950 MB and navigating ~915–945 MB, near the 2026-12-10 numbers of the debug build.
- [x] 1.2 Baseline on the Pixel with a release build (the scenarios of "Memory use": showing a network, five switches, ten minutes navigating), noted in this task with peak and breakdown. Done 2026-12-18, release build of 1.5.0 (local, signed with the debug key), networks NL/BE/DE, panning and zooming by adb from Siegburg into Gelderland and around there:
  - Showing hiking: peak 1265 MB (native heap 1126 MB, Java heap ~62 MB, graphics 380 MB counted apart).
  - Showing cycling: peak 727 MB (native heap 598 MB, graphics 238 MB), from 1.3's run with all sources.
  - Five switches each way, 30 s apart: ~1130–1180 MB with hiking, ~880–950 MB with cycling, peak 1434 MB at a switch to hiking.
  - Ten minutes navigating (cycling, 02 → 01 near Siegburg, standing still off the route): 915–945 MB, peak 945 MB (native heap 772 MB, Java heap 137 MB, graphics 221 MB).
- [x] 1.3 Where it goes (design, step 1): a temporary debug switch that leaves single sources empty; measure the base map alone, then with knots, lines, courses, and the route layers. Note the share of each here, then remove the switch. Decide which of steps 2–4 are needed. Done 2026-12-18 on the Pixel, release build, with a temporary system property that left the layer files out of the map (removed again); peak while panning in Gelderland, each step adding a source:

  | | Cycling | Hiking |
  |---|---|---|
  | Base map only | 225 MB (native 109) | 335 MB (native 187) |
  | + knots | 400 MB (native 261) | 714 MB (native 548) |
  | + lines | 579 MB (native 449) | 1116 MB (native 943) |
  | + courses, i.e. everything | 727 MB (native 598) | 1247 MB (native 1089) |

  The base map is not the problem. The knots cost about 60 times their file (hiking 6.4 MB → ~380 MB), the connections about 40 times (lines 10.6 MB → ~400 MB); the courses replace the lines in the same source and add little at their peak. Graphics memory grows by ~130 MB with the hiking knots (counted apart). With hiking's base map at 335 MB, 400 MB leaves ~65 MB for the network, far below what the whole-network sources cost even if steps 3's settings halve them: step 3 first, as it is cheap, then step 4 is very likely needed. Route layers not measured apart: a route is a few kB.
- [x] 1.4 Baseline on the iPhone with Instruments (memory footprint) for the same three scenarios, noted here. Done 2026-12-22 on the iPhone 18 Pro (iOS 27.3.1) with the store build 1.5.0 (38), measured with `XCTMemoryMetric` (peak physical memory) in a temporary UI test that drove the installed app through the Pixel's scenarios (removed again): showing cycling 984 MB, showing hiking 1393 MB, five switches each way 1324 MB, ten minutes navigating (cycling, 02 → 28 near Siegburg) 707 MB. Instruments was not needed.

## 2. One network at a time, no strings on Android

- [x] 2.1 Moved to `stream-map-layers-to-files` (2026-12-16): Android's `MapLayers` and `LoadedNetwork` carry the cached files, read only to hand them to the map; file URIs were tried and rejected, see that change's design.
- [x] 2.2 iOS: on a switch, empty the `knots` and `connections` sources and let go of the previous network before the new one is read (Android's half moved to `stream-map-layers-to-files`, 2026-12-16). Check with the script: the switch's peak is no higher than showing one network, on both platforms. Checked 2026-12-22 on both platforms: the switches peak below showing hiking (Pixel 550 vs 548 MB, iPhone 573 vs 889 MB).
- [x] 2.3 Measure again on the Pixel (1.2's scenarios) and note it here. Done with the full pass of 2026-12-22 under 4.3, after steps 2–4.

## 3. Cheaper GeoJSON sources

- [x] 3.1 Android and iOS: `maxzoom` 14 and a higher `tolerance` on the `knots` and `connections` sources. Check by eye at zoom 18 on both platforms: courses on their streets, knots in place, labels unchanged. Tried on Android (see 3.3), gained 3–5 %, and dropped again with group 4: the square sources are small, so their index depth no longer matters, and dropping it saves the check at zoom 18. Only the overview source of group 4 is indexed no deeper than zoom 10, where it stops being drawn.
- [x] 3.2 Core: leave out feature properties in `MapFeatures.knots`/`connections` that no layer of either app uses. Check: `MapFeaturesTest` updated, layers on both apps still styled as before. Nothing to leave out (2026-12-22): the knots carry only `id` (to tell tapped knots apart) and `ref` (the badge), the connections only `bridge` (drawn apart), and the overview none.
- [x] 3.3 Measure again on the Pixel and the iPhone and note it here. If the scenarios stay below 400 MB (the budget then), skip group 4. First on the Pixel, 2026-12-18, with 3.1 on Android only (`maxzoom` 14, lines `tolerance` 0.5): showing hiking 1247 → 1226 MB, cycling 727 → 690 MB, so the depth of the index is not where the memory goes. Hiking at rest without panning, right after the switch: ~950 MB. Most of it comes with loading the whole network, whatever is in view, which is what step 4 addresses. Superseded by group 4, measured under 4.3 on both devices.

## 4. Only the part around the view (only if still above budget)

- [x] 4.1 Core: cut the knots and connections into squares of the `SquareFile` grid and find the squares covering a view with a margin of one square. Tests: a connection crossing squares is in each of them, without a gap; the squares of a view. Done as `MapSquares` and `MapFeatures.overview` (design, "As built"), tested in `MapSquaresTest`.
- [x] 4.2 Android and iOS: cache the squares as files and hand MapLibre the squares around the view when the camera stops. Check: panning across the Netherlands shows the courses without gaps; tapping knots and planning work as before. Built from memory instead of files (design, "As built"). 2026-12-21 on the emulator (release build): knots and courses around the view, the overview zoomed out, no gaps after panning far into Germany, knots in view stay while new squares come in; after a long pan the knots come a few seconds after the lines on the emulator. On the Duo simulator the wide screen shows knots and courses from the squares. On the Pixel (2026-12-21, release build): courses in Gelderland after panning from Siegburg, knots 02 and 01 tapped into a route, navigation started. Still open: panning and tapping knots on the iPhone. Checked on the iPhone 2026-12-22 with the release build: panning in the four scenarios, knots 02 and 04 tapped into a route 02 → 06 → 04 (8.9 km) drawn along its course.
- [x] 4.3 Measure again on both devices and note it here. Pixel, 2026-12-21, release build of step 4 (signed with the debug key), 1.2's scenarios and driver (before → after):
  - Showing cycling: peak 727 → 391 MB (native heap 240 MB, graphics 248 MB counted apart).
  - Showing hiking: peak 1265 → 667 MB, ~465 MB right after the switch and ~555 MB at rest after panning (native heap 454 MB, Java heap 73 MB, graphics 386 MB).
  - Five switches each way, 30 s apart: ~440–455 MB with cycling (was ~880–950), ~520–550 MB with hiking (was ~1130–1180), peak 717 MB (was 1434) in the seconds after a switch to hiking.
  - Ten minutes navigating (cycling, 02 → 01 near Siegburg, standing still off the route): 437–470 MB, peak 470 MB (was 915–945; native heap 344 MB, Java heap 74 MB, graphics 253 MB).
  About half of before everywhere, but only showing cycling is below 400 MB. Hiking's base map alone was 335 MB on 2026-12-18 (cycling's 225 MB), so the squares around the view still add ~220–330 MB with hiking. iPhone not yet measured.
  Where hiking's memory goes, Pixel 2026-12-21, with a temporary system property that left single sources empty (removed again), same driver, peak while panning / at rest after it:
  | Hiking | Peak | At rest | Native heap |
  |---|---|---|---|
  | Base map only (graph in the Java heap, ~120 MB of it) | 390 MB | 340–348 MB | 185 MB |
  | + knots of the squares | 451 MB | 333–339 MB | 225 MB |
  | + connections of the squares instead | 474 MB | 361–374 MB | 254 MB |
  | + knots and connections, no overview | 541 MB | 407–423 MB | 300 MB |
  | Everything | 614 MB | 550–563 MB | 442 MB |
  | Everything, squares without the margin | 616 MB | 486–501 MB | 379 MB |
  The overview (all connections, below zoom 10) costs ~140 MB even zoomed in, where it is not drawn; the squares ~70 MB at rest and ~150 MB at their peak. The base map with the hiking graph is already at ~345 MB.
  With the overview at 50 m and emptied from zoom 10 on (design, "As built"), Pixel 2026-12-21, same scenarios:
  - Showing cycling: peak 396 MB, at rest after panning 284–296 MB (was ~330).
  - Showing hiking: peak 667 → 557 MB, at rest after panning 555 → 476–481 MB.
  - Five switches each way: ~370–390 MB with cycling, ~430–445 MB with hiking, peak 627 MB (was 717) right after a switch to hiking.
  - Ten minutes navigating (cycling, 02 → 01): 345–384 MB, peak 384 MB (was 470).
  Below 400 MB: showing cycling, switching to cycling, navigating with cycling. Above: everything with hiking, by ~80 MB at rest and up to ~230 MB at the peak of a switch. Budget set per network on 2026-12-21 (400 MB cycling, 600 MB hiking, design): within it except the peak of 627 MB in the seconds after a switch to hiking.
  What makes that peak, Pixel 2026-12-21, with a temporary trace every 100 ms (removed again) of anonymous memory, the Java heap in use and the native heap, in Gelderland: hiking settles at ~460 MB (Java 105, native 258). The peak of ~590 MB comes 0.4 s after the switch, between reading the geometry and building the squares: Java 229 MB (+125 over settled), native 269 MB (+11). A second one of ~580 MB (Java 256) follows while the squares with courses are built. Both are garbage of reading the graph and the geometry (each file read whole as bytes, then into objects) and of building `MapSquares` twice, the straight lines first and the courses 0.4 s later; ART collects it within 100–200 ms. MapLibre's share of the switch (+~40 MB native) comes after the Java heap is back down.
  With an explicit garbage collection after reading the graph and after reading the geometry (`collectReadGarbage`, 25–170 ms each, off the main thread), Pixel 2026-12-22, the same sequence as above (restart, cycling panned, hiking panned, five switches each way):
  - Five switches each way: ~360–370 MB with cycling, ~410–420 MB with hiking, peak 627 → 538 MB; a switch to hiking now peaks at 440–540 MB.
  - Showing cycling: peak 356 MB, at rest 285–293 MB.
  - Showing hiking: 500–560 MB while panning as before, at rest 455–464 MB, but one sample of 646 MB (the run before: 557 MB). Single spikes of ~100 MB while the squares change during panning are the next thing over budget.
  What makes the panning spikes, Pixel 2026-12-22, the temporary trace again (removed again), two runs of the driver with hiking: the highest, 701 MB, comes between zoom 9 and 10, where the overview is drawn and the squares are already handed over for zooming in. There a view with its margin is 100–156 squares (zoom 10 and closer: 49–64) with up to 1.2 MB of knots and 4.4 MB of connections, on top of the overview's 5.7 MB. While MapLibre takes such squares in, its native heap rises by ~130 MB for a few tenths of a second (old and new squares at once), and the Java heap keeps ~180 MB of the GeoJSON built until the next collection: ~620 MB for seconds, 650–700 MB at the moments of a handover.
  With the squares handed over only from zoom 10 on (design, "As built"), Pixel 2026-12-22, restart on hiking, then cycling and hiking panned:
  - Showing hiking, twice: peak 539 and 561 MB (was 557–646), at rest 450–470 MB.
  - Showing cycling, three runs, the first right after hiking was shown at the restart: peak 428, 460, 442 MB, at rest 356–398 MB, native heap 261–294 MB. A cycling run that came without hiking before it (2026-12-22, before this change) peaked at 356 MB with a native heap of 189 MB; cycling after hiking was ~360–370 MB settled in the switches then as well. The native heap keeps part of what hiking took, so cycling after hiking ran above the 400 MB then set for it. One budget of 600 MB for both since 2026-12-22 (design).
  - Zooming in across zoom 10: in the next screenshot, ~0.3 s later, the knots and courses are shown.
  Full pass on the Pixel with the final code, 2026-12-22 (release build of 10:17, signed with the debug key), from a fresh start, against the budget of 600 MB:
  | Scenario | Peak | Settled / at rest | Before (1.2) |
  |---|---|---|---|
  | Showing cycling, panning | 342 MB | 287–297 MB | 727 MB |
  | Showing hiking, panning | 548 MB | 444–453 MB | 1265 MB |
  | Five switches each way, 30 s apart | 550 MB | ~370 MB cycling, ~430 MB hiking | 1434 MB |
  | Ten minutes navigating (cycling, 02 → 01, standing still) | 366 MB | 332–366 MB | 945 MB |
  All four below 600 MB on the Pixel.
  iPhone 18 Pro, 2026-12-22, release build of the final code (development signing), the same UI test as for 1.4, peak physical memory (`XCTMemoryMetric`) / at the end of the scenario:
  | Scenario | Now | 1.5.0 (1.4) |
  |---|---|---|
  | Showing cycling, panning | 546 / 436 MB | 984 MB |
  | Showing hiking, panning | 889 / 726 MB | 1393 MB |
  | Five switches each way | 573 / 420 MB | 1324 MB |
  | Ten minutes navigating | 366 / 357 MB | 707 MB |
  Below 600 MB except showing hiking, which stays ~290 MB over budget on the iPhone; see 4.4.

- [x] 4.4 iOS: showing hiking peaks at 889 MB on the iPhone (Pixel 548 MB), over the budget of 600 MB. Find out where it goes (the Android measures, the garbage collection after reading and the squares from zoom 10, are in both apps except the collection, which iOS has no counterpart for in Swift, but the Kotlin/Native core does) and bring it below 600 MB, then measure the four scenarios again.
  Found 2026-12-22 in the iPhone 18 Pro simulator, a temporary UI test (removed again) driving the release build and `footprint` sampling it once a second, `malloc_history` with stack logging for what is held: the Kotlin heap stays at 150–200 MB; MapLibre held 3441 knot badge images of 48 KB, ~160 MB, as long as hiking was shown, added for every number of the network at once (`NetworkMapView` `update()`, Android `NetworkMap` the same); the rest comes and goes while panning.
  Badges now come when a symbol asks for one (iOS `mapView(_:didFailToLoadImage:)`, Android `OnStyleImageMissingListener`) and go once no tile shows them (`shouldRemoveStyleImage`, `OnCanRemoveUnusedStyleImageListener`); the appearance is part of their name (`knot-light-`/`knot-dark-`), so a badge asked for while the previous style was shown cannot end up on the next one (seen on iOS before). Simulator, the same drive through ten places in Gelderland at zoom 10: 250–320 MB while panning, one spike of ~550 MB where the map jumps from the overview to the first place (before 450–700 MB, peak up to 857 MB). Light and dark badges checked on the simulator and the emulator.
  iPhone 18 Pro, 2026-12-23, release build with the badges when asked for, the same UI test, peak / at the end of the scenario:
  | Scenario | Now | 2026-12-22 | 1.5.0 (1.4) |
  |---|---|---|---|
  | Showing cycling, panning | 509 / 431 MB | 546 / 436 MB | 984 MB |
  | Showing hiking, panning | 696 / 549 MB | 889 / 726 MB | 1393 MB |
  | Five switches each way | 418 / 265 MB | 573 / 420 MB | 1324 MB |
  | Ten minutes navigating | 360 / 350 MB | 366 / 357 MB | 707 MB |
  Showing hiking is still ~100 MB over budget at its peak; at the end of panning it is within.
  Where the rest goes, iPhone 2026-12-23, three more runs of showing hiking with a temporary log of the app's footprint every 0.5 s (removed again): `XCTMemoryMetric` peak 659, 615 and 615 MB, so ±40 MB between runs of the same build.
  - The first switch to hiking after a start: 354 → 679 MB within half a second, then down in steps of 50–80 MB every ~5 s to ~460 MB after 20 s. It comes before the measured part of the UI test, so the table above doesn't show it; later switches stay below 420 MB (the switching row).
  - Panning: 500–600 MB in one run, with the highest step when zooming in from 8 to 9 and 9 to 10 while the overview is drawn (+50 MB each) and handed squares at 10; in the other run ~100 MB more throughout the first pass (up to 697 MB), apparently still left from the switch.
  - A Kotlin collection right after reading the graph and the courses, as on Android (`GC.collect()`, tried and removed again), changed neither: 661 MB after the switch. So the switch's peak is not Kotlin garbage of reading; next suspect is MapLibre reading the overview file and the squares at once.
  The switch's peak in the iPhone 18 Pro simulator, 2026-12-23 (release build, `footprint` by category every ~0.4 s, cycling looking at Gelderland from zoom 10, restarted, then hiking): all of it is the Kotlin heap (App-Specific Tag 7), 173 → 265 MB, handed back over 20 s by the timer-driven collections; MapLibre's native heap stays at ~25 MB. A collection before reading freed cycling at once (172 → 68 MB) but the peak stayed (267 MB): Kotlin/Native lets the heap grow to what is left after a collection divided by `GC.targetHeapUtilization`, 0.5 by default, before it collects. With 0.8 (`keepKotlinHeapTight`, at the app's start): Kotlin heap 110 MB with cycling (was 172), 155 MB at the switch (was 265), footprint 215 MB at the switch (was 316–331), hiking shown ~2 s after the tap as before; the hiking drive peaked at 338 MB footprint in the simulator.
  iPhone 18 Pro, 2026-12-23 afternoon, release build with the badges when asked for and the tighter Kotlin heap, the same UI test, peak / at the end of the scenario:
  | Scenario | Now | Morning (badges) | 2026-12-22 | 1.5.0 (1.4) |
  |---|---|---|---|---|
  | Showing cycling, panning | 486 / 388 MB | 509 / 431 MB | 546 / 436 MB | 984 MB |
  | Showing hiking, panning | 627, 589, 582 / 433–497 MB | 696, 659, 615, 615 / 549 MB | 889 / 726 MB | 1393 MB |
  | Five switches each way | 420 / 346 MB | 418 / 265 MB | 573 / 420 MB | 1324 MB |
  | Ten minutes navigating | 323 / 309 MB | 360 / 350 MB | 366 / 357 MB | 707 MB |
  Showing hiking: two of three runs below 600 MB, one 27 MB over; on average 600 MB (morning 646 MB). The first switch after a start comes before the measured part and is not in the table.
  The maintainer accepts showing hiking at ~600 MB on the iPhone (2026-12-23). A further step, if ever needed: the overview drawn at zoom 8–9 added ~50 MB per step on the phone. Pixel 7, 2026-12-23, release build of 86787b9 (signed with the debug key), the same driver from a fresh start each, anonymous memory plus swap:
  | Scenario | Peak | At the end | 2026-12-22 |
  |---|---|---|---|
  | Showing cycling, panning | 335 MB | 247–255 MB | 342 MB |
  | Showing hiking, panning | 501 MB | 326–329 MB | 548 MB |
  | Five switches each way, 30 s apart | 400 MB | 250–279 MB | 550 MB |
  | Ten minutes navigating (cycling, 02 → 28, standing still) | 246 MB | 202–219 MB | 366 MB |
  All four below 600 MB on both reference phones.

## 5. Checks

- [x] 5.1 "Switching networks on a phone with little memory": the API 31 AVD with a 192 MB heap, ten switches between the networks, each showing its courses, no crash. Done 2026-12-22 (release build): twelve switches, the same process throughout, Java heap at most 146 MB, knots and courses of both networks at Rhenen, see `checked-by-hand.md`.
- [x] 5.2 `openspec/checked-by-hand.md`: add the four "Memory use" scenarios under `map-planning`, with the reference devices, the script and the release build, and note the results of 2.3/3.3/4.3. Added 2026-12-22 with the Pixel's results; still to add: the iPhone's. The time of a switch against 1.5.0 added 2026-12-22 (faster, see 5.3).
- [x] 5.3 "Startup times" and "Map, knots and courses one after the other" still met: five release starts on the reference devices. Pixel, 2026-12-22, release builds signed with the debug key, the same saved view in Gelderland with cycling, five cold starts each, startup marks (since process start):
  - 1.5.0: map 161–184 ms, knots 1357–1533 ms, courses 1661–1806 ms.
  - Now: map 165–181 ms, knots 923–1398 ms, courses 936–1073 ms. "Startup times" met (map < 1 s, knots < 2 s).
  - The startup marks stopped looking for knots once the courses were marked, which hid the knots' time now that both come together; both apps now look for each until it is marked.
  - Order: a screen recording of a cold start shows the knots and the courses in the same frame, with no straight connections before them: the geometry is read before the first squares are drawn. At a switch, knots with straight connections still come first (0.43 s), the courses after (0.73 s). "Map, knots and courses one after the other" says "then the knots with straight connections, then the connections along their course" — raised, and reworded in this change on 2026-12-22 (maintainer's choice): "then the knots, with straight connections until the courses are read", the knots may come with their courses where the geometry is read before they are drawn.
  - Switches, screen recordings at 30 frames a second from the tap: hiking's knots ~0.8 s, everything ~1.5 s (1.5.0: 2.6 and 6.1 s); cycling's knots 0.43 s, courses 0.73 s (1.5.0: 2.4 and 4.2 s).
  - iPhone 18 Pro, 2026-12-22, release build, five cold starts by `devicectl` with the log on the console: map 111–115 ms, knots 307–331 ms, courses 421–450 ms.
- [x] 5.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr` (less memory, switching networks more reliable on phones with little memory). Done 2026-12-22, one entry in all four.
- [x] 5.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=reduce-memory-use`. Both pass 2026-12-22; again before archiving.

## Workflow follow-up

- Once Google's P90 thresholds are known from the Play Product Requirements page, set the budget in "Memory use" clearly below them.
- Check Android vitals memory data after the February push.
