# Proposal

## Why

The Android app uses a lot of memory. Measured on 2026-12-10 on the maintainer's Pixel 7 (8 GB, Android 17, debug build) as anonymous RSS + swap, the measure Google Play and Android 17 use:

| Moment | Memory |
|---|---|
| Just started | ~75 MB |
| Cycling network shown | 580–800 MB |
| Switching to hiking and back | peak 1.19 GB |
| Navigating, standing still | ~840 MB, steady |

While navigating, 711 MB of it is native heap, 95 MB Java heap, and graphics another 156 MB on top. Most of the native heap is very likely MapLibre's index of the network's GeoJSON. Both apps hand MapLibre whole files: on the Pixel, the courses are 20 MB (cycling) and 26 MB (hiking), the lines 4.5 and 10.6 MB, and the knot badges 3 and 6.4 MB. Android also keeps these files as `String`s in the view model and passes them through `setGeoJson`. On the emulator, switching to hiking already ran out of Java heap (192 MB) on 2026-11-02.

Why now:
- **Google Play Product Requirements:** from 2027-02-15, an app's memory usage (anonymous RSS + swap) and bitmap memory must stay below the documented 90th percentile (P90) thresholds on phones and tablets. Otherwise Play may reduce the app's visibility, limit updates or pause new installs. The thresholds in MB are not yet known to us. Android vitals has no memory data for us yet (too few users), but the February push may bring that data.
- **Android 17 per-app memory limits:** an app over its budget is swapped out, which makes it slow, and then killed. The Pixel allows 8 GB for a visible app, but phones with 4 GB will allow much less.
- **The February push** (Utrecht fair 12–14 February 2027) falls on the enforcement date. The change should ship by mid-January.

## What Changes

- **A memory budget:** the app stays below 600 MB of anonymous RSS + swap while showing a network, switching networks and navigating, measured on a reference device.
- **Only one network in memory** (on Android done by `stream-map-layers-to-files`): switching networks lets go of the previous network's map data before the new one is read, so the peak of a switch is no higher than showing one network.
- **Lighter map data:** the knots, lines and courses are handed to MapLibre in a form that costs less native memory. The design starts with measuring which source holds how much, then tunes the GeoJSON sources (lower index zoom, simplification), and gives MapLibre only the part of the network around the view if that is not enough.
- **No GeoJSON strings on Android** (done by `stream-map-layers-to-files`): the map reads the cached files itself, as iOS already does, instead of the view model holding them as strings.
- The same measurement on iOS, on the maintainer's iPhone, with the same budget.

Out of scope:
- **What users see:** the map, knots, courses, route and places look and behave as before, at every zoom. Startup times stay within "Startup times".
- **The base map** (offline vector tiles in `mbgl-offline.db`), unless the measurement shows it holds a large share.
- **The router's path data:** "Memory on a long ride" in `path-routing` already limits it.
- **DEX size:** the release build already runs R8 with optimization, which meets Play's DEX requirement.
- **Crash reporting or memory telemetry** from users' phones.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `map-planning`: a new requirement "Memory use" with a budget for showing a network, switching networks and navigating, measured on reference devices. "Map, knots and courses one after the other" allows the knots to come with their courses on start, where the geometry is read before the knots are drawn (with the squares around the view, both come after ~1 s on the Pixel).

## Impact

- `apps/android`: `AppViewModel` (`LoadedNetwork`, `MapLayers`, `loadNetwork`, `addCourses`), `NetworkStorage.mapLayer`, `NetworkMap` (the `knots` and `connections` sources).
- `apps/ios`: `NetworkMapView` (the `knots` and `connections` shape sources) and where the layers are built.
- `modules/core`: `MapFeatures`, if the features get cut into squares around the view or simplified.
- `openspec/checked-by-hand.md`: the memory scenarios, measured on the devices.
- No change to the published data or the pipeline is planned.
