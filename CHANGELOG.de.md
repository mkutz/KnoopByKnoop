# Änderungen

Die deutsche Fassung von [CHANGELOG.md](CHANGELOG.md), ab Version 1.1.0.

## Unreleased

- Rundtour bietet jetzt mehr Auswahl: Sind weniger als drei Rundtouren etwa so lang wie gewünscht, folgen weitere, die bis zu 30 % kürzer oder länger sind, jede mit ihrer tatsächlichen Länge und dem Hinweis, dass sie länger oder kürzer ist

## 1.7.0

- Umkehren im Planungsbereich dreht die Route um: Eine Rundtour bleibt eine vom selben Start, nur andersherum gefahren, und jede andere Route beginnt an ihrem alten Ende. Jeder Abschnitt nimmt den Verlauf seiner neuen Richtung, in beiden Apps und im Webplaner
- Jede Ansage beginnt jetzt nach einem kurzen Moment Stille, damit Bluetooth-Hörgeräte und -Kopfhörer, die erst mit dem Ton aufwachen, die ersten Wörter nicht mehr verschlucken. Die Warnung bei falscher Richtung bittet auf Englisch und Niederländisch jetzt, wenn möglich zu wenden
- Ist eine Apple Watch mit dem iPhone gekoppelt (ab iOS 18), zeigt der Smart-Stapel der Uhr die Navigation jetzt in einer eigenen Ansicht: nahe am Knoten die Nummer, der du folgst, mit Abbiegepfeil und Entfernung, weiter weg den nächsten Knoten und abseits der Route den Pfeil. Eine App auf der Uhr ist nicht nötig

## 1.6.0

- Die App braucht jetzt etwa halb so viel Speicher, während sie ein Netz zeigt, zwischen Wandern und Radfahren wechselt und navigiert, und läuft so zuverlässiger auf Handys mit wenig Speicher: Die Karte bekommt nur die Knotenpunkte und Wege um den sichtbaren Ausschnitt, und herausgezoomt eine vereinfachte Übersicht des Netzes

## 1.5.0

- Der App geht nicht mehr der Speicher aus, sodass sie sich schließt, während sie nach einer Datenaktualisierung die Wege des Wander- oder Radnetzes vorbereitet
- Beim Navigieren gibt es nach einem Knotenpunkt mit zwei weiter auseinanderliegenden Schildern, etwa 79 bei Bonn aus Richtung 80, kein falsches „Falsche Richtung“ mit anschließendem „Zurück auf der Route“ mehr
- Wer beim Navigieren einen Knotenpunkt verpasst und hinter ihm auf die Route kommt, wird nach etwa 50 m gefragt, ob er ausgelassen werden soll, etwa „80 auslassen?“, mit „Auslassen“ und „80 behalten“ auf dem Bildschirm, und ohne Antwort nach 10 Sekunden zum nächsten Knotenpunkt geführt, statt bis zum verpassten Knotenpunkt ohne Führung zu bleiben; ein ausgelassener Zwischenstopp wird angesagt, etwa „Zwischenstopp 80 ausgelassen. Nächster Knotenpunkt 79“
- Auf einem aufgeklappten Faltphone oder einem anderen Bildschirm ab 600 Punkt Breite stehen die Wegpunkte jetzt auch im Hochformat neben der Karte, wie im Querformat; ändert sich die Bildschirmgröße, etwa beim Zu- oder Aufklappen oder Drehen, behält die Karte den Ausschnitt im Blick, den du gerade angesehen hast; neben der Karte haben die Entfernen-Knöpfe und Fähren jetzt Abstand zum Rand, und Fährzeiten und Namen bekommen eine zweite Zeile, statt abgeschnitten zu werden
- Auf einem Handy im Querformat, einem aufgeklappten Faltphone oder einem anderen breiten Bildschirm stehen die Knöpfe der Karte jetzt unten links auf der Karte und Navigieren oder Beenden unten rechts in der Seitenleiste, sodass beide Daumen sie erreichen; auf dem Außenbildschirm des iPhone Duo stehen die Knöpfe der Karte unterhalb der Kamera jetzt am Rand
- Auf dem iPhone brauchen die Fähren im Panel jetzt so wenig Platz wie die Wegpunkte darunter, statt unter jeder eine leere Zeile zu lassen
- Auf dem iPhone wartet die App beim Tippen auf Navigieren nicht mehr auf die Sprachausgabe des Handys, was sie eine Weile einfrieren konnte; die Stimme für die Ansagen wird jetzt vorher gesucht

