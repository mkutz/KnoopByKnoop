# Design

## Context

Places are drawn by two symbol layers per frontend: `places` (zoom 14–16, icon only) and `places-named` (from 16, icon and name). Their filter, the icon expression (`place-<kind>`) and the zoom levels come from `PlaceKind` in core. Each frontend draws the icon images itself: `Badges.kt` on the web, `PlaceIcons.kt` on Android, `PlaceIcons.swift` on iOS, all as a white-edged disc in the kind's colour with a white glyph. A place that is a route point is drawn by the route knots layer with the same disc plus a corner symbol. A tapped place is marked by the offer layer with the flag, the same marker an empty spot gets.

The places come from the base map's vector tiles, so the frontends never hold them as a list: anything that depends on a place's position has to be expressed in the map style. MapLibre's `distance` expression measures a feature's distance in metres to a GeoJSON geometry; the versions in use support it (GL JS 6.18 needs 4.2, Android 13.7 needs 9.2, iOS needs 5.9).

The apps match a tap to the nearest place whose position is within the touch target (`placeAt` on Android, `place(at:in:)` on iOS). The web takes the first place whose icon meets an 8 px box around the click.

Mockups: https://claude.ai/artifact/SqLk4QrygksZJbGWuk6oWm, boards "Three states, light", "Three states, dark" and, for the dots, "D".

## Goals / Non-Goals

**Goals:**
- The knots' three states for places, the same on the three frontends, with zoom levels, colours and the "close" distance defined once in core.
- Taps on a dot are as easy as on a disc.

**Non-Goals:**
- No routing to each place: "close" is a heuristic on the straight-line distance, not the real detour.
- No use of the rider's own pace for "close"; the assumed speeds are fixed.
- No change to the knot badges beyond the web planner's corner symbol edge.

## Decisions

**"Close" as a distance in core.** `PlaceKind.closeMeters(network)` turns five minutes there and back into a straight-line distance: speed × 5 min ÷ 2 ÷ 1.3, with 16 km/h cycling and 4.5 km/h hiking, the speeds the ferry estimates assume (`knot-navigation` "Ferry arrival estimate"). That gives 513 m and 144 m. The minutes, the speeds and the 1.3 are named constants, so the rule can be tuned in one place.
Alternative: real detour times by routing to each place. Rejected: the places are not in our data, and the heuristic is what the request asked for.

**The map measures, against a simplified course.** Core gets a function in `MapFeatures` that joins the route's courses into one GeoJSON line, simplified (Douglas-Peucker, 20 m tolerance, well under the "close" distances) to keep the style expression small on long routes. Each frontend puts it into the place layers' filters whenever the route changes: every place layer comes twice, one copy with `["<", ["distance", <line>], <closeMeters>]` added to its filter drawing the coloured images (`place-<kind>`, `place-dot-<kind>`), and one with the opposite drawing the grey ones (`place-grey-<kind>`, `place-dot-grey-<kind>`). Without a route the close copies are empty (filter `false`) and the grey copies show all places. The close copies sit above the grey ones, so where places collide the close ones are placed first.
Alternative: one layer per zoom range with `distance` inside `icon-image`. Spike 2026-12-02: works in MapLibre GL JS 6.18 (layout, paint, filter and sort key), but MapLibre Native documents `distance` for filters only, so the filter split is used on all three frontends.

**Three zoom ranges, each with a grey and a close layer.** `places-dots` from 14 to 15, `places` from 15 to 16 and `places-named` from 16, each with a `-close` copy, all with the same base filter and source. `PlaceKind` gets `OUTLINE_ZOOM = 15.0`, `DOTS_LAYER_ID` and the ids of the close copies. A layer's zoom range follows the map's zoom exactly, while a zoom step inside an icon expression is evaluated at the tile's zoom, a level late with the base map's 512-pixel tiles; that is why the names already have a layer of their own.
Alternative: a circle layer for the dots. Rejected, as circles take no part in symbol collision, so "Knot next to a café" would break.

**Colours in core.** `PlaceKind` gets `darkColour`, the light tint of each kind for coloured dots, rings and icons on the dark map: food `#E37BCB`, supermarket `#B994DB`, bicycle `#CF9C6B`, railway `#E0C34A`, water `#4CC7B8`, campsite `#B5C46A`, lodging `#A79DF2`. `colour` stays the light map's and the filled discs' colour. Railway stations change from slate `#3D4A5C` to ochre `#A58A00`: the slate read like the grey state away from the route (exploration 2026-12-02, S2 O3); ochre passes the same colour checks, and Dutch stations are yellow. The grey state uses the knots' greys (ring `#9AA19C`, icon `#6B736D` on white; ring `#8A928C`, icon `#C9CEC9` on `#2A2C2A`). A core test checks that every `colour` reaches 3:1 against white and every `darkColour` 3:1 against `#2A2C2A`, and that neither comes near a sign colour.

**Images per frontend, sized from the knot badge.** Per kind and appearance: `place-dot-grey-<kind>` and `place-dot-<kind>` (10 px dots with a 1.5 px edge in the map's background colour), `place-grey-<kind>` and `place-<kind>` (outlined discs, 0.8 of the knot badge's plate, 1.5 px grey or 2 px coloured ring), and `place-chosen-<kind>` (today's filled disc at badge size). The route knots layer keeps drawing places on the route as filled discs.

**The chosen place replaces the flag.** The offer layer shows `place-chosen-<kind>` when the tapped spot is a place, and the flag otherwise. As the offer layer is above the places, the filled disc covers the dot or disc under it.

**Taps by distance on the web too.** The web queries all place layers in a box of `CLICK_TOLERANCE_PIXELS` (14 px, as for knots) and takes the place whose position is nearest to the click, as the apps do. The apps add `places-dots` to the layers they query.

**Corner symbols with a white edge.** The apps already stroke the corner disc white on both maps (`KnotBadges.kt`, `KnotBadges.swift`); found while applying this change. Only `Badges.kt` on the web adds the 1 px white stroke, on both maps, so the requirement matches what the apps do.

## Risks / Trade-offs

- [The `distance` expression may be slow on long routes, as each place is measured against the whole line] → The simplified line keeps it small; measure on the emulator with a 150 km route through towns, and split the line per tile area if it lags.
- [Straight-line distance misjudges places across a river or a motorway] → Accepted for a heuristic; such a place just looks closer than it is. It still needs a tap and the card before it changes the route.
- [Grey places off the route are harder to find when looking for something specific] → The icon still tells the kind; the card and search remain.
- [Dots at zoom 14 say nothing about the kind] → Colour does close to the route; at 15 the icons come.
- [Store screenshots show the old discs] → Retake them with the next release's screenshots.
