# knot-navigation Specification

## Purpose
Guides the rider along a planned route knot by knot: it tells which number to follow at the next knot, by voice and on the lock screen, so the screen can stay off and the battery lasts.

## Requirements

### Requirement: Start navigation
A complete route SHALL be navigable. Navigation SHALL be started by the user while the app is open, and SHALL begin at the first waypoint of the route: within 30 m of any of the nodes it is tagged on, plus as far as the position may be off, it SHALL begin after it; elsewhere it SHALL lead there, see "Start on the route nearby" for when the app asks first. Standing within 30 m of several consecutive knots at the start of the route, it SHALL begin after the last of them. On the way to the start, the notices SHALL say "To the start" instead of "Off route", the header SHALL show the way as in "Header on the way to the route", and reaching the start SHALL be told as passing a knot. Within 200 m of the start, the first leg's course SHALL count as the way there. It SHALL need location access only while the app is in use, not always.

#### Scenario: Start at the first knot
- **WHEN** the route runs 24, 45, 12, 31 and the rider starts navigation standing at knot 24
- **THEN** navigation begins with 45 as the next knot

#### Scenario: Start at a knot in the middle of the route
- **WHEN** the rider starts navigation standing at knot 12 of the route 24, 45, 12, 31, is asked and starts on the route nearby
- **THEN** the plan starts at 12 and navigation begins with 31 as the next knot

#### Scenario: Start between two knots
- **WHEN** the rider starts navigation on the course of the route between 45 and 12, is asked and starts on the route nearby
- **THEN** navigation begins with 12 as the next knot

#### Scenario: Start at a double knot
- **WHEN** the route runs 45, 46, 12, 46 is 10 m after 45, and the rider starts navigation standing between 45 and 46
- **THEN** navigation begins with 12 as the next knot

#### Scenario: Start with an imprecise position
- **WHEN** the rider starts navigation 50 m from knot 24 of the route 24, 45, 12, 31, with a first position accurate to 30 m
- **THEN** navigation begins with 45 as the next knot, without "To the start"

#### Scenario: Start at another node of a merged knot
- **WHEN** knot 24 of the route 24, 45, 12, 31 is tagged on two nodes 195 m apart, and the rider starts navigation standing at the node that is not the knot's position on the map
- **THEN** navigation begins with 45 as the next knot

#### Scenario: Start away from the route
- **WHEN** the rider starts navigation 2 km away from the course of the route 24, 45, 12, 31 and 3 km from 24
- **THEN** navigation begins with 24, the first knot, as the next knot and says "To the start, 24, 3 km" with its direction

#### Scenario: Incomplete route
- **WHEN** the route has no start, no end, or an unreachable leg
- **THEN** navigation cannot be started

#### Scenario: Location access denied
- **WHEN** the user starts navigation and denies location access
- **THEN** navigation does not start, and the app says that it needs location access to navigate

#### Scenario: Joining the route on the way to the start
- **WHEN** the rider rides to the first knot 06 of the route 06 → 02 → 28, and the way there follows the course of 06 → 02 against the route for 800 m
- **THEN** 06 stays the next knot, and the rider is told neither "Back on route" nor "Wrong direction" nor to turn back

#### Scenario: Following a course on the way to the start
- **WHEN** the rider heads for 24 and follows the course of the leg from 45 to 12 in the route's direction for 300 m
- **THEN** 24 stays the next knot

#### Scenario: Reaching the start
- **WHEN** the rider on the way to 24 comes within 30 m of it
- **THEN** the app says "Next 45, then 12", as when passing a knot, not "Back on route"

#### Scenario: On the course close to the first knot
- **WHEN** the rider heads for 24 and comes within 30 m of the course of the leg from 24 to 45, 80 m from 24
- **THEN** the rider is on the way to 24 along its course, with 24 still the next knot

#### Scenario: Start away from the route without courses
- **WHEN** the network's courses are not installed and the rider starts navigation nearest to route knot 45, 2 km from 24, without being asked
- **THEN** navigation begins with 24 as the next knot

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

### Requirement: Passing a knot
A knot SHALL count as passed when the rider comes within 30 m of it, of any of the nodes it is tagged on. With the network's courses, while on route, the next knot SHALL count as passed only once the rider has also come along the course of the leg to it, or of one of its signposts, to within 30 m of the course's end, where that end is at the node they came near; the place along the course SHALL be followed as the rider rides, so being near the knot on a bridge or ramp above or beside it does not count. Passing the next knot SHALL make the knot after it the next knot and SHALL be announced with the next two knots, e.g. "Next 12, then 31". When the rider comes within 30 m of several consecutive knots of the route at once, all of them SHALL count as passed, and one announcement SHALL name the knot after the last of them.

#### Scenario: Passing the next knot
- **WHEN** the rider heading to 45 on the route 24, 45, 12, 31 comes within 30 m of 45
- **THEN** 12 becomes the next knot and the app says "Next 12, then 31"

#### Scenario: Riding close to a knot without passing it
- **WHEN** the rider passes 80 m away from the next knot on a parallel road
- **THEN** the knot does not count as passed

#### Scenario: Round trip
- **WHEN** the route is a round trip 24, 45, 12, 24 and the rider starts navigation at 24
- **THEN** 45 is the next knot, and reaching 24 again only counts as arriving after 45 and 12 were passed

#### Scenario: Passing a double knot
- **WHEN** the rider heading to 45 on the route 24, 45, 46, 12, with 46 10 m after 45, comes within 30 m of both 45 and 46 at once
- **THEN** both count as passed, 12 becomes the next knot, and the app says "Next 12" once, without a notice for 46

#### Scenario: Riding on after a double knot
- **WHEN** the rider passed the double knot 45, 46 and rides on towards 12
- **THEN** the distance to 12 counts down and the rider's place on the progress strip moves on

#### Scenario: Passing a merged knot at its other node
- **WHEN** knot 45 of the route 24, 45, 12, 31 is tagged on two nodes 195 m apart, and the rider heading to 45 comes within 30 m of the node that is not the knot's position on the map
- **THEN** 12 becomes the next knot and the app says "Next 12, then 31"

#### Scenario: Passing a merged knot that is not on the route
- **WHEN** knot 77, not on the route, is tagged on two nodes, and the rider heading to 45 comes within 30 m of the node that is not 77's position on the map
- **THEN** the app says "Off route, next 45" with the distance and direction to 45

#### Scenario: On the bridge above the knot
- **WHEN** the rider heading to 83 rides over a bridge that passes within 20 m of 83, and the course goes on over the bridge and down a ramp to 83
- **THEN** 83 does not count as passed on the bridge, and counts as passed when they come down the ramp to it, with "Next 15" then

#### Scenario: Passing on the course
- **WHEN** the rider heading to 45 follows the course of the leg and comes within 30 m of 45
- **THEN** 45 counts as passed as before

#### Scenario: Passing off route
- **WHEN** the rider is off route and comes within 30 m of the next knot 45 by another way
- **THEN** 45 counts as passed, as it is not on the course that is followed

### Requirement: Reminder before a knot
When the rider comes within 200 m of the next knot, the app SHALL remind them of the number to follow there, e.g. "45 ahead, then 12". The reminder SHALL be given once per knot.

#### Scenario: Approaching the next knot
- **WHEN** the rider heading to 45, with 12 after it, comes within 200 m of 45
- **THEN** the app says "45 ahead, then 12" once

#### Scenario: Knots close together
- **WHEN** the next knot is less than 200 m after the knot just passed
- **THEN** the app does not give a separate reminder for it, because the announcement on passing already named it

### Requirement: Skipping ahead
When the rider passes a later knot of the route than the next knot, navigation SHALL continue from that knot, as if the knots before it were passed. Before the start of the route is reached, passing a later knot SHALL NOT skip ahead.

#### Scenario: Shortcut
- **WHEN** the rider heading to 45 on the route 24, 45, 12, 31 passes 12 without passing 45
- **THEN** 31 becomes the next knot and the app says "Next 31"

#### Scenario: Passing a later knot on the way to the start
- **WHEN** the rider heading for the first knot 24 of the route 24, 45, 12, 31 passes 12
- **THEN** 24 stays the next knot and the app says nothing about 12

### Requirement: Skipping ahead on the next leg
With the network's courses, a rider who has ridden at least 50 m along the course of the leg after the next knot, in the route's direction, within 30 m of it and away from the current leg's course, SHALL be asked whether to skip the next knot, also when off route, see "Question before skipping". Only the meters ridden SHALL count: where the place along the next leg's course jumps much further than the rider moved, the 50 m SHALL start anew from there. Before the start of the route is reached, this SHALL NOT apply.

#### Scenario: Joining the next leg
- **WHEN** the rider heading to 80 on the route 81, 80, 79, 01 comes onto the course of 80 → 79 without passing 80, rides 50 m along it towards 79, and doesn't answer the question
- **THEN** the app asks "Skip 80?", and 10 s later 79 becomes the next knot and the app says "Next 79, then 01"

#### Scenario: Joining the next leg from off route
- **WHEN** the rider heading to 80 is off route, comes back within 30 m of the course of 80 → 79, rides 50 m along it towards 79, and doesn't answer the question
- **THEN** the app asks "Skip 80?", and 10 s later 79 becomes the next knot and the app says "Next 79, then 01", without "Back on route, next 80"

#### Scenario: Shortly on the next leg
- **WHEN** the rider heading to 80 crosses the course of 80 → 79, or rides 30 m along it and leaves it again, without passing 80
- **THEN** 80 stays the next knot and the app doesn't ask

#### Scenario: On the next leg the other way
- **WHEN** the route goes 02 → 01 → 02 on the same road, and the rider heading to 01 rides along the road towards 01
- **THEN** 01 stays the next knot until they pass it, as the leg 01 → 02 runs the other way

#### Scenario: Not before the start
- **WHEN** the rider heading for the first knot 24 of the route 24, 45, 12 rides 50 m along the course of 24 → 45 without passing 24
- **THEN** 24 stays the next knot and the app doesn't ask, as "Start on the route nearby" and the way to the start decide there

#### Scenario: Jumping along the next leg
- **WHEN** the course of the leg after 80 passes close to itself, and between two positions a few meters apart the nearest place on it jumps from 32 m to 326 m along it
- **THEN** the app doesn't ask until the rider has ridden 50 m along the course from there

### Requirement: Question before skipping
When the rider may have skipped the next knot on the next leg's course, the app SHALL ask whether to skip it, on the screen with the choices to skip or keep it, and spoken. Without an answer it SHALL skip 10 s after asking. Coming back to the current leg's course, or passing a knot, first SHALL end the question without skipping. A kept knot SHALL NOT be asked about again until passed.

#### Scenario: Skipping without an answer
- **WHEN** the app has asked "Skip 80?" and the rider doesn't answer while riding on along the course of 80 → 79
- **THEN** 10 s after asking, 79 becomes the next knot with the usual notice, e.g. "Next 79, then 01", or "Stop 80 skipped. Next 79, then 01" where 80 is a stop

#### Scenario: Choosing to skip
- **WHEN** the app has asked "Skip 80?" and the rider chooses "Skip"
- **THEN** 79 becomes the next knot at once, with the usual notice

#### Scenario: Choosing to keep the knot
- **WHEN** the app has asked "Skip 80?" and the rider chooses "Keep 80", then rides on along the course of 80 → 79
- **THEN** 80 stays the next knot, and the app doesn't ask about 80 again until it is passed

#### Scenario: Back on the current leg before the answer
- **WHEN** the app has asked "Skip 80?" and, before the 10 s are up, the rider's position comes back within 30 m of the course of 81 → 80
- **THEN** the question goes away, and 80 stays the next knot

#### Scenario: Drifting beside a parallel next leg
- **WHEN** at 02 in the Netherlands on the route 51, 02, 07, the rider's positions drift 32 m off the course of 51 → 02 onto the parallel course of 02 → 07 for 50 m, the app asks "Skip 02?", and the rider chooses "Keep 02"
- **THEN** 02 stays the next knot, and the rider gets no "Wrong direction" while riding on to 02 as planned

#### Scenario: Question in the app's language
- **WHEN** the app is in German, Dutch or French and asks about 80
- **THEN** the question is "80 auslassen?", "80 overslaan?" or "Sauter le 80 ?", with the choices in the same language

#### Scenario: Question on the screen
- **WHEN** the app asks about 80 while the navigation screen is shown, on Android or iOS
- **THEN** the screen shows the question with "Skip" and "Keep 80" in the platform's own style, without covering the number to follow, and it goes away when the question ends

### Requirement: Skipped stops told
When a stop of the route is skipped, by passing a later knot or on the next leg's course, the notice for the knot after it SHALL start by saying that the stop was skipped, naming its number where it is a knot.

#### Scenario: Skipping a stop
- **WHEN** 80 is a stop of the route 81, 80, 79, 01, and the rider skips it by joining the course of 80 → 79, or by passing 79 without passing 80
- **THEN** the app says "Stop 80 skipped. Next 79, then 01", or "Stop 80 skipped. Next 01" after passing 79

#### Scenario: Skipping a stop at a route point
- **WHEN** the stop is a route point between 81 and 79, and the rider skips it by joining the course from it to 79
- **THEN** the app says "Stop skipped. Next 79, then 01"

#### Scenario: Skipped stop in the app's language
- **WHEN** the app is in German, Dutch or French and the rider skips the stop 80
- **THEN** the app says "Zwischenstopp 80 ausgelassen.", "Tussenstop 80 overgeslagen." or "Étape 80 sautée." before the usual notice

### Requirement: Off route
The rider SHALL be told they are off route when they pass a knot that is not on the route, or are more than 100 m away from the course of the route. They SHALL be back on route only when they pass a knot of the route or come within 30 m of the course, so a path running alongside the route does not count as the route. The notice SHALL name the next knot and the straight distance and compass direction to it, e.g. "Off route, next 45, 1.7 km to the north-east". While off route without a guided way, a guidance notice SHALL repeat the distance and direction when the rider got 500 m closer to the knot or its direction changed by more than 45° since the last notice. On a guided way, the turn notices SHALL replace these guidance notices. The planned route SHALL NOT change.

#### Scenario: Passing a knot that is not on the route
- **WHEN** the rider heading to 45 passes knot 77, which is not on the route
- **THEN** the app says "Off route, next 45" with the distance and direction to 45

#### Scenario: Wrong turn between knots
- **WHEN** the rider heading to 45 leaves the course of the route and is more than 100 m away from it, with 45 1.7 km to the north-east
- **THEN** the app says "Off route, next 45, 1.7 km to the north-east"

#### Scenario: Back on route
- **WHEN** the rider who is off route comes back within 30 m of the course, or passes a knot of the route
- **THEN** the app says they are back on route and names the next knot

#### Scenario: Parallel path
- **WHEN** the rider who is off route rides on a path 60 m beside the course
- **THEN** they are still off route, and the app does not say they are back on route

#### Scenario: Without geometry
- **WHEN** the network's courses are not installed
- **THEN** off route is only detected by passing a knot that is not on the route

#### Scenario: Off route is announced once
- **WHEN** the rider stays off route for several minutes
- **THEN** the app says "Off route" once, not repeatedly, and only the guidance or turn notices follow

#### Scenario: Getting closer
- **WHEN** the rider is off route without a guided way and got 500 m closer to 45 since the last notice, now 1.2 km to the north
- **THEN** the app says "Next 45, 1.2 km to the north"

#### Scenario: Direction changes
- **WHEN** the rider is off route without a guided way and the direction to 45 changed from north-east to south-east
- **THEN** the app says the distance and the new direction, e.g. "Next 45, 1.4 km to the south-east"

