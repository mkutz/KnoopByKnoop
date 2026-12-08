## MODIFIED Requirements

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
