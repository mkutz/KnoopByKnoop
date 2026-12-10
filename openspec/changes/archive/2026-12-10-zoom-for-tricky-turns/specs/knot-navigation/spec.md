## ADDED Requirements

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

### Requirement: Off-route view at most 1.5 km
While the map follows a rider who is off route without a tricky spot close ahead, it SHALL show no more than about 1.5 km across the screen's narrower side. When the rider and the end of the way to the route (see "Way to the route on the map") don't fit, it SHALL show about 1.5 km around the rider, with the next turn of a guided way in view.

#### Scenario: Far from the route
- **WHEN** the rider starts navigating in Dreesch and rides to 06, 4.4 km away, on a guided way that turns left in 210 m
- **THEN** the map shows about 1.5 km around the rider, with the left turn in view, not the whole way to 06

#### Scenario: Coming closer to the route
- **WHEN** that rider is 600 m from the end of the way, with no tricky spot close ahead
- **THEN** the map shows the rider and the end of the way together

## MODIFIED Requirements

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

### Requirement: Smooth zoom changes
A change of zoom SHALL be one even move of about 1 s, also each step while zooming in further at a tricky spot. Between those moves, the zoom SHALL stay the same while the map follows the rider. The base map's labels SHALL stay steady as described in "Following the rider".

#### Scenario: Zooming in at a knot
- **WHEN** the rider comes within 150 m of a knot where the route turns
- **THEN** the map zooms in in one even move, without jumps, while it keeps following them

#### Scenario: Labels while zoomed in
- **WHEN** the map is zoomed in at a tricky spot and follows the rider towards it
- **THEN** the street names and icons stay shown while they are in view, without disappearing and reappearing with every position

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

## REMOVED Requirements

### Requirement: Zoom at a knot
**Reason**: The knot zoom was sized once, at the reminder about 200 m before the knot, so it came out about as wide as the navigation zoom and sometimes wider (exploration 2026-12-07). A knot only needs a closer look where the route turns there.
**Migration**: Knots where the route turns by 60° or more are tricky spots, see "Tricky spots on the route" and "Zoom at a tricky spot". Other knots keep the navigation zoom.

### Requirement: Zoom out after passing a knot
**Reason**: Zooming out to show the next knot after each knot meant two large zoom moves at every knot, with little use while riding, and the maintainer decided to drop it.
**Migration**: The map stays at the navigation zoom after passing a knot. The strip and the header show how far the next knot is.