#### Scenario: Riding around without getting closer
- **WHEN** the rider is off route without a guided way, neither 500 m closer nor in a direction more than 45° off since the last notice
- **THEN** the app says nothing

#### Scenario: No guidance notices on a guided way
- **WHEN** the rider is on a guided way and got 500 m closer to 45
- **THEN** the app gives no distance and direction notice, only the turn notices

### Requirement: Spoken notices
Every notice SHALL be spoken in English, also with the screen off and while other apps are in use. Knot numbers SHALL be spoken as numbers, so "08" is spoken as "eight". Other audio SHALL be lowered while a notice is spoken and restored after it. Each notice SHALL start after a moment of silence of about 300 ms, so Bluetooth hearing aids, earbuds and car systems that wake up with the sound do not cut off its first words.

#### Scenario: Screen off
- **WHEN** the rider passes a knot while the screen is off
- **THEN** the notice is spoken

#### Scenario: Number with a leading zero
- **WHEN** the next knot is 08
- **THEN** it is spoken as "eight"

#### Scenario: Music playing
- **WHEN** a notice is spoken while music plays
- **THEN** the music is lowered while the notice is spoken and plays on at its volume afterwards

#### Scenario: Over Bluetooth hearing aids
- **WHEN** the rider hears the notices through Bluetooth hearing aids or earbuds that were silent before
- **THEN** they hear the whole notice, "In 200 m turn right" and not only "right"

### Requirement: Navigation with the screen off
Navigation SHALL keep running with the screen off and while other apps are in use. While navigating, the app SHALL show outside the app what its header shows (see "Number to follow", "Direction to the route", "Header on the way to the route"), without words, in the same way in every app language, renewed about every 100 m of the route and with every change of state, with a button to stop. Showing them SHALL NOT need more location fixes than navigating does.

**On iOS**, a Live Activity on the lock screen and in the expanded Dynamic Island SHALL show:
- the header's row
- a bar along the route with the rider's place, marks for stops and ferries, and the end arrival at its end

Off route and riding the wrong way, its card SHALL take the opposite of its usual appearance, light on a dark lock screen and dark on a light one.

**The Dynamic Island** has room for little, so it SHALL show one element: the number to follow on its plate when close, the next knot when far, the light tile with the arrow off route or riding the wrong way, and the plain arrow on the way to the route. The compact island SHALL show that element on the leading side and the distance on the trailing side, made smaller rather than cut off; the minimal island the element alone. In the compact and the minimal island, a badge SHALL show without the corner symbol of the start, a stop or the end; the expanded island and the lock screen keep it. The compact island's distance SHALL be large and bold, with digits of equal width, so the island keeps its width while the distance counts down.

**On Android**, an ongoing notification SHALL show:
- a title of numbers, arrow characters (↑ ↗ → ↘ ↓ ↙ ← ↖ for directions, → between a knot and the number to follow, › before the knot after) and distances
- a second line with the end arrival after ■
- a large icon with the knot to look for as its badge or plate, or the to-the-route symbol: on a dark disc off route, on a light one on the way to the route

From Android 16 it SHALL be a Live Update with the route's progress and a status chip of at most 7 characters. Off route and on the way to the route, the chip's icon SHALL be the to-the-route symbol.

#### Scenario: Far from the next knot in German
- **WHEN** the app is in German, the rider is far from 29 with 25 to follow, and the system's text is larger than its default
- **THEN** the notification's title shows "29 · 1.4 km › 25" completely, as in English

#### Scenario: Lock screen
- **WHEN** the rider is navigating, close to 45 with 12 to follow, and looks at the lock screen
- **THEN** the Live Activity shows 45 with "150 m", →, and 12 on its sign plate, and the bar with "19:05" at its end, and no words

#### Scenario: Far from the next knot outside the app
- **WHEN** the rider is 1.4 km from 29 with 25 to follow, and looks at the lock screen
- **THEN** it shows "29 · 1.4 km › 25" and "■ 15:25" on Android, and on iOS the badge 29, "1.4 km", › and a smaller badge 25, with the bar ending in "15:25"

#### Scenario: Dynamic Island
- **WHEN** the rider is navigating on an iPhone with a Dynamic Island, close to 45 with 12 to follow, and uses another app
- **THEN** the compact Dynamic Island shows 12 on its plate and "150 m", and nothing is cut off

#### Scenario: Stop next in the Dynamic Island
- **WHEN** the rider uses another app while navigating, far from 71, which is the end of the route, 4.0 km away
- **THEN** the compact island shows 71 without the end's corner symbol and "4.0 km", and the minimal island 71 without it, and nothing is cut off

#### Scenario: Corner symbols in the expanded island
- **WHEN** the same rider long-presses the island, or looks at the lock screen
- **THEN** the badge 71 shows with the end's corner symbol, as in the app

#### Scenario: Distance counting down in the Dynamic Island
- **WHEN** the rider uses another app while navigating towards 45, and the distance counts down from "180 m" to "110 m"
- **THEN** the compact island's distance is about as large as the badge, readable at a glance, and the island keeps its width

#### Scenario: Dynamic Island with room for one number
- **WHEN** the Dynamic Island is shared, e.g. with a screen recording, so it has room for one element
- **THEN** it shows the number to follow on its plate when close, the next knot when far

#### Scenario: Dynamic Island shared with another app
- **WHEN** the rider listens to a podcast while navigating, far from 28 with 27 after it, 2.3 km away
- **THEN** the island shows 28 and "2.3 km" in full, without cut badges or "…"

#### Scenario: Off route outside the app
- **WHEN** the rider is off route, 1.7 km from the route to the front left, with 02 next, on a path of the network, and looks at the lock screen
- **THEN** the iPhone's card has the opposite appearance and shows the to-the-route symbol, the arrow, "1.7 km" and › 02, and Android shows "↖ 1.7 km › 02" with the to-the-route symbol on a dark disc as the large icon

#### Scenario: Off route in the Dynamic Island
- **WHEN** the same rider uses another app on an iPhone with a Dynamic Island
- **THEN** the compact island shows the arrow on a light tile and "1.7 km", and the minimal island the light tile with the arrow

#### Scenario: On the way to the route outside the app
- **WHEN** the rider started navigating at home, 800 m from the route to the right, and looks at the lock screen
- **THEN** the iPhone's card keeps its usual appearance with the to-the-route symbol, the arrow and "800 m", and Android shows "→ 800 m" with the to-the-route symbol on a light disc

#### Scenario: Stop from the lock screen
- **WHEN** the rider taps Stop in the notification or the Live Activity
- **THEN** navigation stops, and the notification or Live Activity goes away

#### Scenario: Progress outside the app
- **WHEN** the rider passes a knot with the screen off, and the next knot 45 is 800 m ahead with 12 to follow and the end is reached around 19:05 at their pace
- **THEN** the notification or Live Activity shows 45, "800 m", › 12 and "19:05"

#### Scenario: Distance on the way
- **WHEN** the rider has ridden 100 m further towards 45 since the line was last renewed
- **THEN** the notification or Live Activity shows the new distance and the arrival at their current pace, without the rider passing a knot and without more location fixes

#### Scenario: Live Update
- **WHEN** the rider is navigating on Android 16 or newer
- **THEN** the notification shows a bar along the route with their place, stops as points in their plate colour and a ferry they may miss as a dark point, the knot to look for as a large badge, and a chip in the status bar: "→12" when close to 45 with 12 to follow, "83" when far from 83

#### Scenario: Chip off route
- **WHEN** the rider is off route, 1.7 km from the route to the front left, on Android 16
- **THEN** the chip shows the to-the-route symbol and "↖1.7 km"

#### Scenario: Progress bar in the Live Activity
- **WHEN** the rider is navigating on an iPhone and looks at the lock screen, or at the expanded Dynamic Island
- **THEN** the Live Activity shows a bar along the route with their place and marks for stops and ferries, and the end, renewed with the distance, with the markers at both ends of the bar complete

#### Scenario: Live Activity in light and dark mode
- **WHEN** the rider navigates on an iPhone and the system is in light or in dark mode
- **THEN** the Live Activity's card on the lock screen is light or dark with it, opposite while off route or riding the wrong way, with all its content readable, and follows a change of the mode with a later position

#### Scenario: Live Update turned off
- **WHEN** the rider has turned off Live Updates for the app, or the phone has Android 16 without its QPR2 update
- **THEN** the notification still shows the title, the end arrival and the bar, without the chip

#### Scenario: Older Android
- **WHEN** the rider is navigating on an Android version before 16
- **THEN** the notification shows the same title and end arrival, and the knot to look for as a large badge

### Requirement: Position on the map
While navigating with the app open, the map SHALL show the rider's position, the route and the next knot, so the rider can decide how to get back to the route.

#### Scenario: Looking at the map
- **WHEN** the rider opens the app while navigating
- **THEN** the map shows their position, the route and the next knot highlighted

#### Scenario: Off route on the map
- **WHEN** the rider is off route and opens the app
- **THEN** the map shows their position together with the route, so they see where it is

### Requirement: Route is fixed while navigating
While navigating, the route SHALL NOT be changed. Changing it SHALL require stopping navigation first.

#### Scenario: Tapping a knot while navigating
- **WHEN** the rider taps a knot on the map while navigating
- **THEN** the route stays unchanged

#### Scenario: Switching the network while navigating
- **WHEN** the rider is navigating
- **THEN** the switch between cycling and hiking is not shown, and it is back after navigation ends

### Requirement: Arriving and stopping
Passing the last knot of the route SHALL be announced with "You've arrived" and SHALL end navigation. The user SHALL be able to stop navigation at any time in the app. The app SHALL use the location only while navigating, and once when the user asks for their position on the map, see `map-planning` "Show my position", so the system's location indicator shows only then; ending navigation SHALL stop using it. On iOS, closing the app while navigating SHALL end navigation.

#### Scenario: Arriving
- **WHEN** the rider passes 31, the end of the route
- **THEN** the app says "You've arrived", navigation ends, and the notification or Live Activity goes away

#### Scenario: Stopping in the app
- **WHEN** the rider taps Stop in the app while navigating
- **THEN** navigation ends and the planned route is still there

#### Scenario: No location use after navigation
- **WHEN** navigation ended by arriving, by Stop, or because the app was closed or ended while navigating, and the app is started again or left in the background
- **THEN** the app does not use the location until the user asks for their position, and the system shows no location indicator for it

#### Scenario: Closing the app while navigating
- **WHEN** the rider closes the app on iOS while navigating, by swiping it away in the app switcher
- **THEN** navigation ends, the location indicator and the Live Activity go away right then, and the planned route is still there at the next start

### Requirement: Battery use while navigating
Navigating with the screen off SHALL use at most 5 % of the battery per hour, measured on a real ride on the reference devices named in the design.

#### Scenario: One hour with the screen off
- **WHEN** the rider navigates a route for one hour with the screen off
- **THEN** the battery level drops by at most 5 percentage points

### Requirement: Following the rider
While navigating with the app open, the map SHALL follow the rider, keeping their position in view as they ride, until the user moves or zooms the map. Then the map SHALL stay where the user put it and a recenter button SHALL appear, which brings the map back to the rider at the zoom for what lies ahead (see "Zoom while following") and follows them again. The map SHALL NOT return to the rider on its own. While following, on the route and off it, the base map's labels and icons SHALL stay steady. While following in portrait, the rider and what the map shows with them SHALL be in the part of the map the panel leaves free, between the controls at the top and the panel, whatever height the rider dragged the panel to; when the panel comes to rest at another height, the map SHALL move once, evenly, to keep them there.

#### Scenario: Riding with the map following
- **WHEN** the rider rides along the route and has not touched the map since navigation started
- **THEN** the map moves with them, and their position stays in view

#### Scenario: Looking around
- **WHEN** the rider drags or zooms the map while navigating
- **THEN** the map stops following and stays where they put it, and the recenter button appears

#### Scenario: Recentering
- **WHEN** the rider taps the recenter button
- **THEN** the map moves to their position at the zoom for what lies ahead, follows them again, and the button disappears

#### Scenario: Recentering near a knot
- **WHEN** the rider moved the map away and taps the recenter button 100 m before a knot where the route turns left
- **THEN** the map moves to their position zoomed in on the knot, as described in "Zoom at a tricky spot"

#### Scenario: No automatic return
- **WHEN** the rider moved the map and does not touch it for several minutes while riding on
- **THEN** the map stays where they put it, and the recenter button stays

#### Scenario: No automatic zoom after looking around
- **WHEN** the rider zoomed the map by hand and then rides up to a knot where the route turns
- **THEN** the map keeps the zoom they chose and doesn't zoom in on the knot

#### Scenario: Off route while following
- **WHEN** the rider leaves the route while the map follows them
- **THEN** the map shows their position and the end of the line to the route together, as described in "Way to the route on the map"

#### Scenario: Steady base map while following
- **WHEN** the map follows the rider past a supermarket and a parking with their icons on the base map
- **THEN** the icons and street names stay shown while they are in view, without disappearing and reappearing with every position

#### Scenario: Steady base map off route
- **WHEN** the map follows a rider who is off route or on the way to the first knot, showing them and the end of the line
- **THEN** the icons and street names stay shown while they are in view, as while following along the route

#### Scenario: Panel dragged up while following
- **WHEN** the map follows the rider and they drag the panel up to half the screen in portrait
- **THEN** once the panel rests, the map moves so their position is in the middle of the map above the panel, and it stays there as they ride on

#### Scenario: Panel dragged down again
- **WHEN** the panel is at half the screen while following and the rider drags it down to the height of the number to follow and the strip
- **THEN** the map moves so their position is in the middle of the map above the lower panel

#### Scenario: Next knot above a high panel
- **WHEN** the panel is at half the screen while following and the rider comes within 150 m of a knot where the route turns
- **THEN** the map shows the rider and the knot together above the panel, as described in "Zoom at a tricky spot"

#### Scenario: Off route above a high panel
- **WHEN** the panel is at half the screen while the rider is off route and the map follows them
- **THEN** the rider and the end of the line to the route are both above the panel

#### Scenario: Panel dragged after looking around
- **WHEN** the rider moved the map by hand and then drags the panel up
- **THEN** the map stays where they put it

### Requirement: Riding direction on the map
While navigating, the rider's position SHALL be shown as an arrow pointing in the direction they are riding, taken from their most recent movement on the ridden track, not from the compass, while the map stays north-up. When the rider has not moved recently, the position SHALL be shown as a dot without a direction. The arrow SHALL be about 44 points long and the dot about 30 points across with its outline, so the position stands out at a glance.

#### Scenario: Riding
- **WHEN** the rider has ridden east for the last 20 m
- **THEN** their position is an arrow pointing east, and north is still up on the map

#### Scenario: Standing still
- **WHEN** the rider stops at a traffic light and has not moved 5 m for more than 10 s
- **THEN** their position is a dot without a direction

#### Scenario: Seeing the position at a glance
- **WHEN** the rider glances at the phone on the handlebar while navigating
- **THEN** their arrow is about 44 points long, larger than a knot's badge, and stands out from the route and the knots

### Requirement: Ridden track
While navigating, the map SHALL show the track the rider has ridden since navigation started, as a line distinguishable from the planned route, drawn on top of it and narrower than it, so the ridden part of the route shows and the route stays visible at its edges, made from the location fixes navigation already uses. Fixes too inaccurate to place the rider SHALL NOT be part of the track. A fix SHALL be part of the track only when it is farther from the track's last point than the inaccuracies of both together, and at least 5 m. A fix that would mean riding faster than 15 m/s on a cycling route, or 4 m/s on a hiking route, since the track's last point SHALL NOT be part of the track, and a point the next fix comes straight back from SHALL be taken out of it. The track SHALL exist only while navigating.

