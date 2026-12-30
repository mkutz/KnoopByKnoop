## MODIFIED Requirements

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
