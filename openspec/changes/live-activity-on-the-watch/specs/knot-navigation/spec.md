## ADDED Requirements

### Requirement: Live Activity on the Apple Watch
**On iOS 18 and later**, the navigation Live Activity (see "Navigation with the screen off") SHALL have its own small layout, which the Apple Watch shows in its Smart Stack. Like the lock screen and the Dynamic Island, it SHALL show no words, look the same in every app language, and be renewed whenever the Live Activity is, with no more location fixes than navigating needs.

It SHALL show:
- close to a knot: the number to follow on its plate with the turn's arrow, the distance, and the next knot;
- far from a knot: the next knot, the distance and, smaller, the number to follow, or the end's corner symbol at the end of the route;
- off route and riding the wrong way: the light tile with the arrow or the U-turn, as in the Dynamic Island, with the distance; on the way to the route the plain arrow with the distance.

Nothing SHALL be cut off; numbers and distances SHALL be made smaller instead. The small layout SHALL have no Stop button, so a stray tap on the wrist cannot end the navigation; Stop stays on the iPhone.

#### Scenario: Close to a knot on the watch
- **WHEN** the rider is navigating with an Apple Watch paired with the iPhone, close to 45 with 12 to follow, 150 m away, and raises the wrist
- **THEN** the Smart Stack shows 12 on its sign plate with the turn's arrow, "150 m" and 45, no words and no Stop button

#### Scenario: Far from the next knot on the watch
- **WHEN** the rider is 1.4 km from 29 with 25 to follow and looks at the watch
- **THEN** it shows the badge 29, "1.4 km" and, smaller, 25, and nothing is cut off

#### Scenario: Off route on the watch
- **WHEN** the rider is off route, 300 m from the route, and looks at the watch
- **THEN** it shows the light tile with the arrow pointing to the route and "300 m"

#### Scenario: Riding the wrong way on the watch
- **WHEN** the rider rides the wrong way, 400 m from 79, and looks at the watch
- **THEN** it shows the light tile with the U-turn, 79 and "400 m"

#### Scenario: Watch in German
- **WHEN** the app is in German and the rider is far from 29 with 25 to follow
- **THEN** the watch shows the same as in English, with no words