#### Scenario: Detour
- **WHEN** the rider leaves the route for a detour and comes back to it
- **THEN** the map shows the detour as part of the ridden track, next to the planned route

#### Scenario: Inaccurate fix
- **WHEN** a fix is less accurate than 50 m
- **THEN** it is not added to the ridden track

#### Scenario: Navigation ends
- **WHEN** navigation ends by Stop or by arriving
- **THEN** the ridden track is gone from the map

#### Scenario: Screen off
- **WHEN** the rider navigates with the screen off and opens the app again
- **THEN** the ridden track includes the stretch ridden with the screen off, from the fixes taken then, without the location being sampled more often than before

#### Scenario: Riding along the route
- **WHEN** the rider has ridden the first 2 km of the route as planned
- **THEN** those 2 km show the blue track on a thin grey line with no orange beside it, and from the rider on the route is orange

#### Scenario: Standing with scattered fixes
- **WHEN** a hiker stands still for two minutes, with fixes accurate to 20 m that scatter up to 20 m around them
- **THEN** the track gets no new point

#### Scenario: Scatter while walking slowly
- **WHEN** a hiker walks 200 m straight east at 1.3 m/s, with fixes every 10 s accurate to 30 m that scatter up to 30 m to either side
- **THEN** the track's points are at least 60 m apart, and none of them lies west of the one before

#### Scenario: Impossible jump
- **WHEN** on a hiking route a fix lies 120 m from the track's last point, 10 s after it
- **THEN** it is not added to the ridden track

#### Scenario: Spike out and back
- **WHEN** on a cycling route a fix lands 80 m north of the track while riding east, and the next fix is back on the line further east
- **THEN** the track has no point 80 m north

#### Scenario: Out and back on the same path
- **WHEN** a cyclist rides 100 m off the route and back on the same path at 5 m/s, with a fix every 10 s
- **THEN** the ridden track shows the way out to its far end and back

#### Scenario: Riding fast with good fixes
- **WHEN** a cyclist rides at 8 m/s with fixes every second accurate to 5 m
- **THEN** the track has a point at least every 16 m along the way

### Requirement: Ridden part of the route muted
While navigating, the part of the route the rider has already ridden SHALL be drawn thin and grey under the ridden track, so it does not read as route still ahead. A stretch the route rides again later in the other direction SHALL keep the route's colour until it is ridden.

#### Scenario: Way back on the same road
- **WHEN** the rider has ridden out along a road that the route rides back along later, and is now 3 km further on
- **THEN** the way out is thin grey under the blue track, and the way back beside it is still orange

#### Scenario: Muted part after navigation
- **WHEN** navigation ends
- **THEN** no part of the route is grey any more, and the route is drawn as while planning

### Requirement: Display on while navigating in the app
While navigating and the app is in the foreground, the display SHALL stay on, overriding the system's display timeout. Over the lock screen, and when the app is left or navigation ends, the system's normal display timeout SHALL apply.

#### Scenario: Navigating with the app open
- **WHEN** the rider navigates with the app open and does not touch the phone for longer than the system's display timeout
- **THEN** the display stays on

#### Scenario: Turning the display off
- **WHEN** the rider presses the power button while navigating
- **THEN** the display turns off and navigation continues with spoken notices

#### Scenario: Leaving the app
- **WHEN** the rider switches to another app while navigating
- **THEN** the display turns off after the system's timeout as usual

#### Scenario: Navigation ends
- **WHEN** navigation ends by Stop or by arriving and the app stays open
- **THEN** the display turns off after the system's timeout as usual

#### Scenario: Planning
- **WHEN** the app is open and not navigating
- **THEN** the display turns off after the system's timeout as usual

#### Scenario: Coming back to the app
- **WHEN** the rider leaves the app while navigating and comes back, and navigation then ends or the phone is locked
- **THEN** the display turns off after the system's timeout as usual

#### Scenario: Over the lock screen
- **WHEN** the navigation shows over the lock screen and the rider doesn't touch the phone for longer than the system's lock screen timeout
- **THEN** the display turns off, and navigation continues with spoken notices

### Requirement: Ferry arrival estimate
While navigating, the app SHALL estimate when the rider gets to each ferry still ahead on the route, from the route distance to it and the rider's pace, renewed with every precise position on the route. The pace SHALL be the one over the last 5 km of the route, without the time the rider stood still or was off route. Until the rider has covered 2 km of the route, it SHALL assume 16 km/h cycling and 4.5 km/h hiking. The popover of a ferry ahead on the progress strip SHALL show the estimate, rounded to five minutes, in one line that starts with it and tells whether the ferry is open then, in place of its status for now, as in "At 14:30: open until 19:00": in green when it is open then, and only the estimate without a color when the operating times do not tell.

#### Scenario: Arrival in the ferry list
- **WHEN** the rider navigates a route with a ferry ahead that runs "Apr-Oct: Mo-Su 07:00-19:00" and that they get to around 14:30 on Wednesday, 16 June 2027
- **THEN** tapping the ferry on the strip shows "At 14:30: open until 19:00" in green above the ferry's times, and no status for now

#### Scenario: Arrival when the times do not tell
- **WHEN** the rider navigates a route with a ferry ahead without operating times in OpenStreetMap and gets there around 14:30
- **THEN** the ferry's popover shows "At 14:30" without a color

#### Scenario: Ferry passed in the list
- **WHEN** the rider has passed the knot after a ferry
- **THEN** the ferry's popover shows its status for now, as the ferry list while planning

#### Scenario: Ferry passed
- **WHEN** the rider has passed the knot after a ferry
- **THEN** the strip shows no distance and arrival for it, and the app gives no warning about it

#### Scenario: Phone in another time zone
- **WHEN** the phone is set to London time and the rider gets to a ferry at 18:15 London time, which is 19:15 in the Netherlands
- **THEN** the ferry's popover says "At 19:15", the strip "19:15" and any warning "around 19:15", compared with the ferry's times in Dutch time

#### Scenario: Slowing down
- **WHEN** the rider rode 20 km at 20 km/h and then the last 5 km at 12 km/h, and 10 km are left to the end at 18:00
- **THEN** the strip shows "18:50" below the end, at 12 km/h, not "18:30"

#### Scenario: Between two knots
- **WHEN** the rider has covered more than 2 km, slows down, and is still before the next knot
- **THEN** the arrivals on the strip and in the coming knots follow without the rider passing a knot

#### Scenario: A break
- **WHEN** the rider rode 10 km at 20 km/h, stands still for 30 minutes, and rides on
- **THEN** the arrivals move later while they stand, and when they ride on the pace is still 20 km/h

#### Scenario: A detour
- **WHEN** the rider is off route for 10 minutes and comes back on the route
- **THEN** those 10 minutes do not count for the pace

#### Scenario: Closed at the renewed estimate
- **WHEN** the rider slows down between two knots so that a ferry ahead is closed at the estimate
- **THEN** the strip shows the ferry with its clock badge and its popover the warning at once, and the spoken warning comes at the next knot passed

### Requirement: Ferry warning
When a ferry ahead is closed at the rider's estimated arrival, or closes within 15 minutes after it, according to its operating times in OpenStreetMap in the ferry region's local time, the app SHALL warn the rider once per ferry with a spoken notice, and the progress strip SHALL show that ferry's badge with a dark clock badge at its corner and its arrival in bold, and its popover the warning in red. The strip SHALL NOT mark the warning with red, so it never reads like a German knot. When the operating times do not tell whether the ferry runs then, the app SHALL NOT warn.

#### Scenario: Closed when the rider gets there
- **WHEN** the rider starts navigating a cycling route at 18:00 on Wednesday, 16 June 2027, and the ferry Veer Broekhuizen, which runs "Apr-Oct: Mo-Su 07:00-19:00", is 20 km ahead
- **THEN** the app says "The ferry Veer Broekhuizen closes at 19:00, before you get there around 19:15"

#### Scenario: Closes shortly after the rider gets there
- **WHEN** the same ferry is 12 km ahead at 18:05 on that day
- **THEN** the app says "The ferry Veer Broekhuizen closes at 19:00, shortly after you get there around 18:50"

#### Scenario: Not open yet when the rider gets there
- **WHEN** the same ferry is 8 km ahead at 05:45 on that day
- **THEN** the app says "The ferry Veer Broekhuizen is closed when you get there around 06:15, it opens at 07:00"

#### Scenario: Closed for the season
- **WHEN** the same ferry is 8 km ahead at 12:00 on Wednesday, 2 December 2026
- **THEN** the app says "The ferry Veer Broekhuizen is closed when you get there around 12:30, it opens on 1 April at 07:00"

#### Scenario: Open when the rider gets there
- **WHEN** the same ferry is 8 km ahead at 14:00 on Wednesday, 16 June 2027
- **THEN** the app gives no ferry warning

#### Scenario: The rider's own pace
- **WHEN** the rider has covered 10 km of the route in 50 minutes, and at 18:00 on Wednesday, 16 June 2027 the same ferry is 10 km ahead
- **THEN** the app says "The ferry Veer Broekhuizen closes at 19:00, shortly after you get there around 18:50", where the assumed 16 km/h would have given 18:40 and no warning

#### Scenario: Hiking
- **WHEN** the rider starts navigating a hiking route at 18:30 on Wednesday, 16 June 2027, with the same ferry 3 km ahead
- **THEN** the app says "The ferry Veer Broekhuizen closes at 19:00, before you get there around 19:10"

#### Scenario: Falling behind
- **WHEN** the ferry was reachable when navigation started, and the rider is so slow that the estimate at a later knot is after its closing
- **THEN** the app warns at that knot

#### Scenario: Warned once
- **WHEN** the rider was warned about a ferry and passes further knots before it
- **THEN** the app does not warn about that ferry again

#### Scenario: Ferry without a name
- **WHEN** a ferry without a name in OpenStreetMap is closed when the rider gets there around 19:15
- **THEN** the app says "The ferry closes at 19:00, before you get there around 19:15"

#### Scenario: Times that cannot be told
- **WHEN** a ferry ahead runs "Mo-Sa 06:00-19:00; PH,Su 09:00-19:00" and the rider gets there at 08:00 on Good Friday, 26 March 2027, or a ferry ahead has no operating times in OpenStreetMap
- **THEN** the app gives no warning about that ferry

#### Scenario: Several ferries
- **WHEN** two ferries ahead are closed when the rider gets there
- **THEN** the app warns about both, the nearer one first

#### Scenario: Warning in the ferry list
- **WHEN** the rider navigates a route with a ferry ahead that they get to around 19:15 and that closes at 19:00 on that day
- **THEN** the ferry's badge on the strip has a clock badge at its corner, "19:15" below it is bold, and its popover shows "At 19:15: closed until tomorrow 07:00" in red

#### Scenario: Closed for the season in the ferry list
- **WHEN** the rider navigates a route with a ferry ahead that is closed until 1 May at 10:00 and gets there around 18:10
- **THEN** the ferry's popover shows "At 18:10: closed until 1 May 10:00" in red

#### Scenario: Screen off
- **WHEN** the screen is off when a ferry warning is due
- **THEN** the warning is spoken

#### Scenario: Offline
- **WHEN** the device has no internet access
- **THEN** the ferry warnings are given as online

### Requirement: Progress strip
While navigating, the panel SHALL show, below the number to follow, the route as a strip drawn to scale by distance along the route, in place of the knot badge row: the start, the stops, the end and the ferries marked and labeled, the start, the stops and the end with badges like on the map, the next knot and the number to follow there also with their badges, so every number in the header is on the strip too, the other knots as small marks, the rider's place on the route as a dot, and the part of the route already ridden filled. While the panel is shown, the strip SHALL follow each position.

#### Scenario: Strip at the start
- **WHEN** the rider starts navigating a route from 24 via the stop 30 to 31, 12.4 km long, at 24
- **THEN** the strip shows 24 at its start, 30 at the distance of 30 along the route, 31 at its end, the other knots as small marks, and the dot at 24 with nothing filled

#### Scenario: Moving along
- **WHEN** the rider has ridden 4 km of that route
- **THEN** the dot is a third of the way along the strip and the strip is filled up to it

#### Scenario: Ferry on the strip
- **WHEN** the route crosses a ferry between 12 and 30
- **THEN** the strip marks the ferry with ⛴ between 12 and 30

#### Scenario: Long route
- **WHEN** the route passes 80 knots and has two stops
- **THEN** the strip fits the width of the panel without scrolling, with the start, the stops and the end labeled and the other knots as marks

#### Scenario: Off route on the strip
- **WHEN** the rider is off route
- **THEN** the dot stays at the last place on the route and is shown as a ring with ✕, not in red

#### Scenario: Progress with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) reaches the strip after 4.0 of 12.4 km
- **THEN** it announces "4.0 of 12.4 km ridden, next knot 12"

#### Scenario: Knots of the header on the strip
- **WHEN** the rider is 150 m before 45, with 12 to follow, on a route from 24 to 31
- **THEN** the strip shows 45 just ahead of the dot and 12 after it as badges, not as marks

#### Scenario: Passed knot leaves the strip's labels
- **WHEN** the rider has passed 45 and the next knot is 12 with 31 to follow
- **THEN** 45 is a small mark again, and 12 and 31 are badges

#### Scenario: Next knot close to a stop
- **WHEN** the next knot's badge would overlap a stop's badge on the strip
- **THEN** the next knot's badge is shown, and the stop's is left out unless it is the next knot or the number to follow itself

### Requirement: Distances and arrivals on the strip
While navigating, the progress strip SHALL show below each labeled stop, ferry and end still ahead the distance along the route to it and the arrival, at the pace of "Ferry arrival estimate", following each position while shown. Where they would overlap those of a more important mark (the end, then ferries with a warning, then stops, then other ferries), they SHALL be left out; the start and passed marks SHALL show none.

#### Scenario: Ahead at the start
- **WHEN** the rider starts navigating a cycling route at 18:20 at 24, with the stop 30 at 5.2 km and the end 31 at 12.4 km
- **THEN** the strip shows "5.2 km" and "18:40" below 30, and "12 km" and "19:05" below 31

#### Scenario: Along the way
- **WHEN** the rider has ridden 400 m of that route
- **THEN** the strip shows "4.8 km" below 30 and "12 km" below 31

#### Scenario: The rider's own pace
- **WHEN** the rider has covered 10 km in 50 minutes and 10 km are left to the end at 18:00
- **THEN** the strip shows "10 km" and "18:50" below the end

#### Scenario: Ferry ahead on the strip
- **WHEN** a ferry is 3.0 km ahead at 18:20 on a cycling route
- **THEN** the strip shows "3.0 km" and "18:30" below the ferry

#### Scenario: Stop passed
- **WHEN** the rider has passed the stop 30
- **THEN** the strip shows no distance and arrival below 30

#### Scenario: Stops close together
- **WHEN** the stops 96, 37 and 62 are so close to the end 31 on the strip that their badges are left out
- **THEN** only 31 shows a distance and arrival

#### Scenario: Distances that would overlap
- **WHEN** a stop is shown with its badge, but its distance and arrival would overlap those of the end
- **THEN** only the end shows a distance and arrival

#### Scenario: Round trip
- **WHEN** the rider navigates a round trip from 24 back to 24
- **THEN** the end 24 shows the distance back to it along the route