## 1.4.0

- Autobahnen und Hauptstraßen sind auf der Karte jetzt grau und weiß statt orange und gelb, damit die orange Route neben ihnen auffällt
- Beim Navigieren ist der schon gefahrene Teil der Route jetzt dünn und grau unter deiner blauen Spur, sodass nur der Weg vor dir orange ist, und der Knoten, durch den du fährst, liegt über deinem Pfeil
- In Innenstädten erscheinen Orte abseits deiner Route jetzt eine Zoomstufe später (Punkte ab Zoom 15, Symbole ab 16), damit das Netz und seine Knoten hervortreten; Orte entlang der Route erscheinen wie bisher, auch im Web-Planer
- Beim Navigieren zoomt die Karte jetzt nur noch bei kniffligen Abzweigungen heran: wo die Route an einem Knoten abbiegt, an Zickzacks, wo die Route umkehrt (etwa unter einer Brücke an einer Rampe) und an verwirrenden Kreuzungen auf dem Weg zur Route. Sie zoomt weiter heran, je näher du kommst, statt nur einmal. Knoten, an denen es geradeaus geht, und das Stück nach einem Knoten behalten den üblichen Zoom, und abseits der Route zeigt die Karte höchstens etwa 1,5 km
- Kreuzungsbilder beim Navigieren zeigen jetzt auch eine Hauptstraße an der Kreuzung, die lange geradeaus verläuft, ohne in der Nähe einen eigenen Punkt zu haben; bisher fehlte so eine Straße, oft eine Autobahn, im Bild
- Beim Navigieren hörst du jetzt, wo die Route zwischen Knoten umkehrt, einmal „In 100 Metern umkehren“, oder „Nach der Brücke umkehren“, wo sie von einer Brücke herunterführt, und „Jetzt umkehren“ direkt nach einem Knoten

## 1.3.0

- Beim Navigieren bleibt der nächste Knoten jetzt in der Mitte der Kopfzeile, links davon die Entfernung und darunter die geschätzte Zeit. Den übernächsten Knoten zeigt sie erst in der Nähe, auf seinem Schild; die Fortschrittsleiste zeigt weiter die ganze Route, in beiden Apps
- Auf dem iPhone sind Navigieren und Stopp jetzt ein runder Knopf über der Karte, direkt über dem Panel, wie unter Android, sodass die Kopfzeile die ganze Breite hat
- Der Hinweis nach dem Tippen auf einen Knoten erscheint jetzt direkt unter diesem Knoten auf der Karte statt über dem Panel, in beiden Apps
- Beim Navigieren hält die Karte dich über dem Panel, wenn du es hochziehst, um die kommenden Knoten zu sehen, in beiden Apps
- Eine Route mit demselben Knoten zweimal hintereinander, aus einem Routenlink, einer Routendatei oder weil das Ende einer Rundtour nach oben gezogen wurde, lässt die App nicht mehr bei jedem Start abstürzen; der Knoten bleibt einmal drin, in beiden Apps und im Web-Planer

## 1.2.0

