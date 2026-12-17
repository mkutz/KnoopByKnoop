# Proposal

## Why

Android 1.4.0 crashed in production on a Google Pixel 6 with an `OutOfMemoryError` while building the courses map layer (`MapFeatures.connections` in `AppViewModel.addCourses`). The core writes the whole layer into one `StringBuilder` first: for hiking that's about 26 million characters. On Android it keeps 2 bytes per character and doubles its array when full, so the last doubling holds about 64 MB and 128 MB at once. Then `toString()` and `encodeToByteArray()` copy it twice more. With the network, its geometry and the other layers already in memory, that goes over the Java heap limit of an app without `largeHeap` (most likely 256 MB on Pixels). The layer is built again after every data update, so every user of the hiking network can hit it, not only those with small phones. The same crash happened on the emulator (192 MB heap) on 2026-11-02.

Streaming the build alone is not enough: on the emulator with a 192 MB heap (2026-12-16), the build with streaming still ran out of memory, because a switch holds both networks at once. The Java heap went from about 45 MB with cycling shown to 100 MB three seconds after tapping Hiking, and then to the limit, whether or not the courses were being built. So this change also takes Android's part of step 2 of `reduce-memory-use`: one network at a time, and the layers held as files, read only to hand them to the map.

The fix should ship quickly, ahead of the rest of `reduce-memory-use`, which is planned for mid-January.

## What Changes

- The core writes the knots, straight lines and courses layers into an `Appendable` given by the caller. The functions returning a `String` stay and write into a `StringBuilder`, so iOS and the tests keep working as they are.
- Android's `NetworkStorage.mapLayer` hands the build a buffered `Writer` on a temporary file next to the layer and moves it into place when the build is done, so no layer exists as a whole string or byte array while it's built. A build that fails leaves no layer file behind.
- The layer files stay byte for byte the same as before, so the cached files of 1.4.0 stay valid and nothing is built again because of the update.
- **Android: layers as files.** The view model and the map state carry the cached files, not their text; the map reads a layer only to hand it to MapLibre and lets go of it right after (task 2.1 of `reduce-memory-use`, moved here, without its file URIs, which MapLibre loaded far too slowly).
- **Android: one network at a time.** Switching networks empties the map's network sources and lets go of the previous network (graph, geometry, planning session, map layers) before the new one is read (Android's half of task 2.2 of `reduce-memory-use`, moved here). The map keeps its place; the network shows again as its knots and then courses are read, as on a start.
- A changelog entry in all four languages, released with the next version.

Out of scope:
- **The rest of `reduce-memory-use`:** the memory budget, the measurement script, lighter map data, and iOS's half of one network at a time.
- **iOS:** it builds the same strings in Kotlin/Native and Swift and already hands MapLibre files, but has no Java heap limit and no crash reported; it stays with `reduce-memory-use`.
- `largeHeap`: considered as a stopgap and not taken; the maintainer chose the real reduction.
- The smaller GeoJSON outputs built per route or session (route, waypoints, arrows), which are far below the network layers.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: two new requirements: "Map layers built within little memory", so the courses show on phones with an ordinary heap limit after a data update, and "One network in memory at a time" on Android, which takes over the scenario "Switching networks on a phone with little memory" from `reduce-memory-use`.

## Impact

- `modules/core`: `MapFeatures` (`FeatureWriter` on an `Appendable`, `knots` and `connections` with an `Appendable` parameter), `MapFeaturesTest`.
- `apps/android`: `NetworkStorage.mapLayer` (build into a temporary file, then move), `AppViewModel` (`LoadedNetwork` and `MapLayers` with files, `switchNetwork` lets go of the previous network), `NetworkMap` (layers read for their handover only, sources emptied on a switch), the tests.
- `openspec/changes/reduce-memory-use`: the moved scenario and tasks taken out there.
- `CHANGELOG.md` and `CHANGELOG.de/nl/fr.md`.
- No data, pipeline or iOS change.
