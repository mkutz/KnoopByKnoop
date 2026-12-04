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

**Stop on the map on iOS too.** With Stop at the end of the iOS header, the knot sat left of the middle and the sign plate barely fit beside Stop (the maintainer on the iPhone, 2026-12-04). Corner and row mockups did not convince; the maintainer likes Android's Stop over the map. So on iOS, while navigating, Stop is a round, filled red button of Navigate's size at the foot of the map's button column, on the sheet's edge, and the header has the whole width. Navigate moved there too, so the two sit in the same place as on Android (the maintainer, for symmetry). This makes Navigate and Stop an exception to "iOS actions stay in the sheet"; the other actions stay in it.
- *Alternatives (mockups):* a small Stop in the sheet's corner at the grabber's height; a wide Stop row below the strip, as Apple Maps ends a route.

**The tap note below its knot.** The note after a tap sat full width right above the panel, where Navigate now is on iOS; Android lifted its floating button above it. The maintainer wanted the note closer to the tapped knot anyway. So in both apps it shows below the knot like the place card, following it while the map moves, and both cards keep left of the map's buttons.

**Room for the plate kept from afar.** The right side keeps the room of the arrow and the plate also while far, invisible, and the knot moves left of the middle only where the row is too narrow for that room. As the room is the same far and close, the knot stays in one place.

**A layout of three parts.** A small custom layout on each platform places the knot, then the distance ending left of it and the right side starting right of it (Compose: `SubcomposeLayout`; SwiftUI: a `Layout` inside `ViewThatFits`). Equal-width boxes would not let the knot move left when the plate needs room. Distances are at most 6 characters ("950 m", "9.9 km", "120 km"), with digits of equal width so the countdown doesn't wobble.

**One badge size.** The next knot uses today's far size in both states. Close by, the sign plate stays the most prominent element because of its plate and size.

**Large text sizes.** Where the left slot is too narrow for the distance, the existing fallback applies: the badges in the row, distance and time in a line below. The badge stays centred where the row fits.

## Risks / Trade-offs

- [The knot after next no longer warns from afar which way to go at the next knot] → The reminder at 200 m names it, as does the strip with its badge.
- [The estimate is off at the start of a ride, before 2 km of pace] → Marked "≈" and smaller. It is the same assumption as the ferry estimate.
- [The in-app header and the lock screen now differ] → Accepted for now. The lock screen could follow in its own change once the header has been ridden.
