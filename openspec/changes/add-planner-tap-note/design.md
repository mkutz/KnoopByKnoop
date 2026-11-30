## Context

The core already holds the note's logic: `TapOptions.of(before, after, knot)` gives what the knot became and the three `TapChoice`s, each with the route it leads to and a `KnotPreview` for its badges. `TapOptions.chosen` gives the note after a choice. Both apps build their notes from it.

In the planner, `Planner.click` turns a click on a knot into `edit(current.tap(knot))`. `Planner.add(offer)` adds a spot or place with `edit(current.placed(point))`. `PlannerPage` renders the panel as a list of sections, with the place card (`cardOf`) first. Badges are drawn to canvases by `Badges.kt`, and the panel already has an `aria-live="polite"` region.

## Goals / Non-Goals

**Goals:**
- The apps' note, from the same core logic, so the same click on the same route offers the same choices in the planner and in the apps.

**Non-Goals:**
- A new look: the note follows the planner's panel style, as the place card does.

## Decisions

**State in `Planner`, rendering in `PlannerPage`.** `Planner` keeps `note: TapOptions?` beside `session`. Its edits (`click` on a knot, `add`) set it from `TapOptions.of(before, after, knot)`. `choose(choice)` makes the choice's session an edit and replaces the note with `note.chosen(choice)`. `undo`, `clear`, opening a route and switching networks set it to `null`. The tests drive all of this on Node, without a browser, as the existing `PlannerTest`s do.
- *Alternative: keep the note only in `PlannerPage`.* That's not testable without a DOM. Rejected.

**Timing in `PlannerPage`.** A 6 s timer starts on each new note or choice. When it runs out while the note has `:hover` or `:focus-within`, it waits for `mouseleave`/`focusout` and starts 6 s again. The timer is not part of `Planner`, which has no clock. The scenario "Note stays while used" is checked by hand.
- *Alternative: never close it by itself on the web.* The panel would collect stale notes over a long planning session. Rejected.

**Place: on the map, beside the clicked knot.** The note opens as a MapLibre popup at the knot, spot or place that was added, where the visitor is looking and pointing, and moves with the map. The panel was tried first (2026-11-30); the maintainer found it too far from the click. The popup has no close button and no tip of its own, doesn't close on a map click or move by itself (the planner decides that), and doesn't take the focus. The note and the place card never show together: a click on the map closes the note, and a card opening closes the note.

**Focus.** Showing the note doesn't move the focus, so clicking on with the mouse stays undisturbed; keyboard users reach it after the panel, in the map. The line goes to an `aria-live` region kept outside the popup. After a choice the popup's content is replaced, and the focus is put back on the chosen button, as "Panel keeps the focus" does in the panel.

**Texts.** New keys in `planner.properties` per language, worded like the apps' `tap_note_*` strings ("{0} added as a stop", "Added as the end", …), with the buttons' labels "Start", "Stop" and "End". The page check that fails on missing keys covers all four languages.

## Risks / Trade-offs

- [The note covers part of the map next to the knot] → it is small, goes after 6 s, and the next click on the map closes it. The maintainer judges it in the hand check.
- [The 6 s timer and hover/focus don't run in the Node tests] → the hand check in `openspec/checked-by-hand.md`.
