# Design

## Context

See proposal.md for the crash. The current state:

- `MapFeatures.featureCollection` (core) creates a `StringBuilder(items.size * 64)` and a private `FeatureWriter` writes every feature into it. `knots(graph)` and `connections(geometry)` return the finished `String`. `connections` first collects all pieces of all courses in one list (`geometry.courses.flatMap { pieces(it, geometry) }`), as `subList` views.
- `FeatureWriter.appendDegrees` uses `StringBuilder.append(Long)`, which `Appendable` doesn't have in common Kotlin.
- Android: `NetworkStorage.mapLayer(network, name, withGeometry, build: () -> String)` returns the cached `<network>-<name>-<data key>.geojson` if it exists. Otherwise it deletes the older files of that layer, calls `build()` and writes `build().encodeToByteArray()` through `writeAtomically` (`<file>.tmp`, then `renameTo`). It's called for `knot-badges` and `lines` in `loadNetwork`, and for `courses` in `addCourses`, all on `Dispatchers.Default`. There's no unit test for `NetworkStorage`.
- Android, the switch: `switchNetwork` sets `loaded = null` and starts `loadNetwork`, but `state.session` and `state.layers` keep the previous network until the new one is ready ("the map stays until the other network is loaded"). `LoadedNetwork` and `MapLayers` hold the `knots` and `connections` layers as `String`s, read back with `readText()`, and `NetworkMap` hands them to MapLibre with `setGeoJson(String)`, comparing them by identity to see a change. Measured on the emulator with a 192 MB heap (2026-12-16): about 45 MB of Java heap with cycling shown, 100 MB three seconds after tapping Hiking, then the limit.
- Without layers (`state.layers == null`), the screen shows the loading note ("Loading hiking network…") over the map, and `NetworkMap` leaves its sources as they are.
- iOS: `NetworkStorage.mapLayer(..., build: () -> String)` in Swift with the same caching, calling the `String` functions through the framework.

## Goals / Non-Goals

**Goals:**
- Building a layer on Android needs a write buffer, not the whole layer, however big the network.
- The files stay byte for byte the same (UTF-8), so the 1.4.0 caches stay valid.
- Small enough to release as 1.4.1 within days.

- On Android a layer is a string only while it's handed to the map, and only one network is in memory during a switch.

**Non-Goals:**
- iOS: see proposal.md.
- The memory budget and lighter map data: `reduce-memory-use`.

## Decisions

### The core writes into an `Appendable`
`FeatureWriter` takes a `kotlin.text.Appendable` instead of a `StringBuilder`. a new `writeFeatureCollection` takes an `out: Appendable`, and `knots(graph, out)` and `connections(geometry, out)` are new public overloads. The existing `knots(graph): String` and `connections(geometry): String` become `buildString { knots(graph, this) }`, so iOS, the route layers and every test keep their API.
- `appendDegrees` appends the whole degrees as `toString()`, since `Appendable` has only `append(Char)` and `append(CharSequence)`. The text stays the same.
- `java.io.Writer` implements `java.lang.Appendable`, which is `kotlin.text.Appendable` on the JVM, so Android passes a `Writer` without an adapter.
- Alternative: a sequence of string chunks from the core. Rejected: more code for the same effect, and every caller would have to join or write the chunks itself.

### The courses' pieces stay collected
`connections` keeps collecting the pieces of all courses in one list before writing. The pieces are `subList` views of the courses, so the list holds one small pair per piece, not a copy of the points; writing course by course would save little and change more.

### Android writes into a temporary file, then moves it
`mapLayer`'s `build` becomes `(Appendable) -> Unit`. It opens `<file>.tmp` with `bufferedWriter(Charsets.UTF_8)`, lets `build` write into it, closes it, and renames it to the layer's name, as `writeAtomically` does now. If `build` or the writing fails, it deletes the `.tmp` file and passes the exception on, so the caller sees the failure as before and the next start builds the layer again. The callers pass `{ MapFeatures.connections(geometry, it) }` and so on.
- Encoding: `encodeToByteArray()` was UTF-8; the writer is explicitly UTF-8, so knot refs with characters beyond ASCII come out the same.
- Alternative: keep the string and only drop `encodeToByteArray()`. Rejected: the doubling `StringBuilder` is the peak that crashed.

