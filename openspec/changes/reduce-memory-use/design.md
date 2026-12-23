# Design

## Context

See proposal.md for the measurements and why this is needed now.

How the network gets onto the map today:
- `MapFeatures.knots`, `MapFeatures.connections` (core) build one GeoJSON `FeatureCollection` per layer for the whole network. The apps cache them as files (`NetworkStorage.mapLayer` on Android): `<network>-knot-badges-*.geojson`, `<network>-lines-*.geojson` (straight connections) and `<network>-courses-*.geojson` (connections along their course).
- **Android:** `loadNetwork` and `addCourses` read the files whole with `readText()` into `LoadedNetwork`, and `MapLayers.knots`/`connections` keep them as `String`s. `NetworkMap` hands them to the `knots` and `connections` `GeoJsonSource`s with `setGeoJson(String)`. While a file is read and handed over, it exists as a Kotlin `String` (2 bytes per character), as the JNI copy, and as MapLibre's parsed features and tile index in native memory.
- **iOS:** the `knots` and `connections` `MLNShapeSource`s get a file `url`. MapLibre reads the file itself, so there are no strings in Swift, but the native index is the same.
- MapLibre indexes a GeoJSON source with geojson-vt: every feature is projected and kept with its coordinates as doubles, and tiles are cut from that down to the source's `maxzoom` (default 18). That is typically many times the file's size.

Files on the Pixel (2026-12-10): courses 19.8 MB (cycling) and 26.1 MB (hiking), lines 4.5 and 10.6 MB, knot badges 3.0 and 6.4 MB.

## Goals / Non-Goals

**Goals:**
- Know how much each part takes (base map, knots, lines, courses, route layers, Java heap) before changing anything, and measure again after each step.
- Meet "Memory use" with the smallest change that gets there.

**Non-Goals:**
- Changing the published data or the pipeline. If the app can't get below the budget without that, this design is revisited first.
- A general limit on everything the app may hold. The budget is measured, not enforced at runtime.

## Decisions

### Reference devices and measurement

- **Android:** the maintainer's Pixel 7 (8 GB, Android 17), release build. The emulator doesn't count: it renders in software inside the app's process, so GPU buffers show up as native heap.
- **iOS:** the maintainer's iPhone, release build, measured with Instruments (memory footprint, the iOS counterpart of anonymous memory plus swap) or `footprint`.
- **Measure:** on Android, `RssAnon` + `VmSwap` from `/proc/<pid>/status`, sampled every second, with `dumpsys meminfo` for the breakdown. The script stays in the repository (e.g. `scripts/measure-memory.sh`), so every step can be measured the same way.
- **192 MB heap:** the scenario "Switching networks on a phone with little memory" runs on the API 31 AVD `KbK_API_31`, set to a 192 MB heap (`vm.heapSize`).

### The budget: 600 MB

Google's P90 thresholds in MB are not known yet. The budget is a choice, not Google's number. Once the thresholds are known (Play Console Product Requirements page), the budget is set to stay clearly below them. That changes only the number in the spec.

First 400 MB, about half of the level while navigating before this change. Set per network on 2026-12-21 after step 4 (400 MB cycling, 600 MB hiking): with hiking, the base map and the network held for planning alone take ~345 MB on the Pixel (cycling ~225 MB), so 400 MB would leave hiking ~55 MB for its knots and courses and would need a leaner graph in memory, a change of its own. One budget of 600 MB on 2026-12-22: after hiking was shown, the native heap keeps part of what it took (Android has no Java API to make it give pages back), and cycling then ran at 430–460 MB while panning. What counts for Play and for the phone is the highest level the app reaches, which is hiking's: 539–561 MB at its peak while panning, 538 MB at the peak of the switches.

### Step 1: measure where the memory goes

On the Pixel, with a debug build where single sources can be left empty (a temporary switch, not shipped), measure: no network sources, then the knots, then the lines, then the courses, then the base map alone. This decides which of the next steps are needed and in which order.

### Step 2: one network at a time, no strings on Android

Android's half moved to `stream-map-layers-to-files` on 2026-12-16, after the hiking courses ran out of memory in production; iOS's half stays here.

- Before a switch reads the new network, the map's `knots` and `connections` sources are emptied and the previous `LoadedNetwork` is let go, so two networks never sit in memory at once.
- Android hands the sources a file URI (`GeoJsonSource.setUri("file://…")`), as iOS already does. (Rejected in `stream-map-layers-to-files`: far too slow with MapLibre 13.8.0 on Android.) `MapLayers` then carries the file, not its text, and `LoadedNetwork` no longer holds `knots`/`connections` strings.
- Alternative considered: streaming the file into `FeatureCollection` objects in Kotlin. Rejected: it still builds the whole collection in the Java heap and copies it to native memory.

### Step 3: cheaper GeoJSON sources