#### Scenario: Off route on the strip ahead
- **WHEN** the rider is off route, 300 m from the next knot 12, and 30 is 4.4 km after 12
- **THEN** 30 shows "4.7 km", counted from 12 plus those 300 m

### Requirement: Rounded times and distances
Durations under an hour SHALL be shown rounded to the minute, at least "1 min"; longer durations, as "2 h 30 min", and the arrivals SHALL be rounded to five minutes, so they do not suggest more precision than the estimate has. Distances SHALL be shown in meters under 1 km, with one decimal under 10 km and in whole kilometers from 10 km, so they stay short.

#### Scenario: Short time
- **WHEN** a duration is 19 minutes and 30 seconds
- **THEN** it is shown as "20 min"

#### Scenario: Very short time
- **WHEN** a duration is 20 seconds
- **THEN** it is shown as "1 min"

#### Scenario: Long time rounded
- **WHEN** a duration is 2 hours and 33 minutes
- **THEN** it is shown as "2 h 35 min"

#### Scenario: Arrival rounded
- **WHEN** the rider arrives at 19:06 and 30 seconds by the estimate
- **THEN** the arrival is shown as "19:05"

#### Scenario: Short distance
- **WHEN** a distance is 800 m
- **THEN** it is shown as "800 m"

#### Scenario: Middle distance
- **WHEN** a distance is 3456 m
- **THEN** it is shown as "3.5 km"

#### Scenario: Long distance
- **WHEN** a distance is 200.2 km, or 9.96 km
- **THEN** it is shown as "200 km", or "10 km"

### Requirement: Ferries on the strip
While navigating, the progress strip SHALL show each ferry of the route as a badge, giving way only to the end where a ferry ahead with a warning would overlap, and to the end, the stops and the start otherwise. The arrival below a ferry ahead SHALL be green when it is open then. The ferry list SHALL NOT be shown while navigating.

#### Scenario: Closed ferry before a stop
- **WHEN** a ferry closed at the rider's arrival is so close to a stop on the strip that their badges would overlap
- **THEN** the strip shows the ferry with its distance and arrival, and not the stop

#### Scenario: Open ferry before a stop
- **WHEN** a ferry open at the rider's arrival is that close to a stop
- **THEN** the strip shows the stop, and not the ferry

#### Scenario: Open ferry ahead
- **WHEN** a ferry ahead is open when the rider gets there around 14:30
- **THEN** "14:30" below it is green

#### Scenario: No ferry list while navigating
- **WHEN** the rider navigates a route with ferries
- **THEN** the panel shows no ferry list below the strip

### Requirement: Ferry popover
While navigating, tapping a ferry on the progress strip SHALL open a popover with where it is, its name, its arrival line or, once passed, its status for now, its operating times, fee and website, noting that they are according to OpenStreetMap. Screen readers SHALL reach each ferry on the strip as a button.

#### Scenario: Ferry popover
- **WHEN** the rider taps the ferry between 76 and 02 on the strip
- **THEN** a popover shows "76 → 02", "Renkumse Veer", e.g. "At 21:10: closed until 1 May 10:00", the tagged times, the website and "Times according to OpenStreetMap"

#### Scenario: Popover of a passed ferry
- **WHEN** the rider taps a ferry already passed
- **THEN** its popover shows its status for now in place of an arrival

#### Scenario: Ferry with a screen reader
- **WHEN** a screen reader reaches the ferry between 76 and 02 on the strip
- **THEN** it announces it as a button, "Ferry 76 → 02, at 21:10 closed until 1 May 10:00"

### Requirement: Way to the route on the map
While navigating and off route, the map SHALL show a dashed straight line from the rider's position to the point of the route ahead of them where the way back plus the route from there to the next knot is shortest: on the course of the leg to the next knot, after the last place the rider was on the route. The nearest such point SHALL be the target unless another saves at least 100 m; once the line leads to such a point ahead, it SHALL keep leading ahead until that saves less than 50 m. Without the network's courses, or before the first knot, the line SHALL go to the next knot. On a guided way, the map SHALL show a solid line along that way instead of the dashed line. While the map follows the rider, it SHALL keep both the rider and the end of that line in view, except close before a tricky spot on a guided way (see "Zoom at a tricky spot").

#### Scenario: Line to the route
- **WHEN** the rider heading to 02 left the course to the west and is off route 150 m from it, with 02 1.7 km ahead
- **THEN** the map shows a dashed line from their position to the nearest point of the course ahead of where they left it, about 150 m long, not to 02, as no other point saves 100 m

#### Scenario: Route behind the rider
- **WHEN** the rider is off route and the nearest point of the leg's course lies before the place where they left the route
- **THEN** the line goes to that place where they left the route, not back along the part they already rode

#### Scenario: Line to the knot
- **WHEN** the network's courses are not installed, or the rider is off route before the first knot 24
- **THEN** the map shows a dashed line from their position to the next knot

#### Scenario: Both in view
- **WHEN** the rider is off route 400 m from the course and the map follows them
- **THEN** the map shows both their position and the end of the line

#### Scenario: Back on route
- **WHEN** the rider comes back on route
- **THEN** the dashed line is gone and the map follows the rider as before

#### Scenario: Line along the guided way
- **WHEN** the rider is off route on a guided way
- **THEN** the map shows a solid line along the way and no dashed line

#### Scenario: Back to the dashed line
- **WHEN** the rider is off route and the guided way can't be replaced after leaving it
- **THEN** the map shows the dashed line again

#### Scenario: Walking on to where the route goes
- **WHEN** the leg runs 600 m west along a river and then 200 m south to the end, and the rider left it 100 m into the westward part and is now 300 m west and 150 m south of where they left it, 150 m from the river and 200 m from the southward part
- **THEN** the line leads west to the southward part of the leg, not back north to the nearer river

#### Scenario: Cutting a loop short
- **WHEN** the leg makes a 600 m loop that comes back within 80 m of where it started, and the rider leaves the route at the start of the loop and crosses towards its end, still nearer to the start
- **THEN** the line leads to the end of the loop, not back into it

#### Scenario: Steady target
- **WHEN** the line leads to a point ahead because that saves more than 100 m, and with the next position it saves only about 70 m
- **THEN** the line keeps leading ahead, not back to the nearest point

#### Scenario: Doubtful junction on the way back
- **WHEN** the rider is off route on a guided way 1.2 km long and comes within 150 m of a doubtful junction on it
- **THEN** the map zooms in on the junction, and the end of the line may leave the view until they are past it

### Requirement: Direction to the route
While navigating and off route without a guided way, the header SHALL show, on its dark background (see `map-planning` "Light and dark appearance"):
- the to-the-route symbol: a small rider arrow joined by a dashed line to the route line, as on the map, with the arrow pointing away from the route
- an arrow pointing to where the rider gets back onto the route (the end of the line in "Way to the route on the map"), relative to the rider's riding direction
- the straight distance to that place, as the most prominent element
- › and the next knot's badge, small, as for the number to follow farther away, only while the rider is within 30 m of a course of the knot network

The header SHALL show no compass word. When the rider has not moved recently, the arrow SHALL point relative to north, as the map.

#### Scenario: Direction in the header
- **WHEN** the rider is off route without a guided way, rides north, and the place where they get back onto the course is 1.7 km to the north-east
- **THEN** the header is dark, with the to-the-route symbol, an arrow pointing to the front right and "1.7 km", and no compass word

#### Scenario: Back to the route, not to the knot
- **WHEN** the rider left the course of the leg to 02, 150 m from the course, and 02 is 1.4 km ahead along it
- **THEN** the header shows "150 m" and the arrow points to the course, not to 02

#### Scenario: Off the network
- **WHEN** the rider is off route on a road that is no path of the knot network
- **THEN** the header shows no knot badge

#### Scenario: Wrong turn within the network
- **WHEN** the rider passed 77, which is not on the route, and rides on along a course of the network
- **THEN** the header also shows › and the next knot 02 as a small badge

#### Scenario: Standing still
- **WHEN** the rider has not moved recently, has no guided way and the place where they get back onto the route is to the east
- **THEN** the arrow points to the right, as east on the map

#### Scenario: Without courses
- **WHEN** the network's courses are not installed and the rider is off route
- **THEN** the arrow and the distance point to the next knot

#### Scenario: Direction with a screen reader
- **WHEN** a screen reader reaches the header while off route without a guided way, 1.7 km from the route to the north-east, with 02 as the next knot
- **THEN** it announces "Off route, next 02, 1.7 km to the north-east"

### Requirement: Direction outside the app
While navigating and off route without a guided way, the Android notification and the iOS Live Activity SHALL show an arrow towards the place where the rider gets back onto the route, relative to the riding direction, and the straight distance to it, as the header does (see "Direction to the route"), without a compass word. They SHALL be updated when the distance changed by 100 m or more, or the arrow by 45° or more, without more location fixes than navigating does.

#### Scenario: Lock screen off route
- **WHEN** the rider is off route without a guided way and with the screen off, riding south, with the route 1.7 km to the north-east
- **THEN** the lock screen shows an arrow pointing back to the left, "1.7 km", and no compass word

#### Scenario: Updated on the way
- **WHEN** the rider got 100 m closer to the route
- **THEN** the lock screen shows the new distance

#### Scenario: Back on route outside the app
- **WHEN** the rider comes back on route
- **THEN** the lock screen shows the knots and the bar as before, in its usual appearance

### Requirement: Panel height while navigating
In portrait, when navigation starts, the panel SHALL take the height of its navigation part: the number to follow and the progress strip with its distances and arrivals, whatever height it had while planning. While navigating, it SHALL not be lower than that, and the rider SHALL be able to drag it higher to see the coming knots. When navigation ends, it SHALL go back to its smallest planning height.

#### Scenario: Starting with the smallest panel
- **WHEN** the panel is at its smallest height in portrait and the rider starts navigating a route with the stop 30 at 5.2 km and the end 31 at 12.4 km
- **THEN** the panel shows the number to follow and the whole strip, with "5.2 km" and the arrival below 30 and "12 km" and the arrival below 31, without being dragged

#### Scenario: Starting with a high panel
- **WHEN** the panel is at half the screen in portrait and the rider starts navigating
- **THEN** the panel moves down to the height of the number to follow and the strip

#### Scenario: Dragging the panel
- **WHEN** the rider drags the panel down while navigating in portrait
- **THEN** the panel stops at the height of the number to follow and the strip with its distances and arrivals

#### Scenario: Dragging the panel up
- **WHEN** the rider drags the panel up while navigating in portrait
- **THEN** the panel follows and shows the coming knots below the strip

#### Scenario: Ending navigation
- **WHEN** navigation ends by Stop or by arriving
- **THEN** the panel goes back to its smallest planning height

#### Scenario: Navigating in landscape
- **WHEN** the rider navigates in landscape
- **THEN** the side panel shows the number to follow, the whole strip and the coming knots below it

### Requirement: Strip labels at large text sizes
The distances and arrivals below the progress strip's marks SHALL grow with the system text size and SHALL never be cut off. Where larger labels would overlap, the ranking of "Distances and arrivals on the strip" SHALL decide which are left out.

#### Scenario: Largest text size
- **WHEN** the system text size is at its largest and the rider navigates to the end 94 at 4.1 km, arriving at 17:25
- **THEN** the strip shows "4.1 km" and "17:25" below 94, complete and readable

#### Scenario: Labels that would overlap at a large text size
- **WHEN** the system text size is large and a stop's distance and arrival would overlap those of the end
- **THEN** the end's distance and arrival are shown, and the stop's are left out

#### Scenario: Default text size
- **WHEN** the system text size is the default
- **THEN** the strip shows its labels as before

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

### Requirement: Coming knots
While navigating, the panel SHALL list the coming knots of the route below the progress strip, in riding order from the next knot to the end: each with its badge as on the map, the place it lies in, named as in the waypoint list, the distance to it along the route and the arrival, at the pace of "Ferry arrival estimate", following each position while shown. Ferries SHALL be listed between the knots they connect, with their arrival state as on the strip, and so SHALL the borders the route crosses, each naming the country and the province or state beyond it, in the app's language. Passed knots SHALL NOT be listed.

#### Scenario: Coming knots at the start
- **WHEN** the rider starts navigating the route 24, 45, 30 (stop), 12, 31 at 18:20 at 24, with 45 at 1.1 km, 30 at 5.2 km, 12 at 8.0 km and 31 at 12.4 km
- **THEN** the list shows 45 "1.1 km", 30 "5.2 km 18:40", 12 "8.0 km", 31 "12 km 19:05", each with its arrival, 30 and 31 with their stop and end badges

#### Scenario: After passing knots
- **WHEN** the rider has passed 45 and 30 of that route
- **THEN** the list starts with 12 and no longer shows 45 and 30

#### Scenario: Ferry in the list
- **WHEN** the route crosses a ferry between 12 and 31 that is closed at the rider's arrival
- **THEN** the list shows the ferry between 12 and 31, with its arrival in red as on the strip

#### Scenario: Off route
- **WHEN** the rider is off route 1.7 km from the next knot 12
- **THEN** the list starts with 12 at "1.7 km", and the distances to the knots after it count from 12 plus 1.7 km

#### Scenario: Long route
- **WHEN** the route has 80 knots ahead
- **THEN** the list shows them all, and scrolls

#### Scenario: Coming knots with a screen reader
- **WHEN** a screen reader (TalkBack, VoiceOver) reaches 30 in the list
- **THEN** it announces "Knot 30, stop, 5.2 km, 18:40"

#### Scenario: Places in the list
- **WHEN** the rider navigates 06 → 02 → 28, with 06 in Lohmar, 02 in the open and 28 in Sankt Augustin
- **THEN** the list shows Lohmar beside 06, nothing beside 02, and Sankt Augustin beside 28

#### Scenario: Crossing into another country
- **WHEN** the route crosses from Dutch Limburg into Belgian Limburg between 95 and 66
- **THEN** a line between 95 and 66 says "Belgium, Limburg", in German "Belgien, Limburg"

#### Scenario: Crossing a province border
- **WHEN** the route crosses from Gelderland into Overijssel between 12 and 31
- **THEN** a line between 12 and 31 says "Overijssel"

#### Scenario: Place and border with a screen reader
- **WHEN** a screen reader reaches 28 in Sankt Augustin, 5.2 km ahead at 18:40, and then the border line
- **THEN** it announces "Knot 28, Sankt Augustin, end, 5.2 km, 18:40", and for the border "Border, Belgium, Limburg"

### Requirement: Showing a coming knot on the map
Tapping a knot in the list of coming knots SHALL show that knot on the map, with the panel back at the height of the number to follow and the strip in portrait, so the knot is not hidden by it. The map SHALL then stop following the rider, as when the rider moves the map, and the recenter button SHALL bring it back to the rider.

#### Scenario: Tapping a coming knot
- **WHEN** the rider has dragged the panel up in portrait and taps 12 in the list while the map follows them
- **THEN** the panel goes down to the height of the number to follow and the strip, the map shows 12 at the navigation zoom, stops following the rider, and the recenter button appears

#### Scenario: Back to the rider
- **WHEN** the rider taps the recenter button after that
- **THEN** the map moves to the rider at the navigation zoom and follows them again

