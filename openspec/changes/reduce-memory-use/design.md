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

### The 400 MB budget

Google's P90 thresholds in MB are not known yet. 400 MB is about half of today's level while navigating and leaves room on a 4 GB phone. It is a choice, not Google's number. Once the thresholds are known (Play Console Product Requirements page), the budget is set to stay clearly below them. That changes only the number in the spec.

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

Alternative considered: vector tiles (MBTiles/PMTiles) for the network, made on the phone or by the pipeline. Rejected for now: a new format, new tooling and a pipeline change, which is more than the January deadline allows. It stays the fallback if step 4 is not enough.

## Risks / Trade-offs

- [The base map takes a large share] → Step 1 shows it. Then the offline base map's cache size or tile source settings are a step of their own here, or their own change.
- [`maxzoom` 14 shows angular courses when zoomed in close] → Raise the tolerance less, or keep `maxzoom` 16. Checked by eye at zoom 18.
- [A file URI on Android parses on MapLibre's thread, so the courses show a little later] → Measure against "Map, knots and courses one after the other" and "Startup times".
- [Squares (step 4) make courses pop in while panning fast] → Load the squares around the view with a margin of one square.
- [The real Play thresholds are below 400 MB] → Lower the budget in the spec; step 4 then likely becomes necessary.
