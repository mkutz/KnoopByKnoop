# Wijzigingen

De Nederlandse versie van [CHANGELOG.md](CHANGELOG.md), vanaf versie 1.1.0.

## Unreleased

- Rondrit biedt nu meer keuze: zijn er minder dan drie rondritten van ongeveer de gewenste afstand, dan volgen er andere die tot 30% korter of langer zijn, elk met de werkelijke afstand en de vermelding dat ze langer of korter zijn

## 1.7.0

- Omdraaien in het planningspaneel draait de route om: een rondrit blijft een rondrit vanaf dezelfde start, andersom gereden, en elke andere route begint bij haar oude einde. Elk stuk volgt het verloop van zijn nieuwe richting, in beide apps en de webplanner
- Elke gesproken melding begint nu na een kort moment stilte, zodat Bluetooth-hoortoestellen en -oortjes die pas met het geluid wakker worden de eerste woorden niet meer afknippen. De waarschuwing bij de verkeerde richting zegt nu "keer om waar mogelijk"
- Is er een Apple Watch met de iPhone gekoppeld (vanaf iOS 18), dan toont de slimme stapel van het horloge de navigatie nu in een eigen weergave: dicht bij een knooppunt het nummer dat je volgt met de afslagpijl en de afstand, verder weg het volgende knooppunt, en naast de route de pijl. Een app op het horloge is niet nodig

## 1.6.0

- De app gebruikt nu ongeveer half zoveel geheugen terwijl ze een netwerk toont, tussen wandelen en fietsen wisselt en navigeert, en werkt zo betrouwbaarder op telefoons met weinig geheugen: de kaart krijgt alleen de knooppunten en paden rond wat je ziet, en uitgezoomd een vereenvoudigd overzicht van het netwerk

## 1.5.0

- Het geheugen van de app raakt niet meer op, waardoor ze sloot, terwijl ze na een data-update de paden van het wandel- of fietsnetwerk voorbereidt
- Tijdens het navigeren geeft verder rijden na een knooppunt met twee bordjes een eind uit elkaar, zoals 79 bij Bonn vanaf 80, niet langer een onterecht „Verkeerde richting” gevolgd door „Terug op de route”
- Wie tijdens het navigeren een knooppunt mist en na dat knooppunt op de route komt, krijgt na ongeveer 50 m de vraag of het overgeslagen moet worden, zoals „80 overslaan?”, met „Overslaan” en „80 houden” op het scherm, en wordt zonder antwoord na 10 seconden naar het volgende knooppunt geleid in plaats van zonder begeleiding te blijven tot het gemiste knooppunt; een overgeslagen tussenstop wordt gemeld, zoals „Tussenstop 80 overgeslagen. Volgend knooppunt 79”
- Op een opengevouwen vouwtelefoon of een ander scherm van minstens 600 punten breed staan de routepunten nu ook staand naast de kaart, net als liggend; als het scherm van grootte verandert, bijvoorbeeld bij dichtvouwen of draaien, houdt de kaart het deel in beeld waar je naar keek; naast de kaart hebben de verwijderknoppen en veerponten nu ruimte tot de rand, en veertijden en namen krijgen een tweede regel in plaats van afgekapt te worden
- Op een telefoon in liggende stand, een opengevouwen vouwtelefoon of een ander breed scherm staan de knoppen van de kaart nu linksonder op de kaart en Navigeren of Stoppen rechtsonder in het zijpaneel, zodat beide duimen erbij kunnen; op het buitenscherm van de iPhone Duo staan de knoppen van de kaart onder de camera nu aan de rand
- Op de iPhone nemen de veerponten in het paneel nu net zo weinig ruimte in als de routepunten eronder, in plaats van onder elke pont een lege regel te laten
- Op de iPhone wacht de app bij een tik op Navigeren niet meer op de spraakuitvoer van de telefoon, waardoor hij een tijd kon bevriezen; de stem voor de gesproken meldingen wordt nu vooraf opgezocht

## 1.4.0

- Snelwegen en hoofdwegen zijn op de kaart nu grijs en wit in plaats van oranje en geel, zodat de oranje route ernaast opvalt
- Tijdens het navigeren is het deel van de route dat je al gereden hebt nu dun en grijs onder je blauwe spoor, zodat alleen de weg vóór je oranje is, en het knooppunt waar je doorheen rijdt ligt boven je pijl
- In stadscentra verschijnen plekken buiten je route nu één zoomstap later (stippen vanaf zoom 15, pictogrammen vanaf 16), zodat het netwerk en zijn knooppunten opvallen; plekken langs de route verschijnen zoals voorheen, ook in de webplanner
- Tijdens het navigeren zoomt de kaart nu alleen nog in bij lastige afslagen: waar de route bij een knooppunt afslaat, bij zigzags, waar de route omkeert (zoals onder een brug bij een oprit) en bij verwarrende kruisingen op de weg naar de route. Hij zoomt verder in naarmate je dichterbij komt, in plaats van één keer. Knooppunten waar je rechtdoor gaat en het stuk na een knooppunt houden de gewone zoom, en buiten de route toont de kaart hooguit zo'n 1,5 km
- Kruisingsafbeeldingen tijdens het navigeren tonen nu ook een hoofdweg bij de kruising die lang rechtdoor loopt zonder een eigen punt in de buurt; voorheen ontbrak zo'n weg, vaak een snelweg, op de afbeelding
- Tijdens het navigeren hoor je nu, waar de route tussen knooppunten omkeert, één keer „Over 100 meter omkeren”, of „Na de brug omkeren” waar hij van een brug af komt, en „Nu omkeren” direct na een knooppunt

## 1.3.0

