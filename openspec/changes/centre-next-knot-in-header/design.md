# Design

## Context

The core builds the header as `HeaderRow` (`Header.kt`, built in `Navigation.kt`): `Close`, `Far` and `End` carry the badges, the distance as a rounded string and the screen-reader text. Both apps draw it in their own `HeaderRowView`, with Stop to its right in the panel. The Android notification (`NavigationService.kt`) and the iOS Live Activity (`HeaderRowState`) build their rows from the same `HeaderRow`, including `Far.follow`. Navigation already keeps a pace for the ferry estimate (`Pace` in `Navigation.kt`), and `RouteProgress.formatDuration` rounds durations as "Rounded times and distances" asks.

## Goals / Non-Goals

**Goals:**
- The next knot stays in one place and at one size while the rider rides towards it.
- The time comes from the same pace and rounding as the strip, so both agree.

**Non-Goals:**
- Changing what the notification, the Live Activity or the Dynamic Island show.

## Decisions

**The time in the core.** `Far` and `End` get a `time` string, made with the pace of "Ferry arrival estimate" and `formatDuration`. The apps only draw it. `Close` gets none. The screen-reader texts gain ", about 6 min" in all four languages ("etwa", "ongeveer", "environ").
- *Alternative: the apps compute it.* That would mean two implementations of one estimate.

**`Far.follow` stays in the model.** The notification and the Live Activity keep showing the knot after next, so only the in-app header stops drawing it. The far screen-reader text drops "then 30", since the header no longer shows it.

**The centre is the row's centre, not the sheet's.** Stop sits right of the row. Centred on the sheet, the right side would be about 90 pt wide, too narrow for the arrow and the sign plate (about 115 pt). So the badge is centred in the room left of Stop. It is a little left of the sheet's middle, but it still doesn't move.
- *Alternative: move Stop elsewhere.* Out of scope; Stop's place was settled with the lock screen hold.

**Three equal-width slots.** The left and right slots share the room beside a fixed centre slot, the badge's width. The left slot aligns its content to the right, the right one to the left (Compose: a `Row` with two `weight(1f)` boxes; SwiftUI: two flexible frames around a fixed one). Distances are at most 6 characters ("950 m", "9.9 km", "120 km"), with digits of equal width so the countdown doesn't wobble.

**One badge size.** The next knot uses today's far size in both states. Close by, the sign plate stays the most prominent element because of its plate and size.

**Large text sizes.** Where the left slot is too narrow for the distance, the existing fallback applies: the badges in the row, distance and time in a line below. The badge stays centred where the row fits.

## Risks / Trade-offs

- [The knot after next no longer warns from afar which way to go at the next knot] → The reminder at 200 m names it, as does the strip with its badge.
- [The estimate is off at the start of a ride, before 2 km of pace] → Marked "≈" and smaller. It is the same assumption as the ferry estimate.
- [The in-app header and the lock screen now differ] → Accepted for now. The lock screen could follow in its own change once the header has been ridden.