### Requirement: Navigation over the lock screen
On Android, while navigating with the app on top when the phone is locked, the app SHALL show the navigation over the lock screen when the phone is woken, without unlocking. Only the navigation SHALL be reachable there: the place search SHALL be hidden, and anything else SHALL need unlocking. Stopping SHALL need holding the stop button for about a second. The button SHALL have the place, shape and size of the usual Stop button, on Android in portrait the floating action button's rounded square at the panel's top right edge, and SHALL look different from it: outlined, with a ring along its edge that fills while it is held, and without a label on it, so its behavior shows without reading it. A short tap SHALL show the hint "Hold to stop". The notification SHALL stay available. When navigation ends, the lock screen SHALL show as usual.

#### Scenario: Waking the phone on the ride
- **WHEN** the rider locks the phone with the app on top while navigating, and wakes it
- **THEN** the map and the header show without unlocking, with the current distances

#### Scenario: Audio playing
- **WHEN** the same rider has audio playing
- **THEN** the navigation shows over the lock screen in the same way, with no media player above it, and pulling the notifications down shows the player and the navigation's notification

#### Scenario: The place search
- **WHEN** the navigation shows over the lock screen
- **THEN** the place search isn't shown

#### Scenario: Before touching the stop button
- **WHEN** the navigation shows over the lock screen
- **THEN** the stop button has the place, rounded-square shape and size of the solid red Stop button in the app, and is outlined with an empty ring along its edge, unlike it

#### Scenario: A touch on the stop button
- **WHEN** the rider taps the stop button over the lock screen
- **THEN** "Hold to stop" shows above the button for a few seconds, the ring fills a little and empties again, and navigation continues

#### Scenario: Letting go early
- **WHEN** the rider lets go of the stop button before it is full
- **THEN** the ring empties again, and navigation continues

#### Scenario: Without animations
- **WHEN** the phone's animations are turned off and the rider taps the stop button
- **THEN** navigation continues, and it still takes a hold of about a second to stop

#### Scenario: Holding the stop button
- **WHEN** the rider holds the stop button over the lock screen
- **THEN** the ring fills along the button's edge over about a second, and when it is closed, navigation stops and the lock screen shows as usual

#### Scenario: Stop with a screen reader
- **WHEN** a screen reader reaches the stop button over the lock screen
- **THEN** it announces "Hold to stop", and its action stops navigation

#### Scenario: Unlocking
- **WHEN** the rider unlocks the phone while the navigation shows over the lock screen
- **THEN** within about a second the place search and the usual Stop button are back, and navigation continues

#### Scenario: The notification
- **WHEN** the rider pulls the notifications down while the navigation shows over the lock screen
- **THEN** the notification shows with its Stop button, and stopping there works as before

#### Scenario: The lock screen behind the navigation
- **WHEN** the rider flicks the screen up while the navigation shows over the lock screen
- **THEN** the lock screen behind it shows, with the notification

#### Scenario: Another app on top
- **WHEN** the rider locks the phone with another app on top while navigating
- **THEN** the lock screen shows as usual, with the notification

#### Scenario: Not navigating
- **WHEN** the rider locks the phone with the app on top while not navigating
- **THEN** the lock screen shows as usual

### Requirement: Riding the line through a signpost
While navigating, a rider following any course of a connection to a signpost of its knot SHALL NOT be told they are off route for it, and passing that signpost SHALL count as passing the knot.

#### Scenario: Following the line shown
- **WHEN** the rider on 06 → 02 → 28 follows the branch to the signpost near the L 16, which at some point is more than 100 m from the connection's main course
- **THEN** they stay on route, and passing that signpost makes 28 the next knot

#### Scenario: The other branch
- **WHEN** the rider on the same route takes the branch to the 02 by the river instead
- **THEN** they stay on route, as this is a course of the connection too

#### Scenario: Away from all courses
- **WHEN** the rider is more than 100 m from every course of the current leg and its neighbors
- **THEN** they are off route, as before

### Requirement: Straight ways to a knot with several signposts
Wherever navigation gives a straight distance or direction to the next knot, or draws a dashed line to it, and wherever it decides by the straight distance to that knot whether the rider is near it, it SHALL measure to the signpost the route's line uses: where the line first reaches the knot, or for the first knot of the route, where the line leaves it. Passing any signpost of the knot SHALL still count as passing it. Without the network's courses, it SHALL measure to the knot's main position.

#### Scenario: Approaching the first knot at the signpost the route leaves from
- **WHEN** the route 02, 28 leaves 02 at its north-west signpost, its main position is by the river, and the rider rides towards the north-west signpost, now 80 m from it
- **THEN** the app shows "At 02 follow 28" and "80 m", and the distance shrinks as they get closer

#### Scenario: Dashed line to the first knot
- **WHEN** the rider is off route before the first knot 02 of the route 02, 28, which leaves 02 at its north-west signpost
- **THEN** the dashed line ends at the north-west signpost, not at the one by the river

#### Scenario: Off route, heading for a knot on the route
- **WHEN** the rider on the route 06, 02, 28 is off route with 02 next, and the line reaches 02 at its north-west signpost, 1.2 km to the north
- **THEN** the app says "Off route, next 02, 1.2 km to the north", measured to that signpost, in the notice, the header and outside the app

#### Scenario: The route uses the other signpost
- **WHEN** the rider on the route 06, 02, 01 is off route with 02 next, and the line reaches 02 at its signpost by the river
- **THEN** the distance and direction go to the signpost by the river

#### Scenario: Line through both signposts
- **WHEN** the rider on the route 28, 02, 01 heads for 02, and the line reaches its north-west signpost first and runs on to the one by the river
- **THEN** the reminder, and the distance and direction while off route, go to the north-west signpost, and on the route 01, 02, 28 to the one by the river

#### Scenario: Reminder at the signpost used
- **WHEN** the rider on the route 06, 02, 28 comes within 200 m of the north-west signpost of 02, more than 200 m from its main position
- **THEN** the app says "02 ahead, then 28" once

#### Scenario: Passing the other signpost
- **WHEN** the rider heading for the north-west signpost of 02 passes its signpost by the river instead
- **THEN** 02 counts as passed and the app names the next knot

#### Scenario: A knot with one signpost
- **WHEN** the next knot has one position
- **THEN** the distances and directions are the same as before this change

#### Scenario: Without courses
- **WHEN** the network's courses are not installed and the rider is off route with 02 next
- **THEN** the distance, the direction and the dashed line go to the main position of 02

### Requirement: Leg ahead on the map
While navigating, the map SHALL show the course to the next knot thick and with arrows, from the furthest place the rider has reached on it, and the rest of the route thin and without arrows. The arrows SHALL stay in their places on the course, and those the rider passes SHALL go. When a knot is passed, the course to the new next knot SHALL take its place. The ridden track SHALL stay on top of the route. Starting on the route nearby on a stretch the route uses in both directions, the plan SHALL start on its first use.

#### Scenario: Which way at a fork
- **WHEN** the rider nears a fork where the route also comes back on the other branch, with 28 as the next knot
- **THEN** only the course to 28 is thick and has arrows, so the map shows which way to go now

#### Scenario: Passing a knot
- **WHEN** the rider passes 28 with 27 as the new next knot
- **THEN** the course to 27 is thick and has arrows, and the course to 28 is thin

#### Scenario: Before the first knot
- **WHEN** the rider is off route before the first knot of the route
- **THEN** no course stands out, the route is thin, and the dashed line leads to the first knot

#### Scenario: Off route
- **WHEN** the rider is off route with 28 as the next knot
- **THEN** the course to 28 stays thick with its arrows

#### Scenario: Starting on a stretch used twice
- **WHEN** the rider starts on the route nearby on the round trip 02, 27, 02, which rides 02, 28, 27, 28, 02, on the course between 02 and 28, not at a knot
- **THEN** the plan starts there on the way out and 28 is the next knot, not 02 on the way back

#### Scenario: Ending navigation
- **WHEN** navigation ends
- **THEN** the route is drawn as while planning, with arrows along all of it

#### Scenario: Halfway along a leg
- **WHEN** the rider has ridden 1 km of the 2.5 km course to 28
- **THEN** the 1.5 km ahead are thick and orange with arrows, and the 1 km behind is thin grey under the blue track

#### Scenario: Turned back on a leg
- **WHEN** the rider has ridden 1 km toward 28 and then 200 m back along the course
- **THEN** the course stays thick from the furthest place reached, 1 km along it, and the 200 m back do not make it thick again

#### Scenario: Arrows stay on the course
- **WHEN** the rider rides 30 m further along the course to 28
- **THEN** the arrows ahead are at the same places on the course as before, and only the arrows within those 30 m are gone

### Requirement: Route knots above the position
While navigating, the badges of the route's knots and the next knot's ring SHALL be drawn above the rider's arrow and dot, so the rider sees the knot they are at. The arrow, larger than a badge, SHALL still show around it.

#### Scenario: At a knot
- **WHEN** the rider rides through knot 83 of the route, so their arrow lies on 83's badge
- **THEN** 83's badge is shown in full on top of the arrow, and the arrow's tip and tail show beside it

#### Scenario: Standing at the start
- **WHEN** the rider stands still at the route's start knot 27 after pressing Navigate
- **THEN** 27's badge is shown in full on top of the position dot, with the dot's blue around it

### Requirement: Riding the wrong way
While navigating with the network's courses, a rider within 30 m of the course of the current leg who has ridden at least 150 m back along it from the furthest place they reached on that leg, and has moved at least 100 m in a straight line from that place, SHALL be told they are riding the wrong way. The same SHALL apply on the course of the previous leg after passing a knot: a rider within 30 m of that course, and not within 30 m of the current leg's course, who has ridden at least 150 m back along it away from the place where they passed that knot, and has moved at least 100 m in a straight line from the furthest place they reached, SHALL be told they are riding the wrong way, naming the next knot. The spoken warning SHALL ask them to turn around when possible, not as a bare command. The app SHALL say it once and show it until they turn around, pass the next knot or leave the course. It SHALL NOT plan a new route.

#### Scenario: Riding back along the route
- **WHEN** the rider heading to 28 joined the route 2.0 km before 28 and has ridden 150 m back along it, away from 28
- **THEN** the app says "Wrong direction, turn around when possible, next 28" once

#### Scenario: Wrong direction in the panel
- **WHEN** the rider is riding the wrong way, 2.2 km along the route from 28
- **THEN** the header is dark and shows a U-turn symbol, the badge 28 and "2.2 km", without words, the rider's dot on the strip is a ring with ✕, and the map shows no dashed line and keeps following them

#### Scenario: Wrong direction outside the app
- **WHEN** the rider is riding the wrong way with the screen off or in another app
- **THEN** the Live Activity's card has the opposite appearance with a U-turn symbol, 28 and the distance, the Dynamic Island shows the U-turn symbol on a light tile and 28, and the Android notification's title reads "↩ 28 · 2.2 km" with the U-turn symbol as its large icon and "↩28" as its chip

#### Scenario: In the app's language
- **WHEN** the app is in German and the rider is riding the wrong way
- **THEN** the app says "Falsche Richtung, bitte wenden, nächster Knotenpunkt 28", and the header looks as in English

#### Scenario: Wrong direction in Dutch
- **WHEN** the app is in Dutch and the rider is riding the wrong way
- **THEN** the app says "Verkeerde richting, keer om waar mogelijk, volgend knooppunt 28"

#### Scenario: Turning around
- **WHEN** the rider who was told they ride the wrong way turns around and has ridden 50 m along the route towards 28
- **THEN** the app says "Back on route, next 28" and shows the route's usual header

#### Scenario: Turning back shortly
- **WHEN** the rider rides 100 m back along the route, e.g. to pick something up, and goes on
- **THEN** the app says nothing

#### Scenario: A place that jumps
- **WHEN** the course doubles back past itself, and the nearest place on it jumps 300 m back while the rider has moved 20 m
- **THEN** the app says nothing

#### Scenario: Leaving the course while riding the wrong way
- **WHEN** the rider riding the wrong way gets more than 100 m away from the course
- **THEN** the app says they are off route, as on any other way off the course

#### Scenario: Passing the next knot
- **WHEN** the rider riding the wrong way passes the next knot by another way
- **THEN** the app gives the usual notice for the knot after it, and the warning is gone

#### Scenario: Riding back again later
- **WHEN** the rider turned around, rode on, and later rides 150 m back along the route again
- **THEN** the app says it again

#### Scenario: On the way back of an out-and-back route
- **WHEN** the route goes 02 → 01 → 02, and the rider passed 01 and rides the same way back
- **THEN** the app does not say they ride the wrong way

#### Scenario: Following the branch to another signpost
- **WHEN** the rider follows the course to a signpost of the next knot that is not on the main course
- **THEN** the app does not say they ride the wrong way

#### Scenario: Before the first knot
- **WHEN** the first knot is still the next knot
- **THEN** the app does not say they ride the wrong way

#### Scenario: Without geometry
- **WHEN** the network's courses are not installed
- **THEN** the app does not say they ride the wrong way

#### Scenario: Turning back after the last knot
- **WHEN** the rider passed 20, the next leg is the ferry to 21, and they turn around and ride 150 m back along the course 19 → 20, away from 20
- **THEN** the app says "Wrong direction, turn around when possible, next 21" once and shows the wrong-direction header

#### Scenario: Turning around again after the last knot
- **WHEN** that rider turns around and rides 50 m back towards 20
- **THEN** the app says "Back on route, next 21"

#### Scenario: Leaving the previous course
- **WHEN** that rider, riding the wrong way, gets more than 100 m away from the courses of the route
- **THEN** the app says they are off route, as on any other way off the course

#### Scenario: Just past a knot and back
- **WHEN** the rider passes 20 and rides 100 m back along 19 → 20, e.g. to read the signpost, and goes on
- **THEN** the app says nothing

#### Scenario: Riding on from a merged knot's other node
- **WHEN** knot 45 of the route 24, 45, 12 is tagged on two nodes 300 m apart, the course from 24 passes the node that is not 45's position on the map and runs on to that position, and the rider passes 45 at that node and rides on along the rest of the course to 45's position and on towards 12
- **THEN** the app says "Next 12" at the node and does not say they ride the wrong way

#### Scenario: Riding back from a merged knot's other node
- **WHEN** that rider passes 45 at its other node, turns around and rides 150 m back along the course from 24
- **THEN** the app says "Wrong direction, turn around when possible, next 12" once

### Requirement: Leaving the guided way
When the rider is more than 30 m from the guided way on two location fixes in a row, the app SHALL find a new way from their position and riding direction, at most once every 10 seconds. It SHALL keep the last way until it has a new one. While the rider is more than 15 m from the way, the distances shown SHALL include how far they are from it, and the line on the map SHALL start at the rider.

#### Scenario: Missing a turn
- **WHEN** the rider rides past a turn and is more than 30 m from the way on two fixes
- **THEN** the app finds a new way, and the next turn notice is about the new way

#### Scenario: A single inaccurate fix
- **WHEN** one fix is more than 30 m from the way and the next is on it again
- **THEN** the way stays as it is

#### Scenario: No new way
- **WHEN** no new way can be found
- **THEN** off route continues without a guided way

#### Scenario: Riding away from the way
- **WHEN** the rider is 40 m from a way with 320 m left, and hasn't been more than 30 m away on two fixes yet
- **THEN** the distance left shown is "360 m", and the line on the map runs from the rider to the way

### Requirement: Turn notices on the guided way
On a guided way, the app SHALL say each turn once, about 100 m before it, e.g. "In 100 m, turn left". Turns within 40 m of each other SHALL count as one. Continuing straight on SHALL need no notice, and neither SHALL a bend where every other way at the junction turns at least 30° more than the way to take. Several turns at one junction that add up to straight on SHALL be said as straight on. When a way starts against the riding direction, the app SHALL say to turn back, and SHALL show it until the rider follows the way. When a way starts 60° or more to the side of the riding direction, with no turn of its own within 40 m, the app SHALL say that turn at once, e.g. "Turn left now", and, like turning back, not again while the rider rides on without it. The notice SHALL be spoken, also with the screen off and in the app's language.

