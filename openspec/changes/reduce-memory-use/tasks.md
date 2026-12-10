# Tasks

## 1. Measure

- [ ] 1.1 Add a memory script (e.g. `scripts/measure-memory.sh <serial>`): samples `RssAnon` + `VmSwap` of `com.knoopbyknoop` every second, prints the peak, and writes `dumpsys meminfo` at the end. Check: it reproduces the 2026-12-10 Pixel numbers (cycling ~600–800 MB, navigating ~840 MB) on the current build.
- [ ] 1.2 Baseline on the Pixel with a release build (the scenarios of "Memory use": showing a network, five switches, ten minutes navigating), noted in this task with peak and breakdown.
- [ ] 1.3 Where it goes (design, step 1): a temporary debug switch that leaves single sources empty; measure the base map alone, then with knots, lines, courses, and the route layers. Note the share of each here, then remove the switch. Decide which of steps 2–4 are needed.
- [ ] 1.4 Baseline on the iPhone with Instruments (memory footprint) for the same three scenarios, noted here.

## 2. One network at a time, no strings on Android

- [ ] 2.1 Android: `MapLayers` and `LoadedNetwork` carry the cached files, not their text; `NetworkMap` sets the `knots` and `connections` sources by file URI. Check: existing unit tests and `assembleDebug` pass; knots, straight lines and courses show one after the other as in "Map, knots and courses one after the other".
- [ ] 2.2 Android and iOS: on a switch, empty the `knots` and `connections` sources and let go of the previous network before the new one is read. Check with the script: the switch's peak is no higher than showing one network.
- [ ] 2.3 Measure again on the Pixel (1.2's scenarios) and note it here.

## 3. Cheaper GeoJSON sources

- [ ] 3.1 Android and iOS: `maxzoom` 14 and a higher `tolerance` on the `knots` and `connections` sources. Check by eye at zoom 18 on both platforms: courses on their streets, knots in place, labels unchanged.
- [ ] 3.2 Core: leave out feature properties in `MapFeatures.knots`/`connections` that no layer of either app uses. Check: `MapFeaturesTest` updated, layers on both apps still styled as before.
- [ ] 3.3 Measure again on the Pixel and the iPhone and note it here. If the scenarios stay below 400 MB, skip group 4.

## 4. Only the part around the view (only if still above budget)

- [ ] 4.1 Core: cut the knots and connections into squares of the `SquareFile` grid and find the squares covering a view with a margin of one square. Tests: a connection crossing squares is in each of them, without a gap; the squares of a view.
- [ ] 4.2 Android and iOS: cache the squares as files and hand MapLibre the squares around the view when the camera stops. Check: panning across the Netherlands shows the courses without gaps; tapping knots and planning work as before.
- [ ] 4.3 Measure again on both devices and note it here.

## 5. Checks

- [ ] 5.1 "Switching networks on a phone with little memory": the API 31 AVD with a 192 MB heap, ten switches between the networks, each showing its courses, no crash.
- [ ] 5.2 `openspec/checked-by-hand.md`: add the four "Memory use" scenarios under `map-planning`, with the reference devices, the script and the release build, and note the results of 2.3/3.3/4.3.
- [ ] 5.3 "Startup times" and "Map, knots and courses one after the other" still met: five release starts on the reference devices.
- [ ] 5.4 Changelog under Unreleased in `CHANGELOG.md`, `.de`, `.nl` and `.fr` (less memory, switching networks more reliable on phones with little memory).
- [ ] 5.5 `./gradlew check` and `./gradlew checkScenarios -Pchange=reduce-memory-use`.

## Workflow follow-up

- Once Google's P90 thresholds are known from the Play Product Requirements page, set the budget in "Memory use" clearly below them.
- Check Android vitals memory data after the February push.
