## MODIFIED Requirements

### Requirement: Places useful on a ride
The map SHALL draw places from the base map that matter on a ride, each kind with its own icon and colour:
- **food and drink:** restaurants, cafés, fast food, bars, pubs, beer gardens and ice cream
- **supermarkets**
- **bicycle shops,** including bicycle repair, and bicycle repair stations where the base map has them
- **railway stations** and halts
- **water and toilets:** drinking water and public toilets
- **campsites,** not those for motorhomes only
- **hotels and guest houses:** hotels, motels, hostels and guest houses, not holiday homes

Like knots, places SHALL show one of three states and SHALL never draw more attention than the knots. A place close to the route SHALL be a small dot without icon at zoom 14; from zoom 15 a disc with its kind's icon, a size smaller than a knot badge, white or dark as the knots off the route; from zoom 16 with its name. A place away from the route, and any place without a route, SHALL take each of these steps one zoom later: a dot at zoom 15, a disc with its icon from zoom 16, its name from zoom 17, so places do not bury the network in town centres:
- **Away from the route, or without a route:** dot, ring and icon in the grey of the knots off the route.
- **Close to the route:** dot, ring and icon in the kind's colour.
- **A route point at a place, and the place whose card is open:** filled in the kind's colour with a white edge and icon, the size of a knot badge, at any zoom.

A place SHALL be close to the route when a detour there and back would take about five minutes at 16 km/h cycling or 4.5 km/h hiking, reckoning twice its straight-line distance from the route's course plus 30 %: about 500 m cycling and 150 m hiking. On the dark map, dots, rings and icons SHALL use a lighter tint of the kind's colour; the filled discs SHALL have the same colours on both maps. The kinds' colours SHALL differ from the knots' sign colours and from the route. The base map SHALL NOT draw these places a second time in its own style. The places close to the route SHALL be shown from zoom 14 and their names from zoom 16; the others from zoom 15 and their names from zoom 17. The knots, the route, the waypoints and the rider's position SHALL be drawn above them, and where a place's icon would overlap a knot's badge, the badge SHALL be shown and the place left out. The places SHALL be shown on the light and the dark map, for both network types, while planning and while navigating. They come with the base map, so where the base map is missing they are missing too; nothing beyond the base map SHALL be loaded to draw them.

#### Scenario: Places in a town
- **WHEN** there is no route and the map shows the centre of Troisdorf at zoom 16
- **THEN** cafés and restaurants, supermarkets, the bicycle shops and Troisdorf station each show their kind's icon in grey on a white disc with a grey ring, smaller than the knots' badges, without names

#### Scenario: Names close up
- **WHEN** the user zooms in to zoom 16 over a café close to the route
- **THEN** its name is shown next to its icon, while a café away from the route shows its name from zoom 17

#### Scenario: Places close to a cycling route
- **WHEN** a cycling route runs through Troisdorf, a café is 300 m from its course and a supermarket 1 km from it, at zoom 15
- **THEN** the café's ring and icon are in the food colour, and the supermarket's are grey

#### Scenario: Places close to a hiking route
- **WHEN** a hiking route passes a café 100 m from its course and a bakery 300 m from it
- **THEN** the café is in the food colour and the bakery grey

#### Scenario: Colours follow the route
- **WHEN** the user moves a stop, so the route no longer passes the café it passed before
- **THEN** the café turns grey, and the places along the new way get their colours

#### Scenario: Dots at zoom 14
- **WHEN** a cycling route runs through Troisdorf and the map shows it at zoom 14
- **THEN** each highlighted place close to the route is a small dot without icon in its kind's colour, the places away from it are not shown, and the knots are the only badges

#### Scenario: Place on the route filled
- **WHEN** a route has a stop at a café and the map shows it at zoom 14 or closer
- **THEN** the café is a filled disc in the food colour with a white icon and edge, the size of a knot badge, with the stop's corner symbol, while the cafés beside it are dots or outlined discs

#### Scenario: Zoomed out
- **WHEN** the map is at zoom 13
- **THEN** no highlighted places are shown

#### Scenario: Shown once
- **WHEN** a supermarket is highlighted
- **THEN** the base map's grey shop icon is not drawn at the same place

#### Scenario: Other places unchanged
- **WHEN** the map shows a pharmacy, a bank or a bike rental
- **THEN** they are drawn in the base map's own style, as before this change

#### Scenario: Knot next to a café
- **WHEN** a café is a few metres from a knot, so their icons would overlap
- **THEN** the knot's badge is shown in full and the café's icon is left out

#### Scenario: Under the route
- **WHEN** the route runs past a restaurant
- **THEN** the route line is drawn above the restaurant's icon

#### Scenario: Distinct from knots
- **WHEN** highlighted places are shown among Dutch, Belgian and German knots
- **THEN** no place close to the route has the colour of a knot's sign, and each kind can be told from the others by its icon, and close to the route also by its colour