#### Scenario: A turn ahead
- **WHEN** the rider is 100 m from a left turn on the guided way
- **THEN** the app says "In 100 m, turn left" once

#### Scenario: Turn at the start of the way
- **WHEN** the rider walks west along a street and a new way leaves it southwards right where they are
- **THEN** the app says "Turn left now", and the header shows that turn before the next one

#### Scenario: Turn close to the start of the way
- **WHEN** a new way has its first turn 40 m ahead
- **THEN** the app says "Turn left now", after the off-route notice

#### Scenario: Two turns together
- **WHEN** the way turns right and, 30 m later, left
- **THEN** the app gives one notice, using the overall direction of the two

#### Scenario: Straight on
- **WHEN** the way continues straight on over a junction, staying on the same street
- **THEN** the app says nothing there

#### Scenario: A bend without a choice
- **WHEN** the path bends right at a junction, and the only other way there turns left by more than 30° further
- **THEN** the app says nothing there

#### Scenario: A bend with a choice
- **WHEN** the way bends right at a junction, and another way there continues straighter
- **THEN** the app says the turn

#### Scenario: Crossing with an offset
- **WHEN** the way turns right and, 30 m later, left at a crossing, and continues in the same direction
- **THEN** the app says "In 100 m, go straight on"

#### Scenario: Way behind the rider
- **WHEN** a new way starts against the riding direction
- **THEN** the app says "Turn back now", and the header shows "Turn back" until the rider has followed the way for 15 m

#### Scenario: Still riding away
- **WHEN** the rider ignores it, and the next new way also starts against the riding direction
- **THEN** the header shows "Turn back" again, and the app doesn't say it again

#### Scenario: Screen off
- **WHEN** the rider reaches a turn notice with the screen off
- **THEN** it is spoken, without more location fixes than off route uses without a guided way

### Requirement: Switching between street and path on the guided way
Where the guided way changes at a junction from a street or road to a cycle path or another path, or back to a street, the notice SHALL name the way to switch to, also where the way otherwise goes straight on or bends and would need no notice. A switch that adds up to straight on SHALL be said without a direction, and a switch with a turn with the turn. A change between a cycle path and another path is no switch.

#### Scenario: Cycle path beside the street
- **WHEN** the rider rides on a street, and at a roundabout the way leaves it for the cycle path beside the street ahead, which adds up to straight on
- **THEN** the app says "In 100 m, switch to the cycle path", not "go straight on"

#### Scenario: Turning onto a cycle path
- **WHEN** the way turns right from a street onto a cycle path
- **THEN** the app says "In 100 m, turn right, onto the cycle path"

#### Scenario: Back to the street
- **WHEN** the way leaves a cycle path for the street beside it
- **THEN** the app says "In 100 m, switch to the street"

#### Scenario: Onto a path
- **WHEN** the way leaves a street for a footway open to bicycles
- **THEN** the app says "In 100 m, switch to the path"

#### Scenario: From one path to another
- **WHEN** the way goes from a cycle path straight on onto a footway open to bicycles
- **THEN** the app says nothing there

#### Scenario: Crossing a street on a path
- **WHEN** the way follows a cycle path, runs 20 m along a street to cross it, and continues on a cycle path
- **THEN** the app says no switch there

#### Scenario: Switch in the header
- **WHEN** a switch to the cycle path is the next notice
- **THEN** the header shows "To the cycle path in 100 m"

### Requirement: Guided way in the header and outside the app
On a guided way, the header, the Android notification and the iOS Live Activity SHALL show the next turn with its distance, and the distance left along the way, in place of the straight distance. The header SHALL show them without words, on its dark background: the to-the-route symbol, the turn as an arrow with its distance, the street name of the turn when known, and the distance left along the way.

#### Scenario: In the header
- **WHEN** the rider is off route with next knot 02, a left turn into Weierstraße 120 m ahead and 1.9 km left along the way
- **THEN** the header shows the to-the-route symbol, a left-turn arrow with "120 m", "Weierstraße" and "1.9 km", and no words of the app

#### Scenario: On the lock screen
- **WHEN** the same rider looks at the lock screen
- **THEN** it shows the to-the-route symbol, a left-turn arrow with "120 m" and "1.9 km", without the app's words; on Android the title reads "↰ 120 m · 1.9 km"

#### Scenario: Distance to the course
- **WHEN** the guided way ends on the course of the route, 300 m ahead
- **THEN** the distance left shown is "300 m", to the route and not to the next knot

#### Scenario: Distances ahead on a guided way
- **WHEN** the rider is on a guided way with 140 m left, ending on the course 1.1 km before 82
- **THEN** the progress panel shows 1.2 km to 82, and the knots after it and the arrival times count from there

#### Scenario: Header with a screen reader
- **WHEN** a screen reader reaches the header on a guided way
- **THEN** it announces "Off route, next 02, Left in 120 m, Weierstraße, 1.9 km"

### Requirement: Guided way back to the route
While navigating a cycling route and off route, the app SHALL find a way along suitable paths from the rider back to the route, as soon as the path data allows. With the network's courses and after the first knot, the way SHALL end on the course of the leg to the next knot, after the last place the rider was on the route, at the point where the way plus the course from there to the next knot is shortest; it SHALL NOT pass the course there and come back along it to another point. Where the way meets the course, the turn onto the course in the riding direction SHALL be told like any turn on the way. Without the courses or before the first knot, the way SHALL end at the end of the line in "Way to the route on the map". It SHALL NOT change the planned route and SHALL NOT need network access at that moment.

#### Scenario: Starting away from the route
- **WHEN** the rider starts navigating at home, off route, with the squares installed and 24 as the first knot
- **THEN** the app finds a way to 24 along suitable paths and guides the rider along it

#### Scenario: Wrong turn
- **WHEN** the rider left the course of the leg to 45 and is off route with the squares installed
- **THEN** the app finds a way to the course ahead of where they left it

#### Scenario: Road beside the route
- **WHEN** the rider on the leg 19 → 15 near Rheidt left the course towards the Rhine bank and rides south-east along the bank path, 250 m from the course, and the only paths back lead south along a road that meets the course 500 m further ahead
- **THEN** the way follows that road and ends where it meets the course, and does not turn left there to lead back north beside the route to the course point nearest the rider

#### Scenario: Turn onto the route
- **WHEN** the guided way meets the course from the west and the route goes on to the south
- **THEN** the app says "In 90 m, turn right" for that turn, once and about 100 m before it as for any turn on the way, and then "Back on route" as in "Off route"

#### Scenario: Shortest way plus route
- **WHEN** the way back could reach the course after 300 m at a point 2.0 km before the next knot, or after 200 m at a point the course reaches only after a 1.5 km loop, 2.6 km before the next knot
- **THEN** the way ends at the first point, as 300 m plus 2.0 km is shorter than 200 m plus 2.6 km

#### Scenario: Without courses
- **WHEN** the network's courses aren't installed and the rider is off route with the squares installed
- **THEN** the app finds a way to the next knot

#### Scenario: Path data arrives on the way
- **WHEN** the rider is off route without a way, and the squares between them and the target finish downloading
- **THEN** the app finds a way at the next location fix and guides the rider along it

#### Scenario: No way, no path data, far away or hiking
- **WHEN** no way can be found, the squares aren't installed, the target is more than 20 km away, or the route is a hiking route
- **THEN** off route works without a guided way, with the straight line, distance and compass direction

#### Scenario: Beyond the path data
- **WHEN** the rider is off route where no squares are installed, e.g. after starting 6 km from the route
- **THEN** off route works without a guided way, with the straight line, distance and compass direction

#### Scenario: Reaching the path data
- **WHEN** the same rider gets to where the squares are installed
- **THEN** the app finds a way and guides the rider along it, within 10 seconds

#### Scenario: Back on route with a guided way
- **WHEN** the rider following a guided way comes within 30 m of the course
- **THEN** the guided way ends, and the app says they are back on route, as in "Off route"

#### Scenario: Skipping ahead on the guided way
- **WHEN** the rider left the route on the leg to 45 and, following a guided way back, passes 12, a later knot of the route
- **THEN** the guided way ends and navigation continues from 12, as when skipping ahead; on a guided way to the start, passing a later knot does not skip ahead, see "Skipping ahead"

### Requirement: Navigating with route points
A route point SHALL be passed, reached and aimed at like a knot, with the same radius, also around the end of its way where the way stops short of the point, and SHALL count for reminders, distances and arrival. Everywhere a number would name it, on screen, outside the app and in the voice, it SHALL be named as the start, the stop or the end in the app's language. Navigating SHALL NOT compute a route point's way anew.

#### Scenario: Starting at the point
- **WHEN** the rider starts navigating at a route point and the first knot is 02, then 28
- **THEN** the first notice is the usual "Next 02, then 28"

#### Scenario: Starting away from the point
- **WHEN** the rider starts navigating 400 m from the route point at the start
- **THEN** they are on the way to the start, told "To the start" with the way there, in words instead of a number

#### Scenario: Joining further along
- **WHEN** the rider on the way to the route point at the start reaches the route between the point and 02 without reaching the point
- **THEN** the point stays the next waypoint, as on the way to any start

#### Scenario: A stop next
- **WHEN** the rider passes 28 and a route point is the next stop, then 27
- **THEN** the notice names the stop and 27, and the same words are on the lock screen and spoken

#### Scenario: The last knot before the end
- **WHEN** the rider passes 81 and the end is a route point
- **THEN** the notice names the end instead of a number, and the same words are on the lock screen and spoken

#### Scenario: Reminder and arrival
- **WHEN** the rider nears a route point at the end and then comes within the radius
- **THEN** the reminder says that the end is coming, and arrival is announced as for a knot

#### Scenario: A point the way does not reach
- **WHEN** the way along paths ends 60 m from the route point, as the point is inside a park, and the rider reaches the end of the way
- **THEN** the point counts as reached

#### Scenario: Off route with the end next
- **WHEN** the rider is off route and the route point at the end is next
- **THEN** the notice gives the way to the end in words, and the map's dashed line goes to the route ahead, on the way to the point, as in "Way to the route on the map"

#### Scenario: On the strip
- **WHEN** a route with route points is navigated
- **THEN** the strip marks them with the flag, and its distances count only the ridden part of their connections and their ways

#### Scenario: A round trip from a route point
- **WHEN** the route starts and ends at the same route point and the rider leaves it
- **THEN** leaving does not count as arriving, and arrival is announced only after the waypoints before the end were passed

#### Scenario: All languages
- **WHEN** the app's language is German, Dutch or French
- **THEN** the wording for the start, stop and end, and "To the start", is in that language, in the texts and the voice

### Requirement: Riding the way to a route point
On a way along paths to a route point, the rider SHALL be guided with the line on the map and turn notices, as described in "Guidance to a route point off the network" and "Guidance from a route point onto the network", and leaving the way SHALL count as off route as on a course. On a straight line, which cannot be followed, the rider SHALL NOT be told they are off route, and SHALL be told the distance and direction to where it leads.

#### Scenario: Following a way along paths
- **WHEN** the rider rides along the way to a stop
- **THEN** they stay on route, and the distance to the stop counts down along the way

#### Scenario: Leaving a way along paths
- **WHEN** the rider moves more than the off route distance away from the way
- **THEN** they are off route, as on a course

#### Scenario: A straight line
- **WHEN** the next stretch is a straight line of 800 m to a stop, and the rider rides around a building 200 m from it
- **THEN** they are not told they are off route, and see the distance and direction to the stop

#### Scenario: Turning round at a detour
- **WHEN** the rider reaches a stop at the end of a way and turns back along it
- **THEN** the turn is not taken for riding the wrong way, and the next knot is named

#### Scenario: Without internet access
- **WHEN** the rider navigates a route with a way along paths to a route point, without internet access
- **THEN** the way and its guidance work as with internet access

### Requirement: Start on the route nearby
When navigation is started more than 30 m from the start and a place on the course before the first stop, more than 200 m along it from the start, is less than half as far as the start, the app SHALL ask once whether to ride to the start or to start on the route nearby, each with its straight distance. Starting nearby SHALL make that place the start of the route for this navigation only, as if the plan started there, see "The plan after navigation". The position SHALL be one at most 60 s old and accurate to 100 m, else a new one of that accuracy; while it is sought, Navigate SHALL show that it is working.

#### Scenario: Asked near the course
- **WHEN** the route runs 06 → 02 → 28 with 02 a stop, and the rider starts navigation 250 m from the course of 06 → 02 and 4.4 km from 06
- **THEN** the app asks "Ride to 06 · 4.4 km" or "Start on the route nearby · 250 m"

#### Scenario: Riding to the start
- **WHEN** the rider is asked and chooses to ride to 06
- **THEN** the plan stays as it was, and navigation leads to 06

#### Scenario: Starting nearby
- **WHEN** the rider is asked and chooses to start on the route nearby
- **THEN** the navigated route starts at a temporary start at the nearest place on the course of 06 → 02, as "Start here" on a course places it, without 06, with 02 and 28. Navigation leads to that point, and the plan still starts at 06

#### Scenario: Nearby at a knot
- **WHEN** the nearest place on the course is within 30 m of 05, a knot of the route between 06 and 02, and the rider starts nearby
- **THEN** the navigated route starts at 05, without a route point

#### Scenario: On the course past the start
- **WHEN** the rider starts navigation on the course 2 km after 06
- **THEN** the app asks. Starting nearby starts the navigated route where the rider is, and navigation begins with the next knot after that place

#### Scenario: At the start
- **WHEN** the rider starts navigation within 30 m of 06
- **THEN** the app does not ask and navigation begins at 06

#### Scenario: Rough position at the start
- **WHEN** the position is 70 m from 06 and accurate to 80 m
- **THEN** the app does not ask and navigation begins at 06

#### Scenario: Close to the start along the course
- **WHEN** the nearest place on the course is 150 m along it from 06
- **THEN** the app does not ask and navigation leads to 06

#### Scenario: Course not much closer
- **WHEN** the rider starts navigation 1.5 km from the course of 06 → 02 and 2 km from 06
- **THEN** the app does not ask and navigation leads to 06

#### Scenario: Only before the first stop
- **WHEN** the rider starts navigation 100 m from the course of 02 → 28 and 5 km from the course of 06 → 02 and from 06
- **THEN** the app does not ask and navigation leads to 06, so no stop is dropped

#### Scenario: Without courses
- **WHEN** the network's courses are not installed, and the rider starts navigation 300 m from 05, a knot of the route before 02, and 4 km from 06
- **THEN** the app asks, and starting nearby makes 05 the start of the navigated route

#### Scenario: Recent position
- **WHEN** the phone found a position accurate to 40 m 20 seconds before Navigate is pressed
- **THEN** the app decides with that position without waiting for a new one

#### Scenario: Position too old or too rough
- **WHEN** the phone's last position is 5 minutes old, or accurate only to 500 m
- **THEN** the app asks the phone for a new position accurate to about 100 m

#### Scenario: Waiting for the position
- **WHEN** the rider presses Navigate and the position is not known yet
- **THEN** Navigate at once shows a spinner instead of its arrow, keeps its size, ignores further taps, and a screen reader says "Finding your position"

