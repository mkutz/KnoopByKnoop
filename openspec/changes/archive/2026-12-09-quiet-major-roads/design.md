# Design

## Context

The light base map is OpenFreeMap's liberty, loaded from `https://tiles.openfreemap.org/styles/liberty`; the dark one is `map-styles/liberty-dark.json`, made from it by `:pipeline:darkStyle` and shipped with both apps. Both have the same road layers, each with a fill and a casing: `road_`, `bridge_` and `tunnel_` for `motorway`, `motorway_link`, `trunk_primary` and `secondary_tertiary`. In the dark style the fills are orange and yellow (`hsla(34, 60%, 49%)`, `hsla(48, 60%, 51%)`) with brown casings; the light style has light orange and pale yellow. The apps already change the loaded style at runtime: they copy bridge layers over the route (`Route and bridges`) on iOS and Android. The route is `#F28C28`.

## Goals / Non-Goals

**Goals:**
- No orange or yellow line on the map except the route, in light and dark.
- One list of layers and colours for both apps.

**Non-Goals:**
- Restyling the base map otherwise, or the web planner.

## Decisions

**Repaint at runtime, in both apps, from the core.** A small table in the core lists the road layer ids with their quiet fill and casing colours for light and dark; when a style has loaded, each app sets `line-color` on the layers that exist, before it copies the bridges, so the copies take the quiet colours. Missing layers are skipped, so a change in OpenFreeMap's style does not break the map.
- *Alternative: change the styles.* The light style is OpenFreeMap's, loaded from their server; only the dark one is ours. Repainting covers both the same way.

**The colours.** Light: motorway fill `#BEC3BC` with casing `#737970`, trunk to tertiary fill `#FFFFFF` with casing `#868C84`, so the roads show on the pale land and motorways are darker and still the widest. Dark: motorway `#C9CDCA`, trunk to tertiary `#AEB3AF`, both on casing `#121413`, lighter than the 55 % grey side streets so the hierarchy is kept. The first, paler guess (light grey `#E2E4E1`, dark `#4A4F4C`) vanished on open land and drew big roads darker than side streets in the dark; tuned with screenshots of cities, fields, woods, hills and polders.

**Big roads as landmarks.** Cyclists and hikers mostly avoid big roads and use them, like rivers, lakes and buildings, to find their bearings, so it is fine that they look much like other roads once quiet; width and number shields still tell them apart (the maintainer, 2026-12-06).

**Widths and labels untouched.** Only `line-color` changes; widths, shields and names stay, so the hierarchy is kept by width.

## Risks / Trade-offs

- [Roads are harder to tell apart by class at a glance] → Width still tells them apart; for cycling, the class of a car road matters less than the route.
- [White roads on the light land are pale] → The grey casing keeps them visible; check the contrast in the screenshots.
- [OpenFreeMap renames a layer] → It keeps its old colour; a test on the shipped dark style lists the layers the table expects.