- Ist nur ein Start gesetzt, schlägt „Rundtour“ im Panel bis zu drei Rundtouren von etwa 20, 30, 40 oder 60 km mit dem Rad oder 5, 10, 15 oder 20 km zu Fuß vor. Sie werden auf dem Telefon gefunden, auch ohne Verbindung, und die gewählte lässt sich ändern wie jede andere Route, in beiden Apps
- Orte auf der Karte sehen jetzt aus wie Knoten: grau abseits der Route, in ihrer Farbe nahe der Route (etwa fünf Minuten Umweg hin und zurück) und gefüllt, wenn sie auf der Route liegen oder angetippt sind. Bei Zoomstufe 14 sind sie kleine Punkte, damit die Knoten hervortreten, in beiden Apps und im Web-Planer
- Der Web-Planer hat ein neues Layout: Die Seitenleiste zeigt nur noch die Route, mit der Entfernung jedes Wegpunkts vom Start, der Länge jedes Abschnitts und den Knotenpunkten unterwegs; Suche, der Umschalter Rad/Wandern und die Karte eines angeklickten Orts liegen auf der Karte. Speichern/Teilen bündelt Link, Routendatei, GPX und QR-Code, und ⌘S/Strg+S öffnet es jetzt, statt die Routendatei sofort herunterzuladen. Wegpunkte gleiten beim Ziehen an ihren Platz
- Ein Tipp auf einen Knotenpunkt, eine Stelle oder einen Ort, der schon auf der Route liegt, öffnet jetzt die Notiz, um ihn zum Start, Zwischenstopp oder Ende zu machen oder aus der Route zu entfernen, in beiden Apps und im Web-Planer. Beim Start macht „Ende“ eine Rundtour, z. B. zurück nach Hause
- Unter Android holt „Rückgängig“ jetzt einen Wegpunkt zurück, der durch Wegwischen seiner Zeile im Panel entfernt wurde; bisher wurde er sofort wieder entfernt
- Die erste Ansicht des Web-Planers beginnt jetzt mit dem Planen: Das Panel öffnet mit „Tour planen“ und „Ort suchen“, „Routendatei öffnen“ steht darunter, und der Hinweis über der herausgezoomten Karte hat die Knöpfe „Hineinzoomen“ und „Ort suchen“

## 1.1.1

- Ein Knotenpunkt unter oder neben einer Brücke gilt beim Fahren über die Brücke nicht mehr als erreicht: der nächste Knotenpunkt wird angesagt, sobald du entlang der Route zu ihm hinunterkommst
- Wer hinter dem gerade erreichten Knotenpunkt zurückfährt, wird jetzt vor der falschen Richtung gewarnt, z. B. nach dem Umkehren an einer geschlossenen Fähre, statt bis zum Verlassen der Route nichts zu hören
- Eine Routendatei oder ein Link, der an einer Flagge beginnt oder endet und bei geschlossener App geöffnet wird, meldet nicht mehr, die Route weiche von der Liste ab, und zeigt nicht erst „Keine Route“: sie öffnet sich, sobald die Verläufe geladen sind
- Abseits der Route endet der Weg zurück jetzt dort, wo er die Route voraus erreicht, und sagt das Abbiegen auf sie an, statt an der Route vorbei und an ihr entlang zum nächsten Punkt zurückzuführen
- Die Versionshinweise bei Google Play und in TestFlight sowie „Neu in dieser Version“ im App Store gibt es jetzt auf Deutsch, Englisch, Niederländisch und Französisch
- Der Web-Planer hat Tastenkürzel, angezeigt neben dem Suchfeld und „Rückgängig“: Cmd/Strg+F zum Suchen, Cmd/Strg+Z zum Rückgängigmachen, Cmd/Strg+Umschalt+Z zum Wiederholen (neu), Cmd/Strg+S und Cmd/Strg+O für Routendateien, Escape zum Schließen; ? zeigt die Liste
- Der Web-Planer nennt Start, Zwischenstopps und Ende auf Deutsch und Niederländisch so wie die Apps („Zwischenstopp“ und „Ende“, „einde“), ebenso die Hilfeseiten und die Beschreibung im App Store
- Der Web-Planer zeigt nach einem Klick, der einen Knotenpunkt, Punkt oder Ort zur Route hinzufügt, einen Hinweis wie die Apps: mit einem Klick zum Start, Zwischenstopp oder Ende machen

## 1.1.0

- Planen im Browser auf knoopbyknoop.com/plan: die Rad- und Wandernetze auf einer großen Karte, geplant durch Klicken auf Knotenpunkte wie in der App, mit Orten, Suche und Fähren; nimm die Route per QR-Code, als Link, Routendatei oder GPX mit
- Routenlinks (knoopbyknoop.com/route/…) öffnen die Route in der App, wie eine Routendatei
- Eine Routendatei, die bei geschlossener App geöffnet wird, öffnet sich auch, wenn die App zuletzt das andere Netz zeigte, und eine geöffnete Route liegt nicht mehr teils unter den Knöpfen der Karte
- Neue Website auf knoopbyknoop.com, auf Deutsch, Englisch, Niederländisch und Französisch: was die App kann, Hilfe, Datenschutzerklärung und Nutzungsbedingungen
- iPhone: die Dynamic Island schneidet das kleine Ecksymbol von Start, Zwischenstopp oder Ende nicht mehr ab und zeigt die Entfernung größer, ohne beim Herunterzählen die Breite zu ändern