#### Scenario: Position unknown
- **WHEN** the rider starts navigation and no position is known within 10 seconds
- **THEN** the app does not ask and navigation leads to the start

#### Scenario: Question dismissed
- **WHEN** the rider dismisses the question without choosing
- **THEN** navigation does not start, the plan stays as it was, and the location is no longer used

#### Scenario: The plan after the ride
- **WHEN** the rider started nearby, and then stops navigation or arrives
- **THEN** the planner shows the plan from 06 again, as it was before Navigate

### Requirement: Courses loaded after the start
When navigation was started before the network's courses had loaded, it SHALL take them as soon as they are loaded, without stopping or restarting, and from then on SHALL navigate along them as if it had started with them. Knots already passed SHALL stay passed and SHALL NOT be announced again. The next knot SHALL stay the same unless the rider is already past it along the course. Taking the courses SHALL NOT be spoken. When no courses are installed, navigation SHALL go on without them.

#### Scenario: Courses arriving on the course
- **WHEN** the rider started navigation before the courses had loaded, rides on the course between 45 and 46, and the courses finish loading
- **THEN** the next knot is still 46, the map draws the course of the leg ahead instead of a straight line, and nothing is spoken for the change

#### Scenario: Knots passed before the courses
- **WHEN** the rider passed 45 and 46 before the courses had loaded, and they then finish loading
- **THEN** 45 and 46 stay passed, the next knot is 47, and neither is announced again

#### Scenario: Off route when the courses arrive
- **WHEN** the courses finish loading while the rider is 300 m from the course of the leg to the next knot
- **THEN** on the next position the rider is off route, with the usual notice and the line or guided way back

#### Scenario: Courses on a slow phone
- **WHEN** the rider presses Navigate right after starting the app, before the courses have loaded, and rides on
- **THEN** a few seconds after the courses have loaded, the map draws the course ahead and leaving the course is told as off route

### Requirement: Zoom while following
While the map follows the rider, it SHALL zoom in only before and at a tricky spot (see "Zoom at a tricky spot"), on and off route. Otherwise it SHALL stay at the navigation zoom, where the next few hundred meters and their streets can be read, or off route show the way to the route (see "Way to the route on the map"). It SHALL NOT zoom out after passing a knot. The rider SHALL stay in the middle of the map.

#### Scenario: Riding between knots
- **WHEN** the rider is on the route, 1.5 km from the next knot, with no tricky spot within 150 m ahead
- **THEN** the map follows them at the navigation zoom

#### Scenario: Straight on at a knot
- **WHEN** the rider rides through 02, where the route goes straight on to 28
- **THEN** the map stays at the navigation zoom before, at and after 02

#### Scenario: Passing a knot
- **WHEN** the rider passes 45, and the next knot 12 is 800 m ahead, with no tricky spot in between
- **THEN** the map stays at the navigation zoom, without zooming out to show 12

#### Scenario: Tricky spot at a knot
- **WHEN** the rider comes within 150 m of knot 45, where the route turns right, and a zigzag begins 50 m after 45
- **THEN** the map zooms in on 45 and stays zoomed in on to the end of the zigzag

#### Scenario: Off route
- **WHEN** the rider is off route without a tricky spot close ahead on a guided way
- **THEN** the map keeps them and the end of the way to the route in view, as described in "Way to the route on the map"

### Requirement: Tricky spots on the route
A stretch of the route's course SHALL count as a tricky spot when it has two or more sharp turns, of 60° or more, within 100 m of each other. A turn-back (see "Turn-backs on the route") SHALL count as a tricky spot on its own. A knot SHALL count as one where the route turns there as the sign plate shows left, right, sharp or back (see "Turn at the next knot"). On a guided way, a doubtful junction (see "Doubtful junctions") SHALL count as a tricky spot too.

#### Scenario: Zigzag
- **WHEN** the route's course turns right by 80°, then 40 m on left by 90°
- **THEN** the two turns are one tricky spot

#### Scenario: One sharp turn
- **WHEN** the route's course turns by 90° once between two knots, with no other sharp turn within 100 m
- **THEN** it isn't a tricky spot

#### Scenario: A turn-back alone
- **WHEN** the route's course turns back by 170° once, with no other sharp turn within 100 m
- **THEN** it is a tricky spot

#### Scenario: Turning at a knot
- **WHEN** the route comes into 45 heading north and leaves it heading east towards 12
- **THEN** 45 is a tricky spot

#### Scenario: Slight bend at a knot
- **WHEN** the route bends 40° to the left at 45
- **THEN** 45 isn't a tricky spot

#### Scenario: Gentle bends
- **WHEN** the route's course bends by 30° several times within 100 m
- **THEN** it isn't a tricky spot

#### Scenario: Without courses
- **WHEN** the network's courses are not installed
- **THEN** the route has no tricky spots, and the map stays at the navigation zoom

### Requirement: Turn-backs on the route
A turn of 150° or more on a leg's course SHALL count as a turn-back when it is more than 20 m from both knots of the leg. The turn SHALL be measured as for tricky spots, between the course's direction over the 10 m before it and the 10 m after it. A turn at a knot is told by the sign plate instead (see "Turn at the next knot"). Without the network's courses, the route has no turn-backs.

#### Scenario: Over the bridge and back down to the knot
- **WHEN** the course from 27 to 83 crosses the bridge over the Sieg, goes on 45 m past 83 below it, and turns back down the ramp to 83
- **THEN** the turn at the end of the bridge is a turn-back, 77 m before 83

#### Scenario: Out-and-back knot
- **WHEN** the route goes out to 45 and comes back the same way
- **THEN** the turn at 45 is not a turn-back, and the plate shows a U-turn arrow as before

#### Scenario: Sharp bend
- **WHEN** the course bends by 120° at a corner
- **THEN** it isn't a turn-back

### Requirement: Turn-back notice on the route
About 100 m before a turn-back on the route (see "Turn-backs on the route"), the app SHALL say once "In 100 m, turn back". When the course is on a bridge within the 50 m before the turn-back, it SHALL say "After the bridge, turn back" instead. Starting a leg closer than that, it SHALL say "Turn back now". Not off route. It is spoken in the app's language, as every notice.

#### Scenario: Turn-back right after a knot
- **WHEN** the rider passes 45, and the course to 12 turns back 60 m after 45
- **THEN** the app says the notice for 45, then "Turn back now"

#### Scenario: Turn-back after a bridge
- **WHEN** the rider heading to 83 is 100 m before the turn-back at the end of the bridge
- **THEN** the app says "After the bridge, turn back" once

#### Scenario: Turn-back without a bridge
- **WHEN** the rider is 100 m before a turn-back on a path with no bridge
- **THEN** the app says "In 100 m, turn back" once

#### Scenario: Off route before a turn-back
- **WHEN** the rider is off route 100 m before a turn-back on the route
- **THEN** the app doesn't say the turn-back notice

### Requirement: Zoom at a tricky spot
When the rider comes within 150 m of a tricky spot ahead, the map SHALL zoom in so that the rider, the whole tricky spot and 30 m of the way after it are in view. Closer, it SHALL zoom in further whenever that view fits a zoom step closer, to about 150 m across at the closest. The zoom SHALL last until the rider is 20 m past the spot. A tricky spot beginning within 100 m after it SHALL follow on without the navigation zoom in between.

#### Scenario: Approaching a zigzag
- **WHEN** the rider comes within 150 m of a zigzag on the route
- **THEN** the map zooms in so their position, both turns and the way after them are in view

#### Scenario: Coming closer
- **WHEN** the rider rides on from 150 m to 30 m before the zigzag
- **THEN** the map zooms in further in steps, to about 150 m across, with both turns and the way after them still in view

#### Scenario: At the hairpin under the bridge
- **WHEN** the rider on the bridge towards 83 comes close to the turn-back at its end, 77 m before 83
- **THEN** the map shows about 150 m across, so the way past 83 and back down the ramp lies clearly beside 83

#### Scenario: Past the spot
- **WHEN** the rider is 20 m past the last turn of the zigzag, with the next knot 1 km ahead
- **THEN** the map goes back to the navigation zoom

#### Scenario: Two spots close together
- **WHEN** the turn-back at the end of the bridge is 77 m before 83, where the route turns sharp left
- **THEN** the map stays zoomed in from the turn-back to 83, and goes back to the navigation zoom 20 m after 83

#### Scenario: Doubtful junction off route
- **WHEN** the rider is off route on a guided way and comes within 150 m of a doubtful junction on it
- **THEN** the map zooms in on the junction, as on the route

### Requirement: Off-route view at most 1.5 km
While the map follows a rider who is off route without a tricky spot close ahead, it SHALL show no more than about 1.5 km across the screen's narrower side. When the rider and the end of the way to the route (see "Way to the route on the map") don't fit, it SHALL show about 1.5 km around the rider, with the next turn of a guided way in view.

#### Scenario: Far from the route
- **WHEN** the rider starts navigating in Dreesch and rides to 06, 4.4 km away, on a guided way that turns left in 210 m
- **THEN** the map shows about 1.5 km around the rider, with the left turn in view, not the whole way to 06

#### Scenario: Coming closer to the route
- **WHEN** that rider is 600 m from the end of the way, with no tricky spot close ahead
- **THEN** the map shows the rider and the end of the way together

### Requirement: Smooth zoom changes
A change of zoom SHALL be one even move of about 1 s, also each step while zooming in further at a tricky spot. Between those moves, the zoom SHALL stay the same while the map follows the rider. The base map's labels SHALL stay steady as described in "Following the rider".

#### Scenario: Zooming in at a knot
- **WHEN** the rider comes within 150 m of a knot where the route turns
- **THEN** the map zooms in in one even move, without jumps, while it keeps following them

#### Scenario: Labels while zoomed in
- **WHEN** the map is zoomed in at a tricky spot and follows the rider towards it
- **THEN** the street names and icons stay shown while they are in view, without disappearing and reappearing with every position

### Requirement: Header on the way to the route
After navigation started away from the route, until the rider is first on the route, the header SHALL show the way to the route like "Direction to the route", or like "Guided way in the header and outside the app" on a guided way, but on a neutral tile without the dark background, as this is no mistake, and with the to-the-route symbol's arrow pointing towards the route. The next knot's badge SHALL be shown small only while the rider is within 30 m of a course of the knot network. After the rider has been on the route, leaving it SHALL show the off-route header.

#### Scenario: Starting at home
- **WHEN** the rider starts navigating at home, 800 m from the route to the east, on a street that is no path of the knot network
- **THEN** the header shows the to-the-route symbol on a neutral background, an arrow to the right and "800 m", no knot badge, and is not dark

#### Scenario: Reaching the network on the way
- **WHEN** that rider reaches a course of the knot network on the way to the first knot 24
- **THEN** the header also shows › and 24 as a small badge

#### Scenario: On the route
- **WHEN** the rider comes within 30 m of the course
- **THEN** the header shows the number to follow as usual

#### Scenario: Leaving the route later
- **WHEN** the rider was on the route and leaves it by more than 100 m
- **THEN** the header is the dark off-route header

#### Scenario: On the way with a screen reader
- **WHEN** a screen reader reaches the header on the way to the route, 800 m to the east, with 24 as the first knot
- **THEN** it announces "Next 24, 800 m to the east"

### Requirement: Riding around a closed ferry
When navigation is started and a ferry on the route is closed at the estimated arrival or within 15 minutes after, as for "Ferry warning", the app SHALL ask before navigating whether to ride around it, with the warning and the detour's extra length and time. With several closed ferries, it SHALL ask about one ferry at a time, in riding order, and say which of how many it is; each answer counts for that ferry only. Riding around SHALL add temporary knots on the way around to the route of this navigation only, so that it leaves out that ferry and any other closed by then on the way around, see "The plan after navigation". A ferry with several crossings SHALL count as one ferry, and riding around it SHALL leave out all its crossings. Without a way around, the app SHALL say so.

#### Scenario: Ferry closed on the way
- **WHEN** the rider starts navigating at 18:20 a route over the ferry Lülsdorf–Wesseling, which closes at 19:00, and gets there around 19:40 at the usual pace
- **THEN** the app asks with the warning "The ferry Lülsdorf–Wesseling closes at 19:00, before you get there around 19:40", "Ride around it · 6.3 km longer, about 24 min" and "Keep the ferry"

#### Scenario: Riding around it
- **WHEN** the rider chooses to ride around the ferry
- **THEN** the navigated route has the plan's waypoints and temporary knots on the way around, it no longer takes the ferry, and navigation starts on it

#### Scenario: Several closed ferries
- **WHEN** the route takes the ferries Drielse Veer and Horsterveer, both closed by the time the rider gets there
- **THEN** the app first asks about Drielse Veer as "Closed ferry 1 of 2", with the way around it and its extra length and time, and after the answer it asks about Horsterveer as "Closed ferry 2 of 2"

#### Scenario: Keeping one ferry and riding around another
- **WHEN** the rider rides around the first of two closed ferries and keeps the second
- **THEN** navigation starts on the route around the first ferry and over the second, and the spoken warning comes for the second

#### Scenario: A ferry with two crossings
- **WHEN** the ferry Horsterveer is two connections of the network and the route takes one of them
- **THEN** the app names Horsterveer once, and the way around it takes neither crossing

#### Scenario: Question dismissed for one of several ferries
- **WHEN** the rider rode around the first closed ferry and dismisses the question about the second
- **THEN** navigation does not start and the plan stays as it was

#### Scenario: Temporary knots are not stops
- **WHEN** the rider rides around the ferry over the bridge knot 5
- **THEN** 5 is a knot of the navigated route like any other: not shown or told as a stop

#### Scenario: Keeping the ferry
- **WHEN** the rider chooses to keep the ferry
- **THEN** navigation starts on the planned route, and the spoken warning comes on the way as before

#### Scenario: Ferry open when the rider gets there
- **WHEN** every ferry on the route is open at the rider's estimated arrival and for 15 minutes after
- **THEN** the app does not ask

#### Scenario: Another ferry on the detour
- **WHEN** the detour around one closed ferry takes another ferry that is also closed by then
- **THEN** that one is left out too, and the question about the first ferry names both

#### Scenario: No way around
- **WHEN** the closed ferry is the only link between two waypoints
- **THEN** the app says there is no way around it, offers only to navigate with the ferry, and the spoken warning comes on the way

#### Scenario: Editing the plan afterwards
- **WHEN** the rider rode around a ferry, stopped, and adds a knot to the plan
- **THEN** the new route takes the ferry again where it is the shortest way, also after the app was restarted

#### Scenario: Started nearby and riding around
- **WHEN** the rider starts nearby and the route from there takes a ferry closed by then
- **THEN** the app asks about the ferry for the route from the nearby start, and riding around keeps that start

#### Scenario: Ferry without operating times
- **WHEN** the ferry on the route has no operating times in OpenStreetMap
- **THEN** the app does not ask about it

#### Scenario: Question in all languages
- **WHEN** the app's language is German, Dutch or French
- **THEN** the question and its choices are in that language

### Requirement: Detour on the map
While the app asks about a closed ferry, the map SHALL show that ferry and its detour together, zoomed to both, with the detour drawn as a second line distinct from the planned route. After the answer, the map SHALL show the route the rider chose until navigation ends, and the plan after that.

#### Scenario: Map while asking
- **WHEN** the app asks about the ferry Lülsdorf–Wesseling with a detour over the next bridge
- **THEN** the map shows the ferry's crossing and the detour's line to the bridge and back, both in view