- Set `maxzoom` of the `knots` and `connections` sources to 14, with a higher `tolerance` for the lines. MapLibre over-zooms from z14, which is enough for lines and points at street level. Today it cuts tiles to z18.
- Leave out feature properties the layers don't use.
- Each step is measured. Visual check at zoom 18 on both platforms: courses stay on their streets, knots in place.

### Step 4, only if still above budget: only the part around the view

The core cuts the features into squares, using the same grid as the path data (`SquareFile`), and the app hands MapLibre only the squares around the view, updated when the camera stops. The squares are cached as files like the whole-network files today. Tested in the core: which squares cover a view, and that a connection crossing squares is in each of them, with no gap.

As built (2026-12-21), after step 3 showed it is needed:
- **From memory, not files.** The apps hold the graph and the geometry for planning anyway, so `MapSquares` (core) indexes them by square once per network (knot positions by their square, connections by every square their segments' boxes touch) and writes the GeoJSON of a view's squares on demand, off the main thread. No per-square files: thousands of small files per network would cost more than they save.
- **Whole connections.** A connection is handed over whole, once, whenever one of its squares is around the view, so it never ends at a square's edge and needs no cutting.
- **Zoomed out, an overview.** The connections are drawn at every zoom, so the squares around a zoomed-out view would be most of the network again. Below zoom 10 (`MapSquares.DETAIL_ZOOM`, where the knots start too) the map draws `MapFeatures.overview` instead: all connections simplified to 50 m (half a pixel just below zoom 10) and merged into one line feature per quarter degree, in a source of its own indexed only to zoom 10, cached as a file (`zoomed-out-lines`, `zoomed-out-courses`) like the whole-network layers before it. MapLibre keeps a source's data whether it is drawn or not: on the Pixel, hiking's overview at 15 m held ~140 MB zoomed in. So the overview is handed over only below zoom 10, already while zooming out, and emptied once the map stops at zoom 10 or above. The squares around the view are handed over from zoom 10 on, where they are drawn, and below it the square sources are empty: handed over from zoom 9 already, so they would be there when zooming in, a view was up to 156 squares (zoom 10 and closer: up to 64), which made the highest spikes while panning with hiking (2026-12-22). Zooming in across 10, the knots and courses come a moment after the overview goes.
- **When.** The squares follow the view when the camera stops, and while it moves only once the view leaves the squares handed over, which the margin of one square makes rare.
- The whole-network files of earlier versions (`knot-badges`, `lines`, `courses`) are deleted with the other stale data.

Alternative considered: vector tiles (MBTiles/PMTiles) for the network, made on the phone or by the pipeline. Rejected for now: a new format, new tooling and a pipeline change, which is more than the January deadline allows. It stays the fallback if step 4 is not enough.

### Knot badges when asked for

Both apps added a badge image for every knot number of a network as soon as it was shown: 3441 for hiking, ~160 MB in MapLibre on the iPhone simulator (2026-12-22).
Now MapLibre asks for a badge when a symbol in view needs it and drops it once no tile shows it.
The appearance is part of the image name, so a badge asked for while the previous style was still shown cannot end up on the next one.

### A tighter Kotlin heap on iOS

Kotlin/Native collects when its heap reaches 90% of a target, and after each collection sets the target to what is left divided by `GC.targetHeapUtilization`, 0.5 by default: the heap may grow to twice its live objects before anything is collected, and freed pages go back to the system only over the following timer-driven collections. Reading hiking thus took the Kotlin heap from ~170 to ~265 MB for about 20 s. The iOS app sets the utilization to 0.8 at its start (`keepKotlinHeapTight`), which keeps the heap at about 1.25 times its live objects: ~155 MB at the switch. A collection right after reading, as on Android, doesn't help on iOS: the growth comes during reading, before it.

Alternatives considered: a collection before or after reading (tried, the peak stayed), a fixed `maxHeapBytes` (would have to be tuned to the networks' size and makes collections nearly continuous once reached).

## Risks / Trade-offs

- [More frequent Kotlin collections on iOS] → They run concurrently with the app; the switch to hiking took as long as before in the simulator. If panning or navigation ever stutters, the utilization goes back towards 0.5 first.

- [The base map takes a large share] → Step 1 shows it. Then the offline base map's cache size or tile source settings are a step of their own here, or their own change.
- [`maxzoom` 14 shows angular courses when zoomed in close] → Raise the tolerance less, or keep `maxzoom` 16. Checked by eye at zoom 18.
- [A file URI on Android parses on MapLibre's thread, so the courses show a little later] → Measure against "Map, knots and courses one after the other" and "Startup times".
- [Squares (step 4) make courses pop in while panning fast] → Load the squares around the view with a margin of one square.
- [The real Play thresholds are below the budget] → Lower the budget in the spec; for hiking that means a leaner graph in memory.
