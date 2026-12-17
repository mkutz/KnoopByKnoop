## Why

On Android, since `side-panel-on-wide-screens` (d5a3b58, on main, not in 1.4.0), the knots can blink about twice a second while planning. Seen on a Pixel 7 in German after a fresh install (2026-12-16), and reproduced on the emulator in German; not in English, where the hint fits on one line either way.

The loop:
- The map sits at the zoom where knots start to show (10).
- The panel's hint is two lines with knots in view ("Tippe auf der Karte auf einen nummerierten Knotenpunkt für den Start.") and one line without ("Keine Knotenpunkte zu sehen"), so the sheet's peek height changes.
- The sheet scaffold hands its peek height to the map as bottom padding, so the map gets another height.
- Every other size of the map is taken for a rotation or a fold: the map fits the part it kept, which nudges the zoom across 10.
- The knots show or hide, the hint changes length, and so on.

It must be fixed before the next Android release from main, which is also meant to carry the memory fix (`stream-map-layers-to-files`).

## What Changes

- The map keeps what was in view only when its width changes, as on rotating, folding or unfolding the phone. A change of its height alone, from the panel's peek height or the keyboard, no longer moves or zooms it, except while the panel comes to rest after a change of width.
- A new `map-planning` requirement "View kept on another width" says so, with a scenario for the hint at the knot zoom; "Landscape layout" refers to it instead of saying it itself.

Out of scope:
- iOS: its map does not get another size with the sheet; checked by hand.
- The hint's own wording and the knot zoom.
- A knot exactly at the map's top or bottom edge, which the map's height could still bring into view and out; see the design's risks.

## Capabilities

### New Capabilities

### Modified Capabilities
- `map-planning`: new "View kept on another width" (the view is kept when the map gets another width, not when only the panel changes the map's height); "Landscape layout" refers to it.

## Impact

- `apps/android/.../NetworkMap.kt`: the map's layout listener, `keepView`.
- `openspec/checked-by-hand.md`: the new scenario.
- Changelogs: none, as the blinking was never released.