- Tijdens het navigeren blijft het volgende knooppunt nu in het midden van de kopregel, met links de afstand en daaronder de geschatte tijd. Het knooppunt daarna verschijnt pas dichtbij, op zijn bordje; de voortgangsbalk toont nog steeds de hele route, in beide apps
- Op de iPhone zijn Navigeren en Stoppen nu één ronde knop boven de kaart, net boven het paneel, zoals op Android, zodat de kopregel de hele breedte heeft
- De melding na het tikken op een knooppunt verschijnt nu direct onder dat knooppunt op de kaart in plaats van boven het paneel, in beide apps
- Tijdens het navigeren houdt de kaart je boven het paneel als je het omhoog trekt om de komende knooppunten te zien, in beide apps
- Een route met hetzelfde knooppunt twee keer achter elkaar, uit een routelink of routebestand of doordat het einde van een rondrit naar boven is gesleept, laat de app niet meer bij elke start crashen; het knooppunt blijft één keer staan, in beide apps en de webplanner

## 1.2.0

- Met alleen een start stelt „Rondrit” in het paneel tot drie rondritten voor van ongeveer 20, 30, 40 of 60 km op de fiets, of 5, 10, 15 of 20 km te voet. Ze worden op de telefoon gevonden, ook zonder verbinding, en de gekozen rondrit is aan te passen zoals elke andere route, in beide apps
- Plaatsen op de kaart zien er nu uit als knooppunten: grijs buiten de route, in hun kleur dicht bij de route (ongeveer vijf minuten omweg heen en terug) en gevuld als ze op de route liggen of aangetikt zijn. Op zoomniveau 14 zijn het kleine stippen, zodat de knooppunten opvallen, in beide apps en de webplanner
- De webplanner heeft een nieuwe indeling: de zijbalk toont alleen nog de route, met de afstand van elk routepunt vanaf de start, de lengte van elk stuk en de knooppunten onderweg; zoeken, de schakelaar fietsen/wandelen en de kaart van een aangeklikte plaats staan op de kaart. Opslaan/delen bundelt link, routebestand, GPX en QR-code, en ⌘S/Ctrl+S opent het nu in plaats van het routebestand meteen te downloaden. Routepunten schuiven tijdens het slepen op hun plek
- Tikken op een knooppunt, plek of plaats die al op de route ligt, opent nu de melding om die de start, een tussenstop of het einde te maken, of uit de route te verwijderen, in beide apps en in de webplanner. Bij de start maakt het einde er een rondrit van, bijv. terug naar huis
- Op Android haalt „Ongedaan maken” nu een routepunt terug dat is verwijderd door de rij in het paneel weg te vegen; eerder werd het meteen weer verwijderd
- Het eerste scherm van de webplanner begint nu met plannen: het paneel opent met „Rit plannen” en „Plaats zoeken”, met „Routebestand openen” eronder, en de melding op de uitgezoomde kaart heeft de knoppen „Inzoomen” en „Plaats zoeken”

## 1.1.1

- Een knooppunt onder of naast een brug telt niet meer als gepasseerd terwijl je over de brug rijdt: het volgende knooppunt wordt genoemd zodra je langs de route naar beneden bij het knooppunt komt
- Terugrijden voorbij het zojuist gepasseerde knooppunt geeft nu een waarschuwing voor de verkeerde richting, bijvoorbeeld na omkeren bij een veerpont die niet vaart, in plaats van niets te zeggen tot je van de route af bent
- Een routebestand of link die bij een vlag begint of eindigt en wordt geopend terwijl de app gesloten is, meldt niet meer dat de route afwijkt van de lijst en toont niet eerst „Geen route”: de route opent zodra de trajecten geladen zijn
- Buiten de route eindigt de weg terug nu waar die de route verderop bereikt, en meldt de afslag de route op, in plaats van langs de route te leiden en erlangs terug naar het dichtstbijzijnde punt
- De versie-informatie op Google Play en in TestFlight, en „Nieuw in deze versie” in de App Store, is er nu in het Nederlands, Engels, Duits en Frans
- De webplanner heeft sneltoetsen, getoond naast het zoekveld en „Ongedaan maken“: Cmd/Ctrl+F om te zoeken, Cmd/Ctrl+Z om ongedaan te maken, Cmd/Ctrl+Shift+Z om opnieuw te doen (nieuw), Cmd/Ctrl+S en Cmd/Ctrl+O voor routebestanden, Escape om te sluiten; ? toont de lijst
- De webplanner noemt de start, tussenstops en het einde in het Duits en Nederlands zoals de apps („Zwischenstopp” en „Ende”, „einde”), net als de hulppagina's en de beschrijving in de App Store
- De webplanner toont na een klik die een knooppunt, plek of plaats aan de route toevoegt een melding zoals de apps: maak het met één klik de start, een tussenstop of het einde

## 1.1.0

- Plannen in de browser op knoopbyknoop.com/plan: de fiets- en wandelnetwerken op een grote kaart, gepland door knooppunten aan te klikken zoals in de app, met plaatsen, zoeken en veerponten; neem de route mee via de QR-code, als link, routebestand of GPX
- Routelinks (knoopbyknoop.com/route/…) openen de route in de app, zoals een routebestand
- Een routebestand dat wordt geopend terwijl de app gesloten is, opent nu ook als de app het andere netwerk het laatst toonde, en een geopende route valt niet meer deels onder de knoppen van de kaart
- Nieuwe website op knoopbyknoop.com, in het Nederlands, Engels, Duits en Frans: wat de app doet, hulp, het privacybeleid en de gebruiksvoorwaarden
- iPhone: het Dynamic Island snijdt het kleine hoeksymbool van de start, een tussenstop of het einde niet meer af, en toont de afstand groter, zonder breder of smaller te worden tijdens het aftellen