#### Scenario: Places on the dark map
- **WHEN** the app is dark and the map shows highlighted places along a route at zoom 15
- **THEN** each is a dark disc, with a grey ring and icon away from the route and a light tint of its kind's colour close to it, as readable as on the light map, and a place on the route is filled in the same colour as on the light map

#### Scenario: Places while navigating
- **WHEN** the rider navigates through a town at zoom 15 or closer
- **THEN** the highlighted places are shown along the way, below the route and the rider's arrow, in their kinds' colours close to the route

#### Scenario: Places on a hiking map
- **WHEN** the hiking network is selected
- **THEN** the same places are highlighted

#### Scenario: Without the base map
- **WHEN** the base map cannot be loaded, e.g. offline on first start
- **THEN** the network is shown as before and no places are shown

#### Scenario: Campsites near Renesse
- **WHEN** a route runs through the dunes east of Renesse and the map shows them at zoom 15
- **THEN** the campsites show the campsite icon and the hotels and guest houses the hotel icon, each kind in its own colour where close to the route

#### Scenario: Motorhome sites and holiday homes
- **WHEN** the map shows a site for motorhomes only or a holiday home in a park
- **THEN** they are drawn in the base map's own style, as before this change

#### Scenario: Town centre without a route
- **WHEN** there is no route and the map shows the centre of Utrecht at zoom 15
- **THEN** the places are small grey dots without icons, and at zoom 14 no places are shown, so the network and its knots stand out

#### Scenario: Town centre with a route
- **WHEN** a cycling route runs through the centre of Utrecht and the map shows it at zoom 15
- **THEN** the places within about 500 m of the route show their icons in their kinds' colours, and the places further away are grey dots

### Requirement: Tapping a place on the map
A tap on a highlighted place, its dot or its disc, SHALL show a card at the place with its kind's icon and its name, or the kind's name when the place has none, and its details. A tap SHALL hit a place within the touch tolerance of its position, however small it is drawn. While the card shows, the place SHALL be drawn filled, see "Places useful on a ride", instead of being marked with a flag. While planning, the card SHALL offer "Add to route" below the name, which SHALL add a route point at the place's position, not at the nearest course, as an empty spot is added, see "Choose a route point on the map". Showing the card SHALL NOT change the route. A knot or a route point within the touch tolerance SHALL go first. A place beyond the distance limit of "Choose a route point on the map" (20 km cycling, 5 km hiking from every course) SHALL show its name without "Add to route". While navigating, the card SHALL show the name only and SHALL NOT change the route or the navigation. A tap beside the card or Back SHALL close it.

#### Scenario: Name of a café
- **WHEN** the user taps the icon of "Eiscafé Riviera" in Troisdorf at zoom 16
- **THEN** a card at the café shows the food icon and "Eiscafé Riviera", with "Add to route" below it, and the route does not change

#### Scenario: Tapping a dot
- **WHEN** the map is at zoom 15 and the user taps just beside the dot of "Eiscafé Riviera", within the touch tolerance
- **THEN** the card shows "Eiscafé Riviera" as for a tap on its disc, and the dot is drawn as a filled disc while the card shows

#### Scenario: Chosen place filled
- **WHEN** the user taps an outlined café at zoom 16
- **THEN** the café is drawn as a filled disc while its card shows, with no flag on it, and outlined again once the card closes without adding it

#### Scenario: Place without a name
- **WHEN** the user taps a drinking water icon that has no name in the map data
- **THEN** the card shows the water icon and "Drinking water", in the app's language

#### Scenario: Stop at a place
- **WHEN** a route 25 → 32 exists and the user taps a supermarket 300 m off the course and chooses "Add to route"
- **THEN** the supermarket is added where it adds the least distance, here as a stop, the card closes, the note follows, and the route's way leads to it

#### Scenario: Place next to a course
- **WHEN** a café is 10 m beside a course, within the touch tolerance of both, and the user taps the café and chooses "Add to route"
- **THEN** the route point is at the café, not on the course

#### Scenario: Knot before a place
- **WHEN** a café's icon is within the touch tolerance of knot 45 and the user taps there
- **THEN** 45 is tapped as before, and no card shows

#### Scenario: Place far from the network
- **WHEN** hiking is chosen and the user taps a railway station 30 km from every hiking course
- **THEN** the card shows the station's name without "Add to route"

#### Scenario: Place while navigating
- **WHEN** the rider is navigating and taps a toilet icon
- **THEN** the card shows "Toilets" or the toilet's name without "Add to route", and the navigation and the route stay as they are

#### Scenario: Closing the card
- **WHEN** the card shows and the user taps beside it
- **THEN** the card closes, and nothing else happens with that tap

#### Scenario: Grey places unchanged
- **WHEN** the user taps a pharmacy drawn in the base map's own style
- **THEN** the tap works as on an empty spot: "Add to route" is offered without a name
