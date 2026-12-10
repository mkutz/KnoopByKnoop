# Design

## Context

**How the zoom works today:**
- **Foci:** `Navigation.mapFocus(fix, guidedWay)` gives a `MapFocus` with a kind:
  - `BASE`;
  - `KNOT`, from the reminder until the knot;
  - `AFTER_KNOT`, 10 s after passing;
  - `TRICKY_SPOT`, from 150 m before until 20 m past;
  - `OFF_ROUTE`.
- **Sizing:** `acrossMeters` is twice the distance from the rider to the farthest focus point, within `closestMeters`/`farthestMeters`.
- **Applying it in the apps** (`NetworkMap.showNavigation`, `NetworkMapView` coordinator): they zoom only when `(kind, key)` changes, and only pan otherwise. Each view is therefore sized at its first fix, and is too wide by the time the rider is close.
- **Off route on Android:** `fitWayBack` fits the rider and the end of the way back on every fix, never closer than the navigation zoom and with no farthest limit. iOS does the same.
- **Tricky stretches:** `trickyStretches` finds two or more turns of 60°+ within 100 m on a leg's course, and `routeTricky` places them along the route. Turns at knots are only measured for the sign plate (`Navigation.turnAt(index)`), with the guided way's classes (`PathRouter` `STRAIGHT_DEGREES` 25, `SLIGHT_DEGREES` 60).

**Measured in the exploration (focus trace over the 14 real rides):**
- knot entries 380–590 m across;
- after-knot zoom-outs 1.2–3 km;
- off-route views of 2–9 km on the Dreesch ride.

## Goals / Non-Goals

**Goals:**
- One reason to zoom in, tricky spots, with knots counting only when the route turns there.
- Turn-backs as tricky spots, as defined in `turn-back-at-bridges` before it was trimmed.
- A close view that tightens while approaching, ending at about 150 m across.
- Tricky spots close together zoom as one.
- No zoom-out after knots.
- An off-route view of at most 1.5 km, keeping the next turn of the guided way in view.

**Non-Goals:**
- **Turn notices:** no change (own change), and no change to the turn-back notice (`turn-back-at-bridges`).
- **Single bends between knots:** not detected, because there is no junction data on the network's courses.
- **Following itself:** no change to how the map follows the rider, the panel offsets or recentering, beyond the zoom they use.

## Decisions

### 1. Tricky spots: three sources, one list along the route

**Approach:** `routeTricky` gets two more sources, and all spots are sorted by `start`:
- **Turn-backs:** `turnBacks(course)` in `TrickyStretches.kt`, with the turn measurement of `trickyStretches`, at least `TURN_BACK_DEGREES = 150.0`, more than 20 m from either end. Each turn-back is a stretch from its turn to its turn, with one turn.
- **Turning knots:** for each knot of the route after the first, a spot when `turnAt(index)` is `LEFT`, `RIGHT`, `SHARP_LEFT`, `SHARP_RIGHT` or `BACK`. It starts and ends at the knot's place, and its points are the knot and 30 m of the course after it.
- **Zigzags:** as today.

**Why `turnAt`:** the sign plate already shows the turn to the rider. Zooming in exactly where the plate shows a real turn keeps the map and the header saying the same thing.

### 2. Tightening while one focus lasts

**In the core:**
- `MapFocus` keeps its points and `closestMeters` (now `TRICKY_CLOSEST_METERS = 150.0`).
- `acrossMeters(rider)` is called on every fix, as now.

**In the apps:** they compute the fitting zoom on every fix while the focus lasts. When it is at least half a zoom level closer than the current `followZoom`, they ease to it, by at most one level, in one even move (half a level, as a whole level would never reach the 150 m floor from a view entered at about 300 m). They never zoom out while one tricky spot's focus lasts (off route, see 5). Otherwise they only pan, as now.

**Room around the view:** iOS fitted the focus into the planner's padding (56 pt left, 112 pt right for the map buttons), so the same view was about half a zoom level wider than on Android. Both apps now leave 48 pt (dp) on each side, below the top controls and above the panel; the rider is in the middle anyway.

**Why steps:**
- **Labels:** "Smooth zoom changes" and the steady labels rule out zooming continuously with every fix, since restarted zoom animations make the labels flicker (`knot-navigation` "Following the rider").
- **Quick enough:** a step is at most every few seconds. From 150 m out the view goes from about 360 m to 150 m in one or two steps.

**Alternative:** size the view for the middle of the approach once. Rejected: it is either too wide at the start or too close (the spot not in view) when entered.

### 3. Spots close together keep one focus

**Approach:** `mapFocus` treats a spot whose `start` is within 100 m after the previous spot's `end` as the same focus:
- the same `key` (the first spot's index);
- points that run on to the later spot's end plus 30 m.

So the apps don't see a change and don't zoom out in between. Because the view only tightens and never widens during one focus, the second spot is fitted by the later steps.

**Check:** a far second spot (up to 100 m after the first) can make the first view wider. At 83, the turn-back and the turning knot 77 m apart give about 2 × (150 + 77 + 30) ≈ 500 m at entry, then about 150 m near the turn-back. The task's focus trace checks this.

### 4. Removing the knot and after-knot foci

**Approach:**
- `MapFocusKind.KNOT` and `AFTER_KNOT` go away, with `KNOT_CLOSEST_METERS`, `KNOT_AFTER_METERS`, `AFTER_KNOT_FARTHEST_METERS` and `AFTER_KNOT_MILLIS`.
- `passedAtMillis` stays if other features use it (the header does).
- The apps' `zoomFor` drops its `AFTER_KNOT` branch.

### 5. Off-route view from the core, capped

**Approach:**
- The `OFF_ROUTE` focus gets `farthestMeters = OFF_ROUTE_FARTHEST_METERS = 1_500.0`.
- Its points are the end of the way to the route, plus the next turn of the guided way when there is one.
- If those don't fit, the view is 1.5 km around the rider. The next turn is then usually in view, since turns are told within 100 m.
- The apps use `zoomFor(focus)` off route too; their own `fitWayBack` is removed, and the panel-rest move off route uses `zoomFor(focus)` as well.
- Off route, the rider can ride away from the route, so the view steps both ways: closer or farther out by the same rule of at least half a level and at most one. On the route it only tightens.

## Risks / Trade-offs

- **Fewer zooms at knots:** riders who liked seeing the knot close up on straight-on knots lose that. Accepted; the badge and plate still show the knot.
- **Many turning knots in town:** every turning knot now zooms, so short legs in town may keep the map zoomed for long. Spots within 100 m continue as one focus, which avoids pumping between them.
- **150 m across** shows little of what comes after the spot. The view returns 20 m after it.
- **Doubtful junctions off route:** these are tricky as before. With the cap, the swings between them shrink from about 4 zoom steps (5–9 km ↔ 300 m) to about 2 (1.5 km ↔ 300 m).
- **Mocked rides are clean:** real GPS noise may trigger steps a little earlier. Steps never widen the view, so that is safe.
