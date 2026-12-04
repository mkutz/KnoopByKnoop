## MODIFIED Requirements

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
- **WHEN** the rider moved the map away and taps the recenter button 150 m before the next knot
- **THEN** the map moves to their position zoomed in on the knot, as described in "Zoom at a knot"

#### Scenario: No automatic return
- **WHEN** the rider moved the map and does not touch it for several minutes while riding on
- **THEN** the map stays where they put it, and the recenter button stays

#### Scenario: No automatic zoom after looking around
- **WHEN** the rider zoomed the map by hand and then rides up to a knot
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
- **WHEN** the panel is at half the screen while following and the rider comes within 200 m of the next knot
- **THEN** the map shows the rider and the knot together above the panel, as described in "Zoom at a knot"

#### Scenario: Off route above a high panel
- **WHEN** the panel is at half the screen while the rider is off route and the map follows them
- **THEN** the rider and the end of the line to the route are both above the panel

#### Scenario: Panel dragged after looking around
- **WHEN** the rider moved the map by hand and then drags the panel up
- **THEN** the map stays where they put it
