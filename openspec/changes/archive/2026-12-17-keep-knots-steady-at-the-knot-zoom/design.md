## Context

- `PlannerScreen` lays out the map with the `BottomSheetScaffold`'s content padding (`mapArea(state, Modifier.fillMaxSize().padding(padding))`, since 09f333a). In portrait, the padding's bottom is the sheet's peek height, which follows the summary's height while planning. So the map view gets another height whenever the summary does.
- `NetworkMap`'s `addOnLayoutChangeListener` calls `MapHolder.keepView` on any other width or height (since d5a3b58). `keepView` fits the kept part with `newLatLngBounds` right away and again after 300 ms, and `panelRests` fits it again within 1.5 s of a resize.
- The knots show from zoom 10 (`KNOT_MIN_ZOOM`). A fresh start without a saved place zooms to exactly 10, so a tiny fit is enough to cross it.
- The panel's hint depends on `noKnotsInView`, which follows the knots shown, and has a different length in German.

## Goals / Non-Goals

**Goals:**
- No blinking of knots and hint at the knot zoom, in any language.
- Rotating, folding and unfolding keep what was in view, as now.

**Non-Goals:**
- Changing how the panel's height or the map's padding is laid out.
- iOS (its map does not get another size with the sheet).

## Decisions

### The view is kept only when the map's width changes
The layout listener calls `keepView` only when the width differs (and the old size was known). Rotating, folding and unfolding always change the width; the sheet's peek height and the keyboard change only the height. On a height-only change MapLibre keeps the camera's center and zoom.
- A height-only change still fits the kept part while a width change settles (the 1.5 s of `resizing`), without making that window longer (`heightSettles`): after a rotation the panel comes to rest at its new height only after the width changed, and without that last fit the view came back zoomed out on the emulator. The loop cannot run on, as only a width change opens the window.
- `cameraStopped` compares the width only: a height-only change from the panel must not stop the kept part from following the user's moves.
- **Alternative: the map without the scaffold's bottom padding**, so the sheet lies over a map of constant size. The map's buttons, the attribution, the notes on the panel's edge and the following above the panel are all placed against the map's bottom today; too much to move for a fix before a release.
- **Alternative: a hint of fixed height** (room for two lines always). It would hide the cause, not remove it: any other height change of the summary (a ferry, a larger font) would still refit.
- **Alternative: no fit while the zoom sits at the knot zoom.** Brittle: a fit near any other threshold (places, labels) could loop the same way.

### Checked by hand
The loop needs the real layout, the style and the language; a unit test of the listener would only restate the condition. The scenario goes into `checked-by-hand.md` with the emulator reproduction: German app language, data cleared, portrait, eight screenshots in a row show the same knots and hint.

## Risks / Trade-offs

- **[A knot at the map's edge]** → On a height-only change the map's top and bottom edges move by half the change each, so a knot right at the edge can come into view or go out of it, and with it the hint, which could loop the same way. Needs a knot within a few pixels of the edge and no other knot in view; not seen. Accepted; a fix would be to count only the part not covered by the panel.
- **[A real height-only resize]** → e.g. a split screen made taller or shorter. The map then keeps its center and zoom instead of fitting the kept part; nothing important leaves the view.