### Android hands MapLibre each layer as a short-lived string
`LoadedNetwork` and `MapLayers` get `knots: File` and `connections: File` instead of the strings; `loadNetwork` and `addCourses` no longer call `readText()`. `NetworkMap` hands a source its layer only when that source's file changed (each source on its own, so the knots aren't handed over again when the courses arrive): a single reading thread reads the file as bytes and decodes them at once, and the main thread passes the text to `setGeoJson` and lets go of it. A read that a newer file or a new style replaced meanwhile is skipped. So a layer is in the Java heap only for its handover, not for as long as the network is shown.
- Bytes decoded at once, not `readText()`: `readText` grows a buffer by doubling, the peak this change removes from the build.
- **Alternative: MapLibre reads the file itself by `file://` URI** (`GeoJsonSource.setUri`). Tried and rejected (2026-12-16). On the emulator the knots (3 MB) took about 30 s and the straight lines (4.4 MB) about 5 minutes to show, the courses (20 MB) none within 3 minutes, and the base map stayed blank meanwhile; setting the same URI again during a load left the source empty. MapLibre 13.8.0 parses a file and a string with the same parser on the same 4-thread pool, which also builds the base map's tiles, so a file saves only the brief Java copy of the string; `setGeoJson` merges updates and `setUri` doesn't, and an open MapLibre bug (maplibre-native #4689) leaves a URL source empty after a `setGeoJson` during its load.

### A switch lets go of the previous network first
`switchNetwork` also clears `state.session`, `state.layers`, `state.description` and `plannedSession` (the round-trip suggestions are closed already) before `loadNetwork` starts, and `NetworkMap` empties its `knots` and `connections` sources and skips pending handovers when it gets no layers. So during the switch nothing of the previous network is held but the camera. The screen shows the loading note for the moment it takes to read the new graph (about a second on the reference devices, see "Startup times"), then the knots, then the courses, as on a start; the map keeps its place, as "Switching to hiking" asks.
- Alternative: keep showing the previous network until the new one is read. Rejected: it's the double holding that ran out of memory.
- Navigation can't switch networks (`switchNetwork` returns while navigating), so nothing of a ride is lost.

### Tests
- **Same layers as before:** in `MapFeaturesTest`, the new `Appendable` forms write the same text as the `String` forms for the test network and a real-area cut-out with bridges and refs beyond ASCII. Before the change, the expected text of the courses of one real area is recorded as a fixture, so the comparison is with the previous version's output, not with the new code.
- **Build that does not finish:** a new `NetworkStorageTest` (JVM unit test on a temporary directory) with a `build` that writes a little and then throws: the exception reaches the caller, there's neither a layer file nor a `.tmp` file, and the next call builds the layer.
- **Same layer built twice at once:** in `NetworkStorageTest`, a build that waits in the middle while a second build of the same layer finishes: both return the layer, which holds the second's text, and no temporary file is left.
- **Sync report during a switch:** by hand on the emulator, with a temporary log in `loadNetwork`; into `openspec/checked-by-hand.md`.
- **Courses after a data update** and **Switching networks on a phone with little memory:** by hand on the emulator with a 192 MB heap, where the old build crashed on 2026-12-16: the cached `hiking-courses-*.geojson` deleted, then switched to hiking; and ten switches between the networks, each waiting for the courses; the Java heap sampled with `dumpsys meminfo`. Into `openspec/checked-by-hand.md`.

### One read at a time, one temporary file per build
Found on the emulator on 2026-12-17, after the Pixel 7 needed 202 of its 256 MB on its first hiking switch: `watchSync` reloads the selected network whenever the sync reports and `loaded` is null, and during a switch it is. So a sync report a few seconds after the start read hiking a second time while the switch was still reading it: twice the memory, and with this change two builds streaming into the same `<layer>.tmp` for seconds, so one rename failed and the app crashed. Before, a layer was written in milliseconds after its build, so the two reads rarely met on the file.
- `watchSync` waits for the load a switch started (`networkLoad`) before it compares the loaded network with the installed files, so a report during a switch reads nothing again, while data installed meanwhile is still read once the switch is done.
- Each build writes to a temporary file of its own (`.layer-build-<random>.tmp`), named apart from the layers so that a build's clean-up of older layers doesn't take another build's file away; the rename replaces the layer at once, so two builds of a layer at once both finish, for example after switching to cycling and back to hiking quickly. `removeStaleData` deletes temporary files older than an hour, left by a build the app was stopped in.
- Alternative: cancel the earlier load. Rejected: the build runs as blocking code in `withContext`, which a cancel doesn't stop, so the two builds would still meet on the file.

## Risks / Trade-offs

- **[The parse of a big layer delays the base map]** → MapLibre parses GeoJSON on the pool that also builds the base map's tiles, as before; on the slow emulator the courses showed about 2 minutes after a start. Compared with the old build on the same emulator in the check.
- **[The loading note during a switch]** → New for a switch, as known from a start; it shows for about a second. If that feels worse than the previous network lingering, it's for the maintainer to judge on the phone.
- **[A layer file from 1.4.0 written by a crashed build]** → Can't exist: a crash in 1.4.0 happened before anything was written, and `writeAtomically` only renames complete files.
- **[A slow storage write blocks the build]** → The buffered writer writes 8 KB at a time on `Dispatchers.Default`; the file is written either way, now while it's built rather than after.
