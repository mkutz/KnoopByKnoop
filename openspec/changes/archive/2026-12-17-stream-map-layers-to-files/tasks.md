# Tasks

## 1. The previous version's layers as fixtures

- [x] 1.1 Before changing the core, record the knots, straight connections and courses that the current `MapFeatures` builds for the real areas `rhine-luelsdorf` and `veluwe-43` as fixtures in `modules/core/src/jvmTest/resources/map-layers/`, by `MapLayersTest` (records missing files and fails); verify the files are UTF-8 and non-empty. No cut-out has bridge stretches or refs beyond ASCII: bridges stay covered by `BridgeLinesTest`, UTF-8 by the Android test in 3.2

## 2. The core writes into an `Appendable`

- [x] 2.1 `FeatureWriter` on `kotlin.text.Appendable`, `appendDegrees` without `append(Long)`, `writeFeatureCollection` with an `out` parameter, new `knots(graph, out)` and `connections(geometry, out)`; the `String` forms as `buildString { … }`
- [x] 2.2 Test in `MapLayersTest` named `Same layers as before`: the `Appendable` and `String` forms of the three layers equal the fixtures from 1.1, and the existing `MapFeaturesTest` and `BridgeLinesTest` cases pass unchanged; run `./gradlew :modules:core:jvmTest` and `:modules:core:iosSimulatorArm64Test`

## 3. Android builds into a temporary file

- [x] 3.1 `NetworkStorage.mapLayer` with `build: (Appendable) -> Unit`: a UTF-8 buffered writer on `<file>.tmp`, closed and renamed to the layer when done; on failure the `.tmp` deleted and the exception passed on; the callers in `AppViewModel.loadNetwork` and `addCourses` pass the `Appendable` forms
- [x] 3.2 New `NetworkStorageTest` (JVM unit test on a temporary directory): a test named `Build that does not finish` (a build that writes and then throws leaves neither the layer nor `.tmp`, and the next call builds it), one that a layer with characters beyond ASCII is written as UTF-8, and one that a finished layer is returned again without building; run `./gradlew :apps:android:testDebugUnitTest` and `:apps:android:assembleDebug`

## 4. Android: layers by file, one network at a time

- [x] 4.1 Probe: set the `knots` source of a debug build from its cached file with `setUri("file://" + absolutePath)` and verify on the emulator that the knots show; if not, stop and revisit the design. Shown; setting the same URI again during the load leaves the source empty
- [x] 4.2 `LoadedNetwork` and `MapLayers` carry `knots` and `connections` as files, no `readText()` in `loadNetwork` and `addCourses`; `NetworkMap` hands each source its layer only when its file changed, read as bytes on a single thread and passed to `setGeoJson` (file URIs tried and rejected, see design); verify on the emulator that knots, straight lines and courses show one after the other on a start, as in "Map, knots and courses one after the other"
- [x] 4.3 `switchNetwork` clears `state.session`, `state.layers`, `state.description` and `plannedSession` before loading; `NetworkMap` empties the `knots` and `connections` sources without layers and skips pending handovers; verify on the emulator that the map keeps its place, the loading note shows briefly, then the hiking knots and courses
- [x] 4.4 Run `./gradlew :apps:android:testDebugUnitTest` and `:apps:android:assembleDebug`

## 5. Checks and release notes

- [x] 5.1 By hand on the emulator with a 192 MB heap: delete the cached `hiking-courses-*.geojson` and switch to hiking (`Courses after a data update`); then switch between the networks ten times, each time waiting for the courses (`Switching networks on a phone with little memory`); the Java heap sampled with `dumpsys meminfo`, no crash. Add both to `openspec/checked-by-hand.md` under `map-planning` with this check. Done 2026-12-16: hiking courses built after a data update, ten switches with a peak of 174 MB used (read from the GC log, as sampling with `dumpsys meminfo` slowed the emulator down a lot); a Pixel 7 at most 63 MB after a collection
- [x] 5.2 A layer cached by the old build stays in use: the old build's cached cycling layers, saved on 2026-12-16 in the scratchpad, equal what the new build writes, and after installing the new build over the old one the cached files' timestamps stay. Done 2026-12-16: the three cycling layers byte for byte the same; their timestamps unchanged after an install over the build and a start; the file names are untouched by the change
- [x] 5.3 Changelog entry under Unreleased in `CHANGELOG.md` and `CHANGELOG.de/nl/fr.md`: on Android, the app no longer runs out of memory while it prepares the hiking or cycling courses after a data update, as happened on some phones in 1.4.0

## 6. Wrap-up

- [x] 6.1 Run `./gradlew check` and `npx @fission-ai/openspec validate stream-map-layers-to-files --strict`, and verify both pass
- [x] 6.2 Run `./gradlew checkScenarios -Pchange=stream-map-layers-to-files` and verify every scenario has a test or a hand-check entry

## 7. One read at a time (found on the emulator on 2026-12-17)

- [x] 7.1 Reproduce: with the hiking layers deleted, a switch to hiking 20 s after a cold start crashes the app with "Could not install hiking-knot-badges-….geojson"; a temporary log in `loadNetwork` shows a second read of hiking from `watchSync` 9 s into the switch
- [x] 7.2 `watchSync` joins `networkLoad` before comparing the loaded network with the installed files; `writeLayer` writes to a temporary file of its own (`File.createTempFile(".layer-build-", ".tmp", …)`); `removeStaleData` deletes temporary files older than an hour
- [x] 7.3 Test in `NetworkStorageTest` named `Same layer built twice at once`; run `./gradlew :apps:android:testDebugUnitTest`
- [x] 7.4 By hand on the emulator, twice: the switch from 7.1 reads hiking once, the knots and courses show, no crash, no temporary file left, no further read once the courses are in; the temporary log removed again. Add `Sync report during a switch` to `openspec/checked-by-hand.md`
