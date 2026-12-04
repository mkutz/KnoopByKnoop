## MODIFIED Requirements

### Requirement: Number to follow
While navigating, the panel's header SHALL show what to look for on the signs, as one row of badges, arrows and distances, without words. It SHALL show only what the rider needs for what to do next; the position on the route and the arrival at the end are on the progress strip.

**The next knot's badge** SHALL stand at the horizontal centre of the row, or as far left of it as the arrow and the sign plate need on its right, at the same size far from it and close to it, so it does not move while the rider rides towards it. The distance to it SHALL stand on its left, aligned to the badge, so the badge does not move when the distance gets shorter.

**Farther away**, the row SHALL show the distance as the most prominent element, with the time to the next knot below it, smaller and marked "≈", then the next knot's badge, plain, and nothing on its right.

**Close to the next knot** (from when the rider is reminded of it, see "Reminder before a knot"), the row SHALL show the distance without a time, the next knot's badge, and on its right an arrow and the number to follow there on a sign plate, as the most prominent element.

**The time** SHALL be the distance to the next knot at the rider's pace, as in "Ferry arrival estimate", shown as in "Rounded times and distances".

**The sign plate** marks the number to follow at the knot the rider is close to, the one to look for on that knot's arrow signs. It SHALL be shown only when close: between knots, arrow signs on the way can point in any direction, so a plate's arrow would mislead. It SHALL be a rectangular plate around the badge with the arrow to the right of the number, like the knot's arrow signs: white with a border in the plate colour and the arrow in that colour in the Netherlands, the plate colour with a white arrow elsewhere. Every other badge in the row SHALL be a plain disc.

**When the next knot is the end**, the row SHALL show the distance and the time on the left, the end's badge with its corner symbol in the centre, and no number to follow.

**The distance** SHALL be along the route, or straight to the next knot while it is the first knot of the route.

**The badges** SHALL look like the knot's signs: in the Netherlands, the next knot filled and the number to follow white with a ring, as on the Dutch arrow signs; elsewhere, all filled, in the plate colour of `map-planning` "Route knots stand out". A knot the rider picked as a waypoint SHALL keep its corner symbol.

**Screen readers** SHALL get the row in words.

#### Scenario: Next knot in the middle of the route
- **WHEN** the next knot is 45, 150 m ahead, and the route continues to 12
- **THEN** the header shows "150 m", the plain badge 45 in its centre, an arrow, and 12 on a sign plate with → as the most prominent element, no time, and no words

#### Scenario: Far from the next knot
- **WHEN** the next knot is 83, 1.6 km ahead, the route continues to 30, and the rider's pace is 16 km/h
- **THEN** the header shows "1.6 km" as the most prominent element with "≈ 6 min" smaller below it, then the plain badge 83 in the row's centre, and nothing on its right: no 30 and no sign plate

#### Scenario: Next knot stays in place
- **WHEN** the rider rides towards 83 from 12.4 km to 950 m and on to 150 m before it
- **THEN** the badge 83 stays in the centre of the row at the same size the whole time

#### Scenario: Coming close
- **WHEN** the rider heading to 83 comes within 200 m of it and is reminded "83 ahead, then 30"
- **THEN** the header shows the distance, the plain badge 83 in its centre, an arrow, and 30 on a sign plate as the most prominent element, and the time goes

#### Scenario: Knot right after the last one
- **WHEN** the rider passes 45 and the next knot 12 is 150 m after it
- **THEN** the header shows 12, an arrow and 31 right away

#### Scenario: Next knot is the end
- **WHEN** the next knot is 31, the end of the route, 900 m ahead, at a pace of 18 km/h
- **THEN** the header shows "900 m" with "≈ 3 min" below it, and the badge 31 with the end's corner symbol in its centre, and no knot after it

#### Scenario: Distance off route
- **WHEN** the rider is off route, 1.7 km straight from where they get back onto the route
- **THEN** the header shows the off-route row of "Direction to the route" with "1.7 km", not the number to follow

#### Scenario: Distance to the first knot
- **WHEN** the rider started away from the route 24, 45, 12, 31, came back within 30 m of its course 80 m straight from 24, and 24 is still the next knot
- **THEN** the header shows "80 m", 24, an arrow and 45, and outside the app "80 m to 24", not "0 m"

#### Scenario: Dutch knots in the header
- **WHEN** the rider is close to the Dutch knot 95 with 1 to follow
- **THEN** 95 is a filled dark green disc, and 1 is white with a dark green ring and number on a white sign plate with a dark green border and arrow

#### Scenario: German knots in the header
- **WHEN** the rider is close to 25 in North Rhine-Westphalia with 32 to follow
- **THEN** 25 is a red disc with a white ring and number, and 32 the same on a red sign plate with a white arrow

#### Scenario: Picked knot in the header
- **WHEN** the number to follow is 30, a stop the rider picked
- **THEN** its badge has the stop's corner symbol

#### Scenario: Same layout in every language
- **WHEN** the rider is 1.2 km before 83 with 30 to follow, once with the app in English and once in German
- **THEN** the header looks the same and has the same height

#### Scenario: Far from the next knot with a screen reader
- **WHEN** a screen reader reaches the header while the next knot 83 is 1.6 km ahead at a pace of 16 km/h
- **THEN** it announces "Next 83, 1.6 km, about 6 min"

#### Scenario: Close to the next knot with a screen reader
- **WHEN** a screen reader reaches the header while the rider is 150 m before 45 with 12 to follow
- **THEN** it announces "At 45 follow 12, 150 m"

#### Scenario: End with a screen reader
- **WHEN** a screen reader reaches the header while the end 31 is 900 m ahead at a pace of 18 km/h
- **THEN** it announces "31 is the end, 900 m, about 3 min"

### Requirement: Number to follow at large text sizes
In every app language and at large system text sizes, the header SHALL show its badges, arrows, distances, times and, where the header holds it, Stop completely. The badges SHALL keep their size, like the badges on the map. Where the distance does not fit in the row, it SHALL be shown in a line below it, with the time after it. The next knot's badge SHALL stay in the centre where the row fits. The header SHALL have the same height in every app language at the same text size.

#### Scenario: Number to follow at the largest text size
- **WHEN** the system text size is at its largest and the rider is 150 m before 94 with 41 to follow
- **THEN** the header shows 94, the arrow, 41 and, where the header holds it, Stop completely, and "150 m" completely below them

#### Scenario: Next knot at the largest text size
- **WHEN** the system text size is at its largest and the rider is 467 m before 94 with 41 to follow
- **THEN** the header shows "467 m", "≈ 2 min" and 94 and, where the header holds it, Stop completely, and no 41

#### Scenario: Number to follow at the default text size
- **WHEN** the system text size is the default
- **THEN** the distance and the time stay in the row with the badges

#### Scenario: Off route in German
- **WHEN** the app is in German and the rider is off route, 1.7 km from the route
- **THEN** the header shows the to-the-route symbol, the arrow, "1.7 km" and, where the header holds it, Stop completely, at the same height as in English