#### Scenario: Map for each of several ferries
- **WHEN** the app asks about the second of two closed ferries
- **THEN** the map shows the second ferry and only its own detour, both in view

#### Scenario: Map after the answer
- **WHEN** the rider chooses to ride around the ferry
- **THEN** the map shows the new route as the route while navigating, and the second line is gone

#### Scenario: Map after the ride
- **WHEN** the rider rode around the ferry and navigation ends
- **THEN** the map shows the planned route over the ferry again

### Requirement: The plan after navigation
Changes made to the route for one navigation, by starting on the route nearby or by riding around a closed ferry, SHALL count only until that navigation ends. While navigating, the planner SHALL show the route as navigated. When navigation ends, by stopping or arriving, the planner SHALL show the plan exactly as it was before Navigate was pressed. The stored plan SHALL never contain these changes, so the plan as made also comes back after the app was closed or ended while navigating.

#### Scenario: Plan restored after stopping
- **WHEN** the rider started nearby on 06 → 02 → 28 and rode around a closed ferry, and then stops navigation
- **THEN** the planner shows 06 → 02 → 28 as planned, over the ferry, without the temporary start or knots

#### Scenario: Plan restored after arriving
- **WHEN** the rider started nearby and arrives at the end
- **THEN** the planner shows the plan from its own start

#### Scenario: App ended while navigating
- **WHEN** the rider started nearby, and the app is closed or ended while navigating and opened again
- **THEN** the planner shows the plan from its own start

#### Scenario: Navigating the plan again
- **WHEN** the rider stopped after starting nearby and riding around a ferry, and presses Navigate again
- **THEN** the app asks again where to start and about the ferry, as for any plan

#### Scenario: Routes saved with avoided ferries
- **WHEN** the app reads a route saved by an earlier version that avoided a ferry for good
- **THEN** the route has its waypoints and takes the ferry again

### Requirement: Doubtful junctions
On a guided way, a turn or a crossing SHALL count as doubtful when another similar exit is close by, the way crosses a main road, or the way leaves a road for a separate cycle path or path. Parts of a junction within 40 m of each other SHALL count as one junction.

#### Scenario: A similar exit close by
- **WHEN** the way takes an exit, and another rideable exit leaves the same junction less than 35° from it
- **THEN** the junction is doubtful

#### Scenario: Crossing a main road
- **WHEN** the way crosses a primary, secondary or tertiary road, also going straight on
- **THEN** the junction is doubtful

#### Scenario: Leaving the road for a cycle path
- **WHEN** the way leaves a street for a separate cycle path
- **THEN** the junction is doubtful

#### Scenario: A plain turn
- **WHEN** the way turns between quiet streets, with no similar exit close by
- **THEN** the junction isn't doubtful, and the short turn notice is given without a picture

### Requirement: Wording for doubtful junctions
At a doubtful junction, the turn notice SHALL describe what makes it doubtful in a short sentence, on screen, outside the app and in the voice, in the app's language.

#### Scenario: Crossing a main road and turning
- **WHEN** the way crosses a main road 100 m ahead and then turns left
- **THEN** the app says "In 100 m, cross the main road, then turn left"

#### Scenario: Cycle path after a road
- **WHEN** the way leaves the street to the left for a cycle path 100 m ahead
- **THEN** the app says "In 100 m, take the cycle path on the left"

#### Scenario: A similar exit
- **WHEN** the way takes the left of two similar exits 100 m ahead
- **THEN** the app says "In 100 m, keep left at the fork"

#### Scenario: Text on the Android lock screen
- **WHEN** an Android rider approaches a doubtful junction with the screen off
- **THEN** the notification shows the sentence, without a picture

### Requirement: Junction picture
A junction picture SHALL show the junction with the riding direction up: the way in a bold line with its direction, main roads as wide lines, other streets and cycle paths as short exits, and no footways, text, or map details. It SHALL be readable in light and dark appearance.

#### Scenario: Picture of a junction
- **WHEN** the way turns right over two main roads onto a cycle path
- **THEN** the picture shows the way bold from the bottom to its end, the two roads wide, and the cycle path in its own color

#### Scenario: Footways at a busy junction
- **WHEN** a junction has footways next to the way
- **THEN** the footways aren't drawn, unless the way uses them

#### Scenario: Roads that can't be ridden
- **WHEN** the way crosses over a trunk road
- **THEN** the trunk road is drawn as a main road

#### Scenario: Picture with a screen reader
- **WHEN** a screen reader reaches the picture
- **THEN** it announces the sentence of "Wording for doubtful junctions"

#### Scenario: Road crossed between far points
- **WHEN** a main road passes 30 m from a doubtful junction on a straight stretch whose mapped points are 1 km away on either side
- **THEN** the picture shows that road wide across the picture, and leaves out a road that passes 300 m away

### Requirement: Picture in the app
While navigating with the app on screen, the app SHALL show the picture from about 150 m before a doubtful junction until it has been passed.

#### Scenario: Approaching a doubtful junction in the app
- **WHEN** the rider on a guided way comes within 150 m of a doubtful junction with the app on screen
- **THEN** the header shows the picture next to the sentence, on Android and iOS

#### Scenario: After the junction
- **WHEN** the rider has passed the junction
- **THEN** the picture is gone

#### Scenario: Leaving the way before the junction
- **WHEN** the rider leaves the guided way before the junction, and a new way is found
- **THEN** the picture is gone, unless the new way has a doubtful junction within 150 m

#### Scenario: No picture on an easy turn
- **WHEN** the rider approaches a junction that isn't doubtful
- **THEN** no picture is shown

### Requirement: Picture on the iPhone lock screen
On iOS, the Live Activity on the lock screen SHALL show the picture from about 150 m before a doubtful junction until it has been passed, drawn from data in the activity, without more location fixes than off route uses. The Dynamic Island SHALL stay text only.

#### Scenario: On the iPhone's lock screen
- **WHEN** the rider on iOS comes within 150 m of a doubtful junction with the phone locked
- **THEN** the lock screen shows the picture next to the sentence and the distance

#### Scenario: Dynamic Island at a doubtful junction
- **WHEN** the rider approaches a doubtful junction with another app open
- **THEN** the Dynamic Island shows text, without the picture

#### Scenario: Back to text
- **WHEN** the rider has passed the junction
- **THEN** the lock screen shows the off-route text again

#### Scenario: Screen comes on at a junction
- **WHEN** the rider wakes the phone 80 m before a doubtful junction
- **THEN** the lock screen already shows the picture

### Requirement: Turn at the next knot
While navigating close to the next knot, the sign plate around the number to follow SHALL show, as its arrow, the turn the route makes at that knot. The turn compares the route's direction over the 40 m before the knot with its direction over the 40 m after it, along the route's courses, also across knots within those 40 m. It SHALL be classified like the turns on the guided way:
- straight on (↑)
- slight left (↖) or slight right (↗)
- left or right
- sharp left (↙) or sharp right (↘)
- back (a U-turn)

The same arrow SHALL be shown on the plate in the Live Activity and the Dynamic Island. The Android notification's title SHALL have the turn's character before the number to follow. Where the turn cannot be told, the plate SHALL show the plain → instead.

#### Scenario: Right turn at a knot
- **WHEN** the rider is 150 m before 45, and the route comes into 45 heading north and leaves it heading east towards 12
- **THEN** the plate around 12 shows a right-turn arrow

#### Scenario: Straight on
- **WHEN** the route passes 45 with less than the guided way's straight-on angle between its direction before and after the knot
- **THEN** the plate shows ↑

#### Scenario: Slight left
- **WHEN** the route bends 40° to the left at 45
- **THEN** the plate shows ↖

#### Scenario: Turning back at an out-and-back knot
- **WHEN** the route goes out to 45 and comes back the same way towards 12
- **THEN** the plate shows a U-turn arrow

#### Scenario: Knot right after the next one
- **WHEN** 46 is 10 m after 45, and the route turns right between them
- **THEN** close to 45, the plate shows the right turn, measured over the 40 m after 45, across 46

#### Scenario: Knot with several signposts
- **WHEN** the route enters 02 at its signpost by the river and leaves it from its signpost near the L 16, running along the path between them
- **THEN** the turn is measured from the route's direction into the first signpost to its direction out of the second

#### Scenario: Without courses
- **WHEN** the network's courses are not installed
- **THEN** the plate shows the plain →

#### Scenario: Start knot
- **WHEN** navigation begins at the start knot 24 and the rider has not moved yet
- **THEN** the plate around the number to follow shows the plain →

#### Scenario: Far from the knot
- **WHEN** the rider is 1.2 km before 83
- **THEN** no turn is shown, as there is no plate between knots

#### Scenario: Turn on the lock screen
- **WHEN** the rider is close to 45, turns right there towards 12, and looks at the lock screen
- **THEN** the Live Activity shows the plate around 12 with the right-turn arrow, and the Android title reads "45 → ↱12"

#### Scenario: Turn with a screen reader
- **WHEN** a screen reader reaches the header close to 45 with a right turn to 12
- **THEN** it announces "At 45 follow 12 to the right, 150 m"

### Requirement: Waking the screen for notices
While navigating with the app not on screen, every spoken notice SHALL also show on the screen: a locked phone SHALL light up and show the notice with what the panel shows. The alert SHALL be silent apart from the spoken notice, and SHALL NOT need a setting. Changes outside the app without a spoken notice SHALL NOT alert.

#### Scenario: Reminder before a knot
- **WHEN** the rider navigates with the phone locked and is reminded of 45, with 12 to follow there
- **THEN** the screen lights up and shows the notice and the number to follow at 45, without a sound other than the spoken notice

#### Scenario: Passing a knot
- **WHEN** the rider passes 45 with the phone locked and hears "Next 12, then 31"
- **THEN** the screen lights up and shows it

#### Scenario: Off route and back
- **WHEN** the rider leaves the route and later comes back to it, with the phone locked
- **THEN** the screen lights up at "Off route" and at "Back on route"

#### Scenario: A ferry closing
- **WHEN** the rider is told a ferry on the route closes before they get there
- **THEN** the screen lights up and shows that notice

#### Scenario: Riding on between notices
- **WHEN** the rider rides on with the phone locked and only the distance to the next knot is renewed
- **THEN** the screen stays off

#### Scenario: App on screen
- **WHEN** the app is on screen while a notice is spoken
- **THEN** nothing else alerts, the panel shows the notice as before

### Requirement: Off route confirmed by a precise position
The rider SHALL be told they are off route because of their distance to the course only after a position accurate to 20 m or better confirms it, more than 100 m from the course. A position less accurate than that SHALL make the app sample precisely, without a notice. A position not newer than the last one used SHALL be ignored. Passing a knot that is not on the route SHALL still count at once.

#### Scenario: A coarse position far from the course
- **WHEN** the rider rides on the course with the screen off and a position accurate to 40 m lies 200 m from the course
- **THEN** the app samples precisely and says nothing, and when the next position accurate to 10 m is on the course, the rider stays on route

#### Scenario: Leaving the route for real
- **WHEN** the rider leaves the course and a position accurate to 10 m lies 150 m from it
- **THEN** the app says "Off route" with the next knot, as before

#### Scenario: The same position delivered again
- **WHEN** the phone delivers a position again that navigation has already used, or an older one
- **THEN** navigation ignores it, and the sampling does not change because of it

#### Scenario: Passing a knot not on the route
- **WHEN** the rider passes knot 77, which is not on the route
- **THEN** the app says "Off route" at once, as before

### Requirement: A knot the route visits twice
After the rider passes a knot that the route visits again later, coming back within its circle SHALL count as that later visit only after the rider has been more than 200 m away from the knot since passing it.

#### Scenario: Riding around at the knot
- **WHEN** the route runs 27, 83, 15, …, 14, 83, 30, the rider passes 83 heading for 15, and comes within 30 m of 83 again before getting 200 m away from it
- **THEN** 15 stays the next knot

#### Scenario: Coming back after the loop
- **WHEN** the rider rode on from 83 towards 15, left the loop more than 200 m from 83, and returns to 83 without passing 15, 14 and the knots between
- **THEN** navigation continues from the second 83 with 30 as the next knot, as when skipping ahead

### Requirement: Guidance to a route point off the network
When the next route point is joined to the network by a way along paths, navigation SHALL guide along it like along the route: while the way follows a course of the network, the notices SHALL name the knot that course leads to; where the way leaves the network, the rider SHALL be told the turn with a reminder before it; from there, they SHALL be told each turn of the way to the route point, as on the guided way back to the route.

#### Scenario: Towards the next knot
- **WHEN** the route runs 28, 02 and the end flag, whose way follows the course from 02 towards 06 before leaving the network
- **THEN** after 28 the rider hears "Next 02, then towards 06", and after 02 "Towards 06, then the end"

#### Scenario: Leaving the network
- **WHEN** the way to the end flag leaves the course of 02–06 by turning right into Cecilienstraße
- **THEN** the rider hears "In 100 m, turn right into Cecilienstraße" before it, and "Turn right now into Cecilienstraße" at it

#### Scenario: Turn by turn to the flag
- **WHEN** the rider turned into Cecilienstraße and the way to the flag turns left into Kronprinzenstraße after 300 m
- **THEN** the rider hears the turn as on the guided way back to the route, "In 100 m, turn left", and the header shows it with Kronprinzenstraße on the light tile of the way to the route

#### Scenario: Header of steady height on a guided way
- **WHEN** a way to the flag, or back to the route, is found or lost while the rider follows it, with a turn into a long street name ahead
- **THEN** the header stays one row of the same height: the turn's arrow, its distance with the street below it, cut short if long, the distance left and the next knot, and it doesn't push the map up

#### Scenario: The guided way on the map
- **WHEN** the rider follows the way to the flag on route, and the way found runs along the planned way except for a block where it takes another street
- **THEN** the map shows the guided way's line only along that other street, joined to the route at both ends, and not beside the route where they are the same; off route the whole guided way shows, as before

#### Scenario: Missing the turn-off
- **WHEN** the rider rides on along the course past Cecilienstraße
- **THEN** they are told a way to the flag from where they are, as off route

#### Scenario: A straight line
- **WHEN** the next stretch is a straight line to a stop on a hiking route
- **THEN** the rider is told the distance and direction to the stop, as before

#### Scenario: Without path data
- **WHEN** the path data for the way's squares is not installed
- **THEN** the rider is told the turn-off with the distance and direction to the flag after it, and no turns

### Requirement: Guidance from a route point onto the network
When a route point is joined to the network by a way along paths, navigation SHALL guide from the route point along that way like the guided way back to the route, telling each turn, and SHALL tell the turn onto the course where the way joins it, naming the knot the course leads to.

#### Scenario: From the start flag onto the network
- **WHEN** the rider starts navigating at the start flag at home, whose way along paths joins the course of 02–28 after 600 m, turning left there towards 02
- **THEN** the rider hears each turn of the way, and at the join "Turn left now onto the route towards 02", and then "Next 02" as usual

### Requirement: Way searched again from a precise position
A way to a route point or back to the route found from a position less precise than 20 m SHALL be searched again with the next position of 20 m or better, so a position that is off at the start does not decide the way.

#### Scenario: Starting beside the start flag
- **WHEN** the rider starts navigating at the start flag, whose planned way leaves southwards, the first position lies 30 m north of it with 30 m accuracy, and the way found from there runs east along another street
- **THEN** with the next position of 8 m accuracy at the flag the way is searched again, and the guided way follows the planned way south

#### Scenario: Precise from the start
- **WHEN** the first position after starting is 5 m accurate
- **THEN** the way found from it is kept, and not searched again for the next precise position
